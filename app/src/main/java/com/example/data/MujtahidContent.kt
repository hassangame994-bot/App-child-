package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

data class FoundationLesson(
    val id: String,
    val number: Int,
    val questionAr: String,
    val questionEn: String,
    val answerAr: String,
    val answerEn: String,
    val storyAr: String,
    val storyEn: String,
    val quizOptionsAr: List<String>,
    val quizOptionsEn: List<String>,
    val correctIndex: Int,
    val artCode: String,
    val accent: Color
)

data class ProphetStory(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val accent: Color,
    val pages: List<ProphetPage>,
    val quizQuestionAr: String,
    val quizQuestionEn: String,
    val quizOptionsAr: List<String>,
    val quizOptionsEn: List<String>,
    val correctIndex: Int
)

data class ProphetPage(
    val textAr: String,
    val textEn: String,
    val artCode: String,
    val bgTop: Color,
    val bgBottom: Color
)

data class VoiceNasheed(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val linesAr: List<String>,
    val linesEn: List<String>,
    val artCode: String,
    val accent: Color
)

data class ColoringTemplate(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val accent: Color
)

data class TinyCoderLevel(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val gridSize: Int,
    val startCol: Int,
    val startRow: Int,
    val goalCol: Int,
    val goalRow: Int,
    val obstacles: Set<Pair<Int, Int>>,
    val maxSteps: Int
)

data class DailyWordItem(
    val artCode: String,
    val wordAr: String,
    val wordEn: String,
    val speakAr: String,
    val speakEn: String
)

data class DailyDayPlan(
    val dayNumber: Int,
    val themeAr: String,
    val themeEn: String,
    val tomorrowPreviewAr: String,
    val tomorrowPreviewEn: String,
    val accent: Color,
    val foundationIndex: Int,
    val wordItems: List<DailyWordItem>,
    val situationIndex: Int,
    val nasheedIndex: Int,
    val coloringIndex: Int,
    val useColoringStation: Boolean
)

object MujtahidContent {

    val threeFoundations: List<FoundationLesson> = listOf(
        FoundationLesson(
            id = "f_rabb",
            number = 1,
            questionAr = "مَنْ رَبُّكَ؟",
            questionEn = "Who is your Lord?",
            answerAr = "رَبِّيَ اللَّهُ",
            answerEn = "My Lord is Allah",
            storyAr = "ربّي هو الله الذي خلقني وخلق الشمس والقمر والبحار والأزهار، ويرزقني ويحفظني في كل لحظة، لذلك أقول دائماً: الحمد لله!",
            storyEn = "My Lord is Allah, who created me, the sun, moon, oceans, and flowers, and cares for me every single moment. So I always say: Alhamdulillah!",
            quizOptionsAr = listOf("الله ربّي وخالقي", "الشجرة", "اللعبة"),
            quizOptionsEn = listOf("Allah, my Lord & Creator", "A tree", "A toy"),
            correctIndex = 0,
            artCode = "sun",
            accent = NoorTeal
        ),
        FoundationLesson(
            id = "f_din",
            number = 2,
            questionAr = "مَا دِينُكَ؟",
            questionEn = "What is your religion?",
            answerAr = "دِينِيَ الْإِسْلَامُ",
            answerEn = "My religion is Islam",
            storyAr = "ديني هو الإسلام الجميل، يعلّمني الصدق والرحمة والنظافة وبرّ ماما وبابا وحب الخير لكل الناس.",
            storyEn = "My religion is Islam — it teaches me honesty, kindness, cleanliness, loving Mom and Dad, and being good to everyone.",
            quizOptionsAr = listOf("الإسلام دين الرحمة", "اللعب فقط", "الغضب"),
            quizOptionsEn = listOf("Islam, religion of kindness", "Only playing", "Being angry"),
            correctIndex = 0,
            artCode = "moon",
            accent = NoorOcean
        ),
        FoundationLesson(
            id = "f_nabi",
            number = 3,
            questionAr = "مَنْ نَبِيُّكَ؟",
            questionEn = "Who is your Prophet?",
            answerAr = "نَبِيِّي مُحَمَّدٌ ﷺ",
            answerEn = "My Prophet is Muhammad ﷺ",
            storyAr = "نبيي محمد ﷺ هو الصادق الأمين، أرسله الله رحمة للعالمين يعلّمنا أجمل الأخلاق وكيف نحب الله ونطيع والدينا.",
            storyEn = "My Prophet is Muhammad ﷺ, the truthful and trustworthy, sent as a mercy to teach us the best manners and love for Allah.",
            quizOptionsAr = listOf("سيدنا محمد ﷺ", "رجل مجهول", "لا أعرف"),
            quizOptionsEn = listOf("Prophet Muhammad ﷺ", "A stranger", "I don't know"),
            correctIndex = 0,
            artCode = "star",
            accent = NoorCoral
        )
    )

