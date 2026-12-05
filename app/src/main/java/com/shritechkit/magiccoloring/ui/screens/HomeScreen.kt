package com.shritechkit.magiccoloring.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.R
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.model.ChildAvatarOptions
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.SavedArtworkCard
import com.shritechkit.magiccoloring.ui.components.SectionHeaderRow
import com.shritechkit.magiccoloring.ui.components.VectorArtworkThumbnail
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.MintGreenSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPinkDark
import com.shritechkit.magiccoloring.ui.theme.SunshineYellow
import com.shritechkit.magiccoloring.ui.theme.SunshineYellowSoft
import com.shritechkit.magiccoloring.viewmodel.MagicAppUiState

/**
 * Screen 5: Visually rich, playful Home Screen with Hero Banner and Sections A-E.
 */
@Composable
fun HomeScreen(
    appState: MagicAppUiState,
    onStartColoring: () -> Unit,
    onOpenCategories: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenPagePreview: (String) -> Unit,
    onContinueArtwork: (String) -> Unit,
    onOpenArtworkDetail: (String) -> Unit,
    onOpenDailyChallenges: () -> Unit,
    onOpenParentZone: () -> Unit
) {
    val profile = appState.activeProfile
    val avatar = ChildAvatarOptions.firstOrNull { it.id == profile?.avatarId } ?: ChildAvatarOptions.first()
    val magicOfDay = ContentCatalog.magicOfTheDay()
    val inProgressArtworks = appState.artworks.filter { !it.isCompleted }.take(8)
    val completedArtworks = appState.artworks.filter { it.isCompleted }.take(8)

    val infinite = rememberInfiniteTransition(label = "mascot_home")
    val mascotTilt by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // TOP GREETING BAR
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(avatar.bgHex))
                        .clickable(onClick = onOpenParentZone),
                    contentAlignment = Alignment.Center
                ) {
                    Text(avatar.emoji, fontSize = 28.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello, ${profile?.nickname ?: "Little Artist"}!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(color = SunshineYellowSoft, shape = RoundedCornerShape(10.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFD99B00), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("${appState.totalStarsEarned} Stars", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9C6D00))
                            }
                        }
                        if (appState.preferences.offlineModeOnly) {
                            Surface(color = MintGreenSoft, shape = RoundedCornerShape(10.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = MintGreenDark, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Offline", style = MaterialTheme.typography.labelSmall, color = MintGreenDark)
                                }
                            }
                        }
                    }
                }
                // Animated waving mascot thumbnail
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_brush_1796415067369),
                    contentDescription = "Magic Paintbrush Mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .rotate(if (appState.preferences.reducedMotion) 0f else mascotTilt)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = onOpenParentZone,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_parent_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Parent Zone Settings", tint = MagicPurple)
                    }
                }
            }
        }

        // MAIN HERO BANNER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(10.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_magic_world_1796415067171),
                        contentDescription = "Magic Coloring Kingdom",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF39344B).copy(alpha = 0.15f),
                                        Color(0xFF39344B).copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Let's Make Magic!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Color ${ContentCatalog.coloringPages.size} named sketches across 12 worlds.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(Modifier.height(12.dp))
                        MagicPrimaryButton(
                            text = "START COLORING",
                            leadingEmoji = "🎨",
                            onClick = onStartColoring,
                            gradientColors = listOf(Color(0xFFFF7EB6), MagicPurple),
                            modifier = Modifier.testTag("hero_start_coloring_button")
                        )
                    }
                }
            }
        }

        // SECTION A: CONTINUE CREATING
        if (inProgressArtworks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(title = "Continue Creating")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(inProgressArtworks, key = { it.id }) { art ->
                            val page = ContentCatalog.pageById(art.coloringPageId)
                            SavedArtworkCard(
                                artwork = art,
                                templateId = page?.templateId,
                                variantSeed = page?.variantSeed ?: 0,
                                onClick = { onContinueArtwork(art.id) },
                                modifier = Modifier.width(156.dp),
                                pdfPageIndex = page?.pdfPageIndex ?: -1
                            )
                        }
                    }
                }
            }
        }

        // SECTION B: EXPLORE COLORING WORLDS (12 Categories)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = "Explore Coloring Worlds",
                    actionText = "All 12 Worlds",
                    onActionClick = onOpenCategories
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ContentCatalog.categories, key = { it.id }) { cat ->
                        Card(
                            onClick = { onSelectCategory(cat.id) },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(cat.softColorHex)),
                            border = BorderStroke(1.5.dp, Color(cat.accentColorHex).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .width(152.dp)
                                .testTag("home_category_${cat.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(cat.iconEmoji, fontSize = 28.sp)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val catCount = ContentCatalog.coloringPages.count { it.categoryId == cat.id }
                                Text(
                                    text = "$catCount Sketches • ${cat.subtitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // SECTION C: MAGIC OF THE DAY
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(title = "Magic of the Day ✨")
                Card(
                    onClick = { onOpenPagePreview(magicOfDay.id) },
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE8FF)),
                    border = BorderStroke(2.dp, MagicPurple.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("magic_of_day_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .padding(6.dp)
                        ) {
                            VectorArtworkThumbnail(
                                templateId = magicOfDay.templateId,
                                variantSeed = magicOfDay.variantSeed,
                                pdfPageIndex = magicOfDay.pdfPageIndex,
                                renderSizePx = 280
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(color = MagicPurple, shape = RoundedCornerShape(10.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunshineYellow, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Featured Animation", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(magicOfDay.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                magicOfDay.animationType.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MagicPurple, modifier = Modifier.size(18.dp))
                                Text("Color & Bring to Life", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                            }
                        }
                    }
                }
            }
        }

        // SECTION D: MY LATEST CREATIONS
        if (completedArtworks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(title = "My Latest Creations")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(completedArtworks, key = { it.id }) { art ->
                            val page = ContentCatalog.pageById(art.coloringPageId)
                            SavedArtworkCard(
                                artwork = art,
                                templateId = page?.templateId,
                                variantSeed = page?.variantSeed ?: 0,
                                onClick = { onOpenArtworkDetail(art.id) },
                                modifier = Modifier.width(156.dp),
                                pdfPageIndex = page?.pdfPageIndex ?: -1
                            )
                        }
                    }
                }
            }
        }

        // SECTION E: CREATIVE CHALLENGES
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = "Creative Challenges",
                    actionText = "See All",
                    onActionClick = onOpenDailyChallenges
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ContentCatalog.dailyChallenges, key = { it.id }) { ch ->
                        val done = appState.completedChallenges.any { it.challengeId == ch.id }
                        Card(
                            onClick = onOpenDailyChallenges,
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, Color(ch.accentColorHex).copy(alpha = 0.55f)),
                            modifier = Modifier.width(214.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ch.iconEmoji, fontSize = 30.sp)
                                    Surface(
                                        color = if (done) MintGreenSoft else SunshineYellowSoft,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = if (done) "Completed ✓" else "+${ch.rewardStars} ⭐",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done) MintGreenDark else Color(0xFF9C6D00),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(ch.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    ch.prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
