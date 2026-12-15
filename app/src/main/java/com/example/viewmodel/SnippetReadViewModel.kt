package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiDrillService
import com.example.data.SnippetReadRepository
import com.example.data.local.SnippetReadDatabase
import com.example.data.local.StarterDrills
import com.example.model.AppTab
import com.example.model.DrillHistoryItem
import com.example.model.FilterState
import com.example.model.KeyVocabItem
import com.example.model.MicroDrill
import com.example.model.QuestionTypeStat
import com.example.model.SavedVocabItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "SnippetReadVM"

enum class PrefetchStatus {
    IDLE,
    PREFETCHING,
    READY,
    FAILED
}

data class PracticeUiState(
    val currentDrill: MicroDrill = StarterDrills.all.first(),
    val selectedOptionLabel: String? = null,
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false,
    val isBookmarked: Boolean = false,
    val elapsedSeconds: Int = 0,
    val userSummary: String = "",
    val aiSummaryFeedback: String = "",
    val isEvaluatingSummary: Boolean = false,
    val summaryError: String? = null,
    val isLoadingNextDrill: Boolean = false,
    val generationError: String? = null,
    val filter: FilterState = FilterState(),
    val prefetchStatus: PrefetchStatus = PrefetchStatus.IDLE,
    val filterChangedNotice: Boolean = false
)

class SnippetReadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SnippetReadRepository(
        SnippetReadDatabase.getInstance(application).dao()
    )
    private val aiService = GeminiDrillService()

    private val _selectedTab = MutableStateFlow(AppTab.PRACTICE)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _practiceState = MutableStateFlow(PracticeUiState())
    val practiceState: StateFlow<PracticeUiState> = _practiceState.asStateFlow()

    val historyList: StateFlow<List<DrillHistoryItem>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val vocabList: StateFlow<List<SavedVocabItem>> = repository.vocabFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedVocabTerms: StateFlow<Set<String>> = vocabList
        .map { list -> list.map { it.term.lowercase() }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val questionTypeStats: StateFlow<List<QuestionTypeStat>> = historyList
        .map { items ->
            val knownTypes = listOf("例证目的", "语境词义", "转折推理", "作者态度", "细节指代")
            val grouped = items.groupBy { it.drill.questionType }
            val orderedKeys = (knownTypes + grouped.keys).distinct()
            orderedKeys.map { type ->
                val list = grouped[type].orEmpty()
                val correct = list.count { it.isCorrect }
                val avgSec = if (list.isEmpty()) 0 else list.sumOf { it.timeSpentSeconds } / list.size
                QuestionTypeStat(
                    questionType = type,
                    total = list.size,
                    correct = correct,
                    avgSeconds = avgSec
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _reviewDetailItem = MutableStateFlow<DrillHistoryItem?>(null)
    val reviewDetailItem: StateFlow<DrillHistoryItem?> = _reviewDetailItem.asStateFlow()

    private val starterQueue = ArrayDeque(StarterDrills.all.drop(1))
    private val recentStems = mutableListOf(StarterDrills.all.first().questionStem)
    private var prefetchedDrill: MicroDrill? = null
    private var prefetchedForFilter: FilterState? = null
    private var prefetchJob: Job? = null
    private var timerJob: Job? = null
    private var loadJob: Job? = null

    init {
        startTimer()
        // Silently prefetch an AI-generated drill while user reads the first starter drill.
        triggerBackgroundPrefetch(_practiceState.value.filter)
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openReviewDetail(item: DrillHistoryItem) {
        _reviewDetailItem.value = item
    }

    fun closeReviewDetail() {
        _reviewDetailItem.value = null
    }

    fun updateQuestionTypeFilter(type: String) {
        updateFilter { it.copy(questionType = type) }
    }

    fun updateTopicFilter(topic: String) {
        updateFilter { it.copy(topic = topic) }
    }

    fun updateDifficultyFilter(difficulty: String) {
        updateFilter { it.copy(difficulty = difficulty) }
    }

    fun toggleDeepReadingMode(enabled: Boolean) {
        _practiceState.update { state ->
            state.copy(filter = state.filter.copy(deepReadingMode = enabled))
        }
    }

    fun practiceSpecificQuestionType(questionType: String) {
        _selectedTab.value = AppTab.PRACTICE
        val newFilter = _practiceState.value.filter.copy(
            questionType = questionType,
            topic = "综合随机"
        )
        _practiceState.update {
            it.copy(filter = newFilter, filterChangedNotice = false)
        }
        invalidatePrefetch()
        regenerateDrillNow()
    }

    private fun updateFilter(transform: (FilterState) -> FilterState) {
        val current = _practiceState.value.filter
        val updated = transform(current)
        if (updated == current) return
        _practiceState.update {
            it.copy(
                filter = updated,
                filterChangedNotice = true,
                prefetchStatus = PrefetchStatus.IDLE
            )
        }
        invalidatePrefetch()
        triggerBackgroundPrefetch(updated)
    }

    fun selectOption(label: String) {
        if (_practiceState.value.isSubmitted) return
        _practiceState.update { it.copy(selectedOptionLabel = label) }
    }

    fun updateUserSummary(summary: String) {
        if (_practiceState.value.isSubmitted) return
        _practiceState.update { it.copy(userSummary = summary) }
    }

    fun submitAnswer() {
        val state = _practiceState.value
        val selected = state.selectedOptionLabel ?: return
        if (state.isSubmitted) return

        stopTimer()
        val drill = state.currentDrill
        val chosenOption = drill.options.firstOrNull { it.label == selected }
        val isCorrect = chosenOption?.isCorrect == true
        val summaryText = if (state.filter.deepReadingMode) state.userSummary.trim() else ""

        _practiceState.update {
            it.copy(
                isSubmitted = true,
                isCorrect = isCorrect,
                isEvaluatingSummary = summaryText.isNotEmpty(),
                summaryError = null
            )
        }

        viewModelScope.launch {
            repository.saveAttempt(
                drill = drill,
                selectedOptionLabel = selected,
                isCorrect = isCorrect,
                timeSpentSeconds = state.elapsedSeconds,
                userSummary = summaryText,
                aiSummaryFeedback = "",
                isBookmarked = state.isBookmarked
            )
        }

        if (summaryText.isNotEmpty()) {
            evaluateSummaryWithAi(drill, summaryText)
        }

        // Ensure next drill is being prefetched if not already ready.
        if (prefetchedDrill == null && prefetchJob?.isActive != true) {
            triggerBackgroundPrefetch(state.filter)
        }
    }

    fun retrySummaryEvaluation() {
        val state = _practiceState.value
        val summaryText = state.userSummary.trim()
        if (!state.isSubmitted || summaryText.isEmpty()) return
        evaluateSummaryWithAi(state.currentDrill, summaryText)
    }

    private fun evaluateSummaryWithAi(drill: MicroDrill, summaryText: String) {
        viewModelScope.launch {
            _practiceState.update { it.copy(isEvaluatingSummary = true, summaryError = null) }
            try {
                val correctText = drill.options.firstOrNull { it.isCorrect }?.text.orEmpty()
                val feedback = aiService.evaluateUserSummary(
                    passage = drill.passage,
                    questionStem = drill.questionStem,
                    correctOptionText = correctText,
                    userSummary = summaryText
                )
                _practiceState.update {
                    if (it.currentDrill.id == drill.id) {
                        it.copy(
                            aiSummaryFeedback = feedback,
                            isEvaluatingSummary = false,
                            summaryError = null
                        )
                    } else {
                        it
                    }
                }
                repository.updateSummaryFeedback(drill.id, feedback)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Summary evaluation timed out", e)
                _practiceState.update {
                    it.copy(
                        isEvaluatingSummary = false,
                        summaryError = "AI 点评超时，请点击重试。"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Summary evaluation failed", e)
                _practiceState.update {
                    it.copy(
                        isEvaluatingSummary = false,
                        summaryError = e.localizedMessage ?: "AI 点评暂时不可用，请重试。"
                    )
                }
            }
        }
    }

    fun toggleCurrentBookmark() {
        val state = _practiceState.value
        val newBookmark = !state.isBookmarked
        _practiceState.update { it.copy(isBookmarked = newBookmark) }

        viewModelScope.launch {
            if (state.isSubmitted) {
                repository.setBookmarked(state.currentDrill.id, newBookmark)
            } else {
                // Allow bookmarking even before submitting by saving a snapshot record if bookmarked
                if (newBookmark) {
                    repository.saveAttempt(
                        drill = state.currentDrill,
                        selectedOptionLabel = state.selectedOptionLabel ?: "",
                        isCorrect = false,
                        timeSpentSeconds = state.elapsedSeconds,
                        userSummary = state.userSummary.trim(),
                        aiSummaryFeedback = state.aiSummaryFeedback,
                        isBookmarked = true
                    )
                }
            }
        }
    }

    fun toggleHistoryBookmark(item: DrillHistoryItem) {
        val newBookmark = !item.isBookmarked
        viewModelScope.launch {
            repository.setBookmarked(item.drillId, newBookmark)
            if (_reviewDetailItem.value?.drillId == item.drillId) {
                _reviewDetailItem.update { it?.copy(isBookmarked = newBookmark) }
            }
            if (_practiceState.value.currentDrill.id == item.drillId) {
                _practiceState.update { it.copy(isBookmarked = newBookmark) }
            }
        }
    }

    fun toggleVocab(item: KeyVocabItem, sourceTopic: String) {
        val isSaved = savedVocabTerms.value.contains(item.term.trim().lowercase())
        viewModelScope.launch {
            if (isSaved) {
                repository.removeVocab(item.term)
            } else {
                repository.saveVocab(item, sourceTopic)
            }
        }
    }

    fun deleteSavedVocab(term: String) {
        viewModelScope.launch {
            repository.removeVocab(term)
        }
    }

    fun exportVocabMarkdown(): String {
        return repository.exportVocabAsMarkdown(vocabList.value)
    }

    fun nextDrill() {
        val filter = _practiceState.value.filter

        // 1. Prefer an already prefetched AI drill that matches current filters!
        val cached = prefetchedDrill
        if (cached != null && matchesFilter(prefetchedForFilter, filter)) {
            prefetchedDrill = null
            prefetchedForFilter = null
            displayNewDrill(cached)
            triggerBackgroundPrefetch(filter)
            return
        }

        // 2. Otherwise check if a built-in starter drill matches current filters for zero-wait flow!
        val matchingStarter = takeMatchingStarter(filter)
        if (matchingStarter != null) {
            displayNewDrill(matchingStarter)
            if (prefetchJob?.isActive != true) {
                triggerBackgroundPrefetch(filter)
            }
            return
        }

        // 3. Otherwise wait for in-flight prefetch or generate fresh via Gemini!
        regenerateDrillNow()
    }

    fun regenerateDrillNow() {
        val filter = _practiceState.value.filter
        loadJob?.cancel()
        prefetchJob?.cancel()
        prefetchedDrill = null
        prefetchedForFilter = null

        loadJob = viewModelScope.launch {
            _practiceState.update {
                it.copy(
                    isLoadingNextDrill = true,
                    generationError = null,
                    filterChangedNotice = false,
                    prefetchStatus = PrefetchStatus.IDLE
                )
            }
            try {
                val generated = aiService.generateDrill(filter, recentStems)
                displayNewDrill(generated)
                triggerBackgroundPrefetch(filter)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Drill generation timed out", e)
                _practiceState.update {
                    it.copy(
                        isLoadingNextDrill = false,
                        generationError = "生成新题超时（网络较慢），请点击重试。"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Drill generation failed", e)
                _practiceState.update {
                    it.copy(
                        isLoadingNextDrill = false,
                        generationError = e.localizedMessage ?: "AI 出题失败，请检查网络或稍后重试。"
                    )
                }
            }
        }
    }

    private fun displayNewDrill(drill: MicroDrill) {
        recentStems.add(drill.questionStem)
        if (recentStems.size > 12) recentStems.removeAt(0)

        _practiceState.update { state ->
            state.copy(
                currentDrill = drill,
                selectedOptionLabel = null,
                isSubmitted = false,
                isCorrect = false,
                isBookmarked = false,
                elapsedSeconds = 0,
                userSummary = "",
                aiSummaryFeedback = "",
                isEvaluatingSummary = false,
                summaryError = null,
                isLoadingNextDrill = false,
                generationError = null,
                filterChangedNotice = false
            )
        }
        startTimer()
    }

    private fun triggerBackgroundPrefetch(filter: FilterState) {
        prefetchJob?.cancel()
        prefetchJob = viewModelScope.launch {
            _practiceState.update { it.copy(prefetchStatus = PrefetchStatus.PREFETCHING) }
            try {
                val drill = aiService.generateDrill(filter, recentStems)
                if (matchesFilter(filter, _practiceState.value.filter)) {
                    prefetchedDrill = drill
                    prefetchedForFilter = filter
                    _practiceState.update { it.copy(prefetchStatus = PrefetchStatus.READY) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Background prefetch failed (will retry on demand)", e)
                _practiceState.update { it.copy(prefetchStatus = PrefetchStatus.FAILED) }
            }
        }
    }

    private fun invalidatePrefetch() {
        prefetchJob?.cancel()
        prefetchedDrill = null
        prefetchedForFilter = null
    }

    private fun matchesFilter(a: FilterState?, b: FilterState): Boolean {
        if (a == null) return false
        return a.questionType == b.questionType &&
            a.topic == b.topic &&
            a.difficulty == b.difficulty
    }

    private fun takeMatchingStarter(filter: FilterState): MicroDrill? {
        val index = starterQueue.indexOfFirst { starter ->
            val typeOk = filter.questionType == "综合随机" || starter.questionType == filter.questionType
            val topicOk = filter.topic == "综合随机" || starter.topic == filter.topic
            val diffOk = starter.difficulty == filter.difficulty ||
                (filter.questionType == "综合随机" && filter.topic == "综合随机")
            typeOk && topicOk && diffOk
        }
        if (index < 0) return null
        val item = starterQueue[index]
        starterQueue.removeAt(index)
        return item
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                if (!_practiceState.value.isSubmitted && !_practiceState.value.isLoadingNextDrill) {
                    _practiceState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        prefetchJob?.cancel()
        loadJob?.cancel()
    }
}
