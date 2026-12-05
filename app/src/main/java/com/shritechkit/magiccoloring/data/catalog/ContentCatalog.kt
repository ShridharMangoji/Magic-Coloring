package com.shritechkit.magiccoloring.data.catalog

import android.content.Context
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.AnimationType
import com.shritechkit.magiccoloring.data.model.ColorMixRecipe
import com.shritechkit.magiccoloring.data.model.ColoringCategory
import com.shritechkit.magiccoloring.data.model.ColoringPage
import com.shritechkit.magiccoloring.data.model.DailyChallenge
import com.shritechkit.magiccoloring.data.model.Difficulty
import com.shritechkit.magiccoloring.data.model.OfflinePack
import com.shritechkit.magiccoloring.data.model.StickerCategory
import com.shritechkit.magiccoloring.data.model.StickerItem
import org.json.JSONArray

/**
 * Modular Content Catalog hosting:
 * - 12 Coloring Worlds (Categories)
 * - All 1,070 Named Coloring Sketches loaded directly from `assets/sketches_catalog_1070.json`
 *   (60 Free sketches — 5 per world — plus 1,010 Magic Pro sketches across all 12 themes)
 * - 40 Stickers across 10 Sticker Categories
 * - Daily Creative Challenges
 * - Educational Color Mixing Recipes
 * - Offline Content Packs covering all 1,070 sketches
 */
object ContentCatalog {

    private const val CATALOG_ASSET_FILE = "sketches_catalog_1070.json"

    val categories: List<ColoringCategory> = listOf(
        ColoringCategory("animals", "Animals", "Cute pets & furry friends", 0xFFFF9838, 0xFFFFF1E0, "🐱", 1),
        ColoringCategory("dinosaurs", "Dinosaurs", "Friendly prehistoric pals", 0xFF4CD97B, 0xFFE6FAEF, "🦕", 2),
        ColoringCategory("underwater", "Underwater World", "Deep sea adventures", 0xFF47B5FF, 0xFFE3F4FE, "🐠", 3),
        ColoringCategory("fantasy", "Fantasy & Unicorns", "Magical dreams & castles", 0xFF9275F7, 0xFFEDE8FF, "🦄", 4),
        ColoringCategory("space", "Space Adventures", "Rockets, stars & planets", 0xFF5352ED, 0xFFEAEBFF, "🚀", 5),
        ColoringCategory("vehicles", "Vehicles", "Cars, trains & boats", 0xFFFF5252, 0xFFFFEAEA, "🚗", 6),
        ColoringCategory("nature", "Nature & Flowers", "Blooming gardens & skies", 0xFFFFD76D, 0xFFFFF6D9, "🌸", 7),
        ColoringCategory("fairytales", "Fairy Tales", "Castles & storybook magic", 0xFFFF7EB6, 0xFFFFEDF4, "🏰", 8),
        ColoringCategory("food", "Food & Sweets", "Yummy treats & cupcakes", 0xFFFF7675, 0xFFFFECEC, "🧁", 9),
        ColoringCategory("holidays", "Holidays & Festivals", "Sparkling celebrations", 0xFF2FA36B, 0xFFE3F9EE, "🎄", 10),
        ColoringCategory("ocean", "Ocean Friends", "Whales, octopuses & waves", 0xFF1ABC9C, 0xFFE0F8F3, "🐳", 11),
        ColoringCategory("insects", "Insects & Butterflies", "Fluttering garden wings", 0xFFE056FD, 0xFFFCEBFF, "🦋", 12)
    )

    @Volatile
    private var initializedFromAssets = false

    @Volatile
    private var _coloringPages: List<ColoringPage> = buildFallbackPages()

    @Volatile
    private var pageByIdMap: Map<String, ColoringPage> = _coloringPages.associateBy { it.id }

    val coloringPages: List<ColoringPage>
        get() = _coloringPages

