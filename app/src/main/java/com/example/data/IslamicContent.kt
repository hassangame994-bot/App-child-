package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

data class QuranAyah(
    val number: Int,
    val arabicText: String,
    val meaningAr: String,
    val meaningEn: String
) {
    fun key(surahNumber: Int): String = "%03d%03d".format(surahNumber, number)

    fun globalAyahNumber(surahNumber: Int): Int? = when (surahNumber) {
        1 -> number
        103 -> 6176 + number
        108 -> 6204 + number
        112 -> 6221 + number
        113 -> 6225 + number
        114 -> 6230 + number
        else -> null
    }

    fun audioUrl(surahNumber: Int): String =
        "https://everyayah.com/data/Minshawy_Teacher_128kbps/${key(surahNumber)}.mp3"

    fun audioMirrorUrls(surahNumber: Int): List<String> = buildList {
        val ayahKey = key(surahNumber)
        add("https://everyayah.com/data/Minshawy_Teacher_128kbps/$ayahKey.mp3")
        add("https://everyayah.com/data/Minshawy_Murattal_128kbps/$ayahKey.mp3")
        globalAyahNumber(surahNumber)?.let { globalNum ->
            add("https://cdn.islamic.network/quran/audio/128/ar.minshawi/$globalNum.mp3")
        }
    }
}

data class QuranSurah(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val accent: Color,
    val ayat: List<QuranAyah>
)

data class AdhanPhrase(
    val id: String,
    val arabicText: String,
    val repeatCount: Int,
    val meaningAr: String,
    val meaningEn: String
)

data class DhikrItem(
    val id: String,
    val occasionAr: String,
    val occasionEn: String,
    val arabicText: String,
    val explanationAr: String,
    val explanationEn: String,
    val artCode: String,
    val accent: Color
)

data class HadithItem(
    val id: String,
    val narratorAr: String,
    val verbatimArabic: String,
    val sourceAr: String,
    val sourceEn: String,
    val explanationAr: String,
    val explanationEn: String,
    val quizQuestionAr: String,
    val quizQuestionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val accent: Color
)

data class WordQuizItem(
    val id: String,
    val artCode: String,
    val wordAr: String,
    val wordEn: String,
    val distractorsAr: List<String>,
    val distractorsEn: List<String>
)

data class SpellingWordItem(
    val id: String,
    val artCode: String,
    val wordAr: String,
    val lettersAr: List<String>,
    val wordEn: String,
    val lettersEn: List<String>,
    val hintAr: String,
    val hintEn: String
)

data class YesNoSituationItem(
    val id: String,
    val artCode: String,
    val situationAr: String,
    val situationEn: String,
    val correctAnswerIsYes: Boolean,
    val feedbackAr: String,
    val feedbackEn: String
)

object IslamicContent {

