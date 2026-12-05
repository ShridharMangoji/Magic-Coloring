package com.shritechkit.magiccoloring.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.model.AnimationType
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.DailyChallenge
import com.shritechkit.magiccoloring.data.model.MagicEffectType
import com.shritechkit.magiccoloring.engine.MagicAnimatedArtworkCanvas
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.MagicTopBar
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MagicPurpleSoft
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.MintGreenSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPink
import com.shritechkit.magiccoloring.ui.theme.SunshineYellow
import com.shritechkit.magiccoloring.ui.theme.SunshineYellowSoft

/**
 * Screen 13: Signature Magic Animation Preview ("BRING IT TO LIFE ✨")
 * Preserves every exact color, stroke, and sticker while animating the illustration.
 */
@Composable
fun MagicAnimationPreviewScreen(
    title: String,
    templateId: String?,
    variantSeed: Int,
    snapshot: ArtworkSnapshot,
    background: CanvasBackground,
    animationType: AnimationType,
    selectedEffect: MagicEffectType,
    reducedMotion: Boolean,
    onSelectEffect: (MagicEffectType) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onSaveToGallery: () -> Unit,
    onExportAndPrint: () -> Unit,
    onBack: () -> Unit,
    pdfPageIndex: Int = -1
) {
    BackHandler { onBack() }

    var isPlaying by remember { mutableStateOf(true) }
    var replayNonce by remember { mutableIntStateOf(0) }

    val illustration = remember(templateId, variantSeed) {
        templateId?.let { VectorIllustrationLibrary.getIllustration(it, variantSeed) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFEDE8FF), MaterialTheme.colorScheme.background))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .testTag("magic_animation_screen")
    ) {
        MagicTopBar(
            title = "Bring It to Life ✨",
            subtitle = "$title • ${animationType.displayName}",
            onBack = onBack
        )

        Spacer(Modifier.height(6.dp))

        // Live Animated Artwork Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .aspectRatio(1f)
                .shadow(12.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(Color(background.bgColor))
                .testTag("magic_animation_canvas")
        ) {
            androidx.compose.runtime.key(replayNonce) {
                MagicAnimatedArtworkCanvas(
                    illustration = illustration,
                    snapshot = snapshot,
                    background = background,
                    animationType = animationType,
                    magicEffect = selectedEffect,
                    isPlaying = isPlaying,
                    reducedMotion = reducedMotion,
                    pdfPageIndex = pdfPageIndex
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Playback Controls: Play/Stop + Replay + Reduced Motion
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { isPlaying = !isPlaying },
                shape = RoundedCornerShape(20.dp),
                color = MagicPurple,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("animation_play_stop_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Stop" else "Play",
                        tint = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) "Pause" else "Play Magic", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }

            Surface(
                onClick = {
                    isPlaying = true
                    replayNonce += 1
                },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MagicPurple),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("animation_replay_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = "Replay", tint = MagicPurple)
                    Spacer(Modifier.width(6.dp))
                    Text("Replay", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Magic Effects Library (Section 11)
        Text(
            text = "Add Optional Magic Effects",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MagicEffectType.entries) { effect ->
                FilterChip(
                    selected = selectedEffect == effect,
                    onClick = { onSelectEffect(effect) },
                    label = { Text("${effect.iconEmoji} ${effect.displayName}") },
                    modifier = Modifier.testTag("effect_${effect.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Reduced-motion accessibility switch
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Gentle Reduced Motion", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Shows calm sparkles without fast movement.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = reducedMotion, onCheckedChange = onToggleReducedMotion)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Save & Export CTAs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MagicPrimaryButton(
                text = "Save to Gallery",
                leadingEmoji = "💾",
                onClick = onSaveToGallery,
                gradientColors = listOf(MintGreenDark, Color(0xFF1F8E5B)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("animation_save_gallery_button")
            )
            Surface(
                onClick = onExportAndPrint,
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.height(56.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Export and Print", tint = MagicPurple)
                    Spacer(Modifier.width(6.dp))
                    Text("Export", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Screen 18: Artwork Celebration Screen ("Wow! You made something beautiful!")
 */
@Composable
fun ArtworkCelebrationScreen(
    title: String,
    templateId: String?,
    variantSeed: Int,
    snapshot: ArtworkSnapshot,
    background: CanvasBackground,
    animationType: AnimationType,
    reducedMotion: Boolean,
    onBringToLife: () -> Unit,
    onSaveToGallery: () -> Unit,
    onColorAnother: () -> Unit,
    onReturnHome: () -> Unit,
    pdfPageIndex: Int = -1,
    onRenameArtwork: (String) -> Unit = {}
) {
    BackHandler { onReturnHome() }
    val illustration = remember(templateId, variantSeed) {
        templateId?.let { VectorIllustrationLibrary.getIllustration(it, variantSeed) }
    }
    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(title) { mutableStateOf(title) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFFF4DC), MaterialTheme.colorScheme.background, Color(0xFFFFEDF4)))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("artwork_celebration_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        Text("🎉 ✨ 🌟", fontSize = 36.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Wow! You made something beautiful!",
            style = MaterialTheme.typography.headlineLarge,
            color = MagicPurple,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Your creativity makes \"$title\" truly one of a kind!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))
        Surface(
            onClick = {
                draftName = title
                showNameDialog = true
            },
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.2.dp, MagicPurple.copy(alpha = 0.45f)),
            modifier = Modifier.testTag("celebration_name_artwork_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Name artwork", tint = MagicPurple, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Name Your Creation", style = MaterialTheme.typography.labelMedium, color = MagicPurple)
            }
        }

        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(12.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(Color(background.bgColor))
        ) {
            MagicAnimatedArtworkCanvas(
                illustration = illustration,
                snapshot = snapshot,
                background = background,
                animationType = animationType,
                magicEffect = MagicEffectType.CONFETTI,
                isPlaying = true,
                reducedMotion = reducedMotion,
                pdfPageIndex = pdfPageIndex
            )
        }

        Spacer(Modifier.height(22.dp))

        MagicPrimaryButton(
            text = "BRING IT TO LIFE ✨",
            onClick = onBringToLife,
            gradientColors = listOf(Color(0xFFFF7EB6), MagicPurple),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("celebration_bring_to_life")
        )

        Spacer(Modifier.height(12.dp))

        MagicPrimaryButton(
            text = "Save to My Gallery",
            leadingEmoji = "🖼️",
            onClick = onSaveToGallery,
            gradientColors = listOf(MintGreenDark, Color(0xFF1F8E5B)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("celebration_save_gallery")
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onColorAnother,
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Color Another", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                }
            }
            Surface(
                onClick = onReturnHome,
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Home", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Name Your Artwork ✨", style = MaterialTheme.typography.headlineSmall) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(36) },
                    label = { Text("My Creation's Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameArtwork(draftName)
                    showNameDialog = false
                }) { Text("Save Name") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Screen 17: Daily Challenge Completion Celebration Screen
 */
@Composable
fun ChallengeCompletionScreen(
    challenge: DailyChallenge,
    onContinueExploring: () -> Unit,
    onReturnHome: () -> Unit
) {
    BackHandler { onContinueExploring() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SunshineYellowSoft, MaterialTheme.colorScheme.background))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(28.dp)
            .testTag("challenge_completion_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 10.dp,
            border = BorderStroke(4.dp, SunshineYellow),
            modifier = Modifier.size(132.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(challenge.iconEmoji, fontSize = 62.sp)
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("Amazing Job, Little Artist!", style = MaterialTheme.typography.headlineLarge, color = MagicPurple, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "You completed \"${challenge.title}\"!",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, SunshineYellow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFD99B00), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("+${challenge.rewardStars} Magic Stars Earned!", style = MaterialTheme.typography.titleLarge, color = Color(0xFF9C6D00))
                }
                Spacer(Modifier.height(8.dp))
                Surface(color = MagicPurpleSoft, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "New Badge: ${challenge.rewardBadge}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MagicPurple,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        MagicPrimaryButton(
            text = "More Creative Challenges",
            leadingEmoji = "🌟",
            onClick = onContinueExploring,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Surface(
            onClick = onReturnHome,
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Return Home", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
            }
        }
    }
}
