package com.shritechkit.magiccoloring.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.local.ArtworkSerializer
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.AnimationType
import com.shritechkit.magiccoloring.data.model.ArtworkEntity
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.ColoringPage
import com.shritechkit.magiccoloring.data.model.Difficulty
import com.shritechkit.magiccoloring.engine.PdfSketchEngine
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawCompleteArtwork
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.MintGreenSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPinkDark
import com.shritechkit.magiccoloring.ui.theme.SunshineYellow
import com.shritechkit.magiccoloring.ui.theme.SunshineYellowSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Crisp live thumbnail for any of the 1,070 PDF sketches or saved ArtworkEntity.
 * Uses LRU-cached PdfSketchEngine rendering on Dispatchers.IO with graceful vector fallback.
 */
@Composable
fun VectorArtworkThumbnail(
    templateId: String?,
    variantSeed: Int = 0,
    snapshot: ArtworkSnapshot = ArtworkSnapshot(),
    background: CanvasBackground = CanvasBackground.WHITE,
    modifier: Modifier = Modifier,
    pdfPageIndex: Int = -1,
    renderSizePx: Int = 320
) {
    val context = LocalContext.current
    val hasArtworkEdits = snapshot.floodFills.isNotEmpty() || snapshot.strokes.isNotEmpty() || snapshot.stickers.isNotEmpty()

    val pdfBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = pdfPageIndex,
        key2 = snapshot,
        key3 = background
    ) {
        value = if (pdfPageIndex >= 0) {
            if (!hasArtworkEdits && background == CanvasBackground.WHITE) {
                PdfSketchEngine.getThumbnailBitmap(context, pdfPageIndex, sizePx = renderSizePx)
            } else {
                withContext(Dispatchers.IO) {
                    val tempPage = ColoringPage(
                        id = "thumb_$pdfPageIndex",
                        title = "",
                        categoryId = "",
                        templateId = templateId ?: "unicorn",
                        variantSeed = variantSeed,
                        difficulty = Difficulty.EASY,
                        ageGroup = AgeGroup.AGES_3_5,
                        isPremium = false,
                        animationType = AnimationType.SPARKLE_FALLBACK,
                        pdfPageIndex = pdfPageIndex
                    )
                    PdfSketchEngine.renderCompositeArtworkBitmap(
                        context = context,
                        page = tempPage,
                        snapshot = snapshot,
                        background = background,
                        sizePx = renderSizePx
                    )
                }
            }
        } else {
            null
        }
    }

    if (pdfBitmap != null) {
        Image(
            bitmap = pdfBitmap!!.asImageBitmap(),
            contentDescription = "Sketch preview",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .fillMaxSize()
                .background(Color(background.bgColor))
        )
    } else {
        val illustration = remember(templateId, variantSeed) {
            templateId?.let { VectorIllustrationLibrary.getIllustration(it, variantSeed) }
        }
        Canvas(modifier = modifier.fillMaxSize()) {
            drawCompleteArtwork(
                illustration = illustration,
                snapshot = snapshot,
                background = background,
                outlineStrokeWidth = 3.2f
            )
        }
    }
}

@Composable
fun ColoringPageCard(
    page: ColoringPage,
    isFavorite: Boolean,
    isCompleted: Boolean,
    isPremiumUnlocked: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLocked = page.isPremium && !isPremiumUnlocked
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("page_card_${page.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
            ) {
                VectorArtworkThumbnail(
                    templateId = page.templateId,
                    variantSeed = page.variantSeed,
                    pdfPageIndex = page.pdfPageIndex,
                    renderSizePx = 280
                )

                // Top-left status badge: Free / Premium / Completed
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCompleted) {
                        Surface(
                            color = MintGreenSoft,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = MintGreenDark,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text("Done", style = MaterialTheme.typography.labelSmall, color = MintGreenDark)
                            }
                        }
                    } else if (isLocked) {
                        Surface(
                            color = SunshineYellowSoft,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    contentDescription = "Premium",
                                    tint = Color(0xFFB57C00),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text("Pro", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB57C00))
                            }
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Free",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Top-right favorite heart
                Surface(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Toggle favorite",
                            tint = if (isFavorite) SoftPinkDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom-right magic animation badge
                Surface(
                    color = MagicPurple.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = "Animates",
                            tint = SunshineYellow,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text("Live", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = page.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (page.sketchNumber > 0) {
                    "#${page.sketchNumber} • ${page.difficulty.label} • ${page.ageGroup.shortLabel}"
                } else {
                    "${page.difficulty.label} • ${page.ageGroup.shortLabel}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SavedArtworkCard(
    artwork: ArtworkEntity,
    templateId: String?,
    variantSeed: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pdfPageIndex: Int = -1
) {
    val snapshot = remember(artwork.artworkDataJson) { ArtworkSerializer.decode(artwork.artworkDataJson) }
    val bg = remember(artwork.canvasBackgroundName) {
        CanvasBackground.entries.firstOrNull { it.name == artwork.canvasBackgroundName } ?: CanvasBackground.WHITE
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("artwork_card_${artwork.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                VectorArtworkThumbnail(
                    templateId = templateId,
                    variantSeed = variantSeed,
                    snapshot = snapshot,
                    background = bg,
                    pdfPageIndex = pdfPageIndex,
                    renderSizePx = 300
                )
                if (artwork.isFavorite) {
                    Surface(
                        color = Color.White.copy(alpha = 0.9f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Favorite,
                                contentDescription = "Favorite",
                                tint = SoftPinkDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                if (artwork.isCompleted) {
                    Surface(
                        color = MintGreenSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = "Finished",
                                tint = MintGreenDark,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text("Finished", style = MaterialTheme.typography.labelSmall, color = MintGreenDark)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = artwork.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (artwork.isFreehand) "Free Drawing" else "Coloring Page",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MagicTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun MagicPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingEmoji: String? = null,
    gradientColors: List<Color> = listOf(Color(0xFF9275F7), Color(0xFF7B5BF2))
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (leadingEmoji != null) {
                Text(text = leadingEmoji, fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                color = Color.White
            )
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}
