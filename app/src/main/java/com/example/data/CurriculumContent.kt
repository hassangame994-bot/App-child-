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
            id = "story_seed",
            titleAr = "البذرة الشجاعة",
            titleEn = "The Brave Little Seed",
            subtitleAr = "قصة عن الصبر والنمو",
            subtitleEn = "A tale of patience & growth",
            durationMin = 3,
            categoryAr = "طبيعة",
            categoryEn = "Nature",
            coverRes = R.drawable.img_story_seed_1798530606404,
            accent = NoorMeadow,
            pages = listOf(
                StoryPage(
                    textAr = "في حديقة مشمسة، نامت بذرة صغيرة تحت التربة الدافئة تحلم أن ترى السماء الزرقاء.",
                    textEn = "In a sunny garden, a tiny seed rested under warm soil, dreaming of the bright blue sky.",
                    emojiOverlay = "🌱",
                    tintColor = NoorSoftMint
                ),
                StoryPage(
                    textAr = "زَارتها قطرات المطر اللطيفة وقالت لها: لا تخافي، اشربي من مائي واستعدي لتكبري!",
                    textEn = "Gentle raindrops visited and whispered: Sip our water, little friend, and get ready to grow!",
                    emojiOverlay = "🌧️",
                    tintColor = NoorSoftSky
                ),
                StoryPage(
                    textAr = "مدّت البذرة ورقتيها الخضراوين نحو الشمس الذهبية، ففرحت الفراشات وحيّتها بابتسامة.",
                    textEn = "The sprout stretched two happy green leaves toward the golden sun while butterflies danced around.",
                    emojiOverlay = "🦋",
                    tintColor = NoorSoftLemon
                ),
                StoryPage(
                    textAr = "تعلّمت البذرة أن كل خطوة صغيرة بالصبر والتعلّم تصنع معجزة جميلة.",
                    textEn = "The brave seed learned that every small, patient step helps something wonderful bloom.",
                    emojiOverlay = "🌻",
                    tintColor = NoorSoftPeach
                )
            ),
            quizQuestionAr = "ماذا ساعد البذرة الصغيرة على النمو؟",
            quizQuestionEn = "What helped the little seed grow?",
            quizOptionsAr = listOf("الماء وضوء الشمس", "اللعب بالتلفاز", "الظلام الدائم"),
            quizOptionsEn = listOf("Water & sunlight", "Watching TV", "Staying in the dark"),
            correctOptionIndex = 0
        ),
        StoryBook(
            id = "story_space",
            titleAr = "رحلة إلى النجوم",
            titleEn = "Starry Night Journey",
            subtitleAr = "مغامرة بين الكواكب",
            subtitleEn = "An adventure among planets",
            durationMin = 4,
            categoryAr = "علوم",
            categoryEn = "Science",
            coverRes = R.drawable.img_story_space_1798530606475,
            accent = NoorLavender,
            pages = listOf(
                StoryPage(
                    textAr = "في مساء هادئ، ركب كريم صاروخه الوردي الصغير وانطلق نحو القمر المبتسم.",
                    textEn = "One quiet evening, Karim hopped into his cozy coral rocket and zoomed toward the smiling moon.",
                    emojiOverlay = "🚀",
                    tintColor = NoorSoftLavender
                ),
                StoryPage(
                    textAr = "مرّ بجانب كوكب زحل ذي الحلقات الملوّنة ولوّح له بيده بسعادة.",
                    textEn = "He waved happily at a pastel ringed planet spinning gracefully like a glowing toy top.",
                    emojiOverlay = "🪐",
                    tintColor = NoorSoftSky
                ),
                StoryPage(
                    textAr = "عدّ النجوم الذهبية المتلألئة: واحدة، اثنتان، ثلاث، أربع، خمس نجوم!",
                    textEn = "He counted twinkling golden stars: one, two, three, four, five glowing lights in the night!",
                    emojiOverlay = "⭐",
                    tintColor = NoorSoftLemon
                ),
                StoryPage(
                    textAr = "ثم عاد إلى سريره الدافئ وهو يحلم بأن يصبح مستكشفاً كبيراً للعلوم.",
                    textEn = "Then he drifted softly back home, dreaming of becoming a curious space explorer.",
                    emojiOverlay = "🌙",
                    tintColor = NoorSoftMint
                )
            ),
            quizQuestionAr = "إلى أين انطلق كريم بصاروخه؟",
            quizQuestionEn = "Where did Karim fly in his rocket?",
            quizOptionsAr = listOf("نحو القمر والنجوم", "إلى قاع البحر", "تحت السرير"),
            quizOptionsEn = listOf("To the moon & stars", "Under the ocean", "Under the bed"),
            correctOptionIndex = 0
        ),
        StoryBook(
            id = "story_rabbit",
            titleAr = "الأرنب الكريم",
            titleEn = "The Kind Little Rabbit",
            subtitleAr = "قصة عن الكرم والمحبة",
            subtitleEn = "A story of kindness & sharing",
            durationMin = 3,
            categoryAr = "قيم",
            categoryEn = "Values",
            coverRes = R.drawable.img_story_rabbit_1798530606560,
            accent = NoorCoral,
            pages = listOf(
                StoryPage(
                    textAr = "وجد الأرنب الصغير سلة مليئة بالتفاح الأحمر اللذيذ تحت شجرة مزهرة.",
                    textEn = "A fluffy little rabbit discovered a basket of shiny red apples under a blooming tree.",
                    emojiOverlay = "🧺",
                    tintColor = NoorSoftPeach
                ),
                StoryPage(
                    textAr = "جاء الثعلب الصغير جائعاً، فابتسم الأرنب وقدّم له تفاحة شهية فوراً.",
                    textEn = "When a tiny fox arrived looking hungry, the rabbit smiled and shared a sweet apple right away.",
                    emojiOverlay = "🦊",
                    tintColor = NoorSoftLemon
                ),
                StoryPage(
                    textAr = "وقف العصفور الأزرق فوق السلة وغنّى لهما أجمل ألحان الصداقة.",
                    textEn = "A cheerful bluebird perched on the basket and sang the happiest song of friendship.",
                    emojiOverlay = "🐦",
                    tintColor = NoorSoftSky
                ),
                StoryPage(
                    textAr = "اكتشف الأصدقاء أن الطعام يصبح ألذ كثيراً عندما نتشاركه معاً!",
                    textEn = "The friends learned that every treat tastes twice as sweet when we share it together!",
                    emojiOverlay = "💖",
                    tintColor = NoorSoftMint
                )
            ),
            quizQuestionAr = "ماذا فعل الأرنب بسلة التفاح؟",
            quizQuestionEn = "What did the rabbit do with the apples?",
            quizOptionsAr = listOf("شاركها مع أصدقائه", "خبأها بعيداً", "تركها في الطريق"),
            quizOptionsEn = listOf("Shared them with friends", "Hid them away", "Left them behind"),
            correctOptionIndex = 0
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
