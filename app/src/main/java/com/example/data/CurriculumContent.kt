package com.example.data

import com.example.R
import com.example.model.*
import com.example.ui.theme.*

object CurriculumContent {

    val avatarOptions: List<Pair<String, Long>> = listOf(
        "🦁" to 0xFFFF6B4AL,
        "🐰" to 0xFF7C5CFCL,
        "🐼" to 0xFF14B8A6L,
        "🦊" to 0xFFFFB703L,
        "🦉" to 0xFF2E86DEL,
        "🦋" to 0xFFF43F5EL
    )

    val arabicLetters: List<LetterCard> = listOf(
        LetterCard("ar_alif", "أ", "ألف", "Alif", "أسد", "Lion", "🦁", true),
        LetterCard("ar_ba", "ب", "باء", "Baa", "بطة", "Duck", "🦆", true),
        LetterCard("ar_ta", "ت", "تاء", "Taa", "تفاحة", "Apple", "🍎", true),
        LetterCard("ar_tha", "ث", "ثاء", "Thaa", "ثعلب", "Fox", "🦊", true),
        LetterCard("ar_jim", "ج", "جيم", "Jim", "جمل", "Camel", "🐪", true),
        LetterCard("ar_ha", "ح", "حاء", "Haa", "حصان", "Horse", "🐴", true),
        LetterCard("ar_kha", "خ", "خاء", "Khaa", "خروف", "Sheep", "🐑", true),
        LetterCard("ar_dal", "د", "دال", "Dal", "دب", "Bear", "🐻", true),
        LetterCard("ar_ra", "ر", "راء", "Raa", "رمان", "Pomegranate", "🌺", true),
        LetterCard("ar_sin", "س", "سين", "Sin", "سمكة", "Fish", "🐟", true),
        LetterCard("ar_shin", "ش", "شين", "Shin", "شمس", "Sun", "☀️", true),
        LetterCard("ar_ain", "ع", "عين", "Ayn", "عصفور", "Bird", "🐦", true),
        LetterCard("ar_fa", "ف", "فاء", "Faa", "فراشة", "Butterfly", "🦋", true),
        LetterCard("ar_qaf", "ق", "قاف", "Qaf", "قمر", "Moon", "🌙", true),
        LetterCard("ar_lam", "ل", "لام", "Lam", "ليمون", "Lemon", "🍋", true),
        LetterCard("ar_mim", "م", "ميم", "Mim", "موز", "Banana", "🍌", true),
        LetterCard("ar_nun", "ن", "نون", "Nun", "نحلة", "Bee", "🐝", true),
        LetterCard("ar_waw", "و", "واو", "Waw", "وردة", "Flower", "🌸", true)
    )

    val englishLetters: List<LetterCard> = listOf(
        LetterCard("en_a", "A", "حرف A", "Letter A", "تفاحة", "Apple", "🍎", false),
        LetterCard("en_b", "B", "حرف B", "Letter B", "فراشة", "Butterfly", "🦋", false),
        LetterCard("en_c", "C", "حرف C", "Letter C", "قطة", "Cat", "🐱", false),
        LetterCard("en_d", "D", "حرف D", "Letter D", "بطة", "Duck", "🦆", false),
        LetterCard("en_e", "E", "حرف E", "Letter E", "فيل", "Elephant", "🐘", false),
        LetterCard("en_f", "F", "حرف F", "Letter F", "سمكة", "Fish", "🐟", false),
        LetterCard("en_g", "G", "حرف G", "Letter G", "زرافة", "Giraffe", "🦒", false),
        LetterCard("en_h", "H", "حرف H", "Letter H", "منزل", "House", "🏡", false),
        LetterCard("en_l", "L", "حرف L", "Letter L", "أسد", "Lion", "🦁", false),
        LetterCard("en_m", "M", "حرف M", "Letter M", "قمر", "Moon", "🌙", false),
        LetterCard("en_o", "O", "حرف O", "Letter O", "بومة", "Owl", "🦉", false),
        LetterCard("en_r", "R", "حرف R", "Letter R", "أرنب", "Rabbit", "🐰", false),
        LetterCard("en_s", "S", "حرف S", "Letter S", "نجمة", "Star", "⭐", false),
        LetterCard("en_t", "T", "حرف T", "Letter T", "شجرة", "Tree", "🌳", false),
        LetterCard("en_w", "W", "حرف W", "Letter W", "حوت", "Whale", "🐋", false)
    )

    val mathQuestions: List<MathQuestion> = listOf(
        MathQuestion("m1", "كم عدد التفاحات معاً؟", "How many apples in total?", "🍎", 2, 1, "+", 3, listOf(2, 3, 4, 5)),
        MathQuestion("m2", "اجمع النجوم الجميلة!", "Add the shining stars!", "⭐", 3, 2, "+", 5, listOf(4, 5, 6, 7)),
        MathQuestion("m3", "كم يصبح عدد الفراشات؟", "How many butterflies altogether?", "🦋", 2, 2, "+", 4, listOf(3, 4, 5, 6)),
        MathQuestion("m4", "لو أكلنا واحدة، كم تبقى؟", "If we eat one, how many left?", "🍓", 4, 1, "−", 3, listOf(2, 3, 4, 5)),
        MathQuestion("m5", "اجمع الأرانب في الحديقة!", "Count all the rabbits together!", "🐰", 4, 2, "+", 6, listOf(5, 6, 7, 8)),
        MathQuestion("m6", "كم بقي من الزهور؟", "How many flowers remain?", "🌸", 5, 2, "−", 3, listOf(2, 3, 4, 1)),
        MathQuestion("m7", "اجمع الأسماك في البحر!", "Add the swimming fish!", "🐟", 3, 4, "+", 7, listOf(6, 7, 8, 5)),
        MathQuestion("m8", "كم بالونة بقيت تطير؟", "How many balloons are left?", "🎈", 6, 2, "−", 4, listOf(3, 4, 5, 6))
    )

    val valueScenarios: List<ValueScenario> = listOf(
        ValueScenario(
            id = "v_share",
            titleAr = "المشاركة الجميلة",
            titleEn = "Kind Sharing",
            emoji = "🍎",
            situationAr = "صديقك نسي وجبته اليوم، ومعك تفاحتان. ماذا تفعل؟",
            situationEn = "Your friend forgot their snack today and you have two apples. What do you do?",
            goodChoiceAr = "أشارك صديقي تفاحة بابتسامة",
            goodChoiceEn = "Share an apple with a smile",
            otherChoiceAr = "أحتفظ بها كلها لنفسي",
            otherChoiceEn = "Keep both apples for myself",
            praiseAr = "أحسنت! المشاركة تملأ القلوب فرحاً ومحبة.",
            praiseEn = "Wonderful! Sharing fills everyone's heart with joy.",
            goodChoiceFirst = true
        ),
        ValueScenario(
            id = "v_honesty",
            titleAr = "الصدق أمانة",
            titleEn = "Telling the Truth",
            emoji = "🌟",
            situationAr = "أسقطت كوباً عن طريق الخطأ على الأرض. ماذا تقول لماما؟",
            situationEn = "You accidentally dropped a cup. What do you tell Mom?",
            goodChoiceAr = "أخبرها بالصدق وأعتذر بلطف",
            goodChoiceEn = "Tell the truth and say sorry kindly",
            otherChoiceAr = "أختبئ ولا أخبر أحداً",
            otherChoiceEn = "Hide and say nothing",
            praiseAr = "بطل صادق! الاعتراف بالخطأ شجاعة رائعة.",
            praiseEn = "Brave and honest! Telling the truth makes you shine.",
            goodChoiceFirst = false
        ),
        ValueScenario(
            id = "v_clean",
            titleAr = "حافظ على النظافة",
            titleEn = "Caring for Our World",
            emoji = "🌱",
            situationAr = "انتهيت من اللعب وترى ألعابك متناثرة في الغرفة.",
            situationEn = "You finished playing and toys are all over the floor.",
            goodChoiceAr = "أرتب ألعابي في مكانها بسرور",
            goodChoiceEn = "Tidy up my toys happily",
            otherChoiceAr = "أتركها في الأرض وأذهب",
            otherChoiceEn = "Leave them on the floor",
            praiseAr = "ممتاز! النظام والنظافة يجعلان بيتنا أجمل.",
            praiseEn = "Great job! Keeping things tidy makes home cozy.",
            goodChoiceFirst = true
        ),
        ValueScenario(
            id = "v_respect",
            titleAr = "احترام الكبير",
            titleEn = "Respect & Kind Words",
            emoji = "💐",
            situationAr = "جدك يروي لك قصة قديمة. كيف تتصرف؟",
            situationEn = "Grandpa is telling you a story. What should you do?",
            goodChoiceAr = "أستمع إليه باهتمام وأشكره",
            goodChoiceEn = "Listen carefully and say thank you",
            otherChoiceAr = "أقاطعه وأرفع صوتي",
            otherChoiceEn = "Interrupt and talk loudly",
            praiseAr = "رائع! الاستماع بلطف يُظهر محبتنا واحترامنا.",
            praiseEn = "Awesome! Listening politely shows love and respect.",
            goodChoiceFirst = true
        )
    )

