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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.model.ColoringPage
import com.shritechkit.magiccoloring.ui.components.ColoringPageCard
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.MagicTopBar
import com.shritechkit.magiccoloring.ui.components.VectorArtworkThumbnail
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MagicPurpleSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPinkDark
import com.shritechkit.magiccoloring.ui.theme.SunshineYellow
import com.shritechkit.magiccoloring.ui.theme.SunshineYellowSoft
import com.shritechkit.magiccoloring.viewmodel.MagicAppUiState

/**
 * Screen 6: Coloring Categories (All 12 Illustrated Coloring Worlds)
 */
@Composable
fun ColoringCategoriesScreen(
    onBack: () -> Unit,
    onSelectCategory: (String) -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("categories_screen")
    ) {
        MagicTopBar(
            title = "Coloring Worlds",
            subtitle = "12 magical themes • ${ContentCatalog.coloringPages.size} named sketches",
            onBack = onBack
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ContentCatalog.categories, key = { it.id }) { cat ->
                val count = ContentCatalog.coloringPages.count { it.categoryId == cat.id }
                Card(
                    onClick = { onSelectCategory(cat.id) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(cat.softColorHex)),
                    border = BorderStroke(1.5.dp, Color(cat.accentColorHex).copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("category_grid_${cat.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp, modifier = Modifier.size(56.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(cat.iconEmoji, fontSize = 30.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(cat.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        Surface(color = Color.White.copy(alpha = 0.85f), shape = RoundedCornerShape(10.dp)) {
                            Text(
                                "$count Sketches",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(cat.accentColorHex),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class LibraryFilterTab(val label: String) {
    ALL("All"),
    FREE("Free"),
    FEATURED("Featured"),
    RECENT("New"),
    FAVORITES("Favorites"),
    COMPLETED("Completed")
}

/**
 * Screen 7: Coloring Page Library (108 pages with category filter, search, collections, favorites & completion)
 */
@Composable
fun ColoringLibraryScreen(
    appState: MagicAppUiState,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    onOpenPagePreview: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(LibraryFilterTab.ALL) }

    val filteredPages = remember(
        selectedCategoryId,
        searchQuery,
        activeFilter,
        appState.favoritePageIds,
        appState.completedPageIds
    ) {
        ContentCatalog.coloringPages.filter { page ->
            val matchCat = selectedCategoryId == null || page.categoryId == selectedCategoryId
            val cleanQuery = searchQuery.trim().removePrefix("#")
            val matchQuery = cleanQuery.isBlank() ||
                page.title.contains(cleanQuery, ignoreCase = true) ||
                page.sketchNumber.toString() == cleanQuery ||
                (ContentCatalog.categoryById(page.categoryId)?.title?.contains(cleanQuery, ignoreCase = true) == true)
            val matchTab = when (activeFilter) {
                LibraryFilterTab.ALL -> true
                LibraryFilterTab.FREE -> !page.isPremium
                LibraryFilterTab.FEATURED -> page.isFeatured
                LibraryFilterTab.RECENT -> page.isRecentlyAdded
                LibraryFilterTab.FAVORITES -> appState.favoritePageIds.contains(page.id)
                LibraryFilterTab.COMPLETED -> appState.completedPageIds.contains(page.id)
            }
            matchCat && matchQuery && matchTab
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("coloring_library_screen")
    ) {
        MagicTopBar(
            title = "Coloring Books",
            subtitle = "${filteredPages.size} of ${ContentCatalog.coloringPages.size} named sketches"
        )

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search Teddy, T-Rex, Diwali, #1070...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("library_search_input")
        )

        Spacer(Modifier.height(8.dp))

        // Category pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("✨ All Worlds") }
                )
            }
            items(ContentCatalog.categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedCategoryId == cat.id,
                    onClick = { onSelectCategory(cat.id) },
                    label = { Text("${cat.iconEmoji} ${cat.title}") }
                )
            }
        }

        // Collection filter pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LibraryFilterTab.entries) { tab ->
                FilterChip(
                    selected = activeFilter == tab,
                    onClick = { activeFilter = tab },
                    label = { Text(tab.label) }
                )
            }
        }

        if (filteredPages.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Text("🎨", fontSize = 52.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("No pages match right now!", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Try choosing All Worlds or clearing your search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                items(filteredPages, key = { it.id }) { page ->
                    ColoringPageCard(
                        page = page,
                        isFavorite = appState.favoritePageIds.contains(page.id),
                        isCompleted = appState.completedPageIds.contains(page.id),
                        isPremiumUnlocked = appState.isPremiumUnlocked,
                        onClick = { onOpenPagePreview(page.id) },
                        onToggleFavorite = { onToggleFavorite(page.id) }
                    )
                }
            }
        }
    }
}

/**
 * Screen 8: Coloring Page Preview
 */
@Composable
fun ColoringPagePreviewScreen(
    page: ColoringPage,
    isFavorite: Boolean,
    isPremiumUnlocked: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartColoring: () -> Unit,
    onOpenParentZoneForPremium: () -> Unit
) {
    BackHandler { onBack() }
    val category = ContentCatalog.categoryById(page.categoryId)
    val isLocked = page.isPremium && !isPremiumUnlocked

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("page_preview_screen")
    ) {
        MagicTopBar(
            title = page.title,
            subtitle = if (page.sketchNumber > 0) {
                "${category?.iconEmoji ?: "🎨"} ${category?.title ?: "Coloring World"} • Sketch #${page.sketchNumber} of ${ContentCatalog.coloringPages.size}"
            } else {
                "${category?.iconEmoji ?: "🎨"} ${category?.title ?: "Coloring World"}"
            },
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
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) SoftPinkDark else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(10.dp))

        // Large Sketch Preview Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .aspectRatio(1f)
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(12.dp)
        ) {
            VectorArtworkThumbnail(
                templateId = page.templateId,
                variantSeed = page.variantSeed,
                pdfPageIndex = page.pdfPageIndex,
                renderSizePx = 560
            )
        }

        Spacer(Modifier.height(18.dp))

        // Metadata badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PreviewInfoPill("${page.difficulty.label} Level", MagicPurpleSoft, MagicPurple)
            PreviewInfoPill(page.ageGroup.label, SunshineYellowSoft, Color(0xFF9C6D00))
            PreviewInfoPill(if (page.isPremium) "Magic Pro" else "Free", Color(0xFFE6FAEF), Color(0xFF2FA36B))
        }

        Spacer(Modifier.height(14.dp))

        // Animation showcase card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = MagicPurpleSoft, modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MagicPurple)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Magic Animation: ${page.animationType.displayName}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        page.animationType.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        if (isLocked) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    onClick = onOpenParentZoneForPremium,
                    shape = RoundedCornerShape(28.dp),
                    color = SunshineYellow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("unlock_premium_parent_gate_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF39344B))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Ask a Parent to Unlock Pro",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF39344B)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Purchases are safely protected behind the Parent Gate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            MagicPrimaryButton(
                text = "START COLORING",
                leadingEmoji = "🖌️",
                onClick = onStartColoring,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .testTag("preview_start_coloring_button")
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PreviewInfoPill(label: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(14.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
