package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

data class InteractiveSceneItem(
    val id: String,
    val kind: DailyMiniLessonKind,
    val badgeAr: String,
    val badgeEn: String,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val citationAr: String = "",
    val citationEn: String = "",
    val sceneKey: String,
    val accent: Color,
    val surahNumber: Int? = null,
    val ayahNumber: Int? = null,
    val quizzes: List<VideoQuizQuestion>
) {
    fun quizzesForAge(age: Int): List<VideoQuizQuestion> = when {
        age <= 4 -> listOf(
            quizzes.first().let { q ->
                if (q.optionsAr.size > 2) {
                    val wrongIdx = if (q.correctIndex == 0) 1 else 0
                    val keepCorrectFirst = (id.hashCode() and 1) == 0
                    q.copy(
                        optionsAr = if (keepCorrectFirst) listOf(q.optionsAr[q.correctIndex], q.optionsAr[wrongIdx]) else listOf(q.optionsAr[wrongIdx], q.optionsAr[q.correctIndex]),
                        optionsEn = if (keepCorrectFirst) listOf(q.optionsEn[q.correctIndex], q.optionsEn[wrongIdx]) else listOf(q.optionsEn[wrongIdx], q.optionsEn[q.correctIndex]),
                        correctIndex = if (keepCorrectFirst) 0 else 1
                    )
                } else q
            }
        )
        age <= 6 -> quizzes.take(2)
        age <= 8 -> quizzes.take(2.coerceAtLeast(quizzes.size.coerceAtMost(3)))
        else -> quizzes
    }
}

/**
 * 48 completely unique interactive scenes, Quranic contemplations, Sahaba theaters,
 * Sahih Hadith adventures, and Science/Nature discovery labs covering every non-video day
 * of the 90-day journey without a single repeated scene!
 */
object InteractiveScenes48 {

    private fun q(ar: String, en: String, oAr: List<String>, oEn: List<String>, c: Int, tier: Int) =
        VideoQuizQuestion(ar, en, oAr, oEn, c, tier)

