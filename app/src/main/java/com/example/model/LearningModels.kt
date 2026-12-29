package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    val isArabic: Boolean get() = this == AR
}

fun AppLanguage.pick(ar: String, en: String): String = if (this == AppLanguage.AR) ar else en

enum class SubjectId(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val emoji: String,
    val accent: Color,
    val accentDark: Color,
    val softBg: Color
) {
    LETTERS(
        id = "letters",
        titleAr = "الحروف والكلمات",
        titleEn = "Letters & Words",
        subtitleAr = "انطق وتعلم الحروف",
        subtitleEn = "Hear & learn letters",
        emoji = "🔤",
        accent = NoorCoral,
        accentDark = NoorCoralDark,
        softBg = NoorSoftPeach
    ),
    MATH(
        id = "math",
        titleAr = "الرياضيات",
        titleEn = "Math World",
        subtitleAr = "العد والجمع الممتع",
        subtitleEn = "Fun counting & math",
        emoji = "🔢",
        accent = NoorOcean,
        accentDark = NoorOceanDark,
        softBg = NoorSoftSky
    ),
    VALUES(
        id = "values",
        titleAr = "القيم والأخلاق",
        titleEn = "Values & Kindness",
        subtitleAr = "مواقف طيبة كل يوم",
        subtitleEn = "Everyday good choices",
        emoji = "💚",
        accent = NoorMeadow,
        accentDark = NoorMeadowDark,
        softBg = NoorSoftMint
    ),
    SCIENCE(
        id = "science",
        titleAr = "العلوم",
        titleEn = "Science Lab",
        subtitleAr = "اكتشف أسرار الكون",
        subtitleEn = "Explore how things work",
        emoji = "🚀",
        accent = NoorLavender,
        accentDark = NoorLavenderDark,
        softBg = NoorSoftLavender
    ),
    NATURE(
        id = "nature",
        titleAr = "الطبيعة",
        titleEn = "Nature Explorer",
        subtitleAr = "حيوانات ونباتات العالم",
        subtitleEn = "Animals & habitats",
        emoji = "🌿",
        accent = NoorTeal,
        accentDark = NoorTealDark,
        softBg = NoorSoftMint
    )
}

data class LetterCard(
    val id: String,
    val symbol: String,
    val nameAr: String,
    val nameEn: String,
    val wordAr: String,
    val wordEn: String,
    val emoji: String,
    val isArabicScript: Boolean
)

data class MathQuestion(
    val id: String,
    val promptAr: String,
    val promptEn: String,
    val leftEmoji: String,
    val leftCount: Int,
    val rightCount: Int,
    val operator: String,
    val answer: Int,
    val options: List<Int>
)

data class ValueScenario(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val emoji: String,
    val situationAr: String,
    val situationEn: String,
    val goodChoiceAr: String,
    val goodChoiceEn: String,
    val otherChoiceAr: String,
    val otherChoiceEn: String,
    val praiseAr: String,
    val praiseEn: String,
    val goodChoiceFirst: Boolean = true
)

data class DiscoveryCard(
    val id: String,
    val subject: SubjectId,
    val emoji: String,
    val titleAr: String,
    val titleEn: String,
    val factAr: String,
    val factEn: String,
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int
)

data class StoryPage(
    val textAr: String,
    val textEn: String,
    val emojiOverlay: String,
    val tintColor: Color,
    val sceneKey: String = "home",
    val magicWordAr: String = "",
    val magicWordEn: String = "",
    val emotionHint: String = "warm, joyful, expressive children's storyteller",
    val parentPromptAr: String = "",
    val parentPromptEn: String = ""
)

data class StoryChoice(
    val afterPageIndex: Int,
    val questionAr: String,
    val questionEn: String,
    val goodOptionAr: String,
    val goodOptionEn: String,
    val hastyOptionAr: String,
    val hastyOptionEn: String,
    val goodFeedbackAr: String,
    val goodFeedbackEn: String,
    val hastyHintAr: String,
    val hastyHintEn: String
)

data class StoryQuizItem(
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctOptionIndex: Int
)

data class StoryBook(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val durationMin: Int,
    val categoryAr: String,
    val categoryEn: String,
    @DrawableRes val coverRes: Int,
    val accent: Color,
    val pages: List<StoryPage>,
    val quizQuestionAr: String,
    val quizQuestionEn: String,
    val quizOptionsAr: List<String>,
    val quizOptionsEn: List<String>,
    val correctOptionIndex: Int,
    val choice: StoryChoice? = null,
    val extraQuiz: StoryQuizItem? = null
)

enum class GameType(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val emoji: String,
    val accent: Color,
    val accentDark: Color
) {
    MEMORY(
        id = "memory",
        titleAr = "لعبة الذاكرة",
        titleEn = "Memory Match",
        descAr = "اعثر على البطاقات المتشابهة",
        descEn = "Flip & match animal pairs",
        emoji = "🃏",
        accent = NoorLavender,
        accentDark = NoorLavenderDark
    ),
    OBSERVATION(
        id = "observation",
        titleAr = "الملاحظة السريعة",
        titleEn = "Spot the Odd One",
        descAr = "ابحث عن الشكل المختلف",
        descEn = "Find the one that differs",
        emoji = "🔍",
        accent = NoorTeal,
        accentDark = NoorTealDark
    ),
    PUZZLE(
        id = "puzzle",
        titleAr = "الألغاز والأنماط",
        titleEn = "Pattern Puzzle",
        descAr = "أكمل النمط بذكاء",
        descEn = "Complete the smart pattern",
        emoji = "🧩",
        accent = NoorCoral,
        accentDark = NoorCoralDark
    ),
    SNAKE(
        id = "snake",
        titleAr = "ثعبان الحروف",
        titleEn = "Letter Snake",
        descAr = "حرّك الثعبان ليأكل حروف الكلمة بالترتيب!",
        descEn = "Steer the snake to eat letters in order!",
        emoji = "🐍",
        accent = NoorMeadow,
        accentDark = NoorMeadowDark
    )
}

data class OddOneRound(
    val gridEmojis: List<String>,
    val oddIndex: Int,
    val hintAr: String,
    val hintEn: String
)

data class PatternRound(
    val sequence: List<String>,
    val options: List<String>,
    val answer: String,
    val tipAr: String,
    val tipEn: String
)

enum class AppTab(
    val route: String,
    val labelAr: String,
    val labelEn: String
) {
    TODAY("today", "رحلتي اليوم", "My Day"),
    WORLD("world", "عالمي", "My World")
}