    val prophetStories: List<ProphetStory> = listOf(
        ProphetStory(
            id = "p_adam",
            nameAr = "سيدنا آدم عليه السلام",
            nameEn = "Prophet Adam (AS)",
            subtitleAr = "أول إنسان وعلّمنا الأسماء والرحمة",
            subtitleEn = "The first human & learning names",
            accent = NoorMeadow,
            pages = listOf(
                ProphetPage(
                    "خلق الله سبحانه وتعالى سيدنا آدم عليه السلام أول إنسان، وعلّمه أسماء الأشياء الجميلة في الكون.",
                    "Allah created Prophet Adam (AS) as the very first human and taught him the names of wonderful things.",
                    "leaf", Color(0xFFDCFCE7), Color(0xFFBBF7D0)
                ),
                ProphetPage(
                    "تعلّمنا من قصته أن نقول «الحمد لله» على نعم الله، وإذا أخطأنا نعتذر إلى الله فوراً ونتوب بلطف.",
                    "We learn from him to say Alhamdulillah for blessings, and whenever we make a mistake, to ask Allah to forgive us.",
                    "heart", Color(0xFFFEF3C7), Color(0xFFFDE68A)
                ),
                ProphetPage(
                    "الله غفور رحيم يحب الأطفال الصادقين الذين يحبون التعلّم والاعتذار عند الخطأ.",
                    "Allah is Forgiving and Merciful and loves honest children who keep learning and say sorry kindly.",
                    "sun", Color(0xFFBAE6FD), Color(0xFFDCFCE7)
                )
            ),
            quizQuestionAr = "ماذا نتعلّم من قصة سيدنا آدم عليه السلام؟",
            quizQuestionEn = "What do we learn from Prophet Adam (AS)?",
            quizOptionsAr = listOf("الاعتذار وطلب المغفرة من الله", "العناد", "إهمال التعلّم"),
            quizOptionsEn = listOf("Saying sorry & asking Allah to forgive us", "Being stubborn", "Ignoring learning"),
            correctIndex = 0
        ),
        ProphetStory(
            id = "p_nuh",
            nameAr = "سيدنا نوح عليه السلام",
            nameEn = "Prophet Nuh (AS)",
            subtitleAr = "قصة الصبر والسفينة الكبيرة",
            subtitleEn = "Patience & the giant ship",
            accent = NoorOcean,
            pages = listOf(
                ProphetPage(
                    "كان سيدنا نوح عليه السلام صبوراً جداً، يدعو الناس بلطف لعبادة الله الواحد ويصبر على تعبهم.",
                    "Prophet Nuh (AS) was super patient, kindly calling people to worship Allah alone.",
                    "droplet", Color(0xFFBAE6FD), Color(0xFF7DD3FC)
                ),
                ProphetPage(
                    "أمره الله أن يصنع سفينة خشبية كبيرة ليحفظ فيها المؤمنين والحيوانات من المطر الكثير.",
                    "Allah guided him to build a huge wooden ship to keep believers and animals safe from the big rain.",
                    "fish", Color(0xFF93C5FD), Color(0xFF38BDF8)
                ),
                ProphetPage(
                    "ركب الجميع السفينة وهم يقولون: بسم الله! فنجّاهم الله برحمته. ما شاء الله على ثواب الصبر!",
                    "Everyone boarded saying Bismillah, and Allah kept them safe by His mercy. Patience always brings blessings!",
                    "sun", Color(0xFFFEF9C3), Color(0xFFBAE6FD)
                )
            ),
            quizQuestionAr = "ماذا بنى سيدنا نوح عليه السلام بأمر الله؟",
            quizQuestionEn = "What did Prophet Nuh (AS) build by Allah's command?",
            quizOptionsAr = listOf("سفينة كبيرة", "صاروخاً", "سيارة سباق"),
            quizOptionsEn = listOf("A big ship", "A rocket", "A race car"),
            correctIndex = 0
        ),
        ProphetStory(
            id = "p_ibrahim",
            nameAr = "سيدنا إبراهيم عليه السلام",
            nameEn = "Prophet Ibrahim (AS)",
            subtitleAr = "التفكير المنطقي والبحث عن الحق",
            subtitleEn = "Thinking logically & loving Allah",
            accent = NoorLavender,
            pages = listOf(
                ProphetPage(
                    "كان سيدنا إبراهيم عليه السلام ذكياً جداً، ينظر إلى السماء ليلاً ويفكر: من خلق النجوم والقمر والشمس؟",
                    "Prophet Ibrahim (AS) was very thoughtful. He looked at the sky and asked: Who created the stars, moon, and sun?",
                    "star", Color(0xFF312E81), Color(0xFF4C1D95)
                ),
                ProphetPage(
                    "لاحظ أن الكوكب يغيب والقمر يغيب والشمس تغيب، ففهم بعقله أن الله وحده هو الخالق الذي لا يغيب أبداً!",
                    "He noticed the star, moon, and sun all disappear, so he understood logically that Allah alone is the everlasting Creator!",
                    "moon", Color(0xFF1E1B4B), Color(0xFF312E81)
                ),
                ProphetPage(
                    "قال بفرح: الله أكبر! وجّهُ قلبي للذي فطر السماوات والأرض. التفكير الجميل يقرّبنا من الله.",
                    "He praised Allah happily! Good thinking helps us recognize Allah's greatness in everything.",
                    "planet", Color(0xFFDDD6FE), Color(0xFFBAE6FD)
                )
            ),
            quizQuestionAr = "ماذا علّمنا سيدنا إبراهيم عليه السلام عندما تأمل السماء؟",
            quizQuestionEn = "What did Prophet Ibrahim (AS) teach us by looking at the sky?",
            quizOptionsAr = listOf("التفكير المنطقي ومعرفة خالق الكون", "عدم السؤال أبداً", "النوم باكراً فقط"),
            quizOptionsEn = listOf("Thinking logically to know Allah", "Never asking questions", "Only sleeping"),
            correctIndex = 0
        ),
        ProphetStory(
            id = "p_yunus",
            nameAr = "سيدنا يونس عليه السلام",
            nameEn = "Prophet Yunus (AS)",
            subtitleAr = "قصة الحوت والدعاء الجميل",
            subtitleEn = "The whale & the sweet prayer",
            accent = NoorTeal,
            pages = listOf(
                ProphetPage(
                    "في وسط البحر العميق ابتلع حوت عظيم سيدنا يونس عليه السلام، ولم يؤذه لأن الله كان يحفظه.",
                    "In the deep sea, a huge whale swallowed Prophet Yunus (AS), keeping him safe by Allah's command.",
                    "fish", Color(0xFF0F766E), Color(0xFF14B8A6)
                ),
                ProphetPage(
                    "دعا الله في الظلام بخشوع: لا إله إلا أنت سبحانك إني كنت من الظالمين.",
                    "He prayed softly to Allah for forgiveness with a sincere heart.",
                    "droplet", Color(0xFF134E4A), Color(0xFF0D9488)
                ),
                ProphetPage(
                    "سمع الله دعاءه وأخرجه سالماً على الشاطئ، فتعلمنا أن ندعو الله دائماً في كل وقت!",
                    "Allah answered his prayer and brought him safely to shore. Allah always hears us when we call on Him!",
                    "sun", Color(0xFFCCFBF1), Color(0xFFFEF3C7)
                )
            ),
            quizQuestionAr = "ماذا فعل سيدنا يونس عليه السلام عندما كان في بطن الحوت؟",
            quizQuestionEn = "What did Prophet Yunus (AS) do inside the whale?",
            quizOptionsAr = listOf("دعا الله واستغفره", "غضب وصرخ", "نام ولم يدعُ"),
            quizOptionsEn = listOf("Prayed to Allah sincerely", "Got angry", "Forgot Allah"),
            correctIndex = 0
        ),
        ProphetStory(
            id = "p_muhammad",
            nameAr = "سيدنا محمد ﷺ",
            nameEn = "Prophet Muhammad ﷺ",
            subtitleAr = "الصادق الأمين ورحمته بالصغار",
            subtitleEn = "The truthful & gentle to children",
            accent = NoorCoral,
            pages = listOf(
                ProphetPage(
                    "كان نبينا محمد ﷺ منذ صغره لطيفاً صادقاً يحبه الجميع ويقولون عنه: الصادق الأمين!",
                    "Even as a boy, Prophet Muhammad ﷺ was so honest and gentle that everyone called him the Truthful and Trustworthy!",
                    "heart", Color(0xFFFFEDD5), Color(0xFFFECACA)
                ),
                ProphetPage(
                    "كان ﷺ يحب الأطفال جداً، يبتسم لهم ويسلّم عليهم ويعلمهم: سمّ الله وكل بيمينك.",
                    "He ﷺ loved children dearly, smiled at them, greeted them kindly, and taught them gentle manners.",
                    "star", Color(0xFFFEF3C7), Color(0xFFFFEDD5)
                ),
                ProphetPage(
                    "ونحن نحب نبينا محمداً ﷺ ونقتدي بأخلاقه في الصدق والرحمة وبرّ الوالدين كل يوم.",
                    "We love Prophet Muhammad ﷺ and follow his kindness, honesty, and respect for parents every day!",
                    "flower", Color(0xFFDCFCE7), Color(0xFFFEF3C7)
                )
            ),
            quizQuestionAr = "بماذا كان يُلقَّب نبينا محمد ﷺ؟",
            quizQuestionEn = "What loving title was Prophet Muhammad ﷺ known by?",
            quizOptionsAr = listOf("الصادق الأمين", "السريع فقط", "القاسي"),
            quizOptionsEn = listOf("The Truthful & Trustworthy", "Only fast", "Strict"),
            correctIndex = 0
        )
    )

