package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiUiState
import com.example.ai.AutoPilotDialect
import com.example.ai.AutoPilotUiState
import com.example.ai.AutoPilotVibe
import com.example.ai.KeyboardAiAssistant
import com.example.ai.SuggestedRepliesUiState
import com.example.ai.WritingAssistStyle
import com.example.data.ApkExtractResult
import com.example.data.ApkExtractor
import com.example.data.ClipboardEntry
import com.example.data.EmojiCategory
import com.example.data.EmojiRepository
import com.example.data.KeyboardFontEngine
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.KeyboardSettingsRepository
import com.example.data.KeyboardThemeMode
import com.example.data.NowNudgeEngine
import com.example.data.NowNudgeSuggestion
import com.example.data.OneHandedSide
import com.example.data.OutputFontStyle
import com.example.data.PredictionEngine
import com.example.data.SavedSnippet
import com.example.data.SwipeControlMode
import com.example.data.TextShortcut
import com.example.data.ToolbarAction
import com.example.firebase.AppCheckBridgeStatus
import com.example.firebase.applyCustomDebugToken
import com.example.firebase.ensureAppCheckConfigured
import com.example.firebase.getAppCheckBridgeStatus
import com.example.firebase.resetAppCheckBridge
import com.example.firebase.setAppCheckProviderMode
import com.example.ime.SmartKeyChatReaderService
import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.KeyboardKeycapFont
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.BreakIterator
import java.util.UUID

enum class KeyboardPanel {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2,
    EMOJI,
    WRITING_ASSIST,
    TRANSLATE,
    CLIPBOARD,
    HANDWRITING,
    OVERFLOW,
    PASS_SNIPPETS,
    CUSTOMIZE_TOOLBAR,
    TEXT_EDIT,
    NUMBER_PAD,
    FONTS,
    VOICE_DICTATION,
    RESIZE,
    AUTO_PILOT
}

sealed interface ApkExtractUiState {
    data object Idle : ApkExtractUiState
    data object Extracting : ApkExtractUiState
    data class Success(val result: ApkExtractResult) : ApkExtractUiState
    data class Error(val message: String) : ApkExtractUiState
}

sealed interface AiTestUiState {
    data object Idle : AiTestUiState
    data object Testing : AiTestUiState
    data class Success(val message: String) : AiTestUiState
    data class Error(val message: String) : AiTestUiState
}

enum class ShiftState {
    OFF,
    ON,
    CAPS_LOCK
}

sealed interface AppScreen {
    data object Playground : AppScreen
    data object SettingsHome : AppScreen
    data object LanguagesSettings : AppScreen
    data object WritingAssistSettings : AppScreen
    data object CreativeStudio : AppScreen
    data object PredictiveTextSettings : AppScreen
    data object TextShortcutsSettings : AppScreen
    data object MoreTypingSettings : AppScreen
    data object ThemeSettings : AppScreen
    data object ModeSettings : AppScreen
    data object SizeTransparencySettings : AppScreen
    data object LayoutSettings : AppScreen
    data object FontSizeSettings : AppScreen
    data object CustomSymbolsSettings : AppScreen
    data object SwipeFeedbackSettings : AppScreen
    data object VoiceInputSettings : AppScreen
    data object HandwritingSettings : AppScreen
    data object TranslationSettings : AppScreen
    data object ThirdPartyContentSettings : AppScreen
    data object PermissionsSettings : AppScreen
    data object AboutSettings : AppScreen
    data object NowNudgeSettings : AppScreen
    data object SpecialSamsungSettings : AppScreen
    data object SpecialIosThemeSettings : AppScreen
}

class KeyboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KeyboardSettingsRepository.getInstance(application)
    private val aiAssistant = KeyboardAiAssistant()

    val settings: StateFlow<KeyboardSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, KeyboardSettings())

    private val _navigationStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Playground))
    val currentScreen: StateFlow<AppScreen> = _navigationStack
        .combine(MutableStateFlow(Unit)) { stack, _ -> stack.lastOrNull() ?: AppScreen.Playground }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppScreen.Playground)

    private val _activePanel = MutableStateFlow(KeyboardPanel.ALPHA)
    val activePanel: StateFlow<KeyboardPanel> = _activePanel.asStateFlow()

    private val _shiftState = MutableStateFlow(ShiftState.ON)
    val shiftState: StateFlow<ShiftState> = _shiftState.asStateFlow()

    private val _arabicShift = MutableStateFlow(false)
    val arabicShift: StateFlow<Boolean> = _arabicShift.asStateFlow()

    private val _emojiCategory = MutableStateFlow(EmojiCategory.SMILEYS)
    val emojiCategory: StateFlow<EmojiCategory> = _emojiCategory.asStateFlow()

    private val _emojiSearchQuery = MutableStateFlow("")
    val emojiSearchQuery: StateFlow<String> = _emojiSearchQuery.asStateFlow()

    private val _isKeyboardVisible = MutableStateFlow(true)
    val isKeyboardVisible: StateFlow<Boolean> = _isKeyboardVisible.asStateFlow()

    private val _composerValue = MutableStateFlow(
        TextFieldValue(
            text = "مرحباً! Welcome to SmartKey 🫠✨",
            selection = TextRange("مرحباً! Welcome to SmartKey 🫠✨".length)
        )
    )
    val composerValue: StateFlow<TextFieldValue> = _composerValue.asStateFlow()

    private val _writingAssistState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val writingAssistState: StateFlow<AiUiState> = _writingAssistState.asStateFlow()

    private val _suggestedRepliesState = MutableStateFlow<SuggestedRepliesUiState>(SuggestedRepliesUiState.Idle)
    val suggestedRepliesState: StateFlow<SuggestedRepliesUiState> = _suggestedRepliesState.asStateFlow()

    private val _autoPilotState = MutableStateFlow<AutoPilotUiState>(AutoPilotUiState.Idle)
    val autoPilotState: StateFlow<AutoPilotUiState> = _autoPilotState.asStateFlow()

    private var autoPilotJob: Job? = null
    private var lastAutoPilotSource: String = ""
    private var lastAutoPilotIntent: String = ""
    private var lastAutoPilotIsCrazy: Boolean = false
    private var autoPilotVariation: Int = 0

    private val _translationState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val translationState: StateFlow<AiUiState> = _translationState.asStateFlow()

    private val _handwritingState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val handwritingState: StateFlow<AiUiState> = _handwritingState.asStateFlow()

    private val _creativePairsState = MutableStateFlow<List<String>>(emptyList())
    val creativePairsState: StateFlow<List<String>> = _creativePairsState.asStateFlow()

    private val _creativeCaption = MutableStateFlow("")
    val creativeCaption: StateFlow<String> = _creativeCaption.asStateFlow()

    private val _creativeLoading = MutableStateFlow(false)
    val creativeLoading: StateFlow<Boolean> = _creativeLoading.asStateFlow()

    private val _creativeError = MutableStateFlow<String?>(null)
    val creativeError: StateFlow<String?> = _creativeError.asStateFlow()

    private val _voiceListening = MutableStateFlow(false)
    val voiceListening: StateFlow<Boolean> = _voiceListening.asStateFlow()

    private val _voicePartialText = MutableStateFlow("")
    val voicePartialText: StateFlow<String> = _voicePartialText.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    private val _voiceRmsDb = MutableStateFlow(0f)
    val voiceRmsDb: StateFlow<Float> = _voiceRmsDb.asStateFlow()

    private val _apkExtractState = MutableStateFlow<ApkExtractUiState>(ApkExtractUiState.Idle)
    val apkExtractState: StateFlow<ApkExtractUiState> = _apkExtractState.asStateFlow()

    private val _appCheckStatus = MutableStateFlow(getAppCheckBridgeStatus(application))
    val appCheckStatus: StateFlow<AppCheckBridgeStatus> = _appCheckStatus.asStateFlow()

    private val _aiTestState = MutableStateFlow<AiTestUiState>(AiTestUiState.Idle)
    val aiTestState: StateFlow<AiTestUiState> = _aiTestState.asStateFlow()

    private val _activeNudge = MutableStateFlow<NowNudgeSuggestion?>(null)
    val activeNudge: StateFlow<NowNudgeSuggestion?> = _activeNudge.asStateFlow()

    private val _secondaryNudge = MutableStateFlow<NowNudgeSuggestion?>(null)
    val secondaryNudge: StateFlow<NowNudgeSuggestion?> = _secondaryNudge.asStateFlow()

    private var assistJob: Job? = null
    private var repliesJob: Job? = null
    private var translateJob: Job? = null
    private var lastSpaceTapTime: Long = 0L

    val wordPredictions: StateFlow<List<String>> = combine(
        _composerValue,
        settings
    ) { value, prefs ->
        val beforeCursor = value.text.substring(0, value.selection.start.coerceIn(0, value.text.length))
        val parts = beforeCursor.split(Regex("\\s+"))
        val currentWord = if (beforeCursor.endsWith(" ") || beforeCursor.isEmpty()) "" else parts.lastOrNull().orEmpty()
        val prevWord = if (parts.size >= 2) parts[parts.size - 2] else ""
        PredictionEngine.suggestions(
            currentWord = currentWord,
            previousWord = prevWord,
            language = prefs.activeLanguage,
            shortcuts = prefs.textShortcuts,
            predictiveEnabled = prefs.predictiveText
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val emojiSuggestions: StateFlow<List<String>> = combine(
        _composerValue,
        settings
    ) { value, prefs ->
        if (!prefs.suggestEmojis) return@combine emptyList()
        val beforeCursor = value.text.substring(0, value.selection.start.coerceIn(0, value.text.length))
        val lastWord = beforeCursor.trim().split(Regex("\\s+")).lastOrNull().orEmpty()
        EmojiRepository.suggestForWord(lastWord)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun navigateTo(screen: AppScreen) {
        _navigationStack.value = _navigationStack.value + screen
    }

    fun navigateBack(): Boolean {
        val stack = _navigationStack.value
        return if (stack.size > 1) {
            _navigationStack.value = stack.dropLast(1)
            true
        } else {
            false
        }
    }

    fun popToPlayground() {
        _navigationStack.value = listOf(AppScreen.Playground)
    }

    fun setKeyboardVisible(visible: Boolean) {
        _isKeyboardVisible.value = visible
    }

    fun setActivePanel(panel: KeyboardPanel) {
        dismissNudge()
        _activePanel.value = if (_activePanel.value == panel && panel != KeyboardPanel.ALPHA) {
            KeyboardPanel.ALPHA
        } else {
            panel
        }
    }

    fun setEmojiCategory(category: EmojiCategory) {
        _emojiCategory.value = category
    }

    fun setEmojiSearchQuery(query: String) {
        _emojiSearchQuery.value = query
    }

    fun toggleShift() {
        dismissNudge()
        if (settings.value.activeLanguage == KeyboardLanguage.ARABIC) {
            _arabicShift.value = !_arabicShift.value
        } else {
            _shiftState.value = when (_shiftState.value) {
                ShiftState.OFF -> ShiftState.ON
                ShiftState.ON -> ShiftState.CAPS_LOCK
                ShiftState.CAPS_LOCK -> ShiftState.OFF
            }
        }
    }

    fun switchLanguage() {
        dismissNudge()
        viewModelScope.launch {
            repository.updateSettings { s ->
                val next = if (s.activeLanguage == KeyboardLanguage.ENGLISH_UK && s.arabicEnabled) {
                    KeyboardLanguage.ARABIC
                } else if (s.activeLanguage == KeyboardLanguage.ARABIC && s.englishEnabled) {
                    KeyboardLanguage.ENGLISH_UK
                } else if (s.englishEnabled) {
                    KeyboardLanguage.ENGLISH_UK
                } else {
                    KeyboardLanguage.ARABIC
                }
                s.copy(activeLanguage = next)
            }
            _arabicShift.value = false
        }
    }

    fun updateComposerValue(value: TextFieldValue) {
        _composerValue.value = value
    }

    fun dismissNudge() {
        _activeNudge.value = null
        _secondaryNudge.value = null
    }

    fun onNudgeClick(nudge: NowNudgeSuggestion) {
        dismissNudge()
        when (nudge) {
            is NowNudgeSuggestion.PasteClip -> {
                if (nudge.entry.imagePath == null) {
                    val current = _composerValue.value
                    val start = current.selection.start.coerceIn(0, current.text.length)
                    val end = current.selection.end.coerceIn(0, current.text.length)
                    val inserted = nudge.entry.text
                    val next = current.text.substring(0, start) + inserted + current.text.substring(end)
                    _composerValue.value = TextFieldValue(next, TextRange(start + inserted.length))
                }
            }
            is NowNudgeSuggestion.FillPersonal -> {
                val current = _composerValue.value
                val start = current.selection.start.coerceIn(0, current.text.length)
                val end = current.selection.end.coerceIn(0, current.text.length)
                val next = current.text.substring(0, start) + nudge.value + current.text.substring(end)
                _composerValue.value = TextFieldValue(next, TextRange(start + nudge.value.length))
            }
            is NowNudgeSuggestion.OpenMaps,
            is NowNudgeSuggestion.AddCalendarEvent,
            is NowNudgeSuggestion.OpenUrl -> {
                NowNudgeEngine.executeAction(getApplication(), nudge)
            }
        }
    }

    fun onKeyCommit(text: String) {
        dismissNudge()
        val current = _composerValue.value
        val start = current.selection.start.coerceIn(0, current.text.length)
        val end = current.selection.end.coerceIn(0, current.text.length)

        var newText = current.text
        var newCursor = start

        // Handle double-space auto-punctuate
        if (text == " " && settings.value.autoPunctuate) {
            val now = System.currentTimeMillis()
            if (now - lastSpaceTapTime < 450L && start >= 1 && current.text[start - 1] == ' ') {
                if (start >= 2 && !current.text[start - 2].isWhitespace() && current.text[start - 2] != '.') {
                    newText = current.text.substring(0, start - 1) + ". " + current.text.substring(end)
                    newCursor = start + 1
                    _composerValue.value = TextFieldValue(newText, TextRange(newCursor))
                    lastSpaceTapTime = 0L
                    autoCapitaliseCheck(newText, newCursor)
                    return
                }
            }
            lastSpaceTapTime = now
        } else {
            lastSpaceTapTime = 0L
        }

        // Auto-replace / text shortcut expansion on space or punctuation
        if ((text == " " || text == "\n") && start == end) {
            val before = current.text.substring(0, start)
            val match = Regex("([^\\s]+)$").find(before)
            val lastWord = match?.value
            if (!lastWord.isNullOrEmpty()) {
                val replacement = PredictionEngine.autoCorrect(
                    word = lastWord,
                    shortcuts = settings.value.textShortcuts,
                    autoReplaceEnabled = settings.value.autoReplace
                )
                if (replacement != null) {
                    val wordStart = before.length - lastWord.length
                    val inserted = replacement + text
                    newText = current.text.substring(0, wordStart) + inserted + current.text.substring(end)
                    newCursor = wordStart + inserted.length
                    _composerValue.value = TextFieldValue(newText, TextRange(newCursor))
                    autoCapitaliseCheck(newText, newCursor)
                    return
                }
            }
        }

        val rawOutText = if (settings.value.activeLanguage == KeyboardLanguage.ENGLISH_UK &&
            _activePanel.value == KeyboardPanel.ALPHA &&
            text.length == 1 && text[0].isLetter()
        ) {
            when (_shiftState.value) {
                ShiftState.OFF -> text.lowercase()
                ShiftState.ON -> text.uppercase()
                ShiftState.CAPS_LOCK -> text.uppercase()
            }
        } else {
            text
        }

        val outText = if (rawOutText != "\n" && rawOutText.length == 1 &&
            (rawOutText[0].isLetterOrDigit() || rawOutText == " ")
        ) {
            KeyboardFontEngine.transformTypedChar(rawOutText, settings.value.outputFontStyle)
        } else {
            rawOutText
        }

        newText = current.text.substring(0, start) + outText + current.text.substring(end)
        newCursor = start + outText.length
        _composerValue.value = TextFieldValue(newText, TextRange(newCursor))

        if (_shiftState.value == ShiftState.ON && rawOutText.any { it.isLetter() }) {
            _shiftState.value = ShiftState.OFF
        }
        autoCapitaliseCheck(newText, newCursor)
    }

    private fun autoCapitaliseCheck(text: String, cursor: Int) {
        if (!settings.value.autoCapitalise) return
        if (_shiftState.value == ShiftState.CAPS_LOCK) return
        val before = text.substring(0, cursor.coerceIn(0, text.length))
        val shouldCap = before.isEmpty() || before.endsWith(". ") || before.endsWith("! ") ||
            before.endsWith("? ") || before.endsWith("\n")
        if (shouldCap) {
            _shiftState.value = ShiftState.ON
        }
    }

    fun onBackspace() {
        dismissNudge()
        val current = _composerValue.value
        val start = current.selection.start.coerceIn(0, current.text.length)
        val end = current.selection.end.coerceIn(0, current.text.length)
        if (start != end) {
            val newText = current.text.removeRange(start, end)
            _composerValue.value = TextFieldValue(newText, TextRange(start))
            return
        }
        if (start == 0) return
        val before = current.text.substring(0, start)
        val iterator = BreakIterator.getCharacterInstance().apply { setText(before) }
        val prevBoundary = iterator.preceding(before.length)
        val deleteFrom = if (prevBoundary != BreakIterator.DONE) prevBoundary else (start - 1).coerceAtLeast(0)
        val newText = current.text.removeRange(deleteFrom, start)
        _composerValue.value = TextFieldValue(newText, TextRange(deleteFrom))
    }

    fun deletePreviousWord() {
        dismissNudge()
        val current = _composerValue.value
        val start = current.selection.start.coerceIn(0, current.text.length)
        if (start == 0) return
        val before = current.text.substring(0, start)
        val trimmedEnd = before.trimEnd()
        val lastSpace = trimmedEnd.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
        val deleteFrom = if (lastSpace >= 0) lastSpace + 1 else 0
        val newText = current.text.removeRange(deleteFrom, start)
        _composerValue.value = TextFieldValue(newText, TextRange(deleteFrom))
    }

    fun moveCursorBy(delta: Int) {
        dismissNudge()
        val current = _composerValue.value
        val target = (current.selection.start + delta).coerceIn(0, current.text.length)
        _composerValue.value = current.copy(selection = TextRange(target))
    }

    fun acceptPrediction(word: String) {
        dismissNudge()
        val current = _composerValue.value
        val start = current.selection.start.coerceIn(0, current.text.length)
        val before = current.text.substring(0, start)
        val after = current.text.substring(current.selection.end.coerceIn(0, current.text.length))
        val currentToken = if (before.endsWith(" ") || before.isEmpty()) "" else before.split(Regex("\\s+")).lastOrNull().orEmpty()

        val smart = PredictionEngine.resolveSmartSuggestion(label = word, currentToken = currentToken)
        if (smart != null) {
            val keepEnd = (before.length - smart.replaceChars).coerceIn(0, before.length)
            val inserted = smart.insertText + if (smart.addTrailingSpace) " " else ""
            _composerValue.value = TextFieldValue(
                text = before.substring(0, keepEnd) + inserted + after,
                selection = TextRange(keepEnd + inserted.length)
            )
            return
        }

        val suffix = if (settings.value.autoSpacing) " " else ""

        if (before.isEmpty() || before.last().isWhitespace()) {
            val inserted = word + suffix
            _composerValue.value = TextFieldValue(
                text = before + inserted + after,
                selection = TextRange(before.length + inserted.length)
            )
        } else {
            val match = Regex("([^\\s]+)$").find(before)
            val wordStart = if (match != null) before.length - match.value.length else before.length
            val inserted = word + suffix
            _composerValue.value = TextFieldValue(
                text = before.substring(0, wordStart) + inserted + after,
                selection = TextRange(wordStart + inserted.length)
            )
        }
    }

    fun onEmojiSelected(emoji: String) {
        onKeyCommit(emoji)
        viewModelScope.launch {
            repository.updateSettings { s ->
                val updated = (listOf(emoji) + s.recentEmojis.filter { it != emoji }).take(32)
                s.copy(recentEmojis = updated)
            }
        }
    }

    fun addToClipboard(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.updateSettings { s ->
                val alreadyPinned = s.clipboardItems.firstOrNull { it.isPinned && it.imagePath == null && it.text == text }
                if (alreadyPinned != null) {
                    return@updateSettings s
                }
                val pinned = s.clipboardItems.filter { it.isPinned }
                val unpinned = s.clipboardItems.filterNot { it.isPinned || (it.imagePath == null && it.text == text) }
                val entry = ClipboardEntry(UUID.randomUUID().toString(), text, isPinned = false)
                s.copy(clipboardItems = (pinned + listOf(entry) + unpinned).take(40))
            }
        }
    }

    fun toggleClipboardPin(id: String) {
        viewModelScope.launch {
            repository.updateSettings { s ->
                s.copy(
                    clipboardItems = s.clipboardItems.map {
                        if (it.id == id) it.copy(isPinned = !it.isPinned) else it
                    }.sortedByDescending { it.isPinned }
                )
            }
        }
    }

    fun deleteClipboardItem(id: String) {
        viewModelScope.launch {
            val targetPath = settings.value.clipboardItems.firstOrNull { it.id == id }?.imagePath
            repository.updateSettings { s ->
                s.copy(clipboardItems = s.clipboardItems.filterNot { it.id == id })
            }
            if (!targetPath.isNullOrBlank()) {
                runCatching { java.io.File(targetPath).delete() }
            }
            com.example.data.ClipboardSyncManager.clearLastSyncSignature(getApplication())
        }
    }

    fun clearUnpinnedClipboard() {
        viewModelScope.launch {
            val paths = settings.value.clipboardItems.filterNot { it.isPinned }.mapNotNull { it.imagePath }
            repository.updateSettings { s ->
                s.copy(clipboardItems = s.clipboardItems.filter { it.isPinned })
            }
            paths.forEach { p -> runCatching { java.io.File(p).delete() } }
            com.example.data.ClipboardSyncManager.clearLastSyncSignature(getApplication())
        }
    }

    private fun buildScreenContextDigest(userDraft: String = _composerValue.value.text.trim()): String = buildString {
        val appLabel = SmartKeyChatReaderService.activeAppLabel.value
        val chatTitle = SmartKeyChatReaderService.chatTitle.value
        val summary = SmartKeyChatReaderService.screenSummary.value
        val msgs = SmartKeyChatReaderService.messages.value
        val snippets = SmartKeyChatReaderService.screenSnippets.value
        val draftHint = userDraft.ifBlank { SmartKeyChatReaderService.editorDraftHint.value }
        if (appLabel.isNotBlank()) appendLine("App: $appLabel")
        if (chatTitle.isNotBlank()) appendLine("Screen / Chat / URL: $chatTitle")
        if (summary.isNotBlank()) {
            appendLine(summary)
        } else {
            if (msgs.isNotEmpty()) {
                appendLine("Messages:")
                msgs.takeLast(12).forEach { m ->
                    appendLine((if (m.isOutgoing) "Me: " else "Them: ") + m.text)
                }
            }
            if (snippets.isNotEmpty()) {
                appendLine("Visible Screen Text:")
                snippets.take(18).forEach { appendLine("- $it") }
            }
        }
        if (draftHint.isNotBlank()) {
            appendLine("User current draft in input field: ${draftHint.take(400)}")
        }
    }.trim()

    fun refreshAppCheckStatus() {
        _appCheckStatus.value = getAppCheckBridgeStatus(getApplication())
    }

    fun applyCustomDebugToken(token: String) {
        if (token.isBlank()) return
        applyCustomDebugToken(getApplication(), token)
        refreshAppCheckStatus()
        _aiTestState.value = AiTestUiState.Idle
    }

    fun setAppCheckProviderMode(mode: String) {
        setAppCheckProviderMode(getApplication(), mode)
        refreshAppCheckStatus()
        _aiTestState.value = AiTestUiState.Idle
    }

    fun resetAppCheckBridgeToDefault() {
        resetAppCheckBridge(getApplication())
        refreshAppCheckStatus()
        _aiTestState.value = AiTestUiState.Idle
    }

    fun testAiConnection() {
        if (_aiTestState.value is AiTestUiState.Testing) return
        viewModelScope.launch {
            _aiTestState.value = AiTestUiState.Testing
            ensureAppCheckConfigured(getApplication())
            refreshAppCheckStatus()
            aiAssistant.testAiConnection()
                .onSuccess { msg ->
                    _aiTestState.value = AiTestUiState.Success(msg)
                }
                .onFailure { err ->
                    _aiTestState.value = AiTestUiState.Error(
                        err.localizedMessage ?: "فشل التحقق من اتصال الذكاء الاصطناعي"
                    )
                }
        }
    }

    fun runWritingAssist(inputText: String, style: WritingAssistStyle) {
        ensureAppCheckConfigured(getApplication())
        SmartKeyChatReaderService.refreshSnapshot()
        val current = _composerValue.value
        val selStart = current.selection.min.coerceIn(0, current.text.length)
        val selEnd = current.selection.max.coerceIn(0, current.text.length)
        val selected = if (selEnd > selStart) current.text.substring(selStart, selEnd) else ""
        val screenDigest = buildScreenContextDigest(inputText)
        val target = when {
            selected.isNotBlank() -> selected
            style == WritingAssistStyle.SUMMARISE && inputText.trim().length < 25 && screenDigest.isNotBlank() -> screenDigest
            inputText.isNotBlank() -> inputText
            screenDigest.isNotBlank() -> screenDigest
            else -> ""
        }
        if (target.isBlank()) {
            _writingAssistState.value = AiUiState.Error("Type or select some text first to use Writing Assist.")
            return
        }
        assistJob?.cancel()
        assistJob = viewModelScope.launch {
            aiAssistant.streamWritingAssist(
                text = target,
                style = style,
                persona = settings.value.aiAssistantPersona,
                screenContext = screenDigest
            ).collect { state ->
                _writingAssistState.value = state
            }
        }
    }

    fun runWritingAssistWithPrompt(prompt: String, style: WritingAssistStyle) {
        if (prompt.isBlank()) {
            _writingAssistState.value = AiUiState.Error("Enter a topic or message request.")
            return
        }
        ensureAppCheckConfigured(getApplication())
        SmartKeyChatReaderService.refreshSnapshot()
        val screenDigest = buildScreenContextDigest()
        assistJob?.cancel()
        assistJob = viewModelScope.launch {
            aiAssistant.streamWritingAssist(
                text = prompt,
                style = style,
                persona = settings.value.aiAssistantPersona,
                screenContext = screenDigest
            ).collect { state ->
                _writingAssistState.value = state
            }
        }
    }

    fun runSuggestedReplies(incomingMessage: String) {
        val target = incomingMessage.trim()
        if (target.isBlank()) {
            _suggestedRepliesState.value = SuggestedRepliesUiState.Error("Paste or type the message you want to reply to.")
            return
        }
        ensureAppCheckConfigured(getApplication())
        SmartKeyChatReaderService.refreshSnapshot()
        val screenDigest = buildScreenContextDigest()
        val appName = SmartKeyChatReaderService.activeAppLabel.value
        val titleName = SmartKeyChatReaderService.chatTitle.value
        repliesJob?.cancel()
        repliesJob = viewModelScope.launch {
            _suggestedRepliesState.value = SuggestedRepliesUiState.Loading
            _suggestedRepliesState.value = aiAssistant.generateSuggestedReplies(
                incomingMessage = target,
                persona = settings.value.aiAssistantPersona,
                screenContext = screenDigest,
                appLabel = appName,
                chatTitle = titleName
            )
        }
    }

    fun clearSuggestedReplies() {
        repliesJob?.cancel()
        _suggestedRepliesState.value = SuggestedRepliesUiState.Idle
    }

    fun applyAiTextToComposer(newText: String) {
        val current = _composerValue.value
        val selStart = current.selection.min.coerceIn(0, current.text.length)
        val selEnd = current.selection.max.coerceIn(0, current.text.length)
        if (selEnd > selStart) {
            val updated = current.text.substring(0, selStart) + newText + current.text.substring(selEnd)
            _composerValue.value = TextFieldValue(
                text = updated,
                selection = TextRange(selStart + newText.length)
            )
        } else {
            _composerValue.value = TextFieldValue(
                text = newText,
                selection = TextRange(newText.length)
            )
        }
        _writingAssistState.value = AiUiState.Idle
        _activePanel.value = KeyboardPanel.ALPHA
    }

    fun clearWritingAssist() {
        assistJob?.cancel()
        _writingAssistState.value = AiUiState.Idle
        clearSuggestedReplies()
    }

    fun runTranslation(text: String, sourceLang: String, targetLang: String) {
        if (text.isBlank()) {
            _translationState.value = AiUiState.Error("Enter text to translate.")
            return
        }
        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            aiAssistant.streamTranslation(text, sourceLang, targetLang).collect { state ->
                _translationState.value = state
            }
        }
    }

    fun clearTranslation() {
        translateJob?.cancel()
        _translationState.value = AiUiState.Idle
    }

    fun recognizeHandwriting(bitmap: Bitmap) {
        viewModelScope.launch {
            _handwritingState.value = AiUiState.Loading
            _handwritingState.value = aiAssistant.recognizeHandwriting(
                bitmap = bitmap,
                languageHint = settings.value.handwritingLanguage
            )
        }
    }

    fun clearHandwritingState() {
        _handwritingState.value = AiUiState.Idle
    }

    fun generateCreativePairs(topic: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _creativeLoading.value = true
            _creativeError.value = null
            val res = aiAssistant.generateCreativeEmojiPairs(topic)
            res.onSuccess { (pairs, caption) ->
                _creativePairsState.value = pairs
                _creativeCaption.value = caption
            }.onFailure { err ->
                _creativeError.value = err.localizedMessage ?: "Failed to generate emoji pairs."
            }
            _creativeLoading.value = false
        }
    }

    fun setVoiceListening(listening: Boolean) {
        _voiceListening.value = listening
        if (listening) _voiceError.value = null
    }

    fun setVoicePartialText(text: String) {
        _voicePartialText.value = text
    }

    fun setVoiceError(message: String?) {
        _voiceError.value = message
    }

    fun setKeycapFont(font: KeyboardKeycapFont) = updateSettings {
        it.copy(keycapFont = font)
    }

    fun setOutputFontStyle(style: OutputFontStyle) = updateSettings {
        it.copy(outputFontStyle = style)
    }

    fun updateKeyboardSize(heightScale: Float, widthScale: Float, bottomOffsetDp: Float) = updateSettings {
        it.copy(
            heightScale = heightScale.coerceIn(0.75f, 1.35f),
            widthScale = widthScale.coerceIn(0.75f, 1.0f),
            bottomOffsetDp = bottomOffsetDp.coerceIn(0f, 48f)
        )
    }

    fun resetKeyboardSize() = updateSettings {
        it.copy(heightScale = 1.0f, widthScale = 1.0f, bottomOffsetDp = 0f)
    }

    fun extractApkToDownloads() {
        if (_apkExtractState.value is ApkExtractUiState.Extracting) return
        viewModelScope.launch {
            _apkExtractState.value = ApkExtractUiState.Extracting
            val res = ApkExtractor.extractToDownloads(getApplication())
            res.onSuccess { info ->
                _apkExtractState.value = ApkExtractUiState.Success(info)
            }.onFailure { err ->
                _apkExtractState.value = ApkExtractUiState.Error(
                    err.localizedMessage ?: "تعذر استخراج ملف APK"
                )
            }
        }
    }

    fun clearApkExtractStatus() {
        _apkExtractState.value = ApkExtractUiState.Idle
    }

    // Settings updates
    fun updateSettings(transform: (KeyboardSettings) -> KeyboardSettings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    fun setKeyboardMode(mode: KeyboardMode) = updateSettings { it.copy(keyboardMode = mode) }
    fun toggleOneHandedSide() = updateSettings {
        it.copy(
            oneHandedSide = if (it.oneHandedSide == OneHandedSide.RIGHT) OneHandedSide.LEFT else OneHandedSide.RIGHT
        )
    }

    fun setTheme(theme: KeyboardThemeMode) = updateSettings {
        it.copy(
            followSystemDarkMode = false,
            highContrastKeyboard = false,
            theme = theme
        )
    }

    fun setKeyShapeOverride(shape: KeyShapeStyle?) = updateSettings {
        it.copy(keyShapeOverride = shape)
    }

    fun setEmojiStyleOverride(style: EmojiVisualStyle?) = updateSettings {
        it.copy(emojiStyleOverride = style)
    }

    fun setDarkOrLightQuick(dark: Boolean) = updateSettings { s ->
        val nextTheme = if (dark) {
            when (s.theme) {
                KeyboardThemeMode.IPHONE_LIGHT -> KeyboardThemeMode.IPHONE_DARK
                KeyboardThemeMode.GOOGLE_LIGHT -> KeyboardThemeMode.GOOGLE_DARK
                KeyboardThemeMode.INFINIX_LIGHT -> KeyboardThemeMode.INFINIX_DARK
                KeyboardThemeMode.FROSTED_LIGHT_GLASS -> KeyboardThemeMode.LIQUID_BLUR
                KeyboardThemeMode.SAMSUNG_LIGHT,
                KeyboardThemeMode.WARM_IVORY,
                KeyboardThemeMode.ROSE_QUARTZ,
                KeyboardThemeMode.MINT_BREEZE -> KeyboardThemeMode.SAMSUNG_DARK
                else -> s.theme
            }
        } else {
            when (s.theme) {
                KeyboardThemeMode.IPHONE_DARK -> KeyboardThemeMode.IPHONE_LIGHT
                KeyboardThemeMode.GOOGLE_DARK -> KeyboardThemeMode.GOOGLE_LIGHT
                KeyboardThemeMode.INFINIX_DARK -> KeyboardThemeMode.INFINIX_LIGHT
                KeyboardThemeMode.LIQUID_BLUR,
                KeyboardThemeMode.LIQUID_AURORA,
                KeyboardThemeMode.LIQUID_SUNSET -> KeyboardThemeMode.FROSTED_LIGHT_GLASS
                else -> if (s.theme.isDarkTheme) KeyboardThemeMode.SAMSUNG_LIGHT else s.theme
            }
        }
        s.copy(followSystemDarkMode = false, highContrastKeyboard = false, theme = nextTheme)
    }

    fun selectAllText() {
        val t = _composerValue.value.text
        _composerValue.value = TextFieldValue(t, TextRange(0, t.length))
    }

    fun jumpCursorToStart() {
        _composerValue.value = _composerValue.value.copy(selection = TextRange(0))
    }

    fun jumpCursorToEnd() {
        val len = _composerValue.value.text.length
        _composerValue.value = _composerValue.value.copy(selection = TextRange(len))
    }

    fun setSwipeControlMode(mode: SwipeControlMode) = updateSettings { it.copy(swipeControlMode = mode) }

    fun addTextShortcut(shortcut: String, expansion: String) {
        if (shortcut.isBlank() || expansion.isBlank()) return
        updateSettings { s ->
            val filtered = s.textShortcuts.filterNot { it.shortcut.equals(shortcut.trim(), ignoreCase = true) }
            s.copy(textShortcuts = listOf(TextShortcut(shortcut.trim(), expansion.trim())) + filtered)
        }
    }

    fun removeTextShortcut(shortcut: String) {
        updateSettings { s ->
            s.copy(textShortcuts = s.textShortcuts.filterNot { it.shortcut == shortcut })
        }
    }

    fun addSavedSnippet(label: String, value: String) {
        if (label.isBlank() || value.isBlank()) return
        updateSettings { s ->
            s.copy(savedSnippets = s.savedSnippets + SavedSnippet(UUID.randomUUID().toString(), label.trim(), value.trim()))
        }
    }

    fun removeSavedSnippet(id: String) {
        updateSettings { s ->
            s.copy(savedSnippets = s.savedSnippets.filterNot { it.id == id })
        }
    }

    fun toggleToolbarAction(action: ToolbarAction) {
        updateSettings { s ->
            val current = s.toolbarItems.toMutableList()
            if (action in current) {
                if (current.size > 1) current.remove(action)
            } else {
                if (current.size < 6) current.add(action)
            }
            s.copy(toolbarItems = current)
        }
    }

    fun reorderToolbarItems(fromIndex: Int, toIndex: Int) {
        updateSettings { s ->
            val list = s.toolbarItems.toMutableList()
            if (fromIndex in list.indices && toIndex in list.indices) {
                val item = list.removeAt(fromIndex)
                list.add(toIndex, item)
            }
            s.copy(toolbarItems = list)
        }
    }

    fun setAiAssistantPersona(persona: String) {
        updateSettings { it.copy(aiAssistantPersona = persona) }
    }

    fun setCrazyAutoPilotActive(enabled: Boolean) {
        updateSettings { it.copy(crazyAutoPilotActive = enabled) }
    }

    fun setAutoPilotVibe(vibe: AutoPilotVibe) {
        updateSettings { s ->
            if (vibe.isCrazy) s.copy(crazyAutoPilotVibe = vibe.name)
            else s.copy(autoPilotVibe = vibe.name)
        }
    }

    fun setAutoPilotDialect(dialect: AutoPilotDialect) {
        updateSettings { it.copy(autoPilotDialect = dialect.name) }
    }

    fun setAutoPilotChaosLevel(level: Int) {
        updateSettings { it.copy(autoPilotChaosLevel = level.coerceIn(1, 3)) }
    }

    fun toggleAutoPilotReviewMode() {
        updateSettings { it.copy(autoPilotReviewBeforeInsert = !it.autoPilotReviewBeforeInsert) }
    }

    fun toggleAutoPilotAutoSend() {
        updateSettings { it.copy(autoPilotAutoSend = !it.autoPilotAutoSend) }
    }

    private fun buildLocalConversationContext(): List<String> {
        val screenMsgs = com.example.ime.SmartKeyChatReaderService.messages.value
        if (screenMsgs.isNotEmpty()) {
            return screenMsgs.takeLast(12).map { msg ->
                val who = if (msg.isOutgoing) "Me" else "Them"
                "$who: ${msg.text}"
            }
        }
        val lines = _composerValue.value.text
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return if (lines.size >= 2) lines.takeLast(10).map { "Msg: $it" } else emptyList()
    }

    fun runAutoPilot(
        incomingMessage: String = "",
        forceCrazy: Boolean? = null,
        quickIntent: String = "",
        variationSalt: Int = 0
    ) {
        ensureAppCheckConfigured(getApplication())
        SmartKeyChatReaderService.refreshSnapshot()
        val s = settings.value
        val persona = s.aiAssistantPersona
        // Fixed: cleanly separate normal Auto Pilot from Crazy Auto Pilot!
        val isCrazy = forceCrazy ?: s.crazyAutoPilotActive
        val vibe = if (isCrazy) {
            AutoPilotVibe.fromStored(s.crazyAutoPilotVibe, isCrazy = true)
        } else {
            AutoPilotVibe.fromStored(s.autoPilotVibe, isCrazy = false)
        }
        val dialect = AutoPilotDialect.fromStored(s.autoPilotDialect)
        val screenMsgs = SmartKeyChatReaderService.messages.value
        val appName = SmartKeyChatReaderService.activeAppLabel.value
        val titleName = SmartKeyChatReaderService.chatTitle.value
        val summary = SmartKeyChatReaderService.screenSummary.value
        val snippets = SmartKeyChatReaderService.screenSnippets.value
        val draftHint = SmartKeyChatReaderService.editorDraftHint.value
        val latestIncoming = screenMsgs.lastOrNull { !it.isOutgoing }?.text
            ?: screenMsgs.lastOrNull()?.text.orEmpty()
        val latestSnippet = snippets.firstOrNull { it.length >= 6 }.orEmpty()
        val latestClip = s.clipboardItems.firstOrNull { it.imagePath == null && it.text.isNotBlank() }?.text.orEmpty()
        val messageToReply = incomingMessage.trim().ifBlank {
            val cv = _composerValue.value
            val selected = if (cv.selection.length > 0) {
                cv.text.substring(cv.selection.min, cv.selection.max).trim()
            } else ""
            when {
                latestIncoming.isNotBlank() -> latestIncoming
                selected.isNotBlank() -> selected
                cv.text.isNotBlank() -> cv.text.lines().lastOrNull { it.isNotBlank() }?.trim().orEmpty()
                latestSnippet.isNotBlank() -> latestSnippet
                summary.isNotBlank() -> summary.take(400)
                latestClip.isNotBlank() -> latestClip
                else -> "مرحباً! شو الأخبار اليوم؟"
            }
        }
        val conversationContext = buildLocalConversationContext()

        lastAutoPilotSource = messageToReply
        lastAutoPilotIntent = quickIntent
        lastAutoPilotIsCrazy = isCrazy
        autoPilotVariation = variationSalt

        autoPilotJob?.cancel()
        autoPilotJob = viewModelScope.launch {
            if (!isCrazy && !s.autoPilotActive) {
                updateSettings { it.copy(autoPilotActive = true) }
            }
            aiAssistant.streamAutoPilotReply(
                incomingMessage = messageToReply,
                persona = persona,
                isCrazy = isCrazy,
                vibe = vibe,
                dialect = dialect,
                chaosLevel = s.autoPilotChaosLevel,
                quickIntent = quickIntent,
                variationSalt = variationSalt,
                conversationContext = conversationContext,
                appLabel = appName,
                chatTitle = titleName,
                screenSummary = summary,
                userDraft = _composerValue.value.text.trim().ifBlank { draftHint }
            ).collect { state ->
                if (state is AutoPilotUiState.DraftReady && (s.autoPilotAutoSend || !s.autoPilotReviewBeforeInsert)) {
                    insertAutoPilotDraft(state.text, autoSend = s.autoPilotAutoSend)
                } else {
                    _autoPilotState.value = state
                    if (state is AutoPilotUiState.DraftReady) {
                        updateSettings { cur ->
                            cur.copy(autoPilotRepliesCount = cur.autoPilotRepliesCount + 1)
                        }
                    }
                }
            }
        }
    }

    fun rerollAutoPilot() {
        runAutoPilot(
            incomingMessage = lastAutoPilotSource,
            forceCrazy = lastAutoPilotIsCrazy,
            quickIntent = lastAutoPilotIntent,
            variationSalt = autoPilotVariation + 1
        )
    }

    fun insertAutoPilotDraft(text: String, autoSend: Boolean = false) {
        val s = settings.value
        val styled = KeyboardFontEngine.transform(text, s.outputFontStyle)
        onKeyCommit(styled + if (autoSend) "\n" else if (s.autoSpacing) " " else "")
        _autoPilotState.value = AutoPilotUiState.Idle
        if (autoSend || !s.autoPilotReviewBeforeInsert) {
            updateSettings { cur -> cur.copy(autoPilotRepliesCount = cur.autoPilotRepliesCount + 1) }
        }
        if (_activePanel.value == KeyboardPanel.AUTO_PILOT) {
            _activePanel.value = KeyboardPanel.ALPHA
        }
    }

    fun cancelAutoPilot() {
        autoPilotJob?.cancel()
        autoPilotJob = null
        _autoPilotState.value = AutoPilotUiState.Idle
    }

    fun syncSystemClipboard() {
        viewModelScope.launch {
            val s = settings.value
            val fresh = com.example.data.ClipboardSyncManager.syncFromSystemClipboard(
                getApplication(),
                repository,
                saveImages = s.saveScreenshotsToClipboard
            )
            if (fresh != null && s.oneTimeCopyPastePill) {
                _activeNudge.value = NowNudgeSuggestion.PasteClip(fresh)
                _secondaryNudge.value = if (fresh.imagePath == null) {
                    NowNudgeEngine.detectActionFromText(
                        rawText = fresh.text,
                        isArabic = s.activeLanguage == KeyboardLanguage.ARABIC
                    )
                } else null
            }
        }
    }

    fun importClipboardMediaUris(uris: List<android.net.Uri>) {
        viewModelScope.launch {
            com.example.data.ClipboardSyncManager.importMediaUris(getApplication(), uris, repository)
        }
    }

    fun setVoiceRms(rms: Float) {
        _voiceRmsDb.value = rms
    }

    fun commitSwipeWord(word: String) {
        val styled = KeyboardFontEngine.transform(word, settings.value.outputFontStyle)
        onKeyCommit(styled + if (settings.value.autoSpacing) " " else "")
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            repository.resetToDefaults()
        }
    }
}
