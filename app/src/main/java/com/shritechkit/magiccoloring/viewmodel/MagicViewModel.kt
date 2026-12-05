package com.shritechkit.magiccoloring.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shritechkit.magiccoloring.data.MagicRepository
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.local.AppPreferences
import com.shritechkit.magiccoloring.data.local.ArtworkSerializer
import com.shritechkit.magiccoloring.data.local.MagicDatabase
import com.shritechkit.magiccoloring.data.local.PreferencesRepository
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.ArtworkEntity
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.ChildProfileEntity
import com.shritechkit.magiccoloring.data.model.ColoringPage
import com.shritechkit.magiccoloring.data.model.CompletedChallengeEntity
import com.shritechkit.magiccoloring.data.model.DrawStroke
import com.shritechkit.magiccoloring.data.model.DrawingTool
import com.shritechkit.magiccoloring.data.model.FloodFillPoint
import com.shritechkit.magiccoloring.data.model.MagicEffectType
import com.shritechkit.magiccoloring.data.model.PlacedSticker
import com.shritechkit.magiccoloring.data.model.StickerItem
import com.shritechkit.magiccoloring.data.model.StrokePoint
import com.shritechkit.magiccoloring.data.model.SubscriptionPlan
import com.shritechkit.magiccoloring.engine.ExportAndPrintHelper
import com.shritechkit.magiccoloring.engine.MagicAudioManager
import com.shritechkit.magiccoloring.engine.PdfSketchEngine
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.UUID

data class EditorUiState(
    val artworkId: String? = null,
    val coloringPage: ColoringPage? = null,
    val isFreehand: Boolean = false,
    val title: String = "My Magic Art",
    val activeChallengeId: String? = null,
    val snapshot: ArtworkSnapshot = ArtworkSnapshot(),
    val undoStack: List<ArtworkSnapshot> = emptyList(),
    val redoStack: List<ArtworkSnapshot> = emptyList(),
    val selectedTool: DrawingTool = DrawingTool.BUCKET_FILL,
    val selectedColorHex: Long = 0xFF9275F7,
    val brushSizeNorm: Float = 0.026f,
    val brushAlpha: Float = 1f,
    val selectedStampEmoji: String = "⭐",
    val canvasBackground: CanvasBackground = CanvasBackground.WHITE,
    val magicEffect: MagicEffectType = MagicEffectType.NONE,
    val selectedStickerId: String? = null,
    val isSavedRecently: Boolean = false,
    val lastFilledRegionName: String? = null
) {
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
}

data class MagicAppUiState(
    val isInitialized: Boolean = false,
    val preferences: AppPreferences = AppPreferences(),
    val activeProfile: ChildProfileEntity? = null,
    val allProfiles: List<ChildProfileEntity> = emptyList(),
    val artworks: List<ArtworkEntity> = emptyList(),
    val favoritePageIds: Set<String> = emptySet(),
    val completedChallenges: List<CompletedChallengeEntity> = emptyList(),
    val downloadedPackIds: Set<String> = emptySet(),
    val parentUnlocked: Boolean = false,
    val statusBannerMessage: String? = null
) {
    val isPremiumUnlocked: Boolean
        get() = preferences.subscriptionPlan == SubscriptionPlan.PREMIUM ||
            preferences.subscriptionPlan == SubscriptionPlan.FAMILY

    val totalStarsEarned: Int
        get() = completedChallenges.sumOf { it.starsEarned } + (artworks.count { it.isCompleted } * 3)

    val completedPageIds: Set<String>
        get() = artworks.filter { it.isCompleted && it.coloringPageId != null }
            .mapNotNull { it.coloringPageId }
            .toSet()
}

class MagicViewModel(application: Application) : AndroidViewModel(application) {
    private val db = MagicDatabase.getInstance(application)
    private val prefsRepo = PreferencesRepository(application)
    private val repository = MagicRepository(
        profileDao = db.childProfileDao(),
        artworkDao = db.artworkDao(),
        favoritePageDao = db.favoritePageDao(),
        challengeDao = db.challengeDao(),
        downloadedPackDao = db.downloadedPackDao(),
        prefsRepo = prefsRepo
    )

    val audio = MagicAudioManager(application)

    private val _parentUnlocked = MutableStateFlow(false)
    private val _statusBanner = MutableStateFlow<String?>(null)
    private val _initialized = MutableStateFlow(false)

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _previewPageId = MutableStateFlow<String?>(null)
    val previewPageId: StateFlow<String?> = _previewPageId.asStateFlow()

