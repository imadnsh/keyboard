package com.example.ui.playground

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalTextInputService
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ai.AiUiState
import com.example.ai.SuggestedRepliesUiState
import com.example.ai.WritingAssistStyle
import com.example.data.EmojiCategory
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardSettings
import com.example.data.OutputFontStyle
import com.example.data.ToolbarAction
import com.example.ime.SmartKeyImeService
import com.example.ui.keyboard.SmartKeyKeyboardView
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.KeyboardKeycapFont
import com.example.viewmodel.KeyboardPanel
import com.example.viewmodel.ShiftState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun checkImeEnabled(context: Context): Boolean {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    return imm?.enabledInputMethodList?.any { it.packageName == context.packageName } == true
}

private fun checkImeDefault(context: Context): Boolean {
    val currentDefault = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.DEFAULT_INPUT_METHOD
    ) ?: return false
    val expectedShort = ComponentName(context, SmartKeyImeService::class.java).flattenToShortString()
    val expectedFull = ComponentName(context, SmartKeyImeService::class.java).flattenToString()
    return currentDefault == expectedShort ||
        currentDefault == expectedFull ||
        currentDefault.contains(context.packageName)
}

@Composable
fun KeyboardPlaygroundScreen(
    settings: KeyboardSettings,
    activePanel: KeyboardPanel,
    shiftState: ShiftState,
    arabicShift: Boolean,
    emojiCategory: EmojiCategory,
    emojiSearchQuery: String,
    isKeyboardVisible: Boolean,
    composerValue: TextFieldValue,
    wordPredictions: List<String>,
    emojiSuggestions: List<String>,
    writingAssistState: AiUiState,
    translationState: AiUiState,
    handwritingState: AiUiState,
    voiceListening: Boolean,
    voicePartialText: String = "",
    voiceError: String? = null,
    voiceRms: Float = 0f,
    onComposerValueChange: (TextFieldValue) -> Unit,
    onKeyCommit: (String) -> Unit,
    onCommitSwipeWord: (String) -> Unit = {},
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit = {},
    onToggleShift: () -> Unit,
    onSwitchLanguage: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onPanelChange: (KeyboardPanel) -> Unit,
    onEmojiCategoryChange: (EmojiCategory) -> Unit,
    onEmojiSearchChange: (String) -> Unit,
    onEmojiSelected: (String) -> Unit,
    customStickers: List<com.example.data.CustomSticker> = emptyList(),
    onStickerClick: (com.example.data.CustomSticker) -> Unit = {},
    onAddStickerClick: () -> Unit = {},
    onDeleteSticker: (com.example.data.CustomSticker) -> Unit = {},
    onPredictionAccepted: (String) -> Unit,
    onRunWritingAssist: (WritingAssistStyle) -> Unit,
    onRunWritingAssistWithPrompt: (String, WritingAssistStyle) -> Unit,
    suggestedRepliesState: SuggestedRepliesUiState = SuggestedRepliesUiState.Idle,
    onRunSuggestedReplies: (String) -> Unit = {},
    onResetWritingAssist: () -> Unit = {},
    onApplyAiText: (String) -> Unit,
    onUpdateTranslationLangs: (String, String) -> Unit,
    onRunTranslation: (String, String, String) -> Unit,
    onSaveClip: (String) -> Unit,
    onInsertClipImage: (String) -> Unit = {},
    onImportScreenshots: () -> Unit = {},
    onToggleClipPin: (String) -> Unit,
    onDeleteClip: (String) -> Unit,
    onClearUnpinnedClips: () -> Unit,
    onRecognizeHandwriting: (android.graphics.Bitmap) -> Unit,
    onToggleToolbarAction: (ToolbarAction) -> Unit,
    onSelectKeycapFont: (KeyboardKeycapFont) -> Unit = {},
    onSelectOutputFont: (OutputFontStyle) -> Unit = {},
    onResizeKeyboard: (Float, Float, Float) -> Unit = { _, _, _ -> },
    onResetKeyboardSize: () -> Unit = {},
    onSelectAll: () -> Unit,
    onJumpStart: () -> Unit,
    onJumpEnd: () -> Unit,
    onCycleMode: () -> Unit,
    onToggleOneHandedSide: () -> Unit,
    onExitOneHanded: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenCreativeStudio: () -> Unit,
    onVoiceInputClick: () -> Unit,
    onSwitchVoiceLanguage: () -> Unit = onSwitchLanguage,
    onAutoPilotClick: () -> Unit = {},
    onToggleCrazyAutoPilot: () -> Unit = {},
    autoPilotState: com.example.ai.AutoPilotUiState = com.example.ai.AutoPilotUiState.Idle,
    onLaunchAutoPilot: (isCrazy: Boolean, sourceOverride: String, quickIntent: String) -> Unit = { _, _, _ -> onAutoPilotClick() },
    onInsertAutoPilotDraft: (String) -> Unit = onKeyCommit,
    onRerollAutoPilot: () -> Unit = onAutoPilotClick,
    onCancelAutoPilot: () -> Unit = {},
    onSelectAutoPilotVibe: (com.example.ai.AutoPilotVibe) -> Unit = {},
    onSelectAutoPilotDialect: (com.example.ai.AutoPilotDialect) -> Unit = {},
    onSelectAutoPilotChaosLevel: (Int) -> Unit = {},
    onToggleAutoPilotReview: () -> Unit = {},
    onToggleAutoPilotAutoSend: () -> Unit = {},
    detectedChatMessages: List<com.example.ime.DetectedChatMessage> = emptyList(),
    detectedAppLabel: String = "",
    chatReaderConnected: Boolean = false,
    onRefreshChatMessages: () -> Unit = {},
    onEnableChatReader: () -> Unit = {},
    onSelectCrazyAutoPilot: (Boolean) -> Unit = { onToggleCrazyAutoPilot() },
    onReorderToolbar: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
    onSelectAiPersona: (String) -> Unit = {},
    activeNudge: com.example.data.NowNudgeSuggestion? = null,
    secondaryNudge: com.example.data.NowNudgeSuggestion? = null,
    onNudgeClick: (com.example.data.NowNudgeSuggestion) -> Unit = {},
    onDismissNudge: () -> Unit = {},
    onToggleKeyboardVisible: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var isSystemImeEnabled by remember { mutableStateOf(checkImeEnabled(context)) }
    var isSystemImeDefault by remember { mutableStateOf(checkImeDefault(context)) }
    var systemTestText by remember { mutableStateOf("") }

    fun refreshImeStatus() {
        isSystemImeEnabled = checkImeEnabled(context)
        isSystemImeDefault = checkImeDefault(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Header + Composer Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Keyboard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SmartKey",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${settings.activeLanguage.displayName} • ${settings.keyboardMode.displayName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                onToggleKeyboardVisible(true)
                                onPanelChange(KeyboardPanel.EMOJI)
                            },
                            modifier = Modifier.testTag("top_emoji_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEmotions,
                                contentDescription = "Open Emoji Picker",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("top_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Keyboard Settings",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // 2-Step System Keyboard Activation & Default Picker Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (isSystemImeDefault) EmeraldMint.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                if (isSystemImeDefault) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldMint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = when {
                                        isSystemImeDefault -> "SmartKey هو الكيبورد الأساسي الدائم (يعمل بعد إعادة التشغيل) ✓"
                                        isSystemImeEnabled -> "الخطوة 2: اختر SmartKey ككيبورد أساسي"
                                        else -> "الخطوة 1: فعّل SmartKey في إعدادات النظام"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (!isSystemImeDefault) {
                            Text(
                                text = if (!isSystemImeEnabled) {
                                    "اضغط تفعيل ثم فعّل خيار SmartKey Keyboard، وبعدها ارجع لاختياره ككيبورد أساسي."
                                } else {
                                    "تم التفعيل! الآن اضغط «تعيين ككيبورد أساسي» واختر SmartKey Keyboard من القائمة."
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!isSystemImeEnabled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isSystemImeEnabled) "1. مُفعّل ✓" else "1. تفعيل",
                                        color = if (!isSystemImeEnabled) Color.White else EmeraldMint,
                                        fontSize = 12.sp
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (!isSystemImeEnabled) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("يرجى تفعيل SmartKey أولاً في الخطوة 1")
                                            }
                                            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                                        } else {
                                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                            imm?.showInputMethodPicker()
                                            scope.launch {
                                                repeat(10) {
                                                    delay(500)
                                                    refreshImeStatus()
                                                    if (isSystemImeDefault) return@launch
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSystemImeEnabled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Text(
                                        text = "2. تعيين كـ أساسي",
                                        color = if (isSystemImeEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else {
                            // System Keyboard live test field when SmartKey is set as default!
                            OutlinedTextField(
                                value = systemTestText,
                                onValueChange = { systemTestText = it },
                                label = { Text("جرّب الكيبورد الأساسي للنظام هنا", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            onToggleKeyboardVisible(false)
                                        }
                                    }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                        imm?.showInputMethodPicker()
                                        scope.launch {
                                            repeat(8) {
                                                delay(500)
                                                refreshImeStatus()
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تبديل الكيبورد", fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = onOpenSettings) {
                                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("الإعدادات", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Live Interactive Text Composer Card (uses docked in-app SmartKey)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleKeyboardVisible(true) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مساحة التجربة المباشرة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("SmartKey", composerValue.text))
                                        onSaveClip(composerValue.text)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تم النسخ والحفظ في حافظة الكيبورد")
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Copy text",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onComposerValueChange(TextFieldValue("", TextRange(0))) }
                                ) {
                                    Icon(
                                        Icons.Default.Clear,
                                        contentDescription = "Clear text",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        @Suppress("DEPRECATION")
                        CompositionLocalProvider(LocalTextInputService provides null) {
                            BasicTextField(
                                value = composerValue,
                                onValueChange = onComposerValueChange,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    fontFamily = settings.keycapFont.resolveFamily(
                                        settings.activeLanguage == KeyboardLanguage.ARABIC
                                    )
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isKeyboardVisible) 95.dp else 180.dp)
                                    .testTag("playground_text_input"),
                                decorationBox = { inner ->
                                    if (composerValue.text.isEmpty()) {
                                        Text(
                                            text = "اكتب هنا بالعربية أو الإنجليزية وجرّب الإيموجيات...",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 15.sp
                                        )
                                    }
                                    inner()
                                }
                            )
                        }
                    }
                }

                if (!isKeyboardVisible) {
                    Button(
                        onClick = { onToggleKeyboardVisible(true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Keyboard, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("إظهار لوحة المفاتيح")
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { onSwitchLanguage() },
                            label = {
                                Text(
                                    if (settings.activeLanguage == KeyboardLanguage.ENGLISH_UK) "Switch to العربية"
                                    else "Switch to English (UK)",
                                    fontSize = 12.sp
                                )
                            }
                        )
                        AssistChip(
                            onClick = { onPanelChange(KeyboardPanel.FONTS) },
                            label = { Text("Fonts 𝔸𝕒", fontSize = 12.sp) }
                        )
                        AssistChip(
                            onClick = { onPanelChange(KeyboardPanel.RESIZE) },
                            label = { Text("Resize ↕", fontSize = 12.sp) }
                        )
                        AssistChip(
                            onClick = onOpenThemes,
                            label = { Text("Themes 🎨", fontSize = 12.sp) }
                        )
                        AssistChip(
                            onClick = { onPanelChange(KeyboardPanel.EMOJI) },
                            label = { Text("450+ Emojis 😀", fontSize = 12.sp) }
                        )
                        AssistChip(
                            onClick = onOpenSettings,
                            label = { Text("Settings ⚙️", fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Docked Interactive SmartKey Keyboard
            AnimatedVisibility(
                visible = isKeyboardVisible,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                SmartKeyKeyboardView(
                    settings = settings,
                    activePanel = activePanel,
                    shiftState = shiftState,
                    arabicShift = arabicShift,
                    emojiCategory = emojiCategory,
                    emojiSearchQuery = emojiSearchQuery,
                    wordPredictions = wordPredictions,
                    emojiSuggestions = emojiSuggestions,
                    composerText = composerValue.text,
                    writingAssistState = writingAssistState,
                    translationState = translationState,
                    handwritingState = handwritingState,
                    voiceListening = voiceListening,
                    voicePartialText = voicePartialText,
                    voiceError = voiceError,
                    voiceRms = voiceRms,
                    onKeyCommit = onKeyCommit,
                    onCommitSwipeWord = onCommitSwipeWord,
                    onBackspace = onBackspace,
                    onDeleteWord = onDeleteWord,
                    onToggleShift = onToggleShift,
                    onSwitchLanguage = onSwitchLanguage,
                    onMoveCursor = onMoveCursor,
                    onPanelChange = onPanelChange,
                    onEmojiCategoryChange = onEmojiCategoryChange,
                    onEmojiSearchChange = onEmojiSearchChange,
                    onEmojiSelected = onEmojiSelected,
                    customStickers = customStickers,
                    onStickerClick = onStickerClick,
                    onAddStickerClick = onAddStickerClick,
                    onDeleteSticker = onDeleteSticker,
                    onPredictionAccepted = onPredictionAccepted,
                    onRunWritingAssist = onRunWritingAssist,
                    onRunWritingAssistWithPrompt = onRunWritingAssistWithPrompt,
                    suggestedRepliesState = suggestedRepliesState,
                    onRunSuggestedReplies = onRunSuggestedReplies,
                    onResetWritingAssist = onResetWritingAssist,
                    onApplyAiText = onApplyAiText,
                    onUpdateTranslationLangs = onUpdateTranslationLangs,
                    onRunTranslation = onRunTranslation,
                    onSaveClip = onSaveClip,
                    onInsertClipImage = onInsertClipImage,
                    onImportScreenshots = onImportScreenshots,
                    onToggleClipPin = onToggleClipPin,
                    onDeleteClip = onDeleteClip,
                    onClearUnpinnedClips = onClearUnpinnedClips,
                    onRecognizeHandwriting = onRecognizeHandwriting,
                    onToggleToolbarAction = onToggleToolbarAction,
                    onSelectKeycapFont = onSelectKeycapFont,
                    onSelectOutputFont = onSelectOutputFont,
                    onResizeKeyboard = onResizeKeyboard,
                    onResetKeyboardSize = onResetKeyboardSize,
                    onSelectAll = onSelectAll,
                    onJumpStart = onJumpStart,
                    onJumpEnd = onJumpEnd,
                    onCycleMode = onCycleMode,
                    onToggleOneHandedSide = onToggleOneHandedSide,
                    onExitOneHanded = onExitOneHanded,
                    onOpenSettings = onOpenSettings,
                    onOpenThemes = onOpenThemes,
                    onOpenCreativeStudio = onOpenCreativeStudio,
                    onVoiceInputClick = onVoiceInputClick,
                    onSwitchVoiceLanguage = onSwitchVoiceLanguage,
                    onAutoPilotClick = onAutoPilotClick,
                    onToggleCrazyAutoPilot = onToggleCrazyAutoPilot,
                    autoPilotState = autoPilotState,
                    onLaunchAutoPilot = onLaunchAutoPilot,
                    onInsertAutoPilotDraft = onInsertAutoPilotDraft,
                    onRerollAutoPilot = onRerollAutoPilot,
                    onCancelAutoPilot = onCancelAutoPilot,
                    onSelectAutoPilotVibe = onSelectAutoPilotVibe,
                    onSelectAutoPilotDialect = onSelectAutoPilotDialect,
                    onSelectAutoPilotChaosLevel = onSelectAutoPilotChaosLevel,
                    onToggleAutoPilotReview = onToggleAutoPilotReview,
                    onToggleAutoPilotAutoSend = onToggleAutoPilotAutoSend,
                    detectedChatMessages = detectedChatMessages,
                    detectedAppLabel = detectedAppLabel,
                    chatReaderConnected = chatReaderConnected,
                    onRefreshChatMessages = onRefreshChatMessages,
                    onEnableChatReader = onEnableChatReader,
                    onSelectCrazyAutoPilot = onSelectCrazyAutoPilot,
                    onReorderToolbar = onReorderToolbar,
                    onSelectAiPersona = onSelectAiPersona,
                    activeNudge = activeNudge,
                    secondaryNudge = secondaryNudge,
                    onNudgeClick = onNudgeClick,
                    onDismissNudge = onDismissNudge,
                    onHideKeyboard = { onToggleKeyboardVisible(false) },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    }
}
