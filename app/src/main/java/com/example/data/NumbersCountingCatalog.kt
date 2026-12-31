package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class NumberLevel(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val range: IntRange,
    val accent: Color
) {
    LEVEL_1("lvl1", "المستوى ١: ١–٥", "Level 1: 1–5", 1..5, NoorMeadow),
    LEVEL_2("lvl2", "المستوى ٢: ٦–١٠", "Level 2: 6–10", 6..10, NoorOcean),
    LEVEL_3("lvl3", "المستوى ٣: ١١–٢٠", "Level 3: 11–20", 11..20, NoorLavender)
}

enum class NumberQuizMode(
    val id: String,
    val labelAr: String,
    val labelEn: String
) {
    COUNT_OBJECTS("count", "كم عدده؟", "Count Them"),
    FIND_BY_AUDIO("audio", "اسمع واختر", "Listen & Pick"),
    MATCH_QUANTITY("match", "اختر الكمية", "Match Group")
}

data class NumberLessonItem(
    val value: Int,
    val level: NumberLevel,
    val arabicNumeral: String,
    val nameAr: String,
    val nameEn: String,
    val pictogramCode: String,
    val itemPluralAr: String,
    val itemPluralEn: String,
    val accent: Color,
    val softBg: Color
) {
    val tensCount: Int get() = value / 10
    val onesCount: Int get() = value % 10
}

data class NumberQuizQuestion(
    val mode: NumberQuizMode,
    val target: NumberLessonItem,
    val options: List<NumberLessonItem>
)

object NumbersCountingCatalog {

    val allNumbers: List<NumberLessonItem> = listOf(
        NumberLessonItem(1, NumberLevel.LEVEL_1, "١", "وَاحِد", "One", "apple", "تفاحة", "apple", NoorCoral, NoorSoftPeach),
        NumberLessonItem(2, NumberLevel.LEVEL_1, "٢", "اِثْنَان", "Two", "balloon", "بالونات", "balloons", NoorOcean, NoorSoftSky),
        NumberLessonItem(3, NumberLevel.LEVEL_1, "٣", "ثَلَاثَة", "Three", "star", "نجوم", "stars", NoorGoldDark, NoorSoftLemon),
        NumberLessonItem(4, NumberLevel.LEVEL_1, "٤", "أَرْبَعَة", "Four", "fish", "أسماك", "fish", NoorTeal, NoorSoftMint),
        NumberLessonItem(5, NumberLevel.LEVEL_1, "٥", "خَمْسَة", "Five", "blue_dot", "كرات", "balls", NoorOceanDark, NoorSoftSky),

        NumberLessonItem(6, NumberLevel.LEVEL_2, "٦", "سِتَّة", "Six", "flower", "وردات", "flowers", NoorRose, NoorSoftPeach),
        NumberLessonItem(7, NumberLevel.LEVEL_2, "٧", "سَبْعَة", "Seven", "orange", "برتقالات", "oranges", NoorCoral, NoorSoftLemon),
        NumberLessonItem(8, NumberLevel.LEVEL_2, "٨", "ثَمَانِيَة", "Eight", "berry", "فراولات", "strawberries", NoorRose, NoorSoftPeach),
        NumberLessonItem(9, NumberLevel.LEVEL_2, "٩", "تِسْعَة", "Nine", "banana", "موزات", "bananas", NoorGoldDark, NoorSoftLemon),
        NumberLessonItem(10, NumberLevel.LEVEL_2, "١٠", "عَشَرَة", "Ten", "star", "نجوم", "stars", NoorLavender, Color(0xFFF3E8FF)),

        NumberLessonItem(11, NumberLevel.LEVEL_3, "١١", "أَحَدَ عَشَرَ", "Eleven", "apple", "تفاحة", "apples", NoorCoral, NoorSoftPeach),
        NumberLessonItem(12, NumberLevel.LEVEL_3, "١٢", "اِثْنَا عَشَرَ", "Twelve", "balloon", "بالوناً", "balloons", NoorOcean, NoorSoftSky),
        NumberLessonItem(13, NumberLevel.LEVEL_3, "١٣", "ثَلَاثَةَ عَشَرَ", "Thirteen", "star", "نجمة", "stars", NoorGoldDark, NoorSoftLemon),
        NumberLessonItem(14, NumberLevel.LEVEL_3, "١٤", "أَرْبَعَةَ عَشَرَ", "Fourteen", "fish", "سمكة", "fish", NoorTeal, NoorSoftMint),
        NumberLessonItem(15, NumberLevel.LEVEL_3, "١٥", "خَمْسَةَ عَشَرَ", "Fifteen", "blue_dot", "كرة", "balls", NoorOceanDark, NoorSoftSky),
        NumberLessonItem(16, NumberLevel.LEVEL_3, "١٦", "سِتَّةَ عَشَرَ", "Sixteen", "flower", "وردة", "flowers", NoorRose, NoorSoftPeach),
        NumberLessonItem(17, NumberLevel.LEVEL_3, "١٧", "سَبْعَةَ عَشَرَ", "Seventeen", "heart", "قلباً", "hearts", NoorCoral, NoorSoftPeach),
        NumberLessonItem(18, NumberLevel.LEVEL_3, "١٨", "ثَمَانِيَةَ عَشَرَ", "Eighteen", "leaf", "ورقة", "leaves", NoorMeadow, NoorSoftMint),
        NumberLessonItem(19, NumberLevel.LEVEL_3, "١٩", "تِسْعَةَ عَشَرَ", "Nineteen", "diamond", "جوهرة", "gems", NoorLavender, Color(0xFFF3E8FF)),
        NumberLessonItem(20, NumberLevel.LEVEL_3, "٢٠", "عِشْرُونَ", "Twenty", "star", "نجمة ذهبية", "golden stars", NoorGoldDark, NoorSoftLemon)
    )

    fun numbersForLevel(level: NumberLevel): List<NumberLessonItem> =
        allNumbers.filter { it.level == level }

    fun itemFor(value: Int): NumberLessonItem =
        allNumbers.firstOrNull { it.value == value } ?: allNumbers.first()

    /**
     * Generates deterministic or varied 4-choice quiz questions within a level.
     */
    fun generateQuestion(
        level: NumberLevel,
        mode: NumberQuizMode,
        seedIndex: Int
    ): NumberQuizQuestion {
        val pool = numbersForLevel(level)
        val target = pool[Math.floorMod(seedIndex, pool.size)]
        val others = pool.filter { it.value != target.value }
        val step = 1 + Math.floorMod(seedIndex, others.size.coerceAtLeast(1))
        val distractors = buildList<NumberLessonItem> {
            for (i in 0 until 3) {
                val candidate = others[Math.floorMod(seedIndex + i * step, others.size)]
                if (candidate.value != target.value && this.none { d -> d.value == candidate.value }) {
                    add(candidate)
                }
            }
            for (fallback in others) {
                if (size >= 3) break
                if (this.none { d -> d.value == fallback.value }) add(fallback)
            }
        }.take(3)
        val options = (distractors + target).sortedBy {
            Math.floorMod(it.value * 31 + seedIndex * 17, 97)
        }
        return NumberQuizQuestion(mode = mode, target = target, options = options)
    }

    fun countingChantAr(item: NumberLessonItem): String =
        "${item.nameAr} ... ${item.nameAr} ... ${item.nameAr}!"

    fun countingChantEn(item: NumberLessonItem): String =
        "${item.nameEn} ... ${item.nameEn} ... ${item.nameEn}!"
}