    /**
     * Rhythmic, gentle spoken-sung Nasheeds strictly VOICE ONLY (zero musical instruments!).
     */
    val voiceNasheeds: List<VoiceNasheed> = listOf(
        VoiceNasheed(
            id = "n_bismillah",
            titleAr = "نشيد بسم الله",
            titleEn = "Bismillah Chant",
            subtitleAr = "بصوت فقط • بلا موسيقى",
            subtitleEn = "Voice only • No music",
            linesAr = listOf(
                "بِسْمِ اللَّهِ أَبْدَأُ يَوْمِي",
                "بِسْمِ اللَّهِ أَقْرَأُ دَرْسِي",
                "بِسْمِ اللَّهِ آكُلُ طَعَامِي",
                "وَالْحَمْدُ لِلَّهِ رَبِّي وَرَبِّكَ!"
            ),
            linesEn = listOf(
                "Bismillah I start my day!",
                "Bismillah I read and play!",
                "Bismillah before I eat!",
                "Alhamdulillah, life is sweet!"
            ),
            artCode = "sun",
            accent = NoorTeal
        ),
        VoiceNasheed(
            id = "n_three",
            titleAr = "نشيد الأصول الثلاثة",
            titleEn = "Three Foundations Chant",
            subtitleAr = "بصوت فقط • بلا موسيقى",
            subtitleEn = "Voice only • No music",
            linesAr = listOf(
                "رَبِّيَ اللَّهُ خَالِقُ السَّمَاءْ",
                "دِينِي الْإِسْلَامُ نُورٌ وَضِيَاءْ",
                "نَبِيِّي مُحَمَّدٌ صَادِقٌ أَمِينْ",
                "نُحِبُّهُ دَوْماً رَحْمَةً لِلْعَالَمِينْ!"
            ),
            linesEn = listOf(
                "Allah is my Lord above!",
                "Islam fills my heart with love!",
                "Muhammad is my Prophet dear!",
                "Kind and honest, far and near!"
            ),
            artCode = "moon",
            accent = NoorOcean
        ),
        VoiceNasheed(
            id = "n_mama",
            titleAr = "نشيد أحب ماما وبابا",
            titleEn = "I Love Mom & Dad",
            subtitleAr = "بصوت فقط • بلا موسيقى",
            subtitleEn = "Voice only • No music",
            linesAr = listOf(
                "مَامَا تُنَادِي أَسْرِعُ حَالاً",
                "حَاضِرْ يَا مَامَا بِابْتِسَامَةْ!",
                "بَابَا يُسَاعِدُنِي وَيُعَلِّمُنِي",
                "جَزَاكُمَا اللَّهُ خَيْراً دَائِماً!"
            ),
            linesEn = listOf(
                "When Mom calls, I answer fast!",
                "Coming Mom, with smiles that last!",
                "Dad helps me learn and grow each day,",
                "Thank you both in every way!"
            ),
            artCode = "heart",
            accent = NoorCoral
        ),
        VoiceNasheed(
            id = "n_animals",
            titleAr = "نشيد أصدقاء الغابة للصغار",
            titleEn = "Little Friends Chant",
            subtitleAr = "مناسب لعمر ٢–٤ سنوات • بلا موسيقى",
            subtitleEn = "Toddler friendly • No music",
            linesAr = listOf(
                "أَسَدٌ قَوِيٌّ يَمْشِي بِهُدُوءْ",
                "أَرْنَبٌ لَطِيفٌ يَقْفِزُ فَوْقْ",
                "نَحْلَةٌ تَصْنَعُ عَسَلاً حُلْواً",
                "سُبْحَانَ اللَّهِ خَالِقَ الْجَمِيعْ!"
            ),
            linesEn = listOf(
                "Lion walks so proud and slow,",
                "Rabbit hops both high and low!",
                "Busy bee makes honey sweet,",
                "SubhanAllah for all we meet!"
            ),
            artCode = "lion",
            accent = NoorMeadow
        ),
        VoiceNasheed(
            id = "n_thanks",
            titleAr = "نشيد الحمد لله",
            titleEn = "Alhamdulillah Song",
            subtitleAr = "بصوت فقط • بلا موسيقى",
            subtitleEn = "Voice only • No music",
            linesAr = listOf(
                "عِنْدَمَا أَسْتَيْقِظُ: الْحَمْدُ لِلَّهْ",
                "عِنْدَمَا أَشْبَعُ: الْحَمْدُ لِلَّهْ",
                "عِنْدَمَا أَفْرَحُ: مَا شَاءَ اللَّهْ",
                "وَقَبْلَ نَوْمِي: بِاسْمِكَ اللَّهُمَّ!"
            ),
            linesEn = listOf(
                "When I wake: Alhamdulillah!",
                "When I eat: Alhamdulillah!",
                "When I smile: MashaAllah!",
                "Before I sleep: In Your name, Allah!"
            ),
            artCode = "star",
            accent = NoorLavender
        )
    )

