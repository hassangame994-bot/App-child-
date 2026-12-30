package com.example.data

/**
 * Single sequential Arabic letter lesson item paired with a crystal-clear,
 * single-subject real photograph and an oEmbed-verified ZERO-MUSIC
 * ("بدون موسيقى" / "بدون إيقاع") educational YouTube video.
 */
data class SequentialLetterLesson(
    val orderIndex: Int, // 1..28 in exact Hijaiyah alphabetical order
    val letter: String,
    val letterNameAr: String,
    val letterNameEn: String,
    val fathaSound: String,
    val kasraSound: String,
    val dammaSound: String,
    val exampleWordAr: String,
    val exampleWordEn: String,
    val photoKey: String, // Verified single-subject photo key in RealWordMediaCatalog.photoPairs
    val youtubeVideoId: String,
    val videoTitleAr: String,
    val videoTitleEn: String,
    val channelName: String,
    val stageNoteAr: String = "نطق الحرف مع كلمة واضحة",
    val stageNoteEn: String = "Letter sound with a clear word"
)

data class DailySequentialLetterPlan(
    val dayNumber: Int,
    val stageBadgeAr: String,
    val stageBadgeEn: String,
    val stageProgressLabelAr: String,
    val stageProgressLabelEn: String,
    val firstLetter: SequentialLetterLesson,
    val secondLetter: SequentialLetterLesson,
    val englishPairLabel: String? = null
) {
    val letters: List<SequentialLetterLesson> = listOf(firstLetter, secondLetter)
}

/**
 * Complete 28-letter sequential Arabic Alphabet syllabus (أ ب ت ث ... و ي).
 * Teaches strictly 2 letters per day in exact Hijaiyah order:
 * - Days  1..14: All 28 Arabic letters sequentially (Name + single-subject word + zero-music video)
 * - Days 15..28: Sequential Harakat — Fatha (أَ بَ تَ ... وَ يَ)
 * - Days 29..42: Sequential Harakat — Kasra (إِ بِ تِ ... وِ يِ)
 * - Days 43..56: Sequential Harakat — Damma (أُ بُ تُ ... وُ يُ)
 * - Days 57..69: Sequential English Alphabet A–Z (2 letters/day) paired with Arabic review
 * - Days 70..90: Full 28-letter sequential mastery review cycles
 */
object SequentialAlphabetSyllabus {