    private val _activeGalleryArtworkId = MutableStateFlow<String?>(null)
    val activeGalleryArtworkId: StateFlow<String?> = _activeGalleryArtworkId.asStateFlow()

    private val _lastCompletedChallengeId = MutableStateFlow<String?>(null)
    val lastCompletedChallengeId: StateFlow<String?> = _lastCompletedChallengeId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val profileScopedData = repository.activeProfile.flatMapLatest { profile ->
        if (profile == null) {
            flowOf(Triple(emptyList<ArtworkEntity>(), emptyList<String>(), emptyList<CompletedChallengeEntity>()))
        } else {
            combine(
                repository.observeArtworks(profile.id),
                repository.observeFavoritePageIds(profile.id),
                repository.observeCompletedChallenges(profile.id)
            ) { arts, favs, challenges ->
                Triple(arts, favs, challenges)
            }
        }
    }

    val appState: StateFlow<MagicAppUiState> = combine(
        combine(
            _initialized,
            repository.preferences,
            repository.activeProfile,
            repository.allProfiles,
            repository.downloadedPackIds
        ) { init, prefs, active, all, packs ->
            // Sync audio settings live
            audio.soundEnabled = prefs.soundEffectsEnabled
            audio.voiceEnabled = prefs.voiceGuidanceEnabled
            audio.isMuted = prefs.isMuted
            audio.volume = prefs.audioVolume
            BaseState(init, prefs, active, all, packs.toSet())
        },
        profileScopedData,
        _parentUnlocked,
        _statusBanner
    ) { base, scoped, parentUnlocked, banner ->
        MagicAppUiState(
            isInitialized = base.initialized,
            preferences = base.prefs,
            activeProfile = base.activeProfile,
            allProfiles = base.allProfiles,
            artworks = scoped.first,
            favoritePageIds = scoped.second.toSet(),
            completedChallenges = scoped.third,
            downloadedPackIds = base.downloadedPacks,
            parentUnlocked = parentUnlocked,
            statusBannerMessage = banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MagicAppUiState()
    )

    private data class BaseState(
        val initialized: Boolean,
        val prefs: AppPreferences,
        val activeProfile: ChildProfileEntity?,
        val allProfiles: List<ChildProfileEntity>,
        val downloadedPacks: Set<String>
    )

    init {
        ContentCatalog.initialize(application)
        viewModelScope.launch {
            repository.ensureDefaultProfileAndStarterPack()
            _initialized.value = true
        }
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun selectCategoryFilter(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun setPreviewPage(pageId: String) {
        _previewPageId.value = pageId
    }

    fun setActiveGalleryArtwork(artworkId: String) {
        _activeGalleryArtworkId.value = artworkId
    }

    fun unlockParentZone() {
        _parentUnlocked.value = true
    }

    fun lockParentZone() {
        _parentUnlocked.value = false
    }

    // --- Onboarding & Profile ---

    fun completeOnboarding(
        nickname: String,
        ageGroup: AgeGroup,
        avatarId: String,
        soundEnabled: Boolean,
        voiceGuidance: Boolean,
        reducedMotion: Boolean
    ) {
        viewModelScope.launch {
            val currentId = appState.value.activeProfile?.id ?: "profile_default"
            repository.saveProfile(currentId, nickname, ageGroup, avatarId, makeActive = true)
            repository.setSoundEffectsEnabled(soundEnabled)
            repository.setVoiceGuidanceEnabled(voiceGuidance)
            repository.setReducedMotion(reducedMotion)
            repository.setOnboardingCompleted(true)
            audio.playCelebrationFanfare()
        }
    }

    fun saveChildProfile(
        id: String?,
        nickname: String,
        ageGroup: AgeGroup,
        avatarId: String
    ) {
        viewModelScope.launch {
            repository.saveProfile(id, nickname, ageGroup, avatarId, makeActive = true)
            showBanner("Saved profile for ${nickname.ifBlank { "Little Artist" }}!")
        }
    }

    fun switchProfile(profileId: String) {
        viewModelScope.launch {
            repository.switchActiveProfile(profileId)
        }
    }

    fun deleteChildProfile(profileId: String) {
        viewModelScope.launch {
            if (appState.value.allProfiles.size <= 1) {
                showBanner("At least one artist profile is needed.")
                return@launch
            }
            repository.deleteProfile(profileId)
            val fallback = appState.value.allProfiles.firstOrNull { it.id != profileId }
            if (fallback != null) {
                repository.switchActiveProfile(fallback.id)
            }
        }
    }

    // --- Opening Coloring Pages, Freehand Studio, and Existing Artworks ---

    fun openColoringPage(pageId: String, challengeId: String? = null) {
        val page = ContentCatalog.pageById(pageId) ?: return
        val profile = appState.value.activeProfile
        viewModelScope.launch {
            val existingDraft = if (profile != null) {
                repository.getLatestDraftForPage(profile.id, page.id)
            } else null

            val snapshot = existingDraft?.let { ArtworkSerializer.decode(it.artworkDataJson) }
                ?: ArtworkSnapshot()
            val bg = existingDraft?.let {
                CanvasBackground.entries.firstOrNull { b -> b.name == it.canvasBackgroundName }
            } ?: CanvasBackground.WHITE
            val effect = existingDraft?.let {
                MagicEffectType.entries.firstOrNull { e -> e.name == it.magicEffectName }
            } ?: MagicEffectType.NONE

            val defaultTool = if (profile?.ageGroup == AgeGroup.AGES_3_5) {
                DrawingTool.BUCKET_FILL
            } else {
                DrawingTool.BUCKET_FILL
            }

            _editorState.value = EditorUiState(
                artworkId = existingDraft?.id,
                coloringPage = page,
                isFreehand = false,
                title = existingDraft?.title ?: page.title,
                activeChallengeId = challengeId,
                snapshot = snapshot,
                undoStack = emptyList(),
                redoStack = emptyList(),
                selectedTool = defaultTool,
                selectedColorHex = 0xFF9275F7,
                canvasBackground = bg,
                magicEffect = effect,
                isSavedRecently = existingDraft != null
            )

            if (appState.value.preferences.voiceGuidanceEnabled && profile?.ageGroup == AgeGroup.AGES_3_5) {
                audio.speakGuidance("Tap a color below, then tap the picture to paint!")
            }
        }
    }

    fun openFreehandStudio(
        background: CanvasBackground = CanvasBackground.WHITE,
        challengeId: String? = null,
        initialTitle: String = "My Magic Drawing"
    ) {
        _editorState.value = EditorUiState(
            artworkId = null,
            coloringPage = null,
            isFreehand = true,
            title = initialTitle,
            activeChallengeId = challengeId,
            snapshot = ArtworkSnapshot(),
            undoStack = emptyList(),
            redoStack = emptyList(),
            selectedTool = DrawingTool.PAINTBRUSH,
            selectedColorHex = 0xFFFF7EB6,
            canvasBackground = background,
            magicEffect = MagicEffectType.NONE
        )
    }

    fun openExistingArtworkForEditing(artworkId: String) {
        viewModelScope.launch {
            val art = repository.getArtworkById(artworkId) ?: return@launch
            val page = art.coloringPageId?.let { ContentCatalog.pageById(it) }
            val snapshot = ArtworkSerializer.decode(art.artworkDataJson)
            val bg = CanvasBackground.entries.firstOrNull { it.name == art.canvasBackgroundName }
                ?: CanvasBackground.WHITE
            val effect = MagicEffectType.entries.firstOrNull { it.name == art.magicEffectName }
                ?: MagicEffectType.NONE

            _editorState.value = EditorUiState(
                artworkId = art.id,
                coloringPage = page,
                isFreehand = art.isFreehand || page == null,
                title = art.title,
                snapshot = snapshot,
                undoStack = emptyList(),
                redoStack = emptyList(),
                selectedTool = if (art.isFreehand || page == null) DrawingTool.PAINTBRUSH else DrawingTool.BUCKET_FILL,
                canvasBackground = bg,
                magicEffect = effect
            )
        }
    }

    // --- Editor Tool & Drawing Actions ---

    fun selectTool(tool: DrawingTool) {
        if (tool.isPremium && !appState.value.isPremiumUnlocked) {
            showBanner("${tool.displayName} is part of Magic Premium (ask a parent in Parent Zone).")
            return
        }
        _editorState.update { it.copy(selectedTool = tool, selectedStickerId = null) }
    }

    fun selectColor(colorHex: Long) {
        _editorState.update { it.copy(selectedColorHex = colorHex) }
        audio.playBrushSoft()
    }

    fun setBrushSize(sizeNorm: Float) {
        _editorState.update { it.copy(brushSizeNorm = sizeNorm.coerceIn(0.010f, 0.075f)) }
    }

    fun setBrushAlpha(alpha: Float) {
        _editorState.update { it.copy(brushAlpha = alpha.coerceIn(0.25f, 1f)) }
    }

    fun setStampEmoji(emoji: String) {
        _editorState.update { it.copy(selectedStampEmoji = emoji, selectedTool = DrawingTool.STAMP) }
    }

    fun setCanvasBackground(bg: CanvasBackground) {
        if (bg.isPremium && !appState.value.isPremiumUnlocked) {
            showBanner("${bg.displayName} is a Magic Premium paper!")
            return
        }
        _editorState.update { it.copy(canvasBackground = bg) }
        autoSaveDraft()
    }

    fun setMagicEffect(effect: MagicEffectType) {
        _editorState.update { it.copy(magicEffect = effect) }
        if (effect != MagicEffectType.NONE) audio.playGlitterSparkle()
        val artId = _editorState.value.artworkId
        if (artId != null) {
            viewModelScope.launch {
                repository.updateArtworkMagicEffect(artId, effect)
            }
        }
    }

    fun updateCurrentArtworkTitle(newTitle: String) {
        val cleaned = newTitle.trim().take(36)
        if (cleaned.isEmpty()) return
        _editorState.update { it.copy(title = cleaned) }
        val artId = _editorState.value.artworkId
        if (artId != null) {
            viewModelScope.launch {
                repository.renameArtwork(artId, cleaned)
            }
        } else {
            autoSaveDraft()
        }
        showBanner("Named your creation \"$cleaned\"!")
    }

    fun tapCanvasBucketFill(normX: Float, normY: Float) {
        val state = _editorState.value
        val page = state.coloringPage ?: return
        val prev = state.snapshot

        if (page.pdfPageIndex >= 0) {
            val fillPoint = FloodFillPoint(
                normX = normX.coerceIn(0f, 1f),
                normY = normY.coerceIn(0f, 1f),
                colorArgb = state.selectedColorHex
            )
            // Keep vector fallback in sync too if running in environments without native PdfRenderer
            val illustration = VectorIllustrationLibrary.getIllustration(page.templateId, page.variantSeed)
            val fallbackRegion = VectorGeometryEngine.hitTestRegion(illustration, normX, normY)
            val updatedRegions = if (fallbackRegion != null) {
                prev.regionColors.toMutableMap().apply { put(fallbackRegion.id, state.selectedColorHex) }
            } else {
                prev.regionColors
            }
            val next = prev.copy(
                regionColors = updatedRegions,
                floodFills = prev.floodFills + fillPoint
            )
            pushSnapshot(next, lastFilled = page.title)
            audio.playFillPop()
            autoSaveDraft()
            return
        }

        val illustration = VectorIllustrationLibrary.getIllustration(page.templateId, page.variantSeed)
        val region = VectorGeometryEngine.hitTestRegion(illustration, normX, normY) ?: return

        val newColors = prev.regionColors.toMutableMap().apply {
            put(region.id, state.selectedColorHex)
        }
        val next = prev.copy(regionColors = newColors)
        pushSnapshot(next, lastFilled = region.label)
        audio.playFillPop()
        autoSaveDraft()
    }

    fun commitFreehandStroke(points: List<StrokePoint>) {
        if (points.isEmpty()) return
        val state = _editorState.value
        val tool = state.selectedTool
        val stroke = DrawStroke(
            id = "st_${UUID.randomUUID().toString().take(8)}",
            tool = tool,
            colorArgb = state.selectedColorHex,
            strokeWidthNorm = state.brushSizeNorm,
            alpha = state.brushAlpha,
            points = points,
            stampEmoji = if (tool == DrawingTool.STAMP) state.selectedStampEmoji else null
        )
        val next = state.snapshot.copy(strokes = state.snapshot.strokes + stroke)
        pushSnapshot(next)
        when (tool) {
            DrawingTool.CRAYON -> audio.playCrayonScratch()
            DrawingTool.GLITTER_BRUSH, DrawingTool.RAINBOW_BRUSH -> audio.playGlitterSparkle()
            DrawingTool.STAMP -> audio.playStickerPlop()
            else -> audio.playBrushSoft()
        }
        autoSaveDraft()
    }

    // --- Sticker Studio Interactions ---

    fun addSticker(item: StickerItem) {
        if (item.isPremium && !appState.value.isPremiumUnlocked) {
            showBanner("${item.name} is a Premium sticker!")
            return
        }
        val state = _editorState.value
        val placed = PlacedSticker(
            id = "stk_${UUID.randomUUID().toString().take(8)}",
            stickerId = item.id,
            emoji = item.emoji,
            normX = 0.50f,
            normY = 0.50f,
            scale = 1.0f,
            rotationDeg = 0f
        )
        val next = state.snapshot.copy(stickers = state.snapshot.stickers + placed)
        pushSnapshot(next)
        _editorState.update { it.copy(selectedStickerId = placed.id) }
        audio.playStickerPlop()
        autoSaveDraft()
    }

    fun selectStickerAt(normX: Float, normY: Float): Boolean {
        val state = _editorState.value
        val hit = state.snapshot.stickers.reversed().firstOrNull { st ->
            val dx = st.normX - normX
            val dy = st.normY - normY
            val hitR = 0.09f * st.scale.coerceAtLeast(0.7f)
            dx * dx + dy * dy <= hitR * hitR
        }
        _editorState.update { it.copy(selectedStickerId = hit?.id) }
        return hit != null
    }

    fun moveSelectedSticker(deltaNormX: Float, deltaNormY: Float) {
        val state = _editorState.value
        val selId = state.selectedStickerId ?: return
        val updated = state.snapshot.stickers.map { st ->
            if (st.id == selId) {
                st.copy(
                    normX = (st.normX + deltaNormX).coerceIn(0.06f, 0.94f),
                    normY = (st.normY + deltaNormY).coerceIn(0.06f, 0.94f)
                )
            } else st
        }
        _editorState.update { it.copy(snapshot = it.snapshot.copy(stickers = updated)) }
    }

    fun commitStickerTransform() {
        autoSaveDraft()
    }

    fun scaleSelectedSticker(deltaScale: Float) {
        val state = _editorState.value
        val selId = state.selectedStickerId ?: return
        val updated = state.snapshot.stickers.map { st ->
            if (st.id == selId) st.copy(scale = (st.scale + deltaScale).coerceIn(0.5f, 2.5f)) else st
        }
        pushSnapshot(state.snapshot.copy(stickers = updated))
        autoSaveDraft()
    }

    fun rotateSelectedSticker(deltaDeg: Float) {
        val state = _editorState.value
        val selId = state.selectedStickerId ?: return
        val updated = state.snapshot.stickers.map { st ->
            if (st.id == selId) st.copy(rotationDeg = (st.rotationDeg + deltaDeg) % 360f) else st
        }
        pushSnapshot(state.snapshot.copy(stickers = updated))
        autoSaveDraft()
    }

    fun deleteSelectedSticker() {
        val state = _editorState.value
        val selId = state.selectedStickerId ?: return
        val updated = state.snapshot.stickers.filterNot { it.id == selId }
        pushSnapshot(state.snapshot.copy(stickers = updated))
        _editorState.update { it.copy(selectedStickerId = null) }
        autoSaveDraft()
    }

    fun clearSelection() {
        _editorState.update { it.copy(selectedStickerId = null) }
    }

    // --- Undo / Redo / Clear / Reset ---

    private fun pushSnapshot(next: ArtworkSnapshot, lastFilled: String? = null) {
        _editorState.update { current ->
            val trimmedUndo = (current.undoStack + current.snapshot).takeLast(35)
            current.copy(
                snapshot = next,
                undoStack = trimmedUndo,
                redoStack = emptyList(),
                isSavedRecently = false,
                lastFilledRegionName = lastFilled ?: current.lastFilledRegionName
            )
        }
    }

    fun undo() {
        val state = _editorState.value
        if (state.undoStack.isEmpty()) return
        val previous = state.undoStack.last()
        _editorState.update {
            it.copy(
                snapshot = previous,
                undoStack = it.undoStack.dropLast(1),
                redoStack = (it.redoStack + it.snapshot).takeLast(35),
                selectedStickerId = null
            )
        }
        autoSaveDraft()
    }

    fun redo() {
        val state = _editorState.value
        if (state.redoStack.isEmpty()) return
        val next = state.redoStack.last()
        _editorState.update {
            it.copy(
                snapshot = next,
                undoStack = (it.undoStack + it.snapshot).takeLast(35),
                redoStack = it.redoStack.dropLast(1),
                selectedStickerId = null
            )
        }
        autoSaveDraft()
    }

    fun clearStrokesLayer() {
        val state = _editorState.value
        if (state.snapshot.strokes.isEmpty()) return
        pushSnapshot(state.snapshot.copy(strokes = emptyList()))
        autoSaveDraft()
    }

    fun resetCanvas() {
        pushSnapshot(ArtworkSnapshot())
        _editorState.update { it.copy(selectedStickerId = null) }
        autoSaveDraft()
    }

    // --- Save, Auto-Save, Complete, Export, Print ---

    fun autoSaveDraft() {
        saveCurrentArtwork(markCompleted = false, playChime = false)
    }

    fun saveCurrentArtwork(
        markCompleted: Boolean = false,
        playChime: Boolean = true,
        onSaved: ((ArtworkEntity) -> Unit)? = null
    ) {
        val state = _editorState.value
        viewModelScope.launch {
            val profile = appState.value.activeProfile ?: repository.ensureDefaultProfileAndStarterPack()
            val saved = repository.saveArtwork(
                artworkId = state.artworkId,
                profileId = profile.id,
                coloringPageId = state.coloringPage?.id,
                title = state.title,
                snapshot = state.snapshot,
                canvasBackground = state.canvasBackground,
                magicEffect = state.magicEffect,
                isCompleted = markCompleted,
                isFavorite = false,
                isFreehand = state.isFreehand
            )
            _editorState.update { it.copy(artworkId = saved.id, isSavedRecently = true) }
            _activeGalleryArtworkId.value = saved.id

            if (markCompleted && state.activeChallengeId != null) {
                val challenge = ContentCatalog.dailyChallenges.firstOrNull { it.id == state.activeChallengeId }
                if (challenge != null) {
                    repository.completeChallenge(profile.id, challenge.id, challenge.rewardStars)
                    _lastCompletedChallengeId.value = challenge.id
                }
            }

            if (playChime) {
                if (markCompleted) audio.playCelebrationFanfare() else audio.playSaveChime()
            }
            onSaved?.invoke(saved)
        }
    }

    fun markChallengeCompleteManually(challengeId: String) {
        val challenge = ContentCatalog.dailyChallenges.firstOrNull { it.id == challengeId } ?: return
        viewModelScope.launch {
            val profile = appState.value.activeProfile ?: repository.ensureDefaultProfileAndStarterPack()
            repository.completeChallenge(profile.id, challenge.id, challenge.rewardStars)
            _lastCompletedChallengeId.value = challenge.id
            audio.playCelebrationFanfare()
        }
    }

    fun toggleFavoritePage(pageId: String) {
        viewModelScope.launch {
            val profile = appState.value.activeProfile ?: repository.ensureDefaultProfileAndStarterPack()
            val isFav = appState.value.favoritePageIds.contains(pageId)
            repository.toggleFavoritePage(profile.id, pageId, isFav)
        }
    }

    fun renameArtwork(artworkId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameArtwork(artworkId, newTitle)
            if (_editorState.value.artworkId == artworkId) {
                _editorState.update { it.copy(title = newTitle.trim()) }
            }
            showBanner("Renamed artwork to ${newTitle.trim()}")
        }
    }

    fun toggleArtworkFavorite(artwork: ArtworkEntity) {
        viewModelScope.launch {
            repository.toggleArtworkFavorite(artwork.id, artwork.isFavorite)
        }
    }

    fun deleteArtwork(artworkId: String) {
        viewModelScope.launch {
            repository.deleteArtwork(artworkId)
            if (_activeGalleryArtworkId.value == artworkId) {
                _activeGalleryArtworkId.value = null
            }
            showBanner("Artwork deleted.")
        }
    }

    fun renderArtworkBitmap(artwork: ArtworkEntity, sizePx: Int = 1080): Bitmap {
        val page = artwork.coloringPageId?.let { ContentCatalog.pageById(it) }
        val snapshot = ArtworkSerializer.decode(artwork.artworkDataJson)
        val bg = CanvasBackground.entries.firstOrNull { it.name == artwork.canvasBackgroundName }
            ?: CanvasBackground.WHITE
        return PdfSketchEngine.renderCompositeArtworkBitmap(
            context = getApplication(),
            page = page,
            snapshot = snapshot,
            background = bg,
            sizePx = sizePx
        )
    }

    fun renderCurrentEditorBitmap(sizePx: Int = 1080): Bitmap {
        val state = _editorState.value
        return PdfSketchEngine.renderCompositeArtworkBitmap(
            context = getApplication(),
            page = state.coloringPage,
            snapshot = state.snapshot,
            background = state.canvasBackground,
            sizePx = sizePx
        )
    }

    fun exportArtworkPng(context: Context, bitmap: Bitmap, title: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                ExportAndPrintHelper.exportBitmapAsPng(context, bitmap, title)
            }
            result.onSuccess { path ->
                audio.playSaveChime()
                showBanner("Saved image to $path")
            }.onFailure { err ->
                showBanner("Could not export image: ${err.message}")
            }
        }
    }

