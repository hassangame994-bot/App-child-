package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class CurriculumMonth(
    val number: Int,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val accent: Color,
    val range: IntRange
) {
    MONTH_1(
        number = 1,
        titleAr = "الشهر ١: الإيمان والأدب وبسم الله",
        titleEn = "Month 1: Faith & Good Manners",
        subtitleAr = "الأصول الثلاثة • الحروف العربية • أذكار اليوم",
        subtitleEn = "Foundations • Arabic letters • Daily adhkar",
        accent = NoorTeal,
        range = 1..30
    ),
    MONTH_2(
        number = 2,
        titleAr = "الشهر ٢: الأنبياء والأخلاق والتفكير",
        titleEn = "Month 2: Prophets, Ethics & Logic",
        subtitleAr = "قصص الأنبياء • أحاديث صحيحة • الحروف الإنجليزية",
        subtitleEn = "Prophets • Sahih Hadith • English letters",
        accent = NoorOcean,
        range = 31..60
    ),
    MONTH_3(
        number = 3,
        titleAr = "الشهر ٣: العلوم والقيم والإبداع",
        titleEn = "Month 3: Science, Values & Mastery",
        subtitleAr = "علوم وطبيعة • برمجة وألغاز • وسام التخرج",
        subtitleEn = "Science • Coding & patterns • Day-90 trophy",
        accent = NoorCoral,
        range = 61..90
    )
}

enum class DailyMiniLessonKind {
    FOUNDATION,
    HADITH,
    SCIENCE,
    NATURE,
    DHIKR
}

data class DailyMiniLesson(
    val kind: DailyMiniLessonKind,
    val badgeAr: String,
    val badgeEn: String,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val citationAr: String = "",
    val citationEn: String = "",
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val sceneKey: String,
    val accent: Color
)

data class DayPlan90(
    val dayNumber: Int,
    val month: CurriculumMonth,
    val goalAr: String,
    val goalEn: String,
    val tomorrowAr: String,
    val tomorrowEn: String,
    val miniLesson: DailyMiniLesson,
    val words: List<DailyWordItem>,
    val matchTargetIndex: Int,
    val storyId: String,
    val situationIndex: Int,
    val patternIndex: Int,
    val coloringIndex: Int,
    val nasheedIndex: Int,
    val useColoringStation: Boolean
)

/**
 * Complete, progressive, non-repeating 90-day early childhood curriculum.
 * Every day pairs a concrete learning objective with 5 active mastery-gated stations
 * so children genuinely listen, think, decide, match, and create instead of tapping Next.
 */
object Curriculum90Days {

    const val TOTAL_DAYS = 90

