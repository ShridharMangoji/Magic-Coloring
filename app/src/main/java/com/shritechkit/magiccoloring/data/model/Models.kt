package com.shritechkit.magiccoloring.data.model

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AgeGroup(val label: String, val shortLabel: String, val subtitle: String) {
    AGES_3_5("Ages 3–5", "3–5 yrs", "Big buttons, simple shapes & tap-to-fill"),
    AGES_6_8("Ages 6–8", "6–8 yrs", "Fun brushes, stickers, magic animations & challenges"),
    AGES_9_10("Ages 9–10", "9–10 yrs", "Detailed art, advanced brushes & custom palettes")
}

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    DETAILED("Detailed")
}

enum class AnimationType(val displayName: String, val description: String) {
    BUTTERFLY("Fluttering Wings", "Wings gently flap as your butterfly floats with sparkles!"),
    UNICORN("Magical Unicorn", "Blinking eyes, flowing mane, glowing horn & floating stars!"),
    FLOWER("Blooming Garden", "Petals bloom open, leaves sway & butterflies visit!"),
    DINOSAUR("Friendly Dino", "Eyes blink, tail wags & dino bounces happily!"),
    ROCKET("Space Blastoff", "Glowing engine, fluffy smoke & starry liftoff!"),
    FISH("Ocean Swim", "Wiggling fins, floating bubbles & gentle swimming!"),
    SUN("Sunny Smile", "Glowing rays, cheerful smile & drifting clouds!"),
    RAINBOW("Rainbow Glow", "Shimmering rainbow arc, twinkling stars & floating clouds!"),
    SPARKLE_FALLBACK("Magic Sparkle", "Delightful golden sparkles dance around your artwork!")
}

enum class MagicEffectType(val displayName: String, val iconEmoji: String) {
    NONE("No Effect", "✨"),
    GLITTER_EXPLOSION("Glitter Burst", "🌟"),
    FLOATING_STARS("Floating Stars", "⭐"),
    RAINBOW_SHIMMER("Rainbow Shimmer", "🌈"),
    MAGIC_DUST("Magic Dust", "🪄"),
    FIREFLIES("Fireflies", "💫"),
    BUBBLES("Bubbles", "🫧"),
    FLOWER_PETALS("Flower Petals", "🌸"),
    CONFETTI("Confetti", "🎉"),
    GLOW("Soft Glow", "☀️")
}

enum class DrawingTool(val displayName: String, val isPremium: Boolean = false) {
    BUCKET_FILL("Bucket Fill"),
    PENCIL("Pencil"),
    CRAYON("Crayon"),
    PAINTBRUSH("Paintbrush"),
    MARKER("Marker"),
    GLITTER_BRUSH("Glitter", isPremium = true),
    RAINBOW_BRUSH("Rainbow", isPremium = true),
    ERASER("Eraser"),
    STAMP("Stamps")
}

enum class CanvasBackground(val displayName: String, val bgColor: Long, val isPremium: Boolean = false) {
    WHITE("White Paper", 0xFFFFFFFF, false),
    NOTEBOOK("Notebook", 0xFFFFFDF7, false),
    PASTEL("Pastel Cream", 0xFFFFF2F7, false),
    BLACK("Night Canvas", 0xFF231F32, true),
    DOTTED("Dot Grid", 0xFFF7FAFF, true)
}

enum class SubscriptionPlan(val displayName: String, val priceLabel: String, val tagline: String) {
    FREE("Free Explorer", "Free", "60 free sketches across 12 worlds, core brushes, stickers & local gallery"),
    PREMIUM("Magic Premium", "$4.99 / month", "All 1,070 named sketches, Glitter & Rainbow brushes, all effects & offline packs"),
    FAMILY("Family Studio", "$7.99 / month", "Everything in Premium + multiple child profiles & individual galleries")
}

enum class StickerCategory(val label: String) {
    ANIMALS("Animals"),
    FACES("Faces"),
    STARS("Stars"),
    HEARTS("Hearts"),
    FLOWERS("Flowers"),
    CLOUDS("Clouds"),
    RAINBOWS("Rainbows"),
    VEHICLES("Vehicles"),
    FOOD("Food"),
    FANTASY("Fantasy")
}

data class ColoringCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColorHex: Long,
    val softColorHex: Long,
    val iconEmoji: String,
    val displayOrder: Int
)

/**
 * Geometric primitives in normalized 0f..1f coordinate space for clean closed vector regions.
 */
sealed class RegionShape {
    data class Oval(val cx: Float, val cy: Float, val rx: Float, val ry: Float, val rotationDeg: Float = 0f) : RegionShape()
    data class RoundedRect(val left: Float, val top: Float, val right: Float, val bottom: Float, val radius: Float = 0.03f) : RegionShape()
    data class Polygon(val points: List<Pair<Float, Float>>) : RegionShape()
    data class Star(val cx: Float, val cy: Float, val outerR: Float, val innerR: Float, val tips: Int = 5) : RegionShape()
    data class Heart(val cx: Float, val cy: Float, val size: Float) : RegionShape()
    data class Cloud(val cx: Float, val cy: Float, val width: Float, val height: Float) : RegionShape()
    data class ArcBand(
        val cx: Float,
        val cy: Float,
        val outerR: Float,
        val innerR: Float,
        val startAngleDeg: Float = 180f,
        val sweepAngleDeg: Float = 180f
    ) : RegionShape()
}