    val all48Scenes: List<InteractiveSceneItem> = listOf(
        // 1..15: Month 1 Interactive Adventures (Foundations, Quran Contemplation & Sahaba)
        InteractiveSceneItem(
            id = "sc_01_rabb",
            kind = DailyMiniLessonKind.FOUNDATION,
            badgeAr = "الأصل الأول • مشهد تفاعلي",
            badgeEn = "Foundation 1 • Interactive",
            titleAr = "مَنْ رَبُّكَ؟ رَبِّيَ اللَّهُ",
            titleEn = "Who Is Your Lord? Allah!",
            bodyAr = "انظر إلى السماء الواسعة والأزهار والماء العذب. ربّنا الله وحده هو الذي خلقنا ويرزقنا ويحفظنا كل لحظة، لذلك نحبه ونشكره ونقول دائماً: الحمد لله!",
            bodyEn = "Look at the bright sky, flowers, and clean water. Allah alone created us and cares for us every second, so we thank Him and say Alhamdulillah!",
            citationAr = "الأصول الثلاثة للأطفال • الدرس ١",
            citationEn = "Three Foundations • Lesson 1",
            sceneKey = "sky",
            accent = NoorTeal,
            quizzes = listOf(
                q("مَنْ ربّنا الذي خلقنا ويرزقنا؟", "Who is our Lord & Creator?", listOf("الله سبحانه وتعالى", "الشمس", "القمر"), listOf("Allah Almighty", "The Sun", "The Moon"), 0, 1),
                q("ماذا نقول لنشكر الله على نعمه؟", "What do we say to thank Allah?", listOf("الحمد لله", "لا شيء", "أتذمر"), listOf("Alhamdulillah", "Nothing", "Complain"), 0, 2),
                q("كيف نشكر الله عملياً على نعمة الصحة والماء؟", "How do we thank Allah in action?", listOf("نحفظ النعم ولا نسرف", "نهملها", "نرمي الطعام"), listOf("Protect blessings & avoid waste", "Waste", "Ignore"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_02_fatihah_1",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة الفاتحة",
            badgeEn = "Quran Contemplation • Al-Fatihah",
            titleAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            titleEn = "Starting with Bismillah",
            bodyAr = "الآية الأولى في كتاب الله تفتتح لنا كل عمل جميل! عندما نقول «بسم الله» قبل الأكل أو القراءة أو اللعب، يبارك الله لنا ويحفظنا برحمته الواسعة.",
            bodyEn = "The very first verse teaches us to begin every good action in Allah's name—calling upon His infinite mercy before eating, reading, or playing.",
            citationAr = "سورة الفاتحة • الآية ١",
            citationEn = "Surah Al-Fatihah • Ayah 1",
            sceneKey = "masjid",
            accent = NoorCoral,
            surahNumber = 1,
            ayahNumber = 1,
            quizzes = listOf(
                q("ماذا نقول قبل أن نبدأ أي عمل جميل؟", "What do we say before good deeds?", listOf("بسم الله", "ننسى الذكر", "نغضب"), listOf("Bismillah", "Nothing", "Get upset"), 0, 1),
                q("ما صفة الله المذكورة مرتين في البسملة؟", "Which attribute is repeated in Bismillah?", listOf("الرحمة الواسعة", "الشدة فقط", "الصمت"), listOf("Vast Mercy", "Strictness", "Silence"), 0, 2),
                q("لماذا سُمّيت الفاتحة بأمّ الكتاب؟", "Why is Al-Fatihah called Mother of the Book?", listOf("لأنها تجمع معاني التوحيد والدعاء والشكر", "لأنها أطول سورة", "لأنها تُقرأ مرة"), listOf("It summarizes faith, gratitude & prayer", "Longest chapter", "Read once"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_03_din",
            kind = DailyMiniLessonKind.FOUNDATION,
            badgeAr = "الأصل الثاني • مشهد تفاعلي",
            badgeEn = "Foundation 2 • Interactive",
            titleAr = "مَا دِينُكَ؟ دِينِيَ الْإِسْلَامُ",
            titleEn = "My Religion Is Islam",
            bodyAr = "ديني الإسلام معناه الاستسلام لله بمحبة وطاعة، وهو دين النظافة والصدق وبرّ الوالدين والرفق بالناس والحيوان، ومعنا في كل مكان وفي كل يوم.",
            bodyEn = "Islam means loving and obeying Allah peacefully—living with honesty, cleanliness, kindness to parents, and gentleness toward every creature.",
            citationAr = "الأصول الثلاثة للأطفال • الدرس ٢",
            citationEn = "Three Foundations • Lesson 2",
            sceneKey = "kaaba",
            accent = NoorOcean,
            quizzes = listOf(
                q("ما اسم ديننا الجميل؟", "What is our beautiful religion?", listOf("الإسلام", "العناد", "الكسل"), listOf("Islam", "Stubbornness", "Laziness"), 0, 1),
                q("بماذا يأمرنا الإسلام مع ماما وبابا؟", "What does Islam teach about parents?", listOf("برّهما وطاعتهما بلطف", "إهمالهما", "رفع الصوت"), listOf("Respect & kindness", "Ignoring", "Shouting"), 0, 2),
                q("كم ركناً لأركان الإسلام الخمسة؟", "How many Pillars of Islam are there?", listOf("خمسة أركان", "ركن واحد", "عشرة"), listOf("Five pillars", "One", "Ten"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_04_fatihah_2",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة الفاتحة",
            badgeEn = "Quran Contemplation • Praise",
            titleAr = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            titleEn = "Alhamdulillah — Gratitude",
            bodyAr = "الحمد يعني الثناء على الله وحبه مع شكره الدائم؛ فالله رب العوالم كلها: السماوات والأرض والبحار والنبات والحيوان، وكل نعمة لدينا منه سبحانه.",
            bodyEn = "Praise belongs to Allah, Lord of every world—oceans, mountains, stars, plants, and animals. Every gift we enjoy comes from Him.",
            citationAr = "سورة الفاتحة • الآية ٢",
            citationEn = "Surah Al-Fatihah • Ayah 2",
            sceneKey = "olive",
            accent = NoorMeadow,
            surahNumber = 1,
            ayahNumber = 2,
            quizzes = listOf(
                q("ماذا نقول عندما نشكر الله دائماً؟", "What phrase means All Praise to Allah?", listOf("الحمد لله", "وداعاً", "لا أعرف"), listOf("Alhamdulillah", "Goodbye", "Unknown"), 0, 1),
                q("مَنْ ربّ العالمين؟", "Who is Lord of all worlds?", listOf("الله وحده", "الطبيعة وحدها", "النجم"), listOf("Allah alone", "Nature itself", "Stars"), 0, 2),
                q("ما الفرق بين الحمد والشكر في هذه الآية؟", "Why does Praise start Surah Al-Fatihah?", listOf("ليتعود القلب محبة الله والثناء عليه قبل الدعاء", "للزينة فقط", "للنوم"), listOf("To fill hearts with love & gratitude before asking", "Decoration", "Sleep"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_05_nabi",
            kind = DailyMiniLessonKind.FOUNDATION,
            badgeAr = "الأصل الثالث • مشهد تفاعلي",
            badgeEn = "Foundation 3 • Interactive",
            titleAr = "مَنْ نَبِيُّكَ؟ مُحَمَّدٌ ﷺ",
            titleEn = "Prophet Muhammad ﷺ",
            bodyAr = "نبينا محمد ﷺ هو الصادق الأمين، كان يحب الأطفال ويمسح على رؤوسهم ويسلّم عليهم، ويعلمنا أن نكون صادقين متعاونين رُحماء بكل مخلوق.",
            bodyEn = "Prophet Muhammad ﷺ was known as the Truthful and Trustworthy. He loved children, greeted them warmly, and taught honesty and mercy.",
            citationAr = "الأصول الثلاثة للأطفال • الدرس ٣",
            citationEn = "Three Foundations • Lesson 3",
            sceneKey = "masjid",
            accent = NoorCoralDark,
            quizzes = listOf(
                q("مَنْ نبينا الذي نقتدي بأخلاقه؟", "Who is our beloved Prophet?", listOf("سيدنا محمد ﷺ", "رجل غريب", "لا أحد"), listOf("Prophet Muhammad ﷺ", "Stranger", "None"), 0, 1),
                q("ما اللقب المشهور لنبينا ﷺ قبل البعثة؟", "What was his famous title?", listOf("الصادق الأمين", "الغاضب", "البخيل"), listOf("Truthful & Trustworthy", "Angry", "Stingy"), 0, 2),
                q("عندما نسمع اسم النبي ﷺ ماذا نقول؟", "What do we say upon hearing his name?", listOf("صلّى الله عليه وسلّم", "نصمت تماماً", "نضحك"), listOf("Salla Allahu alayhi wa sallam", "Silence", "Laugh"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_06_ikhlas",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة الإخلاص",
            badgeEn = "Quran Contemplation • Al-Ikhlas",
            titleAr = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            titleEn = "Pure Faith in One Allah",
            bodyAr = "سورة الإخلاص تعادل ثلث القرآن! فهي تصف ربنا الواحد الأحد الصمد الذي يلجأ إليه الجميع ولا يشبهه أحد، وبهذا الإيمان يمتلئ قلب الطفل شجاعةً وطمأنينة.",
            bodyEn = "Surah Al-Ikhlas equals one-third of the Quran's message—teaching us that Allah is One, Eternal, and incomparable, filling young hearts with courage and peace.",
            citationAr = "سورة الإخلاص • ١–٤",
            citationEn = "Surah Al-Ikhlas • 1–4",
            sceneKey = "sky",
            accent = NoorLavenderDark,
            surahNumber = 112,
            ayahNumber = 1,
            quizzes = listOf(
                q("كم رباً نعبد؟", "How many Creators do we worship?", listOf("الله الواحد الأحد", "كثيرون", "التماثيل"), listOf("One Allah alone", "Many", "Statues"), 0, 1),
                q("ماذا تعني كلمة «الصمد»؟", "What does As-Samad mean?", listOf("الذي تحتاج إليه كل المخلوقات", "الذي يغيب ليلاً", "المحتاج للناس"), listOf("All creation depends upon Him", "Fades at night", "Needs help"), 0, 2),
                q("كم تعدل سورة الإخلاص في الأجر؟", "What is Surah Al-Ikhlas compared to?", listOf("ثلث القرآن الكريم", "عُشره", "صفحة واحدة"), listOf("One-third of the Quran", "One-tenth", "One page"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_07_abubakr",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • الصديق",
            badgeEn = "Sahaba Theater • Abu Bakr",
            titleAr = "أبو بكر الصديق ﷺ وتصديق الحق",
            titleEn = "Abu Bakr's Truthfulness & Generosity",
            bodyAr = "كان أبو بكر الصديق رضي الله عنه أول من آمن من الرجال وصدق النبي ﷺ دون تردد، وكان ينفق ماله سرّاً ليساعد الفقراء ويكفكف دموع الضعفاء.",
            bodyEn = "Abu Bakr (RA) immediately trusted Prophet Muhammad ﷺ with an honest heart and quietly spent his wealth to help the poor and gentle.",
            citationAr = "مناقب الصحابة • الصدق",
            citationEn = "Companions' Virtues • Honesty",
            sceneKey = "oasis",
            accent = NoorGoldDark,
            quizzes = listOf(
                q("لماذا لُقّب أبو بكر بالصديق؟", "Why was Abu Bakr called As-Siddiq?", listOf("لصدقه وتصديقه الحق فوراً", "لغناه فقط", "لسرعته"), listOf("Always truthful & trusted truth right away", "Rich only", "Fast"), 0, 1),
                q("كيف كان يساعد الضعفاء والفقراء؟", "How did he care for those in need?", listOf("بسخاء وتواضع وسرّية", "بتفاخر وأذى", "بتجاهلهم"), listOf("Generously and humbly", "Bragging", "Ignoring"), 0, 2),
                q("ما الدرس الذي نطبقه في مدرستنا وبيتنا؟", "How can we practice this character daily?", listOf("نقول الحق ونساعد المحتاج برفق", "نكذب لننجو", "نحتفظ بكل شيء"), listOf("Speak truth & help quietly", "Lie", "Keep all"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_08_falaq",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة الفلق",
            badgeEn = "Quran Contemplation • Safety",
            titleAr = "حِصْنُ الصَّبَاحِ وَالمَسَاءِ (الفلق)",
            titleEn = "Shield of Dawn — Al-Falaq",
            bodyAr = "علمنا النبي ﷺ أن نقرأ المعوذتين ثلاث مرات صباحاً ومساءً وعند النوم؛ فالله خالق نور الفجر يحفظنا في النهار وفي ظلام الليل ويبعد عنا كل أذى.",
            bodyEn = "Prophet Muhammad ﷺ taught us to recite Al-Falaq morning, evening, and at bedtime—seeking Allah's bright shelter from darkness and any harm.",
            citationAr = "سورة الفلق • ١–٥",
            citationEn = "Surah Al-Falaq • 1–5",
            sceneKey = "moon",
            accent = NoorOceanDark,
            surahNumber = 113,
            ayahNumber = 1,
            quizzes = listOf(
                q("من يحفظنا عندما نخاف من الظلام؟", "Who keeps us safe in the dark?", listOf("الله رب الفلق", "اللعبة", "المصباح وحده"), listOf("Allah, Lord of Daybreak", "Toy", "Lamp alone"), 0, 1),
                q("متى يُستحب قراءة سورة الفلق؟", "When should we recite Al-Falaq?", listOf("في الصباح والمساء وعند النوم", "في العيد فقط", "في الصيف فقط"), listOf("Morning, evening & bedtime", "Once a year", "Summer only"), 0, 2),
                q("ما معنى «الفلق» في اللغة العربية؟", "What does Al-Falaq mean?", listOf("ضوء الصبح الذي يشق الظلام", "البحر", "القمر"), listOf("The breaking light of dawn", "Sea", "Moon"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_09_umar",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • الفاروق",
            badgeEn = "Sahaba Theater • Umar",
            titleAr = "عمر بن الخطاب والعدل والرحمة",
            titleEn = "Umar's Fairness & Care at Night",
            bodyAr = "كان عمر رضي الله عنه يتفقد أحوال العائلات والأطفال ليلاً بنفسه، وحمل الدقيق على ظهره لأمّ وأطفالها الجائعين وقال: أخاف أن يُسأل عمر عنهم يوم القيامة!",
            bodyEn = "Umar (RA) walked neighborhoods at night checking on families, personally carrying flour to a hungry mother and her children so everyone slept peacefully.",
            citationAr = "سيرة الخلفاء • العدل والرحمة",
            citationEn = "Stories of Compassion",
            sceneKey = "home",
            accent = NoorCoral,
            quizzes = listOf(
                q("ماذا فعل عمر عندما علم أن أطفالاً جائعون؟", "What did Umar do hearing children were hungry?", listOf("حمل لهم الطعام بنفسه فوراً", "أغلق الباب", "أرسلهم بعيداً"), listOf("Carried food to them personally", "Closed door", "Ignored"), 0, 1),
                q("ما الصفة العظيمة التي اشتهر بها عمر؟", "What virtue is Umar famous for?", listOf("العدل والرحمة والشجاعة", "البخل", "الغفلة"), listOf("Justice, mercy & courage", "Selfishness", "Carelessness"), 0, 2),
                q("لماذا لم يترك خادمه يحمل الدقيق بدلاً منه؟", "Why did Umar insist on carrying the flour?", listOf("ليشعر بمسؤوليته الكاملة أمام الله", "لأن الخادم نسي", "للعرض فقط"), listOf("He felt personal responsibility before Allah", "Forgot", "Show off"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_10_nas",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة الناس",
            badgeEn = "Quran Contemplation • Peace",
            titleAr = "سُورَةُ النَّاسِ وَطُمَأْنِينَةُ الْقَلْبِ",
            titleEn = "Inner Peace — Surah An-Nas",
            bodyAr = "أحياناً تأتي أفكار حزينة أو تدفعنا للغضب؛ فنقرأ سورة الناس لنستعيذ بالله مَلِك الناس وإله الناس فيطرد الوسواس ويملأ قلوبنا بالهدوء والمحبة.",
            bodyEn = "Whenever angry or worried thoughts whisper to our hearts, Surah An-Nas reminds us to seek refuge in Allah, turning whispers into calm confidence.",
            citationAr = "سورة الناس • ١–٦",
            citationEn = "Surah An-Nas • 1–6",
            sceneKey = "masjid",
            accent = NoorLavender,
            surahNumber = 114,
            ayahNumber = 1,
            quizzes = listOf(
                q("ماذا نفعل لو وسوس لنا الغضب بفعل خطأ؟", "What helps push away bad thoughts?", listOf("أستعيذ بالله وأقرأ سورة الناس", "أكسر لعبتي", "أصرخ"), listOf("Say A'udhu billah & recite An-Nas", "Break toys", "Shout"), 0, 1),
                q("بكم صفة عظيمة وصف الله نفسه في أول السورة؟", "Which three titles of Allah open An-Nas?", listOf("رب الناس وملك الناس وإله الناس", "خالق القمر فقط", "الواحد فقط"), listOf("Lord, King & God of mankind", "Moon maker", "Just One"), 0, 2),
                q("لماذا نختم القرآن بالمعوذتين؟", "Why do we end Quran recitation with Al-Falaq & An-Nas?", listOf("لنحفظ قلوبنا وأخلاقنا بعد التعلم", "لأنها طويلة", "بلا سبب"), listOf("To guard our hearts & good deeds", "Longest", "Random"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_11_kawthar",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة الكوثر",
            badgeEn = "Quran Contemplation • Gratitude",
            titleAr = "شُكْرُ النِّعَمِ وَالْجُودُ (الكوثر)",
            titleEn = "Abundant Blessings — Al-Kawthar",
            bodyAr = "أعطى الله نبينا ﷺ نهر الكوثر في الجنة وخيراً كثيراً، ثم أمره بالصلاة والكرم؛ لأن من يشكر الله لا يكتفي بالكلام بل يصلي ويسعد الآخرين بعطائه.",
            bodyEn = "Allah gifted our Prophet ﷺ endless goodness and Al-Kawthar in Paradise, calling us to respond through prayer and open-handed generosity.",
            citationAr = "سورة الكوثر • ١–٣",
            citationEn = "Surah Al-Kawthar • 1–3",
            sceneKey = "oasis",
            accent = NoorTealDark,
            surahNumber = 108,
            ayahNumber = 1,
            quizzes = listOf(
                q("ما الكوثر؟", "What is Al-Kawthar?", listOf("نهر مبارك وخيرات كثيرة في الجنة", "جبل ثلج", "قطار"), listOf("Blessed river & endless goodness in Jannah", "Snow hill", "Train"), 0, 1),
                q("كيف أمرنا الله أن نشكره في السورة؟", "How does this Surah pair gratitude with action?", listOf("بالصلاة والكرم", "بالبكاء", "بالبخل"), listOf("Through prayer & generosity", "Crying", "Stinginess"), 0, 2),
                q("ماذا نتعلم عن عمل الخير الدائم؟", "What lesson closes Surah Al-Kawthar?", listOf("الذكر الحسن والعمل الصالح يبقيان", "الشر ينتصر", "الغضب يدوم"), listOf("Goodness and kind legacy endure", "Harm wins", "Anger stays"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_12_asr",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "تأمّل قرآني • سورة العصر",
            badgeEn = "Quran Contemplation • Time",
            titleAr = "قِيمَةُ الْوَقْتِ وَالتَّوَاصِي بِالْخَيْرِ",
            titleEn = "Precious Time — Surah Al-Asr",
            bodyAr = "الوقت أثمن كنز نملكه! من يضيع يومه في الغضب والكسل يخسر، أما الفائزون فهم أربعة: الإيمان، العمل الصالح، نصيحة الحق بلطف، والصبر الجميل.",
            bodyEn = "Time is priceless! Surah Al-Asr gives the 4 keys of winners: true faith, good deeds, encouraging truth kindly, and patient perseverance.",
            citationAr = "سورة العصر • ١–٣",
            citationEn = "Surah Al-Asr • 1–3",
            sceneKey = "olive",
            accent = NoorGoldDark,
            surahNumber = 103,
            ayahNumber = 1,
            quizzes = listOf(
                q("بماذا أقسم الله في سورة العصر؟", "What precious gift does Allah swear by?", listOf("الوقت والزمن", "الألعاب", "الذهب"), listOf("Time", "Toys", "Gold"), 0, 1),
                q("ما صفات الفائزين في سورة العصر؟", "Which combination brings victory in Al-Asr?", listOf("الإيمان والعمل الصالح والحق والصبر", "اللعب بلا توقف", "العناد"), listOf("Faith, good deeds, truth & patience", "Nonstop play", "Stubbornness"), 0, 2),
                q("كيف نُطبّق «التواصي بالصبر» مع صديق؟", "How do we share patience with a friend?", listOf("نشجعه بلطف عندما يصعب عليه واجب", "نسخر منه", "نتركه"), listOf("Encourage them gently on hard tasks", "Mock", "Leave"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_13_bilal",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • بلال",
            badgeEn = "Sahaba Theater • Bilal",
            titleAr = "بلال بن رباح وجمال الأذان",
            titleEn = "Bilal's Voice & Calling to Prayer",
            bodyAr = "صبر بلال رضي الله عنه على الأذى بثباته قائلاً: «أحدٌ أحد»، فأكرمه الله بأن أصبح أول مؤذن في الإسلام بصوت عذب يهتف: «حيّ على الصلاة، حيّ على الفلاح»!",
            bodyEn = "Bilal (RA) stayed patient under hardship saying 'Allah is One!', and Allah honored him as Islam's first caller to prayer!",
            citationAr = "سيرة الصحابة • الثبات والنداء",
            citationEn = "Virtues of Bilal (RA)",
            sceneKey = "masjid",
            accent = NoorMeadow,
            quizzes = listOf(
                q("ماذا كان يُنادي بلال في الأذان؟", "What honor did Bilal receive?", listOf("أول مؤذن في الإسلام", "بناء السفن", "جمع الضرائب"), listOf("First caller to prayer (Mu'adhdhin)", "Shipbuilder", "Tax collector"), 0, 1),
                q("ما معنى «حيّ على الفلاح»؟", "What does 'Hayya alal-Falah' mean?", listOf("أقبلوا إلى النجاح والخير", "انصرفوا للعب", "ناموا الآن"), listOf("Come to success & goodness", "Go play", "Sleep"), 0, 2),
                q("كيف نردّد خلف المؤذن لنأخذ الأجر؟", "How should we respond when hearing the Adhan?", listOf("نردد مثله ونقول لا حول ولا قوة إلا بالله عند الحيعلة", "نتحدث بصوت عالٍ", "نغلق أذنينا"), listOf("Repeat after it & say La hawla wa la quwwata illa billah", "Talk loud", "Cover ears"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_14_anas",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • آداب الطفولة",
            badgeEn = "Sahaba Theater • Anas (RA)",
            titleAr = "أنس بن مالك ورحمة النبي ﷺ بالصغار",
            titleEn = "Ten Years Without a Harsh Word",
            bodyAr = "خدم أنس رضي الله عنه نبينا ﷺ منذ كان طفلاً عشر سنوات، وقال بفرح: والله ما قال لي «أُفٍّ» قط، ولا قال لي لشيء فعلته: لِمَ فعلت هذا! هكذا كانت رحمة النبي ﷺ.",
            bodyEn = "Anas (RA) served Prophet Muhammad ﷺ from childhood for ten years and said he never heard a single harsh 'Uff' or scolding—showing perfect gentleness!",
            citationAr = "صحيح البخاري • أخلاق النبوة",
            citationEn = "Sahih al-Bukhari • Gentleness",
            sceneKey = "home",
            accent = NoorRose,
            quizzes = listOf(
                q("كم سنة خدم أنس رضي الله عنه النبي ﷺ؟", "How many years did Anas grow alongside the Prophet ﷺ?", listOf("عشر سنوات", "يومين", "شهراً"), listOf("Ten years", "Two days", "A month"), 0, 1),
                q("كيف كان تعامل النبي ﷺ مع الصغار؟", "How did the Prophet ﷺ treat children?", listOf("بالرحمة واللطف والابتسامة", "بالغضب", "بالتجاهل"), listOf("With mercy, gentleness & smiles", "Anger", "Ignoring"), 0, 2),
                q("ماذا نتعلم عندما يُخطئ أخونا الصغير؟", "How do we imitate this when a little sibling errs?", listOf("نصحّح له بلطف بدون صراخ", "نوبخه بقسوة", "نشتمه"), listOf("Guide kindly without shouting", "Scold harshly", "Insult"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_15_adhkar",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "آداب اليوم • حصن الصباح والمساء",
            badgeEn = "Daily Habits • Morning & Bedtime",
            titleAr = "رحلة الأذكار من الفجر إلى النوم",
            titleEn = "Adhkar Around Our Whole Day",
            bodyAr = "نفتح أعيننا صباحاً بـ «الحمد لله الذي أحيانا»، وعند الأكل «بسم الله»، وعند الشكر «جزاك الله خيراً»، وقبل النوم «باسمك اللهم أموت وأحيا»؛ يومٌ مبارك كله ذكر!",
            bodyEn = "Our whole day shines with remembrance: waking with Alhamdulillah, eating with Bismillah, thanking with JazakAllah Khayr, and sleeping peacefully.",
            citationAr = "الأذكار الصحيحة اليومية",
            citationEn = "Authentic Daily Adhkar",
            sceneKey = "home",
            accent = NoorTeal,
            quizzes = listOf(
                q("متى نقول «جزاك الله خيراً»؟", "When do we say JazakAllahu Khayran?", listOf("عند شكر من ساعدنا", "عند الغضب", "في النوم"), listOf("Thanking someone who helped", "When angry", "Asleep"), 0, 1),
                q("ما دعاء الاستيقاظ في الصباح؟", "What do we praise Allah for on waking?", listOf("لأنه أحيانا بخير وعافية بعد النوم", "للمطر فقط", "للعب فقط"), listOf("Giving us a brand-new healthy morning", "Rain", "Toys"), 0, 2),
                q("أي جملة نختم بها يومنا على السرير؟", "Which Dua brings calm before sleep?", listOf("باسمك اللهم أموت وأحيا", "بسم الله على الطعام", "دعاء السفر"), listOf("Bismika Allahumma amutu wa ahya", "Meal Dua", "Travel Dua"), 0, 3)
            )
        ),

        // 16..29: Month 2 Interactive Adventures (Hadith, Sahaba Courage & Discovery)
        InteractiveSceneItem(
            id = "sc_16_hadith_eating",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • آداب الطعام",
            badgeEn = "Sahih Hadith • Meal Manners",
            titleAr = "«يا غلامُ سَمِّ اللهَ وكلْ بيمينك»",
            titleEn = "Say Bismillah & Eat with Right Hand",
            bodyAr = "علّم النبي ﷺ الفتى الصغير عمر بن أبي سلمة ثلاث قواعد ذهبية على المائدة: نسمي الله في البداية، نأكل باليد اليمنى، ونأكل من أمامنا باحترام.",
            bodyEn = "Prophet Muhammad ﷺ taught young Umar ibn Abi Salamah three table rules: say Bismillah, use the right hand, and eat neatly from your side.",
            citationAr = "صحيح البخاري ٥٣٧٦ • صحيح مسلم ٢٠٢٢",
            citationEn = "Sahih al-Bukhari 5376 & Muslim 2022",
            sceneKey = "home",
            accent = NoorCoral,
            quizzes = listOf(
                q("بأي يد نأكل كما علّمنا النبي ﷺ؟", "Which hand do we eat with?", listOf("اليد اليمنى", "أي يد عشوائياً", "لا يهم"), listOf("Right hand", "Any messy way", "Neither"), 0, 1),
                q("من أين نأكل في الطبق المشترك؟", "Where should we eat from on a shared plate?", listOf("ممّا يلينا أمامنا", "من وسط الصحن البعيد", "من جهة غيرنا"), listOf("From the side closest to us", "Far side", "Others' spot"), 0, 2),
                q("ما الفائدة التربوية من الحديث؟", "Why does this Hadith address a child directly?", listOf("لأن تعلّم الأدب يبدأ من الصغر بلطف", "للتخويف", "للكبار فقط"), listOf("Gentle manners start cheerfully in childhood", "Scare", "Adults only"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_17_hadith_quran",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • نور القرآن",
            badgeEn = "Sahih Hadith • Quran Excellence",
            titleAr = "«خَيْرُكُمْ مَنْ تَعَلَّمَ القُرْآنَ وَعَلَّمَهُ»",
            titleEn = "Best Are Those Who Learn & Teach Quran",
            bodyAr = "كل حرف نقرأه من القرآن له أجر عشر حسنات! وأفضل الأبطال هم من يحبون تلاوة القرآن ويساعدون إخوتهم الصغار على حفظ آياته.",
            bodyEn = "Every letter of Quran brings blessings, and the finest heroes love learning it and helping younger siblings learn too.",
            citationAr = "صحيح البخاري ٥٠٢٧",
            citationEn = "Sahih al-Bukhari 5027",
            sceneKey = "masjid",
            accent = NoorTeal,
            surahNumber = 1,
            ayahNumber = 5,
            quizzes = listOf(
                q("مَنْ خير الناس في هذا الحديث؟", "Who are the best people in this Hadith?", listOf("من تعلّم القرآن وعلّمه", "من ضيع وقته", "من تشاجر"), listOf("Those who learn & teach Quran", "Time wasters", "Fighters"), 0, 1),
                q("كيف نعلّم أخانا الصغير آية واحدة؟", "How can we share what we memorize?", listOf("نقرأها معه بلطف وصبر", "نضحك لو أخطأ", "نمنعه"), listOf("Recite gently with patience", "Laugh", "Refuse"), 0, 2),
                q("مَنْ راوي هذا الحديث الشريف؟", "Who narrated this Sahih Hadith?", listOf("عثمان بن عفان رضي الله عنه", "أبو ذر", "سلمان الفارسي"), listOf("Uthman ibn Affan (RA)", "Abu Dharr", "Salman"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_18_hadith_parents",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • برّ الوالدين",
            badgeEn = "Sahih Hadith • Prayer & Parents",
            titleAr = "الصلاة على وقتها ثم برّ الوالدين",
            titleEn = "Prayer on Time & Loving Parents",
            bodyAr = "سأل ابن مسعود رضي الله عنه النبي ﷺ عن أحبّ الأعمال إلى الله؛ فكان الجواب: الصلاة في وقتها أولاً، ثم برّ ماما وبابا وخدمتهما وحسن الكلام معهما!",
            bodyEn = "Allah loves two deeds above all: praying calmly on time and cherishing Mom and Dad with respectful words and help.",
            citationAr = "صحيح البخاري ٥٢٧ • صحيح مسلم ٨٥",
            citationEn = "Sahih al-Bukhari 527 & Muslim 85",
            sceneKey = "home",
            accent = NoorMeadow,
            quizzes = listOf(
                q("ما أول عمل أحب إلى الله في الحديث؟", "Which deed came first in the Hadith?", listOf("الصلاة على وقتها", "تأخير الصلاة", "الصراخ"), listOf("Prayer on time", "Delaying prayer", "Yelling"), 0, 1),
                q("ما العمل الثاني مباشرةً بعد الصلاة؟", "Which deed follows right after?", listOf("برّ الوالدين وطاعتهما", "ترك الغرفة فوضى", "الغضب"), listOf("Kindness to parents", "Messy room", "Anger"), 0, 2),
                q("كيف نجمع بين برّ الوالدين واللعب؟", "How do we balance play and obeying parents?", listOf("نستجيب لماما وبابا فوراً ثم نكمل بترتيب", "نقول انتظروا ساعة", "نتجاهلهما"), listOf("Respond immediately with joy, then play neatly", "Make wait", "Ignore"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_19_salman",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • الذكاء والتعاون",
            badgeEn = "Sahaba Theater • Teamwork",
            titleAr = "سلمان الفارسي وفكرة الخندق العبقرية",
            titleEn = "Salman's Smart Trench & Teamwork",
            bodyAr = "اقترح سلمان رضي الله عنه فكرة ذكية لحماية المدينة: حفر خندق! لم يقل الصحابة «لا», بل استمعوا للفكرة الجيدة وعملوا يداً بيد حتى بنوا الحصن بأمان.",
            bodyEn = "Salman (RA) suggested a creative safety plan—digging a defensive trench—and the whole community welcomed the idea and worked side-by-side!",
            citationAr = "السيرة النبوية • الشورى والعمل الجماعي",
            citationEn = "Listening & Teamwork",
            sceneKey = "oasis",
            accent = NoorOcean,
            quizzes = listOf(
                q("كيف حمى المسلمون المدينة بعد مشورة سلمان؟", "How did they protect the city together?", listOf("بحفر خندق بتعاون الجميع", "بالكسل", "بالخصام"), listOf("Digging a trench as one team", "Laziness", "Arguing"), 0, 1),
                q("ماذا نتعلم من قبول النبي ﷺ لفكرة سلمان؟", "What does accepting Salman's idea teach?", listOf("الاستماع للأفكار المفيدة من كل صديق", "رفض آراء غيرنا", "التكبر"), listOf("Listen respectfully to helpful ideas", "Reject", "Pride"), 0, 2),
                q("لماذا ينجح العمل الجماعي أسرع من الفردي؟", "Why does teamwork achieve big goals?", listOf("لأن القلوب والأيدي تتقاسم الجهد بفرح", "لأنه صعب", "لا سبب"), listOf("Sharing effort turns big work joyful", "Hard", "No reason"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_20_hadith_purity",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • الطهارة",
            badgeEn = "Sahih Hadith • Cleanliness",
            titleAr = "«الطُّهُورُ شَطْرُ الإِيمَانِ»",
            titleEn = "Cleanliness Is Half of Faith",
            bodyAr = "المسلم يحب أن يكون نظيف اليدين والأسنان والملابس والغرفة والحديقة! فالنظافة والطهارة ليستا للجسد فقط بل تجعلان القلب نشيطاً ومحبوباً عند الله.",
            bodyEn = "Washing hands, brushing teeth, wearing neat clothes, and keeping gardens clean—purity is half of faith!",
            citationAr = "صحيح مسلم ٢٢٣",
            citationEn = "Sahih Muslim 223",
            sceneKey = "ocean",
            accent = NoorTeal,
            quizzes = listOf(
                q("ماذا قال النبي ﷺ عن الطهارة والنظافة؟", "What status did cleanliness receive?", listOf("شطر (نصف) الإيمان", "أمر غير مهم", "للأعياد فقط"), listOf("Half of faith", "Unimportant", "Holidays only"), 0, 1),
                q("أين نطبق النظافة يومياً؟", "Where should we care for cleanliness?", listOf("في جسمنا وملابسنا وغرفتنا والشارع", "في الشارع لا", "في الغرفة فقط"), listOf("Body, clothes, room & nature", "Ignore outdoors", "Room only"), 0, 2),
                q("كيف نجمع بين الوضوء وحفظ الماء؟", "How did the Prophet ﷺ balance Wudu and water?", listOf("بالوضوء المتقن دون إسراف بالماء", "بفتح الصنبور على آخره", "بترك الماء يجري"), listOf("Thorough Wudu without wasting drops", "Flood tap", "Leave running"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_21_uthman",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • الكرم",
            badgeEn = "Sahaba Theater • Generosity",
            titleAr = "عثمان بن عفان وبئر رومة للجميع",
            titleEn = "Uthman's Well of Free Clean Water",
            bodyAr = "عندما احتاج الناس في المدينة إلى ماءٍ عذبٍ مجاني، اشترى عثمان رضي الله عنه بئر رومة وجعلها سبيلاً مفتوحاً يشرب منه الصغير والكبير والطير والحيوان.",
            bodyEn = "When people lacked clean water, Uthman (RA) bought the Ruma well and made it a free gift for children, travelers, and animals alike!",
            citationAr = "مناقب الصحابة • بئر رومة",
            citationEn = "Uthman's Charity Well",
            sceneKey = "oasis",
            accent = NoorOceanDark,
            quizzes = listOf(
                q("ماذا فعل عثمان رضي الله عنه ببئر الماء؟", "What did Uthman do with the well?", listOf("جعل ماءه مجاناً للجميع", "منع الناس منه", "باعه غالياً"), listOf("Shared clean water free for all", "Locked it", "Sold high"), 0, 1),
                q("من استفاد من هذا الخير الجاري؟", "Who benefited from his charity?", listOf("الكبار والصغار والحيوانات", "عثمان وحده", "لا أحد"), listOf("People & animals alike", "Himself only", "No one"), 0, 2),
                q("ما اسم الخير الذي يستمر ثوابه طويلاً؟", "What do we call ongoing helpful charity?", listOf("صدقة جارية", "لعبة يوم", "عمل مؤقت"), listOf("Sadaqah Jariyah (ongoing charity)", "1-day toy", "Temp"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_22_hadith_word",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • الكلمة الطيبة",
            badgeEn = "Sahih Hadith • Kind Words",
            titleAr = "«وَالكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ»",
            titleEn = "Every Kind Word Is Charity",
            bodyAr = "لا تحتاج إلى نقود لتتصدق كل يوم! فكلمة «شكراً»، «من فضلك»، «آسف»، «بارك الله فيك» ترفع القلوب وتُكتب لك عند الله صدقة طيبة.",
            bodyEn = "You don't need money to give charity every hour! Saying Thank you, Please, Sorry, or MashaAllah counts as real charity!",
            citationAr = "صحيح البخاري ٢٩٨٩ • صحيح مسلم ١٠٠٩",
            citationEn = "Sahih al-Bukhari 2989 & Muslim 1009",
            sceneKey = "home",
            accent = NoorLavender,
            quizzes = listOf(
                q("ماذا تُحسب الكلمة اللطيفة الطيبة عند الله؟", "What does a kind word count as?", listOf("صدقة", "خسارة", "صمت"), listOf("Charity (Sadaqah)", "Loss", "Silence"), 0, 1),
                q("اختر مثالاً لكلمة طيبة:", "Pick a kind word example:", listOf("جزاك الله خيراً ومن فضلك", "اسكت عني", "أنت بطيء"), listOf("Please & Thank you", "Be quiet", "You're slow"), 0, 2),
                q("ما تأثير الكلمة الطيبة على الأصدقاء؟", "How do kind words transform a group?", listOf("تُذهب الغضب وتبني صداقة دافئة", "تزيد الخصام", "لا أثر"), listOf("Calm anger & grow warm friendship", "Add fights", "No effect"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_23_khadijah",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة أمهات المؤمنين",
            badgeEn = "Noble Hearts • Khadijah (RA)",
            titleAr = "السيدة خديجة والقلب المشجّع الدافئ",
            titleEn = "Khadijah's Encouraging Support",
            bodyAr = "كانت السيدة خديجة رضي الله عنها أمّاً وزوجةً رحيمةً تدعم الحق وتهدئ الخائف بالكلام الطيب وتكرم الضيف وتعين كل محتاج.",
            bodyEn = "Khadijah (RA) comforted worried hearts with wise, reassuring words, honored guests warmly, and stood loyally beside what is good.",
            citationAr = "السيرة النبوية • التآزر والوفاء",
            citationEn = "Warm Support & Loyalty",
            sceneKey = "home",
            accent = NoorRose,
            quizzes = listOf(
                q("كيف استقبلت السيدة خديجة الخوف والتعب؟", "How did Khadijah comfort worried hearts?", listOf("بكلام مطمئن وتشجيع صادق", "بالتخويف", "بالابتعاد"), listOf("Reassuring words & loyal support", "Scaring", "Leaving"), 0, 1),
                q("ما الدور الذي نلعبه مع أهلنا عند التعب؟", "How can kids encourage their parents?", listOf("بكلمة لطيفة وابتسامة ومساعدة صغيرة", "بالصراخ", "بكثرة الشكوى"), listOf("With a smile, kind words & little help", "Shouting", "Complaining"), 0, 2),
                q("بماذا بشّر الله السيدة خديجة في الجنة؟", "What peaceful gift was Khadijah promised?", listOf("بيت في الجنة لا صخب فيه ولا نصب", "تعب دائم", "قصر من حجر"), listOf("Peaceful home in Paradise with zero fatigue", "Fatigue", "Stone"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_24_hadith_smile",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • الابتسامة",
            badgeEn = "Sahih Hadith • Bright Smile",
            titleAr = "الابتسامة الجميلة في وجه أخيك",
            titleEn = "Greeting Others with a Bright Smile",
            bodyAr = "علّمنا رسول الله ﷺ ألا نستصغر أي معروف ولو كان صغيراً: مقابلة أخيك وصديقك بوجه طلق مبتسم تفتح القلوب وتُفرح الملائكة.",
            bodyEn = "Never think a kindness is too small—meeting a sibling or friend with a cheerful, warm face brightens the entire day.",
            citationAr = "صحيح مسلم ٢٦٢٦",
            citationEn = "Sahih Muslim 2626",
            sceneKey = "olive",
            accent = NoorGoldDark,
            quizzes = listOf(
                q("كيف نقابل أصدقاءنا وإخوتنا؟", "How should we greet others?", listOf("بوجه مبتسم لطيف", "بعبوس وغضب", "بدفعهم"), listOf("With a cheerful smiling face", "Frown", "Push"), 0, 1),
                q("لماذا لا نحتقر المعروف الصغير؟", "Why do small kindnesses matter?", listOf("لأن الخيرات الصغيرة تجتمع فتصنع جبلاً من الحسنات", "لأنها لا تُرى", "للتعب فقط"), listOf("Little deeds grow into huge goodness", "Invisible", "Tiring"), 0, 2),
                q("اختر معروفاً صغيراً تفعله اليوم:", "Pick one tiny good deed for today:", listOf("الابتسام والسلام وإزالة أذى من الممر", "تجاهل الجميع", "العبوس"), listOf("Smiling, Salam & clearing a path", "Ignoring", "Frowning"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_25_hadith_brother",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • حب الخير",
            badgeEn = "Sahih Hadith • Wishing Good",
            titleAr = "«حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ»",
            titleEn = "Love for Others What You Love for Yourself",
            bodyAr = "إذا أحببتَ أن يكون لديك لعبة جميلة أو جائزة، فأحبّ لأخيك وصديقك أن يفرحا أيضاً مثلما تفرح؛ فالمؤمن لا يحسد ولا أناني!",
            bodyEn = "Just as you enjoy fair turns, happy surprises, and warm care, wish those exact joys for your friends and siblings too!",
            citationAr = "صحيح البخاري ١٣ • صحيح مسلم ٤٥",
            citationEn = "Sahih al-Bukhari 13 & Muslim 45",
            sceneKey = "home",
            accent = NoorRose,
            quizzes = listOf(
                q("ماذا نتمنى لإخوتنا وأصدقائنا؟", "What should we wish for friends?", listOf("الخير والفرح مثلما نحبه لأنفسنا", "أن يخسروا", "أن يحزنوا"), listOf("The good we love for ourselves", "Lose", "Be sad"), 0, 1),
                q("لو رأيت صديقك نال لعبة جديدة ماذا تقول؟", "When a friend gets a new toy, what say?", listOf("ما شاء الله، مبارك لك!", "أنا أغار منك", "اكسرها"), listOf("MashaAllah, enjoy it!", "Jealous", "Break it"), 0, 2),
                q("كيف نُظهر هذا الخلق في اللعب الجماعي؟", "How does this guide fair group play?", listOf("بتبادل الأدوار واحترام قوانين اللعبة", "بأخذ الكرة وحدي", "بالغش"), listOf("Taking fair turns & playing honestly", "Hog ball", "Cheat"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_26_hadith_mercy",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث صحيح • الرفق والرحمة",
            badgeEn = "Sahih Hadith • Mercy to Animals",
            titleAr = "«مَنْ لَا يَرْحَمْ لَا يُرْحَمْ»",
            titleEn = "Mercy to Little Ones & Animals",
            bodyAr = "دخل رجل الجنة لأنه سقى كلباً عطشاناً! فالله يرحم القلوب الرحيمة التي تطعم الطير وتلطف بالقطط وتحنّ على الإخوة الصغار.",
            bodyEn = "Allah loves tender hearts that feed thirsty birds, pet cats gently, and protect little siblings—show mercy to receive Allah's mercy!",
            citationAr = "صحيح البخاري ٥٩٩٧ • صحيح مسلم ٢٣١٨",
            citationEn = "Sahih al-Bukhari 5997 & Muslim 2318",
            sceneKey = "olive",
            accent = NoorTealDark,
            quizzes = listOf(
                q("كيف نعامل الطيور والقطط والحيوانات؟", "How should we treat animals?", listOf("نرحمها ونسقيها ولا نؤذيها", "نضربها", "نرميها بالحجارة"), listOf("With mercy, water & gentle care", "Hit", "Throw stones"), 0, 1),
                q("بماذا يجزينا الله عندما نرحم المخلوقات؟", "What happens when we show mercy?", listOf("يرحمنا الله برحمته الواسعة", "لا شيء", "يغضب"), listOf("Allah showers us with mercy", "Nothing", "Anger"), 0, 2),
                q("هل يجوز حبس حيوان أليف بدون طعام أو ماء؟", "Why must pets receive food, water & care?", listOf("لا يجوز أبداً؛ رعايتهم أمانة ومسؤولية", "نعم لثلاثة أيام", "مسموح"), listOf("Never—caring for pets is a serious trust", "Yes", "Allowed"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_27_ali",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "قدوة الصحابة • العلم والشجاعة",
            badgeEn = "Sahaba Theater • Ali (RA)",
            titleAr = "علي بن أبي طالب وحبّ العلم والشجاعة",
            titleEn = "Young Ali's Courage & Love of Learning",
            bodyAr = "كان علي رضي الله عنه أذكى الشباب في العلم والشجاعة والأمانة؛ عندما سافر النبي ﷺ ترك عليّاً ليردّ أمانات الناس إليهم دون أن ينقص منها شيء.",
            bodyEn = "Ali (RA) grew up fearless, scholarly, and deeply trustworthy—entrusted by the Prophet ﷺ to return every single item safely to its owners.",
            citationAr = "السيرة النبوية • الأمانة والشجاعة",
            citationEn = "Trust & Wisdom of Ali (RA)",
            sceneKey = "sky",
            accent = NoorOcean,
            quizzes = listOf(
                q("ماذا فعل عليّ بالأمانات التي كانت عند النبي ﷺ؟", "What did Ali do with entrusted items?", listOf("ردّها كاملة لأصحابها بأمانة", "أخذها لنفسه", "أضاعها"), listOf("Returned every trust safely to owners", "Kept them", "Lost them"), 0, 1),
                q("بماذا اشتهر علي بن أبي طالب؟", "Which two qualities defined Ali (RA)?", listOf("العلم والشجاعة والأمانة", "الكسل", "الهروب"), listOf("Knowledge, bravery & honesty", "Laziness", "Fleeing"), 0, 2),
                q("كيف تكون شجاعاً وأميناً مثل علي اليوم؟", "How do we apply this bravery & trust?", listOf("أحافظ على قلم صديقي المستعار وأرده سليماً", "أحتفظ به", "أكسره"), listOf("Return borrowed items neatly intact", "Keep it", "Break it"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_28_masjid_adab",
            kind = DailyMiniLessonKind.DHIKR,
            badgeAr = "آداب إسلامية • المسجد",
            badgeEn = "Islamic Manners • The Mosque",
            titleAr = "أَدَبُ الْمَسْجِدِ وَدُعَاءُ الدُّخُولِ",
            titleEn = "Mosque Etiquette & Calm Steps",
            bodyAr = "ندخل المسجد بالرجل اليمنى بهدوء ونظافة، ونقول: «اللهم افتح لي أبواب رحمتك»، ولا نجري بين المصلين بل نصلي بخشوع ونحافظ على المصاحف.",
            bodyEn = "We step into the mosque calmly with our right foot, asking Allah for open doors of mercy, keeping voices gentle and prayer rows respectful.",
            citationAr = "صحيح مسلم • دعاء المسجد",
            citationEn = "Sahih Muslim • Mosque Dua",
            sceneKey = "masjid",
            accent = NoorMeadowDark,
            quizzes = listOf(
                q("بأي قدم ندخل المسجد وبأي صوت نتحدث؟", "How do we enter & speak in a mosque?", listOf("بالرجل اليمنى وصوت هادئ", "بالجري والصراخ", "بأحذية متسخة"), listOf("Right foot & calm quiet voice", "Running loudly", "Muddy shoes"), 0, 1),
                q("ماذا نقول عند دخول المسجد؟", "What do we pray upon entering?", listOf("اللهم افتح لي أبواب رحمتك", "دعاء النوم", "دعاء الخروج"), listOf("O Allah, open the doors of Your mercy", "Bedtime Dua", "Exit Dua"), 0, 2),
                q("كيف نحافظ على جمال المسجد بعد الصلاة؟", "How do children care for the mosque?", listOf("نعيد المصحف للرف بلطف ونرتب الحذاء", "نرمي المناديل", "نلعب بالسبح"), listOf("Return Quran neatly & line up shoes", "Litter", "Mess around"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_29_trust_amanah",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حديث شريف • الأمانة",
            badgeEn = "Islamic Values • Guardianship",
            titleAr = "«أَدِّ الْأَمَانَةَ إِلَى مَنِ ائْتَمَنَكَ»",
            titleEn = "Guard Every Secret & Trust",
            bodyAr = "الأمانة ليست المال فقط! بل حفظ السر الذي أخبرك به صديقك، وعدم الغش في الاختبار ولو لم يرك المعلم لأن الله يراك، والمحافظة على ممتلكات الفصل.",
            bodyEn = "Trust covers keeping promises, returning borrowed items, protecting a friend's secret, and never cheating on quizzes because Allah always sees us!",
            citationAr = "حديث صحيح • الأمانة",
            citationEn = "Authentic Hadith • Trustworthiness",
            sceneKey = "home",
            accent = NoorCoralDark,
            quizzes = listOf(
                q("لو لم يرَكَ أحد أثناء الاختبار فهل تغش؟", "If no teacher is looking, why avoid cheating?", listOf("لا أغش أبداً لأن الله يراني", "أغش بسرعة", "نعم مسموح"), listOf("Never cheat because Allah sees us", "Cheat quick", "Allowed"), 0, 1),
                q("هل حفظ سر صديقك من الأمانة؟", "Is keeping a friend's safe secret part of Amanah?", listOf("نعم، حفظ الأسرار أمانة جميلة", "لا، أنشره للجميع", "أنساه"), listOf("Yes, guarding kind secrets is trust", "Spread it", "Forget"), 0, 2),
                q("ماذا تفعل إذا وجدت شيئاً مفقوداً في المدرسة؟", "What if you find a lost pencil or watch?", listOf("أسلمه للمعلمة أو مكتب الأمانات ليعود لصاحبه", "أخذه لحقيبتي", "أرميه"), listOf("Hand it to the teacher/lost-and-found", "Keep it", "Toss it"), 0, 3)
            )
        ),

        // 30..45: Month 3 Science & Nature Discovery Labs (16 Unique Labs!)
        InteractiveSceneItem(
            id = "sc_30_sun_star",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ١ • الفضاء",
            badgeEn = "Science Lab 1 • Space",
            titleAr = "الشمس نجم قريب يضيء كوكبنا",
            titleEn = "Why the Sun Feels Warm & Bright",
            bodyAr = "الشمس نجم ضخم يتوهج بالضوء والحرارة! تبعد عنا مسافة مثالية بالضبط: لو كانت أقرب لاحترق الزرع، ولو أبعد لتجمد البحر؛ سبحان من قدّرها بحكمة!",
            bodyEn = "Our Sun is a shining star placed at just the right distance: closer would scorch plants, farther would freeze oceans—SubhanAllah!",
            citationAr = "العلوم والكون • الشمس",
            citationEn = "Solar Science Discovery",
            sceneKey = "sky",
            accent = NoorGoldDark,
            quizzes = listOf(
                q("ماذا تعطينا الشمس كل يوم؟", "What two gifts come from the Sun?", listOf("الضوء والدفء", "الثلج", "الظلام"), listOf("Light & warmth", "Snow", "Darkness"), 0, 1),
                q("هل الشمس كوكب أم نجم؟", "Is the Sun a planet or a star?", listOf("نجم مضيء بذاته", "قمر", "سحابة"), listOf("A glowing star", "Moon", "Cloud"), 0, 2),
                q("لماذا ينمو النبات بشكل أسرع في ضوء الشمس؟", "Why do green leaves love sunlight?", listOf("لأنها تستخدم الضوء لصنع غذائها", "لتنام", "لتتلون بالأسود"), listOf("Leaves use sunlight energy to make food", "Sleep", "Turn black"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_31_water_cycle",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٢ • الماء",
            badgeEn = "Science Lab 2 • Water Cycle",
            titleAr = "رحلة قطرة الماء من البحر إلى السحاب",
            titleEn = "How Rain Forms in Clouds",
            bodyAr = "تُسخّن الشمس ماء البحر فيصعد بخاراً خفيفاً لا نراه، ثم يبرد في أعالي السماء فيتجمع سحباً، ثم ينزل مطراً عذباً يشرب منه الإنسان والزرع!",
            bodyEn = "Sunlight warms ocean water into invisible vapor rising skyward; cool air condenses it into clouds that pour down fresh sweet rain!",
            citationAr = "دورة الماء في الطبيعة",
            citationEn = "The Water Cycle",
            sceneKey = "ocean",
            accent = NoorOcean,
            quizzes = listOf(
                q("مِن أين ينزل المطر العذب؟", "Where does fresh rain fall from?", listOf("من الغيوم في السماء", "من الصخور", "من الرمال"), listOf("From sky clouds", "From rocks", "From sand"), 0, 1),
                q("لماذا يتبخر ماء البحر أولاً؟", "What warms seawater into rising vapor?", listOf("حرارة الشمس", "القمر البارد", "الحديد"), listOf("Heat from the Sun", "Cold moon", "Iron"), 0, 2),
                q("ماذا نقول عندما يبدأ نزول المطر؟", "What Sunnah Dua do we say when it rains?", listOf("اللهم صيّباً نافعاً", "دعاء السفر", "دعاء الأكل"), listOf("Allahumma sayyiban nafi'an (Beneficial rain!)", "Travel Dua", "Meal Dua"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_32_five_senses",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٣ • جسم الإنسان",
            badgeEn = "Science Lab 3 • Five Senses",
            titleAr = "حواسّنا الخمس ونعمة الاكتشاف",
            titleEn = "Our Five Amazing Senses",
            bodyAr = "أعطانا الله عينين لنرى الألوان، وأذنين لنسمع القرآن، وأنفاً لنشم الورد، ولساناً لنتذوق العسل، ويدين لنلمس الأشياء برفق؛ كل حاسة نعمة تستحق الشكر!",
            bodyEn = "Eyes see beauty, ears hear recitation, nose smells roses, tongue tastes sweet dates, and hands feel gently—each sense is a gift!",
            citationAr = "اكتشاف جسم الإنسان",
            citationEn = "Human Senses Lab",
            sceneKey = "home",
            accent = NoorCoral,
            quizzes = listOf(
                q("بأي حاسة نسمع تغريد العصافير؟", "Which part helps us hear birds?", listOf("الأذنان", "المرفق", "الركبة"), listOf("Ears", "Elbow", "Knee"), 0, 1),
                q("كيف نحفظ نعمة البصر والسمع؟", "How do we protect our eyes & ears?", listOf("بالنظر للنافع والبعد عن الشاشات الطويلة", "باللعب في الظلام دائماً", "بصوت عالٍ مؤذٍ"), listOf("Rest from long screens & avoid loud noise", "Dark screens", "Loud noise"), 0, 2),
                q("أين تجتمع إشارات الحواس الخمس لتُفهم؟", "Which organ interprets signals from all 5 senses?", listOf("الدماغ", "الشعر", "الظفر"), listOf("The brain", "Hair", "Fingernail"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_33_magnetism",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٤ • الفيزياء",
            badgeEn = "Science Lab 4 • Magnetism",
            titleAr = "سرّ المغناطيس والحديد",
            titleEn = "Why Magnets Pull Metal",
            bodyAr = "للمغناطيس قوة خفية تجذب الحديد والفولاذ والنيكل، لكنها لا تجذب الخشب أو الورق أو البلاستيك؛ كما يعمل المغناطيس داخل بوصلة السفن ليدلنا على الشمال!",
            bodyEn = "Magnets pull iron and steel with an invisible magnetic field while leaving wood and paper untouched—powering compasses too!",
            citationAr = "تجارب الفيزياء المبسطة",
            citationEn = "Magnetism Basics",
            sceneKey = "ark",
            accent = NoorLavenderDark,
            quizzes = listOf(
                q("أي شيء ينجذب إلى المغناطيس؟", "Which item sticks to a magnet?", listOf("مشبك حديدي", "ورقة رسم", "مكعب خشب"), listOf("Iron paperclip", "Paper", "Wooden block"), 0, 1),
                q("في أي أداة ملاحية نستخدم المغناطيس؟", "Which navigation tool uses a magnet?", listOf("البوصلة", "الملعقة الخشبية", "الممحاة"), listOf("Compass", "Wooden spoon", "Eraser"), 0, 2),
                q("لماذا يتنافر قطبان متشابهان من مغناطيسين؟", "What happens when North faces North on two magnets?", listOf("يتنافران ويدفعان بعضهما", "يذوبان", "ينكسران"), listOf("Like poles repel each other", "Melt", "Break"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_34_honeybees",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ١ • الحشرات",
            badgeEn = "Nature Lab 1 • Honeybees",
            titleAr = "خلية النحل السداسية وهندسة الإتقان",
            titleEn = "Bees' Hexagons & Sweet Honey",
            bodyAr = "تبني النحلة بيوتها في الخلية بأشكال سداسية متطابقة لا تترك أي فراغ! ثم تمتص رحيق الأزهار وتصنع منه العسل الشافي وتلقّح النباتات فتثمر التفاح والرمان.",
            bodyEn = "Bees build exact six-sided hexagons wasting zero space, craft healing honey from flower nectar, and pollinate orchards so fruits grow!",
            citationAr = "الطبيعة • عالم النحل",
            citationEn = "Pollination & Geometry",
            sceneKey = "olive",
            accent = NoorGoldDark,
            quizzes = listOf(
                q("ماذا تصنع النحلة من رحيق الأزهار؟", "What sweet gift do bees make?", listOf("العسل", "الخبز", "الملح"), listOf("Honey", "Bread", "Salt"), 0, 1),
                q("ما شكل العيون داخل خلية النحل؟", "What geometric shape is each honeycomb cell?", listOf("سداسي منظم", "مثلث عشوائي", "دائرة مفرغة"), listOf("Six-sided hexagon", "Random triangle", "Loose circle"), 0, 2),
                q("كيف تساعد النحلة الفلاح والبيئة غير العسل؟", "How else do bees help farms flourish?", listOf("بنقل حبوب اللقاح لتنمو الثمار", "بقطع الأوراق", "بتغطية الشمس"), listOf("Pollinating blossoms so fruits develop", "Cutting leaves", "Blocking sun"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_35_plant_growth",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٢ • النبات",
            badgeEn = "Nature Lab 2 • Botany",
            titleAr = "كيف تشرب الشجرة وتتنفس؟",
            titleEn = "Roots, Stems & Sunlit Leaves",
            bodyAr = "الجذور في التربة تشرب الماء كالماصّة، والساق يرفعه للأعلى، والأوراق الخضراء تمتص ضوء الشمس والهواء لتصنع الغذاء وتطلق لنا أكسجيناً نقيّاً!",
            bodyEn = "Roots sip water from soil like tiny straws, stems carry it high, and green leaves turn sunlight into food while releasing fresh oxygen!",
            citationAr = "علم النبات للأطفال",
            citationEn = "Plant Growth Science",
            sceneKey = "olive",
            accent = NoorMeadow,
            quizzes = listOf(
                q("أي جزء من النبتة يمتص الماء من التربة؟", "Which plant part drinks water from soil?", listOf("الجذور", "الأزهار", "الثمار"), listOf("Roots", "Flowers", "Fruits"), 0, 1),
                q("ماذا تطلق الأشجار الخضراء ليساعدنا على التنفس؟", "What helpful gas do green trees release?", listOf("الأكسجين النقي", "الدخان", "الثلج"), listOf("Fresh oxygen", "Smoke", "Snow"), 0, 2),
                q("ماذا تحتاج البذرة لتنمو شجرة صحية؟", "Which four elements help a seed thrive?", listOf("الماء والتربة والهواء وضوء الشمس", "الظلام والملح", "الحديد فقط"), listOf("Water, soil, air & sunlight", "Salt & dark", "Iron only"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_36_ocean_whales",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٣ • البحار",
            badgeEn = "Nature Lab 3 • Ocean Giants",
            titleAr = "الحوت الأزرق وأصوات الأعماق",
            titleEn = "Blue Whales & Ocean Wonders",
            bodyAr = "الحوت الأزرق أكبر مخلوق عاش على الأرض، لكنه يتغذى على كائنات دقيقة جداً! ويصعد إلى السطح ليتنفس الهواء برئتيه مثلنا لأن الحيتان ثدييات بحرية.",
            bodyEn = "The blue whale is the largest animal on Earth yet eats tiny krill—and surfaces to breathe air with lungs just like ocean-dwelling mammals!",
            citationAr = "علوم البحار والمحيطات",
            citationEn = "Marine Biology Lab",
            sceneKey = "ocean",
            accent = NoorOceanDark,
            quizzes = listOf(
                q("أين يعيش الحوت الأزرق؟", "Where does the blue whale live?", listOf("في المحيطات والبحار العميقة", "في الصحراء", "على الأشجار"), listOf("Deep oceans", "Deserts", "Trees"), 0, 1),
                q("كيف يتنفس الحوت الهواء؟", "How do whales breathe?", listOf("يصعد للسطح ليتنفس برئتيه", "لا يتنفس", "يمشي على اليابسة"), listOf("Surface to breathe air with lungs", "Never", "Walks land"), 0, 2),
                q("لماذا يجب ألا نرمي البلاستيك على الشواطئ؟", "Why must we keep plastic out of oceans?", listOf("حتى لا يؤذي الأسماك والحيتان والسلاحف", "ليتلوث البحر", "لا فرق"), listOf("So fish, turtles & whales stay safe", "Pollute sea", "No matter"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_37_seasons",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٤ • الفصول",
            badgeEn = "Nature Lab 4 • Seasons",
            titleAr = "لماذا تتبدل الفصول الأربعة؟",
            titleEn = "Spring, Summer, Autumn & Winter",
            bodyAr = "الأرض تميل قليلاً وهي تدور حول الشمس، وهذا الميل الدقيق يهدينا أربعة فصول متجددة: ربيع الأزهار، صيف الثمار، خريف الأوراق، وشتاء المطر!",
            bodyEn = "Earth's gentle tilt as it orbits the Sun gives us four balanced seasons—spring blooms, summer harvest, golden autumn leaves, and rainy winter!",
            citationAr = "علوم الأرض والفلك",
            citationEn = "Earth & Seasons",
            sceneKey = "olive",
            accent = NoorCoral,
            quizzes = listOf(
                q("في أي فصل تتفتح الأزهار وتخضر الحدائق؟", "Which season wakes up blooms and buds?", listOf("الربيع", "ذروة الشتاء", "الليل"), listOf("Spring", "Deep winter", "Midnight"), 0, 1),
                q("ماذا تسقط بعض الأشجار في الخريف لتحفظ ماءها؟", "What happens in autumn before winter cold?", listOf("تتساقط أوراقها بألوان ذهبية", "تكبر فوراً", "تطير"), listOf("Leaves turn golden and drop", "Bloom fast", "Fly"), 0, 2),
                q("ما السبب الفلكي لتعاقب الفصول الأربعة؟", "What causes Earth's changing seasons?", listOf("ميل محور الأرض أثناء دورانها حول الشمس", "اقتراب القمر فقط", "توقف الريح"), listOf("Earth's tilted axis orbiting the Sun", "Moon near", "No wind"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_38_moon_phases",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٥ • القمر",
            badgeEn = "Science Lab 5 • Lunar Phases",
            titleAr = "رحلة الهلال حتى يصبح بدراً منيراً",
            titleEn = "From Crescent to Full Moon",
            bodyAr = "القمر لا يصنع ضوءه بنفسه بل يعكس ضوء الشمس كالمرآة! نراه أول الشهر هلالاً رفيعاً نبدأ به شهرنا الهجري، ثم يكبر حتى يصبح بدراً مكتملاً في منتصف الشهر.",
            bodyEn = "The Moon reflects sunlight like a bright mirror! It begins each Hijri month as a slim crescent, waxing night by night until gleaming as a full moon.",
            citationAr = "الفضاء والتقويم القمري",
            citationEn = "Lunar Calendar Science",
            sceneKey = "moon",
            accent = NoorLavenderDark,
            quizzes = listOf(
                q("من أين يأتي نور القمر الجميل ليلاً؟", "Where does moonlight actually come from?", listOf("يعكس ضوء الشمس", "نار داخله", "مصباح كهربائي"), listOf("Reflected sunlight", "Fire inside", "Bulb"), 0, 1),
                q("بأي شكل نرى القمر في بداية الشهر الهجري؟", "What moon shape opens a Hijri month?", listOf("هلال رفيع", "بدر كامل", "مربع"), listOf("Crescent moon", "Full moon", "Square"), 0, 2),
                q("كم يوماً يستغرق القمر تقريباً في دورته الكاملة؟", "Roughly how many days is one lunar cycle?", listOf("٢٩ إلى ٣٠ يوماً", "٣ أيام", "١٠٠ يوم"), listOf("29 to 30 days", "3 days", "100 days"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_39_camel_desert",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٥ • التكيف",
            badgeEn = "Nature Lab 5 • Desert Marvel",
            titleAr = "أَفَلَا يَنظُرُونَ إِلَى الْإِبِلِ كَيْفَ خُلِقَتْ",
            titleEn = "How the Camel Thrives in Deserts",
            bodyAr = "للجمل صفّان من الرموش الطويلة تحميه من الرمل، وخُفٌّ عريض لا يغوص في الصحراء، وسنام يخزّن الدهون للطاقة؛ كل تفصيل فيه معجزة من صنع الله!",
            bodyEn = "Long double eyelashes shield sand, wide padded feet never sink, and its hump stores energy—every part of a camel shows Allah's wisdom!",
            citationAr = "تأمّل الخلق • سورة الغاشية ١٧",
            citationEn = "Desert Adaptation Marvel",
            sceneKey = "oasis",
            accent = NoorGoldDark,
            quizzes = listOf(
                q("كيف تساعد أقدام الجمل العريضة في الصحراء؟", "How do wide camel feet help on sand?", listOf("تمنعه من الغوص في الرمال الناعمة", "للسباحة فقط", "للطيران"), listOf("Prevent sinking in soft sand", "Swim", "Fly"), 0, 1),
                q("ماذا يخزن الجمل في سنامه للطاقة؟", "What does a camel store inside its hump?", listOf("الدهون المغذية للطاقة", "الحجارة", "الجليد"), listOf("Energy-rich fat reserves", "Rocks", "Ice"), 0, 2),
                q("لماذا يمتلك الجمل صفّين من الرموش الطويلة؟", "Why do camels have double eyelashes?", listOf("لحماية عينيه من عواصف الرمل", "للزينة فقط", "للنوم"), listOf("Shield eyes during desert dust winds", "Decoration", "Sleep"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_40_rainbow_light",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٦ • الضوء",
            badgeEn = "Science Lab 6 • Light & Rainbows",
            titleAr = "كيف يرسم المطر والشمس قوس الألوان؟",
            titleEn = "Seven Hidden Colors Inside Sunlight",
            bodyAr = "يبدو ضوء الشمس أبيض، لكنه يضم سبعة ألوان رائعة! وعندما يعبر الضوء قطرات المطر المعلقة في الجو، تنفصل الألوان وترسم قوساً يبهر العيون.",
            bodyEn = "White sunlight actually holds seven vibrant colors! Passing through tiny raindrops bends light into a glowing rainbow arc!",
            citationAr = "الفيزياء الممتعة • البصريات",
            citationEn = "Optics & Rainbows",
            sceneKey = "sky",
            accent = NoorRose,
            quizzes = listOf(
                q("ما الشيئان اللازمان لظهور قوس الألوان؟", "What two things combine to make a rainbow?", listOf("ضوء الشمس وقطرات المطر", "الليل والصخور", "الثلج والخشب"), listOf("Sunlight & raindrops", "Night & rock", "Wood"), 0, 1),
                q("كم لوناً رئيسياً يظهر في طيف قوس الألوان؟", "How many classic bands shine in a rainbow?", listOf("سبعة ألوان", "لون واحد", "ثلاثون"), listOf("Seven colors", "One", "Thirty"), 0, 2),
                q("ما اسم الظاهرة التي تفرّق الضوء الأبيض عبر الماء؟", "What bends light inside a raindrop?", listOf("انكسار الضوء", "التبخر", "الجاذبية"), listOf("Refraction of light", "Evaporation", "Gravity"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_41_bird_navigation",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٦ • الطيور",
            badgeEn = "Nature Lab 6 • Flying V-Teams",
            titleAr = "سِرْبُ الطُّيُورِ وَطَيَرَانُهَا عَلَى شَكْلِ (V)",
            titleEn = "Why Migrating Birds Fly in a V-Shape",
            bodyAr = "تطير الطيور المهاجرة في صفّ يشبه حرف V لسبب ذكي: الطائر في المقدمة يقلّل مقاومة الهواء للذين خلفه، وعندما يتعب يتبادل الدور مع صديقه في الأمام!",
            bodyEn = "Migrating birds fly in a smart V-formation so air lifts teammates behind—and when the front leader tires, they swap places cheerfully!",
            citationAr = "سلوك الطيور والتعاون",
            citationEn = "Avian Aerodynamics",
            sceneKey = "sky",
            accent = NoorTeal,
            quizzes = listOf(
                q("لماذا تطير أسراب الطيور على شكل (V)؟", "Why do birds fly in a V-shape?", listOf("لتوفير الطاقة ومساعدة بعضها في الهواء", "لإخافة القمر", "بالصدفة"), listOf("Save energy & help teammates glide", "Scare moon", "Accident"), 0, 1),
                q("ماذا يفعل قائد السرب عندما يتعب؟", "What happens when the lead bird gets tired?", listOf("يتبادل مكانه مع طائر آخر نشيط", "يسقط وحده", "يغضب"), listOf("Rotates to the back while another leads", "Drops", "Anger"), 0, 2),
                q("كم فائدة تشترك بين الطيور وفريق الصف الدراسي؟", "How does this apply to teamwork at school?", listOf("توزيع القيادة يرفع أداء الفريق كله", "رفض المساعدة", "التنافس الضار"), listOf("Sharing leadership lifts the whole team", "Refuse help", "Unfair"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_42_coral_dolphins",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٧ • الدلافين",
            badgeEn = "Nature Lab 7 • Ocean Echoes",
            titleAr = "كيف ترى الدلافين بالأصوات تحت الماء؟",
            titleEn = "Dolphin Echolocation & Pods",
            bodyAr = "ترسل الدلافين نقرات صوتية لطيفة في الماء، فترتد كالصدى لتخبرها بمكان الصخور والأسماك! وتعيش في عائلات تحمي صغارها معاً.",
            bodyEn = "Dolphins send gentle clicks that bounce back as echoes—mapping fish and reefs accurately while traveling in caring family pods.",
            citationAr = "علم الأحياء البحرية",
            citationEn = "Echolocation Science",
            sceneKey = "ocean",
            accent = NoorOcean,
            quizzes = listOf(
                q("كيف تكتشف الدلافين ما أمامها في المياه العميقة؟", "How do dolphins navigate deep water?", listOf("بإرسال أصوات وسماع صداها", "بالمصباح اليدوي", "بقراءة لافتة"), listOf("Sending sound clicks & hearing echoes", "Flashlight", "Signs"), 0, 1),
                q("هل تعيش الدلافين منفردة أم في مجموعات؟", "Do dolphins prefer solitude or family pods?", listOf("في مجموعات عائلية متعاونة", "دائماً وحدها", "فوق الجبال"), listOf("Caring family groups", "Alone", "Mountains"), 0, 2),
                q("ما اسم تقنية الرؤية بالصدى عند الدلافين؟", "What is navigating by reflected sound called?", listOf("تحديد الموقع بالصدى", "التبخّر", "الجاذبية"), listOf("Echolocation", "Vaporization", "Gravity"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_43_penguins_team",
            kind = DailyMiniLessonKind.NATURE,
            badgeAr = "عجائب الطبيعة ٨ • القطبية",
            badgeEn = "Nature Lab 8 • Polar Cooperation",
            titleAr = "البطاريق وتدفئة الجماعة في الثلج",
            titleEn = "How Penguins Stay Warm Together",
            bodyAr = "عندما تهب عواصف الثلج في القطب، تتجمع البطاريق في حلقة دافئة؛ وبانتظام تتحرك البطاريق من الحافة الباردة إلى الوسط الدافئ حتى لا يبرد أحد!",
            bodyEn = "In freezing polar winds, emperor penguins huddle in a rotating circle—calmly taking turns on the cold edge so nobody freezes!",
            citationAr = "عجائب الحيوانات القطبية",
            citationEn = "Arctic Adaptation",
            sceneKey = "ocean",
            accent = NoorTealDark,
            quizzes = listOf(
                q("كيف تحمي البطاريق نفسها من البرد الشديد؟", "How do penguins survive polar storms?", listOf("تجتمع متلاصقة وتتبادل الدفء بالتساوي", "تشعل النار", "تطير للمدار"), listOf("Huddle & rotate turns fairly for warmth", "Make fire", "Fly away"), 0, 1),
                q("أين يعيش البطريق؟", "What kind of habitat suits penguins?", listOf("المناطق القطبية والبحار الباردة", "الصحراء الحارة", "أعلى النخيل"), listOf("Icy coasts & cold oceans", "Hot desert", "Palm tops"), 0, 2),
                q("ماذا يعلمنا تبادل البطاريق للأماكن في الحلقة؟", "What moral lesson shines from their rotation?", listOf("العدل والإيثار حتى يأخذ الجميع حقه في الدفء", "الأنانية", "الصراع"), listOf("Fair sharing ensures everyone stays safe", "Selfishness", "Fighting"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_44_gravity_trees",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٧ • الجاذبية",
            badgeEn = "Science Lab 7 • Gravity & Recycling",
            titleAr = "قانون الجاذبية ودورة حماية الأشجار",
            titleEn = "Gravity's Pull & Caring for Forests",
            bodyAr = "الجاذبية هي القوة الهادئة التي تجعل التفاحة تسقط للأرض وتبقينا ثابتين لا نطير في الفضاء! وكما تحفظ الأرض خطواتنا، نحفظ أشجارها بإعادة تدوير الورق.",
            bodyEn = "Gravity holds apples, oceans, and our footsteps safely on Earth! And recycling paper honors every tree that gives us fresh air.",
            citationAr = "العلوم البيئية والفيزياء",
            citationEn = "Gravity & Earth Care",
            sceneKey = "olive",
            accent = NoorMeadowDark,
            quizzes = listOf(
                q("لماذا تسقط التفاحة نحو الأرض ولا تطير للسماء؟", "Why does a dropped apple fall downward?", listOf("بسبب قوة الجاذبية الأرضية", "بسبب الريح فقط", "بسبب الصوت"), listOf("Earth's gravity pulls it down", "Wind only", "Sound"), 0, 1),
                q("كيف نحمي الأشجار من القطع الزائد؟", "How can kids protect forest trees?", listOf("بإعادة تدوير الورق والكتابة على وجهَي الصفحة", "برمي الدفاتر الجديدة", "بتكسير الغصون"), listOf("Recycle paper & use both sides", "Waste notebooks", "Snap twigs"), 0, 2),
                q("هل الجاذبية على القمر أقوى أم أضعف من الأرض؟", "How does Moon gravity compare to Earth?", listOf("أضعف (سدس جاذبية الأرض تقريباً)", "أقوى بعشر مرات", "لا توجد"), listOf("Weaker — about one-sixth of Earth's", "10x stronger", "None"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_45_star_compass",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "مختبر العلوم ٨ • الملاحة",
            badgeEn = "Science Lab 8 • Stars & Navigation",
            titleAr = "«وَبِالنَّجْمِ هُمْ يَهْتَدُونَ»",
            titleEn = "Navigating Oceans by the North Star",
            bodyAr = "استعمل البحارة والمسافرون عبر الصحراء نجم الشمال الثابت والبوصلة ليعرفوا طريق البيت ليلاً! وهكذا العلم والذكر ينيران طريق العقل في كل رحلة.",
            bodyEn = "Travelers crossed oceans and deserts guided faithfully by the steady North Star and compass—just as knowledge lights our path!",
            citationAr = "النجم والملاحة • سورة النحل ١٦",
            citationEn = "Astronomy & Navigation",
            sceneKey = "sky",
            accent = NoorOcean,
            quizzes = listOf(
                q("بماذا اهتدى البحارة في الليل قديماً؟", "What guided ancient night travelers?", listOf("بالنجوم الثابتة في السماء", "بإشارات المرور", "بأضواء السيارات"), listOf("Steady stars in the night sky", "Traffic lights", "Cars"), 0, 1),
                q("لماذا نحتاج البوصلة في السفر والبرّ؟", "Why is a compass valuable on expeditions?", listOf("لتحديد الشمال والقبلة والطريق الصحيح", "لقياس الوزن", "لطهي الطعام"), listOf("Finds North, Qiblah & safe direction", "Measures weight", "Cooking"), 0, 2),
                q("ما الفارق العلمي بين الكوكب والنجم في السماء؟", "How can you tell a star apart from a planet?", listOf("النجم يولّد ضوءه بنفسه، والكوكب يعكس ضوء النجم", "النجم لا يضيء", "كلاهما حجر بارد"), listOf("Stars shine their own light; planets reflect starlight", "Stars dark", "Both cold"), 0, 3)
            )
        ),

        // 46..48: Days 88, 89, 90 Grand Capstone Contemplations (Months 1, 2, 3!)
        InteractiveSceneItem(
            id = "sc_46_capstone_m1",
            kind = DailyMiniLessonKind.FOUNDATION,
            badgeAr = "حصاد الشهر الأول • مراجعة كبرى",
            badgeEn = "Capstone 1 • Faith & Manners",
            titleAr = "حصاد الإيمان والأخلاق والأسرة",
            titleEn = "Capstone 1: Roots of Faith & Family",
            bodyAr = "يا بطل! في رحلتك أتقنت الأصول الثلاثة، وقرأت معاني السور القصار، وتعلّمت الصدق مع ماما وبابا، وشكر النعم بـ «الحمد لله». كل كلمة طيبة بنت قلباً شجاعاً!",
            bodyEn = "You've grown so much! You mastered the Three Foundations, short Surahs, honesty with Mom & Dad, and gratitude—roots that make every hero shine!",
            citationAr = "مراجعة المحور الأول (الأيام ١–٣٠)",
            citationEn = "Month 1 Mastery Review",
            sceneKey = "kaaba",
            accent = NoorTeal,
            quizzes = listOf(
                q("ما الأصول الثلاثة التي يتعلمها كل بطل؟", "What are the Three Foundations?", listOf("معرفة ربي وديني ونبيّي ﷺ", "الألعاب الثلاث", "ثلاث مدن"), listOf("Knowing my Lord, religion & Prophet ﷺ", "Three toys", "Three cities"), 0, 1),
                q("كيف نُكرم ماما وبابا كل يوم؟", "How do we honor Mom & Dad daily?", listOf("بالطاعة الفورية والكلمة اللطيفة والدعاء لهما", "بالصراخ", "بترك الغرفة فوضى"), listOf("Prompt kindness, gentle speech & Dua", "Shouting", "Leaving messes"), 0, 2),
                q("لماذا تعود مراجعة القديم بعد ٣ و٧ و٢١ يوماً؟", "Why does our 3/7/21-day review bring back old words?", listOf("لتثبت الكلمات والقيم في الذاكرة طويلة المدى", "لإضاعة الوقت", "نسياناً"), listOf("So words & values lock into long-term memory", "Waste time", "Accident"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_47_capstone_m2",
            kind = DailyMiniLessonKind.HADITH,
            badgeAr = "حصاد الشهر الثاني • الأنبياء",
            badgeEn = "Capstone 2 • Prophets & Sunnah",
            titleAr = "حصاد ٢٢ نبياً وأخلاقهم العظيمة",
            titleEn = "Capstone 2: Lessons of 22 Prophets",
            bodyAr = "سافرنا في ٢٢ قصة لأنبياء الله: توبة آدم، صبر نوح، تفكير إبراهيم، أمانة يوسف، شجاعة موسى، شكر سليمان، دعاء يونس، ورحمة نبينا محمد ﷺ!",
            bodyEn = "We journeyed through 22 Prophet stories: Adam's repentance, Nuh's patience, Ibrahim's clear thinking, Yusuf's honesty, Dawud's gratitude & Muhammad's ﷺ mercy!",
            citationAr = "مراجعة المحور الثاني (الأيام ٣١–٦٠)",
            citationEn = "Month 2 Mastery Review",
            sceneKey = "masjid",
            accent = NoorOceanDark,
            quizzes = listOf(
                q("مَنِ النبي الذي دعا «لا إله إلا أنت سبحانك» في البحر؟", "Which Prophet prayed inside the great fish?", listOf("سيدنا يونس عليه السلام", "سيدنا هود", "سيدنا صالح"), listOf("Prophet Yunus (AS)", "Hud (AS)", "Salih (AS)"), 0, 1),
                q("ماذا علّمتنا قصة سيدنا يوسف عليه السلام مع إخوته؟", "What noble trait closed Prophet Yusuf's story?", listOf("العفو والصبر عند المقدرة", "الانتقام", "الكذب"), listOf("Forgiving generously after patience", "Revenge", "Lying"), 0, 2),
                q("مَنِ النبي الذي سُخِّرت له الريح والطيور وفهم النمل؟", "Which Prophet understood ants & led birds?", listOf("سيدنا سليمان عليه السلام", "سيدنا يحيى", "سيدنا لوط"), listOf("Prophet Sulayman (AS)", "Yahya (AS)", "Lut (AS)"), 0, 3)
            )
        ),
        InteractiveSceneItem(
            id = "sc_48_capstone_graduation",
            kind = DailyMiniLessonKind.SCIENCE,
            badgeAr = "يوم التخرّج ٩٠ • العقل المبدع",
            badgeEn = "Day 90 Graduation • Mastery",
            titleAr = "مبروك التخرّج! حصاد العلوم والإبداع",
            titleEn = "Day 90 Champion: Mind, Heart & Science!",
            bodyAr = "أتممت ٩٠ يوماً كاملاً بلا تكرار! أصبحت تجمع بين الإيمان الراسخ، والخلق النبيل، وفهم العلوم والطبيعة، ومئات الكلمات بالعربية والإنجليزية. أنت فخر أهلك!",
            bodyEn = "You completed all 90 unique days! Combining joyful faith, noble character, science curiosity, and bilingual mastery — MashaAllah, Hero!",
            citationAr = "حفل ختام رحلة الـ ٩٠ يوماً",
            citationEn = "90-Day Hero Graduation",
            sceneKey = "sky",
            accent = NoorGoldDark,
            quizzes = listOf(
                q("ما أجمل ما يجمع بين الدين والعلم؟", "How do faith & science work together?", listOf("التأمل في خلق الله يزيد إيماننا وعلمنا", "يتعارضان دائماً", "نترك القراءة"), listOf("Wondering at creation deepens both faith & knowledge", "Conflict", "Stop reading"), 0, 1),
                q("ماذا تفعل بعد إتمام رحلة الـ ٩٠ يوماً؟", "How should a graduate keep growing?", listOf("نستمر في القراءة وبرّ الوالدين ومساعدة غيرنا", "ننسى كل شيء", "نغضب"), listOf("Keep reading, loving parents & helping others", "Forget all", "Anger"), 0, 2),
                q("من يستحق أن نشكرهم أولاً على نجاحنا اليوم؟", "Who should we thank after Allah on graduation day?", listOf("ماما وبابا ومعلّمينا بقبلة ودعاء", "لا أحد", "الشاشة فقط"), listOf("Mom, Dad & teachers with hugs and Dua", "No one", "Screen"), 0, 3)
            )
        )
    )
}
