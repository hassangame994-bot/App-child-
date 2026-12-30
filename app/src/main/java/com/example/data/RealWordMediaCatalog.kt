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
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a6/020_The_lion_king_Snyggve_in_the_Serengeti_National_Park_Photo_by_Giles_Laurent.jpg/330px-020_The_lion_king_Snyggve_in_the_Serengeti_National_Park_Photo_by_Giles_Laurent.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/17/Lions.Gir5_%28cropped%29.jpg/330px-Lions.Gir5_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "duck" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/61/Gfp-swimming-mallard-duck.jpg/500px-Gfp-swimming-mallard-duck.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bf/Anas_platyrhynchos_male_female_quadrat.jpg/330px-Anas_platyrhynchos_male_female_quadrat.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "apple" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a6/Pink_lady_and_cross_section.jpg/330px-Pink_lady_and_cross_section.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/6a/Red_delicious_and_cross_section.jpg/330px-Red_delicious_and_cross_section.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "fox" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ce/Portrait_of_a_red_fox_in_Rautas_fj%C3%A4llurskog_%284%C3%973%29.jpg/330px-Portrait_of_a_red_fox_in_Rautas_fj%C3%A4llurskog_%284%C3%973%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9f/Fennec_Fox_Vulpes_zerda.jpg/330px-Fennec_Fox_Vulpes_zerda.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "camel" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c4/Camelus_dromedarius_in_Nuweiba.jpg/330px-Camelus_dromedarius_in_Nuweiba.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5e/Camelus_bactrianus_%2855026866188%29.jpg/330px-Camelus_bactrianus_%2855026866188%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "horse" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/54/Halterstandingshotarabianone.jpg/330px-Halterstandingshotarabianone.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/8a/Lipizzaner_Conversano_Traviata.jpg/330px-Lipizzaner_Conversano_Traviata.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "sheep" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/632127409/medium.jpg",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c4/251017_Rokkosan_Pasture_Kobe_Japan07s3.jpg/330px-251017_Rokkosan_Pasture_Kobe_Japan07s3.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "bear" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/71/2010-kodiak-bear-1.jpg/330px-2010-kodiak-bear-1.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/08/01_Schwarzb%C3%A4r.jpg/330px-01_Schwarzb%C3%A4r.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "pomegranate" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fa/Pomegranate_fruit_-_whole_and_piece_with_arils.jpg/250px-Pomegranate_fruit_-_whole_and_piece_with_arils.jpg?utm_source=en.wikipedia.org&utm_campaign=parser&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/6a/Pomegranate_Juice_%282019%29.jpg/330px-Pomegranate_Juice_%282019%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "fish" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f6/Clown_fish_in_the_Andaman_Coral_Reef.jpg/330px-Clown_fish_in_the_Andaman_Coral_Reef.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/65/Gold_fish1.jpg/330px-Gold_fish1.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "sun" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ae/SunflowerSunset2.jpg/500px-SunflowerSunset2.jpg?utm_source=en.wikipedia.org&utm_campaign=parser&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ea/Spring_Lake%2C_New_Jersey_Beach_at_Sunrise.jpg/330px-Spring_Lake%2C_New_Jersey_Beach_at_Sunrise.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "bird" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f3/Erithacus_rubecula_with_cocked_head.jpg/330px-Erithacus_rubecula_with_cocked_head.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bc/Alcedo_atthis_-England-8_%28cropped%29.jpg/330px-Alcedo_atthis_-England-8_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "butterfly" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/73/Monarch_Butterfly_Danaus_plexippus_Male_2664px.jpg/330px-Monarch_Butterfly_Danaus_plexippus_Male_2664px.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/8e/PapilioMachaon2016_001.JPG/330px-PapilioMachaon2016_001.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "moon" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4a/FullMoon2020.jpg/330px-FullMoon2020.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/34/Crescent_Moon_%28cropped%29.JPG/330px-Crescent_Moon_%28cropped%29.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "lemon" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e4/P1030323.JPG/330px-P1030323.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/8b/Lime_Blossom.jpg/330px-Lime_Blossom.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "banana" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9b/Cavendish_Banana_DS.jpg/330px-Cavendish_Banana_DS.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/de/Bananavarieties.jpg/330px-Bananavarieties.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "bee" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/11/The_Lone_Pollinator.jpg/330px-The_Lone_Pollinator.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c4/Bombus_lapidarius_-_Melilotus_officinalis_-_Tallinn.jpg/330px-Bombus_lapidarius_-_Melilotus_officinalis_-_Tallinn.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "rose" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5e/Rosa_Peace_1945.jpg/330px-Rosa_Peace_1945.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e6/Rosa_rubiginosa_1.jpg/330px-Rosa_rubiginosa_1.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "cat" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4d/Cat_November_2010-1a.jpg/330px-Cat_November_2010-1a.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/25/Siam_lilacpoint.jpg/330px-Siam_lilacpoint.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "dog" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bd/Golden_Retriever_Dukedestiny01_drvd.jpg/330px-Golden_Retriever_Dukedestiny01_drvd.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/55/Beagle_600.jpg/330px-Beagle_600.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "elephant" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/94/178_Male_African_bush_elephant_in_Etosha_National_Park_Photo_by_Giles_Laurent.jpg/330px-178_Male_African_bush_elephant_in_Etosha_National_Park_Photo_by_Giles_Laurent.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/98/Elephas_maximus_%28Bandipur%29.jpg/330px-Elephas_maximus_%28Bandipur%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "giraffe" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9e/Giraffe_Mikumi_National_Park.jpg/330px-Giraffe_Mikumi_National_Park.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/64/Masai_giraffes_%28Giraffa_tippelskirchi%29_Arusha.jpg/330px-Masai_giraffes_%28Giraffa_tippelskirchi%29_Arusha.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "house" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/12/Country_cottage%2C_Inch_Island_-_geograph.org.uk_-_3951065_%28cropped%29.jpg/330px-Country_cottage%2C_Inch_Island_-_geograph.org.uk_-_3951065_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d7/Dornstetten-p01_crop.JPG/330px-Dornstetten-p01_crop.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "owl" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/35240981/medium.jpg",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9e/American_Barn_Owl_%28Tyto_furcata_guatemalae%29%2C_Orange_Walk.jpg/330px-American_Barn_Owl_%28Tyto_furcata_guatemalae%29%2C_Orange_Walk.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "rabbit" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1f/Oryctolagus_cuniculus_Rcdo.jpg/330px-Oryctolagus_cuniculus_Rcdo.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/31/Heimtier_004_2023_08_26.jpg/330px-Heimtier_004_2023_08_26.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "star" to WordPhotoPair(
            "https://images-assets.nasa.gov/image/PIA14102/PIA14102~medium.jpg",
            "https://images-assets.nasa.gov/image/GSFC_20171208_Archive_e000191/GSFC_20171208_Archive_e000191~medium.jpg"
        ),
        "tree" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/7f/Usamljeni_jasen_-_panoramio_%28cropped%29.jpg/500px-Usamljeni_jasen_-_panoramio_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=parser&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ca/Larix_decidua_Aletschwald.jpg/500px-Larix_decidua_Aletschwald.jpg?utm_source=en.wikipedia.org&utm_campaign=parser&utm_content=thumbnail"
        ),
        "whale" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d7/Humpback_whale_breaching_off_Cabo_San_Lucas.jpg/330px-Humpback_whale_breaching_off_Cabo_San_Lucas.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1c/Anim1754_-_Flickr_-_NOAA_Photo_Library.jpg/330px-Anim1754_-_Flickr_-_NOAA_Photo_Library.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "panda" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0f/Grosser_Panda.JPG/330px-Grosser_Panda.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e6/Red_Panda_%2824986761703%29.jpg/330px-Red_Panda_%2824986761703%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "water" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f3/Water_drop_light_art_vijayanrajapuram_01.jpg/330px-Water_drop_light_art_vijayanrajapuram_01.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c5/Cascada_Dynjandi%2C_Vestfir%C3%B0ir%2C_Islandia%2C_2014-08-14%2C_DD_136-138_HDR.JPG/330px-Cascada_Dynjandi%2C_Vestfir%C3%B0ir%2C_Islandia%2C_2014-08-14%2C_DD_136-138_HDR.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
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
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5a/Books_HD_%288314929977%29.jpg/330px-Books_HD_%288314929977%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "date_palm" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/45/Dates005.jpg/330px-Dates005.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://inaturalist-open-data.s3.amazonaws.com/photos/519477286/medium.jpg"
        ),
        "rooster" to WordPhotoPair(
            "https://inaturalist-open-data.s3.amazonaws.com/photos/277353770/medium.jpeg",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/84/Male_and_female_chicken_sitting_together.jpg/330px-Male_and_female_chicken_sitting_together.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "gazelle" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/db/Gacela_de_Thomson_%28Eudorcas_thomsonii%29%2C_parque_nacional_de_Amboseli%2C_Kenia%2C_2024-05-23%2C_DD_11.jpg/330px-Gacela_de_Thomson_%28Eudorcas_thomsonii%29%2C_parque_nacional_de_Amboseli%2C_Kenia%2C_2024-05-23%2C_DD_11.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/86/Dorcasgazellemarwell.jpg/330px-Dorcasgazellemarwell.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "wolf" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/68/Eurasian_wolf_2.jpg/330px-Eurasian_wolf_2.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/64/Arctic_Wolf_in_Aulavik_National_Park_04_%28cropped%29.jpg/330px-Arctic_Wolf_in_Aulavik_National_Park_04_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "falcon" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9c/Falco_peregrinus_m_Humber_Bay_Park_Toronto.jpg/330px-Falco_peregrinus_m_Humber_Bay_Park_Toronto.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0c/Falco_cherrug_%28Marek_Szczepanek%29.jpg/330px-Falco_cherrug_%28Marek_Szczepanek%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "peacock" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/7f/Peacock_on_tree_%2852077240794%29.jpg/330px-Peacock_on_tree_%2852077240794%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f1/Javan_Green_Peafowl_in_Baluran_National_Park.jpg/330px-Javan_Green_Peafowl_in_Baluran_National_Park.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "watermelon" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ae/Watermelon_cross_BNC.jpg/500px-Watermelon_cross_BNC.jpg?utm_source=en.wikipedia.org&utm_campaign=parser&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/47/Taiwan_2009_Tainan_City_Organic_Farm_Watermelon_FRD_7962.jpg/330px-Taiwan_2009_Tainan_City_Organic_Farm_Watermelon_FRD_7962.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "strawberry" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4c/Garden_strawberry_%28Fragaria_%C3%97_ananassa%29_single2.jpg/330px-Garden_strawberry_%28Fragaria_%C3%97_ananassa%29_single2.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d7/Garden_strawberry_%28Fragaria_%C3%97_ananassa%29_close-up.jpg/330px-Garden_strawberry_%28Fragaria_%C3%97_ananassa%29_close-up.jpg?utm_source=en.wikipedia.org&utm_campaign=parser&utm_content=thumbnail"
        ),
        "frog" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/8b/Australia_green_tree_frog_%28Litoria_caerulea%29_crop.jpg/330px-Australia_green_tree_frog_%28Litoria_caerulea%29_crop.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a7/European_tree_frog_%28Hyla_arborea%29_on_hemp-agrimony_%28Eupatorium_cannabinum%29.jpg/330px-European_tree_frog_%28Hyla_arborea%29_on_hemp-agrimony_%28Eupatorium_cannabinum%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "turtle" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a3/Green_sea_turtle_%28Chelonia_mydas%29_Moorea.jpg/330px-Green_sea_turtle_%28Chelonia_mydas%29_Moorea.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b0/Eretmochelys-imbricata-K%C3%A9lonia-2.JPG/330px-Eretmochelys-imbricata-K%C3%A9lonia-2.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "grape" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/53/Grapes%2C_Rostov-on-Don%2C_Russia.jpg/330px-Grapes%2C_Rostov-on-Don%2C_Russia.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/60/Red_Globe.jpg/330px-Red_Globe.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "orange" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e3/Oranges_-_whole-halved-segment.jpg/330px-Oranges_-_whole-halved-segment.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/10/Citrus_reticulata_April_2013_Nordbaden.JPG/330px-Citrus_reticulata_April_2013_Nordbaden.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "dolphin" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/10/Tursiops_truncatus_01.jpg/330px-Tursiops_truncatus_01.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/74/Common_dolphin_noaa.jpg/330px-Common_dolphin_noaa.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "penguin" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e3/Hope_Bay-2016-Trinity_Peninsula%E2%80%93Ad%C3%A9lie_penguin_%28Pygoscelis_adeliae%29_04.jpg/330px-Hope_Bay-2016-Trinity_Peninsula%E2%80%93Ad%C3%A9lie_penguin_%28Pygoscelis_adeliae%29_04.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/be/SGI-2016-South_Georgia_%28Fortuna_Bay%29%E2%80%93King_penguin_%28Aptenodytes_patagonicus%29_04.jpg/330px-SGI-2016-South_Georgia_%28Fortuna_Bay%29%E2%80%93King_penguin_%28Aptenodytes_patagonicus%29_04.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "swan" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a2/CygneVaires.jpg/330px-CygneVaires.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d8/Trumpeter_swans_in_winter.jpg/330px-Trumpeter_swans_in_winter.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "hoopoe" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/06/Upupa_epops_Madrid_01.jpg/330px-Upupa_epops_Madrid_01.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/62/Israel._Eurasian_Hoopoe_%286497645007%29.jpg/330px-Israel._Eurasian_Hoopoe_%286497645007%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "dove" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/55/Mourning_dove_perched_%2861179%29.jpg/330px-Mourning_dove_perched_%2861179%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/10/Columba_livia_%28Rock_Dove%2C_wild%29%2C_Duncansby_Head%2C_Caithness%2C_Scotland_1.jpg/330px-Columba_livia_%28Rock_Dove%2C_wild%29%2C_Duncansby_Head%2C_Caithness%2C_Scotland_1.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "cloud" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/3c/GoldenMedows.jpg/330px-GoldenMedows.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1d/ISS-40_Thunderheads_near_Borneo.jpg/330px-ISS-40_Thunderheads_near_Borneo.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
        ),
        "tiger" to WordPhotoPair(
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b0/Bengal_tiger_%28Panthera_tigris_tigris%29_female_3_crop.jpg/330px-Bengal_tiger_%28Panthera_tigris_tigris%29_female_3_crop.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/84/Bengal_tiger_in_Sanjay_Dubri_Tiger_Reserve_December_2024_by_Tisha_Mukherjee_11.jpg/330px-Bengal_tiger_in_Sanjay_Dubri_Tiger_Reserve_December_2024_by_Tisha_Mukherjee_11.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail"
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
        "تَمْرٌ" to "date_palm", "الْأَمَانَةُ" to "trustworthiness", "الصَّبْرُ" to "patience", "الشَّجَاعَةُ" to "courage", "التَّعَاوُنُ" to "teamwork",
        "هُدْهُدٌ" to "hoopoe", "هدهد" to "hoopoe", "يَمَامَةٌ" to "dove", "يمامة" to "dove", "حَمَامَةٌ" to "dove",
        "غَيْمَةٌ" to "cloud", "غيمة" to "cloud", "نَمِرٌ" to "tiger", "نمر" to "tiger",
        "غَزَالٌ" to "gazelle", "غزال" to "gazelle", "ظَبْيٌ" to "gazelle", "ظبي" to "gazelle",
        "صَقْرٌ" to "falcon", "صقر" to "falcon", "طَاوُوسٌ" to "peacock", "طاووس" to "peacock",
        "ضِفْدَعٌ" to "frog", "ضفدع" to "frog", "دِيكٌ" to "rooster", "ديك" to "rooster",
        "ذِئْبٌ" to "wolf", "ذئب" to "wolf", "بِطِّيخٌ" to "watermelon", "بطيخ" to "watermelon",
        "فَرَاوْلَةٌ" to "strawberry", "فراولة" to "strawberry", "عِنَبٌ" to "grape", "عنب" to "grape",
        "بُرْتُقَالَةٌ" to "orange", "برتقال" to "orange", "دُلْفِينٌ" to "dolphin", "دلفين" to "dolphin",
        "بِطْرِيقٌ" to "penguin", "بطريق" to "penguin", "بَجَعَةٌ" to "swan", "بجعة" to "swan",
        "رُمَّانٌ" to "pomegranate", "خَرُوفٌ" to "sheep", "دُبٌّ" to "bear", "ثَعْلَبٌ" to "fox",
        "بَطَّةٌ" to "duck", "جَمَلٌ" to "camel", "حِصَانٌ" to "horse", "قِطَّةٌ" to "cat",
        "كَلْبٌ" to "dog", "فِيلٌ" to "elephant", "زَرَافَةٌ" to "giraffe", "لَيْمُونٌ" to "lemon",
        "تَمْسَاحٌ" to "turtle", "سُلَحْفَاةٌ" to "turtle", "سلحفاة" to "turtle"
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
        "أ", "ا", "ar_alif" -> "أَ"
        "ب", "ar_ba" -> "بَ"
        "ت", "ar_ta" -> "تَ"
        "ث", "ar_tha" -> "ثَ"
        "ج", "ar_jim" -> "جَ"
        "ح", "ar_ha" -> "حَ"
        "خ", "ar_kha" -> "خَ"
        "د", "ar_dal" -> "دَ"
        "ذ", "ar_dhal" -> "ذَ"
        "ر", "ar_ra" -> "رَ"
        "ز", "ar_zay" -> "زَ"
        "س", "ar_sin" -> "سَ"
        "ش", "ar_shin" -> "شَ"
        "ص", "ar_sad" -> "صَ"
        "ض", "ar_dad" -> "ضَ"
        "ط", "ar_ta2" -> "طَ"
        "ظ", "ar_zha" -> "ظَ"
        "ع", "ar_ain" -> "عَ"
        "غ", "ar_ghain" -> "غَ"
        "ف", "ar_fa" -> "فَ"
        "ق", "ar_qaf" -> "قَ"
        "ك", "ar_kaf" -> "كَ"
        "ل", "ar_lam" -> "لَ"
        "م", "ar_mim" -> "مَ"
        "ن", "ar_nun" -> "نَ"
        "هـ", "ه", "ar_ha2" -> "هَ"
        "و", "ar_waw" -> "وَ"
        "ي", "ar_ya" -> "يَ"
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

    /** Verified ZERO-MUSIC (بدون موسيقى / بدون إيقاع) educational animal & word videos per word key. */
    fun educationalVideoFor(keyOrCode: String): WordEducationalVideo {
        return when (canonicalKey(keyOrCode)) {
            "lion", "tiger", "bear", "wolf", "fox" -> WordEducationalVideo(
                youtubeVideoId = "78i95Ciwlhc",
                titleAr = "حيوانات الغابة للأطفال وأصواتها (بدون موسيقى)",
                titleEn = "Forest Animals & Sounds for Kids (No Music)",
                channelName = "Ms Beno Toddlers (بدون موسيقى)"
            )
            "elephant", "giraffe", "gazelle" -> WordEducationalVideo(
                youtubeVideoId = "5mKBh7I3NQk",
                titleAr = "جولة مع حيوانات الغابة (بدون موسيقى)",
                titleEn = "Zoo & Wildlife Adventure (No Music)",
                channelName = "ستوتة للأطفال (بدون موسيقى)"
            )
            "camel", "horse", "sheep", "dog", "cat", "rabbit", "rooster" -> WordEducationalVideo(
                youtubeVideoId = "m027s-BG3NE",
                titleAr = "أنشودة الحيوانات للأطفال (بدون موسيقى)",
                titleEn = "Animals Chant for Kids (No Music)",
                channelName = "قناة أسرتنا (بدون موسيقى)"
            )
            "bee" -> WordEducationalVideo(
                youtubeVideoId = "wtbD0vpbJb4",
                titleAr = "أنشودة النحلة النشيطة (بدون موسيقى)",
                titleEn = "Busy Bee Chant (No Music)",
                channelName = "قناة أسرتنا (بدون موسيقى)"
            )
            "butterfly" -> WordEducationalVideo(
                youtubeVideoId = "EP4TbwfM-Ps",
                titleAr = "أنشودة الفراشات الجميلة (بدون إيقاع)",
                titleEn = "Butterflies Vocals-Only Song (No Music)",
                channelName = "قناة سنا SANA TV (بدون إيقاع)"
            )
            "bird", "hoopoe", "dove", "falcon", "peacock", "owl", "swan", "duck", "penguin" -> WordEducationalVideo(
                youtubeVideoId = "Ek8gU_3svMQ",
                titleAr = "أنشودة الطيور الجميلة (بدون موسيقى)",
                titleEn = "Birds Chant for Kids (No Music)",
                channelName = "قناة أسرتنا (بدون موسيقى)"
            )
            "sun", "star", "moon", "cloud" -> WordEducationalVideo(
                youtubeVideoId = "NM_0uYTS3FI",
                titleAr = "الشمس والقمر للأطفال (بدون إيقاع)",
                titleEn = "Sun & Moon for Kids (No Music)",
                channelName = "قناة مرح (بدون إيقاع)"
            )
            "fish", "whale", "dolphin", "water", "turtle", "frog" -> WordEducationalVideo(
                youtubeVideoId = "r41ja7-qyY8",
                titleAr = "حيوانات البحر للأطفال (بدون موسيقى)",
                titleEn = "Sea Animals for Kids (No Music)",
                channelName = "قناة أسرتنا (بدون موسيقى)"
            )
            "apple", "banana", "lemon", "orange", "grape", "watermelon", "strawberry", "pomegranate", "date_palm" -> WordEducationalVideo(
                youtubeVideoId = "WPPcRtFojpA",
                titleAr = "الحروف والكلمات الجميلة (بدون موسيقى)",
                titleEn = "Letters & Fruits Chant (No Music)",
                channelName = "قناة كوكب الحكمة (بدون موسيقى)"
            )
            else -> WordEducationalVideo(
                youtubeVideoId = "8HstGAv3sDY",
                titleAr = "أنشودة الحروف: ألف أرنب (بدون موسيقى)",
                titleEn = "Arabic Alphabet Chant (No Music)",
                channelName = "تعلّم مع نور (بدون موسيقى)"
            )
        }
    }
}
