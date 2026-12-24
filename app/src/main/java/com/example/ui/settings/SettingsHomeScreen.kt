package com.example.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ApkExtractor
import com.example.data.KeyboardSettings
import com.example.firebase.AppCheckBridgeStatus
import com.example.ui.theme.EmeraldMint
import com.example.viewmodel.AiTestUiState
import com.example.viewmodel.ApkExtractUiState
import com.example.viewmodel.AppScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHomeScreen(
    settings: KeyboardSettings,
    apkExtractState: ApkExtractUiState = ApkExtractUiState.Idle,
    appCheckStatus: AppCheckBridgeStatus,
    aiTestState: AiTestUiState = AiTestUiState.Idle,
    onTestAiConnection: () -> Unit = {},
    onApplyCustomDebugToken: (String) -> Unit = {},
    onResetDebugToken: () -> Unit = {},
    onExtractApkClick: () -> Unit = {},
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onResetDefaults: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }

    val legacyStorageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onExtractApkClick()
        }
    }

    fun triggerExtractApk() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onExtractApkClick()
            } else {
                legacyStorageLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        } else {
            onExtractApkClick()
        }
    }

    val activeLangSummary = buildList {
        if (settings.englishEnabled) add("English (UK)")
        if (settings.arabicEnabled) add("العربية")
    }.joinToString(", ").ifEmpty { "None selected" }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SmartKey Settings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Languages & types
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Languages and types",
                        subtitle = activeLangSummary,
                        testTag = "opt_languages",
                        onClick = { onNavigate(AppScreen.LanguagesSettings) }
                    )
                }
            }

            // Standalone Category 1: Special Samsung
            item {
                SectionLabel("Special Samsung")
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Special Samsung • المظهر والحجم",
                        subtitle = if (settings.customStyleEnabled) {
                            "Active • منتقي الألوان والحواف والشفافية والضبابية"
                        } else {
                            "اختيار الألوان والحجم واستدارة الأزرار والظل"
                        },
                        subtitleNeutral = !settings.customStyleEnabled,
                        testTag = "opt_special_samsung",
                        onClick = { onNavigate(AppScreen.SpecialSamsungSettings) }
                    )
                }
            }

            // Standalone Category 2: Special iOS Theme
            item {
                SectionLabel("Special iOS Theme")
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Special iOS Theme • ثيم الآيفون",
                        subtitle = if (settings.iosSpecialEnabled) {
                            "Active • ${if (settings.iosSpecialDark) "iOS Dark" else "iOS Light"} + إيموجي Apple"
                        } else {
                            "تصميم iOS الكلاسيكي الكامل مع حزمة إيموجي Apple الآمنة"
                        },
                        subtitleNeutral = !settings.iosSpecialEnabled,
                        testTag = "opt_special_ios_theme",
                        onClick = { onNavigate(AppScreen.SpecialIosThemeSettings) }
                    )
                }
            }

            // Smart typing
            item {
                SectionLabel("Smart typing")
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Writing assist",
                        subtitle = "AI grammar, tone rewrite & compose",
                        testTag = "opt_writing_assist",
                        onClick = { onNavigate(AppScreen.WritingAssistSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Now nudge & Personal data",
                        subtitle = if (settings.nowNudgeEnabled || settings.oneTimeCopyPastePill) "One-time paste pill & smart autofill on" else "Off",
                        testTag = "opt_now_nudge",
                        onClick = { onNavigate(AppScreen.NowNudgeSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Creative studio",
                        subtitle = "Generate custom emoji pairs & sticker ideas",
                        testTag = "opt_creative_studio",
                        onClick = { onNavigate(AppScreen.CreativeStudio) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Predictive text",
                        subtitle = if (settings.predictiveText) activeLangSummary else "Off",
                        testTag = "opt_predictive_text",
                        onClick = { onNavigate(AppScreen.PredictiveTextSettings) }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Auto replace",
                        subtitle = activeLangSummary,
                        checked = settings.autoReplace,
                        testTag = "opt_auto_replace",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoReplace = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Auto spell check",
                        subtitle = activeLangSummary,
                        checked = settings.autoSpellCheck,
                        testTag = "opt_auto_spell_check",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoSpellCheck = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Suggest emojis",
                        subtitle = activeLangSummary,
                        checked = settings.suggestEmojis,
                        testTag = "opt_suggest_emojis",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(suggestEmojis = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Suggest stickers",
                        subtitle = "Emoji pairs, Preloaded and downloaded stickers",
                        checked = settings.suggestStickers,
                        testTag = "opt_suggest_stickers",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(suggestStickers = v) } }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Text shortcuts",
                        subtitle = "${settings.textShortcuts.size} shortcuts active",
                        testTag = "opt_text_shortcuts",
                        onClick = { onNavigate(AppScreen.TextShortcutsSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "More typing options",
                        subtitle = "Auto capitalise, auto punctuate, spacing",
                        testTag = "opt_more_typing",
                        onClick = { onNavigate(AppScreen.MoreTypingSettings) }
                    )
                }
            }

            // Style and layout
            item {
                SectionLabel("Style and layout")
                SettingsGroupCard {
                    SettingsToggleRow(
                        title = "Keyboard toolbar",
                        subtitle = "Quick icons above keys",
                        checked = settings.keyboardToolbarEnabled,
                        testTag = "opt_keyboard_toolbar",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(keyboardToolbarEnabled = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "High contrast keyboard",
                        subtitle = if (settings.highContrastKeyboard) "Yellow on Black active" else null,
                        checked = settings.highContrastKeyboard,
                        testTag = "opt_high_contrast",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(highContrastKeyboard = v) } }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Theme",
                        subtitle = when {
                            settings.highContrastKeyboard -> "High contrast active (tap to switch theme)"
                            settings.followSystemDarkMode -> "Following system Dark mode • Tap for 21+ themes"
                            else -> "${settings.theme.displayName} • ${if (settings.theme.isDarkTheme) "Dark" else "Light"}"
                        },
                        subtitleNeutral = false,
                        enabled = true,
                        testTag = "opt_theme",
                        onClick = { onNavigate(AppScreen.ThemeSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Mode",
                        subtitle = settings.keyboardMode.displayName,
                        testTag = "opt_mode",
                        onClick = { onNavigate(AppScreen.ModeSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Size and transparency",
                        subtitle = "H ${(settings.heightScale * 100).toInt()}% • W ${(settings.widthScale * 100).toInt()}% • Opacity ${(settings.keyTransparency * 100).toInt()}%",
                        testTag = "opt_size_transparency",
                        onClick = { onNavigate(AppScreen.SizeTransparencySettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Layout",
                        subtitle = if (settings.showNumberRow) "Number row, alternative characters" else "Compact layout",
                        testTag = "opt_layout",
                        onClick = { onNavigate(AppScreen.LayoutSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Fonts & Size",
                        subtitle = "${settings.outputFontStyle.displayName} • ${settings.keycapFont.displayName} • ${(settings.fontSizeScale * 100).toInt()}%",
                        testTag = "opt_font_size",
                        onClick = { onNavigate(AppScreen.FontSizeSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Custom symbols",
                        subtitle = settings.customSymbols,
                        testTag = "opt_custom_symbols",
                        onClick = { onNavigate(AppScreen.CustomSymbolsSettings) }
                    )
                }
            }

            // Swipe, touch, and feedback
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Swipe, touch, and feedback",
                        subtitle = settings.swipeControlMode.displayName,
                        testTag = "opt_swipe_feedback",
                        onClick = { onNavigate(AppScreen.SwipeFeedbackSettings) }
                    )
                }
            }

            // Input tools
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Voice input",
                        subtitle = if (settings.voiceInputEnabled) "On-device Speech Recognizer" else "Off",
                        testTag = "opt_voice_input",
                        onClick = { onNavigate(AppScreen.VoiceInputSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Handwriting",
                        subtitle = settings.handwritingLanguage,
                        testTag = "opt_handwriting",
                        onClick = { onNavigate(AppScreen.HandwritingSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Translation",
                        subtitle = "${settings.translationSourceLang} -> ${settings.translationTargetLang}",
                        testTag = "opt_translation",
                        onClick = { onNavigate(AppScreen.TranslationSettings) }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "S Pen to text",
                        checked = settings.sPenToText,
                        testTag = "opt_spen",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(sPenToText = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Save screenshots to clipboard",
                        checked = settings.saveScreenshotsToClipboard,
                        testTag = "opt_save_screenshots",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(saveScreenshotsToClipboard = v) } }
                    )
                }
            }

            // Third-party content
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Select third-party content to use",
                        subtitle = "Emoji search & sticker packs",
                        testTag = "opt_third_party",
                        onClick = { onNavigate(AppScreen.ThirdPartyContentSettings) }
                    )
                }
            }

            // Privacy
            item {
                SectionLabel("Privacy")
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Permissions",
                        subtitle = "Microphone, keyboard service & privacy",
                        testTag = "opt_permissions",
                        onClick = { onNavigate(AppScreen.PermissionsSettings) }
                    )
                }
            }

            // AI Verification Bridge (Debug Token + Live AI Test)
            item {
                SectionLabel("التحقق والذكاء الاصطناعي")
                AiVerificationBridgeCard(
                    status = appCheckStatus,
                    aiTestState = aiTestState,
                    onTestAiConnection = onTestAiConnection,
                    onApplyCustomToken = onApplyCustomDebugToken,
                    onResetToken = onResetDebugToken
                )
            }

            // Extract APK to Sdcard/Download
            item {
                SectionLabel("Export & Backup")
                SettingsGroupCard {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Extract APK (استخراج ملف التطبيق)",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "يحفظ نسخة APK قابلة للتثبيت والمشاركة مباشرة داخل مجلد Sdcard/Download.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = ::triggerExtractApk,
                            enabled = apkExtractState !is ApkExtractUiState.Extracting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("extract_apk_button")
                        ) {
                            if (apkExtractState is ApkExtractUiState.Extracting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("جاري الاستخراج إلى Download...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Extract APK → Sdcard/Download")
                            }
                        }

                        when (apkExtractState) {
                            is ApkExtractUiState.Success -> {
                                val res = apkExtractState.result
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldMint.copy(alpha = 0.14f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "تم الاستخراج بنجاح ✓ (${res.formattedSizeMb})",
                                            color = EmeraldMint,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = res.displayPath,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.sp
                                        )
                                        val shareIntent = ApkExtractor.buildShareIntent(res)
                                        if (shareIntent != null) {
                                            OutlinedButton(
                                                onClick = {
                                                    context.startActivity(
                                                        android.content.Intent.createChooser(shareIntent, "Share SmartKey APK")
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text("Share APK", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            is ApkExtractUiState.Error -> {
                                Text(
                                    text = apkExtractState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp
                                )
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Reset / About / Contact us
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        title = "Reset to default settings",
                        testTag = "opt_reset",
                        onClick = { showResetDialog = true }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "About SmartKey",
                        subtitle = "Version 1.0 • المطور: imad alnasme & عماد النسمة",
                        testTag = "opt_about",
                        onClick = { onNavigate(AppScreen.AboutSettings) }
                    )
                    SettingsRowDivider()
                    SettingsNavRow(
                        title = "Contact us",
                        testTag = "opt_contact",
                        onClick = { showContactDialog = true }
                    )
                }
            }

            // Looking for something else? card (matches Screenshot 1 bottom)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        Text(
                            text = "Looking for something else?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (settings.showHideKeyboardButton) {
                                "Show button to hide keyboard (Enabled — tap to toggle)"
                            } else {
                                "Show button to hide keyboard (Hidden — tap to enable)"
                            },
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clickable {
                                    onUpdateSettings {
                                        it.copy(showHideKeyboardButton = !it.showHideKeyboardButton)
                                    }
                                }
                                .padding(vertical = 4.dp)
                                .testTag("opt_show_hide_btn_link")
                        )
                    }
                }
            }

            // Developer / About Footer at the end of Settings
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppScreen.AboutSettings) }
                        .testTag("settings_about_developer_footer")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "About • حول التطبيق",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "المطور: imad alnasme & عماد النسمة",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset keyboard settings?") },
            text = {
                Text("This will restore all SmartKey typing, layout, theme, and toolbar options to their default values.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetDefaults()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Contact SmartKey Support") },
            text = {
                Text("Have feedback on Arabic/English layouts, emojis, or AI Writing Assist? Reach out anytime via smartkey.support@example.com.")
            },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 18.dp, bottom = 6.dp)
    )
}

@Composable
fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun SettingsRowDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
        thickness = 0.5.dp,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
fun SettingsNavRow(
    title: String,
    subtitle: String? = null,
    subtitleNeutral: Boolean = false,
    enabled: Boolean = true,
    testTag: String = "",
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
        if (!subtitle.isNullOrEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (subtitleNeutral) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                },
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    testTag: String = "",
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )
            if (!subtitle.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