    val scienceCards: List<DiscoveryCard> = listOf(
        DiscoveryCard(
            id = "sci_sun",
            subject = SubjectId.SCIENCE,
            emoji = "☀️",
            titleAr = "الشمس نجم قريب",
            titleEn = "The Sun Is a Star",
            factAr = "الشمس نجم ضخم يعطينا الضوء والدفء لتنمو النباتات وتعيش المخلوقات.",
            factEn = "The Sun is a giant star that gives us light and warmth so plants can grow.",
            questionAr = "ماذا تعطينا الشمس؟",
            questionEn = "What does the Sun give us?",
            optionsAr = listOf("الضوء والدفء", "الثلج البارد", "الظلام"),
            optionsEn = listOf("Light & warmth", "Snow & ice", "Darkness"),
            correctIndex = 0
        ),
        DiscoveryCard(
            id = "sci_water",
            subject = SubjectId.SCIENCE,
            emoji = "💧",
            titleAr = "رحلة قطرة الماء",
            titleEn = "The Water Cycle",
            factAr = "يسخن ماء البحر فيتبخر ويصنع الغيوم، ثم ينزل مطراً يروي الأرض.",
            factEn = "Warm seawater rises as vapor to form clouds, then falls back down as rain.",
            questionAr = "من أين ينزل المطر؟",
            questionEn = "Where does rain fall from?",
            optionsAr = listOf("من الغيوم", "من الرمال", "من الصخور"),
            optionsEn = listOf("From clouds", "From sand", "From rocks"),
            correctIndex = 0
        ),
        DiscoveryCard(
            id = "sci_senses",
            subject = SubjectId.SCIENCE,
            emoji = "👂",
            titleAr = "حواسنا الخمس",
            titleEn = "Our Five Senses",
            factAr = "نرى بالعينين، ونسمع بالأذنين، ونشم بالأنف، ونتذوق باللسان، ونلمس باليدين.",
            factEn = "We see with eyes, hear with ears, smell with our nose, taste with our tongue, and touch with hands.",
            questionAr = "بأي حاسة نسمع العصافير؟",
            questionEn = "Which part helps us hear birds singing?",
            optionsAr = listOf("الأذنان", "القدم", "المرفق"),
            optionsEn = listOf("Ears", "Feet", "Elbows"),
            correctIndex = 0
        ),
        DiscoveryCard(
            id = "sci_magnet",
            subject = SubjectId.SCIENCE,
            emoji = "🧲",
            titleAr = "قوة المغناطيس",
            titleEn = "Amazing Magnets",
            factAr = "المغناطيس يجذب الأشياء المصنوعة من الحديد لكنه لا يجذب الخشب أو الورق.",
            factEn = "Magnets pull objects made of iron, but they don't stick to wood or paper.",
            questionAr = "ماذا يجذب المغناطيس؟",
            questionEn = "Which item sticks to a magnet?",
            optionsAr = listOf("مشبك حديدي", "ورقة رسم", "قطعة خشب"),
            optionsEn = listOf("Metal paperclip", "Paper sheet", "Wood block"),
            correctIndex = 0
        )
    )

    val natureCards: List<DiscoveryCard> = listOf(
        DiscoveryCard(
            id = "nat_bee",
            subject = SubjectId.NATURE,
            emoji = "🐝",
            titleAr = "النحلة النشيطة",
            titleEn = "Busy Honeybees",
            factAr = "تزور النحلة الأزهار لتجمع الرحيق وتصنع لنا العسل اللذيذ وتساعد النباتات على النمو.",
            factEn = "Bees visit flowers to gather nectar, make sweet honey, and help plants bloom.",
            questionAr = "ماذا تصنع النحلة من رحيق الأزهار؟",
            questionEn = "What sweet food do bees make?",
            optionsAr = listOf("العسل", "الخبز", "الأرز"),
            optionsEn = listOf("Honey", "Bread", "Rice"),
            correctIndex = 0
        ),
        DiscoveryCard(
            id = "nat_plant",
            subject = SubjectId.NATURE,
            emoji = "🌿",
            titleAr = "كيف تنمو النبتة؟",
            titleEn = "How Plants Grow",
            factAr = "تحتاج النبتة الصغيرة إلى الماء والتربة والهواء وضوء الشمس حتى تكبر وتزهر.",
            factEn = "Little plants need water, soil, fresh air, and sunlight to grow tall and bloom.",
            questionAr = "ما الذي تحتاجه النبتة لتكبر؟",
            questionEn = "What helps a plant grow?",
            optionsAr = listOf("الماء والشمس", "الظلام فقط", "البلاستيك"),
            optionsEn = listOf("Water & sunlight", "Only darkness", "Plastic"),
            correctIndex = 0
        ),
        DiscoveryCard(
            id = "nat_ocean",
            subject = SubjectId.NATURE,
            emoji = "🐋",
            titleAr = "عالم المحيطات",
            titleEn = "Ocean Wonders",
            factAr = "الحوت الأزرق هو أكبر حيوان على وجه الأرض، ويحب السباحة في المحيطات العميقة.",
            factEn = "The blue whale is the largest animal on Earth and swims gracefully in deep oceans.",
            questionAr = "أين يعيش الحوت الأزرق؟",
            questionEn = "Where does the blue whale live?",
            optionsAr = listOf("في المحيط", "في الصحراء", "فوق السحاب"),
            optionsEn = listOf("In the ocean", "In the desert", "In the clouds"),
            correctIndex = 0
        ),
        DiscoveryCard(
            id = "nat_seasons",
            subject = SubjectId.NATURE,
            emoji = "🍂",
            titleAr = "الفصول الأربعة",
            titleEn = "The Four Seasons",
            factAr = "تتبدل السنة بين الربيع المزهر والصيف المشمس والخريف الملوّن والشتاء الماطر.",
            factEn = "Each year cycles through blooming spring, sunny summer, colorful autumn, and rainy winter.",
            questionAr = "في أي فصل تتفتح معظم الأزهار؟",
            questionEn = "Which season brings blooming flowers?",
            optionsAr = listOf("الربيع", "منتصف الشتاء", "الليل"),
            optionsEn = listOf("Spring", "Deep winter", "Midnight"),
            correctIndex = 0
        )
    )

