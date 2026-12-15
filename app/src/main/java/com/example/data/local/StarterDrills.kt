package com.example.data.local

import com.example.model.DrillOption
import com.example.model.KeyVocabItem
import com.example.model.MicroDrill
import com.example.model.SentenceAnalysis

object StarterDrills {
    val all: List<MicroDrill> = listOf(
        MicroDrill(
            id = "starter-ai-hiring-01",
            topic = "科技与AI伦理",
            questionType = "转折推理",
            difficulty = "进阶档",
            passage = "On paper, algorithmic screening promises to purge human prejudice from corporate recruitment. In practice, however, training models on historical hiring logs often does less to level the playing field than to launder past inequities under a veneer of mathematical neutrality. When an enterprise deploys such software without auditing its baseline data, the system merely codifies old gatekeeping habits—making bias harder to spot precisely because it wears an objective mask. Reformers therefore argue that fairer hiring hinges not on abandoning automation altogether, but on subjecting its training benchmarks to public scrutiny.",
            targetPhrase = "",
            evidenceQuote = "the system merely codifies old gatekeeping habits—making bias harder to spot precisely because it wears an objective mask.",
            questionStem = "According to the passage, unexamined algorithmic screening is problematic mainly because it ______.",
            options = listOf(
                DrillOption(
                    label = "A",
                    text = "conceals entrenched discrimination behind an aura of scientific impartiality",
                    isCorrect = true,
                    trapType = "正确答案（同义改写）",
                    explanation = "深度同义替换原文：conceals entrenched discrimination 对应 codifies old gatekeeping habits / making bias harder to spot；behind an aura of scientific impartiality 精准对应 under a veneer of mathematical neutrality 与 wears an objective mask。"
                ),
                DrillOption(
                    label = "B",
                    text = "eliminates all human involvement from the corporate recruitment process",
                    isCorrect = false,
                    trapType = "过度绝对化",
                    explanation = "原文首句仅说算法筛选在理论上承诺清除偏见，并未提及“彻底消除所有人类参与”，all 属于典型的绝对化干扰。"
                ),
                DrillOption(
                    label = "C",
                    text = "forces enterprises to abandon automated tools in favor of manual audits",
                    isCorrect = false,
                    trapType = "否定改肯定",
                    explanation = "末句明确使用 not on abandoning automation altogether, but on... 否定“彻底放弃自动化”，本项把被否定的内容篡改为肯定结果，是考研高频陷阱。"
                ),
                DrillOption(
                    label = "D",
                    text = "prevents historical hiring logs from being accessed by outside reformers",
                    isCorrect = false,
                    trapType = "偷换概念",
                    explanation = "原文是呼吁让训练基准接受公众审查（subjecting its training benchmarks to public scrutiny），并未说算法本身“阻止外部改革者获取历史记录”。"
                )
            ),
            sentenceBreakdown = listOf(
                SentenceAnalysis(
                    en = "On paper, algorithmic screening promises to purge human prejudice from corporate recruitment.",
                    zh = "从理论上讲，算法筛选有望将人为偏见从企业招聘中彻底清除。",
                    logicTag = "让步铺垫",
                    syntaxNote = "On paper... 为考研经典让步标志，预示后文必有转折；purge A from B 表示“从 B 中清除 A”。"
                ),
                SentenceAnalysis(
                    en = "In practice, however, training models on historical hiring logs often does less to level the playing field than to launder past inequities under a veneer of mathematical neutrality.",
                    zh = "然而在实践中，基于历史招聘日志训练出的模型往往无助于营造公平竞争环境，反倒是在“数学中立”的外衣下为过往的不公洗白。",
                    logicTag = "核心转折",
                    syntaxNote = "less A than B（与其说 A 不如说 B）是考研英语一超高频比较转折句型，语义重心在 than 之后的 launder past inequities。"
                ),
                SentenceAnalysis(
                    en = "When an enterprise deploys such software without auditing its baseline data, the system merely codifies old gatekeeping habits—making bias harder to spot precisely because it wears an objective mask.",
                    zh = "当企业在未审查基线数据的情况下部署此类软件时，系统不过是将旧有的把关习气制度化——恰恰因为它戴着客观的面具，偏见反而更难被察觉。",
                    logicTag = "破折号点题",
                    syntaxNote = "破折号后现在分词短语 making... 作结果状语，precisely because 强调“客观伪装使偏见更隐蔽”，直接锁定题干答案。"
                ),
                SentenceAnalysis(
                    en = "Reformers therefore argue that fairer hiring hinges not on abandoning automation altogether, but on subjecting its training benchmarks to public scrutiny.",
                    zh = "因此，改革派认为更公平的招聘并不取决于彻底抛弃自动化，而在于将其训练基准置于公众监督之下。",
                    logicTag = "对策结论",
                    syntaxNote = "hinge not on A, but on B（不取决于 A 而在于 B）构成明确取舍；subject A to B 意为“使 A 接受 B”。"
                )
            ),
            keyVocab = listOf(
                KeyVocabItem(
                    term = "on paper",
                    meaning = "在理论上；纸面上（暗含与现实相反）",
                    note = "考研阅读高频让步短语，常与 in practice / in reality 形成强对比。"
                ),
                KeyVocabItem(
                    term = "launder",
                    meaning = "（熟词僻义）为……洗白；掩饰",
                    note = "基础义为“洗衣服”，在社科政经语境中常引申为“洗钱”或“将不良行为合法化/漂白”。"
                ),
                KeyVocabItem(
                    term = "veneer",
                    meaning = "伪装；华而不实的外表",
                    note = "under a veneer of... 表示“在……的假象/外衣掩盖下”，与后文 objective mask 形成同义呼应。"
                ),
                KeyVocabItem(
                    term = "codify",
                    meaning = "将……编成法典；使制度化、固化",
                    note = "此处并非法律编纂，而是指算法把原本隐性的歧视习惯固化成系统规则。"
                )
            ),
            isStarter = true
        ),
        MicroDrill(
            id = "starter-esg-greenhushing-02",
            topic = "商业与经济",
            questionType = "语境词义",
            difficulty = "进阶档",
            passage = "For nearly a decade, multinational corporations eagerly broadcast ambitious climate pledges to win over conscientious investors. Lately, however, a quieter strategy has gained traction: executives still file sustainability disclosures where regulators demand them, yet deliberately keep those targets out of press releases. Critics warn that this retreat into silence does little to paper over the cracks in corporate supply chains; rather, it signals a reluctance to be held accountable when lofty promises collide with quarterly profit targets. Transparency, it turns out, loses its charm the moment scrutiny acquires legal teeth.",
            targetPhrase = "paper over the cracks",
            evidenceQuote = "Critics warn that this retreat into silence does little to paper over the cracks in corporate supply chains; rather, it signals a reluctance to be held accountable when lofty promises collide with quarterly profit targets.",
            questionStem = "The phrase \"paper over the cracks\" in the passage most probably means ______.",
            options = listOf(
                DrillOption(
                    label = "A",
                    text = "conceal underlying structural flaws without truly resolving them",
                    isCorrect = true,
                    trapType = "正确答案（语境引申）",
                    explanation = "根据句意，企业从高调宣传转向沉默（retreat into silence），批评者指出这无助于掩盖供应链中深层问题（cracks）；结合分号后 rather 引导的递进解释，选 A 最贴合“粉饰太平、掩盖隐患”的语境义。"
                ),
                DrillOption(
                    label = "B",
                    text = "publish exhaustive environmental reports to satisfy global regulators",
                    isCorrect = false,
                    trapType = "望文生义",
                    explanation = "把 paper 机械联想成“书面报告/发表文件”，忽略了习语整体比喻义，且与前句“刻意不发新闻稿”的语境不符。"
                ),
                DrillOption(
                    label = "C",
                    text = "sever financial ties with suppliers that fail sustainability audits",
                    isCorrect = false,
                    trapType = "无中生有",
                    explanation = "原文未提及“切断与不合格供应商的财务联系”，属于脱离语境的过度脑补。"
                ),
                DrillOption(
                    label = "D",
                    text = "reconcile long-term ecological goals with short-term profit margins",
                    isCorrect = false,
                    trapType = "偷换逻辑",
                    explanation = "后文说的是当宏大承诺与季度利润冲突时，企业不愿被追责，而非“调和二者矛盾”。"
                )
            ),
            sentenceBreakdown = listOf(
                SentenceAnalysis(
                    en = "For nearly a decade, multinational corporations eagerly broadcast ambitious climate pledges to win over conscientious investors.",
                    zh = "近十年来，跨国公司热衷于大肆宣扬雄心勃勃的气候承诺，以赢得有环保意识的投资者青睐。",
                    logicTag = "背景铺垫",
                    syntaxNote = "broadcast 在此处为动词，意为“广泛宣扬”；win over 表示“争取到……的支持”。"
                ),
                SentenceAnalysis(
                    en = "Lately, however, a quieter strategy has gained traction: executives still file sustainability disclosures where regulators demand them, yet deliberately keep those targets out of press releases.",
                    zh = "然而近来，一种更为低调的策略逐渐流行：高管们仍会在监管机构要求时提交可持续发展披露文件，却刻意将这些目标排除在新闻稿之外。",
                    logicTag = "现象转折",
                    syntaxNote = "gain traction（获得认可/流行起来）为外刊高频词块；冒号后用 still... yet... 精准刻画“合规披露但拒绝宣传”的“漂绿沉默”现象。"
                ),
                SentenceAnalysis(
                    en = "Critics warn that this retreat into silence does little to paper over the cracks in corporate supply chains; rather, it signals a reluctance to be held accountable when lofty promises collide with quarterly profit targets.",
                    zh = "批评者警告称，这种退回沉默的做法无助于掩盖企业供应链中的深层裂痕；相反，它暴露了当宏大承诺与季度利润目标发生冲突时，企业不愿被追责的心态。",
                    logicTag = "考点聚焦",
                    syntaxNote = "does little to... 构成弱否定；分号加 rather 引出对前句本质的揭示，为推断 paper over the cracks 的词义提供关键语义线索。"
                ),
                SentenceAnalysis(
                    en = "Transparency, it turns out, loses its charm the moment scrutiny acquires legal teeth.",
                    zh = "事实证明，一旦审查具备了法律约束力，“透明度”便瞬间失去了它的魅力。",
                    logicTag = "讽刺收束",
                    syntaxNote = "it turns out 作插入语增强反讽语气；the moment 引导时间状语从句；acquire legal teeth 为生动比喻，意为“拥有法律强制力”。"
                )
            ),
            keyVocab = listOf(
                KeyVocabItem(
                    term = "gain traction",
                    meaning = "逐渐获得认可、流行起来、产生影响力",
                    note = "《经济学人》极高频商业短语，常替代 become popular。"
                ),
                KeyVocabItem(
                    term = "paper over the cracks",
                    meaning = "掩盖裂痕；粉饰太平（治标不治本）",
                    note = "英语一语境词义题最爱考查的形象习语，字面义为“用墙纸糊住裂缝”。"
                ),
                KeyVocabItem(
                    term = "legal teeth",
                    meaning = "法律约束力；强制执行力",
                    note = "teeth 在外刊中常喻指政策或规则的“威慑力/实效”（如 a watchdog without teeth）。"
                )
            ),
            isStarter = true
        ),
        MicroDrill(
            id = "starter-nordic-reading-03",
            topic = "教育与文化",
            questionType = "例证目的",
            difficulty = "热身档",
            passage = "For years, school districts treated tablets as an automatic upgrade to literacy instruction, assuming that interactive screens would naturally deepen student engagement. Yet recent decisions by several Nordic education ministries to reinvest in printed textbooks tell a more sobering story. Cognitive researchers find that adolescents recall complex arguments less accurately from screens—not because digital text is inherently unreadable, but because devices prime readers for rapid skimming rather than sustained reflection. The Nordic reversal thus serves as a timely reminder that pedagogical tools should be judged by how minds actually absorb ideas, not by how modern the hardware looks.",
            targetPhrase = "",
            evidenceQuote = "The Nordic reversal thus serves as a timely reminder that pedagogical tools should be judged by how minds actually absorb ideas, not by how modern the hardware looks.",
            questionStem = "The author mentions the Nordic education ministries' recent decisions primarily to ______.",
            options = listOf(
                DrillOption(
                    label = "A",
                    text = "illustrate that educational technology should be evaluated by learning outcomes rather than novelty",
                    isCorrect = true,
                    trapType = "正确答案（论点对应）",
                    explanation = "例证题黄金法则：例子本身不重要，看例子前后支撑的观点。末句 thus serves as a timely reminder that... 直接点明北欧回归纸质书是为了说明教学工具应以大脑实际吸收效果而非硬件新潮程度来评判。"
                ),
                DrillOption(
                    label = "B",
                    text = "prove that digital screens make academic texts completely unreadable for teenagers",
                    isCorrect = false,
                    trapType = "否定改肯定",
                    explanation = "原文破折号后明确写着 not because digital text is inherently unreadable，直接否定了“屏幕本身不可读”的说法。"
                ),
                DrillOption(
                    label = "C",
                    text = "show that Nordic schools lack sufficient funding to maintain classroom tablets",
                    isCorrect = false,
                    trapType = "无中生有",
                    explanation = "文中只说北欧重新投资纸质教材，完全未提及“资金不足以维护平板电脑”。"
                ),
                DrillOption(
                    label = "D",
                    text = "argue that traditional print textbooks should permanently replace all digital devices",
                    isCorrect = false,
                    trapType = "过度绝对化",
                    explanation = "作者主张根据实际认知吸收效果评估工具，而非呼吁“永久取代所有数字设备”，permanently 与 all 均过度引申。"
                )
            ),
            sentenceBreakdown = listOf(
                SentenceAnalysis(
                    en = "For years, school districts treated tablets as an automatic upgrade to literacy instruction, assuming that interactive screens would naturally deepen student engagement.",
                    zh = "多年来，各学区都将平板电脑视为读写教学的天然升级，以为交互式屏幕自然会加深学生的投入度。",
                    logicTag = "传统误区",
                    syntaxNote = "assuming that... 为现在分词作伴随状语，交代过去盲目推崇数字设备的前提假设。"
                ),
                SentenceAnalysis(
                    en = "Yet recent decisions by several Nordic education ministries to reinvest in printed textbooks tell a more sobering story.",
                    zh = "然而，多个北欧国家教育部近期重新投资纸质教科书的决定，却道出了一个更发人深省的事实。",
                    logicTag = "引出例证",
                    syntaxNote = "Yet 引导强转折；sobering（令人清醒的、发人深省的）隐含作者对盲目数字化持审慎反思态度。"
                ),
                SentenceAnalysis(
                    en = "Cognitive researchers find that adolescents recall complex arguments less accurately from screens—not because digital text is inherently unreadable, but because devices prime readers for rapid skimming rather than sustained reflection.",
                    zh = "认知研究人员发现，青少年从屏幕上回忆复杂论点时的准确度更低——这并非因为数字文本本身难以阅读，而是因为电子设备会诱导读者快速浏览，而非持续深入思考。",
                    logicTag = "机理解释",
                    syntaxNote = "not because... but because... 为考研必考因果辨析结构，prime sb. for sth. 意为“使某人做好心理准备/诱导某人倾向于……”。"
                ),
                SentenceAnalysis(
                    en = "The Nordic reversal thus serves as a timely reminder that pedagogical tools should be judged by how minds actually absorb ideas, not by how modern the hardware looks.",
                    zh = "因此，北欧的这一转向及时提醒我们：评判教学工具的标准应是大脑实际吸收思想的效果，而非硬件看起来有多现代。",
                    logicTag = "例证落脚点",
                    syntaxNote = "thus serves as a timely reminder that... 直接揭示整段例证目的，是例证题的“题眼句”。"
                )
            ),
            keyVocab = listOf(
                KeyVocabItem(
                    term = "sobering",
                    meaning = "发人深省的；令人清醒的",
                    note = "源于 sober（清醒的），外刊中常修饰 reality / story / reminder，表达打破乐观幻想的冷静反思。"
                ),
                KeyVocabItem(
                    term = "prime",
                    meaning = "（熟词僻义）诱导；使预先倾向于；为……做准备",
                    note = "作动词时高频用于心理学与认知科学语境：prime readers for rapid skimming（使读者习惯于快速扫读）。"
                ),
                KeyVocabItem(
                    term = "pedagogical",
                    meaning = "教学法的；教育学的",
                    note = "考研教育类阅读核心高频词，与 educational / instructional 构成同义替换链。"
                )
            ),
            isStarter = true
        )
    )
}
