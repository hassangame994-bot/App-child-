package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.core.NasheedTrack

data class WordPhotoPair(
    val primaryUrl: String,
    val alternateUrl: String
)

data class WordEducationalVideo(
    val youtubeVideoId: String,
    val titleAr: String,
    val titleEn: String,
    val channelName: String
)

/**
 * Verified catalog of real wildlife/object/landmark photographs (primary + visibly distinct alternate photos),
 * zero-music ("بدون موسيقى") Arabic/English alphabet audio tracks from Archive.org & YouTube,
 * phonetic letter sound cues, and educational word cartoons (oEmbed-verified).
 */
object RealWordMediaCatalog {

    val photoPairs: Map<String, WordPhotoPair> = mapOf(
        "lion" to WordPhotoPair(
            "https://static.inaturalist.org/photos/378931921/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/62738921/medium.jpeg"
        ),
        "duck" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/10826265/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/19738755/medium.jpg"
        ),
        "apple" to WordPhotoPair(
            "https://static.inaturalist.org/photos/92189849/medium.jpg",
            "https://static.inaturalist.org/photos/700021422/medium.jpg"
        ),
        "fox" to WordPhotoPair(
            "https://static.inaturalist.org/photos/153063583/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/349051405/medium.jpeg"
        ),
        "camel" to WordPhotoPair(
            "https://static.inaturalist.org/photos/254331474/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/105974064/medium.jpg"
        ),
        "horse" to WordPhotoPair(
            "https://static.inaturalist.org/photos/21941466/medium.jpg",
            "https://static.inaturalist.org/photos/235119773/medium.jpeg"
        ),
        "sheep" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/632127409/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/586324817/medium.jpg"
        ),
        "bear" to WordPhotoPair(
            "https://static.inaturalist.org/photos/230358710/medium.jpeg",
            "https://static.inaturalist.org/photos/194011319/medium.jpg"
        ),
        "pomegranate" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/303553648/medium.jpg",
            "https://static.inaturalist.org/photos/75724412/medium.jpeg"
        ),
        "fish" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/10288037/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/6466409/medium.jpg"
        ),
        "sun" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/83/The_Sun_in_white_light.jpg/330px-The_Sun_in_white_light.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ea/Spring_Lake%2C_New_Jersey_Beach_at_Sunrise.jpg/330px-Spring_Lake%2C_New_Jersey_Beach_at_Sunrise.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "bird" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/212832926/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/116497227/medium.jpg"
        ),
        "butterfly" to WordPhotoPair(
            "https://static.inaturalist.org/photos/345693191/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/25328482/medium.jpg"
        ),
        "moon" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e1/FullMoon2010.jpg/330px-FullMoon2010.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4a/FullMoon2020.jpg/330px-FullMoon2020.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "lemon" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/460777736/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/648262116/medium.jpg"
        ),
        "banana" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/9171603/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/139530677/medium.jpeg"
        ),
        "bee" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/51893828/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/883733/medium.jpg"
        ),
        "rose" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/12008956/medium.jpg",
            "https://static.inaturalist.org/photos/282911149/medium.jpg"
        ),
        "cat" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/28155883/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/79420032/medium.jpg"
        ),
        "dog" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/86628364/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/361230562/medium.jpg"
        ),
        "elephant" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/172043765/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/12833226/medium.jpeg"
        ),
        "giraffe" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/357193977/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/577657323/medium.jpg"
        ),
        "house" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/12/Country_cottage%2C_Inch_Island_-_geograph.org.uk_-_3951065_%28cropped%29.jpg/330px-Country_cottage%2C_Inch_Island_-_geograph.org.uk_-_3951065_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d7/Dornstetten-p01_crop.JPG/330px-Dornstetten-p01_crop.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "owl" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/35240981/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/620604941/medium.jpg"
        ),
        "rabbit" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/137362674/medium.jpg",
            "https://static.inaturalist.org/photos/120207186/medium.jpg"
        ),
        "star" to WordPhotoPair(
            "https://images-assets.nasa.gov/image/PIA14102/PIA14102~medium.jpg",
            "https://images-assets.nasa.gov/image/GSFC_20171208_Archive_e000191/GSFC_20171208_Archive_e000191~medium.jpg"
        ),
        "tree" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/244362179/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/191501549/medium.jpeg"
        ),
        "whale" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/9546223/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/248411212/medium.jpg"
        ),
        "panda" to WordPhotoPair(
            "https://static.inaturalist.org/photos/41712282/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/314919273/medium.jpeg"
        ),
        "water" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ea/Spring_Lake%2C_New_Jersey_Beach_at_Sunrise.jpg/330px-Spring_Lake%2C_New_Jersey_Beach_at_Sunrise.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/10288037/medium.jpeg"
        ),
        "masjid" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0c/Masjid_Nabawi_The_Prophet%27s_Mosque%2C_Madina.jpg/330px-Masjid_Nabawi_The_Prophet%27s_Mosque%2C_Madina.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/03/Istanbul_%2834223582516%29_%28cropped%29.jpg/330px-Istanbul_%2834223582516%29_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "kaaba" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/89/The_Ka%27ba%2C_Great_Mosque_of_Mecca%2C_Saudi_Arabia_%284%29.jpg/330px-The_Ka%27ba%2C_Great_Mosque_of_Mecca%2C_Saudi_Arabia_%284%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b8/Edited_Great_Mosque_of_Mecca1_5-2019-ccsa4.0_%28cropped%29.jpg/330px-Edited_Great_Mosque_of_Mecca1_5-2019-ccsa4.0_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "book" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a3/SanDiegoCityCollegeLearningResource_-_bookshelf.jpg/330px-SanDiegoCityCollegeLearningResource_-_bookshelf.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0c/Masjid_Nabawi_The_Prophet%27s_Mosque%2C_Madina.jpg/330px-Masjid_Nabawi_The_Prophet%27s_Mosque%2C_Madina.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "date_palm" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/519477286/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/707125534/medium.jpg"
        ),
        "rooster" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/339115169/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/277353770/medium.jpeg"
        ),
        "gazelle" to WordPhotoPair(
            "https://static.inaturalist.org/photos/622341845/medium.jpg",
            "https://static.inaturalist.org/photos/10599726/medium.jpg"
        ),
        "wolf" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/3272959/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/29518371/medium.jpeg"
        ),
        "falcon" to WordPhotoPair(
            "https://static.inaturalist.org/photos/32684307/medium.jpg",
            "https://static.inaturalist.org/photos/11180310/medium.jpg"
        ),
        "peacock" to WordPhotoPair(
            "https://static.inaturalist.org/photos/28617120/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/17606614/medium.png"
        ),
        "watermelon" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/743392580/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/156132462/medium.jpeg"
        ),
        "strawberry" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/259274948/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/27521590/medium.jpeg"
        ),
        "frog" to WordPhotoPair(
            "https://static.inaturalist.org/photos/400210845/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/483785185/medium.jpg"
        ),
        "turtle" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/29004271/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/17789127/medium.jpg"
        ),
        "grape" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/199384152/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/687408148/medium.jpg"
        ),
        "orange" to WordPhotoPair(
            "https://static.inaturalist.org/photos/113251835/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/105995328/medium.jpeg"
        ),
        "dolphin" to WordPhotoPair(
            "https://static.inaturalist.org/photos/67380747/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/9280144/medium.jpeg"
        ),
        "penguin" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/454470872/medium.jpeg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/6000054/medium.jpg"
        ),
        "swan" to WordPhotoPair(
            "https://static.inaturalist.org/photos/631863687/medium.jpg",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/253529360/medium.jpg"
        ),
        "train" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/50/%D0%9F%D0%BE%D0%B5%D0%B7%D0%B4_%D0%BD%D0%B0_%D1%84%D0%BE%D0%BD%D0%B5_%D0%B3%D0%BE%D1%80%D1%8B_%D0%A8%D0%B0%D1%82%D1%80%D0%B8%D1%89%D0%B5._%D0%92%D0%BE%D1%80%D0%BE%D0%BD%D0%B5%D0%B6%D1%81%D0%BA%D0%B0%D1%8F_%D0%BE%D0%B1%D0%BB%D0%B0%D1%81%D1%82%D1%8C.jpg/330px-%D0%9F%D0%BE%D0%B5%D0%B7%D0%B4_%D0%BD%D0%B0_%D1%84%D0%BE%D0%BD%D0%B5_%D0%B3%D0%BE%D1%80%D1%8B_%D0%A8%D0%B0%D1%82%D1%80%D0%B8%D1%89%D0%B5._%D0%92%D0%BE%D1%80%D0%BE%D0%BD%D0%B5%D0%B6%D1%81%D0%BA%D0%B0%D1%8F_%D0%BE%D0%B1%D0%BB%D0%B0%D1%81%D1%82%D1%8C.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f1/Amtrak_Northeast_Regional_at_Odenton.jpg/330px-Amtrak_Northeast_Regional_at_Odenton.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "ship" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5c/John_C._Munro_off_Hong_Kong.jpg/330px-John_C._Munro_off_Hong_Kong.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/30/Containerterminal_Altenwerder_%28Hamburg-Altenwerder%29.Iris_Bolten.4.phb.ajb.jpg/330px-Containerterminal_Altenwerder_%28Hamburg-Altenwerder%29.Iris_Bolten.4.phb.ajb.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "car" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b4/White_Toyota_Corolla_sedan_in_San_Jose_California_dllu.jpg/330px-White_Toyota_Corolla_sedan_in_San_Jose_California_dllu.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://api.openverse.org/v1/images/c6b0047e-f233-4368-b246-06ba785efd83/thumb/"
        )
    )

    private val aliasMap: Map<String, String> = mapOf(
        "🦁" to "lion", "أسد" to "lion", "أَسَدٌ" to "lion",
        "🦆" to "duck", "بطة" to "duck",
        "🍎" to "apple", "تفاحة" to "apple", "تُفَّاحَةٌ" to "apple",
        "🦊" to "fox", "ثعلب" to "fox",
        "🐪" to "camel", "جمل" to "camel",
        "🐴" to "horse", "حصان" to "horse",
        "🐑" to "sheep", "خروف" to "sheep",
        "🐻" to "bear", "دب" to "bear",
        "🌺" to "pomegranate", "رمان" to "pomegranate",
        "🐟" to "fish", "سمكة" to "fish", "سَمَكَةٌ" to "fish", "سمك" to "fish",
        "☀️" to "sun", "شمس" to "sun", "شَمْسٌ" to "sun",
        "🐦" to "bird", "عصفور" to "bird",
        "🦋" to "butterfly", "فراشة" to "butterfly", "فَرَاشَةٌ" to "butterfly",
        "🌙" to "moon", "قمر" to "moon", "قَمَرٌ" to "moon", "هِلَالٌ" to "moon",
        "🍋" to "lemon", "ليمون" to "lemon",
        "🍌" to "banana", "موز" to "banana", "مَوْزَةٌ" to "banana",
        "🐝" to "bee", "نحلة" to "bee", "نَحْلَةٌ" to "bee", "عَسَلٌ" to "bee",
        "🌸" to "rose", "flower" to "rose", "وردة" to "rose", "وَرْدَةٌ" to "rose", "زَيْتُونٌ" to "tree",
        "🐱" to "cat", "قطة" to "cat",
        "🐶" to "dog", "كلب" to "dog",
        "🐘" to "elephant", "فيل" to "elephant",
        "🦒" to "giraffe", "زرافة" to "giraffe",
        "🏡" to "house", "منزل" to "house", "بيت" to "house",
        "🦉" to "owl", "بومة" to "owl", "بُومَةٌ" to "owl",
        "🐰" to "rabbit", "أرنب" to "rabbit", "أَرْنَبٌ" to "rabbit",
        "⭐" to "star", "نجمة" to "star", "نَجْمَةٌ" to "star", "فَانُوسٌ" to "lantern",
        "🌳" to "tree", "leaf" to "tree", "شجرة" to "tree", "وَرَقَةُ شَجَرٍ" to "tree", "حَدِيقَةٌ" to "garden",
        "🐋" to "whale", "حوت" to "whale", "حُوتٌ" to "whale",
        "🐼" to "panda", "باندا" to "panda", "بَانْدَا" to "panda",
        "💧" to "water", "droplet" to "water", "ماء" to "water", "مَاءٌ" to "water", "قَطْرَةُ مَاءٍ" to "water", "بَحْرٌ" to "ocean",
        "planet" to "space", "🚀" to "velocity", "rocket" to "velocity", "كَوْكَبٌ" to "space", "سَحَابَةٌ" to "rain",
        "heart" to "mercy", "مَامَا" to "family", "بَابَا" to "family", "قَلْبٌ رَحِيمٌ" to "mercy",
        "تَمْرٌ" to "date_palm", "الْأَمَانَةُ" to "trustworthiness", "الصَّبْرُ" to "patience", "الشَّجَاعَةُ" to "courage", "التَّعَاوُنُ" to "teamwork"
    )

    private val bundledDrawables: Map<String, Int> = mapOf(
        // 5 dedicated newly generated storybook word assets
        "book" to R.drawable.img_word_quran_book_1798620981484,
        "knowledge" to R.drawable.img_story_science_discovery_1798621924780,
        "reflection" to R.drawable.img_word_quran_book_1798620981484,
        "library" to R.drawable.img_word_quran_book_1798620981484,
        "mastery" to R.drawable.img_word_graduation_trophy_1798620981763,
        "water" to R.drawable.img_word_clear_water_1798620981159,
        "zamzam" to R.drawable.img_story_zamzam_oasis_1798621924037,
        "rain" to R.drawable.img_word_clear_water_1798620981159,
        "vapor" to R.drawable.img_word_clear_water_1798620981159,
        "wudu" to R.drawable.img_story_zamzam_oasis_1798621924037,
        "conservation" to R.drawable.img_word_clear_water_1798620981159,
        "amphibian" to R.drawable.img_word_clear_water_1798620981159,
        "kaaba" to R.drawable.img_word_kaaba_makkah_1798620981327,
        "sanctuary" to R.drawable.img_word_kaaba_makkah_1798620981327,
        "pilgrimage" to R.drawable.img_word_kaaba_makkah_1798620981327,
        "unity" to R.drawable.img_word_kaaba_makkah_1798620981327,
        "earth" to R.drawable.img_word_earth_nature_1798620981922,
        "ecosystem" to R.drawable.img_word_earth_nature_1798620981922,
        "habitat" to R.drawable.img_word_earth_nature_1798620981922,
        "recycling" to R.drawable.img_word_earth_nature_1798620981922,
        "graduation" to R.drawable.img_word_graduation_trophy_1798620981763,
        "achievement" to R.drawable.img_word_graduation_trophy_1798620981763,
        // 5 new luminous gouache scenes replacing generic circular icons & breaking repetition
        "ant" to R.drawable.img_story_ant_hoopoe_1798621922605,
        "hoopoe" to R.drawable.img_story_ant_hoopoe_1798621922605,
        "flock" to R.drawable.img_story_ant_hoopoe_1798621922605,
        "migration" to R.drawable.img_story_ant_hoopoe_1798621922605,
        "wings" to R.drawable.img_story_ant_hoopoe_1798621922605,
        "pathway" to R.drawable.img_story_ant_hoopoe_1798621922605,
        "fresh_dates" to R.drawable.img_story_zamzam_oasis_1798621924037,
        "she_camel" to R.drawable.img_story_desert_oasis_1798535143993,
        "sunrise" to R.drawable.img_story_zamzam_oasis_1798621924037,
        "early_rising" to R.drawable.img_story_zamzam_oasis_1798621924037,
        "desert" to R.drawable.img_story_zamzam_oasis_1798621924037,
        "dawn" to R.drawable.img_story_desert_oasis_1798535143993,
        "family" to R.drawable.img_story_kind_family_1798621924695,
        "honesty" to R.drawable.img_story_kind_family_1798621924695,
        "generosity" to R.drawable.img_story_kind_family_1798621924695,
        "teamwork" to R.drawable.img_story_kind_family_1798621924695,
        "hospitality" to R.drawable.img_story_kind_family_1798621924695,
        "kindness" to R.drawable.img_story_kind_family_1798621924695,
        "caring" to R.drawable.img_story_kind_family_1798621924695,
        "greeting" to R.drawable.img_story_kind_family_1798621924695,
        "gratitude" to R.drawable.img_story_kind_family_1798621924695,
        "neighbor" to R.drawable.img_story_kind_family_1798621924695,
        "fruit_basket" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "harvest" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "breakfast" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "vitamins" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "nutrients" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "citrus" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "cluster" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "botany" to R.drawable.img_story_pomegranate_orchard_1798621925848,
        "pen" to R.drawable.img_story_science_discovery_1798621924780,
        "compass" to R.drawable.img_story_science_discovery_1798621924780,
        "experiment" to R.drawable.img_story_science_discovery_1798621924780,
        "gravity" to R.drawable.img_story_science_discovery_1798621924780,
        "spectrum" to R.drawable.img_story_science_discovery_1798621924780,
        "creativity" to R.drawable.img_story_science_discovery_1798621924780,
        "intelligence" to R.drawable.img_story_science_discovery_1798621924780,
        "wonder" to R.drawable.img_story_science_discovery_1798621924780,
        "wisdom" to R.drawable.img_story_science_discovery_1798621924780,
        "cleverness" to R.drawable.img_story_science_discovery_1798621924780,
        // Cohesive pre-bundled storybook artwork for offline-guaranteed core words & scenes
        "masjid" to R.drawable.img_story_kind_bird_masjid_1798534666973,
        "mihrab" to R.drawable.img_story_kind_bird_masjid_1798534666973,
        "serenity" to R.drawable.img_story_kind_bird_masjid_1798534666973,
        "moon" to R.drawable.img_story_bedtime_moon_1798534667656,
        "crescent" to R.drawable.img_story_bedtime_moon_1798534667656,
        "night" to R.drawable.img_story_bedtime_moon_1798534667656,
        "calendar" to R.drawable.img_story_bedtime_moon_1798534667656,
        "hibernation" to R.drawable.img_story_bedtime_moon_1798534667656,
        "house" to R.drawable.img_story_home_bismillah_1798534666162,
        "pillar" to R.drawable.img_story_home_bismillah_1798534666162,
        "ark" to R.drawable.img_story_noah_ark_1798535141809,
        "garden" to R.drawable.img_story_olive_garden_1798535143138,
        "forest" to R.drawable.img_story_olive_garden_1798535143138,
        "fresh_air" to R.drawable.img_story_olive_garden_1798535143138,
        "bamboo" to R.drawable.img_story_olive_garden_1798535143138,
        "season" to R.drawable.img_story_olive_garden_1798535143138,
        "light" to R.drawable.img_story_lantern_honesty_1798534666887,
        "radiance" to R.drawable.img_story_lantern_honesty_1798534666887,
        "patience" to R.drawable.img_story_lantern_honesty_1798534666887,
        "seed" to R.drawable.img_story_seed_1798530606404,
        "shade_plant" to R.drawable.img_story_seed_1798530606404,
        "nectar" to R.drawable.img_story_seed_1798530606404,
        "space" to R.drawable.img_story_space_1798530606475,
        "planet" to R.drawable.img_story_space_1798530606475,
        "galaxy" to R.drawable.img_story_space_1798530606475,
        "star" to R.drawable.img_story_starry_sky_1798535142159,
        "vision" to R.drawable.img_story_starry_sky_1798535142159,
        "ocean" to R.drawable.img_story_whale_ocean_1798535143952,
        "sea" to R.drawable.img_story_whale_ocean_1798535143952,
        "deep_sea" to R.drawable.img_story_whale_ocean_1798535143952,
        "flood" to R.drawable.img_story_whale_ocean_1798535143952,
        "coral_reef" to R.drawable.img_story_whale_ocean_1798535143952
    )

    @DrawableRes
    fun bundledDrawableRes(keyOrCode: String): Int? {
        val trimmed = keyOrCode.trim()
        val lower = trimmed.lowercase()
        bundledDrawables[lower]?.let { return it }
        val alias = aliasMap[trimmed] ?: aliasMap[lower]
        return if (alias != null) bundledDrawables[alias] else null
    }

    fun canonicalKeyOrNull(keyOrCode: String): String? {
        val trimmed = keyOrCode.trim()
        if (trimmed in photoPairs) return trimmed
        val lower = trimmed.lowercase()
        if (lower in photoPairs) return lower
        val aliased = aliasMap[trimmed] ?: aliasMap[lower]
        if (aliased != null && aliased in photoPairs) return aliased
        return null
    }

    fun hasVisualMatch(keyOrCode: String): Boolean {
        val trimmed = keyOrCode.trim()
        val lower = trimmed.lowercase()
        if (bundledDrawableRes(trimmed) != null) return true
        if (canonicalKeyOrNull(trimmed) != null) return true
        if (com.example.ui.components.ConceptArtLibrary.specOrNull(lower) != null) return true
        val aliased = aliasMap[trimmed] ?: aliasMap[lower]
        if (aliased != null && com.example.ui.components.ConceptArtLibrary.specOrNull(aliased) != null) return true
        return false
    }

    fun canonicalAlias(keyOrCode: String): String {
        val trimmed = keyOrCode.trim()
        val lower = trimmed.lowercase()
        return aliasMap[trimmed] ?: aliasMap[lower] ?: lower
    }

    fun canonicalKey(keyOrCode: String): String =
        canonicalKeyOrNull(keyOrCode) ?: "lion"

    fun resolvePhotoPair(keyOrCode: String, fallbackCode: String = "lion"): WordPhotoPair {
        val key = canonicalKeyOrNull(keyOrCode) ?: canonicalKeyOrNull(fallbackCode) ?: "lion"
        return photoPairs[key] ?: photoPairs.getValue("lion")
    }

    fun allBannedUrlSubstrings(): List<String> = listOf(
        "Gutenberg_Bible",
        "PIA24536",
        "PIA24531"
    )

    fun soundCueAr(symbolOrId: String): String = when (symbolOrId) {
        "أ", "ar_alif" -> "أَ"
        "ب", "ar_ba" -> "بَ"
        "ت", "ar_ta" -> "تَ"
        "ث", "ar_tha" -> "ثَ"
        "ج", "ar_jim" -> "جَ"
        "ح", "ar_ha" -> "حَ"
        "خ", "ar_kha" -> "خَ"
        "د", "ar_dal" -> "دَ"
        "ر", "ar_ra" -> "رَ"
        "س", "ar_sin" -> "سَ"
        "ش", "ar_shin" -> "شَ"
        "ع", "ar_ain" -> "عَ"
        "ف", "ar_fa" -> "فَ"
        "ق", "ar_qaf" -> "قَ"
        "ل", "ar_lam" -> "لَ"
        "م", "ar_mim" -> "مَ"
        "ن", "ar_nun" -> "نَ"
        "و", "ar_waw" -> "وَ"
        else -> symbolOrId
    }

    fun soundCueEn(symbolOrId: String): String = when (symbolOrId.uppercase()) {
        "A", "EN_A" -> "ah"
        "B", "EN_B" -> "buh"
        "C", "EN_C" -> "kuh"
        "D", "EN_D" -> "duh"
        "E", "EN_E" -> "eh"
        "F", "EN_F" -> "fuh"
        "G", "EN_G" -> "juh"
        "H", "EN_H" -> "huh"
        "L", "EN_L" -> "luh"
        "M", "EN_M" -> "muh"
        "O", "EN_O" -> "aw"
        "R", "EN_R" -> "ruh"
        "S", "EN_S" -> "sss"
        "T", "EN_T" -> "tuh"
        "W", "EN_W" -> "wuh"
        else -> symbolOrId
    }

    /** Zero-music ("بدون موسيقى" / vocals-only) downloadable Archive.org alphabet recordings. */
    val zeroMusicAlphabetTracks: List<NasheedTrack> = listOf(
        NasheedTrack(
            id = "ar_alpha_nomusic_1",
            titleAr = "أنشودة الحروف الأبجدية (بدون موسيقى)",
            titleEn = "Arabic Alphabet Chant (No Music)",
            subtitleAr = "أناشيد الروضة — صوت نقي بدون أي آلات",
            subtitleEn = "Pure vocals only • zero musical instruments",
            streamUrl = "https://archive.org/download/iePho1liv6ahmij9aiP9/%D8%A7%D9%86%D8%A7%D8%B4%D9%8A%D8%AF%20%D8%A7%D9%84%D8%B1%D9%88%D8%B6%D8%A9%20-%20%D8%AA%D8%B9%D9%84%D9%8A%D9%85%20%D8%A7%D9%84%D8%A7%D8%B7%D9%81%D8%A7%D9%84%20-%20%D8%A7%D9%86%D8%B4%D9%88%D8%AF%D8%A9%20%D8%A7%D9%84%D8%AD%D8%B1%D9%88%D9%81%20%D8%A7%D9%84%D8%A3%D8%A8%D8%AC%D8%AF%D9%8A%D8%A9%20%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9%20-%20%D8%AA%D8%B9%D9%84%D9%85%20%D9%86%D8%B7%D9%82%20%D8%AD%D8%B1%D9%88%D9%81%20%D8%A7%D9%84%D9%87%D8%AC%D8%A7%D8%A1%20-%20%D8%A8%D8%AF%D9%88%D9%86%20%D9%85%D9%88%D8%B3%D9%8A%D9%82%D9%89-0wJI5fcKnaw-nomusic.mp4",
            youtubeFallbackId = "8HstGAv3sDY"
        ),
        NasheedTrack(
            id = "ar_alpha_nomusic_2",
            titleAr = "نشيد الحروف الهجائية الجزء ٢ (بدون موسيقى)",
            titleEn = "Arabic Letters Part 2 (No Music)",
            subtitleAr = "تكرار هادئ للحروف والكلمات بدون إيقاع",
            subtitleEn = "Voice-only letter & word chant",
            streamUrl = "https://archive.org/download/Theegeik0johgootu4Ie/%D8%A7%D9%86%D8%A7%D8%B4%D9%8A%D8%AF%20%D8%A7%D9%84%D8%B1%D9%88%D8%B6%D8%A9%20-%20%D8%AA%D8%B9%D9%84%D9%8A%D9%85%20%D8%A7%D9%84%D8%A7%D8%B7%D9%81%D8%A7%D9%84%20-%20%D9%86%D8%B4%D9%8A%D8%AF%20%D8%A7%D9%84%D8%AD%D8%B1%D9%88%D9%81%20%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9%20%282%29%20%D8%AA%D8%B9%D9%84%D9%8A%D9%85%20%D8%A7%D9%84%D8%AD%D8%B1%D9%88%D9%81%20%D8%A7%D9%84%D9%87%D8%AC%D8%A7%D8%A6%D9%8A%D8%A9%20%D9%84%D9%84%D8%A7%D8%B7%D9%81%D8%A7%D9%84%20-%20%D8%A8%D8%AF%D9%88%D9%86%20%D9%85%D9%88%D8%B3%D9%8A%D9%82%D9%89-zULVa_Do7I0-nomusic.mp4",
            youtubeFallbackId = "3F8IVGOqeak"
        ),
        NasheedTrack(
            id = "ar_letter_ha_nomusic",
            titleAr = "أنشودة حرف الحاء (بدون إيقاع)",
            titleEn = "Letter Haa Chant (No Rhythm)",
            subtitleAr = "صوت تعليمي صافي لحرف الحاء",
            subtitleEn = "Voice-only chant for letter Haa",
            streamUrl = "https://archive.org/download/eeh7ooth6xii3ooPe2ni/%D8%A7%D9%86%D8%A7%D8%B4%D9%8A%D8%AF%20%D8%A7%D9%84%D8%B1%D9%88%D8%B6%D8%A9%20-%20%D8%AA%D8%B9%D9%84%D9%8A%D9%85%20%D8%A7%D9%84%D8%A7%D8%B7%D9%81%D8%A7%D9%84%20-%20%D8%AA%D8%B9%D9%84%D9%85%20%D9%86%D8%B7%D9%82%20%D8%A7%D9%84%D8%AD%D8%B1%D9%88%D9%81%20%D8%A7%D9%84%D8%A3%D8%A8%D8%AC%D8%AF%D9%8A%D8%A9%20%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9%20-%20%D8%AD%D8%B1%D9%88%D9%81%20%D8%A7%D9%84%D9%87%D8%AC%D8%A7%D8%A1-%20%D8%AD%D8%B1%D9%81%20%28%D8%AD%29-%20%D8%A8%D8%AF%D9%88%D9%86%20%D8%A7%D9%8A%D9%82%D8%A7%D8%B9-rOwDaNL9TZc-nomusic.mp4",
            youtubeFallbackId = "lYnT0PuF5QE"
        )
    )

    /** oEmbed-verified vocals-only alphabet YouTube videos (Arabic & English). */
    val noMusicYoutubeAlphabetVideos: List<WordEducationalVideo> = listOf(
        WordEducationalVideo("8HstGAv3sDY", "أنشودة الحروف: ألف أرنب (بدون موسيقى)", "Arabic Letters Chant (No Music)", "تعلّم مع نور"),
        WordEducationalVideo("3F8IVGOqeak", "أنشودة الحروف العربية (بدون موسيقى)", "Arabic Alphabet Song (No Music)", "قناة طم طم"),
        WordEducationalVideo("lYnT0PuF5QE", "أغنية الحروف العربية بدون إيقاع", "Arabic Alphabet Vocals Only", "قناة طم طم"),
        WordEducationalVideo("pwiubjr6xHU", "ABC for Kids No Music (Vocals Only)", "ABC No Music — Vocals Only", "MOKKA"),
        WordEducationalVideo("Wzhx6akI6xE", "ABC Song Without Music (A to Z)", "ABC Phonics Without Music", "Yellow Melon")
    )

    /** Verified educational animal / word cartoon videos per word key. */
    fun educationalVideoFor(keyOrCode: String): WordEducationalVideo {
        return when (canonicalKey(keyOrCode)) {
            "lion" -> WordEducationalVideo(
                youtubeVideoId = "VKueE5hsjks",
                titleAr = "معلومات ممتعة عن الأسد ملك الغابة",
                titleEn = "Fun Lion Facts for Kids",
                channelName = "عالم الحيوانات للأطفال"
            )
            "elephant" -> WordEducationalVideo(
                youtubeVideoId = "NCQMmHTRUhU",
                titleAr = "معلومات عن الفيل (رسوم متحركة ولقطات حقيقية)",
                titleEn = "Elephant Facts — Cartoon & Real Clips",
                channelName = "Loma Kids"
            )
            "camel" -> WordEducationalVideo(
                youtubeVideoId = "tA7-SYVDSj0",
                titleAr = "معلومات عن الجمل سفينة الصحراء",
                titleEn = "Amazing Camel Facts for Kids",
                channelName = "كوكب المرح"
            )
            "bee" -> WordEducationalVideo(
                youtubeVideoId = "fWarA3WXavE",
                titleAr = "ما أهمية النحل وكيف يصنع العسل؟",
                titleEn = "How Bees Make Sweet Honey",
                channelName = "تعلم مع زكريا"
            )
            "butterfly" -> WordEducationalVideo(
                youtubeVideoId = "BOT-teEHyNI",
                titleAr = "دورة حياة الفراشة للأطفال",
                titleEn = "Butterfly Life Cycle for Kids",
                channelName = "معلومات عامة للأطفال"
            )
            "sun", "star", "moon" -> WordEducationalVideo(
                youtubeVideoId = "plScgNrZHSA",
                titleAr = "تعرّف على الشمس والفضاء للأطفال",
                titleEn = "Learn About the Sun & Sky",
                channelName = "ميمة وغيمة"
            )
            "fish", "whale", "dolphin", "water" -> WordEducationalVideo(
                youtubeVideoId = "xCpl5iquXvU",
                titleAr = "مغامرة حيوانات البحر (صل الكلمة بالصورة)",
                titleEn = "Sea Animals Adventure for Kids",
                channelName = "تعلم مع زكريا"
            )
            "duck", "rabbit", "apple" -> WordEducationalVideo(
                youtubeVideoId = "1bD-KhrmQvQ",
                titleAr = "مغامرة الحروف: أ أرنب، ب بطة، ت تفاحة",
                titleEn = "Letters & Words Cartoon (Rabbit, Duck, Apple)",
                channelName = "مغامرة الحروف"
            )
            "cat", "dog", "fox", "sheep", "horse", "giraffe", "bear", "owl", "panda" -> WordEducationalVideo(
                youtubeVideoId = "MBh6SoTbBvY",
                titleAr = "تعرّف على الحيوانات الجميلة للأطفال",
                titleEn = "Cute Animals Video for Kids",
                channelName = "Broccole"
            )
            else -> WordEducationalVideo(
                youtubeVideoId = "8HstGAv3sDY",
                titleAr = "أنشودة الحروف والكلمات (بدون موسيقى)",
                titleEn = "Alphabet & Words Cartoon (No Music)",
                channelName = "تعلم مع نور"
            )
        }
    }
}