    val surahs: List<QuranSurah> = listOf(
        QuranSurah(
            number = 1,
            nameAr = "سُورَةُ الْفَاتِحَةِ",
            nameEn = "Surah Al-Fatihah",
            subtitleAr = "أم الكتاب • ٧ آيات",
            subtitleEn = "The Opening • 7 verses",
            accent = NoorTeal,
            ayat = listOf(
                QuranAyah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "نبدأ باسم الله الرحيم في كل عمل طيب", "We begin in the name of Allah, the Most Merciful."),
                QuranAyah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "نشكر الله الذي خلق كل شيء ويرعانا", "All praise belongs to Allah, Lord of all worlds."),
                QuranAyah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "الله واسع الرحمة يحب عباده ويلطف بهم", "The Most Gracious, the Most Merciful."),
                QuranAyah(4, "مَالِكِ يَوْمِ الدِّينِ", "الله هو مالك يوم الحساب بالعدل والرحمة", "Master of the Day of Judgment."),
                QuranAyah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "نعبد الله وحده ونطلب منه العون دائماً", "You alone we worship, and You alone we ask for help."),
                QuranAyah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "ندعو الله أن يهدينا للطريق الصحيح الجميل", "Guide us to the straight and good path."),
                QuranAyah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "طريق الصالحين الذين أنعم الله عليهم بالخير", "The path of those You blessed with goodness.")
            )
        ),
        QuranSurah(
            number = 112,
            nameAr = "سُورَةُ الْإِخْلَاصِ",
            nameEn = "Surah Al-Ikhlas",
            subtitleAr = "توحيد الله • ٤ آيات",
            subtitleEn = "Sincerity • 4 verses",
            accent = NoorCoral,
            ayat = listOf(
                QuranAyah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "الله واحد لا شريك له أبداً", "Say: He is Allah, the One."),
                QuranAyah(2, "اللَّهُ الصَّمَدُ", "كل المخلوقات تحتاج إلى الله وحده", "Allah, whom all creation depends upon."),
                QuranAyah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "الله لا يشبه البشر ولا بداية له", "He neither gives birth nor was He born."),
                QuranAyah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "لا يوجد شيء يساوي الله أو يشبهه", "And there is nothing equal to Him.")
            )
        ),
        QuranSurah(
            number = 113,
            nameAr = "سُورَةُ الْفَلَقِ",
            nameEn = "Surah Al-Falaq",
            subtitleAr = "حفظ وأمان • ٥ آيات",
            subtitleEn = "The Daybreak • 5 verses",
            accent = NoorOcean,
            ayat = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "أحتمي بالله خالق الصبح الجميل", "Say: I seek protection in the Lord of daybreak."),
                QuranAyah(2, "مِن شَرِّ مَا خَلَقَ", "ليحفظني الله من كل أذى", "From any harm in what He created."),
                QuranAyah(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "وليحفظني في ظلام الليل", "And from the harm of darkness when it settles."),
                QuranAyah(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "الله يحمينا من كل شر خفي", "And from hidden harm."),
                QuranAyah(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "والله يحمينا من الحسد ويمدنا بالخير", "And from the harm of envy.")
            )
        ),
        QuranSurah(
            number = 114,
            nameAr = "سُورَةُ النَّاسِ",
            nameEn = "Surah An-Nas",
            subtitleAr = "الطمأنينة • ٦ آيات",
            subtitleEn = "Mankind • 6 verses",
            accent = NoorLavender,
            ayat = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "أحتمي بالله الذي يرعى الناس كلهم", "Say: I seek protection in the Lord of mankind."),
                QuranAyah(2, "مَلِكِ النَّاسِ", "الله هو الملك العظيم لكل الناس", "The King of mankind."),
                QuranAyah(3, "إِلَٰهِ النَّاسِ", "الله هو الإله الواحد الذي نعبده", "The God of mankind."),
                QuranAyah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "ليحميني الله من الأفكار السيئة", "From the whispers that push us to do wrong."),
                QuranAyah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "التي تحاول إزعاج القلوب", "That whisper into hearts."),
                QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "الله حافظنا من كل سوء في كل وقت", "From every harmful whisper, so we stay safe with Allah.")
            )
        ),
        QuranSurah(
            number = 108,
            nameAr = "سُورَةُ الْكَوْثَرِ",
            nameEn = "Surah Al-Kawthar",
            subtitleAr = "الشكر والكرم • ٣ آيات",
            subtitleEn = "Abundance • 3 verses",
            accent = NoorMeadow,
            ayat = listOf(
                QuranAyah(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "الله أعطى نبينا خيراً كثيراً ونعماً عظيمة", "We have granted you abundant goodness."),
                QuranAyah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "فنشكر الله بالصلاة والخير والكرم", "So pray to your Lord and give generously."),
                QuranAyah(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "الخير والذكر الحسن يبقى مع المؤمن دائماً", "Goodness always endures with those who love Allah.")
            )
        ),
        QuranSurah(
            number = 103,
            nameAr = "سُورَةُ الْعَصْرِ",
            nameEn = "Surah Al-Asr",
            subtitleAr = "قيمة الوقت • ٣ آيات",
            subtitleEn = "Time • 3 verses",
            accent = NoorGoldDark,
            ayat = listOf(
                QuranAyah(1, "وَالْعَصْرِ", "الوقت نعمة ثمينة جداً في حياتنا", "By time, which is so precious."),
                QuranAyah(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "من يضيع وقته بلا فائدة يخسر", "Whoever wastes time loses out."),
                QuranAyah(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "أما من يؤمن ويعمل الخير ويقول الحق ويصبر فهو رابح سعيد", "Except those who believe, do good deeds, share truth, and stay patient.")
            )
        )
    )

    val adhanPhrases: List<AdhanPhrase> = listOf(
        AdhanPhrase("ad1", "اللَّهُ أَكْبَرُ", 4, "الله أعظم من كل شيء في الدنيا", "Allah is the Greatest."),
        AdhanPhrase("ad2", "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", 2, "أؤمن أنه لا معبود بحق إلا الله وحده", "I bear witness that none deserves worship except Allah."),
        AdhanPhrase("ad3", "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", 2, "أؤمن أن سيدنا محمداً ﷺ رسول الله", "I bear witness that Muhammad is the Messenger of Allah."),
        AdhanPhrase("ad4", "حَيَّ عَلَى الصَّلَاةِ", 2, "هيا أقبلوا إلى الصلاة الجميلة", "Come to prayer!"),
        AdhanPhrase("ad5", "حَيَّ عَلَى الْفَلَاحِ", 2, "هيا أقبلوا إلى النجاح والخير والسعادة", "Come to success and happiness!"),
        AdhanPhrase("ad6", "اللَّهُ أَكْبَرُ", 2, "الله أعظم من كل شيء", "Allah is the Greatest."),
        AdhanPhrase("ad7", "لَا إِلَٰهَ إِلَّا اللَّهُ", 1, "لا إله إلا الله وحده", "There is no god except Allah.")
    )

    val dailyAdhkar: List<DhikrItem> = listOf(
        DhikrItem(
            id = "dh_eat_before",
            occasionAr = "قبل الطعام",
            occasionEn = "Before Eating",
            arabicText = "بِسْمِ اللَّهِ",
            explanationAr = "نقولها قبل أن نأكل ليبارك الله في طعامنا.",
            explanationEn = "We say it before eating so Allah blesses our meal.",
            artCode = "apple",
            accent = NoorCoral
        ),
        DhikrItem(
            id = "dh_eat_after",
            occasionAr = "بعد الطعام والشراب",
            occasionEn = "After Eating",
            arabicText = "الْحَمْدُ لِلَّهِ",
            explanationAr = "نشكر الله على نعمة الطعام اللذيذ والماء العذب.",
            explanationEn = "We thank Allah for giving us yummy food and clean water.",
            artCode = "heart",
            accent = NoorMeadow
        ),
        DhikrItem(
            id = "dh_wake",
            occasionAr = "عند الاستيقاظ صباحاً",
            occasionEn = "Waking Up",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            explanationAr = "نشكر الله في كل صباح لأنه أيقظنا بخير وعافية.",
            explanationEn = "We thank Allah every morning for a brand new healthy day.",
            artCode = "sun",
            accent = NoorGoldDark
        ),
        DhikrItem(
            id = "dh_sleep",
            occasionAr = "قبل النوم",
            occasionEn = "Before Sleeping",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            explanationAr = "ننام مطمئنين في حفظ الله ورعايته.",
            explanationEn = "We go to sleep peacefully trusting Allah's care.",
            artCode = "moon",
            accent = NoorLavender
        ),
        DhikrItem(
            id = "dh_wonder",
            occasionAr = "عندما يعجبنا شيء جميل",
            occasionEn = "When Seeing Something Amazing",
            arabicText = "مَا شَاءَ اللَّهُ",
            explanationAr = "نقولها لنذكر أن كل جمال في الكون من صنع الله.",
            explanationEn = "We say it to admire Allah's wonderful creations.",
            artCode = "flower",
            accent = NoorTeal
        ),
        DhikrItem(
            id = "dh_thanks",
            occasionAr = "عند شكر من يساعدنا",
            occasionEn = "Thanking Someone",
            arabicText = "جَزَاكَ اللَّهُ خَيْرًا",
            explanationAr = "أجمل دعاء نشكر به ماما وبابا وأصدقاءنا.",
            explanationEn = "The sweetest thank-you prayer for Mom, Dad, and friends.",
            artCode = "star",
            accent = NoorOcean
        ),
        DhikrItem(
            id = "dh_great",
            occasionAr = "عند رؤية عظمة الكون",
            occasionEn = "Admiring Sky & Nature",
            arabicText = "اللَّهُ أَكْبَرُ",
            explanationAr = "نذكر أن الله أعظم وأكبر من كل ما نراه.",
            explanationEn = "We remember that Allah is greater than everything.",
            artCode = "planet",
            accent = NoorLavenderDark
        )
    )

    /**
     * Strictly verbatim authentic Sahih Hadiths (never altered or paraphrased).
     * Each entry cites its verified Bukhari/Muslim source plus a separate 1-sentence child explanation.
     */
    val sahihHadiths: List<HadithItem> = listOf(
        HadithItem(
            id = "h_eating",
            narratorAr = "عَنْ عُمَرَ بْنِ أَبِي سَلَمَةَ رَضِيَ اللَّهُ عَنْهُمَا",
            verbatimArabic = "«يَا غُلَامُ، سَمِّ اللَّهَ، وَكُلْ بِيَمِينِكَ، وَكُلْ مِمَّا يَلِيكَ»",
            sourceAr = "متفق عليه (صحيح البخاري 5376 وصحيح مسلم 2022)",
            sourceEn = "Sahih al-Bukhari 5376 & Sahih Muslim 2022",
            explanationAr = "يعلمنا نبينا ﷺ ثلاث آداب جميلة للأكل: نقول بسم الله، نأكل باليد اليمنى، ونأكل من أمامنا.",
            explanationEn = "Prophet Muhammad ﷺ teaches three meal manners: say Bismillah, eat with the right hand, and eat from your side.",
            quizQuestionAr = "بأي يد نأكل كما علمنا الحديث؟",
            quizQuestionEn = "Which hand should we eat with?",
            optionsAr = listOf("باليد اليمنى", "بأي يد في الهواء", "لا نستخدم اليد"),
            optionsEn = listOf("Right hand", "Any messy way", "Not mentioned"),
            correctIndex = 0,
            accent = NoorCoral
        ),
        HadithItem(
            id = "h_quran",
            narratorAr = "عَنْ عُثْمَانَ بْنِ عَفَّانَ رَضِيَ اللَّهُ عَنْهُ",
            verbatimArabic = "«خَيْرُكُمْ مَنْ تَعَلَّمَ القُرْآنَ وَعَلَّمَهُ»",
            sourceAr = "صحيح البخاري (5027)",
            sourceEn = "Sahih al-Bukhari 5027",
            explanationAr = "أفضل الناس عند الله هم الذين يتعلمون القرآن ويحبونه ويساعدون غيرهم على تعلمه.",
            explanationEn = "The best of people are those who learn the Quran and teach it to others.",
            quizQuestionAr = "من هم خير الناس في هذا الحديث؟",
            quizQuestionEn = "Who are the best people according to this Hadith?",
            optionsAr = listOf("من تعلّم القرآن وعلّمه", "من نام طوال اليوم", "من لم يقرأ أبداً"),
            optionsEn = listOf("Those who learn & teach Quran", "Those who sleep all day", "Those who skip reading"),
            correctIndex = 0,
            accent = NoorTeal
        ),
        HadithItem(
            id = "h_parents",
            narratorAr = "عَنْ عَبْدِ اللَّهِ بْنِ مَسْعُودٍ رَضِيَ اللَّهُ عَنْهُ قَالَ: سَأَلْتُ النَّبِيَّ ﷺ: أَيُّ الْعَمَلِ أَحَبُّ إِلَى اللَّهِ؟",
            verbatimArabic = "«الصَّلَاةُ عَلَى وَقْتِهَا» قَالَ: ثُمَّ أَيٌّ؟ قَالَ: «ثُمَّ بِرُّ الوَالِدَيْنِ»",
            sourceAr = "متفق عليه (صحيح البخاري 527 وصحيح مسلم 85)",
            sourceEn = "Sahih al-Bukhari 527 & Sahih Muslim 85",
            explanationAr = "أحب الأعمال إلى الله الصلاة في وقتها ثم طاعة ماما وبابا وحبهما ومساعدتهما.",
            explanationEn = "Two deeds Allah loves most are praying on time and being kind and obedient to parents.",
            quizQuestionAr = "ماذا يأتي بعد الصلاة في وقتها من أحب الأعمال إلى الله؟",
            quizQuestionEn = "What deed is mentioned right after prayer on time?",
            optionsAr = listOf("برّ الوالدين وطاعتهما", "اللعب المتأخر", "إهمال الغرفة"),
            optionsEn = listOf("Kindness to parents", "Staying up late", "Leaving toys messy"),
            correctIndex = 0,
            accent = NoorMeadow
        ),
        HadithItem(
            id = "h_purity",
            narratorAr = "عَنْ أَبِي مَالِكٍ الْأَشْعَرِيِّ رَضِيَ اللَّهُ عَنْهُ",
            verbatimArabic = "«الطُّهُورُ شَطْرُ الإِيمَانِ»",
            sourceAr = "صحيح مسلم (223)",
            sourceEn = "Sahih Muslim 223",
            explanationAr = "النظافة والوضوء جزء كبير ومهم جداً من إيماننا وحبنا لله.",
            explanationEn = "Cleanliness and purity are half of faith — Allah loves clean kids!",
            quizQuestionAr = "ماذا يعلّمنا هذا الحديث عن النظافة؟",
            quizQuestionEn = "What does this Hadith teach about cleanliness?",
            optionsAr = listOf("أنها شطر الإيمان", "أنها غير مهمة", "أنها للصيف فقط"),
            optionsEn = listOf("It is half of faith", "It doesn't matter", "Only in summer"),
            correctIndex = 0,
            accent = NoorOcean
        ),
        HadithItem(
            id = "h_kind_word",
            narratorAr = "عَنْ أَبِي هُرَيْرَةَ رَضِيَ اللَّهُ عَنْهُ",
            verbatimArabic = "«وَالكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ»",
            sourceAr = "متفق عليه (صحيح البخاري 2989 وصحيح مسلم 1009)",
            sourceEn = "Sahih al-Bukhari 2989 & Sahih Muslim 1009",
            explanationAr = "عندما نقول كلمة حلوة مثل شكراً أو من فضلك أو جزاك الله خيراً نأخذ أجر صدقة.",
            explanationEn = "Saying a kind word like 'Thank you' or 'Please' counts as a good charity deed!",
            quizQuestionAr = "الكلمة الطيبة اللطيفة تُعدّ عند الله ماذا؟",
            quizQuestionEn = "What does a kind word count as?",
            optionsAr = listOf("صدقة", "لعبة فقط", "لا شيء"),
            optionsEn = listOf("Charity (Sadaqah)", "Just a toy", "Nothing"),
            correctIndex = 0,
            accent = NoorLavender
        ),
        HadithItem(
            id = "h_smile",
            narratorAr = "عَنْ أَبِي ذَرٍّ رَضِيَ اللَّهُ عَنْهُ",
            verbatimArabic = "«لَا تَحْقِرَنَّ مِنَ الْمَعْرُوفِ شَيْئًا، وَلَوْ أَنْ تَلْقَى أَخَاكَ بِوَجْهٍ طَلْقٍ»",
            sourceAr = "صحيح مسلم (2626)",
            sourceEn = "Sahih Muslim 2626",
            explanationAr = "لا تقل أبداً إن الابتسامة شيء صغير، فمقابلة الناس بوجه مبتسم عمل خير كبير.",
            explanationEn = "Never think a small kindness is too tiny — greeting others with a bright smile is a wonderful deed!",
            quizQuestionAr = "كيف نقابل إخوتنا وأصدقاءنا حسب الحديث؟",
            quizQuestionEn = "How should we greet others according to the Hadith?",
            optionsAr = listOf("بوجه مبتسم لطيف", "بغضب وعبوس", "دون سلام"),
            optionsEn = listOf("With a cheerful smiling face", "With a frown", "By ignoring them"),
            correctIndex = 0,
            accent = NoorGoldDark
        ),
        HadithItem(
            id = "h_brother",
            narratorAr = "عَنْ أَنَسِ بْنِ مَالِكٍ رَضِيَ اللَّهُ عَنْهُ",
            verbatimArabic = "«لَا يُؤْمِنُ أَحَدُكُمْ، حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ»",
            sourceAr = "متفق عليه (صحيح البخاري 13 وصحيح مسلم 45)",
            sourceEn = "Sahih al-Bukhari 13 & Sahih Muslim 45",
            explanationAr = "المسلم يحب للآخرين كل خير وفرح تماماً كما يحبه لنفسه.",
            explanationEn = "We should wish happiness and good things for others just like we wish for ourselves.",
            quizQuestionAr = "ماذا نحب لأصدقائنا وإخوتنا؟",
            quizQuestionEn = "What should we wish for our friends and siblings?",
            optionsAr = listOf("ما نحبه لأنفسنا من الخير", "أن يبقوا وحدهم", "أن يأخذوا أقل"),
            optionsEn = listOf("The same good we love for ourselves", "Nothing", "Less fun"),
            correctIndex = 0,
            accent = NoorRose
        ),
        HadithItem(
            id = "h_mercy",
            narratorAr = "عَنْ أَبِي هُرَيْرَةَ رَضِيَ اللَّهُ عَنْهُ",
            verbatimArabic = "«مَنْ لَا يَرْحَمْ لَا يُرْحَمْ»",
            sourceAr = "متفق عليه (صحيح البخاري 5997 وصحيح مسلم 2318)",
            sourceEn = "Sahih al-Bukhari 5997 & Sahih Muslim 2318",
            explanationAr = "نكون رحماء ولطفاء مع الصغار والحيوانات والجميع ليرحمنا الله.",
            explanationEn = "Be gentle and merciful to everyone and to animals, and Allah will show mercy to you.",
            quizQuestionAr = "ماذا يفعل الطفل المؤمن مع الصغار والحيوانات؟",
            quizQuestionEn = "How should we treat little ones and animals?",
            optionsAr = listOf("يرحمهم ويرفق بهم", "يؤذيهم", "يصرخ عليهم"),
            optionsEn = listOf("Show mercy and kindness", "Hurt them", "Yell at them"),
            correctIndex = 0,
            accent = NoorTealDark
        )
    )

    val wordQuizBank: List<WordQuizItem> = listOf(
        WordQuizItem("wq_lion", "lion", "أسد", "Lion", listOf("أرنب", "سمكة", "بومة"), listOf("Rabbit", "Fish", "Owl")),
        WordQuizItem("wq_rabbit", "rabbit", "أرنب", "Rabbit", listOf("أسد", "نحلة", "فراشة"), listOf("Lion", "Bee", "Butterfly")),
        WordQuizItem("wq_panda", "panda", "باندا", "Panda", listOf("ثعلب", "تفاحة", "قمر"), listOf("Fox", "Apple", "Moon")),
        WordQuizItem("wq_fox", "fox", "ثعلب", "Fox", listOf("باندا", "سمكة", "وردة"), listOf("Panda", "Fish", "Flower")),
        WordQuizItem("wq_owl", "owl", "بومة", "Owl", listOf("نحلة", "موزة", "شمس"), listOf("Bee", "Banana", "Sun")),
        WordQuizItem("wq_butterfly", "butterfly", "فراشة", "Butterfly", listOf("أسد", "كوكب", "برتقالة"), listOf("Lion", "Planet", "Orange")),
        WordQuizItem("wq_fish", "fish", "سمكة", "Fish", listOf("بومة", "صاروخ", "نجمة"), listOf("Owl", "Rocket", "Star")),
        WordQuizItem("wq_bee", "bee", "نحلة", "Bee", listOf("أرنب", "هلال", "تفاحة"), listOf("Rabbit", "Moon", "Apple")),
        WordQuizItem("wq_apple", "apple", "تفاحة", "Apple", listOf("موزة", "سمكة", "شمس"), listOf("Banana", "Fish", "Sun")),
        WordQuizItem("wq_sun", "sun", "شمس", "Sun", listOf("هلال", "وردة", "قطرة"), listOf("Moon", "Flower", "Droplet")),
        WordQuizItem("wq_moon", "moon", "قمر", "Moon", listOf("شمس", "فراشة", "نجمة"), listOf("Sun", "Butterfly", "Star")),
        WordQuizItem("wq_rocket", "rocket", "صاروخ", "Rocket", listOf("سمكة", "تفاحة", "نحلة"), listOf("Fish", "Apple", "Bee"))
    )

    val spellingWords: List<SpellingWordItem> = listOf(
        SpellingWordItem("sp_lion", "lion", "أسد", listOf("أ", "س", "د"), "LION", listOf("L", "I", "O", "N"), "ملك الغابة الشجاع", "Brave king of the savanna"),
        SpellingWordItem("sp_moon", "moon", "قمر", listOf("ق", "م", "ر"), "MOON", listOf("M", "O", "O", "N"), "ينير السماء ليلاً", "Shines softly at night"),
        SpellingWordItem("sp_sun", "sun", "شمس", listOf("ش", "م", "س"), "SUN", listOf("S", "U", "N"), "تعطينا الضوء والدفء", "Gives us light & warmth"),
        SpellingWordItem("sp_fish", "fish", "سمك", listOf("س", "م", "ك"), "FISH", listOf("F", "I", "S", "H"), "تسبح في البحر والماء", "Swims happily in water"),
        SpellingWordItem("sp_star", "star", "نجم", listOf("ن", "ج", "م"), "STAR", listOf("S", "T", "A", "R"), "يتلألأ في السماء ليلاً", "Twinkles in the night sky"),
        SpellingWordItem("sp_bee", "bee", "نحل", listOf("ن", "ح", "ل"), "BEE", listOf("B", "E", "E"), "يصنع العسل اللذيذ", "Makes sweet golden honey")
    )

    val yesNoSituations: List<YesNoSituationItem> = listOf(
        YesNoSituationItem(
            id = "yn_mom",
            artCode = "heart",
            situationAr = "نادَتْ عليك ماما وأنت تلعب، هل ترد عليها فوراً وتسمع كلامها؟",
            situationEn = "Mom calls you while you're playing. Should you answer kindly right away?",
            correctAnswerIsYes = true,
            feedbackAr = "ما شاء الله! طاعة ماما وبرّ الوالدين من أحب الأعمال إلى الله.",
            feedbackEn = "Awesome! Listening to Mom right away shows love and great manners."
        ),
        YesNoSituationItem(
            id = "yn_bismillah",
            artCode = "apple",
            situationAr = "قبل أن تبدأ الأكل، هل تقول «بسم الله» وتأكل باليد اليمنى؟",
            situationEn = "Before eating, should we say 'Bismillah' and eat with our right hand?",
            correctAnswerIsYes = true,
            feedbackAr = "بارك الله فيك! هكذا علّمنا نبينا ﷺ أن نسمّي الله ونأكل بيميننا.",
            feedbackEn = "Wonderful! We say Bismillah and eat neatly with our right hand."
        ),
        YesNoSituationItem(
            id = "yn_lie",
            artCode = "star",
            situationAr = "لو أوقعت الكوب عن طريق الخطأ، هل تخبئ الأمر ولا تقول الصدق؟",
            situationEn = "If you accidentally drop a cup, should you hide and not tell the truth?",
            correctAnswerIsYes = false,
            feedbackAr = "البطل الشجاع يقول الصدق دائماً ويعتذر بلطف.",
            feedbackEn = "Brave heroes always tell the truth and say sorry politely!"
        ),
        YesNoSituationItem(
            id = "yn_thanks",
            artCode = "flower",
            situationAr = "ساعدك صديقك في ترتيب مكعباتك، هل تقول له «جزاك الله خيراً» وشكراً؟",
            situationEn = "Your friend helped clean up your blocks. Should you thank them kindly?",
            correctAnswerIsYes = true,
            feedbackAr = "أحسنت! الكلمة الطيبة صدقة وتفرح القلوب.",
            feedbackEn = "Great job! A kind word counts as charity and makes friends smile."
        ),
        YesNoSituationItem(
            id = "yn_water",
            artCode = "droplet",
            situationAr = "انتهيت من غسل يديك، هل تترك الصنبور مفتوحاً يضيع الماء؟",
            situationEn = "After washing your hands, should you leave the water running?",
            correctAnswerIsYes = false,
            feedbackAr = "فكّر بعقل! الماء نعمة من الله، نغلق الصنبور بعد الاستخدام لنحافظ عليه.",
            feedbackEn = "Smart thinking! Water is a precious blessing, so we turn off the tap."
        ),
        YesNoSituationItem(
            id = "yn_cat",
            artCode = "rabbit",
            situationAr = "وجدت حيواناً صغيراً عطشاناً، هل ترفق به وتعطيه ماءً؟",
            situationEn = "If you see a thirsty little animal, should you gently give it water?",
            correctAnswerIsYes = true,
            feedbackAr = "ممتاز! «من لا يرحم لا يُرحم» والرفق بالحيوان عمل رائع.",
            feedbackEn = "Kind heart! Showing mercy to animals is a wonderful good deed."
        )
    )
}