data class VectorRegion(
    val id: String,
    val label: String,
    val shape: RegionShape,
    val partGroup: String = "body",
    val defaultFillHex: Long = 0xFFFFFFFF,
    val isEyeOrDetail: Boolean = false
)

data class VectorIllustration(
    val templateId: String,
    val regions: List<VectorRegion>,
    val decorativeStrokes: List<List<Pair<Float, Float>>> = emptyList()
)

data class ColoringPage(
    val id: String,
    val title: String,
    val categoryId: String,
    val templateId: String,
    val variantSeed: Int = 0,
    val difficulty: Difficulty,
    val ageGroup: AgeGroup,
    val isPremium: Boolean,
    val animationType: AnimationType,
    val isFeatured: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val pdfPageIndex: Int = -1,
    val sketchNumber: Int = 0
)

data class StickerItem(
    val id: String,
    val name: String,
    val emoji: String,
    val category: StickerCategory,
    val isPremium: Boolean = false
)

data class PlacedSticker(
    val id: String,
    val stickerId: String,
    val emoji: String,
    val normX: Float,
    val normY: Float,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f
)

data class StrokePoint(val x: Float, val y: Float)

data class DrawStroke(
    val id: String,
    val tool: DrawingTool,
    val colorArgb: Long,
    val strokeWidthNorm: Float,
    val alpha: Float,
    val points: List<StrokePoint>,
    val stampEmoji: String? = null
)

data class FloodFillPoint(
    val normX: Float,
    val normY: Float,
    val colorArgb: Long
)

data class ArtworkSnapshot(
    val regionColors: Map<String, Long> = emptyMap(),
    val floodFills: List<FloodFillPoint> = emptyList(),
    val strokes: List<DrawStroke> = emptyList(),
    val stickers: List<PlacedSticker> = emptyList()
)

data class DailyChallenge(
    val id: String,
    val title: String,
    val prompt: String,
    val instructions: String,
    val ageGroup: AgeGroup,
    val suggestedMinutes: Int,
    val rewardStars: Int,
    val rewardBadge: String,
    val linkedPageId: String?,
    val isFreeDraw: Boolean,
    val iconEmoji: String,
    val accentColorHex: Long
)

data class ColorMixRecipe(
    val colorAName: String,
    val colorAHex: Long,
    val colorBName: String,
    val colorBHex: Long,
    val resultName: String,
    val resultHex: Long,
    val explanation: String
)

data class OfflinePack(
    val id: String,
    val title: String,
    val description: String,
    val categoryIds: List<String>,
    val pageCount: Int,
    val sizeMb: Int,
    val isIncludedFree: Boolean
)

data class AvatarOption(
    val id: String,
    val label: String,
    val emoji: String,
    val bgHex: Long
)

val ChildAvatarOptions = listOf(
    AvatarOption("unicorn", "Star Unicorn", "🦄", 0xFFEDE8FF),
    AvatarOption("dino", "Sunny Dino", "🦕", 0xFFE6FAEF),
    AvatarOption("cat", "Paint Kitty", "🐱", 0xFFFFEDF4),
    AvatarOption("rocket", "Space Explorer", "🚀", 0xFFE3F4FE),
    AvatarOption("butterfly", "Rainbow Wing", "🦋", 0xFFFFF6D9),
    AvatarOption("panda", "Happy Panda", "🐼", 0xFFF3EEFF)
)

// Room Database Entities

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val ageGroupName: String,
    val avatarId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = false
) {
    val ageGroup: AgeGroup
        get() = AgeGroup.entries.firstOrNull { it.name == ageGroupName } ?: AgeGroup.AGES_3_5
}

@Entity(tableName = "artworks")
data class ArtworkEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val coloringPageId: String?,
    val title: String,
    val artworkDataJson: String,
    val canvasBackgroundName: String = CanvasBackground.WHITE.name,
    val magicEffectName: String = MagicEffectType.NONE.name,
    val isCompleted: Boolean = false,
    val isFavorite: Boolean = false,
    val isFreehand: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_pages", primaryKeys = ["profileId", "coloringPageId"])
data class FavoritePageEntity(
    val profileId: String,
    val coloringPageId: String
)

@Entity(tableName = "completed_challenges", primaryKeys = ["profileId", "challengeId"])
data class CompletedChallengeEntity(
    val profileId: String,
    val challengeId: String,
    val completedAt: Long = System.currentTimeMillis(),
    val starsEarned: Int = 5
)

@Entity(tableName = "downloaded_packs")
data class DownloadedPackEntity(
    @PrimaryKey val packId: String,
    val downloadedAt: Long = System.currentTimeMillis()
)

fun Long.toComposeColor(): Color = Color(this)