    val coloringTemplates: List<ColoringTemplate> = listOf(
        ColoringTemplate("col_mosque", "مسجد النور", "Bright Masjid", NoorTeal),
        ColoringTemplate("col_flower", "زهرة الربيع", "Spring Flower", NoorCoral),
        ColoringTemplate("col_fish", "سمكة البحر", "Ocean Fish", NoorOcean),
        ColoringTemplate("col_moon", "الهلال والنجوم", "Moon & Stars", NoorLavender),
        ColoringTemplate("col_butterfly", "فراشة ملونة", "Rainbow Butterfly", NoorRose),
        ColoringTemplate("col_rocket", "صاروخ المغامرة", "Space Rocket", NoorGoldDark)
    )

    val tinyCoderLevels: List<TinyCoderLevel> = listOf(
        TinyCoderLevel("c1", "ساعد نور يصل للنجمة!", "Help Noor reach the star!", 4, 0, 3, 2, 3, emptySet(), 4),
        TinyCoderLevel("c2", "اصعد لأعلى ثم يميناً!", "Go up, then right!", 4, 0, 3, 2, 1, setOf(1 to 3), 6),
        TinyCoderLevel("c3", "تجاوز الصخرة بذكاء!", "Hop around the rock!", 4, 0, 2, 3, 2, setOf(1 to 2, 2 to 2), 7),
        TinyCoderLevel("c4", "رحلة الكأس الذهبي!", "Reach the golden trophy!", 4, 0, 3, 3, 0, setOf(1 to 2, 2 to 1), 8)
    )