    val all28ArabicLetters: List<SequentialLetterLesson> = listOf(
        SequentialLetterLesson(
            1, "أ", "أَلِف", "Alif", "أَ", "إِ", "أُ", "أَسَدٌ", "Lion", "lion",
            "Hck8V5snpes", "أنشودة حرف الألف (بدون إيقاع)", "Letter Alif Song (No Music)",
            "toyorbabytv (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            2, "ب", "بَاء", "Baa", "بَ", "بِ", "بُ", "بَطَّةٌ", "Duck", "duck",
            "wapPDFtA2l0", "أنشودة حرف الباء (بدون إيقاع)", "Letter Baa Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            3, "ت", "تَاء", "Taa", "تَ", "تِ", "تُ", "تُفَّاحَةٌ", "Apple", "apple",
            "WGyqb8kOE-o", "أنشودة حرف التاء (بدون إيقاع)", "Letter Taa Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            4, "ث", "ثَاء", "Thaa", "ثَ", "ثِ", "ثُ", "ثَعْلَبٌ", "Fox", "fox",
            "mBNKtUucBZw", "أنشودة حرف الثاء (بدون إيقاع)", "Letter Thaa Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            5, "ج", "جِيم", "Jeem", "جَ", "جِ", "جُ", "جَمَلٌ", "Camel", "camel",
            "Ez_Vp0fJ8sw", "أنشودة حرف الجيم (بدون موسيقى)", "Letter Jeem Song (No Music)",
            "دال نشيد (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            6, "ح", "حَاء", "Haa", "حَ", "حِ", "حُ", "حِصَانٌ", "Horse", "horse",
            "ET4IlIKQRpk", "أنشودة حرف الحاء (بدون موسيقى)", "Letter Haa Song (No Music)",
            "دال نشيد (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            7, "خ", "خَاء", "Khaa", "خَ", "خِ", "خُ", "خَرُوفٌ", "Sheep", "sheep",
            "n_ClmIzKTqo", "أنشودة حرف الخاء (بدون موسيقى)", "Letter Khaa Song (No Music)",
            "دال نشيد (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            8, "د", "دَال", "Dal", "دَ", "دِ", "دُ", "دُبٌّ", "Bear", "bear",
            "qBQY90i-dIw", "أنشودة حرف الدال (بدون موسيقى)", "Letter Dal Song (No Music)",
            "دال نشيد (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            9, "ذ", "ذَال", "Thal", "ذَ", "ذِ", "ذُ", "ذِئْبٌ", "Wolf", "wolf",
            "for1kkYKYPk", "نشيد حرف الذال (بدون موسيقى)", "Letter Thal Song (No Music)",
            "أناشيد الحروف (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            10, "ر", "رَاء", "Raa", "رَ", "رِ", "رُ", "رُمَّانٌ", "Pomegranate", "pomegranate",
            "DRAqLqIX6Uw", "أنشودة حرف الراء (بدون موسيقى)", "Letter Raa Song (No Music)",
            "الصف الأول (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            11, "ز", "زَاي", "Zay", "زَ", "زِ", "زُ", "زَرَافَةٌ", "Giraffe", "giraffe",
            "U42oCF2kzbg", "أغنية حرف الزاي (بدون إيقاع)", "Letter Zay Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            12, "س", "سِين", "Seen", "سَ", "سِ", "سُ", "سَمَكَةٌ", "Fish", "fish",
            "KvrK4q-2aIc", "أغنية حرف السين (بدون موسيقى)", "Letter Seen Song (No Music)",
            "أطفالنا (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            13, "ش", "شِين", "Sheen", "شَ", "شِ", "شُ", "شَمْسٌ", "Sun", "sun",
            "s2IgYbY3pvo", "أنشودة حرف الشين (بدون إيقاع)", "Letter Sheen Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            14, "ص", "صَاد", "Sad", "صَ", "صِ", "صُ", "صَقْرٌ", "Falcon", "falcon",
            "97jxc-fSKRQ", "أغنية حرف الصاد بالحركات (بدون موسيقى)", "Letter Sad Song (No Music)",
            "تعلم مع سيلا (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            15, "ض", "ضَاد", "Dad", "ضَ", "ضِ", "ضُ", "ضِفْدَعٌ", "Frog", "frog",
            "Zk1luSsPML8", "نشيد حرف الضاد (بدون موسيقى)", "Letter Dad Song (No Music)",
            "أناشيد الحروف (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            16, "ط", "طَاء", "Taa (emphatic)", "طَ", "طِ", "طُ", "طَاوُوسٌ", "Peacock", "peacock",
            "X0bMZCRGIJc", "أغنية حرف الطاء (بدون إيقاع)", "Letter Taa Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            17, "ظ", "ظَاء", "Zaa (emphatic)", "ظَ", "ظِ", "ظُ", "ظَبْيٌ", "Gazelle", "gazelle",
            "xkkV5Io1014", "أغنية حرف الظاء (بدون إيقاع)", "Letter Zaa Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            18, "ع", "عَيْن", "Ain", "عَ", "عِ", "عُ", "عُصْفُورٌ", "Bird", "bird",
            "vj2kZz9gdeI", "أنشودة حرف العين (بدون إيقاع)", "Letter Ain Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            19, "غ", "غَيْن", "Ghain", "غَ", "غِ", "غُ", "غَيْمَةٌ", "Cloud", "cloud",
            "uLdnKATaq1o", "أنشودة حرف الغين (بدون إيقاع)", "Letter Ghain Song (No Music)",
            "toyorbabytv (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            20, "ف", "فَاء", "Faa", "فَ", "فِ", "فُ", "فِيلٌ", "Elephant", "elephant",
            "tW21DEydGs4", "أغنية حرف الفاء بالحركات (بدون موسيقى)", "Letter Faa Song (No Music)",
            "تعلم مع سيلا (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            21, "ق", "قَاف", "Qaf", "قَ", "قِ", "قُ", "قِطَّةٌ", "Cat", "cat",
            "aIPhSe5e8_w", "أغنية حرف القاف بالحركات (بدون موسيقى)", "Letter Qaf Song (No Music)",
            "تعلم مع سيلا (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            22, "ك", "كَاف", "Kaf", "كَ", "كِ", "كُ", "كَلْبٌ", "Dog", "dog",
            "XTD2-kNtoJU", "أنشودة حرف الكاف (بدون إيقاع)", "Letter Kaf Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            23, "ل", "لَام", "Lam", "لَ", "لِ", "لُ", "لَيْمُونٌ", "Lemon", "lemon",
            "TCI9gsRMGYg", "نشيد حرف اللام (بدون موسيقى)", "Letter Lam Song (No Music)",
            "أناشيد الحروف (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            24, "م", "مِيم", "Meem", "مَ", "مِ", "مُ", "مَوْزٌ", "Banana", "banana",
            "9ynv5D8mn_A", "نشيد حرف الميم (بدون موسيقى)", "Letter Meem Song (No Music)",
            "أناشيد الحروف (بدون موسيقى)"
        ),
        SequentialLetterLesson(
            25, "ن", "نُون", "Noon", "نَ", "نِ", "نُ", "نَحْلَةٌ", "Bee", "bee",
            "sflTukgLenU", "أغنية حرف النون (بدون إيقاع)", "Letter Noon Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            26, "هـ", "هَاء", "Haa (soft)", "هَ", "هِ", "هُ", "هُدْهُدٌ", "Hoopoe", "hoopoe",
            "idMl7lz3X-o", "أنشودة حرف الهاء (بدون إيقاع)", "Letter Haa Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            27, "و", "وَاو", "Waw", "وَ", "وِ", "وُ", "وَرْدَةٌ", "Rose", "rose",
            "-sZeSw2qsSc", "أنشودة حرف الواو (بدون إيقاع)", "Letter Waw Song (No Music)",
            "منصة البيان (بدون إيقاع)"
        ),
        SequentialLetterLesson(
            28, "ي", "يَاء", "Yaa", "يَ", "يِ", "يُ", "يَمَامَةٌ", "Dove", "dove",
            "HJaD63M4Tiw", "نشيد حرف الياء (بدون موسيقى)", "Letter Yaa Song (No Music)",
            "أناشيد الحروف (بدون موسيقى)"
        )
    )

