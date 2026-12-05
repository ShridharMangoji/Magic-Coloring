package com.shritechkit.magiccoloring.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.local.ArtworkSerializer
import com.shritechkit.magiccoloring.data.model.AnimationType
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.MagicEffectType
import com.shritechkit.magiccoloring.ui.screens.AppSettingsScreen
import com.shritechkit.magiccoloring.ui.screens.ArtworkCelebrationScreen
import com.shritechkit.magiccoloring.ui.screens.ArtworkDetailScreen
import com.shritechkit.magiccoloring.ui.screens.ChallengeCompletionScreen
import com.shritechkit.magiccoloring.ui.screens.ChildProfileSettingsScreen
import com.shritechkit.magiccoloring.ui.screens.ColorMixingLabScreen
import com.shritechkit.magiccoloring.ui.screens.ColoringCategoriesScreen
import com.shritechkit.magiccoloring.ui.screens.ColoringEditorScreen
import com.shritechkit.magiccoloring.ui.screens.ColoringLibraryScreen
import com.shritechkit.magiccoloring.ui.screens.ColoringPagePreviewScreen
import com.shritechkit.magiccoloring.ui.screens.DailyChallengesScreen
import com.shritechkit.magiccoloring.ui.screens.HomeScreen
import com.shritechkit.magiccoloring.ui.screens.MagicAnimationPreviewScreen
import com.shritechkit.magiccoloring.ui.screens.MagicStudioHubScreen
import com.shritechkit.magiccoloring.ui.screens.MyGalleryScreen
import com.shritechkit.magiccoloring.ui.screens.OfflineContentScreen
import com.shritechkit.magiccoloring.ui.screens.OnboardingFlowScreen
import com.shritechkit.magiccoloring.ui.screens.ParentDashboardScreen
import com.shritechkit.magiccoloring.ui.screens.ParentGateScreen
import com.shritechkit.magiccoloring.ui.screens.PrivacyAndLegalScreen
import com.shritechkit.magiccoloring.ui.screens.SaveAndExportScreen
import com.shritechkit.magiccoloring.ui.screens.SplashScreen
import com.shritechkit.magiccoloring.ui.screens.SubscriptionScreen
import com.shritechkit.magiccoloring.ui.theme.MagicColoringTheme
import com.shritechkit.magiccoloring.viewmodel.MagicViewModel

enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BOOKS("books", "Books", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    STUDIO("studio", "Studio", Icons.Rounded.Brush, Icons.Outlined.Brush),
    GALLERY("gallery", "Gallery", Icons.Rounded.Collections, Icons.Outlined.Collections),
    PARENTS("parents", "Parents", Icons.Rounded.Shield, Icons.Outlined.Shield)
}

sealed class AppDestination {
    data object Splash : AppDestination()
    data object Onboarding : AppDestination()
    data class Tab(val tab: MainTab) : AppDestination()
    data object Categories : AppDestination()
    data class PagePreview(val pageId: String) : AppDestination()
    data object ColoringEditor : AppDestination()
    data class MagicAnimation(val fromGalleryArtworkId: String? = null) : AppDestination()
    data object ArtworkCelebration : AppDestination()
    data object ColorMixingLab : AppDestination()
    data object DailyChallenges : AppDestination()
    data class ChallengeCompletion(val challengeId: String) : AppDestination()
    data class ArtworkDetail(val artworkId: String) : AppDestination()
    data class SaveAndExport(val artworkId: String?) : AppDestination()
    data object ChildProfileSettings : AppDestination()
    data object AppSettings : AppDestination()
    data object Subscription : AppDestination()
    data object OfflineContent : AppDestination()
    data object PrivacyLegal : AppDestination()
}

