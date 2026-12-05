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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.local.ArtworkSerializer
import com.shritechkit.magiccoloring.data.model.AnimationType
import com.shritechkit.magiccoloring.data.model.ArtworkEntity
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.MagicEffectType
import com.shritechkit.magiccoloring.engine.MagicAnimatedArtworkCanvas
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.MagicTopBar
import com.shritechkit.magiccoloring.ui.components.SavedArtworkCard
import com.shritechkit.magiccoloring.ui.components.VectorArtworkThumbnail
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.SoftPinkDark
import com.shritechkit.magiccoloring.viewmodel.MagicAppUiState

private enum class GalleryTab(val label: String) {
    ALL("All"),
    COMPLETED("Completed"),
    IN_PROGRESS("Unfinished"),
    FREEHAND("Freehand"),
    FAVORITES("Favorites")
}

/**
 * Screen 19: My Gallery (Local personal art gallery with filtering & grid view)
 */
@Composable
fun MyGalleryScreen(
    appState: MagicAppUiState,
    onOpenArtworkDetail: (String) -> Unit,
    onStartColoring: () -> Unit
) {
    var activeTab by remember { mutableStateOf(GalleryTab.ALL) }

    val filtered = remember(appState.artworks, activeTab) {
        when (activeTab) {
            GalleryTab.ALL -> appState.artworks
            GalleryTab.COMPLETED -> appState.artworks.filter { it.isCompleted }
            GalleryTab.IN_PROGRESS -> appState.artworks.filter { !it.isCompleted }
            GalleryTab.FREEHAND -> appState.artworks.filter { it.isFreehand }
            GalleryTab.FAVORITES -> appState.artworks.filter { it.isFavorite }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("my_gallery_screen")
    ) {
        MagicTopBar(
            title = "My Gallery 🖼️",
            subtitle = "${appState.artworks.size} saved creations (stored privately on device)"
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GalleryTab.entries) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎨", fontSize = 58.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Your Art Gallery Awaits!", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Color a page or draw in the Magic Studio — every creation saves automatically right here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    MagicPrimaryButton(
                        text = "Start Coloring",
                        leadingEmoji = "✨",
                        onClick = onStartColoring
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 154.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { art ->
                    val page = ContentCatalog.pageById(art.coloringPageId)
                    SavedArtworkCard(
                        artwork = art,
                        templateId = page?.templateId,
                        variantSeed = page?.variantSeed ?: 0,
                        onClick = { onOpenArtworkDetail(art.id) },
                        pdfPageIndex = page?.pdfPageIndex ?: -1
                    )
                }
            }
        }
    }
}

/**
 * Screen 20: Artwork Detail Screen (Preview, Bring to Life, Edit Again, Rename, Favorite, Delete, Export)
 */
@Composable
fun ArtworkDetailScreen(
    artwork: ArtworkEntity,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onEditAgain: () -> Unit,
    onBringToLife: () -> Unit,
    onOpenExport: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler { onBack() }

    val page = remember(artwork.coloringPageId) { ContentCatalog.pageById(artwork.coloringPageId) }
    val illustration = remember(page?.id) {
        page?.let { VectorIllustrationLibrary.getIllustration(it.templateId, it.variantSeed) }
    }
    val snapshot = remember(artwork.artworkDataJson) { ArtworkSerializer.decode(artwork.artworkDataJson) }
    val bg = remember(artwork.canvasBackgroundName) {
        CanvasBackground.entries.firstOrNull { it.name == artwork.canvasBackgroundName } ?: CanvasBackground.WHITE
    }
    val effect = remember(artwork.magicEffectName) {
        MagicEffectType.entries.firstOrNull { it.name == artwork.magicEffectName } ?: MagicEffectType.NONE
    }

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember(artwork.title) { mutableStateOf(artwork.title) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("artwork_detail_screen")
    ) {
        MagicTopBar(
            title = artwork.title,
            subtitle = if (artwork.isFreehand) "Freehand Studio Art" else (page?.title ?: "Coloring Creation"),
            onBack = onBack,
            trailing = {
                Surface(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (artwork.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite artwork",
                            tint = if (artwork.isFavorite) SoftPinkDark else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .aspectRatio(1f)
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(bg.bgColor))
        ) {
            MagicAnimatedArtworkCanvas(
                illustration = illustration,
                snapshot = snapshot,
                background = bg,
                animationType = page?.animationType ?: AnimationType.SPARKLE_FALLBACK,
                magicEffect = effect,
                isPlaying = effect != MagicEffectType.NONE,
                reducedMotion = reducedMotion,
                pdfPageIndex = page?.pdfPageIndex ?: -1
            )
        }

        Spacer(Modifier.height(20.dp))

        MagicPrimaryButton(
            text = "BRING IT TO LIFE ✨",
            onClick = onBringToLife,
            gradientColors = listOf(Color(0xFFFF7EB6), MagicPurple),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("detail_bring_to_life")
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onEditAgain,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("detail_edit_again_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = MagicPurple)
                    Spacer(Modifier.width(6.dp))
                    Text("Edit Again", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                }
            }

            Surface(
                onClick = onOpenExport,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("detail_export_print_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.width(6.dp))
                    Text("Export / Print", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = { showRenameDialog = true },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Rename", style = MaterialTheme.typography.labelLarge)
                }
            }

            Surface(
                onClick = { showDeleteConfirm = true },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_delete_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Artwork", style = MaterialTheme.typography.headlineSmall) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it.take(30) },
                    label = { Text("Artwork Title") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(renameText)
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Artwork?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Are you sure you want to remove \"${artwork.title}\" from My Gallery?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Keep It") }
            }
        )
    }
}

/**
 * Screen 21: Save & Export Screen (High-resolution PNG Export + Native Android Print)
 */
@Composable
fun SaveAndExportScreen(
    title: String,
    templateId: String?,
    variantSeed: Int,
    snapshotJson: String,
    backgroundName: String,
    onBack: () -> Unit,
    onExportPng: (android.content.Context) -> Unit,
    onPrintArtwork: (android.content.Context) -> Unit,
    pdfPageIndex: Int = -1
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val snapshot = remember(snapshotJson) { ArtworkSerializer.decode(snapshotJson) }
    val bg = remember(backgroundName) {
        CanvasBackground.entries.firstOrNull { it.name == backgroundName } ?: CanvasBackground.WHITE
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("save_export_screen")
    ) {
        MagicTopBar(
            title = "Save & Print",
            subtitle = "High-resolution 1080×1080 PNG export & native print",
            onBack = onBack
        )

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .aspectRatio(1f)
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(bg.bgColor))
        ) {
            VectorArtworkThumbnail(
                templateId = templateId,
                variantSeed = variantSeed,
                snapshot = snapshot,
                background = bg,
                pdfPageIndex = pdfPageIndex,
                renderSizePx = 640
            )
        }

        Spacer(Modifier.height(22.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Private & Kid-Safe Export", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Artwork is exported directly to your device's Pictures/MagicColoring folder or sent to your local printer. Nothing is uploaded publicly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                MagicPrimaryButton(
                    text = "Export High-Res PNG Image",
                    leadingEmoji = "📸",
                    onClick = { onExportPng(context) },
                    gradientColors = listOf(MintGreenDark, Color(0xFF1F8E5B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_png_button")
                )

                Surface(
                    onClick = { onPrintArtwork(context) },
                    shape = RoundedCornerShape(28.dp),
                    color = MagicPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("print_artwork_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Print Artwork", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