    val stories: List<StoryBook> = listOf(
        StoryBook(
            id = "story_mama_bismillah",
            titleAr = "عمر ويوم الأسئلة الذكية",
            titleEn = "Omar's Curious Day",
            subtitleAr = "٦ مشاهد عن التفكير المنطقي وبرّ ماما وذكر الله",
            subtitleEn = "6 scenes of curiosity, Mom's love & Bismillah",
            durationMin = 6,
            categoryAr = "قيم وتفكير",
            categoryEn = "Values & Logic",
            coverRes = R.drawable.img_story_home_bismillah_1798534666162,
            accent = NoorTeal,
            pages = listOf(
                StoryPage(
                    textAr = "في صباح مشرق جميل، نادت ماما على عمر بصوتها الحنون. نظر عمر إلى لعبته الجميلة وقال في نفسه: ماما أهم من أي لعبة! فتركها فوراً وابتسم: حاضر يا ماما، جئت حالاً! ثم قال: الحمد لله على يوم جديد جميل.",
                    textEn = "On a bright sunlit morning, Mom called Omar. He thought: Mom matters more than any toy! So he paused right away and smiled: Coming, Mom! Alhamdulillah for a lovely new day.",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "home",
                    magicWordAr = "الحمد لله",
                    magicWordEn = "Alhamdulillah",
                    emotionHint = "warm joyful morning smile",
                    parentPromptAr = "كيف استجاب عمر عندما نادته ماما؟",
                    parentPromptEn = "How did Omar respond when Mom called?"
                ),
                StoryPage(
                    textAr = "أحضرت ماما طبقاً من التفاح الأحمر والعسل الطازج. جلس عمر بأدب، وغسل يديه، وقال بصوت واضح: بِسْمِ اللَّه! ثم أكل بيده اليمنى وسأل ماما بذكاء: لماذا نأكل الطعام كل يوم يا ماما؟ فابتسمت: لأن جسمنا وعقلنا يحتاجان للطاقة!",
                    textEn = "Mom served shiny red apples and sweet honey. Omar washed his hands, clearly said: Bismillah! He ate with his right hand and asked: Why do we eat every day? Mom smiled: So our body and brain get energy!",
                    emojiOverlay = "apple",
                    tintColor = NoorSoftPeach,
                    sceneKey = "home",
                    magicWordAr = "بسم الله",
                    magicWordEn = "Bismillah",
                    emotionHint = "curious warm cheerful",
                    parentPromptAr = "قل مع عمر: بسم الله قبل الطعام!",
                    parentPromptEn = "Say Bismillah together!"
                ),
                StoryPage(
                    textAr = "بعد الفطور خرج عمر مع ماما إلى بستان الزيتون المليء بالفراشات والأزهار. رأى أرنباً صغيراً وغزالاً يتشاركان ثمار التين والتفاح، فوقف متعجباً وسأل: كيف تعرف الشجرة أن تُخرج لنا تفاحاً حلواً وليس أحجاراً؟",
                    textEn = "After breakfast they strolled into the sunlit olive orchard filled with butterflies. Seeing a bunny and fawn peacefully sharing figs and apples, Omar wondered: How does a tree know to grow sweet fruit instead of rocks?",
                    emojiOverlay = "flower",
                    tintColor = NoorSoftMint,
                    sceneKey = "olive",
                    magicWordAr = "بستان",
                    magicWordEn = "Orchard",
                    emotionHint = "amazed gentle wonder",
                    parentPromptAr = "تخيّل ماذا سينمو لو سقينا البذرة؟",
                    parentPromptEn = "What grows when we water a seed?"
                ),
                StoryPage(
                    textAr = "ابتسمت ماما وقالت: سؤال ذكي يا بطل! الله وحده هو الذي علّم كل نبتة كيف تشرب الماء وتأخذ ضوء الشمس لتصنع لنا طعاماً لذيذاً. هتف عمر بدهشة: مَا شَاءَ اللَّه! سُبْحَانَ اللَّه!",
                    textEn = "Mom beamed: What a smart question! Allah alone designed every plant to sip water and sunshine to grow yummy food. Omar gasped joyfully: MashaAllah! SubhanAllah!",
                    emojiOverlay = "leaf",
                    tintColor = NoorSoftMint,
                    sceneKey = "oasis",
                    magicWordAr = "سبحان الله",
                    magicWordEn = "SubhanAllah",
                    emotionHint = "excited joyful discovery",
                    parentPromptAr = "اذكر نعمة جميلة تحبها في الطبيعة!",
                    parentPromptEn = "Name one blessing you love in nature!"
                ),
                StoryPage(
                    textAr = "مع الغروب وقف عمر فوق السطح الدافئ ينظر إلى القمر المضيء وملايين النجوم المتلألئة في السماء. فكّر لحظة وقال: ما أصغر لعبتي وما أعظم سماء الله! الله أكبر!",
                    textEn = "At twilight Omar stood on the warm lantern-lit terrace gazing at the glowing crescent and swirling starry sky. He whispered: My toys are tiny, and Allah's sky is so vast! Allahu Akbar!",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLavender,
                    sceneKey = "sky",
                    magicWordAr = "الله أكبر",
                    magicWordEn = "Allahu Akbar",
                    emotionHint = "calm awe and wonder",
                    parentPromptAr = "كم نجماً تراه في هذه اللوحة السحرية؟",
                    parentPromptEn = "Can you spot the crescent moon?"
                ),
                StoryPage(
                    textAr = "عاد عمر إلى غرفته الدافئة، عانق ماما بحب وقال: جزاكِ الله خيراً يا أمي لأنك تجيبين عن كل أسئلتي! ثم قال دعاء النوم بهدوء ونام مبتسماً يحلم بمغامرة الغد.",
                    textEn = "Back inside his cozy home, Omar hugged Mom tightly: Jazak Allahu Khayran for answering all my curious questions! Then he whispered his bedtime dua and slept with a happy smile.",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "جزاك الله خيراً",
                    magicWordEn = "Thank You",
                    emotionHint = "soothing sleepy tender",
                    parentPromptAr = "قل لماما وبابا شكراً قبل النوم!",
                    parentPromptEn = "Thank Mom and Dad before bed!"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 2,
                questionAr = "نادت ماما على عمر وهو يلعب لعبته المفضلة… ماذا يفعل؟",
                questionEn = "Mom called Omar while he was playing his favorite game. What should he do?",
                goodOptionAr = "يترك اللعبة فوراً ويقول: حاضر يا ماما!",
                goodOptionEn = "Pause the toy right away: Coming, Mom!",
                hastyOptionAr = "يتجاهل ماما ويكمل اللعب",
                hastyOptionEn = "Ignore Mom and keep playing",
                goodFeedbackAr = "أحسنت يا بطل! طاعة ماما بابتسامة ترضي الله وتجلب البركة.",
                goodFeedbackEn = "Awesome! Listening to Mom right away makes Allah happy!",
                hastyHintAr = "فكّر بلطف: كيف ستشعر ماما لو لم نجبها؟ جرّب الاختيار الآخر!",
                hastyHintEn = "Think gently: how would Mom feel? Try the kind choice!"
            ),
            quizQuestionAr = "ماذا قال عمر قبل أن يأكل التفاح؟",
            quizQuestionEn = "What did Omar say before eating his apple?",
            quizOptionsAr = listOf("بسم الله", "لم يقل شيئاً", "أريد اللعب فقط"),
            quizOptionsEn = listOf("Bismillah", "Nothing", "Only play"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا تعلّم عمر عندما سأل عن شجرة التفاح والنجوم؟",
                questionEn = "What did Omar learn by asking about trees and stars?",
                optionsAr = listOf("التفكير الذكي يعرفنا بعظمة الله", "الأسئلة غير مفيدة", "الأشجار تصنع الألعاب"),
                optionsEn = listOf("Smart thinking shows Allah's greatness", "Questions don't help", "Trees make toys"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_truth_lamp",
            titleAr = "الصدق ومصباح الأمانة",
            titleEn = "The Lamp of Honesty",
            subtitleAr = "٦ مشاهد عن التفكير السليم والشجاعة والأمانة",
            subtitleEn = "6 scenes of logic, courage & returning what's lost",
            durationMin = 5,
            categoryAr = "أخلاق",
            categoryEn = "Honesty",
            coverRes = R.drawable.img_story_lantern_honesty_1798534666887,
            accent = NoorCoral,
            pages = listOf(
                StoryPage(
                    textAr = "عند الغروب الهادئ تحت شجرة البنفسج، وجد كريم وسلمى فانوساً نحاسياً مضيئاً يلمع بين الأزهار واليراعات! قالت سلمى بدهشة: ما شاء الله، ما أجمل نوره!",
                    textEn = "At golden dusk beneath blooming purple branches, Karim and Salma found an ornate glowing lantern nestled beside fireflies. Salma gasped: MashaAllah, how magical!",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLemon,
                    sceneKey = "lantern",
                    magicWordAr = "أمانة",
                    magicWordEn = "Trust",
                    emotionHint = "mysterious joyful wonder"
                ),
                StoryPage(
                    textAr = "أمسكه كريم بحذر وفكّر بعقله الذكي: هذا الفانوس لم ينبت مثل الزهرة! إذن هناك طفل أو عائلة سقط منهم ويبحثون عنه الآن وهم حزينون.",
                    textEn = "Karim held it gently and thought logically: This lantern didn't grow like a flower! Someone dropped it and must be searching sadly right now.",
                    emojiOverlay = "diamond",
                    tintColor = NoorSoftSky,
                    sceneKey = "lantern",
                    magicWordAr = "تفكير",
                    magicWordEn = "Thinking",
                    emotionHint = "thoughtful clever"
                ),
                StoryPage(
                    textAr = "ركض الاثنان إلى البيت وأخبرا ماما بالصدق الكامل. عانقتهما ماما وقالت بفخر: بارك الله فيكما! الصادق الأمين يحبه الله ويحبه كل الناس، وإن شاء الله سنجد صاحبه.",
                    textEn = "They hurried home and told Mom everything honestly. Mom hugged them proudly: Allah loves truthful hearts! InshaAllah we will find the owner.",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftPeach,
                    sceneKey = "home",
                    magicWordAr = "الصدق",
                    magicWordEn = "Honesty",
                    emotionHint = "warm proud loving"
                ),
                StoryPage(
                    textAr = "ذهبوا معاً إلى ساحة الواحة والمسجد القريب ليسألوا الناس بأدب: السلام عليكم، هل فقد أحدكم فانوساً جميلاً؟ ابتسم الجميع لأمانتهم!",
                    textEn = "Together they visited the sunny oasis courtyard and nearby masjid asking politely: Assalamu Alaikum, did anyone lose a glowing lantern? Everyone smiled at their honesty!",
                    emojiOverlay = "star",
                    tintColor = NoorSoftMint,
                    sceneKey = "oasis",
                    magicWordAr = "السلام عليكم",
                    magicWordEn = "Salam",
                    emotionHint = "friendly hopeful"
                ),
                StoryPage(
                    textAr = "سمعهم طفل صغير يبحث قرب النافورة، فركض فرحاً وقال: هذا فانوسي! ظننت أني لن أراه أبداً! جزاكم الله خيراً! فرد كريم بابتسامة: الحمد لله أنك وجدته!",
                    textEn = "A little boy near the mosaic fountain cheered: That's my lantern! I thought it was lost forever — Jazak Allahu Khayran! Karim grinned: Alhamdulillah you got it back!",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftMint,
                    sceneKey = "masjid",
                    magicWordAr = "الحمد لله",
                    magicWordEn = "Alhamdulillah",
                    emotionHint = "excited joyful celebration"
                ),
                StoryPage(
                    textAr = "في تلك الليلة نام كريم وسلمى بقلب مطمئن وسعيد، ففرحة الصدق والأمانة أدفأ وأجمل من ضوء ألف فانوس!",
                    textEn = "That night Karim and Salma fell asleep with warm, peaceful hearts — because the glow of honesty shines brighter than a thousand lanterns!",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "سعادة",
                    magicWordEn = "Happiness",
                    emotionHint = "peaceful gentle bedtime"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 1,
                questionAr = "وجدت فانوساً جميلاً لا يخصك… ماذا تختار؟",
                questionEn = "You found a shiny lantern that isn't yours. What will you choose?",
                goodOptionAr = "أخبر ماما وأبحث عن صاحبه بأمانة",
                goodOptionEn = "Tell Mom & return it honestly",
                hastyOptionAr = "أخفيه في غرفتي وأحتفظ به لنفسي",
                hastyOptionEn = "Hide it in my room for myself",
                goodFeedbackAr = "بطل صادق وأمين! هذا ما يرضي الله ويسعد الآخرين.",
                goodFeedbackEn = "True honest hero! Allah loves people who return lost things!",
                hastyHintAr = "لو ضاعت لعبتك أنت، هل سترضى أن يأخذها غيرك؟ فكّر وحاول مجدداً!",
                hastyHintEn = "If you lost your toy, wouldn't you want it back? Try again!"
            ),
            quizQuestionAr = "لماذا أرجع كريم وسلمى الفانوس إلى صاحبه؟",
            quizQuestionEn = "Why did Karim and Salma return the lantern?",
            quizOptionsAr = listOf("لأنهما صادقان وفكرا في مشاعر غيرهما", "لأنه لا يعمل", "لأنهما نسيا مكانه"),
            quizOptionsEn = listOf("Honesty & caring about others", "It was broken", "They forgot it"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا قال كريم وسلمى للناس عندما سألاهم في الساحة؟",
                questionEn = "How did they greet people politely at the courtyard?",
                optionsAr = listOf("السلام عليكم", "أعطونا ألعابكم", "ارحلوا بعيداً"),
                optionsEn = listOf("Assalamu Alaikum", "Give us toys", "Go away"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_kind_stars",
            titleAr = "الرحمة بالعصفور والقطة",
            titleEn = "Mercy for the Bird & Kitten",
            subtitleAr = "٦ مشاهد عن الرفق بالحيوان وحنان القلوب",
            subtitleEn = "6 scenes of gentleness, water & mercy",
            durationMin = 5,
            categoryAr = "إسلاميات",
            categoryEn = "Kindness",
            coverRes = R.drawable.img_story_kind_bird_masjid_1798534666973,
            accent = NoorOcean,
            pages = listOf(
                StoryPage(
                    textAr = "في يوم صيفي دافئ بفناء المسجد الفيروزي، سمعت سلمى صوت زقزقة ضعيفة ومواءً لطيفاً! اقتربت بهدوء فوجدت عصفوراً أزرق وقطة بيضاء يبحثان عن قطرة ماء.",
                    textEn = "On a sunny day outside the turquoise-domed masjid, Salma heard tiny chirps and a soft meow! A bluebird and fluffy white kitten were searching for cool water.",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "masjid",
                    magicWordAr = "رحمة",
                    magicWordEn = "Mercy",
                    emotionHint = "gentle empathetic"
                ),
                StoryPage(
                    textAr = "تذكرت سلمى كيف تشعر هي عندما تعطش، فقالت: سبحان الله، هذه المخلوقات الصغيرة تشعر مثلنا تماماً! واستأذنت من ماما بأدب لتحضر لهما ماءً بارداً.",
                    textEn = "Remembering how thirsty she feels on hot days, Salma thought: Allah's little creatures feel thirsty just like me! She politely asked Mom for a clean bowl of water.",
                    emojiOverlay = "droplet",
                    tintColor = NoorSoftSky,
                    sceneKey = "home",
                    magicWordAr = "استئذان",
                    magicWordEn = "Permission",
                    emotionHint = "caring thoughtful"
                ),
                StoryPage(
                    textAr = "تحركت سلمى ببطء وابتسامة رقيقة، ووضعت الإناء الجميل وقالت: بسم الله! شرب العصفور أولاً ثم اقتربت القطة مطمئنة تشرب من الماء البارد.",
                    textEn = "Moving softly so she wouldn't scare them, Salma placed the bowl down saying: Bismillah! The bluebird sipped first, then the kitten crept close to drink peacefully.",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftMint,
                    sceneKey = "masjid",
                    magicWordAr = "الرفق",
                    magicWordEn = "Gentleness",
                    emotionHint = "tender happy awe"
                ),
                StoryPage(
                    textAr = "وفي الواحة المجاورة أطعمت سلمى مع أخيها حمامات بيضاء وحملاً صغيراً من التمر والماء النقي. ملأ المكان صوت فرح وهدوء جميل!",
                    textEn = "At the nearby sunny oasis, Salma and her brother shared fresh water with white doves and a fluffy little lamb. Peace filled the entire courtyard!",
                    emojiOverlay = "leaf",
                    tintColor = NoorSoftMint,
                    sceneKey = "oasis",
                    magicWordAr = "إحسان",
                    magicWordEn = "Kindness",
                    emotionHint = "joyful radiant"
                ),
                StoryPage(
                    textAr = "فرحت ماما وقالت: إن الله رفيق يحب الرفق في الأمر كله! فابتسمت سلمى وقالت: الحمد لله الذي علّمنا أن نرحم كل كائن حي.",
                    textEn = "Mom hugged her warmly: Allah is Gentle and loves gentleness in everything! Salma cheered: Alhamdulillah for teaching us to be kind to every living creature!",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLemon,
                    sceneKey = "olive",
                    magicWordAr = "الله لطيف",
                    magicWordEn = "Allah is Kind",
                    emotionHint = "warm inspiring"
                ),
                StoryPage(
                    textAr = "وقبل النوم أطلّت سلمى من النافذة فسمعت العصفور يغرد فوق الشجرة كأنه يقول لها: شكراً يا سلمى! تصبحين على خير!",
                    textEn = "Before bed Salma peeked out her arched window and heard the happy bluebird singing gently — as if whispering: Thank you, Salma! Good night!",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "شكر",
                    magicWordEn = "Gratitude",
                    emotionHint = "calm dreamy"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 1,
                questionAr = "اقتربت القطة وهي خائفة وعطشانة… كيف تتصرف؟",
                questionEn = "The little kitten is scared and thirsty. What will you do?",
                goodOptionAr = "أتحرك بهدوء وأضع لها الماء برفق",
                goodOptionEn = "Move slowly & offer cool water gently",
                hastyOptionAr = "أجري نحوها وأصفق بصوت عالٍ",
                hastyOptionEn = "Run fast and clap loudly",
                goodFeedbackAr = "رائع! الرفق والهدوء يطمئنان القلوب والحيوانات.",
                goodFeedbackEn = "Wonderful! Calm gentleness makes animals feel safe!",
                hastyHintAr = "الصوت العالي يخيف القطة الصغيرة! جرّب التصرف اللطيف.",
                hastyHintEn = "Loud running scares little animals! Try the gentle choice."
            ),
            quizQuestionAr = "ماذا فعلت سلمى قبل أن تحضر الماء للعصفور والقطة؟",
            quizQuestionEn = "What did Salma do before bringing water to the animals?",
            quizOptionsAr = listOf("استأذنت ماما بأدب", "أخافت العصفور", "ذهبت بدون إخبار أحد"),
            quizOptionsEn = listOf("Asked Mom politely", "Scared the bird", "Left without telling"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا يعلّمنا هذا الحديث الشريف عن الرفق؟",
                questionEn = "What does the Prophet's teaching remind us about gentleness?",
                optionsAr = listOf("أن الله رفيق يحب الرفق في الأمر كله", "أن نقسو على الحيوانات", "ألا نساعد أحداً"),
                optionsEn = listOf("Allah loves gentleness in all matters", "Be harsh to animals", "Never help anyone"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_prophet_nuh",
            titleAr = "سيدنا نوح والسفينة الكبيرة",
            titleEn = "Prophet Nuh & the Great Ark",
            subtitleAr = "٦ مشاهد مصوّرة عن الصبر والرحمة والأمل",
            subtitleEn = "6 painted scenes of patience, faith & rainbow hope",
            durationMin = 6,
            categoryAr = "قصص الأنبياء",
            categoryEn = "Prophets",
            coverRes = R.drawable.img_story_noah_ark_1798535141809,
            accent = NoorOcean,
            pages = listOf(
                StoryPage(
                    textAr = "كان سيدنا نوح عليه السلام نبياً صبوراً وحنوناً، يدعو الناس بلطف أن يعبدوا الله وحده خالق السماء والأرض، ويصبر عليهم سنوات طويلة بلا يأس.",
                    textEn = "Prophet Nuh (AS) was wonderfully patient and kind, gently inviting people to worship Allah alone year after year without ever giving up.",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftSky,
                    sceneKey = "oasis",
                    magicWordAr = "الصبر",
                    magicWordEn = "Patience",
                    emotionHint = "warm noble storyteller"
                ),
                StoryPage(
                    textAr = "أوحى الله إليه أن يبني سفينة خشبية ضخمة جداً. عمل سيدنا نوح بجد وإتقان، يضع كل خشبة ويقول: بِسْمِ اللَّه!",
                    textEn = "Allah guided him to build a huge wooden ark. Prophet Nuh worked carefully day after day, placing each strong plank while saying: Bismillah!",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLemon,
                    sceneKey = "ark",
                    magicWordAr = "بسم الله",
                    magicWordEn = "Bismillah",
                    emotionHint = "determined inspiring"
                ),
                StoryPage(
                    textAr = "وعندما حان الوقت، أمره الله أن يجمع على السفينة المؤمنين وزوجين من كل الحيوانات: زرافتان، وفيلان، وأسدان، وحمامتان بيضاوان!",
                    textEn = "When the moment arrived, Allah told him to bring believers and pairs of animals safely aboard — giraffes, elephants, lions, bears, and white doves!",
                    emojiOverlay = "leaf",
                    tintColor = NoorSoftMint,
                    sceneKey = "ark",
                    magicWordAr = "أمان",
                    magicWordEn = "Safety",
                    emotionHint = "exciting joyful wonder"
                ),
                StoryPage(
                    textAr = "نزل المطر الغزير وارتفعت الأمواج العالية حول السفينة، لكن الله حفظهم برحمته. وفي داخلها كان الجميع يذكرون الله بهدوء وثقة.",
                    textEn = "Big raindrops poured and tall turquoise waves rose around the ark, yet Allah kept everyone completely safe inside while they remembered Him peacefully.",
                    emojiOverlay = "droplet",
                    tintColor = NoorSoftSky,
                    sceneKey = "ocean",
                    magicWordAr = "رحمة الله",
                    magicWordEn = "Allah's Mercy",
                    emotionHint = "dramatic then calm reassuring"
                ),
                StoryPage(
                    textAr = "بعد أيام هدأ المطر وأشرقت الشمس الذهبية، ورسمت قوس قزح جميلاً في السماء! أطلّت الحيوانات تبتسم وطارت الحمامتان تبشّران بالأمان.",
                    textEn = "At last the rain stopped and golden sunshine painted a glowing rainbow across the sky! Smiling animals peeked out as white doves soared overhead.",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "ark",
                    magicWordAr = "قوس قزح",
                    magicWordEn = "Rainbow",
                    emotionHint = "triumphant joyful bright"
                ),
                StoryPage(
                    textAr = "شكر الجميع الله قائلين: الحمد لله! وتعلمنا من قصة سيدنا نوح أن الصبر والثقة بالله يجلبان النجاة والخير دائماً.",
                    textEn = "Everyone thanked Allah: Alhamdulillah! From Prophet Nuh (AS), we learn that patience and trusting Allah always lead to safety and goodness.",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftMint,
                    sceneKey = "olive",
                    magicWordAr = "الشكر",
                    magicWordEn = "Gratitude",
                    emotionHint = "warm peaceful conclusion"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 2,
                questionAr = "عندما يكون الجو صعباً أو يطول الانتظار… ماذا تعلّمنا من سيدنا نوح؟",
                questionEn = "When something takes a long time, what did Prophet Nuh teach us?",
                goodOptionAr = "أصبر وأثق بالله وأواصل العمل الطيب",
                goodOptionEn = "Stay patient, trust Allah & keep doing good",
                hastyOptionAr = "أغضب وأتوقف فوراً عن المحاولة",
                hastyOptionEn = "Get angry and quit right away",
                goodFeedbackAr = "ما شاء الله! الصبر سرّ النجاح والبركة.",
                goodFeedbackEn = "MashaAllah! Patience is the secret to success!",
                hastyHintAr = "هل استسلم سيدنا نوح؟ لا! فكّر وجرّب الإجابة الحكيمة.",
                hastyHintEn = "Did Prophet Nuh quit? No! Try the wise choice."
            ),
            quizQuestionAr = "ماذا صنع سيدنا نوح عليه السلام بأمر الله؟",
            quizQuestionEn = "What did Prophet Nuh (AS) build by Allah's command?",
            quizOptionsAr = listOf("سفينة خشبية كبيرة", "طائرة ورقية", "قلعة رملية"),
            quizOptionsEn = listOf("A giant wooden ark", "A paper plane", "A sandcastle"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا ظهر في السماء بعد توقف المطر في القصة؟",
                questionEn = "What appeared in the sky after the rain stopped?",
                optionsAr = listOf("الشمس وقوس قزح الجميل", "الظلام والبرد فقط", "لا شيء"),
                optionsEn = listOf("Sunshine & a bright rainbow", "Only darkness", "Nothing"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_prophet_ibrahim",
            titleAr = "سيدنا إبراهيم والتأمل في السماء",
            titleEn = "Prophet Ibrahim & the Starry Sky",
            subtitleAr = "٦ مشاهد عن التفكير المنطقي والبحث عن الخالق",
            subtitleEn = "6 scenes of deep curiosity & knowing Allah",
            durationMin = 5,
            categoryAr = "قصص الأنبياء",
            categoryEn = "Prophets",
            coverRes = R.drawable.img_story_starry_sky_1798535142159,
            accent = NoorLavender,
            pages = listOf(
                StoryPage(
                    textAr = "كان سيدنا إبراهيم عليه السلام منذ صغره محباً للتفكير الذكي، لا يكتفي بالتقليد، بل يتأمل كل شيء حوله بهدوء.",
                    textEn = "Even as a young thinker, Prophet Ibrahim (AS) loved observing the world carefully instead of simply copying everyone else.",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLavender,
                    sceneKey = "sky",
                    magicWordAr = "تأمل",
                    magicWordEn = "Reflection",
                    emotionHint = "curious calm thoughtful"
                ),
                StoryPage(
                    textAr = "ذات ليلة جلس ينظر إلى سماء زرقاء مليئة بالنجوم المتلألئة، فرأى كوكباً ساطعاً يلمع فوق القرية الهادئة.",
                    textEn = "One clear night beneath shimmering constellations, he spotted a bright glowing star shining above the peaceful hills.",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLavender,
                    sceneKey = "sky",
                    magicWordAr = "كوكب",
                    magicWordEn = "Star",
                    emotionHint = "awed hushed wonder"
                ),
                StoryPage(
                    textAr = "لكن عندما أتى الصباح غاب الكوكب! ثم ظهر القمر فغاب، ثم أشرقت الشمس فغابت مساءً! ففكّر بعقله المنطقي: الرب الحقيقي لا يغيب أبداً!",
                    textEn = "Yet when dawn arrived, the star faded! The moon set too, and the sun disappeared at dusk! He reasoned wisely: The true Lord never disappears!",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftSky,
                    sceneKey = "moon",
                    magicWordAr = "منطق",
                    magicWordEn = "Logic",
                    emotionHint = "realization bright clarity"
                ),
                StoryPage(
                    textAr = "شعر بفرحة عظيمة في قلبه وقال: الله وحده هو خالق السماوات والأرض والشمس والقمر والنجوم! الله أكبر!",
                    textEn = "Joy filled his heart as he declared: Allah alone created the heavens, the earth, the sun, moon, and stars! Allahu Akbar!",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "oasis",
                    magicWordAr = "الله أكبر",
                    magicWordEn = "Allahu Akbar",
                    emotionHint = "joyful awe inspiring"
                ),
                StoryPage(
                    textAr = "وتأمّل الأشجار والثمار وأمواج البحر الواسعة، فعرف أن كل جمال في الكون يشهد بعظمة الله وحكمته.",
                    textEn = "Looking at olive groves, sweet figs, and deep ocean waves, he knew every beauty in creation points to Allah's wisdom.",
                    emojiOverlay = "leaf",
                    tintColor = NoorSoftMint,
                    sceneKey = "olive",
                    magicWordAr = "الخالق",
                    magicWordEn = "The Creator",
                    emotionHint = "warm grateful"
                ),
                StoryPage(
                    textAr = "ولذلك نحب أن نسأل أسئلة ذكية كل يوم مثل طارق وإبراهيم، لنزداد حباً ومعرفة لربنا العظيم!",
                    textEn = "That's why asking smart curious questions every day helps us know and love Allah even more!",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftMint,
                    sceneKey = "masjid",
                    magicWordAr = "حكمة",
                    magicWordEn = "Wisdom",
                    emotionHint = "warm closing smile"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 2,
                questionAr = "هل يمكن للشمس أو القمر أن يكونا ربنا؟",
                questionEn = "Can the sun or moon be our Creator?",
                goodOptionAr = "لا، لأنهما مخلوقان يغيبان… الله وحده لا يغيب!",
                goodOptionEn = "No! They disappear — only Allah is everlasting!",
                hastyOptionAr = "نعم، لأن الشمس كبيرة",
                hastyOptionEn = "Yes, because the sun looks big",
                goodFeedbackAr = "ذكاء رائع! ما شاء الله عليك!",
                goodFeedbackEn = "Brilliant reasoning! MashaAllah!",
                hastyHintAr = "فكّر: أين تذهب الشمس في الليل؟ الله هو الذي يديرها!",
                hastyHintEn = "Wait — where does the sun go at night? Allah moves it!"
            ),
            quizQuestionAr = "كيف وصل سيدنا إبراهيم عليه السلام لمعرفة خالق الكون؟",
            quizQuestionEn = "How did Prophet Ibrahim (AS) recognize the Creator?",
            quizOptionsAr = listOf("بالتأمل والتفكير المنطقي في الكون", "بعدم التفكير أبداً", "بالنوم طوال اليوم"),
            quizOptionsEn = listOf("Observing & logical thinking", "Never thinking", "Sleeping all day"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا نقول عندما نرى النجوم والكواكب العظيمة؟",
                questionEn = "What do we say when we admire the vast starry sky?",
                optionsAr = listOf("سبحان الله والله أكبر", "هذا ممل", "لا أهتم"),
                optionsEn = listOf("SubhanAllah & Allahu Akbar", "That's boring", "I don't care"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_prophet_yunus",
            titleAr = "سيدنا يونس والحوت الأزرق",
            titleEn = "Prophet Yunus & the Gentle Whale",
            subtitleAr = "٦ مشاهد سحرية تحت البحر عن الدعاء والأمل",
            subtitleEn = "6 peaceful ocean scenes about prayer & hope",
            durationMin = 5,
            categoryAr = "قصص الأنبياء",
            categoryEn = "Prophets",
            coverRes = R.drawable.img_story_whale_ocean_1798535143952,
            accent = NoorTeal,
            pages = listOf(
                StoryPage(
                    textAr = "في وسط البحر الفيروزي الواسع، ركب سيدنا يونس عليه السلام سفينة، فهاجت الأمواج فجأة حتى صار البحر عميقاً جداً.",
                    textEn = "Out across the vast turquoise sea, Prophet Yunus (AS) sailed on a ship when sudden winds stirred tall waves across the deep waters.",
                    emojiOverlay = "droplet",
                    tintColor = NoorSoftSky,
                    sceneKey = "ark",
                    magicWordAr = "البحر",
                    magicWordEn = "Ocean",
                    emotionHint = "adventurous gentle"
                ),
                StoryPage(
                    textAr = "سقط سيدنا يونس في الماء، فأرسل الله حوتاً أزرق عظيماً ابتلعه بأمر الله، ولم يؤذه أبداً لأن الله حفظه برحمته.",
                    textEn = "When he fell into the waves, Allah sent a gentle giant whale to hold him safely inside without harming him at all!",
                    emojiOverlay = "fish",
                    tintColor = NoorSoftSky,
                    sceneKey = "ocean",
                    magicWordAr = "حوت",
                    magicWordEn = "Whale",
                    emotionHint = "amazed calm awe"
                ),
                StoryPage(
                    textAr = "في أعماق البحر الهادئ بين الأسماك والشعب المرجانية، لم يخف سيدنا يونس ولم ييأس، بل تذكّر أن الله يسمعه في كل مكان!",
                    textEn = "Deep inside the peaceful sea among glowing sunbeams and coral reefs, Prophet Yunus never gave up hope because Allah hears us everywhere!",
                    emojiOverlay = "star",
                    tintColor = NoorSoftMint,
                    sceneKey = "ocean",
                    magicWordAr = "أمل",
                    magicWordEn = "Hope",
                    emotionHint = "calm heartfelt"
                ),
                StoryPage(
                    textAr = "رفع قلبه بدعاء صادق وجميل: لا إله إلا أنت سبحانك إني كنت من الظالمين. وسبّح الله بخشوع في الظلام.",
                    textEn = "With a humble, sincere heart he prayed: There is none worthy of worship except You, Glory to You, indeed I was wrong.",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "الدعاء",
                    magicWordEn = "Dua",
                    emotionHint = "tender reverent"
                ),
                StoryPage(
                    textAr = "استجاب الله لدعائه فوراً، فأمر الحوت أن يخرجه سالماً إلى الشاطئ المشرق حيث أنبت الله له شجرة تظلله وتغذيه!",
                    textEn = "Allah answered his prayer right away, guiding the whale to bring him safely to shore beside a comforting leafy shade plant!",
                    emojiOverlay = "leaf",
                    tintColor = NoorSoftMint,
                    sceneKey = "olive",
                    magicWordAr = "الاستجابة",
                    magicWordEn = "Answered Prayer",
                    emotionHint = "relieved joyful"
                ),
                StoryPage(
                    textAr = "تعلّمنا أن ندعو الله دائماً عندما نخاف أو نخطئ، فالله سميع قريب يحب من يستغفره ويشكره: الحمد لله!",
                    textEn = "We learn that whenever we feel worried or make a mistake, Allah is close and hears every sincere prayer — Alhamdulillah!",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "oasis",
                    magicWordAr = "أستغفر الله",
                    magicWordEn = "Forgiveness",
                    emotionHint = "warm joyful closing"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 2,
                questionAr = "لو شعرت بالخوف أو أخطأت يوماً… ماذا تفعل أولاً؟",
                questionEn = "If you ever feel scared or make a mistake, what should you do first?",
                goodOptionAr = "أدعو الله وأستغفره وأتحدث مع ماما وبابا",
                goodOptionEn = "Pray to Allah & talk honestly with Mom/Dad",
                hastyOptionAr = "أغضب وأنسى الدعاء",
                hastyOptionEn = "Get angry and forget to pray",
                goodFeedbackAr = "أحسنت! الله يسمع دعاءك دائماً ويحبك.",
                goodFeedbackEn = "Awesome! Allah always hears your prayer!",
                hastyHintAr = "تذكّر سيدنا يونس كيف أنقذه الله بدعائه! جرّب الاختيار الآخر.",
                hastyHintEn = "Remember how prayer helped Prophet Yunus! Try again."
            ),
            quizQuestionAr = "ماذا فعل سيدنا يونس عليه السلام وهو في بطن الحوت؟",
            quizQuestionEn = "What did Prophet Yunus (AS) do inside the whale?",
            quizOptionsAr = listOf("دعا الله وسبّحه واستغفره", "غضب وصرخ", "نام ولم يدعُ"),
            quizOptionsEn = listOf("Prayed sincerely to Allah", "Got angry", "Forgot Allah"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا نتعلّم من نجاة سيدنا يونس عليه السلام؟",
                questionEn = "What lesson do we learn from Prophet Yunus's rescue?",
                optionsAr = listOf("الله يسمعنا دائماً في كل مكان", "لا فائدة من الدعاء", "الخوف يمنع الأمل"),
                optionsEn = listOf("Allah hears us everywhere", "Prayer doesn't help", "Fear ends hope"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_rabbit",
            titleAr = "بستان المشاركة والتفاح",
            titleEn = "The Sharing Orchard",
            subtitleAr = "٦ مشاهد عن الكرم والصداقة وطاعة الوالدين",
            subtitleEn = "6 cozy orchard scenes of sharing & joy",
            durationMin = 4,
            categoryAr = "قيم",
            categoryEn = "Values",
            coverRes = R.drawable.img_story_olive_garden_1798535143138,
            accent = NoorMeadow,
            pages = listOf(
                StoryPage(
                    textAr = "في بستان الزيتون المزهر، وجد الأرنب اللطيف طبقاً مملوءاً بالتفاح الأحمر والتين الحلو قرب الجدول الصافي.",
                    textEn = "In the blooming olive orchard by a sparkling brook, the little bunny found a wooden bowl of crisp red apples and sweet figs.",
                    emojiOverlay = "apple",
                    tintColor = NoorSoftMint,
                    sceneKey = "olive",
                    magicWordAr = "تُفّاح",
                    magicWordEn = "Apples",
                    emotionHint = "cheerful cozy"
                ),
                StoryPage(
                    textAr = "وقف يتذوق قطعة صغيرة وقال بأدب: بِسْمِ اللَّه! وفجأة وصل الغزال الصغير متعباً وجائعاً ينظر إلى الثمار بشوق.",
                    textEn = "He nibbled a tiny piece saying: Bismillah! Just then a tired spotted fawn walked up gazing gently at the sweet fruit.",
                    emojiOverlay = "leaf",
                    tintColor = NoorSoftLemon,
                    sceneKey = "olive",
                    magicWordAr = "صداقة",
                    magicWordEn = "Friendship",
                    emotionHint = "warm welcoming"
                ),
                StoryPage(
                    textAr = "ابتسم الأرنب وقدّم له أطيب تينة قائلاً: تفضّل يا صديقي، الخير يكفي كلينا! فشكره الغزال بفرح كبير.",
                    textEn = "The bunny smiled warmly and shared his sweetest fig: Please have some, friend — there is plenty for both of us!",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftPeach,
                    sceneKey = "olive",
                    magicWordAr = "المشاركة",
                    magicWordEn = "Sharing",
                    emotionHint = "generous joyful"
                ),
                StoryPage(
                    textAr = "حامت الفراشات الملوّنة فوقهما بفرح، وتعلم الأصدقاء في الواحة أيضاً أن يتشاركوا التمر والماء مع الحمل الصغير.",
                    textEn = "Colorful butterflies danced around them, while children in the sunny oasis also shared sweet dates and water with a fluffy lamb.",
                    emojiOverlay = "flower",
                    tintColor = NoorSoftSky,
                    sceneKey = "oasis",
                    magicWordAr = "كرم",
                    magicWordEn = "Generosity",
                    emotionHint = "bright playful"
                ),
                StoryPage(
                    textAr = "عند العودة إلى البيت، شكر الأرنب الصغير الله وقال: الحمد لله! لأن الطعام يصبح ألذ عندما نتشاركه!",
                    textEn = "Back home, everyone thanked Allah: Alhamdulillah! Every snack tastes twice as sweet when shared with love!",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "home",
                    magicWordAr = "بركة",
                    magicWordEn = "Blessing",
                    emotionHint = "happy grateful"
                ),
                StoryPage(
                    textAr = "وفي المساء نام جميع أصدقاء البستان تحت القمر المبتسم وهم يحلمون بلقاء جميل في الغد.",
                    textEn = "As night fell, the orchard friends rested peacefully under the smiling crescent moon dreaming of tomorrow's play.",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "سلام",
                    magicWordEn = "Peace",
                    emotionHint = "gentle soothing"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 1,
                questionAr = "معك تفاحتان وصديقك جائع… ماذا تفعل؟",
                questionEn = "You have two apples and your friend is hungry. What do you do?",
                goodOptionAr = "أشاركه تفاحة بابتسامة طيبة",
                goodOptionEn = "Share an apple with a warm smile",
                hastyOptionAr = "أخبئ التفاحتين وآكلهما وحدي",
                hastyOptionEn = "Hide both apples for myself",
                goodFeedbackAr = "أحسنت يا كريم القلب! المشاركة تضاعف السعادة والبركة.",
                goodFeedbackEn = "Kind hero! Sharing doubles everyone's joy!",
                hastyHintAr = "هل يفرح الصديق لو أكلنا وحدنا؟ جرّب الاختيار الكريم!",
                hastyHintEn = "Would sharing feel much happier? Try again!"
            ),
            quizQuestionAr = "ماذا فعل الأرنب عندما جاء الغزال الصغير جائعاً؟",
            quizQuestionEn = "What did the bunny do when the spotted fawn arrived?",
            quizOptionsAr = listOf("شاركه الثمار بابتسامة", "هرب بالتفاح", "لم يتكلم معه"),
            quizOptionsEn = listOf("Shared fruit with a smile", "Ran away with apples", "Ignored him"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "ماذا نقول عندما نشكر الله على الطعام اللذيذ؟",
                questionEn = "What do we say to thank Allah after eating?",
                optionsAr = listOf("الحمد لله", "وداعاً", "لا شيء"),
                optionsEn = listOf("Alhamdulillah", "Goodbye", "Nothing"),
                correctOptionIndex = 0
            )
        ),
        StoryBook(
            id = "story_prophet_adam",
            titleAr = "سرُّ الهلال وأذكار النوم",
            titleEn = "Secret of the Bedtime Moon",
            subtitleAr = "٦ مشاهد هادئة عن الشكر والأمان قبل النوم",
            subtitleEn = "6 calming twilight scenes of gratitude & duas",
            durationMin = 5,
            categoryAr = "قبل النوم",
            categoryEn = "Bedtime",
            coverRes = R.drawable.img_story_bedtime_moon_1798534667656,
            accent = NoorLavender,
            pages = listOf(
                StoryPage(
                    textAr = "أقبل المساء الهادئ، وأضاء هلال ذهبي مبتسم نافذة زيد الصغيرة فوق القرية الوادعة.",
                    textEn = "Soft twilight arrived, and a smiling golden crescent lit up little Zaid's arched window over the peaceful village.",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "هلال",
                    magicWordEn = "Crescent",
                    emotionHint = "soft dreamy bedtime"
                ),
                StoryPage(
                    textAr = "وقف زيد مع ماما يشاهدان النجوم، ثم سألها: ماما، من يحمينا ونحن نائمون في الليل؟",
                    textEn = "Zaid gazed out at the twinkling stars with Mom and whispered: Mom, who watches over us safely while we sleep?",
                    emojiOverlay = "star",
                    tintColor = NoorSoftSky,
                    sceneKey = "sky",
                    magicWordAr = "حفظ",
                    magicWordEn = "Protection",
                    emotionHint = "tender curious whisper"
                ),
                StoryPage(
                    textAr = "ابتسمت ماما: الله وحده يا حبيبي هو الحافظ الذي لا ينام أبداً! وهو يرزقنا البيت الدافئ والطعام اللذيذ والأحبة.",
                    textEn = "Mom smiled warmly: Allah alone, dear — He never sleeps and protects us all night! He blessed us with a cozy home, food, and loving family.",
                    emojiOverlay = "heart",
                    tintColor = NoorSoftPeach,
                    sceneKey = "home",
                    magicWordAr = "الحافظ",
                    magicWordEn = "The Protector",
                    emotionHint = "reassuring loving"
                ),
                StoryPage(
                    textAr = "تذكّر زيد كل يومه الجميل: حين أطاع ماما، وسقى العصفور، وضحك مع أصدقائه، فقال من قلبه: الحمد لله!",
                    textEn = "Zaid remembered his happy day: helping Mom, watering the bluebird, and laughing with friends, whispering: Alhamdulillah!",
                    emojiOverlay = "sun",
                    tintColor = NoorSoftLemon,
                    sceneKey = "masjid",
                    magicWordAr = "الحمد لله",
                    magicWordEn = "Alhamdulillah",
                    emotionHint = "grateful serene"
                ),
                StoryPage(
                    textAr = "ثم قرأ المعوّذات مع ماما وضمّ يديه بلطف، فشعر بطمأنينة جميلة تملأ غرفته كلها.",
                    textEn = "He softly recited his bedtime surahs with Mom, feeling cozy warmth and deep peace fill the whole room.",
                    emojiOverlay = "star",
                    tintColor = NoorSoftLavender,
                    sceneKey = "lantern",
                    magicWordAr = "طمأنينة",
                    magicWordEn = "Peace",
                    emotionHint = "hushed sleepy"
                ),
                StoryPage(
                    textAr = "وهمس قبل أن يغمض عينيه: بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا… ونام بسلام وابتسامة!",
                    textEn = "Closing his eyes softly, he whispered his bedtime dua and drifted off safely with a gentle smile.",
                    emojiOverlay = "moon",
                    tintColor = NoorSoftLavender,
                    sceneKey = "moon",
                    magicWordAr = "دعاء النوم",
                    magicWordEn = "Bedtime Dua",
                    emotionHint = "very soft sleepy lullaby"
                )
            ),
            choice = StoryChoice(
                afterPageIndex = 3,
                questionAr = "قبل أن ننام في الليل… ما العادة الجميلة التي نحافظ عليها؟",
                questionEn = "Before going to sleep at night, what lovely habit should we keep?",
                goodOptionAr = "أشكر الله وأقرأ أذكار النوم",
                goodOptionEn = "Thank Allah & say bedtime duas",
                hastyOptionAr = "أنام وأنا غاضب دون ذكر الله",
                hastyOptionEn = "Sleep upset without remembering Allah",
                goodFeedbackAr = "رائع! أذكار النوم تحفظنا وتجلب لنا أحلاماً سعيدة.",
                goodFeedbackEn = "Lovely! Bedtime duas keep us peaceful and safe!",
                hastyHintAr = "الذكر قبل النوم يمنحنا الأمان. جرّب الاختيار الجميل!",
                hastyHintEn = "Remembering Allah brings sweet dreams! Try again."
            ),
            quizQuestionAr = "ماذا قال زيد قبل أن يغمض عينيه؟",
            quizQuestionEn = "What did Zaid say before falling asleep?",
            quizOptionsAr = listOf("باسمك اللهم أموت وأحيا", "سأكسر ألعابي", "لا أريد النوم"),
            quizOptionsEn = listOf("His bedtime dua to Allah", "Break my toys", "Never sleep"),
            correctOptionIndex = 0,
            extraQuiz = StoryQuizItem(
                questionAr = "مَن هو الحافظ الذي لا ينام أبداً؟",
                questionEn = "Who protects us all night and never sleeps?",
                optionsAr = listOf("الله سبحانه وتعالى", "الفانوس فقط", "القمر"),
                optionsEn = listOf("Allah Almighty", "Only the lamp", "The moon"),
                correctOptionIndex = 0
            )
        )
    )

    val memoryEmojiPool: List<String> = listOf("🦁", "🐰", "🐼", "🦊", "🦉", "🦋")

    val oddOneRounds: List<OddOneRound> = listOf(
        OddOneRound(listOf("🍎", "🍎", "🍎", "🍏", "🍎", "🍎", "🍎", "🍎", "🍎"), 3, "ابحث عن اللون المختلف!", "Look for the green apple!"),
        OddOneRound(listOf("🐱", "🐱", "🐱", "🐱", "🐱", "🐶", "🐱", "🐱", "🐱"), 5, "هناك حيوان ليس قطة!", "One friend is not a cat!"),
        OddOneRound(listOf("⭐", "⭐", "🌙", "⭐", "⭐", "⭐", "⭐", "⭐", "⭐"), 2, "من ينير الليل بشكل هلال؟", "Spot the crescent moon!"),
        OddOneRound(listOf("🚗", "🚗", "🚗", "🚗", "🚌", "🚗", "🚗", "🚗", "🚗"), 4, "أين الحافلة الصفراء؟", "Find the yellow bus!"),
        OddOneRound(listOf("🌸", "🌸", "🌸", "🌸", "🌸", "🌸", "🌻", "🌸", "🌸"), 6, "ابحث عن زهرة الشمس!", "Find the sunflower!"),
        OddOneRound(listOf("🐟", "🐟", "🐙", "🐟", "🐟", "🐟", "🐟", "🐟", "🐟"), 2, "من يملك ثماني أذرع؟", "Spot the playful octopus!")
    )

    val patternRounds: List<PatternRound> = listOf(
        PatternRound(listOf("🍎", "🍌", "🍎", "🍌", "❓"), listOf("🍎", "🍇", "🍉"), "🍎", "تفاحة ثم موزة، ماذا يأتي بعد الموزة؟", "Apple then banana, what comes next?"),
        PatternRound(listOf("⭐", "⭐", "🌙", "⭐", "⭐", "❓"), listOf("☀️", "🌙", "⭐"), "🌙", "نجمتان ثم قمر!", "Two stars then a moon!"),
        PatternRound(listOf("🐶", "🐱", "🐶", "🐱", "❓"), listOf("🐶", "🐰", "🐸"), "🐶", "كلب ثم قطة بالتناوب!", "Dog, cat, dog, cat..."),
        PatternRound(listOf("🔵", "🟢", "🟡", "🔵", "🟢", "❓"), listOf("🔴", "🟡", "🔵"), "🟡", "أزرق، أخضر، ثم أصفر!", "Blue, green, then yellow!"),
        PatternRound(listOf("🍓", "🍓", "🍊", "🍓", "🍓", "❓"), listOf("🍊", "🍋", "🍓"), "🍊", "فراولتان ثم برتقالة!", "Two strawberries then an orange!")
    )
}