@Composable
fun MagicColoringApp(
    viewModel: MagicViewModel = viewModel(),
    skipSplashForTest: Boolean = false
) {
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()

    var currentDest by remember {
        mutableStateOf<AppDestination>(if (skipSplashForTest) AppDestination.Tab(MainTab.HOME) else AppDestination.Splash)
    }
    var backStack by remember { mutableStateOf<List<AppDestination>>(emptyList()) }

    fun navigateTo(dest: AppDestination) {
        if (currentDest != dest) {
            backStack = (backStack + currentDest).takeLast(12)
            currentDest = dest
        }
    }

    fun navigateTopTab(tab: MainTab) {
        backStack = emptyList()
        currentDest = AppDestination.Tab(tab)
    }

    fun navigateBack() {
        currentDest = if (backStack.isNotEmpty()) {
            val prev = backStack.last()
            backStack = backStack.dropLast(1)
            prev
        } else {
            AppDestination.Tab(MainTab.HOME)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(appState.statusBannerMessage) {
        appState.statusBannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    MagicColoringTheme(highContrast = appState.preferences.highContrast) {
        val showChrome = currentDest is AppDestination.Tab
        val activeTab = (currentDest as? AppDestination.Tab)?.tab ?: MainTab.HOME

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 700.dp

            val screenBody: @Composable (Modifier) -> Unit = { contentMod ->
                Box(modifier = contentMod.fillMaxSize()) {
                    when (val dest = currentDest) {
                        AppDestination.Splash -> SplashScreen(
                            isInitialized = appState.isInitialized,
                            onboardingCompleted = appState.preferences.onboardingCompleted,
                            reducedMotion = appState.preferences.reducedMotion,
                            onFinished = { goHome ->
                                currentDest = if (goHome) AppDestination.Tab(MainTab.HOME) else AppDestination.Onboarding
                            }
                        )

                        AppDestination.Onboarding -> OnboardingFlowScreen(
                            onComplete = { nick, age, avatar, sound, voice, reduced ->
                                viewModel.completeOnboarding(nick, age, avatar, sound, voice, reduced)
                                navigateTopTab(MainTab.HOME)
                            }
                        )

                        is AppDestination.Tab -> when (dest.tab) {
                            MainTab.HOME -> HomeScreen(
                                appState = appState,
                                onStartColoring = {
                                    viewModel.selectCategoryFilter(null)
                                    navigateTopTab(MainTab.BOOKS)
                                },
                                onOpenCategories = { navigateTo(AppDestination.Categories) },
                                onSelectCategory = { catId ->
                                    viewModel.selectCategoryFilter(catId)
                                    navigateTopTab(MainTab.BOOKS)
                                },
                                onOpenPagePreview = { pageId -> navigateTo(AppDestination.PagePreview(pageId)) },
                                onContinueArtwork = { artId ->
                                    viewModel.openExistingArtworkForEditing(artId)
                                    navigateTo(AppDestination.ColoringEditor)
                                },
                                onOpenArtworkDetail = { artId -> navigateTo(AppDestination.ArtworkDetail(artId)) },
                                onOpenDailyChallenges = { navigateTo(AppDestination.DailyChallenges) },
                                onOpenParentZone = { navigateTopTab(MainTab.PARENTS) }
                            )

                            MainTab.BOOKS -> ColoringLibraryScreen(
                                appState = appState,
                                selectedCategoryId = selectedCategoryId,
                                onSelectCategory = viewModel::selectCategoryFilter,
                                onOpenPagePreview = { pageId -> navigateTo(AppDestination.PagePreview(pageId)) },
                                onToggleFavorite = viewModel::toggleFavoritePage
                            )

                            MainTab.STUDIO -> MagicStudioHubScreen(
                                appState = appState,
                                onLaunchFreeDraw = { bg ->
                                    if (bg.isPremium && !appState.isPremiumUnlocked) {
                                        viewModel.showBanner("${bg.displayName} is a Magic Premium paper!")
                                    } else {
                                        viewModel.openFreehandStudio(bg)
                                        navigateTo(AppDestination.ColoringEditor)
                                    }
                                },
                                onOpenColorMixingLab = { navigateTo(AppDestination.ColorMixingLab) },
                                onOpenDailyChallenges = { navigateTo(AppDestination.DailyChallenges) }
                            )

                            MainTab.GALLERY -> MyGalleryScreen(
                                appState = appState,
                                onOpenArtworkDetail = { artId -> navigateTo(AppDestination.ArtworkDetail(artId)) },
                                onStartColoring = { navigateTopTab(MainTab.BOOKS) }
                            )

                            MainTab.PARENTS -> {
                                if (!appState.parentUnlocked) {
                                    ParentGateScreen(
                                        onUnlocked = { viewModel.unlockParentZone() },
                                        onCancel = { navigateTopTab(MainTab.HOME) }
                                    )
                                } else {
                                    ParentDashboardScreen(
                                        appState = appState,
                                        onOpenChildProfile = { navigateTo(AppDestination.ChildProfileSettings) },
                                        onOpenAppSettings = { navigateTo(AppDestination.AppSettings) },
                                        onOpenSubscription = { navigateTo(AppDestination.Subscription) },
                                        onOpenOfflineContent = { navigateTo(AppDestination.OfflineContent) },
                                        onOpenPrivacyLegal = { navigateTo(AppDestination.PrivacyLegal) },
                                        onLockParentZone = {
                                            viewModel.lockParentZone()
                                            navigateTopTab(MainTab.HOME)
                                        }
                                    )
                                }
                            }
                        }

                        AppDestination.Categories -> ColoringCategoriesScreen(
                            onBack = { navigateBack() },
                            onSelectCategory = { catId ->
                                viewModel.selectCategoryFilter(catId)
                                navigateTopTab(MainTab.BOOKS)
                            }
                        )

                        is AppDestination.PagePreview -> {
                            val page = ContentCatalog.pageById(dest.pageId) ?: ContentCatalog.coloringPages.first()
                            ColoringPagePreviewScreen(
                                page = page,
                                isFavorite = appState.favoritePageIds.contains(page.id),
                                isPremiumUnlocked = appState.isPremiumUnlocked,
                                onBack = { navigateBack() },
                                onToggleFavorite = { viewModel.toggleFavoritePage(page.id) },
                                onStartColoring = {
                                    viewModel.openColoringPage(page.id)
                                    navigateTo(AppDestination.ColoringEditor)
                                },
                                onOpenParentZoneForPremium = { navigateTopTab(MainTab.PARENTS) }
                            )
                        }

                        AppDestination.ColoringEditor -> ColoringEditorScreen(
                            editorState = editorState,
                            isPremiumUnlocked = appState.isPremiumUnlocked,
                            onBack = { navigateBack() },
                            onSelectTool = viewModel::selectTool,
                            onSelectColor = viewModel::selectColor,
                            onBrushSizeChange = viewModel::setBrushSize,
                            onBrushAlphaChange = viewModel::setBrushAlpha,
                            onSelectStamp = viewModel::setStampEmoji,
                            onSelectBackground = viewModel::setCanvasBackground,
                            onTapBucketFill = viewModel::tapCanvasBucketFill,
                            onCommitStroke = viewModel::commitFreehandStroke,
                            onAddSticker = viewModel::addSticker,
                            onSelectStickerAt = viewModel::selectStickerAt,
                            onMoveSelectedSticker = viewModel::moveSelectedSticker,
                            onCommitStickerTransform = viewModel::commitStickerTransform,
                            onScaleSticker = viewModel::scaleSelectedSticker,
                            onRotateSticker = viewModel::rotateSelectedSticker,
                            onDeleteSticker = viewModel::deleteSelectedSticker,
                            onUndo = viewModel::undo,
                            onRedo = viewModel::redo,
                            onClearLayer = viewModel::clearStrokesLayer,
                            onResetCanvas = viewModel::resetCanvas,
                            onSaveDraft = {
                                viewModel.saveCurrentArtwork(markCompleted = false, playChime = true)
                                viewModel.showBanner("Artwork saved to My Gallery!")
                            },
                            onFinishAndCelebrate = {
                                val activeChallengeId = editorState.activeChallengeId
                                viewModel.saveCurrentArtwork(markCompleted = true, playChime = true) {
                                    if (activeChallengeId != null) {
                                        navigateTo(AppDestination.ChallengeCompletion(activeChallengeId))
                                    } else {
                                        navigateTo(AppDestination.ArtworkCelebration)
                                    }
                                }
                            },
                            onBringToLife = {
                                viewModel.saveCurrentArtwork(markCompleted = false, playChime = false)
                                navigateTo(AppDestination.MagicAnimation(fromGalleryArtworkId = null))
                            },
                            onRenameTitle = viewModel::updateCurrentArtworkTitle
                        )

                        is AppDestination.MagicAnimation -> {
                            val galleryArt = dest.fromGalleryArtworkId?.let { id ->
                                appState.artworks.firstOrNull { it.id == id }
                            }
                            if (galleryArt != null) {
                                val page = ContentCatalog.pageById(galleryArt.coloringPageId)
                                val snap = remember(galleryArt.artworkDataJson) { ArtworkSerializer.decode(galleryArt.artworkDataJson) }
                                val bg = CanvasBackground.entries.firstOrNull { it.name == galleryArt.canvasBackgroundName } ?: CanvasBackground.WHITE
                                var localEffect by remember(galleryArt.id, galleryArt.magicEffectName) {
                                    mutableStateOf(
                                        MagicEffectType.entries.firstOrNull { it.name == galleryArt.magicEffectName }
                                            ?: MagicEffectType.NONE
                                    )
                                }
                                MagicAnimationPreviewScreen(
                                    title = galleryArt.title,
                                    templateId = page?.templateId,
                                    variantSeed = page?.variantSeed ?: 0,
                                    snapshot = snap,
                                    background = bg,
                                    animationType = page?.animationType ?: AnimationType.SPARKLE_FALLBACK,
                                    selectedEffect = localEffect,
                                    reducedMotion = appState.preferences.reducedMotion,
                                    onSelectEffect = { eff ->
                                        localEffect = eff
                                        viewModel.setMagicEffect(eff)
                                    },
                                    onToggleReducedMotion = viewModel::setReducedMotion,
                                    onSaveToGallery = {
                                        viewModel.showBanner("Saved in My Gallery!")
                                        navigateTopTab(MainTab.GALLERY)
                                    },
                                    onExportAndPrint = { navigateTo(AppDestination.SaveAndExport(galleryArt.id)) },
                                    onBack = { navigateBack() },
                                    pdfPageIndex = page?.pdfPageIndex ?: -1
                                )
                            } else {
                                MagicAnimationPreviewScreen(
                                    title = editorState.title,
                                    templateId = editorState.coloringPage?.templateId,
                                    variantSeed = editorState.coloringPage?.variantSeed ?: 0,
                                    snapshot = editorState.snapshot,
                                    background = editorState.canvasBackground,
                                    animationType = editorState.coloringPage?.animationType ?: AnimationType.SPARKLE_FALLBACK,
                                    selectedEffect = editorState.magicEffect,
                                    reducedMotion = appState.preferences.reducedMotion,
                                    onSelectEffect = viewModel::setMagicEffect,
                                    onToggleReducedMotion = viewModel::setReducedMotion,
                                    onSaveToGallery = {
                                        viewModel.saveCurrentArtwork(markCompleted = true, playChime = true)
                                        viewModel.showBanner("Saved your animated creation to My Gallery!")
                                        navigateTopTab(MainTab.GALLERY)
                                    },
                                    onExportAndPrint = { navigateTo(AppDestination.SaveAndExport(editorState.artworkId)) },
                                    onBack = { navigateBack() },
                                    pdfPageIndex = editorState.coloringPage?.pdfPageIndex ?: -1
                                )
                            }
                        }

                        AppDestination.ArtworkCelebration -> ArtworkCelebrationScreen(
                            title = editorState.title,
                            templateId = editorState.coloringPage?.templateId,
                            variantSeed = editorState.coloringPage?.variantSeed ?: 0,
                            snapshot = editorState.snapshot,
                            background = editorState.canvasBackground,
                            animationType = editorState.coloringPage?.animationType ?: AnimationType.SPARKLE_FALLBACK,
                            reducedMotion = appState.preferences.reducedMotion,
                            onBringToLife = { navigateTo(AppDestination.MagicAnimation(null)) },
                            onSaveToGallery = {
                                viewModel.saveCurrentArtwork(markCompleted = true, playChime = true)
                                navigateTopTab(MainTab.GALLERY)
                            },
                            onColorAnother = { navigateTopTab(MainTab.BOOKS) },
                            onReturnHome = { navigateTopTab(MainTab.HOME) },
                            pdfPageIndex = editorState.coloringPage?.pdfPageIndex ?: -1,
                            onRenameArtwork = viewModel::updateCurrentArtworkTitle
                        )

                        AppDestination.ColorMixingLab -> ColorMixingLabScreen(
                            onBack = { navigateBack() },
                            onSpeakTip = { viewModel.audio.speakGuidance(it) },
                            onPlayMixSound = { viewModel.audio.playFillPop() }
                        )

                        AppDestination.DailyChallenges -> DailyChallengesScreen(
                            appState = appState,
                            onBack = { navigateBack() },
                            onStartChallenge = { ch ->
                                if (ch.isFreeDraw || ch.linkedPageId == null) {
                                    viewModel.openFreehandStudio(
                                        background = CanvasBackground.WHITE,
                                        challengeId = ch.id,
                                        initialTitle = ch.title
                                    )
                                } else {
                                    viewModel.openColoringPage(ch.linkedPageId, challengeId = ch.id)
                                }
                                navigateTo(AppDestination.ColoringEditor)
                            }
                        )

                        is AppDestination.ChallengeCompletion -> {
                            val challenge = ContentCatalog.dailyChallenges.firstOrNull { it.id == dest.challengeId }
                                ?: ContentCatalog.dailyChallenges.first()
                            ChallengeCompletionScreen(
                                challenge = challenge,
                                onContinueExploring = { navigateTo(AppDestination.DailyChallenges) },
                                onReturnHome = { navigateTopTab(MainTab.HOME) }
                            )
                        }

                        is AppDestination.ArtworkDetail -> {
                            val art = appState.artworks.firstOrNull { it.id == dest.artworkId }
                            if (art == null) {
                                navigateTopTab(MainTab.GALLERY)
                            } else {
                                ArtworkDetailScreen(
                                    artwork = art,
                                    reducedMotion = appState.preferences.reducedMotion,
                                    onBack = { navigateBack() },
                                    onEditAgain = {
                                        viewModel.openExistingArtworkForEditing(art.id)
                                        navigateTo(AppDestination.ColoringEditor)
                                    },
                                    onBringToLife = { navigateTo(AppDestination.MagicAnimation(art.id)) },
                                    onOpenExport = { navigateTo(AppDestination.SaveAndExport(art.id)) },
                                    onToggleFavorite = { viewModel.toggleArtworkFavorite(art) },
                                    onRename = { newName -> viewModel.renameArtwork(art.id, newName) },
                                    onDelete = {
                                        viewModel.deleteArtwork(art.id)
                                        navigateTopTab(MainTab.GALLERY)
                                    }
                                )
                            }
                        }

                        is AppDestination.SaveAndExport -> {
                            val art = dest.artworkId?.let { id -> appState.artworks.firstOrNull { it.id == id } }
                            val page = ContentCatalog.pageById(art?.coloringPageId ?: editorState.coloringPage?.id)
                            val title = art?.title ?: editorState.title
                            val snapJson = art?.artworkDataJson ?: ArtworkSerializer.encode(editorState.snapshot)
                            val bgName = art?.canvasBackgroundName ?: editorState.canvasBackground.name
                            SaveAndExportScreen(
                                title = title,
                                templateId = page?.templateId,
                                variantSeed = page?.variantSeed ?: 0,
                                snapshotJson = snapJson,
                                backgroundName = bgName,
                                onBack = { navigateBack() },
                                onExportPng = { ctx ->
                                    val bmp = if (art != null) viewModel.renderArtworkBitmap(art) else viewModel.renderCurrentEditorBitmap()
                                    viewModel.exportArtworkPng(ctx, bmp, title)
                                },
                                onPrintArtwork = { ctx ->
                                    val bmp = if (art != null) viewModel.renderArtworkBitmap(art) else viewModel.renderCurrentEditorBitmap()
                                    viewModel.printArtwork(ctx, bmp, title)
                                },
                                pdfPageIndex = page?.pdfPageIndex ?: -1
                            )
                        }

                        AppDestination.ChildProfileSettings -> ChildProfileSettingsScreen(
                            appState = appState,
                            onBack = { navigateBack() },
                            onSaveProfile = viewModel::saveChildProfile,
                            onSwitchProfile = viewModel::switchProfile,
                            onDeleteProfile = viewModel::deleteChildProfile
                        )

                        AppDestination.AppSettings -> AppSettingsScreen(
                            appState = appState,
                            onBack = { navigateBack() },
                            onSoundEffectsChange = viewModel::setSoundEffectsEnabled,
                            onMusicChange = viewModel::setBackgroundMusicEnabled,
                            onVolumeChange = viewModel::setAudioVolume,
                            onMuteChange = viewModel::setMuted,
                            onReducedMotionChange = viewModel::setReducedMotion,
                            onHighContrastChange = viewModel::setHighContrast,
                            onVoiceGuidanceChange = viewModel::setVoiceGuidanceEnabled,
                            onLanguageChange = viewModel::setLanguage
                        )

                        AppDestination.Subscription -> SubscriptionScreen(
                            appState = appState,
                            onBack = { navigateBack() },
                            onSelectPlan = viewModel::selectSubscriptionPlan,
                            onRestorePurchases = viewModel::restorePurchases
                        )

                        AppDestination.OfflineContent -> OfflineContentScreen(
                            appState = appState,
                            onBack = { navigateBack() },
                            onToggleOfflineOnly = viewModel::setOfflineModeOnly,
                            onTogglePack = viewModel::toggleOfflinePack
                        )

                        AppDestination.PrivacyLegal -> PrivacyAndLegalScreen(
                            appState = appState,
                            onBack = { navigateBack() },
                            onParentalConsentChange = viewModel::setParentalConsent,
                            onExportLocalData = viewModel::exportParentData,
                            onDeleteAllData = {
                                viewModel.deleteAllData()
                                navigateTopTab(MainTab.HOME)
                            }
                        )
                    }
                }
            }

            if (showChrome && isExpandedScreen) {
                // Canonical Tablet / Foldable NavigationRail layout
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                        screenBody(Modifier.weight(1f))
                    }
                }
            } else if (showChrome) {
                // Mobile Bottom NavigationBar layout
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    screenBody(Modifier.padding(innerPadding))
                }
            } else {
                // Full-screen immersive flows (Splash, Onboarding, Coloring Editor, Celebration, Animation, Sub-screens)
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    val usesOwnPadding = currentDest == AppDestination.ColoringEditor ||
                        currentDest == AppDestination.Splash ||
                        currentDest == AppDestination.Onboarding ||
                        currentDest is AppDestination.MagicAnimation ||
                        currentDest == AppDestination.ArtworkCelebration ||
                        currentDest is AppDestination.ChallengeCompletion
                    screenBody(if (usesOwnPadding) Modifier else Modifier.padding(innerPadding))
                }
            }
        }
    }
}
