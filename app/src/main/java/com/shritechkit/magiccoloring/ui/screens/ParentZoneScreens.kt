package com.shritechkit.magiccoloring.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.ChildAvatarOptions
import com.shritechkit.magiccoloring.data.model.SubscriptionPlan
import com.shritechkit.magiccoloring.ui.components.MagicPrimaryButton
import com.shritechkit.magiccoloring.ui.components.MagicTopBar
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MagicPurpleSoft
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.MintGreenSoft
import com.shritechkit.magiccoloring.ui.theme.SkyBlueSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPinkSoft
import com.shritechkit.magiccoloring.ui.theme.SunshineYellowSoft
import com.shritechkit.magiccoloring.viewmodel.MagicAppUiState

/**
 * Screen 22: Parent Gate (Adult multiplication challenge protecting settings, privacy & plans)
 */
@Composable
fun ParentGateScreen(
    onUnlocked: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val challenges = remember {
        listOf(
            Triple(7, 6, 42),
            Triple(8, 7, 56),
            Triple(9, 4, 36),
            Triple(6, 9, 54)
        )
    }
    var challengeIdx by remember { mutableIntStateOf(0) }
    val (a, b, answer) = challenges[challengeIdx % challenges.size]
    var input by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("parent_gate_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MagicPurpleSoft,
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Lock, contentDescription = "Parent Gate", tint = MagicPurple, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Grown-Ups Only", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(6.dp))
        Text(
            "Ask a parent to solve this quick math question to open the Parent Zone.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, MagicPurple.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "What is $a × $b ?",
                    style = MaterialTheme.typography.displaySmall,
                    color = MagicPurple,
                    modifier = Modifier.testTag("parent_gate_question")
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }.take(3)
                        errorMsg = null
                    },
                    label = { Text("Enter Answer") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_gate_input")
                )
                if (errorMsg != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(16.dp))
                MagicPrimaryButton(
                    text = "Enter Parent Zone",
                    onClick = {
                        if (input.trim().toIntOrNull() == answer) {
                            onUnlocked()
                        } else {
                            errorMsg = "Not quite — try again!"
                            input = ""
                            challengeIdx += 1
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_gate_submit")
                )
            }
        }

        if (onCancel != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onCancel) {
                Text("Return to Coloring")
            }
        }
    }
}

/**
 * Screen 23: Parent Dashboard (Activity metrics + navigation to Profile, Settings, Subscription, Offline, Privacy)
 */
