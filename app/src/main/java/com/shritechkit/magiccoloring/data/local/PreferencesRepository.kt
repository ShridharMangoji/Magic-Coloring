package com.shritechkit.magiccoloring.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shritechkit.magiccoloring.data.model.SubscriptionPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.magicDataStore: DataStore<Preferences> by preferencesDataStore(name = "magic_coloring_prefs")

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val backgroundMusicEnabled: Boolean = false,
    val audioVolume: Float = 0.75f,
    val isMuted: Boolean = false,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
    val voiceGuidanceEnabled: Boolean = true,
    val language: String = "English",
    val subscriptionPlan: SubscriptionPlan = SubscriptionPlan.FREE,
    val parentalConsentAccepted: Boolean = true,
    val offlineModeOnly: Boolean = false
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val AUDIO_VOLUME = floatPreferencesKey("audio_volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val VOICE_GUIDANCE = booleanPreferencesKey("voice_guidance")
        val LANGUAGE = stringPreferencesKey("language")
        val SUBSCRIPTION_PLAN = stringPreferencesKey("subscription_plan")
        val PARENTAL_CONSENT = booleanPreferencesKey("parental_consent")
        val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
    }

    val preferencesFlow: Flow<AppPreferences> = context.magicDataStore.data.map { prefs ->
        AppPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            backgroundMusicEnabled = prefs[Keys.MUSIC_ENABLED] ?: false,
            audioVolume = prefs[Keys.AUDIO_VOLUME] ?: 0.75f,
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            voiceGuidanceEnabled = prefs[Keys.VOICE_GUIDANCE] ?: true,
            language = prefs[Keys.LANGUAGE] ?: "English",
            subscriptionPlan = SubscriptionPlan.entries.firstOrNull {
                it.name == prefs[Keys.SUBSCRIPTION_PLAN]
            } ?: SubscriptionPlan.FREE,
            parentalConsentAccepted = prefs[Keys.PARENTAL_CONSENT] ?: true,
            offlineModeOnly = prefs[Keys.OFFLINE_MODE_ONLY] ?: false
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.magicDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.magicDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setBackgroundMusicEnabled(enabled: Boolean) {
        context.magicDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setAudioVolume(volume: Float) {
        context.magicDataStore.edit { it[Keys.AUDIO_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMuted(muted: Boolean) {
        context.magicDataStore.edit { it[Keys.IS_MUTED] = muted }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.magicDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.magicDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setVoiceGuidanceEnabled(enabled: Boolean) {
        context.magicDataStore.edit { it[Keys.VOICE_GUIDANCE] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.magicDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setSubscriptionPlan(plan: SubscriptionPlan) {
        context.magicDataStore.edit { it[Keys.SUBSCRIPTION_PLAN] = plan.name }
    }

    suspend fun setParentalConsent(accepted: Boolean) {
        context.magicDataStore.edit { it[Keys.PARENTAL_CONSENT] = accepted }
    }

    suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.magicDataStore.edit { it[Keys.OFFLINE_MODE_ONLY] = enabled }
    }

    suspend fun resetAll() {
        context.magicDataStore.edit { it.clear() }
    }
}