    private val extendedWordBank: List<DailyWordItem> = listOf(
        DailyWordItem("lion", "أَسَدٌ", "Lion", "أَسَدٌ! مَا أَشْجَعَ خَلْقَ اللَّه!", "Lion! What a strong creature!"),
        DailyWordItem("apple", "تُفَّاحَةٌ", "Apple", "تُفَّاحَةٌ! نَقُولُ بِسْمِ اللَّهِ قَبْلَ الْأَكْل!", "Apple! Say Bismillah before eating!"),
        DailyWordItem("sun", "شَمْسٌ", "Sun", "شَمْسٌ! الْحَمْدُ لِلَّهِ عَلَى النُّورِ وَالدِّفْء!", "Sun! Alhamdulillah for warmth and light!"),
        DailyWordItem("rabbit", "أَرْنَبٌ", "Rabbit", "أَرْنَبٌ لَطِيفٌ يَقْفِزُ فِي الْحَدِيقَة!", "Cute rabbit hopping in the garden!"),
        DailyWordItem("fish", "سَمَكَةٌ", "Fish", "سَمَكَةٌ تَسْبَحُ بِحُرِّيَّةٍ فِي الْمَاء!", "Fish swimming freely in the water!"),
        DailyWordItem("moon", "قَمَرٌ", "Moon", "قَمَرٌ يُنِيرُ السَّمَاءَ لَيْلاً!", "Moon shining brightly at night!"),
        DailyWordItem("star", "نَجْمَةٌ", "Star", "نَجْمَةٌ ذَهَبِيَّةٌ تَتَلَأْلَأُ فِي السَّمَاء!", "Golden star twinkling in the sky!"),
        DailyWordItem("bee", "نَحْلَةٌ", "Bee", "نَحْلَةٌ نَشِيطَةٌ تَصْنَعُ الْعَسَل!", "Busy bee making sweet honey!"),
        DailyWordItem("flower", "وَرْدَةٌ", "Flower", "وَرْدَةٌ جَمِيلَةٌ... مَا شَاءَ اللَّه!", "Beautiful flower! MashaAllah!"),
        DailyWordItem("butterfly", "فَرَاشَةٌ", "Butterfly", "فَرَاشَةٌ مُلَوَّنَةٌ سُبْحَانَ خَالِقِهَا!", "Colorful butterfly! SubhanAllah!"),
        DailyWordItem("owl", "بُومَةٌ", "Owl", "بُومَةٌ ذَكِيَّةٌ تَرَى جَيِّداً لَيْلاً!", "Clever owl seeing well at night!"),
        DailyWordItem("banana", "مَوْزَةٌ", "Banana", "مَوْزَةٌ لَذِيذَةٌ! الْحَمْدُ لِلَّهِ عَلَى النِّعَم!", "Yummy banana! Alhamdulillah!"),
        DailyWordItem("droplet", "قَطْرَةُ مَاءٍ", "Water Drop", "قَطْرَةُ مَاءٍ نِعْمَةٌ عَظِيمَةٌ لَا نُسْرِفُ فِيهَا!", "Water drop! A blessing we save!"),
        DailyWordItem("panda", "بَانْدَا", "Panda", "بَانْدَا لَطِيفٌ يَأْكُلُ أَوْرَاقَ الْخَيْزُرَان!", "Gentle panda munching bamboo!"),
        DailyWordItem("planet", "كَوْكَبٌ", "Planet", "كَوْكَبٌ يَدُورُ فِي فَضَاءِ اللَّهِ الْوَاسِع!", "Planet spinning in Allah's vast sky!"),
        DailyWordItem("heart", "قَلْبٌ رَحِيمٌ", "Kind Heart", "قَلْبٌ رَحِيمٌ يُحِبُّ مَامَا وَبَابَا!", "Kind heart that loves Mom and Dad!"),
        DailyWordItem("leaf", "وَرَقَةُ شَجَرٍ", "Leaf", "وَرَقَةٌ خَضْرَاءُ تَصْنَعُ الْهَوَاءَ النَّقِيّ!", "Green leaf keeping our air fresh!"),
        DailyWordItem("sun", "صَبَاحُ الْخَيْرِ", "Good Morning", "نَقُولُ السَّلَامُ عَلَيْكُمْ وَصَبَاحَ الْخَيْر!", "We greet everyone with Salam!"),
        DailyWordItem("rabbit", "جَمَلٌ", "Camel", "جَمَلٌ صَبُورٌ يَعِيشُ فِي الصَّحْرَاء!", "Patient camel crossing the desert!"),
        DailyWordItem("fish", "حُوتٌ", "Whale", "حُوتٌ أَزْرَقُ كَبِيرٌ يَسْبَحُ فِي الْمُحِيط!", "Giant blue whale in the ocean!"),
        DailyWordItem("flower", "زَيْتُونٌ", "Olive", "شَجَرَةُ زَيْتُونٍ مُبَارَكَةٌ وَخَضْرَاء!", "Blessed green olive tree!"),
        DailyWordItem("star", "فَانُوسٌ", "Lantern", "فَانُوسٌ مُضِيءٌ يَرْمُزُ لِلْأَمَانَة!", "Glowing lantern reminding us of honesty!"),
        DailyWordItem("apple", "تَمْرٌ", "Dates", "تَمْرٌ حُلْوٌ نَبْدَأُ بِهِ بِاسْمِ اللَّه!", "Sweet dates enjoyed with Bismillah!"),
        DailyWordItem("heart", "عُصْفُورٌ", "Bird", "عُصْفُورٌ صَغِيرٌ نَسْقِيهِ بِرِفْق!", "Little bird we gently give water!"),
        DailyWordItem("moon", "هِلَالٌ", "Crescent", "هِلَالٌ جَمِيلٌ يَبْتَسِمُ فِي السَّمَاء!", "Lovely crescent moon in the night sky!"),
        DailyWordItem("bee", "عَسَلٌ", "Honey", "عَسَلٌ شِفَاءٌ وَنِعْمَةٌ مِنَ اللَّه!", "Honey, a sweet blessing from Allah!"),
        DailyWordItem("planet", "سَحَابَةٌ", "Cloud", "سَحَابَةٌ تَحْمِلُ الْمَطَرَ لِلْأَزْهَار!", "Cloud carrying rain to the flowers!"),
        DailyWordItem("leaf", "حَدِيقَةٌ", "Garden", "حَدِيقَةٌ نَظِيفَةٌ نُحَافِظُ عَلَيْهَا!", "Clean garden we care for together!"),
        DailyWordItem("droplet", "بَحْرٌ", "Sea", "بَحْرٌ وَاسِعٌ... سُبْحَانَ اللَّه!", "Wide calm sea — SubhanAllah!"),
        DailyWordItem("heart", "صَدِيقٌ", "Friend", "صَدِيقٌ صَادِقٌ نُشَارِكُهُ بِفَرَح!", "Honest friend we share with joyfully!")
    )