@Composable
fun ParentDashboardScreen(
    appState: MagicAppUiState,
    onOpenChildProfile: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenOfflineContent: () -> Unit,
    onOpenPrivacyLegal: () -> Unit,
    onLockParentZone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
            .testTag("parent_dashboard_screen")
    ) {
        MagicTopBar(
            title = "Parent Zone",
            subtitle = "Safe controls, activity & family settings",
            trailing = {
                Surface(
                    onClick = onLockParentZone,
                    shape = RoundedCornerShape(16.dp),
                    color = MagicPurpleSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Lock Parent Zone", tint = MagicPurple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Lock", style = MaterialTheme.typography.labelMedium, color = MagicPurple)
                    }
                }
            }
        )

        // Activity Overview Grid
        Text(
            "Creative Activity Summary",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMiniCard("Artworks", "${appState.artworks.size}", MagicPurpleSoft, MagicPurple, Modifier.weight(1f))
            StatMiniCard("Completed", "${appState.artworks.count { it.isCompleted }}", MintGreenSoft, MintGreenDark, Modifier.weight(1f))
            StatMiniCard("Challenges", "${appState.completedChallenges.size}", SunshineYellowSoft, Color(0xFF9C6D00), Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ParentMenuCard(
                icon = Icons.Rounded.Face,
                title = "Child Profiles",
                subtitle = "${appState.activeProfile?.nickname ?: "Little Artist"} • ${appState.activeProfile?.ageGroup?.label ?: "Ages 3–5"} (${appState.allProfiles.size} profile${if (appState.allProfiles.size == 1) "" else "s"})",
                tintBg = SoftPinkSoft,
                onClick = onOpenChildProfile,
                testTag = "parent_menu_profile"
            )
            ParentMenuCard(
                icon = Icons.Rounded.Settings,
                title = "App Settings & Accessibility",
                subtitle = "Sound, music, voice guidance, reduced motion, high contrast & language",
                tintBg = SkyBlueSoft,
                onClick = onOpenAppSettings,
                testTag = "parent_menu_settings"
            )
            //ParentMenuCard(
            //    icon = Icons.Rounded.WorkspacePremium,
            //    title = "Subscription & Family Plan",
            //    subtitle = "Current plan: ${appState.preferences.subscriptionPlan.displayName}",
            //    tintBg = SunshineYellowSoft,
            //    onClick = onOpenSubscription,
            //    testTag = "parent_menu_subscription"
            //)
            ParentMenuCard(
                icon = Icons.Rounded.CloudDone,
                title = "Offline Content Packs",
                subtitle = "${appState.downloadedPackIds.size} of ${ContentCatalog.offlinePacks.size} packs ready offline",
                tintBg = MintGreenSoft,
                onClick = onOpenOfflineContent,
                testTag = "parent_menu_offline"
            )
            ParentMenuCard(
                icon = Icons.Rounded.PrivacyTip,
                title = "Privacy, Consent & Legal",
                subtitle = "COPPA / GDPR-K child safety, local data export & deletion",
                tintBg = MagicPurpleSoft,
                onClick = onOpenPrivacyLegal,
                testTag = "parent_menu_privacy"
            )
        }
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ParentMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tintBg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = tintBg, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * Screen 24: Child Profile Settings (Edit active profile + Family multi-profile switcher)
 */
@Composable
fun ChildProfileSettingsScreen(
    appState: MagicAppUiState,
    onBack: () -> Unit,
    onSaveProfile: (id: String?, nickname: String, ageGroup: AgeGroup, avatarId: String) -> Unit,
    onSwitchProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    BackHandler { onBack() }
    val active = appState.activeProfile
    var nickname by remember(active?.id) { mutableStateOf(active?.nickname ?: "Little Artist") }
    var selectedAge by remember(active?.id) { mutableStateOf(active?.ageGroup ?: AgeGroup.AGES_3_5) }
    var selectedAvatar by remember(active?.id) { mutableStateOf(active?.avatarId ?: "unicorn") }
    var isAddingNew by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("child_profile_settings_screen")
    ) {
        MagicTopBar(
            title = "Child Profiles",
            subtitle = "Private nicknames only — never shared publicly",
            onBack = onBack
        )

        // Profile switcher strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(appState.allProfiles, key = { it.id }) { p ->
                val av = ChildAvatarOptions.firstOrNull { it.id == p.avatarId } ?: ChildAvatarOptions.first()
                FilterChip(
                    selected = p.isActive && !isAddingNew,
                    onClick = {
                        isAddingNew = false
                        onSwitchProfile(p.id)
                    },
                    label = { Text("${av.emoji} ${p.nickname}") }
                )
            }
            if (appState.preferences.subscriptionPlan == SubscriptionPlan.FAMILY) {
                item {
                    FilterChip(
                        selected = isAddingNew,
                        onClick = {
                            isAddingNew = true
                            nickname = ""
                            selectedAge = AgeGroup.AGES_6_8
                            selectedAvatar = "dino"
                        },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Add Child") }
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it.take(18) },
                label = { Text("Artist Nickname") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Avatar", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ChildAvatarOptions) { av ->
                    val chosen = selectedAvatar == av.id
                    Surface(
                        onClick = { selectedAvatar = av.id },
                        shape = CircleShape,
                        color = Color(av.bgHex),
                        border = if (chosen) BorderStroke(3.dp, MagicPurple) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(av.emoji, fontSize = 26.sp)
                        }
                    }
                }
            }

            Text("Age Group", style = MaterialTheme.typography.titleSmall)
            AgeGroup.entries.forEach { group ->
                val chosen = selectedAge == group
                Card(
                    onClick = { selectedAge = group },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = if (chosen) MagicPurpleSoft else MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) MagicPurple else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.label, style = MaterialTheme.typography.titleSmall)
                            Text(group.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (chosen) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MagicPurple)
                    }
                }
            }

            MagicPrimaryButton(
                text = if (isAddingNew) "Create Child Profile" else "Save Profile Changes",
                onClick = {
                    onSaveProfile(if (isAddingNew) null else active?.id, nickname, selectedAge, selectedAvatar)
                    isAddingNew = false
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (!isAddingNew && appState.allProfiles.size > 1 && active != null) {
                TextButton(
                    onClick = { onDeleteProfile(active.id) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Remove This Profile", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

/**
 * Screen 25: App Settings & Accessibility (Audio, Music, Volume, Mute, Reduced Motion, High Contrast, Language)
 */
@Composable
fun AppSettingsScreen(
    appState: MagicAppUiState,
    onBack: () -> Unit,
    onSoundEffectsChange: (Boolean) -> Unit,
    onMusicChange: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onVoiceGuidanceChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    BackHandler { onBack() }
    val prefs = appState.preferences
    val languages = listOf("English", "Español", "Français", "हिन्दी")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("app_settings_screen")
    ) {
        MagicTopBar(
            title = "App Settings",
            subtitle = "Audio, gentle accessibility & language",
            onBack = onBack
        )

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsCard("Audio & Sound Effects") {
                SettingToggleRow("Mute All Audio", "Silences all sound effects and voice tips", prefs.isMuted, onMuteChange)
                SettingToggleRow("Playful Sound Effects", "Gentle fill pops, sparkles & chimes", prefs.soundEffectsEnabled, onSoundEffectsChange)
                SettingToggleRow("Soft Background Music", "Calm ambient tone while coloring", prefs.backgroundMusicEnabled, onMusicChange)
                SettingToggleRow("Voice Guidance", "Spoken hints for ages 3–5 & color lab", prefs.voiceGuidanceEnabled, onVoiceGuidanceChange)
                Text("Volume: ${(prefs.audioVolume * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = prefs.audioVolume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    enabled = !prefs.isMuted
                )
            }

            SettingsCard("Accessibility") {
                SettingToggleRow(
                    "Reduced Motion Mode",
                    "Keeps animations calm with gentle static sparkles",
                    prefs.reducedMotion,
                    onReducedMotionChange,
                    testTag = "settings_reduced_motion_switch"
                )
                SettingToggleRow(
                    "High-Contrast Palette",
                    "Stronger outlines & higher text contrast for visual clarity",
                    prefs.highContrast,
                    onHighContrastChange,
                    testTag = "settings_high_contrast_switch"
                )
            }

            SettingsCard("Language") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(languages) { lang ->
                        FilterChip(
                            selected = prefs.language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MagicPurple)
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

/**
 * Screen 26: Subscription Screen (Free / Premium / Family plans — strictly behind Parent Gate!)
 */
@Composable
fun SubscriptionScreen(
    appState: MagicAppUiState,
    onBack: () -> Unit,
    onSelectPlan: (SubscriptionPlan) -> Unit,
    onRestorePurchases: () -> Unit
) {
    BackHandler { onBack() }
    val current = appState.preferences.subscriptionPlan

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("subscription_screen")
    ) {
        MagicTopBar(
            title = "Plans & Family Access",
            subtitle = "Parent-only • No ads • No child-directed prompts",
            onBack = onBack
        )

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SubscriptionPlan.entries.forEach { plan ->
                val active = current == plan
                Card(
                    onClick = { onSelectPlan(plan) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = if (active) MagicPurpleSoft else MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (active) 2.5.dp else 1.2.dp, if (active) MagicPurple else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_${plan.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.displayName, style = MaterialTheme.typography.titleLarge)
                            Surface(
                                color = if (active) MagicPurple else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (active) "Active ✓" else plan.priceLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(plan.tagline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Surface(
                onClick = onRestorePurchases,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Restore Purchases", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                }
            }

            Text(
                text = "Local Preview Billing Mode: Selecting a plan above immediately previews that tier locally so you can test all 1,070 named sketches, brushes, stickers, and Family multi-profile galleries. Connect Google Play Billing Library before Play Store release.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Screen 27: Offline Content Management
 */
@Composable
fun OfflineContentScreen(
    appState: MagicAppUiState,
    onBack: () -> Unit,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onTogglePack: (String) -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("offline_content_screen")
    ) {
        MagicTopBar(
            title = "Offline Content",
            subtitle = "Color anywhere without internet!",
            onBack = onBack
        )

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsCard("Offline Mode") {
                SettingToggleRow(
                    "Airplane / Offline Mode Badge",
                    "Shows offline indicator while keeping all downloaded packs & gallery working seamlessly.",
                    appState.preferences.offlineModeOnly,
                    onToggleOfflineOnly
                )
            }

            Text("Local Content Packs", style = MaterialTheme.typography.titleMedium)

            ContentCatalog.offlinePacks.forEach { pack ->
                val isDownloaded = appState.downloadedPackIds.contains(pack.id)
                val locked = !pack.isIncludedFree && !appState.isPremiumUnlocked
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, if (isDownloaded) MintGreenDark else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pack.title, style = MaterialTheme.typography.titleMedium)
                            Text(pack.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${pack.pageCount} pages • ${pack.sizeMb} MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MagicPurple
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            onClick = { if (!locked) onTogglePack(pack.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                locked -> SunshineYellowSoft
                                isDownloaded -> MintGreenSoft
                                else -> MagicPurpleSoft
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        locked -> Icons.Rounded.Lock
                                        isDownloaded -> Icons.Rounded.CloudDone
                                        else -> Icons.Rounded.CloudDownload
                                    },
                                    contentDescription = null,
                                    tint = if (isDownloaded) MintGreenDark else MagicPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        locked -> "Pro"
                                        isDownloaded -> "Saved"
                                        else -> "Save"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDownloaded) MintGreenDark else MagicPurple
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 28: Privacy & Legal Information (COPPA, GDPR-K, Indian DPDP compliance, consent, export, delete)
 */
@Composable
fun PrivacyAndLegalScreen(
    appState: MagicAppUiState,
    onBack: () -> Unit,
    onParentalConsentChange: (Boolean) -> Unit,
    onExportLocalData: (android.content.Context) -> Unit,
    onDeleteAllData: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showEraseConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("privacy_legal_screen")
    ) {
        MagicTopBar(
            title = "Privacy & Child Safety",
            subtitle = "COPPA, GDPR-K & DPDP child-first architecture",
            onBack = onBack
        )

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsCard("Our Child Privacy Promise") {
                Text(
                    "• Zero behavioral advertising and zero third-party child tracking.\n" +
                        "• No public child profiles, no direct messaging, no public sharing, and no location tracking.\n" +
                        "• All artwork, nicknames, and progress are stored privately on this device by default.\n" +
                        "• Purchases, external actions, and data controls are strictly protected by the Parent Gate.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SettingsCard("Parental Consent & Controls") {
                SettingToggleRow(
                    "Local Storage Consent",
                    "Allows storing drawings and child nickname privately on this device.",
                    appState.preferences.parentalConsentAccepted,
                    onParentalConsentChange
                )
            }

            SettingsCard("Your Data Rights") {
                Surface(
                    onClick = { onExportLocalData(context) },
                    shape = RoundedCornerShape(18.dp),
                    color = MagicPurpleSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("privacy_export_data_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Export Local Data Summary (JSON)", style = MaterialTheme.typography.labelLarge, color = MagicPurple)
                    }
                }

                Spacer(Modifier.height(6.dp))

                Surface(
                    onClick = { showEraseConfirm = true },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("privacy_delete_all_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text("Delete All Local Data & Reset", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showEraseConfirm) {
        AlertDialog(
            onDismissRequest = { showEraseConfirm = false },
            title = { Text("Delete All Local Data?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("This permanently deletes all saved artwork, child profiles, favorites, and settings from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    showEraseConfirm = false
                    onDeleteAllData()
                }) { Text("Erase Everything", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showEraseConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
