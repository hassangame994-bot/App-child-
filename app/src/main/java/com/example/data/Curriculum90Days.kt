package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

/**
 * Age-tailored learning tracks so a 4-year-old NEVER receives the same difficulty
 * as a 9-year-old — each child profile gets its own personalized 90-day plan!
 */
enum class AgeTier(
    val id: String,
    val range: IntRange,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val accent: Color
) {
    TINY(
        id = "tiny",
        range = 2..4,
        titleAr = "خطة البراعم (٣–٤ سنوات)",
        titleEn = "Little Sprouts (3–4 yrs)",
        descAr = "أسئلة سهلة جداً باختيارين • كلمات وصور كبيرة • عدّ بسيط • قصص فيديو هادئة",
        descEn = "Gentle 2-choice checks • big words & pictures • easy counting • short video tales",
        accent = NoorRose
    ),
    JUNIOR(
        id = "junior",
        range = 5..6,
        titleAr = "خطة المستكشف الصغير (٥–٦ سنوات)",
        titleEn = "Junior Explorer (5–6 yrs)",
        descAr = "الأصول الثلاثة • كلمات عربية وإنجليزية • جمع بسيط • اختبارات فيديو من سؤالين",
        descEn = "Three Foundations • bilingual words • basic addition • 2-question video quizzes",
        accent = NoorTeal
    ),
    EXPLORER(
        id = "explorer",
        range = 7..8,
        titleAr = "خطة المبدع (٧–٨ سنوات)",
        titleEn = "Young Creator (7–8 yrs)",
        descAr = "قصص الأنبياء كاملة • أحاديث صحيحة • ضرب وطرح وألغاز • فهم وتفكير أعمق",
        descEn = "Full Prophet stories • Sahih Hadith • subtraction & multiplication • deeper quizzes",
        accent = NoorOcean
    ),
    CHAMPION(
        id = "champion",
        range = 9..14,
        titleAr = "خطة العبقري (٩–١٢ سنة)",
        titleEn = "Genius Track (9–12 yrs)",
        descAr = "توثيق المصادر الصحيحة • مسائل حساب متعددة الخطوات • تحليل قصص الأنبياء والعلوم",
        descEn = "Hadith source checks • multi-step math & logic • full 3-question story mastery",
        accent = NoorLavenderDark
    );

    companion object {
        fun forAge(age: Int): AgeTier = when {
            age <= 4 -> TINY
            age <= 6 -> JUNIOR
            age <= 8 -> EXPLORER
            else -> CHAMPION
        }
    }
}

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
        titleAr = "الشهر ١: الإيمان والأدب والقصص القيمية",
        titleEn = "Month 1: Faith, Manners & Story Values",
        subtitleAr = "الأصول الثلاثة • أذكار اليوم • قصص الصدق والأمانة",
        subtitleEn = "Foundations • Daily Adhkar • Honesty video tales",
        accent = NoorTeal,
        range = 1..30
    ),
    MONTH_2(
        number = 2,
        titleAr = "الشهر ٢: قصص الأنبياء والأخلاق والتفكير",
        titleEn = "Month 2: Prophets, Ethics & Logic",
        subtitleAr = "الأنبياء ٢٢ فيديو • أحاديث صحيحة • حساب ومنطق",
        subtitleEn = "22 Prophet videos • Sahih Hadith • Math & logic",
        accent = NoorOcean,
        range = 31..60
    ),
    MONTH_3(
        number = 3,
        titleAr = "الشهر ٣: العلوم والحيوانات والإبداع والختام",
        titleEn = "Month 3: Science, Animals & Mastery",
        subtitleAr = "اكتشافات علمية • ألغاز متقدمة • وسام التخرج",
        subtitleEn = "Science • Advanced puzzles • Day-90 trophy",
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

data class DailyLogicChallenge(
    val badgeAr: String,
    val badgeEn: String,
    val promptAr: String,
    val promptEn: String,
    val options: List<String>,
    val correctIndex: Int,
    val tipAr: String,
    val tipEn: String
)

data class DayPlan90(
    val dayNumber: Int,
    val childAge: Int,
    val ageTier: AgeTier,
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
    val logicChallenge: DailyLogicChallenge,
    val coloringIndex: Int,
    val nasheedIndex: Int,
    val useColoringStation: Boolean
)

/**
 * Complete, age-differentiated 90-day learning curriculum covering ages 3..12!
 * Each child profile gets its own tier (TINY 3-4, JUNIOR 5-6, EXPLORER 7-8, CHAMPION 9-12)
 * with age-matched lesson complexity, quizzes, words, math/logic challenges,
 * and curated online video stories from VideoStoriesCatalog (20 kids + 22 Prophets = 42 videos).
 */
object Curriculum90Days {

    const val TOTAL_DAYS = 90

    private val tinyWords: List<DailyWordItem> = listOf(
        DailyWordItem("heart", "مَامَا", "Mom", "مَامَا! أُحِبُّ مَامَا وَأَسْمَعُ كَلَامَهَا!", "Mom! I love Mom and listen to her!"),
        DailyWordItem("heart", "بَابَا", "Dad", "بَابَا! أُحِبُّ بَابَا كَثِيراً!", "Dad! I love Dad so much!"),
        DailyWordItem("apple", "تُفَّاحَةٌ", "Apple", "تُفَّاحَةٌ حُلْوَةٌ! نَقُولُ بِسْمِ اللَّه!", "Sweet apple! Say Bismillah!"),
        DailyWordItem("sun", "شَمْسٌ", "Sun", "شَمْسٌ جَمِيلَةٌ تُضِيءُ النَّهَار!", "Sunny bright morning!"),
        DailyWordItem("moon", "قَمَرٌ", "Moon", "قَمَرٌ هَادِئٌ فِي اللَّيْل!", "Calm moon at night!"),
        DailyWordItem("droplet", "مَاءٌ", "Water", "مَاءٌ نَظِيفٌ! الْحَمْدُ لِلَّه!", "Clean water! Alhamdulillah!"),
        DailyWordItem("rabbit", "أَرْنَبٌ", "Bunny", "أَرْنَبٌ لَطِيفٌ يَقْفِز!", "Cute hopping bunny!"),
        DailyWordItem("fish", "سَمَكَةٌ", "Fish", "سَمَكَةٌ تَسْبَحُ فِي الْمَاء!", "Fish swimming in water!"),
        DailyWordItem("flower", "وَرْدَةٌ", "Flower", "وَرْدَةٌ جَمِيلَةٌ!", "Pretty flower!"),
        DailyWordItem("star", "نَجْمَةٌ", "Star", "نَجْمَةٌ تَلْمَعُ فِي السَّمَاء!", "Twinkling star!"),
        DailyWordItem("lion", "أَسَدٌ", "Lion", "أَسَدٌ قَوِيٌّ!", "Strong lion!"),
        DailyWordItem("bee", "نَحْلَةٌ", "Bee", "نَحْلَةٌ تَصْنَعُ الْعَسَل!", "Sweet honey bee!")
    )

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
        DailyWordItem("sun", "الْأَمَانَةُ", "Trustworthiness", "الْأَمَانَةُ صِفَةُ نَبِيِّنَا مُحَمَّدٍ ﷺ!", "Trustworthiness is our Prophet's character!"),
        DailyWordItem("rabbit", "الصَّبْرُ", "Patience", "الصَّبْرُ مِفْتَاحُ الْفَرَجِ وَالنَّجَاح!", "Patience is the key to relief and success!"),
        DailyWordItem("fish", "حُوتٌ", "Whale", "حُوتٌ أَزْرَقُ كَبِيرٌ يَسْبَحُ فِي الْمُحِيط!", "Giant blue whale in the ocean!"),
        DailyWordItem("flower", "زَيْتُونٌ", "Olive", "شَجَرَةُ زَيْتُونٍ مُبَارَكَةٌ وَخَضْرَاء!", "Blessed green olive tree!"),
        DailyWordItem("star", "فَانُوسٌ", "Lantern", "فَانُوسٌ مُضِيءٌ يَرْمُزُ لِلْأَمَانَة!", "Glowing lantern reminding us of honesty!"),
        DailyWordItem("apple", "تَمْرٌ", "Dates", "تَمْرٌ حُلْوٌ نَبْدَأُ بِهِ بِاسْمِ اللَّه!", "Sweet dates enjoyed with Bismillah!"),
        DailyWordItem("heart", "الشَّجَاعَةُ", "Courage", "الشَّجَاعَةُ أَنْ نَقُولَ الْحَقَّ بِأَدَب!", "Courage is speaking truth politely!"),
        DailyWordItem("moon", "هِلَالٌ", "Crescent", "هِلَالٌ جَمِيلٌ يَبْتَسِمُ فِي السَّمَاء!", "Lovely crescent moon in the night sky!"),
        DailyWordItem("bee", "عَسَلٌ", "Honey", "عَسَلٌ شِفَاءٌ وَنِعْمَةٌ مِنَ اللَّه!", "Honey, a sweet blessing from Allah!"),
        DailyWordItem("planet", "سَحَابَةٌ", "Cloud", "سَحَابَةٌ تَحْمِلُ الْمَطَرَ لِلْأَزْهَار!", "Cloud carrying rain to the flowers!"),
        DailyWordItem("leaf", "حَدِيقَةٌ", "Garden", "حَدِيقَةٌ نَظِيفَةٌ نُحَافِظُ عَلَيْهَا!", "Clean garden we care for together!"),
        DailyWordItem("droplet", "بَحْرٌ", "Sea", "بَحْرٌ وَاسِعٌ... سُبْحَانَ اللَّه!", "Wide calm sea — SubhanAllah!"),
        DailyWordItem("heart", "التَّعَاوُنُ", "Teamwork", "التَّعَاوُنُ عَلَى الْخَيْرِ يَزِيدُ الْمَحَبَّة!", "Cooperating in goodness spreads love!")
    )

    private val moralStoryIds: List<String> = VideoStoriesCatalog.moralAndKidsStories20.map { it.id }
    private val prophetStoryIds: List<String> = ProphetVideoStories.allProphets22.map { it.id }

    fun monthForDay(dayNumber: Int): CurriculumMonth = when (dayNumber.coerceIn(1, TOTAL_DAYS)) {
        in 1..30 -> CurriculumMonth.MONTH_1
        in 31..60 -> CurriculumMonth.MONTH_2
        else -> CurriculumMonth.MONTH_3
    }

    fun planForDay(dayNumber: Int, childAge: Int = 6): DayPlan90 {
        val day = dayNumber.coerceIn(1, TOTAL_DAYS)
        val tier = AgeTier.forAge(childAge)
        val month = monthForDay(day)
        val zero = day - 1

        // Words scale gently by age tier
        val bank = if (tier == AgeTier.TINY) tinyWords else extendedWordBank
        val wStart = (zero * 3) % bank.size
        val dayWords = listOf(
            bank[wStart % bank.size],
            bank[(wStart + 4) % bank.size],
            bank[(wStart + 8) % bank.size]
        ).distinctBy { it.wordEn }.let { list ->
            if (list.size == 3) list else listOf(bank[0], bank[2], bank[5])
        }

        // Rotate through ALL 20 curated kids' stories & ALL 22 Prophet video stories across 90 days!
        val storyId = when (month) {
            CurriculumMonth.MONTH_1 -> moralStoryIds[zero % moralStoryIds.size]
            CurriculumMonth.MONTH_2 -> prophetStoryIds[(day - 31) % prophetStoryIds.size]
            CurriculumMonth.MONTH_3 -> if (day % 2 == 0) {
                prophetStoryIds[zero % prophetStoryIds.size]
            } else {
                moralStoryIds[(day + 7) % moralStoryIds.size]
            }
        }

        val miniLesson = buildMiniLesson(day, month, tier)
        val nextGoal = if (day < TOTAL_DAYS) {
            val next = buildMiniLesson(day + 1, monthForDay(day + 1), tier)
            Pair("اليوم ${day + 1}: ${next.titleAr}", "Day ${day + 1}: ${next.titleEn}")
        } else {
            Pair("أتممت خطة الـ ٩٠ يوماً لـ ${tier.titleAr}!", "You mastered all 90 days of ${tier.titleEn}!")
        }

        val logicChallenge = buildAgeLogicChallenge(day, tier)

        return DayPlan90(
            dayNumber = day,
            childAge = childAge,
            ageTier = tier,
            month = month,
            goalAr = "${miniLesson.badgeAr}: ${miniLesson.titleAr}",
            goalEn = "${miniLesson.badgeEn}: ${miniLesson.titleEn}",
            tomorrowAr = nextGoal.first,
            tomorrowEn = nextGoal.second,
            miniLesson = miniLesson,
            words = dayWords,
            matchTargetIndex = (day + childAge) % 3,
            storyId = storyId,
            situationIndex = (zero + tier.ordinal * 2) % IslamicContent.yesNoSituations.size.coerceAtLeast(1),
            logicChallenge = logicChallenge,
            coloringIndex = zero % MujtahidContent.coloringTemplates.size.coerceAtLeast(1),
            nasheedIndex = zero % MujtahidContent.voiceNasheeds.size.coerceAtLeast(1),
            useColoringStation = if (tier == AgeTier.TINY) (day % 3 != 0) else (day % 2 == 1)
        )
    }

    private fun buildAgeLogicChallenge(day: Int, tier: AgeTier): DailyLogicChallenge = when (tier) {
        AgeTier.TINY -> {
            // Simple visual counting & basic patterns for 3–4 yr olds!
            if (day % 2 == 0) {
                val count = (day % 4) + 2 // 2..5 items
                val emoji = listOf("🍎", "⭐", "🐟", "🌸")[day % 4]
                val wrong = if (count >= 5) count - 1 else count + 1
                val keepFirst = (day % 4) < 2
                DailyLogicChallenge(
                    badgeAr = "لغز العدّ للبراعم",
                    badgeEn = "Little Counting Puzzle",
                    promptAr = "كم عدد الأشكال أمامك؟\n${emoji.repeat(count)}",
                    promptEn = "How many do you see?\n${emoji.repeat(count)}",
                    options = if (keepFirst) listOf("$count", "$wrong") else listOf("$wrong", "$count"),
                    correctIndex = if (keepFirst) 0 else 1,
                    tipAr = "عدّ بإصبعك واحداً واحداً!",
                    tipEn = "Count each one with your finger!"
                )
            } else {
                val p = CurriculumContent.patternRounds[day % CurriculumContent.patternRounds.size]
                val wrong = p.options.firstOrNull { it != p.answer } ?: "⭐"
                val keepFirst = (day % 3) == 0
                DailyLogicChallenge(
                    badgeAr = "نمط سهل للبراعم",
                    badgeEn = "Easy Pattern",
                    promptAr = "ما التالي؟  ${p.sequence.joinToString(" ")}  ؟",
                    promptEn = "What comes next?  ${p.sequence.joinToString(" ")}  ?",
                    options = if (keepFirst) listOf(p.answer, wrong) else listOf(wrong, p.answer),
                    correctIndex = if (keepFirst) 0 else 1,
                    tipAr = p.tipAr,
                    tipEn = p.tipEn
                )
            }
        }
        AgeTier.JUNIOR -> {
            // Simple addition (sums 3..10) or 3-option pattern for 5–6 yr olds
            if (day % 2 == 0) {
                val a = (day % 5) + 1
                val b = ((day + 2) % 4) + 1
                val ans = a + b
                val opts = listOf(ans, ans + 1, (ans - 1).coerceAtLeast(1)).distinct().let { l ->
                    if (l.size == 3) l else listOf(ans, ans + 2, ans + 1)
                }
                val pos = day % 3
                val rotated = listOf(opts[(3 - pos) % 3], opts[(4 - pos) % 3], opts[(5 - pos) % 3])
                DailyLogicChallenge(
                    badgeAr = "تحدّي الجمع الصغير",
                    badgeEn = "Junior Addition",
                    promptAr = "احسب يا بطل:  \u200E$a + $b = ?\u200E",
                    promptEn = "Solve: $a + $b = ?",
                    options = rotated.map { "$it" },
                    correctIndex = rotated.indexOf(ans),
                    tipAr = "ابدأ من الرقم الكبير ثم زِد عليه!",
                    tipEn = "Start from the bigger number and count up!"
                )
            } else {
                val p = CurriculumContent.patternRounds[day % CurriculumContent.patternRounds.size]
                DailyLogicChallenge(
                    badgeAr = "لغز النمط الذكي",
                    badgeEn = "Smart Pattern",
                    promptAr = "أكمل النمط:  ${p.sequence.joinToString(" ")}  ؟",
                    promptEn = "Complete: ${p.sequence.joinToString(" ")} ?",
                    options = p.options,
                    correctIndex = p.options.indexOf(p.answer).coerceAtLeast(0),
                    tipAr = p.tipAr,
                    tipEn = p.tipEn
                )
            }
        }
        AgeTier.EXPLORER -> {
            // Multiplication & subtraction for 7–8 yr olds!
            when (day % 3) {
                0 -> {
                    val a = (day % 5) + 2 // 2..6
                    val b = ((day / 2) % 4) + 2 // 2..5
                    val ans = a * b
                    val raw = listOf(ans, ans + a, (ans - b).coerceAtLeast(1))
                    val rot = day % 3
                    val opts = listOf(raw[(3 - rot) % 3], raw[(4 - rot) % 3], raw[(5 - rot) % 3])
                    DailyLogicChallenge(
                        badgeAr = "ضرب للمبدعين (٧–٨ سنوات)",
                        badgeEn = "Creator Multiplication",
                        promptAr = "ما ناتج الضرب:  \u200E$a × $b = ?\u200E",
                        promptEn = "Multiply: $a × $b = ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "الضرب هو جمع متكرر للعدد نفسه!",
                        tipEn = "Multiplication is repeated addition!"
                    )
                }
                1 -> {
                    val total = 12 + (day % 12)
                    val sub = 4 + (day % 6)
                    val ans = total - sub
                    val raw = listOf(ans, ans + 2, (ans - 1).coerceAtLeast(1))
                    val rot = (day + 1) % 3
                    val opts = listOf(raw[(3 - rot) % 3], raw[(4 - rot) % 3], raw[(5 - rot) % 3])
                    DailyLogicChallenge(
                        badgeAr = "طرح ذكي (٧–٨ سنوات)",
                        badgeEn = "Smart Subtraction",
                        promptAr = "معك $total تمرة، أعطيت صديقك $sub تمرات. كم بقي؟",
                        promptEn = "You had $total dates and shared $sub. How many left?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "اطرح الرقم الصغير من الكبير بهدوء!",
                        tipEn = "Subtract calmly to find what remains!"
                    )
                }
                else -> {
                    val start = 2 + (day % 4)
                    val step = 3 + (day % 3)
                    val ans = start + step * 3
                    val raw = listOf(ans, ans + step, ans - 1)
                    val rot = day % 3
                    val opts = listOf(raw[(3 - rot) % 3], raw[(4 - rot) % 3], raw[(5 - rot) % 3])
                    DailyLogicChallenge(
                        badgeAr = "متتالية رقمية",
                        badgeEn = "Number Sequence",
                        promptAr = "أكمل التسلسل:  \u200E$start, ${start + step}, ${start + step * 2}, ?\u200E",
                        promptEn = "Next number: $start, ${start + step}, ${start + step * 2}, ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "كم نضيف في كل خطوة؟",
                        tipEn = "Find the pattern jump between numbers!"
                    )
                }
            }
        }
        AgeTier.CHAMPION -> {
            // Multi-step math & critical reasoning for 9–12 yr olds!
            when (day % 3) {
                0 -> {
                    val a = 4 + (day % 6) // 4..9
                    val b = 3 + ((day / 2) % 6) // 3..8
                    val c = 2 + (day % 5)
                    val ans = a * b - c
                    val raw = listOf(ans, ans + c, ans + 3, ans - 2).distinct()
                    val rot = day % 4
                    val opts = List(4) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "تحدّي العباقرة (٩–١٢ سنة)",
                        badgeEn = "Genius Multi-Step Math",
                        promptAr = "احسب الأولوية الصحيحة:  \u200E($a × $b) − $c = ?\u200E",
                        promptEn = "Order of operations: ($a × $b) − $c = ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "اضرب ما داخل القوس أولاً ثم اطرح!",
                        tipEn = "Multiply inside parentheses first, then subtract!"
                    )
                }
                1 -> {
                    val divisor = 3 + (day % 6) // 3..8
                    val quotient = 4 + ((day / 3) % 7) // 4..10
                    val dividend = divisor * quotient
                    val raw = listOf(quotient, quotient + 1, quotient - 1, quotient + 2)
                    val rot = (day + 1) % 4
                    val opts = List(4) { i -> raw[(i + rot) % 4] }
                    DailyLogicChallenge(
                        badgeAr = "مسألة قسمة وعدل",
                        badgeEn = "Fair Division Problem",
                        promptAr = "وزّعنا $dividend نجمة بالتساوي على $divisor أطفال. كم نصيب كل طفل؟",
                        promptEn = "Share $dividend stars equally among $divisor kids. Each gets?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(quotient),
                        tipAr = "ما العدد الذي إذا ضُرب في $divisor يعطي $dividend؟",
                        tipEn = "Which number × $divisor equals $dividend?"
                    )
                }
                else -> {
                    val step = 2 + (day % 4)
                    val s1 = 3 + (day % 5)
                    val s2 = s1 + step
                    val s3 = s2 + step * 2
                    val ans = s3 + step * 3
                    val raw = listOf(ans, s3 + step, ans + step, ans - 2)
                    val rot = day % 4
                    val opts = List(4) { i -> raw[(i + rot) % 4] }
                    DailyLogicChallenge(
                        badgeAr = "تحليل متتالية متقدمة",
                        badgeEn = "Advanced Sequence Logic",
                        promptAr = "اكتشف القاعدة:  \u200E$s1, $s2, $s3, ?\u200E",
                        promptEn = "Spot the rule: $s1, $s2, $s3, ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "لاحظ كيف تكبر الزيادة في كل مرة!",
                        tipEn = "Notice how the jump grows each step!"
                    )
                }
            }
        }
    }

    private fun buildMiniLesson(day: Int, month: CurriculumMonth, tier: AgeTier): DailyMiniLesson {
        val zero = day - 1
        val rawLesson = when {
            month == CurriculumMonth.MONTH_1 -> when (day % 3) {
                1 -> {
                    val f = MujtahidContent.threeFoundations[zero % MujtahidContent.threeFoundations.size]
                    DailyMiniLesson(
                        kind = DailyMiniLessonKind.FOUNDATION,
                        badgeAr = "الأصول الثلاثة • ${tier.titleAr}",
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
                        badgeAr = "ذِكر اليوم • ${tier.titleAr}",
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
                else -> buildHadithLesson(zero, tier)
            }
            month == CurriculumMonth.MONTH_2 -> when (day % 2) {
                1 -> buildHadithLesson(zero, tier)
                else -> {
                    val p = ProphetVideoStories.allProphets22[(day - 31) % ProphetVideoStories.allProphets22.size]
                    val q = p.quizzes.last().takeIf { tier == AgeTier.CHAMPION }
                        ?: p.quizzes[1].takeIf { tier == AgeTier.EXPLORER }
                        ?: p.quizzes.first()
                    DailyMiniLesson(
                        kind = DailyMiniLessonKind.FOUNDATION,
                        badgeAr = "من قصص الأنبياء • ${tier.titleAr}",
                        badgeEn = "Prophet Wisdom",
                        titleAr = p.titleAr,
                        titleEn = p.titleEn,
                        bodyAr = "${p.summaryAr}\n\nالعبرة: ${p.lessonAr}",
                        bodyEn = "${p.summaryEn}\n\nLesson: ${p.lessonEn}",
                        questionAr = q.questionAr,
                        questionEn = q.questionEn,
                        optionsAr = q.optionsAr,
                        optionsEn = q.optionsEn,
                        correctIndex = q.correctIndex,
                        sceneKey = p.sceneKey,
                        accent = p.accent
                    )
                }
            }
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
                else -> buildHadithLesson(zero, tier)
            }
        }

        // Simplify to 2 choices for TINY (ages 2-4) so toddlers never feel overwhelmed!
        return if (tier == AgeTier.TINY && rawLesson.optionsAr.size > 2) {
            val wrongIdx = if (rawLesson.correctIndex == 0) 1 else 0
            val keepFirst = (day % 2) == 0
            rawLesson.copy(
                optionsAr = if (keepFirst) listOf(rawLesson.optionsAr[rawLesson.correctIndex], rawLesson.optionsAr[wrongIdx])
                else listOf(rawLesson.optionsAr[wrongIdx], rawLesson.optionsAr[rawLesson.correctIndex]),
                optionsEn = if (keepFirst) listOf(rawLesson.optionsEn[rawLesson.correctIndex], rawLesson.optionsEn[wrongIdx])
                else listOf(rawLesson.optionsEn[wrongIdx], rawLesson.optionsEn[rawLesson.correctIndex]),
                correctIndex = if (keepFirst) 0 else 1
            )
        } else rawLesson
    }

    private fun buildHadithLesson(zero: Int, tier: AgeTier): DailyMiniLesson {
        val h = IslamicContent.sahihHadiths[zero % IslamicContent.sahihHadiths.size]
        // Older kids (9-12) also get authentic source attribution questions!
        val askSource = (tier == AgeTier.CHAMPION && zero % 2 == 1)
        return if (askSource) {
            val allSources = listOf("صحيح البخاري", "صحيح مسلم", "سنن الترمذي (صحيح)")
            val rightAr = if (h.sourceAr.contains("مسلم") && !h.sourceAr.contains("البخاري")) "صحيح مسلم"
            else if (h.sourceAr.contains("الترمذي")) "سنن الترمذي (صحيح)"
            else "صحيح البخاري"
            DailyMiniLesson(
                kind = DailyMiniLessonKind.HADITH,
                badgeAr = "توثيق حديث صحيح • العباقرة",
                badgeEn = "Sahih Hadith Source Check",
                titleAr = h.narratorAr,
                titleEn = h.sourceEn,
                bodyAr = "«${h.verbatimArabic}»\n\nالشرح: ${h.explanationAr}",
                bodyEn = "«${h.verbatimArabic}»\n\n${h.explanationEn}",
                citationAr = h.sourceAr,
                citationEn = h.sourceEn,
                questionAr = "في أي كتاب صحيح ورد هذا الحديث الشريف؟",
                questionEn = "Which authentic collection records this Hadith?",
                optionsAr = allSources,
                optionsEn = listOf("Sahih al-Bukhari", "Sahih Muslim", "Jami' at-Tirmidhi (Sahih)"),
                correctIndex = allSources.indexOf(rightAr).coerceAtLeast(0),
                sceneKey = "masjid",
                accent = h.accent
            )
        } else {
            DailyMiniLesson(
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
    }

    val allDays: List<DayPlan90> by lazy { (1..TOTAL_DAYS).map { planForDay(it, 6) } }
    fun allDaysForAge(childAge: Int): List<DayPlan90> = (1..TOTAL_DAYS).map { planForDay(it, childAge) }
}
