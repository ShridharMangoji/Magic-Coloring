package com.shritechkit.magiccoloring.data

import com.shritechkit.magiccoloring.data.local.AppPreferences
import com.shritechkit.magiccoloring.data.local.ArtworkDao
import com.shritechkit.magiccoloring.data.local.ArtworkSerializer
import com.shritechkit.magiccoloring.data.local.ChallengeDao
import com.shritechkit.magiccoloring.data.local.ChildProfileDao
import com.shritechkit.magiccoloring.data.local.DownloadedPackDao
import com.shritechkit.magiccoloring.data.local.FavoritePageDao
import com.shritechkit.magiccoloring.data.local.PreferencesRepository
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.ArtworkEntity
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.ChildProfileEntity
import com.shritechkit.magiccoloring.data.model.CompletedChallengeEntity
import com.shritechkit.magiccoloring.data.model.DownloadedPackEntity
import com.shritechkit.magiccoloring.data.model.FavoritePageEntity
import com.shritechkit.magiccoloring.data.model.MagicEffectType
import com.shritechkit.magiccoloring.data.model.SubscriptionPlan
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class MagicRepository(
    private val profileDao: ChildProfileDao,
    private val artworkDao: ArtworkDao,
    private val favoritePageDao: FavoritePageDao,
    private val challengeDao: ChallengeDao,
    private val downloadedPackDao: DownloadedPackDao,
    private val prefsRepo: PreferencesRepository
) {
    val preferences: Flow<AppPreferences> = prefsRepo.preferencesFlow
    val allProfiles: Flow<List<ChildProfileEntity>> = profileDao.observeAllProfiles()
    val activeProfile: Flow<ChildProfileEntity?> = profileDao.observeActiveProfile()
    val downloadedPackIds: Flow<List<String>> = downloadedPackDao.observeDownloadedPackIds()
    val allArtworks: Flow<List<ArtworkEntity>> = artworkDao.observeAllArtworks()

    fun observeArtworks(profileId: String): Flow<List<ArtworkEntity>> =
        artworkDao.observeArtworksForProfile(profileId)

    fun observeFavoritePageIds(profileId: String): Flow<List<String>> =
        favoritePageDao.observeFavoritePageIds(profileId)

    fun observeCompletedChallenges(profileId: String): Flow<List<CompletedChallengeEntity>> =
        challengeDao.observeCompletedChallenges(profileId)

    suspend fun ensureDefaultProfileAndStarterPack(): ChildProfileEntity {
        downloadedPackDao.markDownloaded(DownloadedPackEntity("pack_starter"))
        val existing = profileDao.getActiveProfileOnce()
        if (existing != null) return existing
        val defaultProfile = ChildProfileEntity(
            id = "profile_default",
            nickname = "Little Artist",
            ageGroupName = AgeGroup.AGES_3_5.name,
            avatarId = "unicorn",
            isActive = true
        )
        profileDao.upsertProfile(defaultProfile)
        return defaultProfile
    }

    suspend fun saveProfile(
        id: String?,
        nickname: String,
        ageGroup: AgeGroup,
        avatarId: String,
        makeActive: Boolean = true
    ): ChildProfileEntity {
        val cleanName = nickname.trim().ifEmpty { "Little Artist" }
        val profileId = id ?: "profile_${UUID.randomUUID().toString().take(8)}"
        val entity = ChildProfileEntity(
            id = profileId,
            nickname = cleanName,
            ageGroupName = ageGroup.name,
            avatarId = avatarId,
            isActive = makeActive
        )
        profileDao.upsertProfile(entity)
        if (makeActive) {
            profileDao.setActiveProfile(profileId)
        }
        return entity
    }

    suspend fun switchActiveProfile(profileId: String) {
        profileDao.setActiveProfile(profileId)
    }

    suspend fun deleteProfile(profileId: String) {
        artworkDao.deleteAllForProfile(profileId)
        profileDao.deleteProfile(profileId)
    }

    suspend fun getArtworkById(artworkId: String): ArtworkEntity? =
        artworkDao.getArtworkById(artworkId)

    suspend fun getLatestDraftForPage(profileId: String, pageId: String): ArtworkEntity? =
        artworkDao.getLatestArtworkForPage(profileId, pageId)

    suspend fun saveArtwork(
        artworkId: String?,
        profileId: String,
        coloringPageId: String?,
        title: String,
        snapshot: ArtworkSnapshot,
        canvasBackground: CanvasBackground,
        magicEffect: MagicEffectType,
        isCompleted: Boolean,
        isFavorite: Boolean,
        isFreehand: Boolean
    ): ArtworkEntity {
        val now = System.currentTimeMillis()
        val existing = artworkId?.let { artworkDao.getArtworkById(it) }
        val id = existing?.id ?: artworkId ?: "art_${UUID.randomUUID().toString().take(10)}"
        val entity = ArtworkEntity(
            id = id,
            profileId = profileId,
            coloringPageId = coloringPageId,
            title = title.trim().ifEmpty { "My Magic Art" },
            artworkDataJson = ArtworkSerializer.encode(snapshot),
            canvasBackgroundName = canvasBackground.name,
            magicEffectName = magicEffect.name,
            isCompleted = isCompleted || (existing?.isCompleted == true),
            isFavorite = isFavorite || (existing?.isFavorite == true),
            isFreehand = isFreehand,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        artworkDao.upsertArtwork(entity)
        return entity
    }

    suspend fun renameArtwork(artworkId: String, newTitle: String) {
        if (newTitle.isNotBlank()) {
            artworkDao.renameArtwork(artworkId, newTitle.trim())
        }
    }

    suspend fun toggleArtworkFavorite(artworkId: String, currentFav: Boolean) {
        artworkDao.setFavorite(artworkId, !currentFav)
    }

    suspend fun updateArtworkMagicEffect(artworkId: String, effect: MagicEffectType) {
        artworkDao.updateMagicEffect(artworkId, effect.name)
    }

    suspend fun deleteArtwork(artworkId: String) {
        artworkDao.deleteArtwork(artworkId)
    }

    suspend fun toggleFavoritePage(profileId: String, pageId: String, currentlyFav: Boolean) {
        if (currentlyFav) {
            favoritePageDao.removeFavorite(profileId, pageId)
        } else {
            favoritePageDao.addFavorite(FavoritePageEntity(profileId, pageId))
        }
    }

    suspend fun completeChallenge(profileId: String, challengeId: String, stars: Int) {
        challengeDao.markCompleted(
            CompletedChallengeEntity(
                profileId = profileId,
                challengeId = challengeId,
                starsEarned = stars
            )
        )
    }

    suspend fun toggleOfflinePack(packId: String, currentlyDownloaded: Boolean) {
        if (currentlyDownloaded) {
            downloadedPackDao.removePack(packId)
        } else {
            downloadedPackDao.markDownloaded(DownloadedPackEntity(packId))
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) = prefsRepo.setOnboardingCompleted(completed)
    suspend fun setSoundEffectsEnabled(enabled: Boolean) = prefsRepo.setSoundEffectsEnabled(enabled)
    suspend fun setBackgroundMusicEnabled(enabled: Boolean) = prefsRepo.setBackgroundMusicEnabled(enabled)
    suspend fun setAudioVolume(volume: Float) = prefsRepo.setAudioVolume(volume)
    suspend fun setMuted(muted: Boolean) = prefsRepo.setMuted(muted)
    suspend fun setReducedMotion(enabled: Boolean) = prefsRepo.setReducedMotion(enabled)
    suspend fun setHighContrast(enabled: Boolean) = prefsRepo.setHighContrast(enabled)
    suspend fun setVoiceGuidanceEnabled(enabled: Boolean) = prefsRepo.setVoiceGuidanceEnabled(enabled)
    suspend fun setLanguage(language: String) = prefsRepo.setLanguage(language)
    suspend fun setSubscriptionPlan(plan: SubscriptionPlan) = prefsRepo.setSubscriptionPlan(plan)
    suspend fun setParentalConsent(accepted: Boolean) = prefsRepo.setParentalConsent(accepted)
    suspend fun setOfflineModeOnly(enabled: Boolean) = prefsRepo.setOfflineModeOnly(enabled)

    suspend fun eraseAllLocalData() {
        artworkDao.deleteAll()
        favoritePageDao.deleteAll()
        challengeDao.deleteAll()
        downloadedPackDao.deleteAll()
        profileDao.deleteAll()
        prefsRepo.resetAll()
        ensureDefaultProfileAndStarterPack()
    }
}
