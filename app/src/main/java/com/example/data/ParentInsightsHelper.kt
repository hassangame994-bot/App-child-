package com.example.data

import com.example.data.local.ChildProfileEntity
import com.example.data.local.QuizMistakeEntity
import com.example.data.local.SpacedReviewItemEntity

data class WeakAreaSummary(
    val topicKey: String,
    val labelAr: String,
    val labelEn: String,
    val mistakeCount: Int,
    val tipAr: String,
    val tipEn: String
)

data class OfflineFamilyActivity(
    val dayNumber: Int,
    val titleAr: String,
    val titleEn: String,
    val instructionAr: String,
    val instructionEn: String,
    val durationMinutes: Int = 5
)

data class ParentInsightSnapshot(
    val weakAreas: List<WeakAreaSummary>,
    val dueReviewCount: Int,
    val masteredPercent: Int,
    val offlineActivity: OfflineFamilyActivity,
    val encouragementAr: String,
    val encouragementEn: String
)

/**
 * Pure analytics & family-activity engine powering the Parent Dashboard
 * (inspired by Khan Academy Kids mastery views and Lingokids offline bridges).
 */
object ParentInsightsHelper {

    private val offlineActivityBank: List<Pair<Pair<String, String>, Pair<String, String>>> = listOf(
        ("البحث عن الألوان في البيت" to "Home Color Treasure Hunt") to (
            "اطلب من طفلك إحضار ٣ أشياء بلون واحد وقل معاً «سبحان الله» عند كل اكتشاف." to
                "Ask your child to find 3 objects of one color and say SubhanAllah for each discovery."
            ),
        ("ابتسامة الصدقة" to "Smile Charity Challenge") to (
            "تدرّبوا على إلقاء السلام والابتسام لأفراد الأسرة اليوم وشاركوا شعوركم الجميل." to
                "Practice greeting everyone at home with Salam and a warm smile all day."
            ),
        ("حكاية كلمة اليوم" to "Tell Today's Word Story") to (
            "اطلب من طفلك تأليف جملة مضحكة أو قصة قصيرة تستخدم كلمة اليوم الجديدة." to
                "Invite your child to invent a short fun sentence using today's new word."
            ),
        ("سقي نبتة أو إطعام عصفور" to "Water a Plant Together") to (
            "شارك طفلك سقي نبتة صغيرة في المنزل وتذكّرا معاً أن الرحمة بكل كائن عبادة." to
                "Water a tiny home plant together and talk about kindness to all living things."
            ),
        ("رسام الحروف بالهواء" to "Air-Tracing Letter Game") to (
            "ارسم حرف اليوم بإصبعك في الهواء ودع طفلك يخمن الحرف وينطق صوته مرحاً." to
                "Trace today's letter in the air with your finger and let your child guess the sound."
            ),
        ("مائدة «بسم الله»" to "Bismillah Snack Moment") to (
            "تناولوا فاكهة مقطعة معاً وذكّروا بعضكم بقول «بسم الله» قبل الأكل و«الحمد لله» بعده." to
                "Share sliced fruit while saying Bismillah before and Alhamdulillah after eating."
            ),
        ("ركن الهدوء والتدبر" to "5-Minute Quiet Reflection") to (
            "اجلسوا عند النافذة ٥ دقائق لعدّ نعم الله في السماء أو الأشجار بصوت هادئ." to
                "Sit by a window for 5 calm minutes naming blessings seen in the sky or trees."
            ),
        ("صندوق الأمانة والنظام" to "Tidy Toy Mission") to (
            "حوّلوا ترتيب الألعاب إلى تحدٍّ مرح لمدة ٣ دقائق مع تصفيق حار عند الانتهاء." to
                "Turn tidying toys into a cheerful 3-minute team mission with a big cheer at the end."
            )
    )

    fun offlineActivityForDay(dayNumber: Int): OfflineFamilyActivity {
        val safeDay = dayNumber.coerceIn(1, 90)
        val template = offlineActivityBank[(safeDay - 1) % offlineActivityBank.size]
        val word = DailyWordCatalog90.pairForDay(safeDay).first
        return OfflineFamilyActivity(
            dayNumber = safeDay,
            titleAr = template.first.first,
            titleEn = template.first.second,
            instructionAr = "${template.second.first} (اربط النشاط بكلمة اليوم: «${word.wordAr}»)",
            instructionEn = "${template.second.second} (Tie in today's word: \"${word.wordEn}\")",
            durationMinutes = 5
        )
    }