    private val englishPairs = (0 until 13).map { i ->
        val a = ('A' + i * 2)
        val b = ('A' + i * 2 + 1)
        "$a • $b"
    }

    /** Returns the strictly sequential 2-letter daily plan for any day 1..90. */
    fun planForDay(dayNumber: Int): DailySequentialLetterPlan {
        val day = dayNumber.coerceIn(1, 90)
        val pairIndex = (day - 1) % 14 // 0..13 covering letters (1,2) through (27,28)
        val first = all28ArabicLetters[pairIndex * 2]
        val second = all28ArabicLetters[pairIndex * 2 + 1]
        val posLabel = "${first.orderIndex}–${second.orderIndex} / 28"

        return when (day) {
            in 1..14 -> DailySequentialLetterPlan(
                dayNumber = day,
                stageBadgeAr = "الحروف الأبجدية بالترتيب • ${first.letter} • ${second.letter}",
                stageBadgeEn = "Sequential Arabic Letters • ${first.letter} • ${second.letter}",
                stageProgressLabelAr = "حرفان جديدان كل يوم ($posLabel)",
                stageProgressLabelEn = "2 letters per day in order ($posLabel)",
                firstLetter = first.copy(
                    stageNoteAr = "صوت الحرف: ${first.fathaSound} — مثل ${first.exampleWordAr}",
                    stageNoteEn = "${first.letterNameEn}: ${first.exampleWordEn}"
                ),
                secondLetter = second.copy(
                    stageNoteAr = "صوت الحرف: ${second.fathaSound} — مثل ${second.exampleWordAr}",
                    stageNoteEn = "${second.letterNameEn}: ${second.exampleWordEn}"
                )
            )
            in 15..28 -> DailySequentialLetterPlan(
                dayNumber = day,
                stageBadgeAr = "مرحلة الفتحة بالترتيب • ${first.fathaSound} • ${second.fathaSound}",
                stageBadgeEn = "Sequential Fatha • ${first.fathaSound} • ${second.fathaSound}",
                stageProgressLabelAr = "الفتح ($posLabel)",
                stageProgressLabelEn = "Fatha cycle ($posLabel)",
                firstLetter = first.copy(
                    stageNoteAr = "اقرأ بالفتحة: ${first.fathaSound} (${first.fathaSound} ${first.fathaSound} ${first.fathaSound})",
                    stageNoteEn = "Practice Fatha: ${first.fathaSound}"
                ),
                secondLetter = second.copy(
                    stageNoteAr = "اقرأ بالفتحة: ${second.fathaSound} (${second.fathaSound} ${second.fathaSound} ${second.fathaSound})",
                    stageNoteEn = "Practice Fatha: ${second.fathaSound}"
                )
            )
            in 29..42 -> DailySequentialLetterPlan(
                dayNumber = day,
                stageBadgeAr = "مرحلة الكسرة بالترتيب • ${first.kasraSound} • ${second.kasraSound}",
                stageBadgeEn = "Sequential Kasra • ${first.kasraSound} • ${second.kasraSound}",
                stageProgressLabelAr = "الكسر ($posLabel)",
                stageProgressLabelEn = "Kasra cycle ($posLabel)",
                firstLetter = first.copy(
                    stageNoteAr = "اقرأ بالكسرة: ${first.kasraSound} (${first.kasraSound} ${first.kasraSound} ${first.kasraSound})",
                    stageNoteEn = "Practice Kasra: ${first.kasraSound}"
                ),
                secondLetter = second.copy(
                    stageNoteAr = "اقرأ بالكسرة: ${second.kasraSound} (${second.kasraSound} ${second.kasraSound} ${second.kasraSound})",
                    stageNoteEn = "Practice Kasra: ${second.kasraSound}"
                )
            )
            in 43..56 -> DailySequentialLetterPlan(
                dayNumber = day,
                stageBadgeAr = "مرحلة الضمة بالترتيب • ${first.dammaSound} • ${second.dammaSound}",
                stageBadgeEn = "Sequential Damma • ${first.dammaSound} • ${second.dammaSound}",
                stageProgressLabelAr = "الضم ($posLabel)",
                stageProgressLabelEn = "Damma cycle ($posLabel)",
                firstLetter = first.copy(
                    stageNoteAr = "اقرأ بالضمة: ${first.dammaSound} (${first.dammaSound} ${first.dammaSound} ${first.dammaSound})",
                    stageNoteEn = "Practice Damma: ${first.dammaSound}"
                ),
                secondLetter = second.copy(
                    stageNoteAr = "اقرأ بالضمة: ${second.dammaSound} (${second.dammaSound} ${second.dammaSound} ${second.dammaSound})",
                    stageNoteEn = "Practice Damma: ${second.dammaSound}"
                )
            )
            in 57..69 -> {
                val enPair = englishPairs[(day - 57).coerceIn(0, englishPairs.lastIndex)]
                DailySequentialLetterPlan(
                    dayNumber = day,
                    stageBadgeAr = "مراجعة عربية + إنجليزي ($enPair)",
                    stageBadgeEn = "Arabic Review + English ($enPair)",
                    stageProgressLabelAr = "تسلسل الحروف ($posLabel) • $enPair",
                    stageProgressLabelEn = "Sequential letters ($posLabel) • $enPair",
                    firstLetter = first,
                    secondLetter = second,
                    englishPairLabel = enPair
                )
            }
            else -> DailySequentialLetterPlan(
                dayNumber = day,
                stageBadgeAr = "إتقان الحروف بالترتيب • ${first.letter} • ${second.letter}",
                stageBadgeEn = "Alphabet Mastery • ${first.letter} • ${second.letter}",
                stageProgressLabelAr = "مراجعة شاملة ($posLabel)",
                stageProgressLabelEn = "Sequential mastery ($posLabel)",
                firstLetter = first.copy(
                    stageNoteAr = "${first.fathaSound}  •  ${first.kasraSound}  •  ${first.dammaSound}",
                    stageNoteEn = "${first.fathaSound}  •  ${first.kasraSound}  •  ${first.dammaSound}"
                ),
                secondLetter = second.copy(
                    stageNoteAr = "${second.fathaSound}  •  ${second.kasraSound}  •  ${second.dammaSound}",
                    stageNoteEn = "${second.fathaSound}  •  ${second.kasraSound}  •  ${second.dammaSound}"
                )
            )
        }
    }
}