    val dailyPlans: List<DailyDayPlan> = listOf(
        DailyDayPlan(
            dayNumber = 1,
            themeAr = "يوم البداية: مَن رَبّي؟",
            themeEn = "Day 1: Who is my Lord?",
            tomorrowPreviewAr = "بكره: ديني الإسلام + كلمات جديدة + تلوين السمكة!",
            tomorrowPreviewEn = "Tomorrow: My religion Islam + new words + fish painting!",
            accent = NoorTeal,
            foundationIndex = 0,
            wordItems = listOf(
                DailyWordItem("lion", "أسد", "Lion", "أَسَدٌ... قُلْ مَعِي: أَسَد!", "Lion! Say it with me: Lion!"),
                DailyWordItem("apple", "تفاحة", "Apple", "تُفَّاحَةٌ... قُلْ بِسْمِ اللَّه قَبْلَ الْأَكْل!", "Apple! Say Bismillah before eating!"),
                DailyWordItem("sun", "شمس", "Sun", "شَمْسٌ... الْحَمْدُ لِلَّهِ عَلَى ضَوْءِ الشَّمْس!", "Sun! Alhamdulillah for bright sunshine!")
            ),
            situationIndex = 0,
            nasheedIndex = 0,
            coloringIndex = 0,
            useColoringStation = true
        ),
        DailyDayPlan(
            dayNumber = 2,
            themeAr = "يوم الرحمة: ما دِيني؟",
            themeEn = "Day 2: My religion Islam",
            tomorrowPreviewAr = "بكره: نبيّي محمد ﷺ + نشيد جميل + ألعاب ذكية!",
            tomorrowPreviewEn = "Tomorrow: Prophet Muhammad ﷺ + voice chant + smart quiz!",
            accent = NoorOcean,
            foundationIndex = 1,
            wordItems = listOf(
                DailyWordItem("rabbit", "أرنب", "Rabbit", "أَرْنَبٌ لَطِيفٌ يَقْفِز!", "Cute hopping rabbit!"),
                DailyWordItem("fish", "سمكة", "Fish", "سَمَكَةٌ تَسْبَحُ فِي الْمَاء!", "Fish swimming in the ocean!"),
                DailyWordItem("moon", "قمر", "Moon", "قَمَرٌ يُنِيرُ السَّمَاءَ لَيْلاً!", "Moon shining peacefully at night!")
            ),
            situationIndex = 1,
            nasheedIndex = 1,
            coloringIndex = 2,
            useColoringStation = false
        ),
        DailyDayPlan(
            dayNumber = 3,
            themeAr = "يوم المحبة: مَن نَبِيّي؟",
            themeEn = "Day 3: Prophet Muhammad ﷺ",
            tomorrowPreviewAr = "بكره: الصدق والأمانة + تلوين الفراشة!",
            tomorrowPreviewEn = "Tomorrow: Honesty + butterfly coloring!",
            accent = NoorCoral,
            foundationIndex = 2,
            wordItems = listOf(
                DailyWordItem("star", "نجمة", "Star", "نَجْمَةٌ تَتَلَأْلَأُ فِي السَّمَاء!", "Twinkling golden star!"),
                DailyWordItem("bee", "نحلة", "Bee", "نَحْلَةٌ تَصْنَعُ الْعَسَلَ اللَّذِيذ!", "Busy bee making honey!"),
                DailyWordItem("flower", "وردة", "Flower", "وَرْدَةٌ جَمِيلَةٌ... مَا شَاءَ اللَّه!", "Pretty flower! MashaAllah!")
            ),
            situationIndex = 2,
            nasheedIndex = 2,
            coloringIndex = 1,
            useColoringStation = true
        ),
        DailyDayPlan(
            dayNumber = 4,
            themeAr = "يوم الشكر والكلمات الطيبة",
            themeEn = "Day 4: Kind Words & Thanks",
            tomorrowPreviewAr = "بكره: المحافظة على الماء + نشيد الغابة!",
            tomorrowPreviewEn = "Tomorrow: Saving water + forest chant!",
            accent = NoorMeadow,
            foundationIndex = 0,
            wordItems = listOf(
                DailyWordItem("butterfly", "فراشة", "Butterfly", "فَرَاشَةٌ مُلَوَّنَةٌ... مَا شَاءَ اللَّه!", "Colorful butterfly!"),
                DailyWordItem("owl", "بومة", "Owl", "بُومَةٌ ذَكِيَّةٌ!", "Wise friendly owl!"),
                DailyWordItem("banana", "موزة", "Banana", "مَوْزَةٌ لَذِيذَةٌ... الْحَمْدُ لِلَّه!", "Yummy banana! Alhamdulillah!")
            ),
            situationIndex = 3,
            nasheedIndex = 3,
            coloringIndex = 4,
            useColoringStation = false
        ),
        DailyDayPlan(
            dayNumber = 5,
            themeAr = "يوم النظافة وحفظ الماء",
            themeEn = "Day 5: Cleanliness & Water",
            tomorrowPreviewAr = "بكره: الرفق بالحيوان + صاروخ التلوين!",
            tomorrowPreviewEn = "Tomorrow: Kindness to animals + rocket painting!",
            accent = NoorLavender,
            foundationIndex = 1,
            wordItems = listOf(
                DailyWordItem("droplet", "قطرة ماء", "Water drop", "قَطْرَةُ مَاءٍ نِعْمَةٌ مِنَ اللَّه!", "A precious drop of water!"),
                DailyWordItem("panda", "باندا", "Panda", "بَانْدَا لَطِيفٌ!", "Cute fluffy panda!"),
                DailyWordItem("planet", "كوكب", "Planet", "كَوْكَبٌ كَبِيرٌ... اللَّهُ أَكْبَر!", "Big planet! Allahu Akbar!")
            ),
            situationIndex = 4,
            nasheedIndex = 4,
            coloringIndex = 5,
            useColoringStation = true
        )
    )

    fun planForDay(dayNumber: Int): DailyDayPlan {
        val idx = (dayNumber - 1).coerceAtLeast(0) % dailyPlans.size
        return dailyPlans[idx].copy(dayNumber = dayNumber)
    }
}
