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
        subtitleAr = "١٥ قصة فيديو قيمية + ١٥ مشهداً قرآنياً وتأسيسياً",
        subtitleEn = "15 moral video tales + 15 Quranic & foundation scenes",
        accent = NoorTeal,
        range = 1..30
    ),
    MONTH_2(
        number = 2,
        titleAr = "الشهر ٢: قصص الأنبياء والأخلاق والتفكير",
        titleEn = "Month 2: Prophets, Ethics & Logic",
        subtitleAr = "١٦ نبياً بالفيديو + ١٤ مشهداً للصحابة والأحاديث",
        subtitleEn = "16 Prophet videos + 14 Sahaba & Hadith scenes",
        accent = NoorOcean,
        range = 31..60
    ),
    MONTH_3(
        number = 3,
        titleAr = "الشهر ٣: العلوم والطبيعة وختام الأنبياء",
        titleEn = "Month 3: Science, Nature & Capstone",
        subtitleAr = "١١ فيديو ختامي + ١٩ مختبراً علمياً وتحدّي التخرّج",
        subtitleEn = "11 capstone videos + 19 science & graduation labs",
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

enum class DailyFinaleKind(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String
) {
    COLORING(
        "التلوين الإبداعي بلونين+",
        "Creative Coloring (2+ Colors)",
        "لوّن بـ ٥ لمسات جميلة بلونين مختلفين",
        "Paint 5 creative strokes with 2+ colors"
    ),
    NASHEED(
        "نشيد بلا موسيقى وتأمل",
        "Zero-Music Voice Nasheed",
        "استمع للنشيد الصوتي ثم اختر رسالته",
        "Listen to the voice-only chant & verify its lesson"
    ),
    LETTER_SNAKE(
        "لعبة ثعبان الحروف",
        "Letter Snake Word Hunt",
        "وجّه الثعبان لالتقاط حروف كلمة اليوم",
        "Steer the snake to eat today's target letters"
    ),
    TINY_CODER(
        "تحدّي برمجة الصغار",
        "Tiny Coder Maze",
        "رتّب خطوات الأسهم لتصل للنجمة الذهبية",
        "Sequence arrow steps to guide Noor to the star"
    ),
    PHOTO_MEMORY(
        "تحدّي الذاكرة بالصور الحقيقية",
        "Real-Photo Memory Match",
        "طابق الصور الحقيقية المتشابهة بتركيز",
        "Match pairs of real photos from recent days"
    )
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
    val primaryVideoStory: VideoStoryItem?,
    val interactiveScene: InteractiveSceneItem?,
    val miniLesson: DailyMiniLesson,
    val newWords: List<DailyWordItem>,
    val reviewPreviewWords: List<Pair<Int, DailyWordItem>>,
    val words: List<DailyWordItem>,
    val matchTargetIndex: Int,
    val storyId: String,
    val lifeSituation: LifeSituation90,
    val transferSituation: LifeSituation90?,
    val situationIndex: Int,
    val logicChallenge: DailyLogicChallenge,
    val finaleKind: DailyFinaleKind,
    val coloringIndex: Int,
    val nasheedIndex: Int,
    val useColoringStation: Boolean
) {
    val isVideoDay: Boolean get() = primaryVideoStory != null
    val isMilestoneDay: Boolean get() = dayNumber in setOf(3, 7, 21, 30, 60, 88, 89, 90)
}

/**
 * Deterministic, ZERO-duplication 90-day learning allocator:
 * - 42 Video Stories (20 moral + 22 Prophets) placed 1-to-1 across 42 unique days.
 * - 48 Interactive Scenes placed 1-to-1 across the remaining 48 days.
 * - 180 New Daily Words (2 unique words/day) + planned +3 / +7 / +21 spaced review.
 * - 90 Unique Life Situations (1-to-1) + +7 / +21 transfer checks.
 * - 90 Unique Age-Tiered Logic/Math puzzles per AgeTier.
 */
object Curriculum90Days {

    const val TOTAL_DAYS = 90

    private sealed class DayMediaAllocation {
        data class Video(val story: VideoStoryItem) : DayMediaAllocation()
        data class Scene(val scene: InteractiveSceneItem) : DayMediaAllocation()
    }

    private val allocationByDay: Map<Int, DayMediaAllocation> by lazy {
        val moral = VideoStoriesCatalog.moralAndKidsStories20
        val prophets = ProphetVideoStories.allProphets22
        val scenes = InteractiveScenes48.all48Scenes

        val map = LinkedHashMap<Int, DayMediaAllocation>(TOTAL_DAYS)

        // Month 1 (Days 1..30): 15 odd days -> moral[0..14]; 15 even days -> scenes[0..14]
        var moralIdx = 0
        var sceneIdx = 0
        for (d in 1..30) {
            if (d % 2 == 1) {
                map[d] = DayMediaAllocation.Video(moral[moralIdx++])
            } else {
                map[d] = DayMediaAllocation.Scene(scenes[sceneIdx++])
            }
        }

        // Month 2 (Days 31..60): 16 Prophet videos (odd days 31..59 + day 60) -> prophets[0..15]
        // Remaining 14 even days (32..58) -> scenes[15..28]
        var prophetIdx = 0
        for (d in 31..60) {
            if (d % 2 == 1 || d == 60) {
                map[d] = DayMediaAllocation.Video(prophets[prophetIdx++])
            } else {
                map[d] = DayMediaAllocation.Scene(scenes[sceneIdx++])
            }
        }

        // Month 3 (Days 61..90):
        // Remaining 5 moral videos on days 61, 63, 65, 67, 69 -> moral[15..19]
        // Remaining 6 Prophet videos on days 71, 73, 75, 77, 79, 81 -> prophets[16..21]
        // Remaining 19 days -> scenes[29..47] (finishing with Capstones 46, 47, 48 on Days 88, 89, 90)
        val month3MoralDays = setOf(61, 63, 65, 67, 69)
        val month3ProphetDays = setOf(71, 73, 75, 77, 79, 81)
        for (d in 61..90) {
            when (d) {
                in month3MoralDays -> map[d] = DayMediaAllocation.Video(moral[moralIdx++])
                in month3ProphetDays -> map[d] = DayMediaAllocation.Video(prophets[prophetIdx++])
                else -> map[d] = DayMediaAllocation.Scene(scenes[sceneIdx++])
            }
        }
        map
    }

    fun monthForDay(dayNumber: Int): CurriculumMonth = when (dayNumber.coerceIn(1, TOTAL_DAYS)) {
        in 1..30 -> CurriculumMonth.MONTH_1
        in 31..60 -> CurriculumMonth.MONTH_2
        else -> CurriculumMonth.MONTH_3
    }

    fun isVideoDay(dayNumber: Int): Boolean =
        allocationByDay[dayNumber.coerceIn(1, TOTAL_DAYS)] is DayMediaAllocation.Video

    fun planForDay(dayNumber: Int, childAge: Int = 6): DayPlan90 {
        val day = dayNumber.coerceIn(1, TOTAL_DAYS)
        val tier = AgeTier.forAge(childAge)
        val month = monthForDay(day)
        val zero = day - 1

        val media = allocationByDay.getValue(day)
        val primaryVideo = (media as? DayMediaAllocation.Video)?.story
        val interactiveScene = (media as? DayMediaAllocation.Scene)?.scene

        // 2 strictly unique new words for today from the 180-word catalog
        val todayNewWords: List<DailyWordItem> = DailyWordCatalog90.listForDay(day)

        // Planned +3, +7, +21 review intervals preview (also merged with Room live SRS state in UI)
        val scheduledReviews: List<Pair<Int, DailyWordItem>> = buildList {
            if (day > 3) add(3 to DailyWordCatalog90.listForDay(day - 3)[0])
            if (day > 7) add(7 to DailyWordCatalog90.listForDay(day - 7)[1])
            if (day > 21) add(21 to DailyWordCatalog90.listForDay(day - 21)[0])
        }

        val combinedWords: List<DailyWordItem> = buildList {
            addAll(todayNewWords)
            scheduledReviews.firstOrNull()?.let { add(it.second) }
            if (size < 3) {
                // Only add a gentle 3rd distractor companion for early days 1..3 so 3-card quiz works smoothly
                add(DailyWordCatalog90.listForDay((day % 10) + 20).first())
            }
        }.distinctBy { it.wordAr }

        val miniLesson = buildMiniLesson(day, tier, primaryVideo, interactiveScene)
        val nextGoal = if (day < TOTAL_DAYS) {
            val nextMedia = allocationByDay.getValue(day + 1)
            when (nextMedia) {
                is DayMediaAllocation.Video -> Pair(
                    "اليوم ${day + 1} (فيديو): ${nextMedia.story.titleAr}",
                    "Day ${day + 1} (Video): ${nextMedia.story.titleEn}"
                )
                is DayMediaAllocation.Scene -> Pair(
                    "اليوم ${day + 1}: ${nextMedia.scene.titleAr}",
                    "Day ${day + 1}: ${nextMedia.scene.titleEn}"
                )
            }
        } else {
            Pair(
                "أتممت خطة الـ ٩٠ يوماً الفريدة لـ ${tier.titleAr}!",
                "You graduated all 90 unique days of ${tier.titleEn}!"
            )
        }

        val lifeSituation = LifeSituations90.forDay(day)
        val transferSituation = when {
            day >= 22 && day % 21 == 0 -> LifeSituations90.forDay(day - 21)
            day > 7 && day % 7 == 0 -> LifeSituations90.forDay(day - 7)
            else -> null
        }

        val logicChallenge = buildAgeLogicChallenge(day, tier)
        val finaleKind = DailyFinaleKind.entries[zero % DailyFinaleKind.entries.size]

        return DayPlan90(
            dayNumber = day,
            childAge = childAge,
            ageTier = tier,
            month = month,
            goalAr = miniLesson.titleAr,
            goalEn = miniLesson.titleEn,
            tomorrowAr = nextGoal.first,
            tomorrowEn = nextGoal.second,
            primaryVideoStory = primaryVideo,
            interactiveScene = interactiveScene,
            miniLesson = miniLesson,
            newWords = todayNewWords,
            reviewPreviewWords = scheduledReviews,
            words = combinedWords,
            matchTargetIndex = (day + childAge) % todayNewWords.size,
            storyId = primaryVideo?.id ?: interactiveScene?.id.orEmpty(),
            lifeSituation = lifeSituation,
            transferSituation = transferSituation,
            situationIndex = (day - 1) % IslamicContent.yesNoSituations.size.coerceAtLeast(1),
            logicChallenge = logicChallenge,
            finaleKind = finaleKind,
            coloringIndex = zero % MujtahidContent.coloringTemplates.size.coerceAtLeast(1),
            nasheedIndex = zero % MujtahidContent.voiceNasheeds.size.coerceAtLeast(1),
            useColoringStation = finaleKind == DailyFinaleKind.COLORING
        )
    }

    private fun buildMiniLesson(
        day: Int,
        tier: AgeTier,
        video: VideoStoryItem?,
        scene: InteractiveSceneItem?
    ): DailyMiniLesson {
        if (video != null) {
            val q = video.quizzesForAge(tier.range.first).first()
            return DailyMiniLesson(
                kind = DailyMiniLessonKind.FOUNDATION,
                badgeAr = if (video.category == VideoStoryCategory.PROPHETS) "قصة نبي بالفيديو • ${tier.titleAr}" else "فيديو قيمي • ${tier.titleAr}",
                badgeEn = if (video.category == VideoStoryCategory.PROPHETS) "Prophet Video • ${tier.titleEn}" else "Value Video • ${tier.titleEn}",
                titleAr = video.titleAr,
                titleEn = video.titleEn,
                bodyAr = "${video.summaryAr}\n\nالعبرة: ${video.lessonAr}",
                bodyEn = "${video.summaryEn}\n\nLesson: ${video.lessonEn}",
                citationAr = video.channelName,
                citationEn = video.channelName,
                questionAr = q.questionAr,
                questionEn = q.questionEn,
                optionsAr = q.optionsAr,
                optionsEn = q.optionsEn,
                correctIndex = q.correctIndex,
                sceneKey = video.sceneKey,
                accent = video.accent
            )
        }

        val sc = scene!!
        val ageVal = when (tier) {
            AgeTier.TINY -> 4
            AgeTier.JUNIOR -> 6
            AgeTier.EXPLORER -> 8
            AgeTier.CHAMPION -> 10
        }
        val q = sc.quizzesForAge(ageVal).last()
        return DailyMiniLesson(
            kind = sc.kind,
            badgeAr = sc.badgeAr,
            badgeEn = sc.badgeEn,
            titleAr = sc.titleAr,
            titleEn = sc.titleEn,
            bodyAr = sc.bodyAr,
            bodyEn = sc.bodyEn,
            citationAr = sc.citationAr,
            citationEn = sc.citationEn,
            questionAr = q.questionAr,
            questionEn = q.questionEn,
            optionsAr = q.optionsAr,
            optionsEn = q.optionsEn,
            correctIndex = q.correctIndex,
            sceneKey = sc.sceneKey,
            accent = sc.accent
        )
    }

    // 30 distinct visual objects for TINY & JUNIOR puzzles so all 90 daily puzzles per tier are unique!
    private data class PuzzleItem(val emoji: String, val ar: String, val en: String)

    private val puzzleObjects30 = listOf(
        PuzzleItem("🍎", "تفاحة", "apple"),
        PuzzleItem("⭐", "نجمة", "star"),
        PuzzleItem("🐟", "سمكة", "fish"),
        PuzzleItem("🌸", "زهرة", "flower"),
        PuzzleItem("🍓", "فراولة", "strawberry"),
        PuzzleItem("🐥", "كتكوت", "chick"),
        PuzzleItem("🦋", "فراشة", "butterfly"),
        PuzzleItem("🌙", "هلال", "crescent"),
        PuzzleItem("🍌", "موزة", "banana"),
        PuzzleItem("🐝", "نحلة", "bee"),
        PuzzleItem("🍇", "عنقود عنب", "grape bunch"),
        PuzzleItem("🐢", "سلحفاة", "turtle"),
        PuzzleItem("🎈", "بالون", "balloon"),
        PuzzleItem("📚", "كتاب", "book"),
        PuzzleItem("🍉", "بطيخة", "watermelon"),
        PuzzleItem("🐦", "عصفور", "bird"),
        PuzzleItem("🍋", "ليمونة", "lemon"),
        PuzzleItem("🐪", "جمل", "camel"),
        PuzzleItem("🐘", "فيل", "elephant"),
        PuzzleItem("🐇", "أرنب", "rabbit"),
        PuzzleItem("🌳", "شجرة", "tree"),
        PuzzleItem("🚗", "سيارة", "car"),
        PuzzleItem("🚂", "عربة قطار", "train car"),
        PuzzleItem("🚢", "سفينة", "ship"),
        PuzzleItem("🌴", "نخلة", "date palm"),
        PuzzleItem("🦊", "ثعلب", "fox"),
        PuzzleItem("🐧", "بطريق", "penguin"),
        PuzzleItem("🦢", "بجعة", "swan"),
        PuzzleItem("🦆", "بطة", "duck"),
        PuzzleItem("🐬", "دلفين", "dolphin")
    )

    private val kidHeroes30 = listOf(
        "عمر" to "Omar", "سلمى" to "Salma", "يوسف" to "Yusuf", "مريم" to "Maryam",
        "حمزة" to "Hamza", "ليلى" to "Layla", "أنس" to "Anas", "خديجة" to "Khadija",
        "بلال" to "Bilal", "نور" to "Noor", "زيد" to "Zayd", "حفصة" to "Hafsa",
        "كريم" to "Karim", "جنة" to "Janna", "طارق" to "Tarek", "رقية" to "Ruqayya",
        "إياد" to "Iyad", "سارة" to "Sara", "سيف" to "Saif", "زينب" to "Zaynab",
        "مازن" to "Mazen", "آية" to "Ayah", "عادل" to "Adel", "فاطمة" to "Fatima",
        "راشد" to "Rashed", "هناء" to "Hana", "سعد" to "Saad", "أسماء" to "Asma",
        "وليد" to "Walid", "ريم" to "Reem"
    )

    /**
     * Produces 90 strictly distinct, non-repeating logic/math challenges within each AgeTier.
     */
    private fun buildAgeLogicChallenge(day: Int, tier: AgeTier): DailyLogicChallenge {
        val zero = day - 1
        val bucketIdx = zero / 3 // 0..29 (30 distinct slots per puzzle type!)
        val item = puzzleObjects30[bucketIdx]
        val pairItem = puzzleObjects30[(bucketIdx + 7) % puzzleObjects30.size]
        val hero = kidHeroes30[bucketIdx]

        return when (tier) {
            AgeTier.TINY -> when (zero % 3) {
                0 -> {
                    val count = (bucketIdx % 5) + 2 // 2..6
                    val wrong = if (count >= 6) count - 1 else count + 1
                    val keepFirst = bucketIdx % 2 == 0
                    DailyLogicChallenge(
                        badgeAr = "لغز العدّ للبراعم",
                        badgeEn = "Little Counting Puzzle",
                        promptAr = "كم ${item.ar} ترى أمامك الآن؟\n${item.emoji.repeat(count)}",
                        promptEn = "How many ${item.en}s do you see?\n${item.emoji.repeat(count)}",
                        options = if (keepFirst) listOf("$count", "$wrong") else listOf("$wrong", "$count"),
                        correctIndex = if (keepFirst) 0 else 1,
                        tipAr = "عدّ بإصبعك واحداً واحداً بهدوء!",
                        tipEn = "Count each one slowly with your finger!"
                    )
                }
                1 -> {
                    val seq = "${item.emoji} ${pairItem.emoji} ${item.emoji} ${pairItem.emoji}"
                    val keepFirst = bucketIdx % 2 == 1
                    DailyLogicChallenge(
                        badgeAr = "نمط البراعم البصري",
                        badgeEn = "Toddler Pattern",
                        promptAr = "ما الشكل التالي لـ (${item.ar} / ${pairItem.ar})؟\n$seq ؟",
                        promptEn = "What comes next (${item.en} / ${pairItem.en})?\n$seq ?",
                        options = if (keepFirst) listOf(item.emoji, pairItem.emoji) else listOf(pairItem.emoji, item.emoji),
                        correctIndex = if (keepFirst) 0 else 1,
                        tipAr = "واحد ${item.ar} ثم واحد ${pairItem.ar}!",
                        tipEn = "One ${item.en}, then one ${pairItem.en}!"
                    )
                }
                else -> {
                    val base = (bucketIdx % 4) + 1 // 1..4
                    val ans = base + 1
                    val wrong = if (ans >= 5) ans - 2 else ans + 1
                    val keepFirst = bucketIdx % 2 == 0
                    DailyLogicChallenge(
                        badgeAr = "حكاية +١ للبراعم",
                        badgeEn = "Tiny Plus-One Story",
                        promptAr = "معك ${item.emoji.repeat(base)} ($base ${item.ar}) وزادت واحدة ${item.emoji}، كم أصبحت؟",
                        promptEn = "You had $base ${item.en} ${item.emoji} and got 1 more. Now how many?",
                        options = if (keepFirst) listOf("$ans", "$wrong") else listOf("$wrong", "$ans"),
                        correctIndex = if (keepFirst) 0 else 1,
                        tipAr = "زِد واحداً بعد الرقم $base!",
                        tipEn = "Count just 1 step after $base!"
                    )
                }
            }

            AgeTier.JUNIOR -> when (zero % 3) {
                0 -> {
                    val a = (bucketIdx % 5) + 1
                    val b = ((bucketIdx / 5) % 6) + 1
                    val ans = a + b
                    val raw = listOf(ans, ans + 1, (ans - 1).coerceAtLeast(1)).distinct().let {
                        if (it.size == 3) it else listOf(ans, ans + 2, ans + 1)
                    }
                    val rot = bucketIdx % 3
                    val opts = List(3) { i -> raw[(i + rot) % 3] }
                    DailyLogicChallenge(
                        badgeAr = "تحدّي الجمع الصغير",
                        badgeEn = "Junior Addition",
                        promptAr = "جمع ${hero.first} من ${item.ar}:  \u200E$a + $b = ?\u200E ${item.emoji}",
                        promptEn = "${hero.second} has ${item.en}s:  $a + $b = ? ${item.emoji}",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "ابدأ بالعدد الأكبر ثم أضف الصغير!",
                        tipEn = "Start from the bigger number and count up!"
                    )
                }
                1 -> {
                    val total = 5 + (bucketIdx % 6)
                    val sub = 1 + ((bucketIdx / 6) % 4)
                    val ans = total - sub
                    val raw = listOf(ans, ans + 1, (ans - 1).coerceAtLeast(0)).distinct().let {
                        if (it.size == 3) it else listOf(ans, ans + 2, ans + 3)
                    }
                    val rot = bucketIdx % 3
                    val opts = List(3) { i -> raw[(i + rot) % 3] }
                    DailyLogicChallenge(
                        badgeAr = "طرح ومشاركة للصغار",
                        badgeEn = "Junior Sharing Subtract",
                        promptAr = "كان مع ${hero.first} $total ${item.ar}، أهدى أخته $sub. كم بقي؟",
                        promptEn = "${hero.second} had $total ${item.en}s and shared $sub. How many left?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "ارجع للخلف بمقدار $sub خطوات!",
                        tipEn = "Count backward $sub steps from $total!"
                    )
                }
                else -> {
                    val thirdItem = puzzleObjects30[(bucketIdx + 13) % puzzleObjects30.size]
                    val seq = "${item.emoji} ${pairItem.emoji} ${thirdItem.emoji} ${item.emoji} ${pairItem.emoji}"
                    val raw = listOf(thirdItem.emoji, item.emoji, pairItem.emoji)
                    val rot = bucketIdx % 3
                    val opts = List(3) { i -> raw[(i + rot) % 3] }
                    DailyLogicChallenge(
                        badgeAr = "لغز النمط الثلاثي",
                        badgeEn = "Triple Pattern Logic",
                        promptAr = "أكمل نمط (${item.ar}، ${pairItem.ar}، ${thirdItem.ar}):\n$seq ؟",
                        promptEn = "Complete pattern (${item.en}, ${pairItem.en}, ${thirdItem.en}):\n$seq ?",
                        options = opts,
                        correctIndex = opts.indexOf(thirdItem.emoji),
                        tipAr = "النمط يتكرر كل ٣ أشكال بالترتيب!",
                        tipEn = "The 3-item cycle repeats in order!"
                    )
                }
            }

            AgeTier.EXPLORER -> when (zero % 3) {
                0 -> {
                    val a = 2 + (bucketIdx % 6) // 2..7
                    val b = 2 + (bucketIdx / 6) // 2..6 -> 30 unique (a, b) pairs!
                    val ans = a * b
                    val raw = listOf(ans, ans + a, (ans - b).coerceAtLeast(1)).distinct()
                    val rot = bucketIdx % raw.size
                    val opts = List(raw.size) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "ضرب للمبدعين (٧–٨ سنوات)",
                        badgeEn = "Creator Multiplication",
                        promptAr = "رتّب ${hero.first} $a مجموعات في كل منها $b ${item.ar}:  \u200E$a × $b = ?\u200E",
                        promptEn = "${hero.second} arranged $a groups of $b ${item.en}s: $a × $b = ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "الضرب هو جمع متكرر لـ $b بمقدار $a مرات!",
                        tipEn = "Multiply by adding $b, $a times!"
                    )
                }
                1 -> {
                    val total = 15 + (bucketIdx % 10) * 2
                    val sub = 4 + (bucketIdx % 7) + (bucketIdx / 10)
                    val ans = total - sub
                    val raw = listOf(ans, ans + 2, (ans - 2).coerceAtLeast(1)).distinct()
                    val rot = bucketIdx % raw.size
                    val opts = List(raw.size) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "طرح ذكي (٧–٨ سنوات)",
                        badgeEn = "Smart Subtraction",
                        promptAr = "جمع ${hero.first} $total ${item.ar} وتصدّق بـ $sub لصديقه. كم بقي معه؟",
                        promptEn = "${hero.second} collected $total ${item.en}s and gave $sub away. How many remain?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "اطرح الآحاد أولاً ثم العشرات بهدوء!",
                        tipEn = "Subtract ones then tens carefully!"
                    )
                }
                else -> {
                    val step = 2 + (bucketIdx % 6) // 2..7
                    val start = 1 + (bucketIdx / 6) * 2 // 1, 3, 5, 7, 9 -> 6*5 = 30 unique sequences!
                    val ans = start + step * 3
                    val raw = listOf(ans, ans + step, ans - 1).distinct()
                    val rot = bucketIdx % raw.size
                    val opts = List(raw.size) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "متتالية رقمية",
                        badgeEn = "Number Sequence",
                        promptAr = "أكمل التسلسل:  \u200E$start, ${start + step}, ${start + step * 2}, ?\u200E",
                        promptEn = "Next number: $start, ${start + step}, ${start + step * 2}, ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "نضيف نفس الرقم في كل خطوة ($step)!",
                        tipEn = "Add +$step cleanly at every jump!"
                    )
                }
            }

            AgeTier.CHAMPION -> when (zero % 3) {
                0 -> {
                    val a = 4 + (bucketIdx % 6) // 4..9
                    val b = 3 + (bucketIdx / 6) // 3..7 -> 30 unique (a, b) pairs!
                    val c = 2 + (bucketIdx % 5)
                    val ans = a * b - c
                    val raw = listOf(ans, ans + c, ans + 3, ans - 2).distinct()
                    val rot = bucketIdx % raw.size
                    val opts = List(raw.size) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "تحدّي العباقرة (٩–١٢ سنة)",
                        badgeEn = "Genius Multi-Step Math",
                        promptAr = "تحدّي ${hero.first}:  \u200E($a × $b) − $c = ?\u200E",
                        promptEn = "${hero.second}'s challenge: ($a × $b) − $c = ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "احسب الضرب داخل القوسين أولاً ثم اطرح!",
                        tipEn = "Multiply inside parentheses first, then subtract!"
                    )
                }
                1 -> {
                    val divisor = 3 + (bucketIdx % 6) // 3..8
                    val quotient = 4 + (bucketIdx / 6) // 4..8 -> 30 unique (divisor, quotient) pairs!
                    val dividend = divisor * quotient
                    val raw = listOf(quotient, quotient + 1, (quotient - 1).coerceAtLeast(1), quotient + 2).distinct()
                    val rot = bucketIdx % raw.size
                    val opts = List(raw.size) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "مسألة قسمة وعدل",
                        badgeEn = "Fair Division Problem",
                        promptAr = "وزّعت ${hero.first} $dividend ${item.ar} بالتساوي على $divisor صناديق. كم في كل صندوق؟",
                        promptEn = "${hero.second} shared $dividend ${item.en}s equally in $divisor boxes. Each gets?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(quotient),
                        tipAr = "ما العدد الذي إذا ضُرب في $divisor يساوي $dividend؟",
                        tipEn = "Which number × $divisor equals $dividend?"
                    )
                }
                else -> {
                    val step = 2 + (bucketIdx % 5) // 2..6
                    val s1 = 2 + (bucketIdx / 5) // 2..7 -> 5*6 = 30 unique sequences!
                    val s2 = s1 + step
                    val s3 = s2 + step * 2
                    val ans = s3 + step * 3
                    val raw = listOf(ans, s3 + step, ans + step, ans - 2).distinct()
                    val rot = bucketIdx % raw.size
                    val opts = List(raw.size) { i -> raw[(i + rot) % raw.size] }
                    DailyLogicChallenge(
                        badgeAr = "تحليل متتالية متقدمة",
                        badgeEn = "Advanced Sequence Logic",
                        promptAr = "اكتشف القاعدة الذكية:  \u200E$s1, $s2, $s3, ?\u200E",
                        promptEn = "Spot the growing rule: $s1, $s2, $s3, ?",
                        options = opts.map { "$it" },
                        correctIndex = opts.indexOf(ans),
                        tipAr = "القفزة تتضاعف (+$step، +${step * 2}، ثم +${step * 3})!",
                        tipEn = "The jump grows (+$step, +${step * 2}, then +${step * 3})!"
                    )
                }
            }
        }
    }

    val allDays: List<DayPlan90> by lazy { (1..TOTAL_DAYS).map { planForDay(it, 6) } }
    fun allDaysForAge(childAge: Int): List<DayPlan90> = (1..TOTAL_DAYS).map { planForDay(it, childAge) }
}