    fun buildSnapshot(
        child: ChildProfileEntity?,
        recentMistakes: List<QuizMistakeEntity>,
        dueReviews: List<SpacedReviewItemEntity>
    ): ParentInsightSnapshot {
        val currentDay = (child?.currentDay ?: 1).coerceIn(1, 90)
        val childMistakes = if (child != null) recentMistakes.filter { it.childId == child.id } else recentMistakes
        val childDue = if (child != null) {
            dueReviews.filter { it.childId == child.id && it.reviewStage < 4 && it.nextDueDay <= currentDay }
        } else {
            dueReviews.filter { it.reviewStage < 4 && it.nextDueDay <= currentDay }
        }

        val groupedWeak = childMistakes
            .groupBy { it.category.ifBlank { "words" } }
            .entries
            .map { (cat, list) ->
                val (arName, enName) = when (cat.lowercase()) {
                    "words" -> "الكلمات والمفردات" to "Vocabulary Words"
                    "spelling" -> "الإملاء والحروف" to "Letters & Spelling"
                    "situations" -> "المواقف الحياتية" to "Life Situations"
                    "hadith" -> "الحديث والأخلاق" to "Hadith & Manners"
                    "ai" -> "التحدي الذكي" to "Smart Quiz"
                    else -> cat to cat
                }
                val samplePrompt = list.first().promptSummary.take(40)
                WeakAreaSummary(
                    topicKey = cat,
                    labelAr = arName,
                    labelEn = enName,
                    mistakeCount = list.size,
                    tipAr = if (samplePrompt.isNotBlank()) "مراجعة سريعة لمفهوم «$samplePrompt» لمدة دقيقتين ستثبّته تماماً." else "مراجعة سريعة لمدة دقيقتين تساعد على تثبيت $arName.",
                    tipEn = if (samplePrompt.isNotBlank()) "A quick 2-minute recap of \"$samplePrompt\" locks it in." else "A quick 2-minute review strengthens $enName."
                )
            }
            .sortedByDescending { it.mistakeCount }
            .take(4)

        val progressFactor = ((child?.lessonsCompleted ?: 0) + (child?.storiesCompleted ?: 0) + (child?.gamesPlayed ?: 0))
        val penalty = (groupedWeak.sumOf { it.mistakeCount } * 4).coerceAtMost(35)
        val mastered = when {
            progressFactor == 0 && groupedWeak.isEmpty() -> 0
            else -> (55 + (progressFactor * 5).coerceAtMost(45) - penalty).coerceIn(20, 100)
        }

        val encouragementAr = when {
            groupedWeak.isEmpty() && childDue.isEmpty() ->
                "ما شاء الله! أداء متوازن وممتاز — استمروا في رحلة الـ ٩٠ يوماً!"
            childDue.isNotEmpty() ->
                "يوجد ${childDue.size} كلمات جاهزة للمراجعة المتباعدة اليوم لتثبيت الحفظ."
            else ->
                "مراجعة سريعة لنقاط التعثر (${groupedWeak.first().labelAr}) سترفع ثقة الطفل سريعاً."
        }
        val encouragementEn = when {
            groupedWeak.isEmpty() && childDue.isEmpty() ->
                "MashaAllah! Balanced, steady progress — keep the 90-day journey joyful!"
            childDue.isNotEmpty() ->
                "${childDue.size} word(s) are ready for spaced review today to lock in memory."
            else ->
                "A gentle review of \"${groupedWeak.first().labelEn}\" will boost confidence quickly."
        }

        return ParentInsightSnapshot(
            weakAreas = groupedWeak,
            dueReviewCount = childDue.size,
            masteredPercent = mastered,
            offlineActivity = offlineActivityForDay(currentDay),
            encouragementAr = encouragementAr,
            encouragementEn = encouragementEn
        )
    }
}
