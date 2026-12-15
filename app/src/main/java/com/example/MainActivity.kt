package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.AppTab
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.VocabScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft
import com.example.ui.theme.SnippetReadTheme
import com.example.viewmodel.SnippetReadViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Enable full edge-to-edge editorial paper chrome.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        setContent {
            SnippetReadTheme {
                SnippetReadApp()
            }
        }
    }
}

private fun AppTab.selectedIcon(): ImageVector = when (this) {
    AppTab.PRACTICE -> Icons.AutoMirrored.Filled.MenuBook
    AppTab.REVIEW -> Icons.Filled.Bookmark
    AppTab.VOCAB -> Icons.Filled.Translate
    AppTab.STATS -> Icons.Filled.BarChart
}

private fun AppTab.unselectedIcon(): ImageVector = when (this) {
    AppTab.PRACTICE -> Icons.AutoMirrored.Outlined.MenuBook
    AppTab.REVIEW -> Icons.Outlined.BookmarkBorder
    AppTab.VOCAB -> Icons.Outlined.Translate
    AppTab.STATS -> Icons.Outlined.BarChart
}

@Composable
fun SnippetReadApp(
    viewModel: SnippetReadViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val vocabList by viewModel.vocabList.collectAsStateWithLifecycle()
    val savedVocabTerms by viewModel.savedVocabTerms.collectAsStateWithLifecycle()
    val questionTypeStats by viewModel.questionTypeStats.collectAsStateWithLifecycle()
    val reviewDetailItem by viewModel.reviewDetailItem.collectAsStateWithLifecycle()

    val reviewCount = historyList.count { !it.isCorrect || it.isBookmarked }
    val completedCount = historyList.count { it.selectedOptionLabel.isNotBlank() }

    if (selectedTab != AppTab.PRACTICE && reviewDetailItem == null) {
        BackHandler {
            viewModel.selectTab(AppTab.PRACTICE)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
    ) {
        val useNavRail = maxWidth >= 720.dp

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = CardSurface,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    Spacer(modifier = Modifier.weight(0.15f))
                    AppTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        val badgeCount = when (tab) {
                            AppTab.REVIEW -> reviewCount
                            AppTab.VOCAB -> vocabList.size
                            else -> 0
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                TabIconWithBadge(
                                    icon = if (selected) tab.selectedIcon() else tab.unselectedIcon(),
                                    label = tab.label,
                                    badgeCount = badgeCount
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = RacingGreen,
                                selectedTextColor = RacingGreen,
                                indicatorColor = RacingGreenSoft,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                VerticalDivider(color = HairlineBorder)
                Scaffold(
                    containerColor = PaperBackground,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        EditorialMasthead(completedCount = completedCount)
                    }
                ) { innerPadding ->
                    CenteredEditorialHost(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        MainTabContent(
                            selectedTab = selectedTab,
                            viewModel = viewModel,
                            practiceState = practiceState,
                            historyList = historyList,
                            vocabList = vocabList,
                            savedVocabTerms = savedVocabTerms,
                            questionTypeStats = questionTypeStats,
                            reviewDetailItem = reviewDetailItem
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = PaperBackground,
                topBar = {
                    EditorialMasthead(completedCount = completedCount)
                },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = CardSurface,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                val badgeCount = when (tab) {
                                    AppTab.REVIEW -> reviewCount
                                    AppTab.VOCAB -> vocabList.size
                                    else -> 0
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            icon = if (selected) tab.selectedIcon() else tab.unselectedIcon(),
                                            label = tab.label,
                                            badgeCount = badgeCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = RacingGreen,
                                        selectedTextColor = RacingGreen,
                                        indicatorColor = RacingGreenSoft,
                                        unselectedIconColor = InkSecondary,
                                        unselectedTextColor = InkSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                CenteredEditorialHost(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    MainTabContent(
                        selectedTab = selectedTab,
                        viewModel = viewModel,
                        practiceState = practiceState,
                        historyList = historyList,
                        vocabList = vocabList,
                        savedVocabTerms = savedVocabTerms,
                        questionTypeStats = questionTypeStats,
                        reviewDetailItem = reviewDetailItem
                    )
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = RacingGreen,
                    contentColor = CardSurface
                ) {
                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}

@Composable
private fun EditorialMasthead(completedCount: Int) {
    Surface(
        color = CardSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 24.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(RacingGreen)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SnippetRead",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MerriweatherFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = InkPrimary
                        )
                        Text(
                            text = "考研英语一微精读",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RacingGreenSoft
                ) {
                    Text(
                        text = "已精读 $completedCount 篇",
                        style = MaterialTheme.typography.labelMedium,
                        color = RacingGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
        }
    }
}

@Composable
private fun CenteredEditorialHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 760.dp)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
private fun MainTabContent(
    selectedTab: AppTab,
    viewModel: SnippetReadViewModel,
    practiceState: com.example.viewmodel.PracticeUiState,
    historyList: List<com.example.model.DrillHistoryItem>,
    vocabList: List<com.example.model.SavedVocabItem>,
    savedVocabTerms: Set<String>,
    questionTypeStats: List<com.example.model.QuestionTypeStat>,
    reviewDetailItem: com.example.model.DrillHistoryItem?
) {
    when (selectedTab) {
        AppTab.PRACTICE -> PracticeScreen(
            state = practiceState,
            savedVocabTerms = savedVocabTerms,
            onQuestionTypeChange = viewModel::updateQuestionTypeFilter,
            onTopicChange = viewModel::updateTopicFilter,
            onDifficultyChange = viewModel::updateDifficultyFilter,
            onDeepReadingToggle = viewModel::toggleDeepReadingMode,
            onSelectOption = viewModel::selectOption,
            onSummaryChange = viewModel::updateUserSummary,
            onSubmitAnswer = viewModel::submitAnswer,
            onRetrySummaryEvaluation = viewModel::retrySummaryEvaluation,
            onToggleBookmark = viewModel::toggleCurrentBookmark,
            onToggleVocab = { vocab ->
                viewModel.toggleVocab(vocab, practiceState.currentDrill.topic)
            },
            onNextDrill = viewModel::nextDrill,
            onRegenerateDrill = viewModel::regenerateDrillNow
        )

        AppTab.REVIEW -> ReviewScreen(
            historyList = historyList,
            detailItem = reviewDetailItem,
            savedVocabTerms = savedVocabTerms,
            onOpenDetail = viewModel::openReviewDetail,
            onCloseDetail = viewModel::closeReviewDetail,
            onToggleBookmark = viewModel::toggleHistoryBookmark,
            onToggleVocab = viewModel::toggleVocab,
            onGoPractice = { viewModel.selectTab(AppTab.PRACTICE) }
        )

        AppTab.VOCAB -> VocabScreen(
            vocabList = vocabList,
            onDeleteVocab = viewModel::deleteSavedVocab,
            onExportMarkdown = viewModel::exportVocabMarkdown,
            onGoPractice = { viewModel.selectTab(AppTab.PRACTICE) }
        )

        AppTab.STATS -> StatsScreen(
            historyList = historyList,
            questionTypeStats = questionTypeStats,
            savedVocabCount = vocabList.size,
            onPracticeQuestionType = viewModel::practiceSpecificQuestionType,
            onOpenReviewItem = { item ->
                viewModel.openReviewDetail(item)
                viewModel.selectTab(AppTab.REVIEW)
            },
            onGoPractice = { viewModel.selectTab(AppTab.PRACTICE) }
        )
    }
}