    private val verifiedHadithIds: List<String> = IslamicContent.sahihHadiths.map { it.id }

    private val storyOrder: List<String> = listOf(
        "story_mama_bismillah",
        "story_truth_lamp",
        "story_kind_stars",
        "story_prophet_nuh",
        "story_prophet_ibrahim",
        "story_prophet_yunus",
        "story_rabbit",
        "story_prophet_adam"
    )

    fun monthForDay(dayNumber: Int): CurriculumMonth = when (dayNumber.coerceIn(1, TOTAL_DAYS)) {
        in 1..30 -> CurriculumMonth.MONTH_1
        in 31..60 -> CurriculumMonth.MONTH_2
        else -> CurriculumMonth.MONTH_3
    }

    fun planForDay(dayNumber: Int): DayPlan90 {
        val day = dayNumber.coerceIn(1, TOTAL_DAYS)
        val month = monthForDay(day)
        val zero = day - 1

        // Pick 3 distinct words progressing through our 30-word bank + letters so days feel fresh
        val wStart = (zero * 3) % extendedWordBank.size
        val dayWords = listOf(
            extendedWordBank[wStart % extendedWordBank.size],
            extendedWordBank[(wStart + 5) % extendedWordBank.size],
            extendedWordBank[(wStart + 11) % extendedWordBank.size]
        ).distinctBy { it.wordEn }.let { list ->
            if (list.size == 3) list else listOf(
                extendedWordBank[zero % extendedWordBank.size],
                extendedWordBank[(zero + 7) % extendedWordBank.size],
                extendedWordBank[(zero + 14) % extendedWordBank.size]
            )
        }

        val miniLesson = buildMiniLesson(day, month)
        val storyId = storyOrder[zero % storyOrder.size]
        val nextGoal = if (day < TOTAL_DAYS) {
            buildMiniLesson(day + 1, monthForDay(day + 1)).let { next ->
                Pair(
                    "اليوم ${day + 1}: ${next.titleAr}",
                    "Day ${day + 1}: ${next.titleEn}"
                )
            }
        } else {
            Pair("أنهيت خطة الـ ٩٠ يوماً! استلم وسام التخرج!", "You mastered all 90 days! Graduation Trophy!")
        }

        return DayPlan90(
            dayNumber = day,
            month = month,
            goalAr = "${miniLesson.badgeAr}: ${miniLesson.titleAr} + 3 كلمات + قصة تفاعلية",
            goalEn = "${miniLesson.badgeEn}: ${miniLesson.titleEn} + 3 words + interactive story",
            tomorrowAr = nextGoal.first,
            tomorrowEn = nextGoal.second,
            miniLesson = miniLesson,
            words = dayWords,
            matchTargetIndex = day % 3,
            storyId = storyId,
            situationIndex = zero % IslamicContent.yesNoSituations.size.coerceAtLeast(1),
            patternIndex = zero % CurriculumContent.patternRounds.size.coerceAtLeast(1),
            coloringIndex = zero % MujtahidContent.coloringTemplates.size.coerceAtLeast(1),
            nasheedIndex = zero % MujtahidContent.voiceNasheeds.size.coerceAtLeast(1),
            useColoringStation = (day % 2 == 1)
        )
    }

