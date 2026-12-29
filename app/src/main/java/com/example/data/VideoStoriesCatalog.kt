package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class VideoStoryCategory(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val accent: Color
) {
    ALL("all", "الكل", "All", NoorTeal),
    MORALS("morals", "الأخلاق والصدق", "Honesty & Morals", NoorCoral),
    PARENTS("parents", "بر الوالدين", "Parents & Family", NoorRose),
    ANIMALS("animals", "الحيوانات والذكاء", "Animals & Wit", NoorMeadow),
    HABITS("habits", "النظافة والعلوم", "Habits & Science", NoorOcean),
    PROPHETS("prophets", "قصص الأنبياء", "Prophets", NoorGoldDark)
}

data class VideoQuizQuestion(
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    /** 1 = tiny (3-4), 2 = junior/explorer (5-8), 3 = champion (9-12) */
    val minTierLevel: Int = 1
)

data class VideoStoryItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val channelName: String,
    val category: VideoStoryCategory,
    /** Strictly real 11-character YouTube video IDs discovered via search. Null uses a safe YouTube search launcher. */
    val youtubeVideoId: String?,
    val youtubeSearchQuery: String,
    val durationLabelAr: String,
    val durationLabelEn: String = "Cartoon Video",
    val sceneKey: String,
    val summaryAr: String,
    val summaryEn: String,
    val lessonAr: String,
    val lessonEn: String,
    val accent: Color,
    val quizzes: List<VideoQuizQuestion>
) {
    val hasDirectVideoId: Boolean
        get() = youtubeVideoId != null && Regex("^[A-Za-z0-9_-]{11}$").matches(youtubeVideoId)

    val thumbnailUrl: String?
        get() = if (hasDirectVideoId) "https://img.youtube.com/vi/$youtubeVideoId/hqdefault.jpg" else null

    val watchUrl: String
        get() = if (hasDirectVideoId) {
            "https://www.youtube.com/watch?v=$youtubeVideoId"
        } else {
            val encoded = java.net.URLEncoder.encode(youtubeSearchQuery, "UTF-8")
            "https://www.youtube.com/results?search_query=$encoded"
        }

    fun embedHtml(): String? {
        if (!hasDirectVideoId) return null
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
              <style>
                html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #0f172a; overflow: hidden; }
                iframe { position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: 0; }
              </style>
            </head>
            <body>
              <iframe
                src="https://www.youtube-nocookie.com/embed/$youtubeVideoId?rel=0&modestbranding=1&playsinline=1&fs=1"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                allowfullscreen>
              </iframe>
            </body>
            </html>
        """.trimIndent()
    }

    /** Returns story-specific comprehension questions matched to the child's exact age. */
    fun quizzesForAge(age: Int): List<VideoQuizQuestion> = when {
        age <= 4 -> listOf(
            quizzes.first().let { q ->
                // Gentle 2-choice question for toddlers (3-4 yrs)
                if (q.optionsAr.size > 2) {
                    val wrongIdx = if (q.correctIndex == 0) 1 else 0
                    val keepCorrectFirst = (id.hashCode() and 1) == 0
                    val arOpts = if (keepCorrectFirst) listOf(q.optionsAr[q.correctIndex], q.optionsAr[wrongIdx])
                    else listOf(q.optionsAr[wrongIdx], q.optionsAr[q.correctIndex])
                    val enOpts = if (keepCorrectFirst) listOf(q.optionsEn[q.correctIndex], q.optionsEn[wrongIdx])
                    else listOf(q.optionsEn[wrongIdx], q.optionsEn[q.correctIndex])
                    q.copy(
                        optionsAr = arOpts,
                        optionsEn = enOpts,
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
 * 30 diverse, authentic educational & moral Arabic kids' video stories
 * curated from well-known Arabic kids channels (Zad Al-Huruf, Hekayat Bel Araby,
 * Kids Planet Arabic, Arabian Fairy Tales, etc.) with real story summaries
 * and story-specific comprehension quizzes.
 */
object VideoStoriesCatalog {

    val moralAndKidsStories30: List<VideoStoryItem> = listOf(
        VideoStoryItem(
            id = "vs_coconut_honesty",
            titleAr = "قصة جوز الهند (الصدق والأمانة)",
            titleEn = "The Coconut Story (Honesty)",
            channelName = "قصص أطفال عربية",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = "_pUHXRn-5rY",
            youtubeSearchQuery = "قصة جوز الهند الصدق والأمانة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "oasis",
            summaryAr = "وجد طفل أمين ثمرة جوز الهند أو مالاَ ليس ملكه، فتردّد قليلاً ثم تذكّر أن الله يراه دائماً، فأعادها لصاحبها بصدق وأمانة ففرح به الجميع وكافأه على أمانته.",
            summaryEn = "An honest boy found something that did not belong to him. Remembering that Allah always sees us, he returned it truthfully to its owner and earned everyone's trust.",
            lessonAr = "الصدق والأمانة سبب البركة ومحبة الله والناس.",
            lessonEn = "Honesty brings trust and Allah's blessings.",
            accent = NoorCoral,
            quizzes = listOf(
                VideoQuizQuestion("ماذا فعل البطل بما وجده؟", "What did the hero do with what he found?", listOf("أعاده لصاحبه بأمانة", "أخفاه لنفسه", "رماه في الطريق"), listOf("Returned it honestly", "Hid it for himself", "Threw it away"), 0, 1),
                VideoQuizQuestion("لماذا رفض أن يأخذ ما ليس له؟", "Why did he refuse to keep it?", listOf("لأن الله يراه دائماً", "لأنه لا يحب الفاكهة", "لأنه كان نائماً"), listOf("Allah always sees us", "He didn't like it", "He was asleep"), 0, 2),
                VideoQuizQuestion("ما القيمة الأساسية التي نتعلمها من قصة جوز الهند؟", "What core value does this story teach?", listOf("الغرور والتكبر", "الأمانة ومراقبة الله", "الكسل والتأجيل"), listOf("Pride", "Trustworthiness & integrity", "Laziness"), 1, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_hare_tortoise",
            titleAr = "سباق الأرنب والسلحفاة",
            titleEn = "The Hare and the Tortoise",
            channelName = "زاد الحروف / Arabian Fairy Tales",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الأرنب والسلحفاة كرتون للأطفال عربي",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "olive",
            summaryAr = "سخر الأرنب السريع من بطء السلحفاة وتحدّاها في سباق. اغترّ الأرنب بسرعته فنام تحت الشجرة، بينما استمرت السلحفاة تمشي بثبات وصبر حتى عبرت خط النهاية وفازت!",
            summaryEn = "A speedy hare mocked a slow tortoise and challenged her to a race. Proud of his speed, the hare fell asleep, while the steady tortoise kept walking and won!",
            lessonAr = "الصبر والمثابرة والتواضع أفضل من الغرور والاستعجال.",
            lessonEn = "Patience and steady effort beat pride.",
            accent = NoorMeadow,
            quizzes = listOf(
                VideoQuizQuestion("من فاز في السباق في النهاية؟", "Who won the race in the end?", listOf("السلحفاة الصبورة", "الأرنب المغرور", "الثعلب"), listOf("The patient tortoise", "The proud hare", "The fox"), 0, 1),
                VideoQuizQuestion("لماذا خسر الأرنب السباق؟", "Why did the hare lose?", listOf("لأنه اغترّ ونام في الطريق", "لأنه ساعد أصدقائه", "لأن السباق أُلغي"), listOf("He got proud and slept", "He helped friends", "Race was canceled"), 0, 2),
                VideoQuizQuestion("ما المعنى الأعمق لقصة السلحفاة؟", "What deeper lesson does the tortoise show?", listOf("السرعة وحدها تكفي", "الاستمرار بهدوء يوصل للهدف", "لا نحاول أبداً"), listOf("Speed alone wins", "Steady persistence reaches the goal", "Never try"), 1, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_clever_crow",
            titleAr = "الغراب الذكي والجرة",
            titleEn = "The Clever Crow and the Pitcher",
            channelName = "حكايات بالعربي",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الغراب الذكي والجرة للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "oasis",
            summaryAr = "عطش الغراب في يوم حار ووجد جرة فيها ماء قليل جداً لا يصل إليه منقاره. لم يستسلم! فكّر بذكاء وبدأ يضع الحصى الصغيرة واحدةً تلو الأخرى حتى ارتفع الماء وشرب وقال الحمد لله.",
            summaryEn = "A thirsty crow found a pitcher with very little water. Instead of giving up, he dropped small pebbles one by one until the water rose high enough to drink!",
            lessonAr = "التفكير الهادئ وحل المشكلات خطوة بخطوة يصنع المعجزات.",
            lessonEn = "Calm problem-solving step by step finds a way.",
            accent = NoorOcean,
            quizzes = listOf(
                VideoQuizQuestion("ماذا وضع الغراب داخل الجرة؟", "What did the crow drop into the pitcher?", listOf("الحصى الصغيرة", "الألعاب", "أوراق الشجر"), listOf("Small pebbles", "Toys", "Leaves"), 0, 1),
                VideoQuizQuestion("ماذا حدث للماء عندما وضع الحصى؟", "What happened to the water?", listOf("ارتفع الماء لأعلى", "اختفى الماء", "تجمّد الماء"), listOf("The water rose up", "It disappeared", "It froze"), 0, 2),
                VideoQuizQuestion("لو كنت مكان الغراب، ما الصفة التي ساعدته؟", "What character strength helped the crow?", listOf("الاستسلام السريع", "التفكير المنطقي والصبر", "الغضب والصراخ"), listOf("Giving up", "Logical thinking & patience", "Shouting"), 1, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_fox_crow",
            titleAr = "الثعلب الماكر والغراب",
            titleEn = "The Fox and the Crow",
            channelName = "Kids Planet عربي",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الثعلب والغراب للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "lantern",
            summaryAr = "وقف الغراب على الشجرة وفي منقاره قطعة جبن. مدحه الثعلب الماكر كلاماً مبالغاً وطلب منه أن يغني، فلما فتح الغراب منقاره ليغني سقطت الجبنة فأخذها الثعلب. فتعلّم الغراب أن ينتبه للمديح الكاذب.",
            summaryEn = "A fox flattered a crow holding cheese so it would sing. The proud crow opened its beak, dropped the cheese, and learned not to fall for fake flattery.",
            lessonAr = "ننتبه ولا نغترّ بالكلام المعسول أو المديح المزيّف.",
            lessonEn = "Stay wise and don't be fooled by fake flattery.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا كان في منقار الغراب؟", "What was in the crow's beak?", listOf("قطعة جبن", "تفاحة", "زهرة"), listOf("A piece of cheese", "An apple", "A flower"), 0, 1),
                VideoQuizQuestion("كيف خدع الثعلب الغراب؟", "How did the fox trick the crow?", listOf("مدحه وطلب منه الغناء", "أعطاه هدية", "ساعده في الطيران"), listOf("Flattered him to sing", "Gave him a gift", "Helped him fly"), 0, 2),
                VideoQuizQuestion("ما الدرس التربوي المهم من القصة؟", "What is the key moral lesson?", listOf("نغترّ بكل من يمدحنا", "نستخدم عقلنا أمام المديح الكاذب", "نأخذ طعام غيرنا"), listOf("Believe all praise", "Think carefully about false praise", "Take others' food"), 1, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_lion_mouse",
            titleAr = "الأسد والفأر الصغير",
            titleEn = "The Lion and the Little Mouse",
            channelName = "Arabian Fairy Tales",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الأسد والفأر للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "olive",
            summaryAr = "أمسك الأسد القوي بفأر صغير فأطلقه الفأر راجياً أن يعفو عنه. ضحك الأسد عندما قال الفأر إنه قد يساعده يوماً ما. وبعد أيام وقع الأسد في شبكة صياد فجاء الفأر وقرض الحبال بأسنانه وأنقذ الأسد!",
            summaryEn = "A mighty lion spared a tiny mouse who promised to repay the kindness. Days later, when the lion was trapped in a net, the little mouse chewed the ropes free!",
            lessonAr = "الرحمة تصنع الأصدقاء، ولا نقلّل أبداً من شأن الصغير.",
            lessonEn = "No act of kindness is ever too small.",
            accent = NoorCoralDark,
            quizzes = listOf(
                VideoQuizQuestion("كيف أنقذ الفأر الأسد؟", "How did the mouse save the lion?", listOf("قرض حبال الشبكة بأسنانه", "ضرب الصياد", "جلب الماء"), listOf("Chewed through the net", "Hit the hunter", "Brought water"), 0, 1),
                VideoQuizQuestion("لماذا عاد الفأر ليساعد الأسد؟", "Why did the mouse return to help?", listOf("لأن الأسد عفا عنه ورحمه", "لأنه أراد الطعام", "لأنه ضلّ طريقه"), listOf("Because the lion showed mercy", "He wanted food", "He was lost"), 0, 2),
                VideoQuizQuestion("ما القيمة التي تعلمناها من الأسد والفأر؟", "What value does the story teach?", listOf("القوي لا يحتاج لأحد", "رد المعروف وعدم الاستهانة بالصغار", "التباهي بالقوة"), listOf("Strong need nobody", "Repay kindness & respect everyone", "Boast of strength"), 1, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_honest_seed",
            titleAr = "البذرة الصادقة والأمانة",
            titleEn = "The Honest Seed",
            channelName = "قصص أخلاقية عربية",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة البذرة الصادقة الأمانة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "olive",
            summaryAr = "أعطى الحاكم الحكيم كل طفل بذرة ليزرعها، وجاء الجميع بأزهار ضخمة إلا طفلاً واحداً جاء بأصيص فارغ وبكى لأنه لم ينبت رغم اعتنائه به. أعلن الحاكم فوزه لأنه كان الوحيد الصادق؛ فقد كانت البذور مسلوقة لا تنبت!",
            summaryEn = "A wise ruler gave every child a boiled seed to plant. Everyone brought blooming flowers except one honest boy with an empty pot—who won because he didn't cheat!",
            lessonAr = "الصدق والشجاعة في قول الحقيقة أجمل من النجاح بالغش.",
            lessonEn = "Honesty always matters more than cheating to win.",
            accent = NoorMeadowDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا أحضر الطفل الصادق للحاكم؟", "What did the honest boy bring?", listOf("أصيصاً فارغاً لأنه لم ينبت", "وردة كبيرة مشتراة", "صندوق ذهب"), listOf("His empty pot", "A bought flower", "A gold box"), 0, 1),
                VideoQuizQuestion("لماذا لم تنبت البذرة الأصلية؟", "Why didn't the real seed grow?", listOf("لأنها كانت مسلوقة للاختبار", "لأنه لم يسقها", "لأنه رماها"), listOf("It was boiled as a test", "He didn't water it", "He threw it away"), 0, 2),
                VideoQuizQuestion("ما الفرق بين الطفل الصادق والبقية؟", "How was the honest boy different?", listOf("لم يغشّ واختار الحقيقة رغم خوفه", "كان يمتلك مالاً أكثر", "أخذ بذرة جاره"), listOf("Chose truth over cheating", "Had more money", "Took another's seed"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_boy_cried_wolf",
            titleAr = "الراعي الصغير وخطر الكذب",
            titleEn = "The Boy Who Cried Wolf",
            channelName = "قصص وحكايات",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الراعي الكذاب للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "lantern",
            summaryAr = "مزح راعٍ صغير بالكذب وصرخ: «ذئب! ذئب!» فركض أهل القرية لمساعدته وضحك منهم. كرر الكذبة مرتين، فلما جاء ذئب حقيقي لم يصدّقه أحد! وتعلّم أن الكذب يُفقد الإنسان ثقة الناس.",
            summaryEn = "A shepherd boy falsely cried wolf twice as a joke. When a real wolf appeared, nobody believed him—teaching that lying breaks trust.",
            lessonAr = "الصدق يبني الثقة، والكذب يُضيعها حتى لو كان مزاحاً.",
            lessonEn = "Truth builds trust; lying breaks it even as a joke.",
            accent = NoorCoral,
            quizzes = listOf(
                VideoQuizQuestion("لماذا لم يأتِ الناس في المرة الثالثة؟", "Why didn't villagers come the third time?", listOf("لأنهم لم يصدّقوه بسبب كذبه", "لأنهم كانوا في سفر", "لأن الليل حلّ"), listOf("They stopped believing his lies", "They traveled", "It was night"), 0, 1),
                VideoQuizQuestion("ماذا تعلّم الراعي من خطئه؟", "What did the shepherd learn?", listOf("لا يكذب أبداً حتى للمزاح", "يصرخ أعلى", "يترك الغنم"), listOf("Never lie even for fun", "Shout louder", "Leave the sheep"), 0, 2),
                VideoQuizQuestion("ما علاقة الصدق بثقة الناس بنا؟", "How does honesty connect to trust?", listOf("الصدق يحمي الثقة دائماً", "المزاح بالكذب يزيد الثقة", "لا فرق بينهما"), listOf("Honesty protects trust", "Fake jokes build trust", "No difference"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_help_mom",
            titleAr = "أساعد أمي في البيت",
            titleEn = "Helping Mom at Home",
            channelName = "زاد الحروف / مغامرات فوفو وآدم",
            category = VideoStoryCategory.PARENTS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة أساعد أمي بر الوالدين للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "home",
            summaryAr = "لاحظ طفل أن أمه متعبة من ترتيب المنزل وإعداد الطعام. فبادر مبتسماً لجمع ألعابه ومساعدتها في ترتيب السفرة وقال بسم الله قبل الطعام وحضنها بحب ففرحت الأم ودعت له.",
            summaryEn = "A child noticed Mom was tired from housework, so he happily tidied his toys, helped set the table, said Bismillah, and hugged her warmly.",
            lessonAr = "بر الوالدين وطاعة الأم يدخلان السرور على البيت ويجلبان رضا الله.",
            lessonEn = "Helping and obeying parents fills the home with love and barakah.",
            accent = NoorRose,
            quizzes = listOf(
                VideoQuizQuestion("كيف ساعد الطفل أمه؟", "How did the child help Mom?", listOf("رتب ألعابه وساعد في السفرة", "ترك الألعاب على الأرض", "شاهَد التلفاز فقط"), listOf("Tidied toys & set the table", "Left toys on floor", "Watched TV only"), 0, 1),
                VideoQuizQuestion("ماذا نقول قبل أن نأكل؟", "What do we say before eating?", listOf("بسم الله", "مع السلامة", "تصبح على خير"), listOf("Bismillah", "Goodbye", "Good night"), 0, 2),
                VideoQuizQuestion("لماذا يُعدّ مساعدة الأم من أعظم الأعمال؟", "Why is helping Mom so valued in Islam?", listOf("لأنه من بر الوالدين ورضا الله", "للحصول على ألعاب فقط", "ليخاف الإخوة"), listOf("It is honoring parents & pleasing Allah", "Only for toys", "To boast"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_broken_vase",
            titleAr = "الإناء المكسور وشجاعة الصدق",
            titleEn = "The Broken Vase",
            channelName = "حكايات مدرسة النجوم",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الإناء المكسور الصدق للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "home",
            summaryAr = "بينما كان الأطفال يلعبون سقط الإناء وانكسر! خاف الجميع، فتشجّع البطل واعترف بخطئه واعتذر بصدق بدلاً من اتهام أخيه الصغير، فسامحته أمه وفرحت بشجاعته.",
            summaryEn = "When a vase broke during play, the hero bravely confessed and apologized instead of blaming his little sibling. His mom forgave him proudly!",
            lessonAr = "الاعتراف بالخطأ والاعتذار شجاعة يحبها الله والوالدان.",
            lessonEn = "Admitting a mistake and apologizing is true courage.",
            accent = NoorTeal,
            quizzes = listOf(
                VideoQuizQuestion("ماذا فعل البطل بعد انكسار الإناء؟", "What did the hero do after it broke?", listOf("اعترف بخطئه واعتذر", "اتهم أخاه الصغير", "هرب بعيداً"), listOf("Confessed and apologized", "Blamed his sibling", "Ran away"), 0, 1),
                VideoQuizQuestion("كيف تصرفت الأم عندما سمعت الحقيقة؟", "How did Mom react to the truth?", listOf("سامحته وفرحت بصدقه", "غضبت أكثر", "منعته من اللعب للأبد"), listOf("Forgave him proudly", "Got angrier", "Banned play forever"), 0, 2),
                VideoQuizQuestion("أيهما أصعب وأجمل: إخفاء الخطأ أم الاعتراف به؟", "Which shows real character?", listOf("الاعتراف بالخطأ وتحمّل المسؤولية", "الكذب وإلقاء اللوم", "الصمت والهروب"), listOf("Admitting & taking responsibility", "Blaming others", "Running away"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_salem_cat",
            titleAr = "سالم والقطة (الرفق بالحيوان)",
            titleEn = "Salem and the Kitten",
            channelName = "زاد الحروف / مغامرات سالم",
            category = VideoStoryCategory.PARENTS,
            youtubeVideoId = null,
            youtubeSearchQuery = "سالم والقطة زاد الحروف كرتون للأطفال",
            durationLabelAr = "فيديو كرتوني",
            durationLabelEn = "Cartoon Video",
            sceneKey = "masjid",
            summaryAr = "رأى سالم قطة صغيرة جائعة وخائفة تحت المطر، فاستأذن والديه وأعطاها حليباً وماءً ووضع لها مكاناً دافئاً وجافاً. تعلّم سالم أن الرحمة بالمخلوقات ترضي الله وتمنح القلب سعادة.",
            summaryEn = "Salem found a cold, hungry kitten in the rain. After asking his parents, he gave it warm shelter, water, and milk—learning mercy to all creatures.",
            lessonAr = "الرفق بالحيوان من أخلاق المسلم الرحيمة.",
            lessonEn = "Mercy toward animals brings Allah's mercy.",
            accent = NoorTealDark,
            quizzes = listOf(
                VideoQuizQuestion("كيف ساعد سالم القطة الصغيرة؟", "How did Salem help the kitten?", listOf("أعطاها طعاماً ومكاناً دافئاً", "طردها في المطر", "تجاهلها"), listOf("Fed and sheltered her", "Chased her away", "Ignored her"), 0, 1),
                VideoQuizQuestion("ماذا فعل سالم قبل أن يدخل القطة؟", "What did Salem do first?", listOf("استأذن والديه", "أخفاها عنهما", "ترك الباب مفتوحاً"), listOf("Asked his parents first", "Hid her", "Left door open"), 0, 2),
                VideoQuizQuestion("ماذا علمنا نبينا ﷺ عن الرحمة بالحيوان؟", "What does Islam teach about kindness to animals?", listOf("في كل كبد رطبة أجر", "لا نعتني بالحيوانات", "نخيفها"), listOf("Kindness to every living creature brings reward", "Ignore animals", "Scare them"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_salem_honesty",
            titleAr = "أمانة سالم في السوق",
            titleEn = "Salem's Honesty at the Market",
            channelName = "زاد الحكايا",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "أمانة سالم قصة أطفال بدون موسيقى كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "oasis",
            summaryAr = "أعطاه البائع نقوداً زائدة بالخطأ عند الشراء. مشى سالم ثم لاحظ الزيادة فعاد فوراً وأرجعها للبائع قائلاً: «هذه ليست لي». شكره البائع ودعا له بالبركة والرزق الطيب.",
            summaryEn = "When a shopkeeper gave extra change by mistake, Salem returned right away to give it back—earning the shopkeeper's heartfelt thanks and prayers.",
            lessonAr = "إعادة الحق لأصحابه حتى لو كان قليلاً دليل على الأمانة الحقيقية.",
            lessonEn = "Returning extra change shows real trustworthiness.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا فعل سالم بالنقود الزائدة؟", "What did Salem do with the extra change?", listOf("عاد وأرجعها للبائع", "اشترى بها حلوى", "أعطاها لصديقه"), listOf("Returned it to the shopkeeper", "Bought candy", "Kept it"), 0, 1),
                VideoQuizQuestion("هل كان البائع يعلم بالخطأ قبل أن يخبره سالم؟", "Did the shopkeeper notice before Salem told him?", listOf("لا، سالم أخبره بأمانته", "نعم كان يراقبه", "كان نائماً"), listOf("No, Salem spoke up honestly", "Yes, he watched", "He slept"), 0, 2),
                VideoQuizQuestion("كيف يشعر قلب الإنسان عندما يكون أميناً؟", "How does honesty make your heart feel?", listOf("بالراحة والفخر ورضا الله", "بالخوف الدائم", "بالملل"), listOf("Peaceful and proud before Allah", "Always afraid", "Bored"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_noor_red_pouch",
            titleAr = "نور والصُرّة الحمراء",
            titleEn = "Noor and the Red Pouch",
            channelName = "حكايات عربية تربوية",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة نور والصرة الحمراء الأمانة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "lantern",
            summaryAr = "وجدت نور صُرّة حمراء قرب الحديقة ولم تفتحها لتأخذ ما فيها، بل سلمتها لوالدها ليبحثا عن صاحبتها المسنة التي كانت تبكي حزناً عليها، ففرحت السيدة وعادت الابتسامة إليها.",
            summaryEn = "Noor found a red pouch in the park, handed it unopened to her father, and together they returned it to a worried elder who wept with joy.",
            lessonAr = "حفظ الأمانات وإرجاع المفقودات يسعد قلوب الناس.",
            lessonEn = "Safeguarding lost items brings joy to others.",
            accent = NoorRose,
            quizzes = listOf(
                VideoQuizQuestion("ماذا وجدت نور في الحديقة؟", "What did Noor find?", listOf("صُرّة حمراء مفقودة", "كرة جديدة", "كتاب رسم"), listOf("A lost red pouch", "A ball", "A sketchbook"), 0, 1),
                VideoQuizQuestion("بمن استعانت نور لإيجاد صاحبة الصُرّة؟", "Who helped Noor find the owner?", listOf("والدها", "أحد الغرباء", "أخذتها للمنزل"), listOf("Her father", "A stranger", "Nobody"), 0, 2),
                VideoQuizQuestion("ما أفضل تصرف إذا وجدنا شيئاً ضائعاً؟", "What's the right action when finding something lost?", listOf("إبلاغ الأهل للبحث عن صاحبه", "فتحه واستخدامه", "تركه يضيع أكثر"), listOf("Tell parents to return it", "Open and keep it", "Throw it"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_two_goats",
            titleAr = "العنزتان والتعاون على الجسر",
            titleEn = "Two Goats on the Narrow Bridge",
            channelName = "قصص قبل النوم للأطفال",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة العنزتان على الجسر التعاون للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "ark",
            summaryAr = "التقت عنزتان على جسر ضيق، فلم تتشاجرا ولم تتنطّحا! فكرت إحداهما بهدوء وجلست لتسمح للأخرى بالعبور فوقها بأمان ثم عبرت هي الأخرى بسلام.",
            summaryEn = "Two goats met on a narrow bridge. Instead of fighting, one knelt gently so the other could cross safely—and both made it across!",
            lessonAr = "التفاهم والتنازل اللطيف خير من العناد والشجار.",
            lessonEn = "Cooperation beats stubbornness.",
            accent = NoorOcean,
            quizzes = listOf(
                VideoQuizQuestion("كيف عبرت العنزتان الجسر الضيق؟", "How did the goats cross?", listOf("تعاونتا بهدوء وجلست إحداهما", "تشاجرتا وسقطتا", "بقيتا يومين"), listOf("Cooperated calmly", "Fought and fell", "Stayed stuck"), 0, 1),
                VideoQuizQuestion("ماذا يحدث لو أصرّت كل منهما على رأيها؟", "What happens with stubborn fighting?", listOf("يتأذى الجميع ويفقدان الطريق", "يعبران أسرع", "يطير الجسر"), listOf("Both get hurt", "They cross faster", "Bridge grows"), 0, 2),
                VideoQuizQuestion("ما البديل الأذكى للغضب مع الأصدقاء؟", "What's smarter than arguing?", listOf("الحوار والهدوء والتعاون", "الصراخ", "الخصام الدائم"), listOf("Calm talk & cooperation", "Shouting", "Leaving forever"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_ant_grasshopper",
            titleAr = "النملة النشيطة والصرصور الكسول",
            titleEn = "The Busy Ant and the Grasshopper",
            channelName = "قصص عالمية للأطفال",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة النملة والصرصور للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "olive",
            summaryAr = "عملت النملة بجد طوال الصيف لجمع الطعام للشتاء، بينما أمضى الصرصور وقته في الكسل واللعب فقط. وعندما جاء الشتاء البارد ساعدته النملة برحمة وعلّمته أهمية التنظيم والعمل المبكر.",
            summaryEn = "The ant worked hard all summer storing food while the grasshopper only played. In winter, the kind ant shared a meal and taught him to plan ahead.",
            lessonAr = "الجد والاجتهاد وتنظيم الوقت يحمياننا وقت الحاجة.",
            lessonEn = "Hard work and planning ahead prepare us for tomorrow.",
            accent = NoorMeadow,
            quizzes = listOf(
                VideoQuizQuestion("ماذا فعلت النملة في الصيف؟", "What did the ant do in summer?", listOf("جمعت الطعام بجد للشتاء", "نامت طوال اليوم", "لعبت فقط"), listOf("Stored food for winter", "Slept all day", "Only played"), 0, 1),
                VideoQuizQuestion("ماذا نتعلم من خطأ الصرصور؟", "What do we learn from the grasshopper?", listOf("ننظّم وقتنا بين الدراسة واللعب", "نترك الواجبات", "نكسل في الصيف"), listOf("Balance work and play", "Skip homework", "Stay lazy"), 0, 2),
                VideoQuizQuestion("كيف تصرفت النملة في النهاية؟", "How did the ant show good manners?", listOf("ساعدته برحمة ونصحته بلطف", "ضحكت عليه", "أغلقت الباب"), listOf("Helped kindly with advice", "Mocked him", "Slammed door"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_spoiled_bunny",
            titleAr = "الأرنب المدلّل والاعتماد على النفس",
            titleEn = "The Little Bunny Learns Responsibility",
            channelName = "زاد الحروف / حكايات بالعربي",
            category = VideoStoryCategory.PARENTS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الأرنب المدلل أرنوب للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "home",
            summaryAr = "كان أرنوب يترك ألعابه وملابسه لتجمعها أمه دائماً. حين مرضت أمه يوماً بسيطاً، أدرك كم تتعب من أجله، فبادر بترتيب غرفته وتقديم الجزر لها وشكرها بحب.",
            summaryEn = "Arnoub used to leave his mom to pick up everything. When she felt tired one day, he saw how hard she works and proudly tidied his room himself!",
            lessonAr = "الاعتماد على النفس وتقدير تعب الأم يجعلاننا أبطالاً كباراً.",
            lessonEn = "Independence and appreciating Mom help us grow strong.",
            accent = NoorRose,
            quizzes = listOf(
                VideoQuizQuestion("متى شعر أرنوب بتعب أمه؟", "When did Arnoub realize Mom's effort?", listOf("حين تعبت وحاول أن يرتب وحده", "عندما نام", "عندما لعب بالكرة"), listOf("When she felt tired", "While sleeping", "Playing ball"), 0, 1),
                VideoQuizQuestion("ماذا فعل أرنوب في غرفته؟", "What did Arnoub do in his room?", listOf("رتّبها بنفسه وساعد أمه", "بعثر الألعاب أكثر", "خرج يلعب"), listOf("Tidied it himself", "Made bigger mess", "Left"), 0, 2),
                VideoQuizQuestion("ما العادة اليومية التي تجعل أمك سعيدة؟", "What daily habit makes Mom happy?", listOf("ترتيب أغراضي دون أن تطلب", "انتظارها تفعل كل شيء", "نسيان الشكر"), listOf("Tidying without being asked", "Waiting for her", "Forgetting thanks"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_cave_key",
            titleAr = "مفتاح المغارة وكنز القناعة",
            titleEn = "The Cave Key & Contentment",
            channelName = "زاد الحكايا",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة مفتاح المغارة حيوانات الغابة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "lantern",
            summaryAr = "تسابق حيوانات الغابة لفتح مغارة الكنز، فطمع البعض وخسر المفتاح، بينما ساعد الصغير الأمين صديقه وقنع بما قسم الله له، فوجدوا أن الكنز الحقيقي هو الصداقة والأمانة.",
            summaryEn = "Forest animals searched for a cave key. Greed caused others to lose it, while the honest, content friend discovered that kindness and trust were the real treasure.",
            lessonAr = "القناعة كنز لا يفنى، والطمع يضيع الخير.",
            lessonEn = "Contentment is a lasting treasure.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("ما الكنز الحقيقي الذي وجدوه؟", "What was the real treasure?", listOf("الصداقة والأمانة والقناعة", "الطمع", "الشجار"), listOf("Friendship & contentment", "Greed", "Fighting"), 0, 1),
                VideoQuizQuestion("ماذا فعل الطمع ببعض الحيوانات؟", "What did greed cause?", listOf("أفقدهم التعاون والمفتاح", "جعلهم سعداء", "ساعد الجميع"), listOf("Made them lose cooperation", "Made them happy", "Helped all"), 0, 2),
                VideoQuizQuestion("ماذا نقول لنشكر الله على نعمه؟", "What do we say to thank Allah?", listOf("الحمد لله", "لا أعرف", "أريد أكثر فقط"), listOf("Alhamdulillah", "I don't know", "Want more only"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_salem_amber",
            titleAr = "سالم ورزق عنبر (القناعة والرضا)",
            titleEn = "Salem & Contentment",
            channelName = "زاد الحروف / مغامرات سالم",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "مغامرات سالم رزق عنبر للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "oasis",
            summaryAr = "تعلم سالم من جاره الحكيم أن كل إنسان له رزق يبارك الله فيه إذا رضي وعمل بإخلاص، وتوقف عن مقارنة ما يملكه بما عند الآخرين فعاش سعيداً راضياً.",
            summaryEn = "Salem learned to stop comparing himself to others, work sincerely, and thank Allah for his blessings—feeling true joy and peace.",
            lessonAr = "الرضا بما قسم الله يجلب السعادة للقلب.",
            lessonEn = "Being thankful for what we have brings peace.",
            accent = NoorTeal,
            quizzes = listOf(
                VideoQuizQuestion("ما الذي جعل سالم يشعر بالسعادة؟", "What brought Salem happiness?", listOf("القناعة وشكر الله", "مقارنة نفسه بالغير", "الغضب"), listOf("Contentment & gratitude", "Comparing", "Anger"), 0, 1),
                VideoQuizQuestion("ماذا نقول عندما نرى نعمة عند صديقنا؟", "What do we say seeing a friend's blessing?", listOf("ما شاء الله، بارك الله لك", "لماذا ليس عندي مثله", "لا يهمني"), listOf("MashaAllah, may Allah bless it", "Why not me?", "Don't care"), 0, 2),
                VideoQuizQuestion("ما الفرق بين الرضا والطمع؟", "Difference between gratitude and greed?", listOf("الرضا يشكر ويعمل والطمع يحزن", "هما نفس الشيء", "الطمع أفضل"), listOf("Gratitude thanks & works; greed envies", "Same thing", "Greed is better"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_clean_hands",
            titleAr = "لولو والنظافة الشخصية",
            titleEn = "Clean Hands Adventure",
            channelName = "حكايات النظافة للأطفال",
            category = VideoStoryCategory.HABITS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة النظافة الشخصية وغسل اليدين للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "ocean",
            summaryAr = "لم يحب لولو غسل يديه قبل الطعام، فشعر بألم في بطنه. شرح له الطبيب بلطف أن الجراثيم الصغيرة لا نراها ولكن الصابون والماء يبعدانها تماماً، فأصبح بطل النظافة!",
            summaryEn = "Lulu skipped washing his hands and got a tummy ache. The doctor explained how soap and water wash away tiny invisible germs—so Lulu became a hygiene hero!",
            lessonAr = "النظافة من الإيمان وتحمي جسمنا من الأمراض.",
            lessonEn = "Cleanliness keeps our bodies healthy and strong.",
            accent = NoorOcean,
            quizzes = listOf(
                VideoQuizQuestion("متى نغسل أيدينا بالماء والصابون؟", "When should we wash our hands?", listOf("قبل الأكل وبعد اللعب", "مرة في الشهر", "لا نغسلها"), listOf("Before eating & after play", "Once a month", "Never"), 0, 1),
                VideoQuizQuestion("ماذا يبعد الماء والصابون؟", "What do soap and water remove?", listOf("الجراثيم الدقيقة", "الضحك", "القوة"), listOf("Invisible germs", "Laughter", "Strength"), 0, 2),
                VideoQuizQuestion("لماذا لا نرى الجراثيم بعيننا؟", "Why can't we see germs?", listOf("لأنها صغيرة جداً جداً", "لأنها شفافة تماماً كالهواء", "لأنها بعيدة في السماء"), listOf("They are microscopic", "They are in space", "They don't exist"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_water_drop",
            titleAr = "رحلة قطرة الماء وترشيد النعمة",
            titleEn = "Journey of a Water Drop",
            channelName = "قصص علمية للأطفال",
            category = VideoStoryCategory.HABITS,
            youtubeVideoId = null,
            youtubeSearchQuery = "رحلة قطرة الماء دورة الماء في الطبيعة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "ocean",
            summaryAr = "صعدت قطرة الماء ببخار الشمس إلى السماء فصارت سحابة بيضاء، ثم نزلت مطراً عذباً يسقي الأشجار والطيور. تعلّم الأطفال أن يحافظوا على الماء ويغلقوا الصنبور بعد الاستخدام.",
            summaryEn = "A water drop warmed by the sun rose to form a cloud and fell as gentle rain nourishing trees and birds—teaching kids never to waste water.",
            lessonAr = "الماء نعمة عظيمة من الله، نحافظ عليه ولا نسرف فيه.",
            lessonEn = "Water is a precious blessing we never waste.",
            accent = NoorOceanDark,
            quizzes = listOf(
                VideoQuizQuestion("من أين ينزل المطر؟", "Where does rain fall from?", listOf("من السحاب", "من الجدار", "من الصندوق"), listOf("From clouds", "From walls", "From boxes"), 0, 1),
                VideoQuizQuestion("ماذا نفعل بصنبور الماء بعد غسل اليدين؟", "What do we do with the tap after washing?", listOf("نغلقه جيداً", "نتركه مفتوحاً", "نلعب بالماء"), listOf("Turn it off tightly", "Leave it running", "Splash it"), 0, 2),
                VideoQuizQuestion("ماذا يحدث للماء حين تسخنه الشمس؟", "What happens when sun warms water?", listOf("يتبخر ويصعد سحاباً", "يتحول لرمل", "يختفي للأبد"), listOf("Evaporates into clouds", "Turns to sand", "Vanishes"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_busy_bee",
            titleAr = "النحلة النشيطة وسر العسل",
            titleEn = "The Busy Bee & Sweet Honey",
            channelName = "قصص الطبيعة والعلوم",
            category = VideoStoryCategory.HABITS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة النحلة النشيطة وصنع العسل للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "olive",
            summaryAr = "تزور النحلة النشيطة الأزهار لجمع الرحيق وتعمل مع صديقاتها بنظام عجيب داخل الخلية لتصنع عسلاً حلواً فيه شفاء للناس بإذن الله.",
            summaryEn = "The busy bee visits flowers for nectar and works in amazing teamwork inside the hive to make sweet, healing honey.",
            lessonAr = "التعاون والنظام من سنن الله في مخلوقاته.",
            lessonEn = "Teamwork and order create wonderful results.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا تصنع النحلة؟", "What does the bee make?", listOf("العسل اللذيذ", "الحليب", "الخبز"), listOf("Sweet honey", "Milk", "Bread"), 0, 1),
                VideoQuizQuestion("من أين تجمع النحلة الرحيق؟", "Where does the bee gather nectar?", listOf("من الأزهار", "من الحجارة", "من البحر"), listOf("From flowers", "From rocks", "From sea"), 0, 2),
                VideoQuizQuestion("ماذا نتعلم من خلية النحل؟", "What does the beehive teach us?", listOf("العمل الجماعي والنظام", "الفوضى", "الأنانية"), listOf("Teamwork & organization", "Chaos", "Selfishness"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_seven_lambs",
            titleAr = "الخراف السبعة والحذر الذكي",
            titleEn = "The Seven Little Lambs",
            channelName = "حكايات بالعربي",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الذئب والخراف السبعة للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "home",
            summaryAr = "أوصت الأم أبناءها الصغار ألا يفتحوا الباب لأي غريب حتى تعود. حين طرق الذئب الماكر تنكّر بصوته، ولكن الخراف استعانت بالذكاء وطاعة الأم حتى نجت كلها بسلام!",
            summaryEn = "Mother goat warned her kids never to open the door to strangers. Listening to Mom and staying alert kept them safe from a clever wolf.",
            lessonAr = "طاعة الوالدين والحذر من الغرباء يحميان سلامتنا.",
            lessonEn = "Listening to parents keeps us safe.",
            accent = NoorCoral,
            quizzes = listOf(
                VideoQuizQuestion("بماذا أوصت الأم صغارها قبل الخروج؟", "What did Mom tell them?", listOf("لا تفتحوا الباب للغرباء", "اخرجوا وحدكم", "العبوا بالنار"), listOf("Never open for strangers", "Go out alone", "Play with fire"), 0, 1),
                VideoQuizQuestion("من أنقذ الخراف بفضل الله؟", "Who helped save the lambs?", listOf("طاعة الأم والحذر والذكاء", "فتح الباب بسرعة", "النوم"), listOf("Obeying Mom & alertness", "Opening quickly", "Sleeping"), 0, 2),
                VideoQuizQuestion("ما التصرف الصحيح إذا طرق غريب باب البيت؟", "Right action if a stranger knocks?", listOf("ننادي والدينا ولا نفتح", "نفتح الباب فوراً", "نخبره بأننا وحدنا"), listOf("Call parents & don't open", "Open right away", "Tell we're alone"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_lion_tiger_turtle",
            titleAr = "الأسد والنمر والسلحفاة الحكيمة",
            titleEn = "Lion, Tiger & Wise Turtle",
            channelName = "زاد الحكايا",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الأسد والنمر زاد الحروف كرتون للأطفال",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "oasis",
            summaryAr = "خافت الحيوانات من خصام الأسد والنمر، لكن السلحفاة الحكيمة استخدمت عقلها وتحدثت بهدوء لتكشف سوء الفهم بينهما فعاد السلام إلى الغابة.",
            summaryEn = "A wise turtle calmly uncovered a misunderstanding between the lion and the tiger, bringing peace back to the entire forest.",
            lessonAr = "الحكمة والكلمة الطيبة تطفئ الخلافات وتنشر السلام.",
            lessonEn = "Wisdom and kind words bring peace.",
            accent = NoorMeadowDark,
            quizzes = listOf(
                VideoQuizQuestion("من أصلح بين الأسد والنمر؟", "Who made peace between lion and tiger?", listOf("السلحفاة الحكيمة", "البعوضة", "الغراب"), listOf("The wise turtle", "A mosquito", "The crow"), 0, 1),
                VideoQuizQuestion("كيف حلّت السلحفاة المشكلة؟", "How did she solve it?", listOf("بالتفكير الهادئ وكشف الحقيقة", "بالهروب", "بالصراخ"), listOf("Calmly uncovering truth", "Running away", "Shouting"), 0, 2),
                VideoQuizQuestion("ماذا نفعل قبل أن نغضب من صديقنا؟", "What should we do before getting angry?", listOf("نستمع ونتأكد من الحقيقة", "نضربه فوراً", "قاطعه فوراً"), listOf("Listen & check facts first", "Hit right away", "Ignore forever"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_smart_bunny_fox",
            titleAr = "الأرنب الذكي والثعلب المخادع",
            titleEn = "Smart Bunny & Trickster Fox",
            channelName = "قصص ذكاء وتفكير",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الأرنب الذكي والثعلب للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "olive",
            summaryAr = "حاول الثعلب خداع الأرنب، ففكّر الأرنب بهدوء ولم يتسرّع، واستطاع بطرح أسئلة ذكية أن يكشف الخدعة وينجو وأصدقاءه.",
            summaryEn = "When a sneaky fox tried a trick, the calm bunny asked smart questions, spotted the trap, and kept all his friends safe.",
            lessonAr = "الهدوء والتفكير قبل التصرف يحمياننا من الوقوع في الأخطاء.",
            lessonEn = "Pause, question, and think before you act.",
            accent = NoorLavender,
            quizzes = listOf(
                VideoQuizQuestion("كيف كشف الأرنب خدعة الثعلب؟", "How did bunny spot the trick?", listOf("فكر بهدوء وطرح أسئلة ذكية", "تسرّع ولم يفكر", "نام"), listOf("Thought calmly & asked questions", "Rushed", "Slept"), 0, 1),
                VideoQuizQuestion("هل السؤال والتفكير مفيد للأطفال؟", "Is asking smart questions good?", listOf("نعم يساعدنا نفهم الصح", "لا أبداً", "يضرنا"), listOf("Yes, helps us understand", "Never", "No"), 0, 2),
                VideoQuizQuestion("ما خطوة الأمان الأولى عند سماع عرض غريب؟", "First safety step on strange offers?", listOf("التوقف والتفكير وسؤال الأهل", "الموافقة فوراً", "إخفاؤه"), listOf("Pause, think & ask parents", "Say yes fast", "Hide it"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_kind_woman_dog",
            titleAr = "قصة سقي الكلب العطشان والرحمة",
            titleEn = "Mercy to the Thirsty Dog",
            channelName = "قصص إسلامية للأطفال",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الرجل الذي سقى الكلب فدخل الجنة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "oasis",
            summaryAr = "مقتبسة من الحديث الصحيح في البخاري ومسلم: بينما رجل يمشي اشتد عطشه فنزل بئراً فشرب، ثم رأى كلباً يلهث يأكل الثرى من العطش فنزل البئر وملأ خفّه وسقى الكلب فشكر الله له فغفر له.",
            summaryEn = "Based on the Sahih Hadith in Bukhari & Muslim: A thirsty traveler saw a panting dog, climbed back down the well, brought water in his shoe, and Allah forgave him for his mercy.",
            lessonAr = "في كل كبد رطبة أجر — الرحمة سبب مغفرة الله.",
            lessonEn = "Mercy to every living creature brings Allah's reward.",
            accent = NoorTeal,
            quizzes = listOf(
                VideoQuizQuestion("ماذا قدّم الرجل للكلب العطشان؟", "What did the man give the dog?", listOf("ماءً بارداً من البئر", "حجراً", "تركه"), listOf("Water from the well", "A stone", "Left him"), 0, 1),
                VideoQuizQuestion("بماذا جازاه الله على رحمته؟", "How did Allah reward him?", listOf("شكر الله له وغفر له", "لم يعطه شيئاً", "عاقبه"), listOf("Thanked & forgave him", "Nothing", "Punished"), 0, 2),
                VideoQuizQuestion("أين رُويت هذه القصة الصحيحة؟", "Where is this authentic Hadith recorded?", listOf("صحيح البخاري ومسلم", "حكاية خيالية فقط", "كتاب ألعاب"), listOf("Sahih al-Bukhari & Muslim", "Just fiction", "Toy book"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_tidy_room",
            titleAr = "حكاية الترتيب والنظام قبل النوم",
            titleEn = "Tidy Room Before Bedtime",
            channelName = "حكايات الأطفال",
            category = VideoStoryCategory.HABITS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة ترتيب الغرفة والنظام للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "moon",
            summaryAr = "لم يجد ياسين كتابه المفضل ولا قلمه وسط الفوضى. تعلّم أن يخصص مكاناً لكل شيء، فيرتّب ألعابه 5 دقائق قبل النوم ويقرأ أذكار النوم وهو سعيد.",
            summaryEn = "Yassin lost his favorite book in a messy room. He learned to put each item in its place for 5 minutes before bedtime—then sleep peacefully!",
            lessonAr = "النظام يوفر وقتنا ويجعل بيتنا جميلاً ومريحاً.",
            lessonEn = "Being organized saves time and keeps rooms calm.",
            accent = NoorLavenderDark,
            quizzes = listOf(
                VideoQuizQuestion("لماذا لم يجد ياسين كتابه؟", "Why couldn't Yassin find his book?", listOf("بسبب الفوضى في الغرفة", "لأن الكتاب طار", "لأنه في المدرسة"), listOf("Because of the mess", "It flew away", "At school"), 0, 1),
                VideoQuizQuestion("كم دقيقة احتاج ليرتّب قبل النوم؟", "How did he fix the habit?", listOf("٥ دقائق ترتيب يومياً قبل النوم", "مرة في السنة", "لا يرتب"), listOf("5 minutes tidying nightly", "Once a year", "Never"), 0, 2),
                VideoQuizQuestion("ماذا يريحنا قبل النوم أيضاً؟", "What brings peace before sleep?", listOf("قراءة أذكار النوم والنظام", "ترك الضوء والفوضى", "الغضب"), listOf("Bedtime adhkar & calm order", "Loud mess", "Anger"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_town_country_mouse",
            titleAr = "فأر القرية وفأر المدينة",
            titleEn = "Town Mouse & Country Mouse",
            channelName = "Arabian Fairy Tales",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة فأر المدينة وفأر القرية للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "home",
            summaryAr = "زار فأر القرية ابن عمه في المدينة ورأى الطعام الفاخر لكنه خاف من الضجيج والقطط، فأدرك أن الطعام البسيط في أمان وسلام أجمل من الطعام الفخم مع الخوف.",
            summaryEn = "Country mouse visited the grand city feast, realized fear and noise spoiled it, and chose a simple meal in peace and safety.",
            lessonAr = "الأمان وراحة البال أهم نعمة في الحياة.",
            lessonEn = "Peace and safety are greater than fancy things.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا فضّل فأر القرية في النهاية؟", "What did country mouse prefer?", listOf("الطعام البسيط مع الأمان", "الطعام مع الخوف", "البقاء جائعاً"), listOf("Simple food with safety", "Fancy food in fear", "Nothing"), 0, 1),
                VideoQuizQuestion("ما الشيء الذي أزعجه في المدينة؟", "What scared him in the city?", listOf("الضجيج ومطاردة القطط", "الهدوء", "النوم"), listOf("Noise & chasing cats", "Quiet", "Sleep"), 0, 2),
                VideoQuizQuestion("ما النعمة الكبرى التي نشكر الله عليها يومياً؟", "What daily blessing should we thank Allah for?", listOf("الأمن والعافية في بيوتنا", "الضجيج", "المقارنة"), listOf("Safety & health at home", "Noise", "Envy"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_bismillah_barakah",
            titleAr = "بركة «بسم الله» في يومنا",
            titleEn = "The Blessing of Bismillah",
            channelName = "قصص إسلامية هادفة",
            category = VideoStoryCategory.PARENTS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة بسم الله قبل الأكل للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "home",
            summaryAr = "بدأ أخ وأخت يومهما بذكر الله، فكانت أخته تقول بسم الله عند الأكل والشرب وارتداء الملابس وخرجت مطمئنة وموفقة، فتعلّم أخوها أن يذكر الله في كل بداية.",
            summaryEn = "A brother watched his sister say Bismillah before eating, dressing, and starting homework—learning how remembering Allah brings calm and blessing.",
            lessonAr = "نبدأ كل عمل مفيد بـ «بسم الله» وننهيه بـ «الحمد لله».",
            lessonEn = "Start with Bismillah and finish with Alhamdulillah.",
            accent = NoorTeal,
            quizzes = listOf(
                VideoQuizQuestion("ماذا نقول عند بداية الطعام والمذاكرة؟", "What do we say when starting?", listOf("بسم الله", "يا خسارة", "لا أريد"), listOf("Bismillah", "Oh no", "I won't"), 0, 1),
                VideoQuizQuestion("وماذا نقول عند الانتهاء؟", "And when we finish?", listOf("الحمد لله", "وداعاً", "كفى"), listOf("Alhamdulillah", "Bye", "Enough"), 0, 2),
                VideoQuizQuestion("بأي يد نأكل كما علّمنا النبي ﷺ؟", "Which hand did Prophet ﷺ teach us to eat with?", listOf("اليد اليمنى", "أي يد عشوائياً", "لا يهم"), listOf("The right hand", "Random", "Doesn't matter"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_little_elephant",
            titleAr = "الفيل الصغير وقيمة التعاون",
            titleEn = "Little Elephant's Teamwork",
            channelName = "قصص الغابة للأطفال",
            category = VideoStoryCategory.ANIMALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الفيل الصغير والتعاون للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "ark",
            summaryAr = "سقط جذع شجرة ثقيل أغلق طريق النبع عن الحيوانات. حاول كل حيوان وحده فلم يستطع، لكن حين تعاون الفيل والقرد والغزال معاً أزاحوه وشرب الجميع بفرح!",
            summaryEn = "A heavy log blocked the forest stream. Nobody could move it alone, but working together the elephant, monkey, and deer cleared it for everyone!",
            lessonAr = "يد الله مع الجماعة — بالتعاون ننجز الصعب.",
            lessonEn = "Together we can solve big challenges.",
            accent = NoorMeadow,
            quizzes = listOf(
                VideoQuizQuestion("كيف أزاحوا جذع الشجرة عن النبع؟", "How did they clear the log?", listOf("تعاونت الحيوانات معاً", "فعل ذلك حيوان واحد", "تركوه"), listOf("Worked together", "Alone", "Left it"), 0, 1),
                VideoQuizQuestion("لماذا فشلوا في المحاولة الأولى؟", "Why did they fail at first?", listOf("لأن كل واحد حاول وحده", "لأن النبع جف", "لأنهم ناموا"), listOf("Each tried alone", "Stream dried", "They slept"), 0, 2),
                VideoQuizQuestion("ماذا قال الله عن التعاون؟", "What does the Quran encourage?", listOf("التعاون على البر والتقوى", "التفرق", "الخصام"), listOf("Cooperating in goodness", "Dividing", "Fighting"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_courage_truth",
            titleAr = "الشجاعة في قول الحق",
            titleEn = "Courage to Speak Truth",
            channelName = "فواز ونورة / حكايات تربوية",
            category = VideoStoryCategory.MORALS,
            youtubeVideoId = null,
            youtubeSearchQuery = "فواز ونورة الصدق والشجاعة للأطفال كرتون",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "masjid",
            summaryAr = "شهد عمر ظلماً وقع على زميله الجديد في المدرسة. تردد خوفاً من السخرية ثم تذكّر أن الصادق شجاع فوقف بجانب زميله وأخبر المعلمة بالحق، فأُعجب الجميع بأخلاقه.",
            summaryEn = "Omar saw a new classmate treated unfairly. Gathering his courage, he stood up kindly and told the teacher the truth—earning everyone's respect.",
            lessonAr = "قول الحق ونصرة الصديق المظلوم شجاعة عظيمة.",
            lessonEn = "Standing up for truth takes real courage.",
            accent = NoorTealDark,
            quizzes = listOf(
                VideoQuizQuestion("كيف ساعد عمر زميله الجديد؟", "How did Omar help his classmate?", listOf("أخبر المعلمة بالحق بشجاعة", "سكت وضحك", "هرب"), listOf("Told teacher the truth bravely", "Stayed silent", "Ran"), 0, 1),
                VideoQuizQuestion("هل السكوت عن الظلم تصرف صحيح؟", "Is staying silent about unfairness right?", listOf("لا، نساعد بالحق واللطف", "نعم دائماً", "أمر مضحك"), listOf("No, speak up kindly", "Yes always", "Funny"), 0, 2),
                VideoQuizQuestion("ما صفة الصادق الشجاع؟", "What describes a brave truth-teller?", listOf("يحب العدل ويخاف الله وحده", "يخاف رأي الساخرين", "يكذب ليسلم"), listOf("Loves fairness & fears Allah", "Fears bullies", "Lies"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_gratitude_garden",
            titleAr = "حديقة الشكر والصبر",
            titleEn = "Garden of Patience & Gratitude",
            channelName = "حكايات بالعربي",
            category = VideoStoryCategory.HABITS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة الصبر والشكر للأطفال حديقة كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "olive",
            summaryAr = "زرع طفلان بذرتين، استعجل أحدهما فحفر الأرض كل يوم فماتت البذرة، بينما صبرت الأخرى وسقتها بانتظام وشكرَت الله، فأزهرت حديقتها بجمال عجيب!",
            summaryEn = "Two kids planted seeds. One impatiently dug his up every day, while the other watered patiently and thanked Allah—watching beautiful flowers bloom!",
            lessonAr = "النجاح يحتاج وقتاً وصبراً وشكراً لله.",
            lessonEn = "Growth takes time, patience, and gratitude.",
            accent = NoorMeadowDark,
            quizzes = listOf(
                VideoQuizQuestion("لماذا أزهرت حديقة البنت الصبورة؟", "Why did the patient garden bloom?", listOf("لأنها صبرت وسقتها بانتظام", "لأنها حفرتها يومياً", "تركتها بلا ماء"), listOf("Patient regular watering", "Dug it up", "No water"), 0, 1),
                VideoQuizQuestion("ما سبب فشل البذرة الأولى؟", "Why did the first seed fail?", listOf("الاستعجال وعدم الصبر", "الشمس", "كثرة الهواء"), listOf("Impatience", "Sunlight", "Fresh air"), 0, 2),
                VideoQuizQuestion("ماذا نتذكر عند تأخر نتيجة تعبنا؟", "What should we remember while waiting?", listOf("الله يبارك للصابرين", "نتوقف فوراً", "نيأس"), listOf("Allah blesses the patient", "Quit fast", "Give up"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vs_sharing_snacks",
            titleAr = "تقاسم الطعام وبركة المشاركة",
            titleEn = "The Joy of Sharing",
            channelName = "قصص أطفال إسلامية",
            category = VideoStoryCategory.PARENTS,
            youtubeVideoId = null,
            youtubeSearchQuery = "قصة المشاركة والكرم للأطفال كرتون عربي",
            durationLabelAr = "فيديو كرتوني",
            sceneKey = "oasis",
            summaryAr = "نسي صديق ليلى حقيبة طعامه في المدرسة، فشاركته نصف شطيرتها وتفاحتها بابتسامة طيبة، فبارك الله في الطعام وشبعا معاً وأصبحا أعز صديقين.",
            summaryEn = "When her classmate forgot lunch, Layla smiled and shared half of her sandwich and apple. Both felt full and happy, sparking a lasting friendship.",
            lessonAr = "المشاركة والكرم يضاعفان الفرح والمحبة.",
            lessonEn = "Sharing multiplies joy and friendship.",
            accent = NoorCoral,
            quizzes = listOf(
                VideoQuizQuestion("ماذا فعلت ليلى عندما نسي صديقها طعامه؟", "What did Layla do?", listOf("شاركته طعامها بابتسامة", "أكلت وحدها", "ضحكت عليه"), listOf("Shared happily", "Ate alone", "Teased him"), 0, 1),
                VideoQuizQuestion("هل قلّ الطعام أم بارك الله فيه؟", "What happens when we share generously?", listOf("يبارك الله فيه ويزيد الفرح", "يضيع", "نحزن"), listOf("Allah blesses it with joy", "Lost", "Sad"), 0, 2),
                VideoQuizQuestion("بماذا شبه النبي ﷺ كرم المؤمنين؟", "What does generous sharing reflect?", listOf("الإيثار ومحبة الخير للغير", "الأنانية", "الخوف"), listOf("Loving good for others", "Selfishness", "Fear"), 0, 3)
            )
        )
    )

    val allStories: List<VideoStoryItem> by lazy {
        moralAndKidsStories30 + ProphetVideoStories.allProphets22
    }

    fun findById(id: String): VideoStoryItem? = allStories.find { it.id == id }
}
