package com.shritechkit.magiccoloring.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.R
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.ChildAvatarOptions
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.VectorArtworkThumbnail
import com.shritechkit.magiccoloring.ui.theme.CreamBackground
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MagicPurpleSoft
import com.shritechkit.magiccoloring.ui.theme.MintGreen
import com.shritechkit.magiccoloring.ui.theme.SkyBlue
import com.shritechkit.magiccoloring.ui.theme.SoftPink
import com.shritechkit.magiccoloring.ui.theme.SunshineYellow
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Screen 1: Animated Splash Screen with smiling paintbrush mascot, floating stars & rainbow particles.
 */
@Composable
fun SplashScreen(
    isInitialized: Boolean,
    onboardingCompleted: Boolean,
    reducedMotion: Boolean,
    onFinished: (goToHome: Boolean) -> Unit
) {
    LaunchedEffect(isInitialized, onboardingCompleted) {
        if (isInitialized) {
            delay(1750)
            onFinished(onboardingCompleted)
        }
    }

    val infinite = rememberInfiniteTransition(label = "splash")
    val waveAngle by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stars"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFEDE6FF), CreamBackground, Color(0xFFFFEDF4))
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Floating rainbow particles & sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(MagicPurple, SkyBlue, SoftPink, SunshineYellow, MintGreen)
            for (i in 0 until 16) {
                val angle = (i / 16f) * 2f * PI.toFloat()
                val drift = if (reducedMotion) 0f else sin(particlePhase * PI.toFloat() + i) * 20f
                val cx = size.width * (0.10f + (i * 0.056f) % 0.85f)
                val cy = size.height * (0.12f + ((i * 29) % 76) / 100f) + drift
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = 0.35f),
                    radius = (8f + (i % 4) * 5f),
                    center = Offset(cx + cos(angle) * 6f, cy)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .rotate(if (reducedMotion) 0f else waveAngle)
                    .shadow(16.dp, CircleShape)
                    .clip(CircleShape)
                    .border(5.dp, Color.White, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_brush_1796415067369),
                    contentDescription = "Magic Coloring Smiling Paintbrush Mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(26.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunshineYellow, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Magic Coloring",
                    style = MaterialTheme.typography.displayMedium,
                    color = MagicPurple
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SoftPink, modifier = Modifier.size(28.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Color It. Bring It to Life!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Screens 2, 3, 4: Complete 5-step Onboarding, Age Selection & Parent Setup experience.
 */
@Composable
fun OnboardingFlowScreen(
    onComplete: (
        nickname: String,
        ageGroup: AgeGroup,
        avatarId: String,
        soundEnabled: Boolean,
        voiceGuidance: Boolean,
        reducedMotion: Boolean
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var nickname by remember { mutableStateOf("Little Artist") }
    var selectedAge by remember { mutableStateOf(AgeGroup.AGES_3_5) }
    var selectedAvatar by remember { mutableStateOf(ChildAvatarOptions.first().id) }
    var soundEnabled by remember { mutableStateOf(true) }
    var voiceGuidance by remember { mutableStateOf(true) }
    var reducedMotion by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF9F2), Color(0xFFF6F1FF))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag("onboarding_screen")
    ) {
        // Top progress dots & Skip button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(5) { idx ->
                    Box(
                        modifier = Modifier
                            .height(9.dp)
                            .width(if (idx == step) 28.dp else 9.dp)
                            .clip(CircleShape)
                            .background(if (idx <= step) MagicPurple else Color(0xFFDDD4F5))
                    )
                }
            }
            if (step < 4) {
                TextButton(
                    onClick = { step = 4 },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when (step) {
                0 -> OnboardingStorySlide(
                    title = "Welcome to Magic Coloring!",
                    subtitle = "Your magical world of colors starts here!",
                    illustration = {
                        Image(
                            painter = painterResource(id = R.drawable.img_onboard_unicorn_1796415065857),
                            contentDescription = "Cute unicorn holding a paintbrush",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(28.dp))
                        )
                    }
                )
                1 -> OnboardingStorySlide(
                    title = "Color Anything!",
                    subtitle = "Choose your favorite pictures and make them colorful.",
                    illustration = {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = Color.White,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0xFFFFF6D9))
                                        .padding(6.dp)
                                ) {
                                    VectorArtworkThumbnail(templateId = "dinosaur")
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(78.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0xFFEDE8FF))
                                            .padding(6.dp)
                                    ) {
                                        VectorArtworkThumbnail(templateId = "rocket")
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Brush, contentDescription = null, tint = MagicPurple, modifier = Modifier.size(30.dp))
                                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color(0xFFFF7EB6), modifier = Modifier.size(30.dp))
                                        Text("🖍️ ✨", fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                )
                2 -> OnboardingStorySlide(
                    title = "Bring Art to Life!",
                    subtitle = "Watch your artwork come alive!",
                    illustration = {
                        Image(
                            painter = painterResource(id = R.drawable.img_onboard_magic_life_1796415068628),
                            contentDescription = "Colored butterfly flying and flower blooming",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(28.dp))
                        )
                    }
                )
                3 -> OnboardingStorySlide(
                    title = "Create Your Own Art!",
                    subtitle = "Draw, paint, and create something amazing.",
                    illustration = {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_magic_world_1796415067171),
                            contentDescription = "Magical pastel drawing studio world",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(28.dp))
                        )
                    }
                )
                else -> {
                    // Screen 3 & 4: Age Selection & Parent Setup
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Artist & Parent Setup",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Personalize buttons, pages & gentle controls for your little artist.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it.take(18) },
                            label = { Text("Artist Nickname (No real full name needed)") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_nickname_input")
                        )

                        Text("Choose an Avatar", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(ChildAvatarOptions) { av ->
                                val active = selectedAvatar == av.id
                                Surface(
                                    onClick = { selectedAvatar = av.id },
                                    shape = CircleShape,
                                    color = Color(av.bgHex),
                                    border = if (active) BorderStroke(3.dp, MagicPurple) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.size(58.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(av.emoji, fontSize = 28.sp)
                                    }
                                }
                            }
                        }

                        Text("Select Age Group", style = MaterialTheme.typography.titleSmall)
                        AgeGroup.entries.forEach { group ->
                            val active = selectedAge == group
                            Card(
                                onClick = { selectedAge = group },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (active) MagicPurpleSoft else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(if (active) 2.5.dp else 1.2.dp, if (active) MagicPurple else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("age_group_${group.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(group.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text(group.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (active) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MagicPurple)
                                    }
                                }
                            }
                        }

                        Text("Quick Parent Preferences", style = MaterialTheme.typography.titleSmall)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                SetupSwitchRow("Gentle Sound Effects", soundEnabled) { soundEnabled = it }
                                SetupSwitchRow("Voice Guidance (Ages 3–5)", voiceGuidance) { voiceGuidance = it }
                                SetupSwitchRow("Reduced Motion Mode", reducedMotion) { reducedMotion = it }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0) {
                Surface(
                    onClick = { step -= 1 },
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.height(56.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Back", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            MagicPrimaryButton(
                text = if (step < 4) "Next" else "Let's Start Coloring!",
                leadingEmoji = if (step == 4) "✨" else null,
                onClick = {
                    if (step < 4) {
                        step += 1
                    } else {
                        onComplete(nickname, selectedAge, selectedAvatar, soundEnabled, voiceGuidance, reducedMotion)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_next_button")
            )
        }
    }
}

@Composable
private fun OnboardingStorySlide(
    title: String,
    subtitle: String,
    illustration: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
        ) {
            illustration()
        }
        Spacer(Modifier.height(28.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SetupSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
