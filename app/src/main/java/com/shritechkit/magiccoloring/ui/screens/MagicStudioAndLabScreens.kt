package com.shritechkit.magiccoloring.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.DailyChallenge
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawCompleteArtwork
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.MagicTopBar
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MagicPurpleSoft
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.MintGreenSoft
import com.shritechkit.magiccoloring.ui.theme.SkyBlueDark
import com.shritechkit.magiccoloring.ui.theme.SkyBlueSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPinkDark
import com.shritechkit.magiccoloring.ui.theme.SoftPinkSoft
import com.shritechkit.magiccoloring.ui.theme.SunshineYellowSoft
import com.shritechkit.magiccoloring.viewmodel.MagicAppUiState

/**
 * Screen 15: Magic Studio Hub (Drawing Studio with 5 paper backgrounds, Color Mixing Lab, Daily Challenges)
 */
@Composable
fun MagicStudioHubScreen(
    appState: MagicAppUiState,
    onLaunchFreeDraw: (CanvasBackground) -> Unit,
    onOpenColorMixingLab: () -> Unit,
    onOpenDailyChallenges: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("magic_studio_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MagicTopBar(
                title = "Magic Studio",
                subtitle = "Free drawing, color magic & fun daily quests!"
            )
        }

        // Drawing Studio Hero Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MagicPurpleSoft),
                border = BorderStroke(2.dp, MagicPurple.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(54.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Brush, contentDescription = null, tint = MagicPurple, modifier = Modifier.size(30.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Drawing Studio", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Create original art with crayons, glitter, rainbow brushes & stickers!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Choose Your Paper", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(CanvasBackground.entries) { bg ->
                            val locked = bg.isPremium && !appState.isPremiumUnlocked
                            Surface(
                                onClick = { onLaunchFreeDraw(bg) },
                                shape = RoundedCornerShape(18.dp),
                                color = Color(bg.bgColor),
                                border = BorderStroke(1.8.dp, MagicPurple.copy(alpha = 0.45f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .width(114.dp)
                                    .height(78.dp)
                                    .testTag("studio_paper_${bg.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = bg.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (bg == CanvasBackground.BLACK) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                    if (locked) {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = "Premium",
                                            tint = Color(0xFFD99B00),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    MagicPrimaryButton(
                        text = "OPEN BLANK CANVAS",
                        leadingEmoji = "🎨",
                        onClick = { onLaunchFreeDraw(CanvasBackground.WHITE) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_open_blank_canvas")
                    )
                }
            }
        }

        // Color Mixing Lab Feature Card
        item {
            Card(
                onClick = onOpenColorMixingLab,
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = SkyBlueSoft),
                border = BorderStroke(1.8.dp, SkyBlueDark.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("studio_open_mixing_lab")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(60.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Science, contentDescription = null, tint = SkyBlueDark, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Magic Color Mixing Lab", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Mix Red + Yellow = Orange! Paint a butterfly with colors you invent.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("🧪", fontSize = 28.sp)
                }
            }
        }

        // Daily Creative Challenges Feature Card
        item {
            val doneCount = appState.completedChallenges.size
            val totalCount = ContentCatalog.dailyChallenges.size
            Card(
                onClick = onOpenDailyChallenges,
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = SoftPinkSoft),
                border = BorderStroke(1.8.dp, SoftPinkDark.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("studio_open_challenges")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(60.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SoftPinkDark, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Creative Challenges", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$doneCount of $totalCount completed • Earn virtual stars & badges!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("🌟", fontSize = 28.sp)
                }
            }
        }
    }
}

/**
 * Screen 14: Magic Color Mixing Lab (Primary & Secondary color education + live sample painting)
 */
@Composable
fun ColorMixingLabScreen(
    onBack: () -> Unit,
    onSpeakTip: (String) -> Unit,
    onPlayMixSound: () -> Unit
) {
    BackHandler { onBack() }

    val baseColors = remember {
        listOf(
            "Red" to 0xFFFF5252L,
            "Yellow" to 0xFFFFDD40L,
            "Blue" to 0xFF47B5FFL,
            "Green" to 0xFF4CD97BL,
            "White" to 0xFFFFFFFFL
        )
    }

    var colorA by remember { mutableStateOf(baseColors[0]) }
    var colorB by remember { mutableStateOf(baseColors[1]) }

    // Match educational recipe or blend smoothly
    val recipe = remember(colorA, colorB) {
        ContentCatalog.colorMixRecipes.firstOrNull { r ->
            (r.colorAName == colorA.first && r.colorBName == colorB.first) ||
                (r.colorAName == colorB.first && r.colorBName == colorA.first)
        }
    }

    val mixedName = when {
        colorA.first == colorB.first -> "Bright ${colorA.first}"
        recipe != null -> recipe.resultName
        else -> "${colorA.first}-${colorB.first} Blend"
    }
    val mixedColor = when {
        colorA.first == colorB.first -> Color(colorA.second)
        recipe != null -> Color(recipe.resultHex)
        else -> lerp(Color(colorA.second), Color(colorB.second), 0.5f)
    }
    val mixedHex = remember(mixedColor) {
        ((mixedColor.alpha * 255).toInt().toLong() shl 24) or
            ((mixedColor.red * 255).toInt().toLong() shl 16) or
            ((mixedColor.green * 255).toInt().toLong() shl 8) or
            (mixedColor.blue * 255).toInt().toLong()
    }
    val explanation = recipe?.explanation
        ?: if (colorA.first == colorB.first) {
            "Mixing ${colorA.first} with more ${colorA.first} keeps it super vibrant!"
        } else {
            "Mixing ${colorA.first} and ${colorB.first} creates a magical new shade!"
        }

    // Paintable sample butterfly using the newly mixed color
    val sampleRegions = remember { mutableStateMapOf<String, Long>() }
    val butterfly = remember { VectorIllustrationLibrary.getIllustration("butterfly", 0) }
    val paintOrder = remember {
        listOf("bf_lw_top", "bf_rw_top", "bf_lw_bot", "bf_rw_bot", "bf_body", "bf_head", "bf_l_spot1", "bf_r_spot1")
    }
    var paintIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("color_mixing_lab_screen")
    ) {
        MagicTopBar(
            title = "Color Mixing Lab 🧪",
            subtitle = "Mix colors & paint the magic butterfly!",
            onBack = onBack,
            trailing = {
                Surface(
                    onClick = { onSpeakTip(explanation) },
                    shape = CircleShape,
                    color = MagicPurpleSoft,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Read aloud", tint = MagicPurple)
                    }
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        // Interactive Mixing Formula Display
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MixBlobCircle(colorA.first, Color(colorA.second))
                    Text("+", style = MaterialTheme.typography.headlineLarge, color = MagicPurple)
                    MixBlobCircle(colorB.first, Color(colorB.second))
                    Text("=", style = MaterialTheme.typography.headlineLarge, color = MagicPurple)
                    MixBlobCircle(mixedName, mixedColor, highlighted = true)
                }
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = MagicPurpleSoft,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Color A & Color B Pickers
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Pick First Color", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                baseColors.forEach { pair ->
                    val selected = colorA.first == pair.first
                    MixJarButton(pair.first, Color(pair.second), selected) {
                        colorA = pair
                        onPlayMixSound()
                    }
                }
            }

            Text("Pick Second Color", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                baseColors.forEach { pair ->
                    val selected = colorB.first == pair.first
                    MixJarButton(pair.first, Color(pair.second), selected) {
                        colorB = pair
                        onPlayMixSound()
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Paintable sample object
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, mixedColor.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Test Your New Color!", style = MaterialTheme.typography.titleMedium)
                    Surface(
                        onClick = {
                            val targetId = paintOrder[paintIndex % paintOrder.size]
                            sampleRegions[targetId] = mixedHex
                            paintIndex += 1
                            onPlayMixSound()
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = MagicPurple,
                        modifier = Modifier.testTag("mix_lab_paint_sample_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Colorize, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Paint Butterfly", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            val targetId = paintOrder[paintIndex % paintOrder.size]
                            sampleRegions[targetId] = mixedHex
                            paintIndex += 1
                            onPlayMixSound()
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCompleteArtwork(
                            illustration = butterfly,
                            snapshot = ArtworkSnapshot(regionColors = sampleRegions.toMap()),
                            background = CanvasBackground.WHITE,
                            outlineStrokeWidth = 4f
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Classic Recipes Quick Try
        Text("Try Classic Magic Recipes", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ContentCatalog.colorMixRecipes) { r ->
                Surface(
                    onClick = {
                        colorA = r.colorAName to r.colorAHex
                        colorB = r.colorBName to r.colorBHex
                        onPlayMixSound()
                        onSpeakTip(r.explanation)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(16.dp).clip(CircleShape).background(Color(r.colorAHex)).border(1.dp, Color.Gray, CircleShape))
                        Text("+", fontWeight = FontWeight.Bold)
                        Box(Modifier.size(16.dp).clip(CircleShape).background(Color(r.colorBHex)).border(1.dp, Color.Gray, CircleShape))
                        Text("=", fontWeight = FontWeight.Bold)
                        Box(Modifier.size(18.dp).clip(CircleShape).background(Color(r.resultHex)))
                        Text(r.resultName, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MixBlobCircle(label: String, color: Color, highlighted: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(if (highlighted) 72.dp else 56.dp)
                .shadow(if (highlighted) 8.dp else 2.dp, CircleShape)
                .clip(CircleShape)
                .background(color)
                .border(3.dp, if (highlighted) MagicPurple else Color(0xFFE0D8EE), CircleShape)
        )
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun MixJarButton(name: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color)
                .border(if (selected) 4.dp else 1.5.dp, if (selected) MagicPurple else Color(0xFFD5CCE8), CircleShape)
                .clickable(onClick = onClick)
        )
        Spacer(Modifier.height(3.dp))
        Text(name, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * Screen 16: Daily Creative Challenges Screen (No leaderboards, no pressure, positive rewards!)
 */
@Composable
fun DailyChallengesScreen(
    appState: MagicAppUiState,
    onBack: () -> Unit,
    onStartChallenge: (DailyChallenge) -> Unit
) {
    BackHandler { onBack() }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("daily_challenges_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            MagicTopBar(
                title = "Daily Challenges 🌟",
                subtitle = "No timers, no scores — just fun imagination!",
                onBack = onBack
            )
        }

        items(ContentCatalog.dailyChallenges, key = { it.id }) { ch ->
            val completed = appState.completedChallenges.any { it.challengeId == ch.id }
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.8.dp, if (completed) MintGreenDark else Color(ch.accentColorHex).copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("challenge_card_${ch.id}")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(ch.accentColorHex).copy(alpha = 0.16f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(ch.iconEmoji, fontSize = 30.sp)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ch.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${ch.ageGroup.label} • ~${ch.suggestedMinutes} min (optional)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (completed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = MintGreenDark, modifier = Modifier.size(28.dp))
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(ch.prompt, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Idea: ${ch.instructions}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (completed) MintGreenSoft else SunshineYellowSoft,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (completed) MintGreenDark else Color(0xFFD99B00),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (completed) "Badge Earned: ${ch.rewardBadge}" else "Reward: +${ch.rewardStars} Stars",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (completed) MintGreenDark else Color(0xFF9C6D00)
                                )
                            }
                        }
                        Surface(
                            onClick = { onStartChallenge(ch) },
                            shape = RoundedCornerShape(18.dp),
                            color = MagicPurple,
                            modifier = Modifier.height(44.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (completed) "Play Again" else "Start Quest",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