    /**
     * Loads all 1,070 named sketches from `assets/sketches_catalog_1070.json` once at startup.
     */
    fun initialize(context: Context) {
        if (initializedFromAssets) return
        synchronized(this) {
            if (initializedFromAssets) return
            runCatching {
                val json = context.assets.open(CATALOG_ASSET_FILE).bufferedReader().use { it.readText() }
                loadFromJsonString(json)
                initializedFromAssets = true
            }
        }
    }

    fun loadFromJsonString(json: String) {
        val arr = JSONArray(json)
        val perCategoryIndex = mutableMapOf<String, Int>()
        val loaded = ArrayList<ColoringPage>(arr.length())

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val sketchNumber = obj.getInt("n")
            val pdfPageIndex = obj.getInt("p")
            val categoryId = obj.getString("c")
            val title = obj.getString("t")

            val catItemIdx = perCategoryIndex[categoryId] ?: 0
            perCategoryIndex[categoryId] = catItemIdx + 1

            // First 5 sketches in every category = 60 FREE sketches across all 12 themes!
            val isPremium = catItemIdx >= 5
            val difficulty = when {
                catItemIdx < 30 -> Difficulty.EASY
                catItemIdx < 60 -> Difficulty.MEDIUM
                else -> Difficulty.DETAILED
            }
            val ageGroup = when (difficulty) {
                Difficulty.EASY -> AgeGroup.AGES_3_5
                Difficulty.MEDIUM -> AgeGroup.AGES_6_8
                Difficulty.DETAILED -> AgeGroup.AGES_9_10
            }

            loaded.add(
                ColoringPage(
                    id = "${categoryId}_${catItemIdx + 1}",
                    title = title,
                    categoryId = categoryId,
                    templateId = fallbackTemplateFor(categoryId, title),
                    variantSeed = catItemIdx,
                    difficulty = difficulty,
                    ageGroup = ageGroup,
                    isPremium = isPremium,
                    animationType = animationTypeFor(categoryId, title),
                    isFeatured = catItemIdx == 0 || (catItemIdx == 1 && sketchNumber % 3 == 0),
                    isRecentlyAdded = catItemIdx in 2..4,
                    pdfPageIndex = pdfPageIndex,
                    sketchNumber = sketchNumber
                )
            )
        }