    fun printArtwork(context: Context, bitmap: Bitmap, title: String) {
        val result = ExportAndPrintHelper.printBitmapNatively(context, bitmap, title)
        result.onFailure { err ->
            showBanner("Print unavailable: ${err.message}")
        }
    }

    // --- Parent Zone Settings, Packs, Subscription & Privacy ---

    fun setSoundEffectsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSoundEffectsEnabled(enabled) }
    fun setBackgroundMusicEnabled(enabled: Boolean) = viewModelScope.launch { repository.setBackgroundMusicEnabled(enabled) }
    fun setAudioVolume(vol: Float) = viewModelScope.launch { repository.setAudioVolume(vol) }
    fun setMuted(muted: Boolean) = viewModelScope.launch { repository.setMuted(muted) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { repository.setReducedMotion(enabled) }
    fun setHighContrast(enabled: Boolean) = viewModelScope.launch { repository.setHighContrast(enabled) }
    fun setVoiceGuidanceEnabled(enabled: Boolean) = viewModelScope.launch { repository.setVoiceGuidanceEnabled(enabled) }
    fun setLanguage(lang: String) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setParentalConsent(accepted: Boolean) = viewModelScope.launch { repository.setParentalConsent(accepted) }
    fun setOfflineModeOnly(enabled: Boolean) = viewModelScope.launch { repository.setOfflineModeOnly(enabled) }

    fun selectSubscriptionPlan(plan: SubscriptionPlan) {
        viewModelScope.launch {
            repository.setSubscriptionPlan(plan)
            showBanner("Active plan updated to ${plan.displayName}")
        }
    }

    fun restorePurchases() {
        showBanner("Restored local subscription status (${appState.value.preferences.subscriptionPlan.displayName}).")
    }

    fun toggleOfflinePack(packId: String) {
        viewModelScope.launch {
            val isDownloaded = appState.value.downloadedPackIds.contains(packId)
            if (packId == "pack_starter" && isDownloaded) {
                showBanner("Core Starter Pack stays available offline.")
                return@launch
            }
            repository.toggleOfflinePack(packId, isDownloaded)
            showBanner(if (isDownloaded) "Removed pack from offline cache." else "Pack ready for offline coloring!")
        }
    }

    fun exportParentData(context: Context) {
        viewModelScope.launch {
            val state = appState.value
            val json = JSONObject().apply {
                put("app", "Magic Coloring")
                put("storageMode", "Local-only child-safe device storage")
                put("profilesCount", state.allProfiles.size)
                put("activeProfile", state.activeProfile?.nickname ?: "Little Artist")
                put("ageGroup", state.activeProfile?.ageGroup?.label ?: "Ages 3-5")
                put("totalArtworks", state.artworks.size)
                put("completedArtworks", state.artworks.count { it.isCompleted })
                put("completedChallenges", state.completedChallenges.size)
                put("subscriptionPlan", state.preferences.subscriptionPlan.displayName)
            }.toString(2)
            val result = withContext(Dispatchers.IO) {
                ExportAndPrintHelper.exportParentDataSummary(context, json)
            }
            result.onSuccess { fileName ->
                showBanner("Exported local privacy report: $fileName")
            }.onFailure {
                showBanner("Could not export report.")
            }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.eraseAllLocalData()
            _editorState.value = EditorUiState()
            _parentUnlocked.value = false
            showBanner("All local profiles & artworks have been erased.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