    private fun buildMiniLesson(day: Int, month: CurriculumMonth): DailyMiniLesson {
        val zero = day - 1
        return when {
            // Month 1 cycles thoughtfully through Three Foundations + Daily Adhkar + Early Hadiths
            month == CurriculumMonth.MONTH_1 -> when (day % 3) {
                1 -> {
                    val f = MujtahidContent.threeFoundations[zero % MujtahidContent.threeFoundations.size]
                    DailyMiniLesson(
                        kind = DailyMiniLessonKind.FOUNDATION,
                        badgeAr = "الأصول الثلاثة",
                        badgeEn = "Three Foundations",
                        titleAr = f.questionAr,
                        titleEn = f.questionEn,
                        bodyAr = "${f.answerAr} — ${f.storyAr}",
                        bodyEn = "${f.answerEn} — ${f.storyEn}",
                        questionAr = f.questionAr,
                        questionEn = f.questionEn,
                        optionsAr = f.quizOptionsAr,
                        optionsEn = f.quizOptionsEn,
                        correctIndex = f.correctIndex,
                        sceneKey = when (zero % 3) { 0 -> "oasis"; 1 -> "masjid"; else -> "sky" },
                        accent = f.accent
                    )
                }
                2 -> {
                    val d = IslamicContent.dailyAdhkar[zero % IslamicContent.dailyAdhkar.size]
                        val d1 = IslamicContent.dailyAdhkar[(zero + 1) % IslamicContent.dailyAdhkar.size]
                        val d2 = IslamicContent.dailyAdhkar[(zero + 2) % IslamicContent.dailyAdhkar.size]
                        val correctPos = zero % 3
                        val rotated = when (correctPos) {
                            0 -> listOf(d, d1, d2)
                            1 -> listOf(d1, d, d2)
                            else -> listOf(d1, d2, d)
                        }
                        DailyMiniLesson(
                            kind = DailyMiniLessonKind.DHIKR,
                            badgeAr = "ذِكر اليوم",
                            badgeEn = "Daily Dhikr",
                            titleAr = d.occasionAr,
                            titleEn = d.occasionEn,
                            bodyAr = "${d.arabicText}\n${d.explanationAr}",
                            bodyEn = "${d.arabicText}\n${d.explanationEn}",
                            questionAr = "متى نقول: ${d.arabicText}؟",
                            questionEn = "When do we say: ${d.arabicText}?",
                            optionsAr = rotated.map { it.occasionAr },
                            optionsEn = rotated.map { it.occasionEn },
                            correctIndex = correctPos,
                            sceneKey = "home",
                            accent = d.accent
                        )
                }
                else -> buildHadithLesson(zero)
            }
            // Month 2 emphasizes Verified Sahih Hadiths + Logical Thinking + Prophet Foundations
            month == CurriculumMonth.MONTH_2 -> when (day % 2) {
                1 -> buildHadithLesson(zero)
                else -> {
                    val p = MujtahidContent.prophetStories[zero % MujtahidContent.prophetStories.size]
                    val page1 = p.pages.first()
                    DailyMiniLesson(
                        kind = DailyMiniLessonKind.FOUNDATION,
                        badgeAr = "حكمة الأنبياء",
                        badgeEn = "Prophet Wisdom",
                        titleAr = p.nameAr,
                        titleEn = p.nameEn,
                        bodyAr = "${page1.textAr} ${p.pages.last().textAr}",
                        bodyEn = "${page1.textEn} ${p.pages.last().textEn}",
                        questionAr = p.quizQuestionAr,
                        questionEn = p.quizQuestionEn,
                        optionsAr = p.quizOptionsAr,
                        optionsEn = p.quizOptionsEn,
                        correctIndex = p.correctIndex,
                        sceneKey = when (p.id) {
                            "p_nuh" -> "ark"
                            "p_ibrahim" -> "sky"
                            "p_yunus" -> "ocean"
                            "p_adam" -> "olive"
                            else -> "oasis"
                        },
                        accent = p.accent
                    )
                }
            }
            // Month 3 blends Science Discovery + Nature Wonders + Verified Hadiths
            else -> when (day % 3) {
                1 -> {
                    val s = CurriculumContent.scienceCards[zero % CurriculumContent.scienceCards.size]
                    DailyMiniLesson(
                        kind = DailyMiniLessonKind.SCIENCE,
                        badgeAr = "اكتشاف علمي",
                        badgeEn = "Science Discovery",
                        titleAr = s.titleAr,
                        titleEn = s.titleEn,
                        bodyAr = s.factAr,
                        bodyEn = s.factEn,
                        questionAr = s.questionAr,
                        questionEn = s.questionEn,
                        optionsAr = s.optionsAr,
                        optionsEn = s.optionsEn,
                        correctIndex = s.correctIndex,
                        sceneKey = when (zero % 4) { 0 -> "sky"; 1 -> "ocean"; 2 -> "olive"; else -> "ark" },
                        accent = NoorLavender
                    )
                }
                2 -> {
                    val n = CurriculumContent.natureCards[zero % CurriculumContent.natureCards.size]
                    DailyMiniLesson(
                        kind = DailyMiniLessonKind.NATURE,
                        badgeAr = "عجائب الطبيعة",
                        badgeEn = "Nature Wonder",
                        titleAr = n.titleAr,
                        titleEn = n.titleEn,
                        bodyAr = n.factAr,
                        bodyEn = n.factEn,
                        questionAr = n.questionAr,
                        questionEn = n.questionEn,
                        optionsAr = n.optionsAr,
                        optionsEn = n.optionsEn,
                        correctIndex = n.correctIndex,
                        sceneKey = when (zero % 3) { 0 -> "olive"; 1 -> "ocean"; else -> "ark" },
                        accent = NoorMeadow
                    )
                }
                else -> buildHadithLesson(zero)
            }
        }
    }

    private fun buildHadithLesson(zero: Int): DailyMiniLesson {
        val h = IslamicContent.sahihHadiths[zero % IslamicContent.sahihHadiths.size]
        return DailyMiniLesson(
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث شريف صحيح",
            badgeEn = "Sahih Hadith",
            titleAr = h.narratorAr,
            titleEn = h.sourceEn,
            bodyAr = "«${h.verbatimArabic}»\n\nالشرح المبسط: ${h.explanationAr}",
            bodyEn = "«${h.verbatimArabic}»\n\n${h.explanationEn}",
            citationAr = h.sourceAr,
            citationEn = h.sourceEn,
            questionAr = h.quizQuestionAr,
            questionEn = h.quizQuestionEn,
            optionsAr = h.optionsAr,
            optionsEn = h.optionsEn,
            correctIndex = h.correctIndex,
            sceneKey = "masjid",
            accent = h.accent
        )
    }

    val allDays: List<DayPlan90> by lazy { (1..TOTAL_DAYS).map { planForDay(it) } }
}