        if (loaded.isNotEmpty()) {
            _coloringPages = loaded
            pageByIdMap = loaded.associateBy { it.id }
        }
    }

    private fun fallbackTemplateFor(categoryId: String, title: String): String {
        val lower = title.lowercase()
        return when {
            "unicorn" in lower -> "unicorn"
            "butterfly" in lower -> "butterfly"
            "bee" in lower -> "bee"
            "ladybug" in lower -> "ladybug"
            "whale" in lower -> "whale"
            "octopus" in lower -> "octopus"
            "fish" in lower || "shark" in lower || "dolphin" in lower -> "fish"
            "dino" in lower || "rex" in lower || "triceratops" in lower || "stego" in lower -> "dinosaur"
            "rocket" in lower || "shuttle" in lower || "astronaut" in lower -> "rocket"
            "planet" in lower || "ufo" in lower || "saturn" in lower -> "planet_ufo"
            "train" in lower -> "train"
            "boat" in lower || "ship" in lower || "submarine" in lower -> "sailboat"
            "car" in lower || "truck" in lower || "bus" in lower -> "car"
            "castle" in lower -> "castle"
            "house" in lower || "cottage" in lower -> "house"
            "sun" in lower -> "sun"
            "rainbow" in lower -> "rainbow"
            "flower" in lower || "daisy" in lower || "rose" in lower || "tulip" in lower || "lotus" in lower -> "flower"
            "cupcake" in lower || "cake" in lower -> "cupcake"
            "ice cream" in lower || "sundae" in lower || "cone" in lower -> "icecream"
            "tree" in lower || "christmas" in lower -> "festive_tree"
            "cat" in lower || "kitten" in lower -> "cat"
            "dog" in lower || "puppy" in lower -> "puppy"
            else -> when (categoryId) {
                "animals" -> "cat"
                "dinosaurs" -> "dinosaur"
                "underwater" -> "fish"
                "fantasy" -> "unicorn"
                "space" -> "rocket"
                "vehicles" -> "car"
                "nature" -> "flower"
                "fairytales" -> "castle"
                "food" -> "cupcake"
                "holidays" -> "festive_tree"
                "ocean" -> "whale"
                "insects" -> "butterfly"
                else -> "unicorn"
            }
        }
    }

    private fun animationTypeFor(categoryId: String, title: String): AnimationType {
        val lower = title.lowercase()
        return when {
            "butterfly" in lower || "bee" in lower || "dragonfly" in lower || "bird" in lower || "owl" in lower -> AnimationType.BUTTERFLY
            "unicorn" in lower || "pegasus" in lower || "fairy" in lower || "dragon" in lower -> AnimationType.UNICORN
            "flower" in lower || "daisy" in lower || "rose" in lower || "lotus" in lower || "tulip" in lower || "sunflower" in lower -> AnimationType.FLOWER
            "dino" in lower || "rex" in lower || "triceratops" in lower || "stego" in lower || "monster" in lower -> AnimationType.DINOSAUR
            "rocket" in lower || "planet" in lower || "ufo" in lower || "space" in lower || "comet" in lower || "astronaut" in lower -> AnimationType.ROCKET
            "fish" in lower || "whale" in lower || "octopus" in lower || "shark" in lower || "dolphin" in lower || "turtle" in lower || "jellyfish" in lower || "seahorse" in lower || "boat" in lower -> AnimationType.FISH
            "sun" in lower -> AnimationType.SUN
            "rainbow" in lower -> AnimationType.RAINBOW
            else -> when (categoryId) {
                "dinosaurs" -> AnimationType.DINOSAUR
                "underwater", "ocean" -> AnimationType.FISH
                "fantasy" -> AnimationType.UNICORN
                "space" -> AnimationType.ROCKET
                "nature" -> AnimationType.FLOWER
                "insects" -> AnimationType.BUTTERFLY
                else -> AnimationType.SPARKLE_FALLBACK
            }
        }
    }

    private fun buildFallbackPages(): List<ColoringPage> = listOf(
        ColoringPage("animals_1", "Happy Teddy Bear", "animals", "cat", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.SPARKLE_FALLBACK, isFeatured = true, pdfPageIndex = 11, sketchNumber = 1),
        ColoringPage("dinosaurs_1", "Friendly T-Rex", "dinosaurs", "dinosaur", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.DINOSAUR, isFeatured = true, pdfPageIndex = 101, sketchNumber = 91),
        ColoringPage("underwater_1", "Striped Reef Fish", "underwater", "fish", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.FISH, isFeatured = true, pdfPageIndex = 190, sketchNumber = 180),
        ColoringPage("fantasy_1", "Unicorn", "fantasy", "unicorn", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.UNICORN, isFeatured = true, pdfPageIndex = 279, sketchNumber = 269),
        ColoringPage("space_1", "Ringed Planet", "space", "rocket", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.ROCKET, isFeatured = true, pdfPageIndex = 368, sketchNumber = 358),
        ColoringPage("vehicles_1", "Bubble Car", "vehicles", "car", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.SPARKLE_FALLBACK, isFeatured = true, pdfPageIndex = 457, sketchNumber = 447),
        ColoringPage("nature_1", "Daisy", "nature", "flower", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.FLOWER, isFeatured = true, pdfPageIndex = 546, sketchNumber = 536),
        ColoringPage("fairytales_1", "Fairy Tale Castle", "fairytales", "castle", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.SPARKLE_FALLBACK, isFeatured = true, pdfPageIndex = 635, sketchNumber = 625),
        ColoringPage("food_1", "Apple", "food", "cupcake", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.SPARKLE_FALLBACK, isFeatured = true, pdfPageIndex = 724, sketchNumber = 714),
        ColoringPage("holidays_1", "Snowflake", "holidays", "festive_tree", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.SPARKLE_FALLBACK, isFeatured = true, pdfPageIndex = 814, sketchNumber = 804),
        ColoringPage("ocean_1", "Blue Whale", "ocean", "whale", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.FISH, isFeatured = true, pdfPageIndex = 903, sketchNumber = 893),
        ColoringPage("insects_1", "Spotted Round-Wing Butterfly", "insects", "butterfly", 0, Difficulty.EASY, AgeGroup.AGES_3_5, false, AnimationType.BUTTERFLY, isFeatured = true, pdfPageIndex = 992, sketchNumber = 982)
    )

    val stickers: List<StickerItem> = listOf(
        // Animals
        StickerItem("st_an_1", "Kitty", "🐱", StickerCategory.ANIMALS),
        StickerItem("st_an_2", "Puppy", "🐶", StickerCategory.ANIMALS),
        StickerItem("st_an_3", "Bunny", "🐰", StickerCategory.ANIMALS),
        StickerItem("st_an_4", "Butterfly", "🦋", StickerCategory.ANIMALS, isPremium = true),
        // Faces
        StickerItem("st_fc_1", "Happy Smile", "😊", StickerCategory.FACES),
        StickerItem("st_fc_2", "Star Eyes", "🤩", StickerCategory.FACES),
        StickerItem("st_fc_3", "Silly Wink", "😜", StickerCategory.FACES),
        StickerItem("st_fc_4", "Cool Shades", "😎", StickerCategory.FACES, isPremium = true),
        // Stars
        StickerItem("st_st_1", "Gold Star", "⭐", StickerCategory.STARS),
        StickerItem("st_st_2", "Sparkles", "✨", StickerCategory.STARS),
        StickerItem("st_st_3", "Glow Star", "🌟", StickerCategory.STARS),
        StickerItem("st_st_4", "Shooting Star", "🌠", StickerCategory.STARS, isPremium = true),
        // Hearts
        StickerItem("st_ht_1", "Pink Heart", "💖", StickerCategory.HEARTS),
        StickerItem("st_ht_2", "Purple Heart", "💜", StickerCategory.HEARTS),
        StickerItem("st_ht_3", "Yellow Heart", "💛", StickerCategory.HEARTS),
        StickerItem("st_ht_4", "Heart Ribbon", "💝", StickerCategory.HEARTS, isPremium = true),
        // Flowers
        StickerItem("st_fl_1", "Blossom", "🌸", StickerCategory.FLOWERS),
        StickerItem("st_fl_2", "Sunflower", "🌻", StickerCategory.FLOWERS),
        StickerItem("st_fl_3", "Tulip", "🌷", StickerCategory.FLOWERS),
        StickerItem("st_fl_4", "Hibiscus", "🌺", StickerCategory.FLOWERS, isPremium = true),
        // Clouds
        StickerItem("st_cl_1", "Fluffy Cloud", "☁️", StickerCategory.CLOUDS),
        StickerItem("st_cl_2", "Sun Cloud", "⛅", StickerCategory.CLOUDS),
        StickerItem("st_cl_3", "Crescent Moon", "🌙", StickerCategory.CLOUDS),
        StickerItem("st_cl_4", "Bright Sun", "☀️", StickerCategory.CLOUDS, isPremium = true),
        // Rainbows
        StickerItem("st_rb_1", "Rainbow", "🌈", StickerCategory.RAINBOWS),
        StickerItem("st_rb_2", "Magic Wand", "🪄", StickerCategory.RAINBOWS),
        StickerItem("st_rb_3", "Palette", "🎨", StickerCategory.RAINBOWS),
        StickerItem("st_rb_4", "Party Pop", "🎉", StickerCategory.RAINBOWS, isPremium = true),
        // Vehicles
        StickerItem("st_vh_1", "Rocket", "🚀", StickerCategory.VEHICLES),
        StickerItem("st_vh_2", "Race Car", "🚗", StickerCategory.VEHICLES),
        StickerItem("st_vh_3", "Train", "🚂", StickerCategory.VEHICLES),
        StickerItem("st_vh_4", "Sailboat", "⛵", StickerCategory.VEHICLES, isPremium = true),
        // Food
        StickerItem("st_fd_1", "Cupcake", "🧁", StickerCategory.FOOD),
        StickerItem("st_fd_2", "Ice Cream", "🍦", StickerCategory.FOOD),
        StickerItem("st_fd_3", "Strawberry", "🍓", StickerCategory.FOOD),
        StickerItem("st_fd_4", "Lollipop", "🍭", StickerCategory.FOOD, isPremium = true),
        // Fantasy
        StickerItem("st_fn_1", "Unicorn", "🦄", StickerCategory.FANTASY),
        StickerItem("st_fn_2", "Castle", "🏰", StickerCategory.FANTASY),
        StickerItem("st_fn_3", "Crown", "👑", StickerCategory.FANTASY, isPremium = true),
        StickerItem("st_fn_4", "Dragon", "🐉", StickerCategory.FANTASY, isPremium = true)
    )

    val dailyChallenges: List<DailyChallenge> = listOf(
        DailyChallenge(
            id = "ch_happy_teddy",
            title = "Color Happy Teddy Bear",
            prompt = "Give Sketch #1 bright colors and a cozy rainbow bowtie!",
            instructions = "Use at least 3 bright colors, name your bear, and add a star sticker!",
            ageGroup = AgeGroup.AGES_3_5,
            suggestedMinutes = 5,
            rewardStars = 5,
            rewardBadge = "Teddy Artist 🧸",
            linkedPageId = "animals_1",
            isFreeDraw = false,
            iconEmoji = "🧸",
            accentColorHex = 0xFF9275F7
        ),
        DailyChallenge(
            id = "ch_magical_castle",
            title = "Color a Fairy Tale Castle",
            prompt = "Design a sparkling pastel kingdom in the clouds!",
            instructions = "Color each tower roof a different color and tap Bring It to Life!",
            ageGroup = AgeGroup.AGES_6_8,
            suggestedMinutes = 8,
            rewardStars = 8,
            rewardBadge = "Castle Architect 🏰",
            linkedPageId = "fairytales_1",
            isFreeDraw = false,
            iconEmoji = "🏰",
            accentColorHex = 0xFFFF7EB6
        ),
        DailyChallenge(
            id = "ch_rainbow_garden",
            title = "Create a Rainbow Daisy",
            prompt = "Paint blooming petals and watch garden butterflies visit!",
            instructions = "Color every petal in rainbow order and add flower or butterfly stickers.",
            ageGroup = AgeGroup.AGES_3_5,
            suggestedMinutes = 6,
            rewardStars = 6,
            rewardBadge = "Garden Fairy 🌸",
            linkedPageId = "nature_1",
            isFreeDraw = false,
            iconEmoji = "🌸",
            accentColorHex = 0xFFFFD76D
        ),
        DailyChallenge(
            id = "ch_dream_house",
            title = "Draw Your Dream House",
            prompt = "Imagine a magical home in the Drawing Studio!",
            instructions = "Use blank paper, crayons, and stamps to draw your very own dream house.",
            ageGroup = AgeGroup.AGES_9_10,
            suggestedMinutes = 10,
            rewardStars = 10,
            rewardBadge = "Dream Designer 🏡",
            linkedPageId = null,
            isFreeDraw = true,
            iconEmoji = "🏡",
            accentColorHex = 0xFF4CD97B
        ),
        DailyChallenge(
            id = "ch_underwater_world",
            title = "Color an Underwater Reef",
            prompt = "Bring the Striped Reef Fish to life with bright ocean bubbles!",
            instructions = "Color the fish with vibrant stripes and watch it swim with floating bubbles.",
            ageGroup = AgeGroup.AGES_6_8,
            suggestedMinutes = 7,
            rewardStars = 7,
            rewardBadge = "Ocean Artist 🐠",
            linkedPageId = "underwater_1",
            isFreeDraw = false,
            iconEmoji = "🐠",
            accentColorHex = 0xFF47B5FF
        )
    )

    val colorMixRecipes: List<ColorMixRecipe> = listOf(
        ColorMixRecipe("Red", 0xFFFF5252, "Yellow", 0xFFFFDD40, "Orange", 0xFFFF9838, "Red and Yellow make bright, sunny Orange!"),
        ColorMixRecipe("Blue", 0xFF47B5FF, "Yellow", 0xFFFFDD40, "Green", 0xFF4CD97B, "Blue and Yellow make fresh, leafy Green!"),
        ColorMixRecipe("Red", 0xFFFF5252, "Blue", 0xFF47B5FF, "Purple", 0xFF9275F7, "Red and Blue make magical royal Purple!"),
        ColorMixRecipe("Red", 0xFFFF5252, "White", 0xFFFFFFFF, "Pink", 0xFFFFB5D2, "Adding White to Red makes sweet pastel Pink!"),
        ColorMixRecipe("Blue", 0xFF47B5FF, "White", 0xFFFFFFFF, "Sky Blue", 0xFF9EDBFF, "Adding White to Blue makes soft Sky Blue!"),
        ColorMixRecipe("Green", 0xFF4CD97B, "Blue", 0xFF47B5FF, "Teal", 0xFF1ABC9C, "Green and Blue mix into ocean Teal!"),
        ColorMixRecipe("Red", 0xFFFF5252, "Green", 0xFF4CD97B, "Warm Brown", 0xFF9C6644, "Red and Green mix into cozy tree-bark Brown!")
    )

    val offlinePacks: List<OfflinePack> = listOf(
        OfflinePack(
            id = "pack_starter",
            title = "Core Starter Pack (60 Free Sketches)",
            description = "5 free named sketches from every world (60 total), core brushes, stickers & animations.",
            categoryIds = categories.map { it.id },
            pageCount = 60,
            sizeMb = 2,
            isIncludedFree = true
        ),
        OfflinePack(
            id = "pack_fantasy_space",
            title = "Fantasy, Space & Fairy Tales Pack",
            description = "267 named sketches: unicorns, dragons, castles, rockets, planets & storybook magic.",
            categoryIds = listOf("fantasy", "space", "fairytales"),
            pageCount = 267,
            sizeMb = 1,
            isIncludedFree = false
        ),
        OfflinePack(
            id = "pack_animals_ocean",
            title = "Animals, Dinos, Ocean & Insects Pack",
            description = "446 named sketches: pets, dinosaurs, coral reefs, whales & butterflies offline.",
            categoryIds = listOf("animals", "dinosaurs", "underwater", "ocean", "insects"),
            pageCount = 446,
            sizeMb = 1,
            isIncludedFree = false
        ),
        OfflinePack(
            id = "pack_nature_festivals",
            title = "Nature, Vehicles, Food & Festivals Pack",
            description = "357 named sketches: flowers, vehicles, cupcakes, Diwali diyas, rangoli & holidays.",
            categoryIds = listOf("nature", "vehicles", "food", "holidays"),
            pageCount = 357,
            sizeMb = 1,
            isIncludedFree = false
        )
    )

    fun pageById(pageId: String?): ColoringPage? = if (pageId == null) null else pageByIdMap[pageId]
    fun categoryById(categoryId: String): ColoringCategory? = categories.firstOrNull { it.id == categoryId }
    fun magicOfTheDay(): ColoringPage = pageById("fantasy_1") ?: coloringPages.first()
}
