package com.example.ime

import android.Manifest
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.ai.AiUiState
import com.example.ai.AutoPilotDialect
import com.example.ai.AutoPilotUiState
import com.example.ai.AutoPilotVibe
import com.example.ai.KeyboardAiAssistant
import com.example.ai.SuggestedRepliesUiState
import com.example.data.ClipboardEntry
import com.example.data.ClipboardSyncManager
import com.example.data.EmojiCategory
import com.example.data.EmojiRepository
import com.example.data.KeyboardFontEngine
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.KeyboardSettingsRepository
import com.example.data.NowNudgeEngine
import com.example.data.NowNudgeSuggestion
import com.example.data.OneHandedSide
import com.example.data.OutputFontStyle
import com.example.data.PredictionEngine
import com.example.data.IosEmojiFontManager
import com.example.data.IosTypographyFontManager
import com.example.data.StickerRepository
import com.example.firebase.ensureAppCheckConfigured
import com.example.ui.keyboard.KeyboardEnterAction
import com.example.ui.keyboard.SmartKeyKeyboardView
import com.example.ui.theme.SmartKeyTheme
import com.example.viewmodel.KeyboardPanel
import com.example.viewmodel.ShiftState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.text.BreakIterator
import java.util.UUID

class SmartKeyImeService : InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var repository: KeyboardSettingsRepository
    private val aiAssistant by lazy { KeyboardAiAssistant() }
    private var lastSpaceTap = 0L
    private var extractedBeforeCursorState = mutableStateOf("")
    private var enterActionState = mutableStateOf(KeyboardEnterAction.RETURN)
    private var enterActionLabelState = mutableStateOf<String?>(null)
    private var activeNudgeState = mutableStateOf<NowNudgeSuggestion?>(null)
    private var secondaryNudgeState = mutableStateOf<NowNudgeSuggestion?>(null)
    private var editorInfoState = mutableStateOf<EditorInfo?>(null)

    private var speechRecognizer: SpeechRecognizer? = null
    private var userWantsVoiceActive = false
    private var activeVoiceLanguage = KeyboardLanguage.ENGLISH_UK
    private var saveScreenshotsEnabled = true
    private var oneTimeCopyPillEnabled = true
    private var voiceListeningState = mutableStateOf(false)
    private var voicePartialState = mutableStateOf("")
    private var voiceErrorState = mutableStateOf<String?>(null)
    private var voiceRmsState = mutableFloatStateOf(0f)
    private var ignoringCancelError = false
    private var activeOutputFontStyle = OutputFontStyle.NORMAL

    private enum class AssistReplaceMode { NONE, SELECTION, FULL_EDITOR }

    private fun readFullEditorText(ic: InputConnection?): String {
        if (ic == null) return ""
        val extracted = runCatching {
            ic.getExtractedText(
                ExtractedTextRequest().apply {
                    hintMaxChars = 4000
                    hintMaxLines = 120
                },
                0
            )?.text?.toString()
        }.getOrNull()
        if (!extracted.isNullOrBlank()) return extracted
        val before = ic.getTextBeforeCursor(1500, 0)?.toString().orEmpty()
        val after = ic.getTextAfterCursor(1500, 0)?.toString().orEmpty()
        return before + after
    }

    private fun buildScreenContextDigest(
        screenMsgs: List<DetectedChatMessage>,
        appLabel: String,
        chatTitle: String,
        screenSummary: String,
        snippets: List<String>,
        userDraft: String
    ): String = buildString {
        if (appLabel.isNotBlank()) appendLine("App: $appLabel")
        if (chatTitle.isNotBlank()) appendLine("Screen / Chat / URL: $chatTitle")
        if (screenSummary.isNotBlank()) {
            appendLine(screenSummary)
        } else {
            if (screenMsgs.isNotEmpty()) {
                appendLine("Messages:")
                screenMsgs.takeLast(12).forEach { m ->
                    appendLine((if (m.isOutgoing) "Me: " else "Them: ") + m.text)
                }
            }
            if (snippets.isNotEmpty()) {
                appendLine("Visible Screen Text:")
                snippets.take(18).forEach { appendLine("- $it") }
            }
        }
        if (userDraft.isNotBlank()) {
            appendLine("User current draft in input field: $userDraft")
        }
    }.trim()

    private fun clearNudges() {
        activeNudgeState.value = null
        secondaryNudgeState.value = null
    }

    private fun handleFreshClipForNudge(entry: ClipboardEntry?) {
        if (entry == null || !oneTimeCopyPillEnabled) return
        activeNudgeState.value = NowNudgeSuggestion.PasteClip(entry)
        secondaryNudgeState.value = if (entry.imagePath == null) {
            NowNudgeEngine.detectActionFromText(
                rawText = entry.text,
                isArabic = activeVoiceLanguage == KeyboardLanguage.ARABIC
            )
        } else null
    }

    private fun syncClipboardAndMaybeNudge() {
        serviceScope.launch {
            val fresh = ClipboardSyncManager.syncFromSystemClipboard(
                context = this@SmartKeyImeService,
                repository = repository,
                saveImages = saveScreenshotsEnabled
            )
            handleFreshClipForNudge(fresh)
        }
    }

    private var clipboardManager: ClipboardManager? = null
    private val clipChangeListener = ClipboardManager.OnPrimaryClipChangedListener {
        syncClipboardAndMaybeNudge()
    }

    override fun onCreate() {
        super.onCreate()
        ensureAppCheckConfigured(this)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        repository = KeyboardSettingsRepository.getInstance(this)
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboardManager?.addPrimaryClipChangedListener(clipChangeListener)
        serviceScope.launch {
            val s = repository.settingsFlow.first()
            saveScreenshotsEnabled = s.saveScreenshotsToClipboard
            oneTimeCopyPillEnabled = s.oneTimeCopyPastePill
            ClipboardSyncManager.syncFromSystemClipboard(
                context = this@SmartKeyImeService,
                repository = repository,
                saveImages = s.saveScreenshotsToClipboard
            )
        }
        initSpeechRecognizer()
    }

    private fun scheduleContinuousVoiceRestart(delayMs: Long = 160L) {
        if (!userWantsVoiceActive) return
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.postDelayed({
            if (userWantsVoiceActive) {
                startListeningInternal(activeVoiceLanguage)
            }
        }, delayMs)
    }

    private fun initSpeechRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    ignoringCancelError = false
                    voiceErrorState.value = null
                    voiceListeningState.value = true
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    voiceRmsState.floatValue = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    voiceRmsState.floatValue = 0f
                }

                override fun onError(error: Int) {
                    voiceRmsState.floatValue = 0f
                    if (ignoringCancelError && (error == SpeechRecognizer.ERROR_CLIENT || error == SpeechRecognizer.ERROR_NO_MATCH)) {
                        ignoringCancelError = false
                        voiceListeningState.value = false
                        return
                    }
                    if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        userWantsVoiceActive = false
                        voiceListeningState.value = false
                        voiceErrorState.value = "NO_MIC_PERM"
                        return
                    }
                    if (userWantsVoiceActive && (
                            error == SpeechRecognizer.ERROR_NO_MATCH ||
                                error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                                error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                            )
                    ) {
                        // Keep continuous voice mode running until the user taps the mic again
                        scheduleContinuousVoiceRestart(if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) 320L else 140L)
                        return
                    }
                    userWantsVoiceActive = false
                    voiceListeningState.value = false
                    voiceErrorState.value = when (error) {
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "تحقق من اتصال الإنترنت"
                        SpeechRecognizer.ERROR_AUDIO -> "تعذر الوصول للميكروفون"
                        else -> "تعذر التعرف على الصوت ($error)"
                    }
                }

                override fun onResults(results: Bundle?) {
                    voicePartialState.value = ""
                    voiceRmsState.floatValue = 0f
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        val styled = KeyboardFontEngine.transform(spoken, activeOutputFontStyle)
                        currentInputConnection?.commitText("$styled ", 1)
                        extractedBeforeCursorState.value =
                            currentInputConnection?.getTextBeforeCursor(300, 0)?.toString().orEmpty()
                    }
                    if (userWantsVoiceActive) {
                        scheduleContinuousVoiceRestart(120L)
                    } else {
                        voiceListeningState.value = false
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        voicePartialState.value = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
    }

    private fun startListeningInternal(targetLang: KeyboardLanguage) {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            userWantsVoiceActive = false
            voiceListeningState.value = false
            voiceErrorState.value = "NO_MIC_PERM"
            return
        }
        val sr = speechRecognizer ?: run {
            initSpeechRecognizer()
            speechRecognizer
        }
        if (sr == null) {
            userWantsVoiceActive = false
            voiceListeningState.value = false
            voiceErrorState.value = "خدمة الصوت غير متوفرة"
            return
        }
        activeVoiceLanguage = targetLang
        val locale = if (targetLang == KeyboardLanguage.ARABIC) "ar-SA" else "en-GB"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        ignoringCancelError = false
        voicePartialState.value = ""
        voiceErrorState.value = null
        voiceListeningState.value = true
        runCatching { sr.startListening(intent) }.onFailure {
            scheduleContinuousVoiceRestart(250L)
        }
    }

    private fun toggleImeDictation(targetLang: KeyboardLanguage) {
        if (userWantsVoiceActive || voiceListeningState.value) {
            userWantsVoiceActive = false
            mainHandler.removeCallbacksAndMessages(null)
            ignoringCancelError = true
            speechRecognizer?.stopListening()
            voiceListeningState.value = false
            voiceRmsState.floatValue = 0f
            voicePartialState.value = ""
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            voiceErrorState.value = "NO_MIC_PERM"
            return
        }
        userWantsVoiceActive = true
        startListeningInternal(targetLang)
    }

    private fun openMicPermissionFlow() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("request_voice_permission", true)
        }
        startActivity(intent)
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onWindowShown() {
        super.onWindowShown()
        ensureAppCheckConfigured(this)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        extractedBeforeCursorState.value = currentInputConnection?.getTextBeforeCursor(300, 0)?.toString().orEmpty()
        SmartKeyChatReaderService.refreshSnapshot()
        syncClipboardAndMaybeNudge()
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        if (userWantsVoiceActive || voiceListeningState.value) {
            userWantsVoiceActive = false
            mainHandler.removeCallbacksAndMessages(null)
            ignoringCancelError = true
            speechRecognizer?.cancel()
            voiceListeningState.value = false
            voiceRmsState.floatValue = 0f
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }
    }

    private fun resolveEnterAction(info: EditorInfo?): Pair<KeyboardEnterAction, String?> {
        if (info == null) return KeyboardEnterAction.RETURN to null
        val imeOptions = info.imeOptions
        val inputType = info.inputType
        val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val isMultiLine = (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val customLabel = info.actionLabel?.toString()?.trim()?.takeIf { it.isNotEmpty() && it.length <= 10 }

        if (noEnterAction) {
            return KeyboardEnterAction.RETURN to null
        }

        val actionId = imeOptions and EditorInfo.IME_MASK_ACTION
        if (info.actionId != 0) {
            return KeyboardEnterAction.GO to customLabel
        }

        val mapped = when (actionId) {
            EditorInfo.IME_ACTION_GO -> KeyboardEnterAction.GO
            EditorInfo.IME_ACTION_SEARCH -> KeyboardEnterAction.SEARCH
            EditorInfo.IME_ACTION_SEND -> KeyboardEnterAction.SEND
            EditorInfo.IME_ACTION_NEXT -> KeyboardEnterAction.NEXT
            EditorInfo.IME_ACTION_PREVIOUS -> KeyboardEnterAction.PREVIOUS
            EditorInfo.IME_ACTION_DONE -> KeyboardEnterAction.DONE
            else -> {
                if (isMultiLine) {
                    KeyboardEnterAction.RETURN
                } else {
                    when (inputType and InputType.TYPE_MASK_VARIATION) {
                        InputType.TYPE_TEXT_VARIATION_URI -> KeyboardEnterAction.GO
                        else -> KeyboardEnterAction.RETURN
                    }
                }
            }
        }
        return mapped to customLabel
    }

    private fun updateEnterActionFromEditor(info: EditorInfo?) {
        val (action, label) = resolveEnterAction(info)
        enterActionState.value = action
        enterActionLabelState.value = label
    }

    private fun handleEnterKey() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        if (info == null) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            return
        }

        val imeOptions = info.imeOptions
        val inputType = info.inputType
        val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val isMultiLine = (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val actionId = imeOptions and EditorInfo.IME_MASK_ACTION
        val customActionId = info.actionId

        when {
            !noEnterAction && customActionId != 0 -> {
                if (!ic.performEditorAction(customActionId)) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
            }
            !noEnterAction &&
                actionId != EditorInfo.IME_ACTION_NONE &&
                actionId != EditorInfo.IME_ACTION_UNSPECIFIED -> {
                if (!ic.performEditorAction(actionId)) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
            }
            noEnterAction || isMultiLine -> {
                ic.commitText("\n", 1)
            }
            else -> {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        editorInfoState.value = attribute
        updateEnterActionFromEditor(attribute)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        editorInfoState.value = info
        updateEnterActionFromEditor(info)
        extractedBeforeCursorState.value = currentInputConnection?.getTextBeforeCursor(300, 0)?.toString().orEmpty()
        SmartKeyChatReaderService.refreshSnapshot()
        StickerRepository.reload(this)
        IosEmojiFontManager.ensureLoaded(this)
        IosTypographyFontManager.ensureLoaded(this)
        syncClipboardAndMaybeNudge()
    }

    private var lastExtractedAt = 0L
    private var lastLocalCommitAt = 0L

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        val now = android.os.SystemClock.uptimeMillis()
        // Skip blocking Binder IPC right after our own optimistic commit/backspace during fast typing
        if (now - lastLocalCommitAt < 180L) return
        if (now - lastExtractedAt < 90L && oldSelStart == newSelStart && oldSelEnd == newSelEnd) return
        lastExtractedAt = now
        val latest = currentInputConnection?.getTextBeforeCursor(80, 0)?.toString().orEmpty()
        if (latest != extractedBeforeCursorState.value) {
            extractedBeforeCursorState.value = latest
        }
    }

    override fun onCreateInputView(): View {
        if (!lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }

        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@SmartKeyImeService)
            setViewTreeViewModelStoreOwner(this@SmartKeyImeService)
            setViewTreeSavedStateRegistryOwner(this@SmartKeyImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val settings by repository.settingsFlow.collectAsState(initial = KeyboardSettings())
                val scope = rememberCoroutineScope()

                LaunchedEffect(
                    settings.outputFontStyle,
                    settings.saveScreenshotsToClipboard,
                    settings.activeLanguage,
                    settings.oneTimeCopyPastePill
                ) {
                    activeOutputFontStyle = settings.outputFontStyle
                    saveScreenshotsEnabled = settings.saveScreenshotsToClipboard
                    oneTimeCopyPillEnabled = settings.oneTimeCopyPastePill
                    val prevLang = activeVoiceLanguage
                    activeVoiceLanguage = settings.activeLanguage
                    if (userWantsVoiceActive && prevLang != settings.activeLanguage) {
                        ignoringCancelError = true
                        speechRecognizer?.cancel()
                        scheduleContinuousVoiceRestart(160L)
                    }
                }

                val activeEditorInfo by editorInfoState
                // Suggest personal data autofill nudge when focused on Name / Email / Phone / Address / Passport field
                LaunchedEffect(settings.nowNudgeEnabled, settings.personalFullName, settings.personalEmail, settings.personalPhone, settings.personalAddress, settings.personalPassport, activeEditorInfo) {
                    if (activeNudgeState.value !is NowNudgeSuggestion.PasteClip) {
                        val personal = NowNudgeEngine.personalNudgeForField(activeEditorInfo, settings)
                        if (personal != null) {
                            activeNudgeState.value = personal
                            secondaryNudgeState.value = null
                        }
                    }
                }

                var activePanel by remember { mutableStateOf(KeyboardPanel.ALPHA) }
                var shiftState by remember { mutableStateOf(ShiftState.ON) }
                var arabicShift by remember { mutableStateOf(false) }
                var emojiCategory by remember { mutableStateOf(EmojiCategory.SMILEYS) }
                var emojiSearch by remember { mutableStateOf("") }
                val currentBeforeCursor by extractedBeforeCursorState
                val voiceListening by voiceListeningState
                val voicePartialText by voicePartialState
                val voiceError by voiceErrorState
                val voiceRms by voiceRmsState
                var writingAssistState by remember { mutableStateOf<AiUiState>(AiUiState.Idle) }
                var suggestedRepliesState by remember { mutableStateOf<SuggestedRepliesUiState>(SuggestedRepliesUiState.Idle) }
                var autoPilotState by remember { mutableStateOf<AutoPilotUiState>(AutoPilotUiState.Idle) }
                var autoPilotJob by remember { mutableStateOf<Job?>(null) }
                var lastAutoPilotSource by remember { mutableStateOf("") }
                var lastAutoPilotIntent by remember { mutableStateOf("") }
                var lastAutoPilotIsCrazy by remember { mutableStateOf(false) }
                var autoPilotVariation by remember { mutableStateOf(0) }
                val needsScreenContext = activePanel == KeyboardPanel.WRITING_ASSIST ||
                    activePanel == KeyboardPanel.TRANSLATE ||
                    activePanel == KeyboardPanel.AUTO_PILOT ||
                    autoPilotState !is AutoPilotUiState.Idle
                val detectedChatMessages = if (needsScreenContext) {
                    SmartKeyChatReaderService.messages.collectAsState().value
                } else emptyList()
                val detectedAppLabel = if (needsScreenContext) {
                    SmartKeyChatReaderService.activeAppLabel.collectAsState().value
                } else ""
                val detectedChatTitle = if (needsScreenContext) {
                    SmartKeyChatReaderService.chatTitle.collectAsState().value
                } else ""
                val detectedScreenSummary = if (needsScreenContext) {
                    SmartKeyChatReaderService.screenSummary.collectAsState().value
                } else ""
                val detectedScreenSnippets = if (needsScreenContext) {
                    SmartKeyChatReaderService.screenSnippets.collectAsState().value
                } else emptyList()
                val chatReaderConnected = if (needsScreenContext) {
                    SmartKeyChatReaderService.isConnected.collectAsState().value
                } else false
                val customStickers = if (activePanel == KeyboardPanel.EMOJI) {
                    StickerRepository.stickers.collectAsState().value
                } else emptyList()
                var assistReplaceMode by remember { mutableStateOf(AssistReplaceMode.NONE) }
                var translationState by remember { mutableStateOf<AiUiState>(AiUiState.Idle) }
                var handwritingState by remember { mutableStateOf<AiUiState>(AiUiState.Idle) }

                val isUrlField = remember(activeEditorInfo) {
                    activeEditorInfo?.let { PredictionEngine.isUrlInput(it.inputType, it.imeOptions) } ?: false
                }
                val isEmailField = remember(activeEditorInfo) {
                    activeEditorInfo?.let { PredictionEngine.isEmailInput(it.inputType) } ?: false
                }
                val currentWord = remember(currentBeforeCursor) {
                    PredictionEngine.extractLastWord(currentBeforeCursor)
                }
                val predictions = remember(
                    currentWord,
                    settings.activeLanguage,
                    settings.predictiveText,
                    settings.textShortcuts,
                    isUrlField,
                    isEmailField
                ) {
                    PredictionEngine.suggestions(
                        currentWord = currentWord,
                        previousWord = "",
                        language = settings.activeLanguage,
                        shortcuts = settings.textShortcuts,
                        predictiveEnabled = settings.predictiveText,
                        isUrlField = isUrlField,
                        isEmailField = isEmailField
                    )
                }
                val emojiHints = remember(currentWord, settings.suggestEmojis) {
                    if (settings.suggestEmojis) EmojiRepository.suggestForWord(currentWord) else emptyList()
                }

                fun refreshExtractedText() {
                    extractedBeforeCursorState.value =
                        currentInputConnection?.getTextBeforeCursor(80, 0)?.toString().orEmpty()
                }

                fun appendLocalBeforeCursor(out: String) {
                    lastLocalCommitAt = android.os.SystemClock.uptimeMillis()
                    val next = extractedBeforeCursorState.value + out
                    extractedBeforeCursorState.value = if (next.length > 80) next.takeLast(80) else next
                }

                fun commitInput(text: String) {
                    // Pressing ANY key immediately dismisses the one-time paste/nudge pill and returns to default
                    if (activeNudgeState.value != null || secondaryNudgeState.value != null) {
                        clearNudges()
                    }
                    val ic = currentInputConnection ?: return
                    if (text == "\n") {
                        handleEnterKey()
                        lastLocalCommitAt = android.os.SystemClock.uptimeMillis()
                        extractedBeforeCursorState.value = ""
                        return
                    }

                    if (text == " " && settings.autoPunctuate) {
                        val now = System.currentTimeMillis()
                        val prev = extractedBeforeCursorState.value
                        val canDoubleSpacePeriod = now - lastSpaceTap < 450L &&
                            prev.length >= 2 &&
                            prev[prev.lastIndex] == ' ' &&
                            !prev[prev.lastIndex - 1].isWhitespace() &&
                            prev[prev.lastIndex - 1] != '.'
                        if (canDoubleSpacePeriod) {
                            ic.deleteSurroundingText(1, 0)
                            ic.commitText(". ", 1)
                            lastSpaceTap = 0L
                            lastLocalCommitAt = android.os.SystemClock.uptimeMillis()
                            extractedBeforeCursorState.value = prev.dropLast(1) + ". "
                            return
                        }
                        lastSpaceTap = now
                    } else {
                        lastSpaceTap = 0L
                    }

                    val rawOut = if (settings.activeLanguage == KeyboardLanguage.ENGLISH_UK &&
                        activePanel == KeyboardPanel.ALPHA &&
                        text.length == 1 && text[0].isLetter()
                    ) {
                        if (shiftState == ShiftState.OFF) text.lowercase() else text.uppercase()
                    } else {
                        text
                    }

                    val out = if (rawOut != "\n" && rawOut.length == 1 &&
                        (rawOut[0].isLetterOrDigit() || rawOut == " ")
                    ) {
                        KeyboardFontEngine.transformTypedChar(rawOut, settings.outputFontStyle)
                    } else {
                        rawOut
                    }

                    ic.commitText(out, 1)
                    if (shiftState == ShiftState.ON && rawOut.any { it.isLetter() }) {
                        shiftState = ShiftState.OFF
                    }
                    appendLocalBeforeCursor(out)
                }

                val navBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                // Guarantee a Samsung-style solid black bottom chin (min 48.dp) so Android's
                // system keyboard-switcher / hide / gesture bar NEVER overlaps the Spacebar or !#1 row.
                val safeChinHeight = maxOf(navBottomDp, 48.dp)
                val chinColor = Color.Black

                SmartKeyTheme {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(chinColor)
                    ) {
                        SmartKeyKeyboardView(
                        settings = settings,
                        activePanel = activePanel,
                        shiftState = shiftState,
                        arabicShift = arabicShift,
                        emojiCategory = emojiCategory,
                        emojiSearchQuery = emojiSearch,
                        wordPredictions = predictions,
                        emojiSuggestions = emojiHints,
                        composerText = currentBeforeCursor,
                        writingAssistState = writingAssistState,
                        translationState = translationState,
                        handwritingState = handwritingState,
                        voiceListening = voiceListening,
                        voicePartialText = voicePartialText,
                        voiceError = voiceError,
                        voiceRms = voiceRms,
                        enterAction = enterActionState.value,
                        enterActionLabel = enterActionLabelState.value,
                        onEnterAction = {
                            clearNudges()
                            handleEnterKey()
                            refreshExtractedText()
                        },
                        activeNudge = activeNudgeState.value,
                        secondaryNudge = secondaryNudgeState.value,
                        onNudgeClick = { nudge ->
                            clearNudges()
                            when (nudge) {
                                is NowNudgeSuggestion.PasteClip -> {
                                    val path = nudge.entry.imagePath
                                    if (!path.isNullOrBlank() && File(path).exists()) {
                                        val contentUri = ClipboardSyncManager.getContentUriForImage(this@SmartKeyImeService, path)
                                        val ic = currentInputConnection
                                        val info = currentInputEditorInfo
                                        if (contentUri != null && ic != null && info != null) {
                                            val inputContentInfo = InputContentInfoCompat(
                                                contentUri,
                                                ClipDescription("SmartKey Screenshot", arrayOf("image/jpeg")),
                                                null
                                            )
                                            val committed = InputConnectionCompat.commitContent(
                                                ic,
                                                info,
                                                inputContentInfo,
                                                InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                                                null
                                            )
                                            if (!committed) {
                                                ClipboardSyncManager.copyImageToSystemClipboard(this@SmartKeyImeService, path)
                                                Toast.makeText(this@SmartKeyImeService, "تم نسخ الصورة، اضغط لصق", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    } else {
                                        currentInputConnection?.commitText(nudge.entry.text, 1)
                                        refreshExtractedText()
                                    }
                                }
                                is NowNudgeSuggestion.FillPersonal -> {
                                    currentInputConnection?.commitText(nudge.value, 1)
                                    refreshExtractedText()
                                }
                                is NowNudgeSuggestion.OpenMaps,
                                is NowNudgeSuggestion.AddCalendarEvent,
                                is NowNudgeSuggestion.OpenUrl -> {
                                    NowNudgeEngine.executeAction(this@SmartKeyImeService, nudge)
                                }
                            }
                        },
                        onDismissNudge = { clearNudges() },
                        allowPopups = true,
                        inSystemIme = true,
                        onKeyCommit = ::commitInput,
                        onCommitSwipeWord = { word ->
                            clearNudges()
                            val ic = currentInputConnection ?: return@SmartKeyKeyboardView
                            val prev = ic.getTextBeforeCursor(1, 0)?.toString().orEmpty()
                            val needLeadingSpace = prev.isNotEmpty() && !prev.last().isWhitespace()
                            val styled = KeyboardFontEngine.transform(word, settings.outputFontStyle)
                            val trailing = if (settings.autoSpacing) " " else ""
                            ic.commitText((if (needLeadingSpace) " " else "") + styled + trailing, 1)
                            refreshExtractedText()
                        },
                        onBackspace = {
                            if (activeNudgeState.value != null || secondaryNudgeState.value != null) {
                                clearNudges()
                            }
                            val ic = currentInputConnection
                            val selected = ic?.getSelectedText(0)
                            if (!selected.isNullOrEmpty()) {
                                ic.commitText("", 1)
                                lastLocalCommitAt = android.os.SystemClock.uptimeMillis()
                                refreshExtractedText()
                            } else if (ic != null) {
                                val before = ic.getTextBeforeCursor(16, 0)?.toString().orEmpty()
                                if (before.isNotEmpty()) {
                                    val iterator = BreakIterator.getCharacterInstance().apply { setText(before) }
                                    val prevBoundary = iterator.preceding(before.length)
                                    val deleteCount = if (prevBoundary != BreakIterator.DONE) {
                                        (before.length - prevBoundary).coerceAtLeast(1)
                                    } else {
                                        1
                                    }
                                    ic.deleteSurroundingText(deleteCount, 0)
                                    lastLocalCommitAt = android.os.SystemClock.uptimeMillis()
                                    val local = extractedBeforeCursorState.value
                                    extractedBeforeCursorState.value = if (local.length >= deleteCount) {
                                        local.dropLast(deleteCount)
                                    } else {
                                        ""
                                    }
                                } else {
                                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
                                    lastLocalCommitAt = android.os.SystemClock.uptimeMillis()
                                    extractedBeforeCursorState.value = ""
                                }
                            }
                        },
                        onDeleteWord = {
                            clearNudges()
                            val ic = currentInputConnection
                            if (ic != null) {
                                val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
                                if (before.isNotEmpty()) {
                                    val trimmed = before.trimEnd()
                                    val lastSpace = trimmed.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
                                    val deleteFrom = if (lastSpace >= 0) lastSpace + 1 else 0
                                    val deleteCount = (before.length - deleteFrom).coerceAtLeast(1)
                                    ic.deleteSurroundingText(deleteCount, 0)
                                    refreshExtractedText()
                                }
                            }
                        },
                        onToggleShift = {
                            clearNudges()
                            if (settings.activeLanguage == KeyboardLanguage.ARABIC) {
                                arabicShift = !arabicShift
                            } else {
                                shiftState = when (shiftState) {
                                    ShiftState.OFF -> ShiftState.ON
                                    ShiftState.ON -> ShiftState.CAPS_LOCK
                                    ShiftState.CAPS_LOCK -> ShiftState.OFF
                                }
                            }
                        },
                        onSwitchLanguage = {
                            clearNudges()
                            scope.launch {
                                repository.updateSettings { s ->
                                    val next = if (s.activeLanguage == KeyboardLanguage.ENGLISH_UK && s.arabicEnabled) {
                                        KeyboardLanguage.ARABIC
                                    } else {
                                        KeyboardLanguage.ENGLISH_UK
                                    }
                                    s.copy(activeLanguage = next)
                                }
                            }
                        },
                        onMoveCursor = { delta ->
                            clearNudges()
                            val code = if (delta > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
                            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
                            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
                        },
                        onPanelChange = { panel ->
                            clearNudges()
                            refreshExtractedText()
                            if (panel == KeyboardPanel.WRITING_ASSIST ||
                                panel == KeyboardPanel.TRANSLATE ||
                                panel == KeyboardPanel.AUTO_PILOT
                            ) {
                                SmartKeyChatReaderService.refreshSnapshot()
                            }
                            if (panel == KeyboardPanel.CLIPBOARD) {
                                scope.launch {
                                    ClipboardSyncManager.syncFromSystemClipboard(
                                        context = this@SmartKeyImeService,
                                        repository = repository,
                                        saveImages = settings.saveScreenshotsToClipboard
                                    )
                                }
                            }
                            if (panel == KeyboardPanel.EMOJI) {
                                StickerRepository.reload(this@SmartKeyImeService)
                            }
                            activePanel = if (activePanel == panel && panel != KeyboardPanel.ALPHA) {
                                KeyboardPanel.ALPHA
                            } else panel
                        },
                        onEmojiCategoryChange = { cat ->
                            if (cat == EmojiCategory.MY_STICKERS) {
                                StickerRepository.reload(this@SmartKeyImeService)
                            }
                            emojiCategory = cat
                        },
                        onEmojiSearchChange = { emojiSearch = it },
                        onEmojiSelected = { emoji ->
                            clearNudges()
                            commitInput(emoji)
                            scope.launch {
                                repository.updateSettings { s ->
                                    s.copy(recentEmojis = (listOf(emoji) + s.recentEmojis.filter { it != emoji }).take(32))
                                }
                            }
                        },
                        customStickers = customStickers,
                        onStickerClick = { sticker ->
                            clearNudges()
                            val contentUri = StickerRepository.getContentUriForSticker(this@SmartKeyImeService, sticker.filePath)
                            val ic = currentInputConnection
                            val info = currentInputEditorInfo
                            if (contentUri != null && ic != null && info != null) {
                                val mimes = EditorInfoCompat.getContentMimeTypes(info)
                                val supportsPng = mimes.any {
                                    ClipDescription.compareMimeTypes(it, "image/png") ||
                                        ClipDescription.compareMimeTypes(it, "image/*")
                                }
                                if (supportsPng) {
                                    val inputContentInfo = InputContentInfoCompat(
                                        contentUri,
                                        ClipDescription("SmartKey Sticker", arrayOf("image/png")),
                                        null
                                    )
                                    val committed = InputConnectionCompat.commitContent(
                                        ic,
                                        info,
                                        inputContentInfo,
                                        InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                                        null
                                    )
                                    if (committed) {
                                        return@SmartKeyKeyboardView
                                    }
                                }
                                StickerRepository.copyStickerToSystemClipboard(this@SmartKeyImeService, sticker.filePath)
                                Toast.makeText(
                                    this@SmartKeyImeService,
                                    "تم نسخ الملصق، اضغط لصق في المحادثة",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onAddStickerClick = {
                            val intent = Intent(this@SmartKeyImeService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                putExtra("open_sticker_maker", true)
                            }
                            startActivity(intent)
                        },
                        onDeleteSticker = { sticker ->
                            StickerRepository.deleteSticker(this@SmartKeyImeService, sticker)
                            Toast.makeText(this@SmartKeyImeService, "تم حذف الملصق", Toast.LENGTH_SHORT).show()
                        },
                        onPredictionAccepted = { word ->
                            clearNudges()
                            val ic = currentInputConnection ?: return@SmartKeyKeyboardView
                            val smart = PredictionEngine.resolveSmartSuggestion(
                                label = word,
                                currentToken = currentWord,
                                isUrlField = isUrlField,
                                isEmailField = isEmailField
                            )
                            if (smart != null) {
                                if (smart.replaceChars > 0) {
                                    ic.deleteSurroundingText(smart.replaceChars, 0)
                                }
                                ic.commitText(smart.insertText + if (smart.addTrailingSpace) " " else "", 1)
                            } else {
                                if (currentWord.isNotEmpty()) {
                                    ic.deleteSurroundingText(currentWord.length, 0)
                                }
                                ic.commitText(word + if (settings.autoSpacing) " " else "", 1)
                            }
                            refreshExtractedText()
                        },
                        onRunWritingAssist = { style ->
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            SmartKeyChatReaderService.refreshSnapshot()
                            refreshExtractedText()
                            val ic = currentInputConnection
                            val selected = ic?.getSelectedText(0)?.toString().orEmpty().trim()
                            val fullEditor = readFullEditorText(ic).trim()
                            val screenMsgs = SmartKeyChatReaderService.messages.value
                            val appName = SmartKeyChatReaderService.activeAppLabel.value
                            val titleName = SmartKeyChatReaderService.chatTitle.value
                            val summary = SmartKeyChatReaderService.screenSummary.value
                            val snippets = SmartKeyChatReaderService.screenSnippets.value
                            val draftHint = SmartKeyChatReaderService.editorDraftHint.value
                            val screenDigest = buildScreenContextDigest(
                                screenMsgs = screenMsgs,
                                appLabel = appName,
                                chatTitle = titleName,
                                screenSummary = summary,
                                snippets = snippets,
                                userDraft = fullEditor.ifBlank { draftHint }
                            )
                            val latestClip = settings.clipboardItems.firstOrNull {
                                it.imagePath == null && it.text.isNotBlank()
                            }?.text.orEmpty().trim()

                            val target = when {
                                selected.isNotBlank() -> {
                                    assistReplaceMode = AssistReplaceMode.SELECTION
                                    selected
                                }
                                fullEditor.isNotBlank() -> {
                                    assistReplaceMode = AssistReplaceMode.FULL_EDITOR
                                    fullEditor
                                }
                                screenDigest.isNotBlank() -> {
                                    assistReplaceMode = AssistReplaceMode.NONE
                                    screenDigest
                                }
                                latestClip.isNotBlank() -> {
                                    assistReplaceMode = AssistReplaceMode.NONE
                                    latestClip
                                }
                                else -> ""
                            }
                            if (target.isBlank()) {
                                writingAssistState = AiUiState.Error("اكتب نصاً أو افتح محادثة/صفحة ليقرأها الذكاء الاصطناعي.")
                                return@SmartKeyKeyboardView
                            }
                            scope.launch {
                                aiAssistant.streamWritingAssist(
                                    text = target,
                                    style = style,
                                    persona = settings.aiAssistantPersona,
                                    screenContext = screenDigest
                                ).collect {
                                    writingAssistState = it
                                }
                            }
                        },
                        onRunWritingAssistWithPrompt = { prompt, style ->
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            val target = prompt.ifBlank { return@SmartKeyKeyboardView }
                            SmartKeyChatReaderService.refreshSnapshot()
                            val ic = currentInputConnection
                            val fullEditor = readFullEditorText(ic).trim()
                            val screenDigest = buildScreenContextDigest(
                                screenMsgs = SmartKeyChatReaderService.messages.value,
                                appLabel = SmartKeyChatReaderService.activeAppLabel.value,
                                chatTitle = SmartKeyChatReaderService.chatTitle.value,
                                screenSummary = SmartKeyChatReaderService.screenSummary.value,
                                snippets = SmartKeyChatReaderService.screenSnippets.value,
                                userDraft = fullEditor.ifBlank { SmartKeyChatReaderService.editorDraftHint.value }
                            )
                            assistReplaceMode = AssistReplaceMode.NONE
                            scope.launch {
                                aiAssistant.streamWritingAssist(
                                    text = target,
                                    style = style,
                                    persona = settings.aiAssistantPersona,
                                    screenContext = screenDigest
                                ).collect {
                                    writingAssistState = it
                                }
                            }
                        },
                        suggestedRepliesState = suggestedRepliesState,
                        onRunSuggestedReplies = { incoming ->
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            SmartKeyChatReaderService.refreshSnapshot()
                            val fullEditor = readFullEditorText(currentInputConnection).trim()
                            val screenDigest = buildScreenContextDigest(
                                screenMsgs = SmartKeyChatReaderService.messages.value,
                                appLabel = SmartKeyChatReaderService.activeAppLabel.value,
                                chatTitle = SmartKeyChatReaderService.chatTitle.value,
                                screenSummary = SmartKeyChatReaderService.screenSummary.value,
                                snippets = SmartKeyChatReaderService.screenSnippets.value,
                                userDraft = fullEditor.ifBlank { SmartKeyChatReaderService.editorDraftHint.value }
                            )
                            val appName = SmartKeyChatReaderService.activeAppLabel.value
                            val titleName = SmartKeyChatReaderService.chatTitle.value
                            scope.launch {
                                suggestedRepliesState = SuggestedRepliesUiState.Loading
                                suggestedRepliesState = aiAssistant.generateSuggestedReplies(
                                    incomingMessage = incoming,
                                    persona = settings.aiAssistantPersona,
                                    screenContext = screenDigest,
                                    appLabel = appName,
                                    chatTitle = titleName
                                )
                            }
                        },
                        onResetWritingAssist = {
                            writingAssistState = AiUiState.Idle
                            suggestedRepliesState = SuggestedRepliesUiState.Idle
                        },
                        onApplyAiText = { newText ->
                            val ic = currentInputConnection ?: return@SmartKeyKeyboardView
                            val hasSelected = !ic.getSelectedText(0).isNullOrEmpty()
                            when {
                                assistReplaceMode == AssistReplaceMode.SELECTION && hasSelected -> {
                                    ic.commitText(newText, 1)
                                }
                                assistReplaceMode == AssistReplaceMode.FULL_EDITOR -> {
                                    val beforeLen = ic.getTextBeforeCursor(1500, 0)?.length ?: 0
                                    val afterLen = ic.getTextAfterCursor(1500, 0)?.length ?: 0
                                    if (beforeLen > 0 || afterLen > 0) {
                                        ic.deleteSurroundingText(beforeLen, afterLen)
                                    }
                                    ic.commitText(newText, 1)
                                }
                                else -> {
                                    ic.commitText(newText, 1)
                                }
                            }
                            writingAssistState = AiUiState.Idle
                            assistReplaceMode = AssistReplaceMode.NONE
                            activePanel = KeyboardPanel.ALPHA
                            refreshExtractedText()
                        },
                        onUpdateTranslationLangs = { src, dst ->
                            scope.launch {
                                repository.updateSettings { it.copy(translationSourceLang = src, translationTargetLang = dst) }
                            }
                        },
                        onRunTranslation = { txt, src, dst ->
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            scope.launch {
                                aiAssistant.streamTranslation(txt, src, dst).collect {
                                    translationState = it
                                }
                            }
                        },
                        onSaveClip = { txt ->
                            scope.launch {
                                repository.updateSettings { s ->
                                    if (s.clipboardItems.any { it.isPinned && it.imagePath == null && it.text == txt }) {
                                        return@updateSettings s
                                    }
                                    val pinned = s.clipboardItems.filter { it.isPinned }
                                    val unpinned = s.clipboardItems.filterNot { it.isPinned || (it.imagePath == null && it.text == txt) }
                                    s.copy(clipboardItems = (pinned + listOf(ClipboardEntry(UUID.randomUUID().toString(), txt)) + unpinned).take(40))
                                }
                            }
                        },
                        onInsertClipImage = { imagePath ->
                            val contentUri = ClipboardSyncManager.getContentUriForImage(this@SmartKeyImeService, imagePath)
                            val ic = currentInputConnection
                            val info = currentInputEditorInfo
                            if (contentUri != null && ic != null && info != null) {
                                val mimes = EditorInfoCompat.getContentMimeTypes(info)
                                val supportsImage = mimes.any {
                                    ClipDescription.compareMimeTypes(it, "image/jpeg") ||
                                        ClipDescription.compareMimeTypes(it, "image/*")
                                }
                                if (supportsImage) {
                                    val inputContentInfo = InputContentInfoCompat(
                                        contentUri,
                                        ClipDescription("SmartKey Screenshot", arrayOf("image/jpeg")),
                                        null
                                    )
                                    val committed = InputConnectionCompat.commitContent(
                                        ic,
                                        info,
                                        inputContentInfo,
                                        InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                                        null
                                    )
                                    if (committed) {
                                        activePanel = KeyboardPanel.ALPHA
                                        return@SmartKeyKeyboardView
                                    }
                                }
                                ClipboardSyncManager.copyImageToSystemClipboard(this@SmartKeyImeService, imagePath)
                                Toast.makeText(
                                    this@SmartKeyImeService,
                                    "تم نسخ لقطة الشاشة، اضغط لصق في الحقل",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onImportScreenshots = {
                            val intent = Intent(this@SmartKeyImeService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                putExtra("open_screenshots_picker", true)
                            }
                            startActivity(intent)
                        },
                        onToggleClipPin = { id ->
                            scope.launch {
                                repository.updateSettings { s ->
                                    s.copy(
                                        clipboardItems = s.clipboardItems.map {
                                            if (it.id == id) it.copy(isPinned = !it.isPinned) else it
                                        }.sortedByDescending { it.isPinned }
                                    )
                                }
                            }
                        },
                        onDeleteClip = { id ->
                            scope.launch {
                                val path = settings.clipboardItems.firstOrNull { it.id == id }?.imagePath
                                repository.updateSettings { s ->
                                    s.copy(clipboardItems = s.clipboardItems.filterNot { it.id == id })
                                }
                                if (!path.isNullOrBlank()) {
                                    runCatching { File(path).delete() }
                                }
                                ClipboardSyncManager.clearLastSyncSignature(this@SmartKeyImeService)
                            }
                        },
                        onClearUnpinnedClips = {
                            scope.launch {
                                val paths = settings.clipboardItems.filterNot { it.isPinned }.mapNotNull { it.imagePath }
                                repository.updateSettings { s ->
                                    s.copy(clipboardItems = s.clipboardItems.filter { it.isPinned })
                                }
                                paths.forEach { p -> runCatching { File(p).delete() } }
                                ClipboardSyncManager.clearLastSyncSignature(this@SmartKeyImeService)
                            }
                        },
                        onRecognizeHandwriting = { bmp ->
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            scope.launch {
                                handwritingState = AiUiState.Loading
                                handwritingState = aiAssistant.recognizeHandwriting(bmp, settings.handwritingLanguage)
                            }
                        },
                        onToggleToolbarAction = { action ->
                            scope.launch {
                                repository.updateSettings { s ->
                                    val list = s.toolbarItems.toMutableList()
                                    if (action in list) { if (list.size > 1) list.remove(action) }
                                    else if (list.size < 6) list.add(action)
                                    s.copy(toolbarItems = list)
                                }
                            }
                        },
                        onSelectKeycapFont = { font ->
                            scope.launch {
                                repository.updateSettings { it.copy(keycapFont = font) }
                            }
                        },
                        onSelectOutputFont = { style ->
                            activeOutputFontStyle = style
                            scope.launch {
                                repository.updateSettings { it.copy(outputFontStyle = style) }
                            }
                        },
                        onResizeKeyboard = { heightScale, widthScale, bottomOffsetDp ->
                            scope.launch {
                                repository.updateSettings {
                                    it.copy(
                                        heightScale = heightScale.coerceIn(0.75f, 1.35f),
                                        widthScale = widthScale.coerceIn(0.75f, 1.0f),
                                        bottomOffsetDp = bottomOffsetDp.coerceIn(0f, 48f)
                                    )
                                }
                            }
                        },
                        onResetKeyboardSize = {
                            scope.launch {
                                repository.updateSettings {
                                    it.copy(heightScale = 1.0f, widthScale = 1.0f, bottomOffsetDp = 0f)
                                }
                            }
                        },
                        onSelectAll = {
                            currentInputConnection?.performContextMenuAction(android.R.id.selectAll)
                        },
                        onJumpStart = {
                            currentInputConnection?.setSelection(0, 0)
                            refreshExtractedText()
                        },
                        onJumpEnd = {
                            val ic = currentInputConnection
                            if (ic != null) {
                                val len = (ic.getTextBeforeCursor(500, 0)?.length ?: 0) +
                                    (ic.getTextAfterCursor(500, 0)?.length ?: 0)
                                ic.setSelection(len, len)
                                refreshExtractedText()
                            }
                        },
                        onCycleMode = {
                            scope.launch {
                                val next = when (settings.keyboardMode) {
                                    KeyboardMode.STANDARD -> KeyboardMode.SPLIT
                                    KeyboardMode.SPLIT -> KeyboardMode.ONE_HANDED
                                    KeyboardMode.ONE_HANDED -> KeyboardMode.FLOATING
                                    KeyboardMode.FLOATING -> KeyboardMode.STANDARD
                                }
                                repository.updateSettings { it.copy(keyboardMode = next) }
                            }
                        },
                        onToggleOneHandedSide = {
                            scope.launch {
                                repository.updateSettings { s ->
                                    s.copy(
                                        keyboardMode = KeyboardMode.ONE_HANDED,
                                        oneHandedSide = if (s.oneHandedSide == OneHandedSide.RIGHT) OneHandedSide.LEFT else OneHandedSide.RIGHT
                                    )
                                }
                            }
                        },
                        onExitOneHanded = {
                            scope.launch {
                                repository.updateSettings { it.copy(keyboardMode = KeyboardMode.STANDARD) }
                            }
                        },
                        onOpenSettings = {
                            val intent = Intent(this@SmartKeyImeService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                putExtra("open_settings", true)
                            }
                            startActivity(intent)
                        },
                        onOpenThemes = {
                            val intent = Intent(this@SmartKeyImeService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                putExtra("open_themes", true)
                            }
                            startActivity(intent)
                        },
                        onOpenCreativeStudio = {
                            val intent = Intent(this@SmartKeyImeService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                putExtra("open_creative", true)
                            }
                            startActivity(intent)
                        },
                        onVoiceInputClick = {
                            if (voiceError == "NO_MIC_PERM") {
                                openMicPermissionFlow()
                            } else {
                                toggleImeDictation(settings.activeLanguage)
                            }
                        },
                        onSwitchVoiceLanguage = {
                            val nextLang = if (settings.activeLanguage == KeyboardLanguage.ARABIC && settings.englishEnabled) {
                                KeyboardLanguage.ENGLISH_UK
                            } else if (settings.arabicEnabled) {
                                KeyboardLanguage.ARABIC
                            } else {
                                settings.activeLanguage
                            }
                            scope.launch {
                                repository.updateSettings { it.copy(activeLanguage = nextLang) }
                            }
                        },
                        autoPilotState = autoPilotState,
                        detectedChatMessages = detectedChatMessages,
                        detectedAppLabel = detectedAppLabel,
                        detectedChatTitle = detectedChatTitle,
                        detectedScreenSummary = detectedScreenSummary,
                        detectedScreenSnippets = detectedScreenSnippets,
                        chatReaderConnected = chatReaderConnected,
                        onRefreshChatMessages = { SmartKeyChatReaderService.refreshSnapshot() },
                        onEnableChatReader = { SmartKeyChatReaderService.openAccessibilitySettings(this@SmartKeyImeService) },
                        onToggleAutoPilotAutoSend = {
                            scope.launch {
                                repository.updateSettings { it.copy(autoPilotAutoSend = !it.autoPilotAutoSend) }
                            }
                        },
                        onAutoPilotClick = {
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            SmartKeyChatReaderService.refreshSnapshot()
                            val ic = currentInputConnection
                            val selected = ic?.getSelectedText(0)?.toString().orEmpty().trim()
                            val fullEditor = readFullEditorText(ic).trim()
                            val screenMsgs = SmartKeyChatReaderService.messages.value
                            val appName = SmartKeyChatReaderService.activeAppLabel.value
                            val titleName = SmartKeyChatReaderService.chatTitle.value
                            val summary = SmartKeyChatReaderService.screenSummary.value
                            val snippets = SmartKeyChatReaderService.screenSnippets.value
                            val draftHint = SmartKeyChatReaderService.editorDraftHint.value
                            val latestIncoming = screenMsgs.lastOrNull { !it.isOutgoing }?.text
                                ?: screenMsgs.lastOrNull()?.text.orEmpty()
                            val latestSnippet = snippets.firstOrNull { it.length >= 6 }.orEmpty()
                            val latestClip = settings.clipboardItems.firstOrNull { it.imagePath == null && it.text.isNotBlank() }?.text.orEmpty().trim()
                            val targetMsg = when {
                                latestIncoming.isNotBlank() -> latestIncoming
                                selected.isNotBlank() -> selected
                                fullEditor.isNotBlank() -> fullEditor
                                latestSnippet.isNotBlank() -> latestSnippet
                                summary.isNotBlank() -> summary.take(400)
                                latestClip.isNotBlank() -> latestClip
                                else -> "مرحباً! شو الأخبار؟"
                            }
                            val threadContext = screenMsgs.takeLast(12).map { m ->
                                (if (m.isOutgoing) "Me: " else "Them: ") + m.text
                            }
                            val isCrazy = settings.crazyAutoPilotActive
                            val vibe = if (isCrazy) {
                                AutoPilotVibe.fromStored(settings.crazyAutoPilotVibe, isCrazy = true)
                            } else {
                                AutoPilotVibe.fromStored(settings.autoPilotVibe, isCrazy = false)
                            }
                            val dialect = AutoPilotDialect.fromStored(settings.autoPilotDialect)
                            lastAutoPilotSource = targetMsg
                            lastAutoPilotIntent = ""
                            lastAutoPilotIsCrazy = isCrazy
                            autoPilotVariation = 0
                            autoPilotJob?.cancel()
                            autoPilotJob = scope.launch {
                                aiAssistant.streamAutoPilotReply(
                                    incomingMessage = targetMsg,
                                    persona = settings.aiAssistantPersona,
                                    isCrazy = isCrazy,
                                    vibe = vibe,
                                    dialect = dialect,
                                    chaosLevel = settings.autoPilotChaosLevel,
                                    conversationContext = threadContext,
                                    appLabel = appName,
                                    chatTitle = titleName,
                                    screenSummary = summary,
                                    userDraft = fullEditor.ifBlank { draftHint }
                                ).collect { st ->
                                    if (st is AutoPilotUiState.DraftReady && (settings.autoPilotAutoSend || !settings.autoPilotReviewBeforeInsert)) {
                                        val styled = KeyboardFontEngine.transform(st.text, activeOutputFontStyle)
                                        commitInput(styled + if (settings.autoSpacing && !settings.autoPilotAutoSend) " " else "")
                                        if (settings.autoPilotAutoSend) {
                                            delay(180L)
                                            val clicked = SmartKeyChatReaderService.tryClickSendButton()
                                            if (!clicked) {
                                                currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_SEND)
                                            }
                                            Toast.makeText(this@SmartKeyImeService, "تم الإرسال تلقائياً 🚀", Toast.LENGTH_SHORT).show()
                                        }
                                        autoPilotState = AutoPilotUiState.Idle
                                        repository.updateSettings { cur ->
                                            cur.copy(autoPilotRepliesCount = cur.autoPilotRepliesCount + 1)
                                        }
                                    } else {
                                        autoPilotState = st
                                        if (st is AutoPilotUiState.DraftReady) {
                                            if (st.isCrazy && settings.vibrationFeedback) {
                                                com.example.ui.keyboard.triggerKeyHaptic(this@SmartKeyImeService)
                                            }
                                            repository.updateSettings { cur ->
                                                cur.copy(autoPilotRepliesCount = cur.autoPilotRepliesCount + 1)
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        onLaunchAutoPilot = { isCrazy, sourceOverride, quickIntent ->
                            ensureAppCheckConfigured(this@SmartKeyImeService)
                            SmartKeyChatReaderService.refreshSnapshot()
                            val ic = currentInputConnection
                            val selected = ic?.getSelectedText(0)?.toString().orEmpty().trim()
                            val fullEditor = readFullEditorText(ic).trim()
                            val screenMsgs = SmartKeyChatReaderService.messages.value
                            val appName = SmartKeyChatReaderService.activeAppLabel.value
                            val titleName = SmartKeyChatReaderService.chatTitle.value
                            val summary = SmartKeyChatReaderService.screenSummary.value
                            val snippets = SmartKeyChatReaderService.screenSnippets.value
                            val draftHint = SmartKeyChatReaderService.editorDraftHint.value
                            val latestIncoming = screenMsgs.lastOrNull { !it.isOutgoing }?.text
                                ?: screenMsgs.lastOrNull()?.text.orEmpty()
                            val latestSnippet = snippets.firstOrNull { it.length >= 6 }.orEmpty()
                            val latestClip = settings.clipboardItems.firstOrNull { it.imagePath == null && it.text.isNotBlank() }?.text.orEmpty().trim()
                            val targetMsg = sourceOverride.trim().ifBlank {
                                when {
                                    latestIncoming.isNotBlank() -> latestIncoming
                                    selected.isNotBlank() -> selected
                                    fullEditor.isNotBlank() -> fullEditor
                                    latestSnippet.isNotBlank() -> latestSnippet
                                    summary.isNotBlank() -> summary.take(400)
                                    latestClip.isNotBlank() -> latestClip
                                    else -> "مرحباً! شو الأخبار؟"
                                }
                            }
                            val threadContext = screenMsgs.takeLast(12).map { m ->
                                (if (m.isOutgoing) "Me: " else "Them: ") + m.text
                            }
                            val vibe = if (isCrazy) {
                                AutoPilotVibe.fromStored(settings.crazyAutoPilotVibe, isCrazy = true)
                            } else {
                                AutoPilotVibe.fromStored(settings.autoPilotVibe, isCrazy = false)
                            }
                            val dialect = AutoPilotDialect.fromStored(settings.autoPilotDialect)
                            lastAutoPilotSource = targetMsg
                            lastAutoPilotIntent = quickIntent
                            lastAutoPilotIsCrazy = isCrazy
                            autoPilotVariation = 0
                            autoPilotJob?.cancel()
                            autoPilotJob = scope.launch {
                                if (!isCrazy && !settings.autoPilotActive) {
                                    repository.updateSettings { it.copy(autoPilotActive = true) }
                                }
                                aiAssistant.streamAutoPilotReply(
                                    incomingMessage = targetMsg,
                                    persona = settings.aiAssistantPersona,
                                    isCrazy = isCrazy,
                                    vibe = vibe,
                                    dialect = dialect,
                                    chaosLevel = settings.autoPilotChaosLevel,
                                    quickIntent = quickIntent,
                                    conversationContext = threadContext,
                                    appLabel = appName,
                                    chatTitle = titleName,
                                    screenSummary = summary,
                                    userDraft = fullEditor.ifBlank { draftHint }
                                ).collect { st ->
                                    if (st is AutoPilotUiState.DraftReady && (settings.autoPilotAutoSend || !settings.autoPilotReviewBeforeInsert)) {
                                        val styled = KeyboardFontEngine.transform(st.text, activeOutputFontStyle)
                                        commitInput(styled + if (settings.autoSpacing && !settings.autoPilotAutoSend) " " else "")
                                        if (settings.autoPilotAutoSend) {
                                            delay(180L)
                                            val clicked = SmartKeyChatReaderService.tryClickSendButton()
                                            if (!clicked) {
                                                currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_SEND)
                                            }
                                            Toast.makeText(this@SmartKeyImeService, "تم الإرسال تلقائياً 🚀", Toast.LENGTH_SHORT).show()
                                        }
                                        autoPilotState = AutoPilotUiState.Idle
                                        activePanel = KeyboardPanel.ALPHA
                                        repository.updateSettings { cur ->
                                            cur.copy(autoPilotRepliesCount = cur.autoPilotRepliesCount + 1)
                                        }
                                    } else {
                                        autoPilotState = st
                                        if (st is AutoPilotUiState.DraftReady) {
                                            if (st.isCrazy && settings.vibrationFeedback) {
                                                com.example.ui.keyboard.triggerKeyHaptic(this@SmartKeyImeService)
                                            }
                                            repository.updateSettings { cur ->
                                                cur.copy(autoPilotRepliesCount = cur.autoPilotRepliesCount + 1)
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        onInsertAutoPilotDraft = { text ->
                            val styled = KeyboardFontEngine.transform(text, activeOutputFontStyle)
                            commitInput(styled + if (settings.autoSpacing && !settings.autoPilotAutoSend) " " else "")
                            if (settings.autoPilotAutoSend) {
                                scope.launch {
                                    delay(160L)
                                    val clicked = SmartKeyChatReaderService.tryClickSendButton()
                                    if (!clicked) {
                                        currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_SEND)
                                    }
                                }
                            }
                            autoPilotState = AutoPilotUiState.Idle
                            if (activePanel == KeyboardPanel.AUTO_PILOT) {
                                activePanel = KeyboardPanel.ALPHA
                            }
                        },
                        onRerollAutoPilot = {
                            val nextVar = autoPilotVariation + 1
                            autoPilotVariation = nextVar
                            val isCrazy = lastAutoPilotIsCrazy
                            val vibe = if (isCrazy) {
                                AutoPilotVibe.fromStored(settings.crazyAutoPilotVibe, isCrazy = true)
                            } else {
                                AutoPilotVibe.fromStored(settings.autoPilotVibe, isCrazy = false)
                            }
                            val dialect = AutoPilotDialect.fromStored(settings.autoPilotDialect)
                            val threadContext = SmartKeyChatReaderService.messages.value.takeLast(12).map { m ->
                                (if (m.isOutgoing) "Me: " else "Them: ") + m.text
                            }
                            val appName = SmartKeyChatReaderService.activeAppLabel.value
                            val titleName = SmartKeyChatReaderService.chatTitle.value
                            val summary = SmartKeyChatReaderService.screenSummary.value
                            val fullEditor = readFullEditorText(currentInputConnection).trim()
                                .ifBlank { SmartKeyChatReaderService.editorDraftHint.value }
                            autoPilotJob?.cancel()
                            autoPilotJob = scope.launch {
                                aiAssistant.streamAutoPilotReply(
                                    incomingMessage = lastAutoPilotSource.ifBlank { "مرحباً! شو الأخبار؟" },
                                    persona = settings.aiAssistantPersona,
                                    isCrazy = isCrazy,
                                    vibe = vibe,
                                    dialect = dialect,
                                    chaosLevel = settings.autoPilotChaosLevel,
                                    quickIntent = lastAutoPilotIntent,
                                    variationSalt = nextVar,
                                    conversationContext = threadContext,
                                    appLabel = appName,
                                    chatTitle = titleName,
                                    screenSummary = summary,
                                    userDraft = fullEditor
                                ).collect { st ->
                                    if (st is AutoPilotUiState.DraftReady && (settings.autoPilotAutoSend || !settings.autoPilotReviewBeforeInsert)) {
                                        val styled = KeyboardFontEngine.transform(st.text, activeOutputFontStyle)
                                        commitInput(styled + if (settings.autoSpacing && !settings.autoPilotAutoSend) " " else "")
                                        if (settings.autoPilotAutoSend) {
                                            delay(180L)
                                            val clicked = SmartKeyChatReaderService.tryClickSendButton()
                                            if (!clicked) {
                                                currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_SEND)
                                            }
                                        }
                                        autoPilotState = AutoPilotUiState.Idle
                                        activePanel = KeyboardPanel.ALPHA
                                    } else {
                                        autoPilotState = st
                                    }
                                }
                            }
                        },
                        onCancelAutoPilot = {
                            autoPilotJob?.cancel()
                            autoPilotJob = null
                            autoPilotState = AutoPilotUiState.Idle
                        },
                        onSelectAutoPilotVibe = { vibe ->
                            scope.launch {
                                repository.updateSettings { s ->
                                    if (vibe.isCrazy) s.copy(crazyAutoPilotVibe = vibe.name)
                                    else s.copy(autoPilotVibe = vibe.name)
                                }
                            }
                        },
                        onSelectAutoPilotDialect = { dialect ->
                            scope.launch {
                                repository.updateSettings { it.copy(autoPilotDialect = dialect.name) }
                            }
                        },
                        onSelectAutoPilotChaosLevel = { level ->
                            scope.launch {
                                repository.updateSettings { it.copy(autoPilotChaosLevel = level.coerceIn(1, 3)) }
                            }
                        },
                        onToggleAutoPilotReview = {
                            scope.launch {
                                repository.updateSettings { it.copy(autoPilotReviewBeforeInsert = !it.autoPilotReviewBeforeInsert) }
                            }
                        },
                        onSelectCrazyAutoPilot = { enabled ->
                            scope.launch {
                                repository.updateSettings { s ->
                                    s.copy(crazyAutoPilotActive = enabled)
                                }
                            }
                        },
                        onToggleCrazyAutoPilot = {
                            scope.launch {
                                repository.updateSettings { s ->
                                    s.copy(crazyAutoPilotActive = !s.crazyAutoPilotActive)
                                }
                            }
                        },
                        onReorderToolbar = { from, to ->
                            scope.launch {
                                repository.updateSettings { s ->
                                    val list = s.toolbarItems.toMutableList()
                                    if (from in list.indices && to in list.indices) {
                                        val item = list.removeAt(from)
                                        list.add(to, item)
                                    }
                                    s.copy(toolbarItems = list)
                                }
                            }
                        },
                        onSelectAiPersona = { persona ->
                            scope.launch {
                                repository.updateSettings { it.copy(aiAssistantPersona = persona) }
                            }
                        },
                        onHideKeyboard = { requestHideSelf(0) }
                    )
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(safeChinHeight)
                                .background(chinColor)
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        clipboardManager?.removePrimaryClipChangedListener(clipChangeListener)
        mainHandler.removeCallbacksAndMessages(null)
        serviceScope.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
        super.onDestroy()
    }
}
