package com.example.data

import com.example.ui.theme.*

/**
 * Complete collection of 22 major Prophets' video stories from Adam to Muhammad ﷺ,
 * built with verified Quranic accuracy, real 11-char YouTube video IDs where returned
 * directly by web search (never fabricated!), safe YouTube Kids search launchers,
 * rich story summaries, and 3 age-tiered comprehension quizzes per Prophet.
 */
object ProphetVideoStories {

    val allProphets22: List<VideoStoryItem> = listOf(
        VideoStoryItem(
            id = "vp_adam",
            titleAr = "سيدنا آدم عليه السلام (أول الأنبياء)",
            titleEn = "Prophet Adam (AS) — First Prophet",
            channelName = "نور السير | Noor Al-Siyar (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "RIGDxuEPvJ0",
            youtubeSearchQuery = "قصة سيدنا آدم للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "olive",
            summaryAr = "خلق الله آدم عليه السلام أول البشر بيده ونفخ فيه من روحه وأسكنه وحواء الجنة. وسوس لهما الشيطان فأكلا من الشجرة فتابا واستغفرا ربهما بصدق، فغفر الله لهما وأنزلهما إلى الأرض ليعمرانها بالخير والطاعة.",
            summaryEn = "Allah created Adam (AS), the first human and prophet, and placed him and Hawwa in Paradise. When they slipped, they repented sincerely, and Allah forgave them and sent them to care for the Earth.",
            lessonAr = "التوبة والاستغفار الصادق يمحوان الخطأ ويرجعان القرب من الله.",
            lessonEn = "Sincere repentance always brings Allah's forgiveness.",
            accent = NoorTeal,
            quizzes = listOf(
                VideoQuizQuestion("من هو أول نبي وأول إنسان خلقه الله؟", "Who was the first human and prophet?", listOf("آدم عليه السلام", "نوح عليه السلام", "يوسف عليه السلام"), listOf("Adam (AS)", "Nuh (AS)", "Yusuf (AS)"), 0, 1),
                VideoQuizQuestion("ماذا فعل آدم وحواء بعد الخطأ؟", "What did Adam & Hawwa do after slipping?", listOf("تابا واستغفرا الله بصدق", "كذبا", "هربا"), listOf("Repented sincerely to Allah", "Lied", "Ran"), 0, 2),
                VideoQuizQuestion("ما أعظم درس نتعلمه من قصة سيدنا آدم؟", "Greatest lesson from Prophet Adam's story?", listOf("باب التوبة مفتوح دائماً للصادقين", "اليأس بعد الخطأ", "الكبر"), listOf("Mercy & repentance always remain open", "Despair", "Arrogance"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_idris",
            titleAr = "سيدنا إدريس عليه السلام (العلم والحكمة)",
            titleEn = "Prophet Idris (AS) — Wisdom & Learning",
            channelName = "أولادنا الإسلامية (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "UwR0egTQwsQ",
            youtubeSearchQuery = "قصة سيدنا إدريس للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "sky",
            summaryAr = "كان سيدنا إدريس عليه السلام صديقاً نبياً يحب العلم والعمل بيده ويدعو قومه لعبادة الله وحده وفعل الخير، وكان أول من خط بالقلم ليعلم الناس الكتابة والنافع، فرفعه الله مكاناً علياً.",
            summaryEn = "Prophet Idris (AS) was truthful, wise, and loved learning and teaching people beneficial skills like writing—and Allah raised him to a high station.",
            lessonAr = "حب العلم النافع والصدق والعمل الصالح يرفعان قدر الإنسان.",
            lessonEn = "Seeking beneficial knowledge with truthfulness elevates us.",
            accent = NoorOcean,
            quizzes = listOf(
                VideoQuizQuestion("بماذا اشتهر سيدنا إدريس عليه السلام؟", "What was Prophet Idris known for?", listOf("العلم والصدق والعمل الصالح", "الكسل", "اللعب فقط"), listOf("Knowledge, truth & good deeds", "Laziness", "Play only"), 0, 1),
                VideoQuizQuestion("كيف نقتدي بسيدنا إدريس في حياتنا؟", "How can we follow his example?", listOf("بحب القراءة والتعلم النافع", "بترك الدراسة", "بالغش"), listOf("Loving reading & useful learning", "Skipping study", "Cheating"), 0, 2),
                VideoQuizQuestion("ماذا قال الله عن مكانة سيدنا إدريس في القرآن؟", "What did Allah say about Idris's station?", listOf("ورفعناه مكاناً علياً", "أرسلناه إلى الحوت", "بنى السفينة"), listOf("We raised him to a high station", "Sent to whale", "Built the ark"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_nuh",
            titleAr = "سيدنا نوح عليه السلام (السفينة والصبر)",
            titleEn = "Prophet Nuh (AS) — The Great Ark",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "iXbBS4mNkKY",
            youtubeSearchQuery = "قصة سيدنا نوح والسفينة للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "ark",
            summaryAr = "دعا سيدنا نوح عليه السلام قومه إلى عبادة الله وحده تسعمائة وخمسين سنة بصبر عجيب. أمره الله ببناء سفينة عظيمة فحمل فيها المؤمنين ومن كل زوجين اثنين، ثم نجّاهم الله من الطوفان العظيم.",
            summaryEn = "Prophet Nuh (AS) patiently called his people to worship Allah alone for 950 years. By Allah's command, he built a mighty ark that saved the believers and pairs of animals from the great flood.",
            lessonAr = "الصبر الطويل والثقة بوعد الله نجاة عظيمة.",
            lessonEn = "Patient faith in Allah leads to safety.",
            accent = NoorOceanDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا بنى سيدنا نوح بأمر الله؟", "What did Prophet Nuh build?", listOf("سفينة عظيمة", "قصراً من ذهب", "سيارة"), listOf("A great ark", "Gold palace", "A car"), 0, 1),
                VideoQuizQuestion("ماذا حمل في السفينة؟", "What did he carry on the ark?", listOf("المؤمنين ومن كل زوجين اثنين", "الطعام فقط", "الحجارة"), listOf("Believers & pairs of animals", "Food only", "Stones"), 0, 2),
                VideoQuizQuestion("كم سنة لبث نوح يدعو قومه؟", "How long did Nuh call his people?", listOf("ألف سنة إلا خمسين عاماً (950)", "10 سنوات", "100 سنة"), listOf("950 years", "10 years", "100 years"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_hud",
            titleAr = "سيدنا هود عليه السلام (التواضع وشكر النعمة)",
            titleEn = "Prophet Hud (AS) — Humility & Gratitude",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "Hz-q6oSkMkI",
            youtubeSearchQuery = "قصة سيدنا هود وقوم عاد للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "oasis",
            summaryAr = "أرسل الله هوداً عليه السلام إلى قوم عاد الأقوياء الذين بنوا قصوراً ضخمة وتكبروا. دعاهم للتواضع وعبادة الله وشكر نعمته، فكذّبه القوم ونجّى الله هوداً والمؤمنين برحمته.",
            summaryEn = "Prophet Hud (AS) reminded the mighty people of 'Ad to stay humble, worship Allah alone, and thank Him for His blessings instead of becoming arrogant.",
            lessonAr = "القوة والنعم تحتاج شكراً وتواضعاً لله لا تكبراً.",
            lessonEn = "Strength and blessings call for humility, not arrogance.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("إلى أي قوم أُرسل سيدنا هود؟", "Which people was Hud sent to?", listOf("قوم عاد", "قوم سبأ", "بني إسرائيل"), listOf("People of 'Ad", "Sheba", "Children of Israel"), 0, 1),
                VideoQuizQuestion("ماذا طلب هود من قومه؟", "What did Hud ask them?", listOf("عبادة الله والتواضع", "التكبر بالقصور", "الظلم"), listOf("Worship Allah & be humble", "Boast", "Be unfair"), 0, 2),
                VideoQuizQuestion("من الذي نجّاه الله من العذاب؟", "Whom did Allah save?", listOf("هوداً والمؤمنين الصادقين", "المتكبرين", "الظالمين"), listOf("Hud and the believers", "The arrogant", "Unjust"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_salih",
            titleAr = "سيدنا صالح عليه السلام (ناقة الله)",
            titleEn = "Prophet Salih (AS) — The Miracle Camel",
            channelName = "حواديت الطفل المسلم (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "bBKwWt9FGlU",
            youtubeSearchQuery = "قصة سيدنا صالح وناقة الله للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "oasis",
            summaryAr = "أرسل الله صالحاً عليه السلام إلى قوم ثمود الذين نحتوا بيوتهم في الجبال. أخرج الله لهم معجزة عظيمة وهي الناقة وأمرهم ألا يؤذوها وأن يتركوها تشرب من البئر، فنجّى الله صالحاً والمؤمنين.",
            summaryEn = "Allah sent Salih (AS) to Thamud with the miracle of the she-camel and commanded them never to harm her. Allah saved Salih and the obedient believers.",
            lessonAr = "الرفق بالحيوان واحترام أوامر الله واجب على الجميع.",
            lessonEn = "Respect Allah's signs and never harm His creatures.",
            accent = NoorCoralDark,
            quizzes = listOf(
                VideoQuizQuestion("ما معجزة سيدنا صالح عليه السلام؟", "What was Prophet Salih's miracle?", listOf("ناقة الله", "عصا تتحول لحية", "الريح"), listOf("The she-camel of Allah", "Staff", "Wind"), 0, 1),
                VideoQuizQuestion("ماذا أمرهم صالح بخصوص الناقة؟", "What did he command regarding her?", listOf("ألا يؤذوها ويشربوا بالعدل", "أن يضربوها", "أن يمنعوا ماءها"), listOf("Never harm her & share water fairly", "Hurt her", "Block water"), 0, 2),
                VideoQuizQuestion("إلى أي قوم أُرسل صالح عليه السلام؟", "Which people was Salih sent to?", listOf("ثمود", "عاد", "مدين"), listOf("Thamud", "'Ad", "Madyan"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_ibrahim",
            titleAr = "سيدنا إبراهيم عليه السلام (خليل الله)",
            titleEn = "Prophet Ibrahim (AS) — Friend of Allah",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "Okj5FkrwHes",
            youtubeSearchQuery = "قصة سيدنا إبراهيم للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "sky",
            summaryAr = "تأمّل سيدنا إبراهيم النجوم والقمر والشمس بعقله الذكي فعرف أن الخالق الباقي هو الله وحده! وقف شجاعاً ضد الأصنام فجعل الله النار برداً وسلاماً عليه، ثم بنى مع ابنه إسماعيل الكعبة المشرفة.",
            summaryEn = "Prophet Ibrahim (AS) used calm reflection to recognize Allah alone as Creator. Allah made the fire cool and safe for him, and with his son Ismail he raised the Kaaba.",
            lessonAr = "التفكير المنطقي يقود لمعرفة الله، والله يحمي المتوكلين عليه.",
            lessonEn = "Thoughtful reflection leads to Allah, who protects His faithful servants.",
            accent = NoorLavenderDark,
            quizzes = listOf(
                VideoQuizQuestion("كيف جعل الله النار لسيدنا إبراهيم؟", "How did Allah make the fire for Ibrahim?", listOf("برداً وسلاماً", "أشد حرارة", "دخاناً"), listOf("Cool and peaceful", "Hotter", "Smoke"), 0, 1),
                VideoQuizQuestion("ما البيت العظيم الذي بناه مع إسماعيل؟", "What sacred house did he build with Ismail?", listOf("الكعبة المشرفة", "سفينة", "سداً"), listOf("The Kaaba", "An ark", "A dam"), 0, 2),
                VideoQuizQuestion("ما اللقب العظيم لسيدنا إبراهيم عليه السلام؟", "What is Prophet Ibrahim's honored title?", listOf("خليل الله", "كليم الله", "روح الله"), listOf("Khalilullah (Friend of Allah)", "Kalimullah", "Ruhullah"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_lut",
            titleAr = "سيدنا لوط عليه السلام (حفظ الفطرة والأخلاق)",
            titleEn = "Prophet Lut (AS) — Purity & Truth",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "zB7eYb_Pt5Y",
            youtubeSearchQuery = "قصة سيدنا لوط للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "moon",
            summaryAr = "دعا سيدنا لوط عليه السلام قومه إلى الطهر وحسن الخلق والابتعاد عن السلوكيات السيئة وإكرام الضيف، فنجّاه الله وأهله المؤمنين برحمته.",
            summaryEn = "Prophet Lut (AS) bravely guided his people toward goodness, clean manners, and honoring guests—and Allah protected him and his faithful family.",
            lessonAr = "التمسك بالأخلاق الطيبة والحق حتى لو كثر الخطأ حولنا.",
            lessonEn = "Hold fast to goodness and pure manners.",
            accent = NoorTealDark,
            quizzes = listOf(
                VideoQuizQuestion("إلى ماذا دعا سيدنا لوط قومه؟", "What did Lut call people to?", listOf("الطهر والأخلاق الحسنة", "الظلم", "ترك الضيف"), listOf("Goodness & pure manners", "Injustice", "Ignore guests"), 0, 1),
                VideoQuizQuestion("هل نرضى بالخطأ إذا فعله الآخرون؟", "Should we copy wrong acts?", listOf("لا، نتمسك بالحق والخلق", "نعم دائماً", "لا بأس"), listOf("No, stay true to goodness", "Yes", "Maybe"), 0, 2),
                VideoQuizQuestion("من أنقذ الله في قصة لوط عليه السلام؟", "Whom did Allah save?", listOf("لوطاً والمؤمنين من أهله", "الظالمين", "المنكرين"), listOf("Lut and his believing family", "Unjust", "Deniers"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_ismail",
            titleAr = "سيدنا إسماعيل عليه السلام (زمزم والطاعة)",
            titleEn = "Prophet Ismail (AS) — Zamzam & Obedience",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "dA0oUg3zDX0",
            youtubeSearchQuery = "قصة سيدنا إسماعيل وبئر زمزم للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "oasis",
            summaryAr = "في صحراء مكة الجافة سعت السيدة هاجر بين الصفا والمروة بحثاً عن الماء لطفلها إسماعيل، ففجّر الله بئر زمزم المباركة! وكبر إسماعيل مطيعاً لوالده وربّه وشارك في بناء الكعبة.",
            summaryEn = "In Makkah's valley, Lady Hajar sought water between Safa and Marwa for baby Ismail, and Allah brought forth the blessed Zamzam spring. Ismail grew up obedient and helped raise the Kaaba.",
            lessonAr = "طاعة الوالدين والتوكل على الله يفتحان أبواب الخير المبارك.",
            lessonEn = "Trusting Allah and honoring parents bring endless blessings.",
            accent = NoorOcean,
            quizzes = listOf(
                VideoQuizQuestion("ما البئر المباركة التي فجّرها الله لإسماعيل؟", "What blessed spring appeared for Ismail?", listOf("بئر زمزم", "النيل", "الفرات"), listOf("Zamzam", "Nile", "Euphrates"), 0, 1),
                VideoQuizQuestion("بين أي جبلين سعت السيدة هاجر؟", "Between which hills did Hajar walk?", listOf("الصفا والمروة", "أحد وثور", "سيناء والجودي"), listOf("Safa and Marwa", "Uhud & Thawr", "Sinai & Judi"), 0, 2),
                VideoQuizQuestion("كيف عاون إسماعيل والده إبراهيم؟", "How did Ismail help his father?", listOf("في بناء الكعبة وطاعة الله", "في صيد السمك", "في البقاء نائماً"), listOf("Raising the Kaaba in obedience", "Fishing", "Sleeping"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_ishaq",
            titleAr = "سيدنا إسحاق عليه السلام (البشارة المباركة)",
            titleEn = "Prophet Ishaq (AS) — Blessed Gift",
            channelName = "Anas and the Moon · أنس والقمر (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "ni04BtMz5gs",
            youtubeSearchQuery = "قصة سيدنا إسحاق عليه السلام للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "home",
            summaryAr = "بشّرت الملائكة سيدنا إبراهيم وزوجته سارة بغلام عليم وهو إسحاق عليه السلام بعد طول انتظار وصبر. بارك الله في ذريته فجاء منهم أنبياء كرام كيعقوب ويوسف.",
            summaryEn = "Angels gave Ibrahim and Sarah the glad tidings of a wise son, Ishaq (AS), after long patience—from whom noble prophets like Yaqub and Yusuf came.",
            lessonAr = "الدعاء والصبر يحققان ما يبدو بعيداً بقدرة الله.",
            lessonEn = "With Allah, patience and du'a make wonders come true.",
            accent = NoorRose,
            quizzes = listOf(
                VideoQuizQuestion("من والد سيدنا إسحاق عليه السلام؟", "Who was Prophet Ishaq's father?", listOf("إبراهيم عليه السلام", "موسى عليه السلام", "نوح عليه السلام"), listOf("Ibrahim (AS)", "Musa (AS)", "Nuh (AS)"), 0, 1),
                VideoQuizQuestion("ماذا وصفت الملائكة سيدنا إسحاق؟", "How did angels describe Ishaq?", listOf("بغلام عليم وحكيم", "بقوي فقط", "بغني فقط"), listOf("A wise, knowledgeable boy", "Strong only", "Rich only"), 0, 2),
                VideoQuizQuestion("من ابن إسحاق النبي الكريم؟", "Which prophet was Ishaq's son?", listOf("يعقوب عليه السلام", "صالح عليه السلام", "هود عليه السلام"), listOf("Yaqub (AS)", "Salih (AS)", "Hud (AS)"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_yaqub",
            titleAr = "سيدنا يعقوب عليه السلام (الصبر الجميل)",
            titleEn = "Prophet Yaqub (AS) — Beautiful Patience",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "aTr78p1FdLQ",
            youtubeSearchQuery = "قصة سيدنا يعقوب والصبر الجميل للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "moon",
            summaryAr = "هو إسرائيل عليه السلام والد سيدنا يوسف. رغم حزنه الشديد لفراق ابنه يوسف سنين طويلة لم ييأس أبداً من رحمة الله وقال: «فَصَبْرٌ جَمِيلٌ» حتى جمع الله شمل الأسرة من جديد!",
            summaryEn = "Prophet Yaqub (AS), father of Yusuf, endured years of sorrow without losing hope in Allah's mercy—showing 'beautiful patience' until his family reunited.",
            lessonAr = "الصبر الجميل وحسن الظن بالله يفتحان أبواب الفرج.",
            lessonEn = "Beautiful patience and trust in Allah always bring relief.",
            accent = NoorLavender,
            quizzes = listOf(
                VideoQuizQuestion("من ابن سيدنا يعقوب الحبيب؟", "Who was Yaqub's beloved son?", listOf("يوسف عليه السلام", "نوح عليه السلام", "داود عليه السلام"), listOf("Yusuf (AS)", "Nuh (AS)", "Dawud (AS)"), 0, 1),
                VideoQuizQuestion("ماذا كان يقول يعقوب عند الشدة؟", "What phrase of patience did Yaqub say?", listOf("فصبر جميل", "لا أمل بعد اليوم", "سأغضب"), listOf("Beautiful patience", "No hope", "I'm angry"), 0, 2),
                VideoQuizQuestion("كيف انتهت قصة يعقوب عليه السلام؟", "How did Yaqub's story end?", listOf("جمع الله شملهم وأعاد بصره", "لم يلتقوا أبداً", "غضب من ابنه"), listOf("Reunited joyfully with restored sight", "Never met", "Stayed upset"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_yusuf",
            titleAr = "سيدنا يوسف عليه السلام (أحسن القصص)",
            titleEn = "Prophet Yusuf (AS) — The Best of Stories",
            channelName = "يوميات وفاء احمد wafa Ahmed (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "0yqZ371QMeQ",
            youtubeSearchQuery = "قصة سيدنا يوسف للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "sky",
            summaryAr = "رأى يوسف الصغير أحد عشر كوكباً والشمس والقمر له ساجدين. تحمّل الابتلاء بصبر وأمانة من البئر إلى قصر مصر حتى جعله الله وزيراً أميناً يطعم الناس، وسامح إخوته بعفو جميل!",
            summaryEn = "From a young dreamer to being tested in a well and prison, Prophet Yusuf (AS) stayed honest and patient until becoming Egypt's trusted leader—and forgave his brothers with grace!",
            lessonAr = "الصبر والعفو والأمانة يحولون المحن إلى نجاح عظيم.",
            lessonEn = "Patience, honesty, and forgiveness turn trials into triumph.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("كم كوكباً رأى سيدنا يوسف في منامه؟", "How many stars did Yusuf see in his dream?", listOf("أحد عشر كوكباً", "ثلاثة كواكب", "كوكباً واحداً"), listOf("Eleven stars", "Three stars", "One star"), 0, 1),
                VideoQuizQuestion("كيف عامل يوسف إخوته عندما أصبح عزيز مصر؟", "How did Yusuf treat his brothers?", listOf("سامحهم وعفا عنهم", "عاقبهم بشدة", "طردهم"), listOf("Forgave them generously", "Punished them", "Sent them away"), 0, 2),
                VideoQuizQuestion("ما الاسم الذي وُصفت به سورة يوسف؟", "How is Surah Yusuf described?", listOf("أحسن القصص", "أطول سورة", "أقصر سورة"), listOf("The best of stories", "Longest surah", "Shortest"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_ayyub",
            titleAr = "سيدنا أيوب عليه السلام (آية الصبر)",
            titleEn = "Prophet Ayyub (AS) — Symbol of Patience",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "IZhNzTdfc0Y",
            youtubeSearchQuery = "قصة سيدنا أيوب والصبر للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "ocean",
            summaryAr = "ابتُلي سيدنا أيوب بمرض طويل وفقد ماله، لكنه ظل صابراً شاكراً لله يدعو ربه بأدب ولطف، فاستجاب الله له وأخرج له ماءً بارداً شافياً ورد له صحته وخيره أضعافاً.",
            summaryEn = "Tested with illness and loss for years, Prophet Ayyub (AS) remained thankful and patient—calling on Allah gently until Allah healed him and restored his blessings!",
            lessonAr = "الدعاء بأدب والصبر وقت المرض يفتحان أبواب الشفاء.",
            lessonEn = "Patient gratitude during hardship brings Allah's healing.",
            accent = NoorMeadow,
            quizzes = listOf(
                VideoQuizQuestion("بماذا ضُرب المثل بسيدنا أيوب عليه السلام؟", "What virtue is Ayyub famous for?", listOf("الصبر والشكر عند المرض", "السرعة", "العناد"), listOf("Patience during illness", "Speed", "Stubbornness"), 0, 1),
                VideoQuizQuestion("ماذا شرب واغتسل به فشفاه الله؟", "What healed him by Allah's command?", listOf("ماء بارد من عين أنبعها الله", "دواء من السوق", "عصير"), listOf("Cool healing spring water", "Market syrup", "Juice"), 0, 2),
                VideoQuizQuestion("ماذا نقول إذا زرنا مريضاً؟", "What comforting words do we say to someone sick?", listOf("لا بأس طهور إن شاء الله", "لا تحاول الشفاء", "وداعاً"), listOf("May Allah heal you completely", "Don't try", "Bye"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_shuayb",
            titleAr = "سيدنا شعيب عليه السلام (العدل في الميزان)",
            titleEn = "Prophet Shu'ayb (AS) — Fair Weights",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "k0q-1wNGf34",
            youtubeSearchQuery = "قصة سيدنا شعيب وأصحاب الأيكة للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "lantern",
            summaryAr = "دعا سيدنا شعيب قومه في مدين إلى عبادة الله وإعطاء كل شخص حقه كاملاً دون غش أو نقص في الميزان، فسمّي خطيب الأنبياء لحسن كلامه وعدله.",
            summaryEn = "Prophet Shu'ayb (AS) urged the merchants of Madyan to be honest in business and give fair measure—never cheating anyone.",
            lessonAr = "العدل والأمانة في البيع والشراء واللعب يرضيان الله.",
            lessonEn = "Fairness and honesty in every deal please Allah.",
            accent = NoorCoral,
            quizzes = listOf(
                VideoQuizQuestion("ماذا نهى سيدنا شعيب قومه عنه؟", "What did Shu'ayb warn against?", listOf("الغش وتطفيف الميزان", "مساعدة الفقير", "الصدق"), listOf("Cheating in weights/measures", "Helping poor", "Honesty"), 0, 1),
                VideoQuizQuestion("ما اللقب الذي اشتُهر به شعيب عليه السلام؟", "What title is Shu'ayb known by?", listOf("خطيب الأنبياء", "ذو النون", "الصديق"), listOf("Orator of the Prophets", "Dhun-Nun", "As-Siddiq"), 0, 2),
                VideoQuizQuestion("كيف نطبق درس شعيب مع أصدقائنا؟", "How do we apply Shu'ayb's lesson?", listOf("بالعدل وعدم الغش في اللعب", "بالغش للفوز", "بإخفاء الحق"), listOf("Play fairly without cheating", "Cheat to win", "Hide truth"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_musa",
            titleAr = "سيدنا موسى عليه السلام (كليم الله وشق البحر)",
            titleEn = "Prophet Musa (AS) — Parting the Sea",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "Fdp6OpQZoNM",
            youtubeSearchQuery = "قصة سيدنا موسى كاملة للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "ocean",
            summaryAr = "حفظ الله موسى الرضيع في التابوت باليم حتى ردّه لأمه، ثم أرسله بالحق إلى فرعون الظالم مع معجزة العصا. وحين حُوصِر المؤمنون عند البحر ضربه بعصاه بإذن الله فانشقّ البحر ونجا الجميع!",
            summaryEn = "Allah protected baby Musa in the river, sent him with miraculous signs against Pharaoh, and parted the sea when believers trusted Him completely!",
            lessonAr = "معية الله تحفظ المؤمنين في أصعب اللحظات.",
            lessonEn = "With Allah by your side, no obstacle is impossible.",
            accent = NoorOceanDark,
            quizzes = listOf(
                VideoQuizQuestion("ما المعجزة الكبرى التي نجا بها موسى عند البحر؟", "What miracle saved Musa at the sea?", listOf("انشق البحر طريقاً يابساً", "جاءت طائرات", "نزل ثلج"), listOf("The sea parted dry", "Airplanes came", "Snow fell"), 0, 1),
                VideoQuizQuestion("ما اللقب العظيم لسيدنا موسى؟", "What is Prophet Musa's title?", listOf("كليم الله", "خليل الله", "سيف الله"), listOf("Kalimullah (Spoke to Allah)", "Khalilullah", "Saifullah"), 0, 2),
                VideoQuizQuestion("ماذا قال موسى لقومه حين رأوا البحر أمامهم؟", "What reassured believers at the sea?", listOf("كلا إن معي ربي سيهدين", "سنستسلم", "نهرب"), listOf("No! My Lord is with me, He will guide me", "Give up", "Run"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_harun",
            titleAr = "سيدنا هارون عليه السلام (الأخوة والمساندة)",
            titleEn = "Prophet Harun (AS) — Brotherly Support",
            channelName = "kisas anbiyae (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "01wXQODL0gE",
            youtubeSearchQuery = "قصة سيدنا هارون وموسى للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "oasis",
            summaryAr = "كان سيدنا هارون أخاً فصيحاً لطيفاً لسيدنا موسى عليهما السلام، فساند أخاه في الدعوة إلى الله ودافع عن الحق برفق وحكمة، فكان خير معين لأخيه.",
            summaryEn = "Prophet Harun (AS) stood warmly beside his brother Musa with gentle, eloquent speech—showing the power of loving family teamwork.",
            lessonAr = "الأخوة الصادقة ومساندة الأخ لأخيه قوة ورحمة.",
            lessonEn = "Supporting siblings with kindness strengthens everyone.",
            accent = NoorTeal,
            quizzes = listOf(
                VideoQuizQuestion("من أخو سيدنا هارون عليه السلام؟", "Who was Prophet Harun's brother?", listOf("موسى عليه السلام", "عيسى عليه السلام", "يونس عليه السلام"), listOf("Musa (AS)", "Isa (AS)", "Yunus (AS)"), 0, 1),
                VideoQuizQuestion("كيف ساعد هارون أخاه موسى؟", "How did Harun help Musa?", listOf("بفصاحته ومساندته في الدعوة", "بالشجار", "بالغياب"), listOf("With eloquent speech & support", "Fighting", "Hiding"), 0, 2),
                VideoQuizQuestion("ما القيمة التي نطبقها مع إخوتنا؟", "What value applies with siblings?", listOf("المساندة واللطف والعمل معاً", "الغيرة", "المقاطعة"), listOf("Support, kindness & teamwork", "Jealousy", "Ignoring"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_dawud",
            titleAr = "سيدنا داود عليه السلام (التسبيح والعمل)",
            titleEn = "Prophet Dawud (AS) — Praise & Craft",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "HlFwjwXmN5M",
            youtubeSearchQuery = "قصة سيدنا داود للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "sky",
            summaryAr = "أنعم الله على داود بالملك والصوت العذب في التسبيح حتى كانت الجبال والطير تسبّح معه، وألان له الحديد وكان يعمل بيده ولا يأكل إلا من عمله المبارك.",
            summaryEn = "Allah blessed Dawud (AS) with wisdom, a sweet voice in praising Allah joined by mountains and birds, and skill working iron with his own hands.",
            lessonAr = "العمل بيدنا وكثرة التسبيح يجمعان خير الدنيا والآخرة.",
            lessonEn = "Honest work and remembering Allah bring blessing.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("من كان يسبّح الله مع سيدنا داود؟", "What praised Allah with Dawud?", listOf("الجبال والطير", "السيارات", "السفن"), listOf("Mountains and birds", "Cars", "Ships"), 0, 1),
                VideoQuizQuestion("ما المعدن الذي ألانه الله لداود؟", "What metal did Allah soften for him?", listOf("الحديد", "الزجاج", "الخشب"), listOf("Iron", "Glass", "Wood"), 0, 2),
                VideoQuizQuestion("كيف كان يأكل سيدنا داود؟", "How did Dawud earn his living?", listOf("من عمل يده المبارك", "من سؤال الناس", "بلا عمل"), listOf("From his own hand's work", "Begging", "Idle"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_sulaiman",
            titleAr = "سيدنا سليمان عليه السلام (النملة والهدهد)",
            titleEn = "Prophet Sulaiman (AS) — Ant & Hoopoe",
            channelName = "حواديت الطفل المسلم (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "68tG-si5mLk",
            youtubeSearchQuery = "قصة سيدنا سليمان والنملة والهدهد للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "olive",
            summaryAr = "علّم الله سليمان منطق الطير والنمل، فلما سمع نملة تنصح قومها بالدخول لمساكنهم تبسّم ضاحكاً من قولها وشكر الله! وتفقد طيره فجاءه الهدهد بخبر عظيم من سبأ فدعا أهلها لعبادة الله وحده.",
            summaryEn = "Allah taught Sulaiman (AS) the language of birds and ants. He smiled kindly when an ant warned her colony, thanked Allah humbly, and sent the hoopoe's message of faith to Sheba.",
            lessonAr = "الرحمة حتى بأصغر الكائنات وشكر نعم الله دائماً.",
            lessonEn = "Stay humble, merciful to tiny creatures, and grateful.",
            accent = NoorMeadowDark,
            quizzes = listOf(
                VideoQuizQuestion("ماذا سمع سيدنا سليمان في وادي النمل؟", "What did Sulaiman hear in the valley?", listOf("نملة تحذر النمل ليدخلن مساكنهن", "أسداً يزأر", "سفينة"), listOf("An ant warning her colony", "A roaring lion", "A ship"), 0, 1),
                VideoQuizQuestion("ما الطائر الذي نقل خبر مملكة سبأ؟", "Which bird brought news of Sheba?", listOf("الهدهد", "البطريق", "النعامة"), listOf("The hoopoe", "Penguin", "Ostrich"), 0, 2),
                VideoQuizQuestion("ماذا فعل سليمان بعد أن سمع النملة؟", "How did Sulaiman respond to the ant?", listOf("تبسّم ودعا ربه شاكراً", "لم يهتم", "داس عليها"), listOf("Smiled & thanked Allah gratefully", "Ignored", "Stepped on"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_yunus",
            titleAr = "سيدنا يونس عليه السلام (الحوت والدعاء)",
            titleEn = "Prophet Yunus (AS) — The Whale",
            channelName = "أولادنا الإسلامية (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "bOiU35OqtCk",
            youtubeSearchQuery = "قصة سيدنا يونس والحوت للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "ocean",
            summaryAr = "خرج يونس غاضباً قبل أن يأذن الله فالتقمه الحوت الكبير. في الظلمات الثلاث نادى ربه بالتسبيح: «لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ»، فنجّاه الله وأنبت عليه شجرة يقطين رحمةً به.",
            summaryEn = "Inside the darkness of the whale, Prophet Yunus (AS) turned to Allah with sincere tasbih and repentance—and Allah saved him gently under a healing gourd tree.",
            lessonAr = "الاستغفار والدعاء في الشدة يفتحان باب الفرج من الله.",
            lessonEn = "Remembering Allah in hardship brings rescue and peace.",
            accent = NoorOcean,
            quizzes = listOf(
                VideoQuizQuestion("أين دعا سيدنا يونس عليه السلام ربه؟", "Where did Yunus call upon Allah?", listOf("في بطن الحوت", "في القصر", "فوق جبل"), listOf("Inside the whale", "In a palace", "On a mountain"), 0, 1),
                VideoQuizQuestion("ماذا أنبت الله ليونس بعد خروجه؟", "What plant grew to shade Yunus?", listOf("شجرة يقطين", "نخلة", "وردة"), listOf("A gourd tree", "Palm", "Rose"), 0, 2),
                VideoQuizQuestion("ما الدعاء العظيم الذي قاله يونس؟", "What famous du'a did Yunus recite?", listOf("لا إله إلا أنت سبحانك إني كنت من الظالمين", "حسبي الله فقط", "الحمد لله فقط"), listOf("La ilaha illa Anta Subhanaka inni kuntu minaz-zalimin", "Only Alhamdulillah", "Silence"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_zakariyya",
            titleAr = "سيدنا زكريا عليه السلام (الدعاء الصادق)",
            titleEn = "Prophet Zakariyya (AS) — Gentle Prayer",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "2dV7OHnQWno",
            youtubeSearchQuery = "قصة سيدنا زكريا ويحيى للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "masjid",
            summaryAr = "رعى زكريا عليه السلام السيدة مريم وكان يرى عندها رزقاً طيباً من الله، فدعا ربه خفيةً برقة ويقين أن يرزقه ولداً صالحاً رغم كبر سنّه، فبشّرته الملائكة بسيدنا يحيى!",
            summaryEn = "Seeing Allah's miraculous provision for Maryam, Prophet Zakariyya (AS) prayed quietly with full faith—and Allah gifted him a righteous son, Yahya!",
            lessonAr = "لا نيأس أبداً من الدعاء؛ فالله يسمعنا ويستجيب برحمته.",
            lessonEn = "Never stop praying—Allah hears every quiet du'a.",
            accent = NoorRose,
            quizzes = listOf(
                VideoQuizQuestion("من كفِلَ السيدة مريم واعتنى بها؟", "Who cared for Lady Maryam?", listOf("زكريا عليه السلام", "فرعون", "قارون"), listOf("Zakariyya (AS)", "Pharaoh", "Qarun"), 0, 1),
                VideoQuizQuestion("ماذا رزق الله زكريا بعد دعائه؟", "What son did Allah grant him?", listOf("يحيى عليه السلام", "يونس عليه السلام", "صالح عليه السلام"), listOf("Yahya (AS)", "Yunus (AS)", "Salih (AS)"), 0, 2),
                VideoQuizQuestion("هل يجب أن نرفع صوتنا بالدعاء دائماً؟", "How did Zakariyya make du'a?", listOf("بدعاء خفي هادئ ومخلص", "بالصراخ الشديد", "بعدم الدعاء"), listOf("Quietly with sincere humility", "Shouting", "Never"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_yahya",
            titleAr = "سيدنا يحيى عليه السلام (البر والرحمة)",
            titleEn = "Prophet Yahya (AS) — Kindness to Parents",
            channelName = "Rayhana Kids TV - قناة ريحانة للأطفال (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "zs6XtfVnHoA",
            youtubeSearchQuery = "قصة سيدنا يحيى وبر الوالدين للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "masjid",
            summaryAr = "آتى الله يحيى الحكم وهو صبي صغير، وكان باراً بوالديه لطيفاً رحيماً بالمخلوقات، ولم يكن متجبراً ولا عصياً، فكان قدوة رائعة للأطفال في الأدب والعلم.",
            summaryEn = "Given wisdom even as a young boy, Prophet Yahya (AS) was deeply gentle, loving, and obedient to his parents—a shining role model for children.",
            lessonAr = "بر الوالدين والحنان على الناس صفات الأنبياء منذ الصغر.",
            lessonEn = "Wisdom and kindness to parents shine even in youth.",
            accent = NoorMeadow,
            quizzes = listOf(
                VideoQuizQuestion("كيف كان سيدنا يحيى مع والديه؟", "How was Yahya with his parents?", listOf("باراً مطيعاً لطيفاً", "عصياً", "قاسياً"), listOf("Dutiful, gentle & kind", "Disobedient", "Harsh"), 0, 1),
                VideoQuizQuestion("متى آتى الله يحيى الحكم والحكمة؟", "When was Yahya given wisdom?", listOf("وهو صبي صغير", "بعد أن هرم فقط", "لم يؤته"), listOf("Even as a young boy", "Only old", "Never"), 0, 2),
                VideoQuizQuestion("هل كان يحيى متكبراً؟", "Was Yahya ever arrogant?", listOf("لا، كان حناناً وزاكياً", "نعم كان قاسياً", "أحياناً"), listOf("No, gentle & pure", "Yes", "Sometimes"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_isa",
            titleAr = "سيدنا عيسى عليه السلام (معجزات الرحمة)",
            titleEn = "Prophet Isa (AS) — Miracles of Mercy",
            channelName = "Bilal (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "aRCvOyuCFTo",
            youtubeSearchQuery = "قصة سيدنا عيسى عليه السلام للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "home",
            summaryAr = "وُلد سيدنا عيسى ابن مريم بمعجزة من الله، وتكلم في المهد رضيعاً دفاعاً عن أمه! وكان باراً بوالدته ويشفي المرضى بإذن الله ويدعو الناس لعبادة الله وحده بالرحمة والسلام.",
            summaryEn = "Born miraculously to Maryam, Prophet Isa (AS) spoke as a baby, honored his mother deeply, healed the sick by Allah's leave, and preached peace and worship of Allah alone.",
            lessonAr = "البر بالأم والرحمة بالضعفاء من أسمى تعاليم الله.",
            lessonEn = "Honoring Mom and showing mercy reflect true faith.",
            accent = NoorLavenderDark,
            quizzes = listOf(
                VideoQuizQuestion("ما المعجزة العجيبة حين كان عيسى رضيعاً؟", "What miracle happened when Isa was a baby?", listOf("تكلّم في المهد بإذن الله", "بنى سفينة", "شق البحر"), listOf("Spoke in the cradle", "Built ark", "Parted sea"), 0, 1),
                VideoQuizQuestion("كيف كان سيدنا عيسى مع أمه مريم؟", "How did Isa treat his mother?", listOf("باراً بها رحيماً", "غليظاً", "بعيداً"), listOf("Deeply dutiful & gentle", "Harsh", "Distant"), 0, 2),
                VideoQuizQuestion("بإذن من كان عيسى يشفي المرضى؟", "By whose permission did Isa heal?", listOf("بإذن الله تعالى", "بقوته وحده", "بالسحر"), listOf("By Allah's permission", "Alone", "Magic"), 0, 3)
            )
        ),
        VideoStoryItem(
            id = "vp_muhammad",
            titleAr = "نبينا محمد ﷺ (عام الفيل والصدق والأمانة)",
            titleEn = "Prophet Muhammad ﷺ — Year of the Elephant",
            channelName = "عالَم زادي • Zadi World (بدون موسيقى)",
            category = VideoStoryCategory.PROPHETS,
            youtubeVideoId = "TG0LnEwCqJY",
            youtubeSearchQuery = "قصة أصحاب الفيل ومولد النبي محمد للأطفال كرتون",
            durationLabelAr = "قصة نبي • فيديو",
            durationLabelEn = "Prophet Video",
            sceneKey = "masjid",
            summaryAr = "حفظ الله الكعبة عام الفيل بطيور أبابيل! وفي ذلك العام المبارك وُلد خاتم الأنبياء محمد ﷺ، ونشأ يتيماً كريماً عُرف بين قومه قبل النبوة بـ «الصادق الأمين»، وأرسله الله رحمة للعالمين.",
            summaryEn = "Allah protected the Kaaba in the Year of the Elephant, when Prophet Muhammad ﷺ was born. Known to all as As-Sadiq Al-Amin (Truthful & Trustworthy), he was sent as a mercy to all worlds.",
            lessonAr = "نحب نبينا ﷺ ونقتدي بصدقه وأمانته ورحمته ونكثر من الصلاة عليه.",
            lessonEn = "Follow our beloved Prophet's honesty, trust, and mercy.",
            accent = NoorGoldDark,
            quizzes = listOf(
                VideoQuizQuestion("كيف حمى الله الكعبة من أصحاب الفيل؟", "How did Allah protect the Kaaba?", listOf("بطيور أبابيل", "بجيش ضخم", "ببحر"), listOf("Flocks of birds (Ababil)", "Army", "Ocean"), 0, 1),
                VideoQuizQuestion("بماذا عُرف نبينا محمد ﷺ بين الناس؟", "What was Prophet Muhammad ﷺ known as?", listOf("الصادق الأمين", "الشاعر", "التاجر فقط"), listOf("The Truthful & Trustworthy", "Poet", "Merchant only"), 0, 2),
                VideoQuizQuestion("ماذا نقول كلما سمعنا اسم النبي ﷺ؟", "What do we say upon hearing his name?", listOf("صلى الله عليه وسلم", "صباح الخير", "لا شيء"), listOf("Salla Allahu alayhi wa sallam", "Good morning", "Nothing"), 0, 3)
            )
        )
    )
}
