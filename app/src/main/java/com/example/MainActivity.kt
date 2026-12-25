package com.example

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ClipboardSyncManager
import com.example.data.EmojiCategory
import com.example.data.KeyboardFontEngine
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.IosEmojiFontManager
import com.example.data.IosTypographyFontManager
import com.example.data.StickerRepository
import com.example.firebase.configureAppCheck
import com.example.ui.playground.KeyboardPlaygroundScreen
import com.example.ui.settings.SpecialIosThemeSettingsScreen
import com.example.ui.settings.SpecialSamsungSettingsScreen
import com.example.ui.stickers.StickerMakerDialog
import kotlinx.coroutines.launch
import com.example.ui.settings.AboutSettingsScreen
import com.example.ui.settings.CreativeStudioScreen
import com.example.ui.settings.CustomSymbolsSettingsScreen
import com.example.ui.settings.FontSizeSettingsScreen
import com.example.ui.settings.HandwritingSettingsScreen
import com.example.ui.settings.LanguagesSettingsScreen
import com.example.ui.settings.LayoutSettingsScreen
import com.example.ui.settings.ModeSettingsScreen
import com.example.ui.settings.MoreTypingSettingsScreen
import com.example.ui.settings.NowNudgeSettingsScreen
import com.example.ui.settings.PermissionsSettingsScreen
import com.example.ui.settings.PredictiveTextSettingsScreen
import com.example.ui.settings.SettingsHomeScreen
import com.example.ui.settings.SizeTransparencySettingsScreen
import com.example.ui.settings.SwipeFeedbackSettingsScreen
import com.example.ui.settings.TextShortcutsSettingsScreen
import com.example.ui.settings.ThemeSettingsScreen
import com.example.ui.settings.ThirdPartyContentSettingsScreen
import com.example.ui.settings.TranslationSettingsScreen
import com.example.ui.settings.VoiceInputSettingsScreen
import com.example.ui.settings.WritingAssistSettingsScreen
import com.example.ui.theme.SmartKeyTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.KeyboardPanel
import com.example.viewmodel.KeyboardViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: KeyboardViewModel by viewModels()
    private var voiceRequestCounter by mutableIntStateOf(0)
    private var photoPickerRequestCounter by mutableIntStateOf(0)
    private var stickerMakerRequestCounter by mutableIntStateOf(0)
    private var pendingStickerUri by mutableStateOf<Uri?>(null)
    private var pendingMultiStickerUris by mutableStateOf<List<Uri>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering UI or creating ViewModels
        configureAppCheck(this, intent)
        viewModel.refreshAppCheckStatus()

        enableEdgeToEdge()
        handleLaunchIntent(intent)

        setContent {
            SmartKeyTheme(darkTheme = true) {
                SmartKeyAppRoot(
                    viewModel = viewModel,
                    voiceRequestCounter = voiceRequestCounter,
                    photoPickerRequestCounter = photoPickerRequestCounter,
                    stickerMakerRequestCounter = stickerMakerRequestCounter,
                    incomingStickerUri = pendingStickerUri,
                    incomingMultiStickerUris = pendingMultiStickerUris,
                    onConsumeIncomingStickerUri = { pendingStickerUri = null },
                    onConsumeIncomingMultiStickerUris = { pendingMultiStickerUris = emptyList() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.syncSystemClipboard()
        viewModel.refreshAppCheckStatus()
        StickerRepository.reload(this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            viewModel.syncSystemClipboard()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        configureAppCheck(this, intent)
        viewModel.refreshAppCheckStatus()
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent == null) return
        when {
            intent.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true -> {
                val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (uri != null) {
                    viewModel.popToPlayground()
                    viewModel.setKeyboardVisible(true)
                    viewModel.setActivePanel(KeyboardPanel.EMOJI)
                    viewModel.setEmojiCategory(EmojiCategory.MY_STICKERS)
                    pendingStickerUri = uri
                    stickerMakerRequestCounter++
                }
            }
            intent.action == Intent.ACTION_SEND_MULTIPLE && intent.type?.startsWith("image/") == true -> {
                val uris = IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (!uris.isNullOrEmpty()) {
                    viewModel.popToPlayground()
                    viewModel.setKeyboardVisible(true)
                    viewModel.setActivePanel(KeyboardPanel.EMOJI)
                    viewModel.setEmojiCategory(EmojiCategory.MY_STICKERS)
                    pendingMultiStickerUris = uris.toList()
                }
            }
            intent.getBooleanExtra("open_sticker_maker", false) -> {
                viewModel.popToPlayground()
                viewModel.setKeyboardVisible(true)
                viewModel.setActivePanel(KeyboardPanel.EMOJI)
                viewModel.setEmojiCategory(EmojiCategory.MY_STICKERS)
                stickerMakerRequestCounter++
            }
            intent.getBooleanExtra("open_themes", false) -> viewModel.navigateTo(AppScreen.ThemeSettings)
            intent.getBooleanExtra("open_settings", false) -> viewModel.navigateTo(AppScreen.SettingsHome)
            intent.getBooleanExtra("open_creative", false) -> viewModel.navigateTo(AppScreen.CreativeStudio)
            intent.getBooleanExtra("open_screenshots_picker", false) -> {
                viewModel.popToPlayground()
                viewModel.setKeyboardVisible(true)
                viewModel.setActivePanel(KeyboardPanel.CLIPBOARD)
                photoPickerRequestCounter++
            }
            intent.getBooleanExtra("request_voice_permission", false) ||
                intent.getBooleanExtra("open_voice", false) -> {
                viewModel.popToPlayground()
                viewModel.setKeyboardVisible(true)
                viewModel.setActivePanel(KeyboardPanel.ALPHA)
                voiceRequestCounter++
            }
        }
    }
}

@Composable
private fun SmartKeyAppRoot(
    viewModel: KeyboardViewModel,
    voiceRequestCounter: Int = 0,
    photoPickerRequestCounter: Int = 0,
    stickerMakerRequestCounter: Int = 0,
    incomingStickerUri: Uri? = null,
    incomingMultiStickerUris: List<Uri> = emptyList(),
    onConsumeIncomingStickerUri: () -> Unit = {},
    onConsumeIncomingMultiStickerUris: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activePanel by viewModel.activePanel.collectAsStateWithLifecycle()
    val shiftState by viewModel.shiftState.collectAsStateWithLifecycle()
    val arabicShift by viewModel.arabicShift.collectAsStateWithLifecycle()
    val emojiCategory by viewModel.emojiCategory.collectAsStateWithLifecycle()
    val emojiSearch by viewModel.emojiSearchQuery.collectAsStateWithLifecycle()
    val isKeyboardVisible by viewModel.isKeyboardVisible.collectAsStateWithLifecycle()
    val composerValue by viewModel.composerValue.collectAsStateWithLifecycle()
    val predictions by viewModel.wordPredictions.collectAsStateWithLifecycle()
    val emojiSuggestions by viewModel.emojiSuggestions.collectAsStateWithLifecycle()
    val writingAssistState by viewModel.writingAssistState.collectAsStateWithLifecycle()
    val suggestedRepliesState by viewModel.suggestedRepliesState.collectAsStateWithLifecycle()
    val autoPilotState by viewModel.autoPilotState.collectAsStateWithLifecycle()
    val detectedChatMessages by com.example.ime.SmartKeyChatReaderService.messages.collectAsStateWithLifecycle()
    val detectedAppLabel by com.example.ime.SmartKeyChatReaderService.activeAppLabel.collectAsStateWithLifecycle()
    val chatReaderConnected by com.example.ime.SmartKeyChatReaderService.isConnected.collectAsStateWithLifecycle()
    val translationState by viewModel.translationState.collectAsStateWithLifecycle()
    val handwritingState by viewModel.handwritingState.collectAsStateWithLifecycle()
    val creativePairs by viewModel.creativePairsState.collectAsStateWithLifecycle()
    val creativeCaption by viewModel.creativeCaption.collectAsStateWithLifecycle()
    val creativeLoading by viewModel.creativeLoading.collectAsStateWithLifecycle()
    val creativeError by viewModel.creativeError.collectAsStateWithLifecycle()
    val voiceListening by viewModel.voiceListening.collectAsStateWithLifecycle()
    val voicePartialText by viewModel.voicePartialText.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceError.collectAsStateWithLifecycle()
    val voiceRms by viewModel.voiceRmsDb.collectAsStateWithLifecycle()
    val apkExtractState by viewModel.apkExtractState.collectAsStateWithLifecycle()
    val appCheckStatus by viewModel.appCheckBridgeStatus.collectAsStateWithLifecycle()
    val aiTestState by viewModel.aiTestState.collectAsStateWithLifecycle()
    val activeNudge by viewModel.activeNudge.collectAsStateWithLifecycle()
    val secondaryNudge by viewModel.secondaryNudge.collectAsStateWithLifecycle()

    val currentSettings by rememberUpdatedState(settings)
    var userWantsVoiceActive by remember { mutableStateOf(false) }
    var ignoringCancelError by remember { mutableStateOf(false) }

    // Listen for system clipboard updates automatically while app is active
    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val listener = ClipboardManager.OnPrimaryClipChangedListener {
            viewModel.syncSystemClipboard()
        }
        cm?.addPrimaryClipChangedListener(listener)
        onDispose {
            cm?.removePrimaryClipChangedListener(listener)
        }
    }

    // Zero-permission Android Photo Picker for importing screenshots into SmartKey Clipboard
    val screenshotPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importClipboardMediaUris(uris)
            Toast.makeText(context, "تم حفظ ${uris.size} صور في حافظة الكيبورد", Toast.LENGTH_SHORT).show()
        }
    }

    // Custom Stickers state & zero-permission Photo Pickers
    val customStickers by StickerRepository.stickers.collectAsStateWithLifecycle()
    var showStickerMaker by remember { mutableStateOf(false) }
    var stickerDraftUri by remember { mutableStateOf<Uri?>(null) }

    val stickerSinglePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            stickerDraftUri = uri
            showStickerMaker = true
        }
    }

    val stickerMultiPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(15)
    ) { uris ->
        if (uris.isNotEmpty()) {
            Toast.makeText(context, "جاري تجهيز ${uris.size} ملصقات...", Toast.LENGTH_SHORT).show()
            scope.launch {
                val savedCount = StickerRepository.quickImportUris(context, uris)
                Toast.makeText(context, "تمت إضافة $savedCount ملصق لقسم الإيموجي 🎉", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        StickerRepository.reload(context)
        IosEmojiFontManager.ensureLoaded(context)
        IosTypographyFontManager.ensureLoaded(context)
    }

    LaunchedEffect(stickerMakerRequestCounter, incomingStickerUri) {
        if (incomingStickerUri != null) {
            stickerDraftUri = incomingStickerUri
            showStickerMaker = true
            onConsumeIncomingStickerUri()
        } else if (stickerMakerRequestCounter > 0) {
            stickerDraftUri = null
            showStickerMaker = true
        }
    }

    LaunchedEffect(incomingMultiStickerUris) {
        if (incomingMultiStickerUris.isNotEmpty()) {
            val batch = incomingMultiStickerUris.toList()
            onConsumeIncomingMultiStickerUris()
            Toast.makeText(context, "جاري استيراد ${batch.size} ملصقات من المعرض...", Toast.LENGTH_SHORT).show()
            val savedCount = StickerRepository.quickImportUris(context, batch)
            Toast.makeText(context, "تمت إضافة $savedCount ملصق لقسم الإيموجي 🎉", Toast.LENGTH_SHORT).show()
        }
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    fun startDictation(targetLang: KeyboardLanguage = currentSettings.activeLanguage) {
        if (speechRecognizer == null) {
            userWantsVoiceActive = false
            viewModel.setVoiceError("خدمة التعرف على الصوت غير متوفرة")
            Toast.makeText(context, "Speech recognition not available on this device", Toast.LENGTH_SHORT).show()
            return
        }
        val locale = if (targetLang == KeyboardLanguage.ARABIC) "ar-SA" else "en-GB"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        ignoringCancelError = false
        viewModel.setVoicePartialText("")
        viewModel.setVoiceError(null)
        viewModel.setVoiceListening(true)
        runCatching { speechRecognizer.startListening(intent) }.onFailure {
            mainHandler.postDelayed({
                if (userWantsVoiceActive) startDictation(currentSettings.activeLanguage)
            }, 220L)
        }
    }

    fun scheduleRestart(delayMs: Long = 140L) {
        if (!userWantsVoiceActive) return
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.postDelayed({
            if (userWantsVoiceActive) {
                startDictation(currentSettings.activeLanguage)
            }
        }, delayMs)
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                ignoringCancelError = false
                viewModel.setVoiceError(null)
                viewModel.setVoiceListening(true)
            }

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) {
                viewModel.setVoiceRms(rmsdB)
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                viewModel.setVoiceRms(0f)
            }

            override fun onError(error: Int) {
                viewModel.setVoiceRms(0f)
                if (ignoringCancelError && (error == SpeechRecognizer.ERROR_CLIENT || error == SpeechRecognizer.ERROR_NO_MATCH)) {
                    ignoringCancelError = false
                    viewModel.setVoiceListening(false)
                    return
                }
                if (userWantsVoiceActive && (
                        error == SpeechRecognizer.ERROR_NO_MATCH ||
                            error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                        )
                ) {
                    scheduleRestart(if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) 320L else 140L)
                    return
                }
                userWantsVoiceActive = false
                viewModel.setVoiceListening(false)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "اضغط لمنح إذن الميكروفون"
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "تحقق من اتصال الإنترنت"
                    SpeechRecognizer.ERROR_AUDIO -> "تعذر الوصول للميكروفون"
                    else -> "تعذر التعرف على الصوت ($error)"
                }
                viewModel.setVoiceError(msg)
            }

            override fun onResults(results: Bundle?) {
                viewModel.setVoicePartialText("")
                viewModel.setVoiceRms(0f)
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    val styled = KeyboardFontEngine.transform(spoken, currentSettings.outputFontStyle)
                    viewModel.onKeyCommit("$styled ")
                }
                if (userWantsVoiceActive) {
                    scheduleRestart(120L)
                } else {
                    viewModel.setVoiceListening(false)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    viewModel.setVoicePartialText(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        onDispose {
            mainHandler.removeCallbacksAndMessages(null)
            speechRecognizer?.destroy()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            userWantsVoiceActive = true
            startDictation(currentSettings.activeLanguage)
        } else {
            userWantsVoiceActive = false
            viewModel.setVoiceError("مطلوب إذن الميكروفون للتسجيل الصوتي")
            Toast.makeText(context, "Microphone permission is required for voice input", Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerVoiceInput() {
        if (userWantsVoiceActive || voiceListening) {
            userWantsVoiceActive = false
            mainHandler.removeCallbacksAndMessages(null)
            ignoringCancelError = true
            speechRecognizer?.stopListening()
            viewModel.setVoiceListening(false)
            viewModel.setVoiceRms(0f)
            viewModel.setVoicePartialText("")
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            userWantsVoiceActive = true
            startDictation(currentSettings.activeLanguage)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(settings.activeLanguage) {
        if (userWantsVoiceActive) {
            ignoringCancelError = true
            speechRecognizer?.cancel()
            scheduleRestart(160L)
        }
    }

    LaunchedEffect(voiceRequestCounter) {
        if (voiceRequestCounter > 0) {
            triggerVoiceInput()
        }
    }

    LaunchedEffect(photoPickerRequestCounter) {
        if (photoPickerRequestCounter > 0) {
            screenshotPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    LaunchedEffect(Unit) {
        if (creativePairs.isEmpty()) {
            viewModel.generateCreativePairs("Morning coffee & good vibes")
        }
    }

    Crossfade(targetState = currentScreen, label = "app_screen") { screen ->
        when (screen) {
            AppScreen.Playground -> KeyboardPlaygroundScreen(
                settings = settings,
                activePanel = activePanel,
                shiftState = shiftState,
                arabicShift = arabicShift,
                emojiCategory = emojiCategory,
                emojiSearchQuery = emojiSearch,
                isKeyboardVisible = isKeyboardVisible,
                composerValue = composerValue,
                wordPredictions = predictions,
                emojiSuggestions = emojiSuggestions,
                writingAssistState = writingAssistState,
                translationState = translationState,
                handwritingState = handwritingState,
                voiceListening = voiceListening,
                voicePartialText = voicePartialText,
                voiceError = voiceError,
                voiceRms = voiceRms,
                onComposerValueChange = viewModel::updateComposerValue,
                onKeyCommit = viewModel::onKeyCommit,
                onCommitSwipeWord = viewModel::commitSwipeWord,
                onBackspace = viewModel::onBackspace,
                onDeleteWord = viewModel::deletePreviousWord,
                onToggleShift = viewModel::toggleShift,
                onSwitchLanguage = viewModel::switchLanguage,
                onMoveCursor = viewModel::moveCursorBy,
                onPanelChange = { panel ->
                    if (panel == KeyboardPanel.CLIPBOARD) {
                        viewModel.syncSystemClipboard()
                    }
                    viewModel.setActivePanel(panel)
                },
                onEmojiCategoryChange = { cat ->
                    if (cat == EmojiCategory.MY_STICKERS) {
                        StickerRepository.reload(context)
                    }
                    viewModel.setEmojiCategory(cat)
                },
                onEmojiSearchChange = viewModel::setEmojiSearchQuery,
                onEmojiSelected = viewModel::onEmojiSelected,
                customStickers = customStickers,
                onStickerClick = { sticker ->
                    StickerRepository.copyStickerToSystemClipboard(context, sticker.filePath)
                    Toast.makeText(context, "تم نسخ الملصق للحافظة (يعمل مباشرة داخل تطبيقات الدردشة)", Toast.LENGTH_SHORT).show()
                },
                onAddStickerClick = {
                    stickerDraftUri = null
                    showStickerMaker = true
                },
                onDeleteSticker = { sticker ->
                    StickerRepository.deleteSticker(context, sticker)
                    Toast.makeText(context, "تم حذف الملصق", Toast.LENGTH_SHORT).show()
                },
                onPredictionAccepted = viewModel::acceptPrediction,
                onRunWritingAssist = { style -> viewModel.runWritingAssist(composerValue.text, style) },
                onRunWritingAssistWithPrompt = viewModel::runWritingAssistWithPrompt,
                suggestedRepliesState = suggestedRepliesState,
                onRunSuggestedReplies = viewModel::runSuggestedReplies,
                onResetWritingAssist = viewModel::clearWritingAssist,
                onApplyAiText = viewModel::applyAiTextToComposer,
                onUpdateTranslationLangs = { src, dst ->
                    viewModel.updateSettings { it.copy(translationSourceLang = src, translationTargetLang = dst) }
                },
                onRunTranslation = viewModel::runTranslation,
                onSaveClip = viewModel::addToClipboard,
                onInsertClipImage = { imagePath ->
                    ClipboardSyncManager.copyImageToSystemClipboard(context, imagePath)
                    Toast.makeText(context, "تم نسخ الصورة للحافظة", Toast.LENGTH_SHORT).show()
                },
                onImportScreenshots = {
                    screenshotPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onToggleClipPin = viewModel::toggleClipboardPin,
                onDeleteClip = viewModel::deleteClipboardItem,
                onClearUnpinnedClips = viewModel::clearUnpinnedClipboard,
                onRecognizeHandwriting = viewModel::recognizeHandwriting,
                onToggleToolbarAction = viewModel::toggleToolbarAction,
                onSelectKeycapFont = viewModel::setKeycapFont,
                onSelectOutputFont = viewModel::setOutputFontStyle,
                onResizeKeyboard = viewModel::updateKeyboardSize,
                onResetKeyboardSize = viewModel::resetKeyboardSize,
                onSelectAll = viewModel::selectAllText,
                onJumpStart = viewModel::jumpCursorToStart,
                onJumpEnd = viewModel::jumpCursorToEnd,
                onCycleMode = {
                    val next = when (settings.keyboardMode) {
                        KeyboardMode.STANDARD -> KeyboardMode.SPLIT
                        KeyboardMode.SPLIT -> KeyboardMode.ONE_HANDED
                        KeyboardMode.ONE_HANDED -> KeyboardMode.FLOATING
                        KeyboardMode.FLOATING -> KeyboardMode.STANDARD
                    }
                    viewModel.setKeyboardMode(next)
                },
                onToggleOneHandedSide = {
                    viewModel.setKeyboardMode(KeyboardMode.ONE_HANDED)
                    viewModel.toggleOneHandedSide()
                },
                onExitOneHanded = { viewModel.setKeyboardMode(KeyboardMode.STANDARD) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SettingsHome) },
                onOpenThemes = { viewModel.navigateTo(AppScreen.ThemeSettings) },
                onOpenCreativeStudio = { viewModel.navigateTo(AppScreen.CreativeStudio) },
                onVoiceInputClick = ::triggerVoiceInput,
                onSwitchVoiceLanguage = viewModel::switchLanguage,
                onAutoPilotClick = { viewModel.runAutoPilot() },
                onToggleCrazyAutoPilot = { viewModel.setCrazyAutoPilotActive(!settings.crazyAutoPilotActive) },
                autoPilotState = autoPilotState,
                onLaunchAutoPilot = { isCrazy, sourceOverride, quickIntent ->
                    viewModel.runAutoPilot(
                        incomingMessage = sourceOverride,
                        forceCrazy = isCrazy,
                        quickIntent = quickIntent
                    )
                },
                onInsertAutoPilotDraft = { text ->
                    viewModel.insertAutoPilotDraft(text, autoSend = settings.autoPilotAutoSend)
                },
                onRerollAutoPilot = viewModel::rerollAutoPilot,
                onCancelAutoPilot = viewModel::cancelAutoPilot,
                onSelectAutoPilotVibe = viewModel::setAutoPilotVibe,
                onSelectAutoPilotDialect = viewModel::setAutoPilotDialect,
                onSelectAutoPilotChaosLevel = viewModel::setAutoPilotChaosLevel,
                onToggleAutoPilotReview = viewModel::toggleAutoPilotReviewMode,
                onToggleAutoPilotAutoSend = viewModel::toggleAutoPilotAutoSend,
                detectedChatMessages = detectedChatMessages,
                detectedAppLabel = detectedAppLabel,
                chatReaderConnected = chatReaderConnected,
                onRefreshChatMessages = { com.example.ime.SmartKeyChatReaderService.refreshSnapshot() },
                onEnableChatReader = { com.example.ime.SmartKeyChatReaderService.openAccessibilitySettings(context) },
                onSelectCrazyAutoPilot = viewModel::setCrazyAutoPilotActive,
                onReorderToolbar = viewModel::reorderToolbarItems,
                onSelectAiPersona = viewModel::setAiAssistantPersona,
                activeNudge = activeNudge,
                secondaryNudge = secondaryNudge,
                onNudgeClick = viewModel::onNudgeClick,
                onDismissNudge = viewModel::dismissNudge,
                onToggleKeyboardVisible = viewModel::setKeyboardVisible
            )

            AppScreen.SettingsHome -> SettingsHomeScreen(
                settings = settings,
                apkExtractState = apkExtractState,
                appCheckStatus = appCheckStatus,
                aiTestState = aiTestState,
                onTestAiConnection = viewModel::testAiConnection,
                onApplyCustomDebugToken = viewModel::applyCustomDebugToken,
                onResetDebugToken = viewModel::resetAppCheckBridgeToDefault,
                onExtractApkClick = viewModel::extractApkToDownloads,
                onBack = { viewModel.navigateBack() },
                onNavigate = viewModel::navigateTo,
                onUpdateSettings = viewModel::updateSettings,
                onResetDefaults = viewModel::resetAllSettings
            )

            AppScreen.LanguagesSettings -> LanguagesSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.WritingAssistSettings -> WritingAssistSettingsScreen(
                appCheckStatus = appCheckStatus,
                aiTestState = aiTestState,
                settings = settings,
                onUpdateSettings = viewModel::updateSettings,
                onTestAiConnection = viewModel::testAiConnection,
                onApplyCustomToken = viewModel::applyCustomDebugToken,
                onResetToken = viewModel::resetAppCheckBridgeToDefault,
                onBack = { viewModel.navigateBack() }
            )

            AppScreen.CreativeStudio -> CreativeStudioScreen(
                pairs = creativePairs,
                caption = creativeCaption,
                isLoading = creativeLoading,
                error = creativeError,
                onGenerate = viewModel::generateCreativePairs,
                onInsertPair = { pair ->
                    viewModel.onKeyCommit(pair)
                    viewModel.popToPlayground()
                },
                onBack = { viewModel.navigateBack() }
            )

            AppScreen.PredictiveTextSettings -> PredictiveTextSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.TextShortcutsSettings -> TextShortcutsSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onAddShortcut = viewModel::addTextShortcut,
                onRemoveShortcut = viewModel::removeTextShortcut
            )

            AppScreen.MoreTypingSettings -> MoreTypingSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.ThemeSettings -> ThemeSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.ModeSettings -> ModeSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.SizeTransparencySettings -> SizeTransparencySettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.LayoutSettings -> LayoutSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.FontSizeSettings -> FontSizeSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.CustomSymbolsSettings -> CustomSymbolsSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.SwipeFeedbackSettings -> SwipeFeedbackSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.VoiceInputSettings -> VoiceInputSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.HandwritingSettings -> HandwritingSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.TranslationSettings -> TranslationSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.ThirdPartyContentSettings -> ThirdPartyContentSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.PermissionsSettings -> PermissionsSettingsScreen(
                onBack = { viewModel.navigateBack() }
            )

            AppScreen.AboutSettings -> AboutSettingsScreen(
                onBack = { viewModel.navigateBack() }
            )

            AppScreen.NowNudgeSettings -> NowNudgeSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.SpecialSamsungSettings -> SpecialSamsungSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )

            AppScreen.SpecialIosThemeSettings -> SpecialIosThemeSettingsScreen(
                settings = settings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = viewModel::updateSettings
            )
        }
    }

    if (showStickerMaker) {
        StickerMakerDialog(
            initialImageUri = stickerDraftUri,
            existingStickers = customStickers,
            onPickSingleImage = {
                stickerSinglePickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickMultipleImages = {
                stickerMultiPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDeleteSticker = { sticker ->
                StickerRepository.deleteSticker(context, sticker)
                Toast.makeText(context, "تم حذف الملصق", Toast.LENGTH_SHORT).show()
            },
            onStickerSaved = {
                stickerDraftUri = null
                viewModel.setActivePanel(KeyboardPanel.EMOJI)
                viewModel.setEmojiCategory(EmojiCategory.MY_STICKERS)
                Toast.makeText(context, "تم حفظ الملصق داخل قسم الإيموجي 🎉", Toast.LENGTH_SHORT).show()
            },
            onDismiss = {
                showStickerMaker = false
                stickerDraftUri = null
            }
        )
    }
}
