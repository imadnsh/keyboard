package com.example.ime

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory snapshot of a single visible chat bubble read from the active messaging app.
 * Never persisted or logged.
 */
data class DetectedChatMessage(
    val id: String,
    val text: String,
    val isOutgoing: Boolean = false
)

/**
 * Opt-in Android AccessibilityService that gives Auto Pilot, Writing Assist, and Translation
 * rich, ephemeral awareness of what is visible on screen (chat threads, Chrome pages, emails,
 * posts, comments, titles, and the active draft). Never persisted to disk or logged.
 */
class SmartKeyChatReaderService : AccessibilityService() {

    private var lastScanMs = 0L
    private var lastScannedPackage = ""

    private data class CapturedTextNode(
        val topY: Int,
        val leftX: Int,
        val rect: Rect,
        val text: String,
        val className: String,
        val viewId: String,
        val outgoingHint: Boolean?,
        val isFromDesc: Boolean
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isConnected.value = true
        scanActiveChatWindow(force = true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString().orEmpty()
        if (pkg.isEmpty() || pkg == packageName || isSystemUiPackage(pkg)) return
        val pkgChanged = pkg != lastScannedPackage
        val now = System.currentTimeMillis()
        if (!pkgChanged && now - lastScanMs < 350L) return
        scanActiveChatWindow(force = pkgChanged)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        _isConnected.value = false
        clearSnapshot()
        super.onDestroy()
    }

    fun refreshNow() {
        scanActiveChatWindow(force = true)
    }

    private fun clearSnapshot() {
        _activePackage.value = ""
        _activeAppLabel.value = ""
        _chatTitle.value = ""
        _messages.value = emptyList()
        _screenSnippets.value = emptyList()
        _screenSummary.value = ""
        _editorDraftHint.value = ""
    }

    private fun scanActiveChatWindow(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastScanMs < 280L) return
        lastScanMs = now

        val rootNode = findActiveAppRootNode() ?: return
        val pkg = rootNode.packageName?.toString().orEmpty()
        if (pkg.isBlank() || pkg == packageName || isSystemUiPackage(pkg)) return

        if (lastScannedPackage.isNotEmpty() && lastScannedPackage != pkg) {
            clearSnapshot()
        }
        lastScannedPackage = pkg

        val rootBounds = Rect()
        rootNode.getBoundsInScreen(rootBounds)
        val screenWidth = rootBounds.width().coerceAtLeast(1)
        val screenHeight = rootBounds.height().coerceAtLeast(1)

        val rawNodes = mutableListOf<CapturedTextNode>()
        val editableDrafts = mutableListOf<String>()
        var visitedCount = 0

        fun walk(node: AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 34 || visitedCount > 1200) return
            if (!node.isVisibleToUser) return
            visitedCount++

            if (node.isEditable) {
                val isHint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    node.isShowingHintText
                } else false
                if (!isHint) {
                    val draft = node.text?.toString()?.trim().orEmpty()
                    if (draft.isNotEmpty() && draft.length <= 2000) {
                        editableDrafts.add(draft)
                    }
                }
                return
            }

            val rect = Rect()
            node.getBoundsInScreen(rect)
            val viewId = node.viewIdResourceName?.lowercase().orEmpty()
            val className = node.className?.toString().orEmpty()

            val nodeText = node.text?.toString()?.trim().orEmpty()
            val nodeDesc = node.contentDescription?.toString()?.trim().orEmpty()

            // For WebView / Chrome / Compose / custom Canvas cells (Telegram, Instagram, Messenger),
            // contentDescription frequently holds the full readable string while text is empty.
            val hasChildren = node.childCount > 0
            val chosenRaw: Pair<String, Boolean>? = when {
                nodeText.isNotEmpty() -> nodeText to false
                nodeDesc.isNotEmpty() && (!hasChildren || isLikelyReadableContainerDesc(className, viewId, nodeDesc)) ->
                    nodeDesc to true
                else -> null
            }

            if (chosenRaw != null && rect.width() >= 10 && rect.height() >= 8) {
                val (raw, fromDesc) = chosenRaw
                val (cleaned, outgoingHint) = cleanCapturedText(raw, fromDesc)
                if (cleaned.isNotEmpty() && cleaned.length <= 900) {
                    rawNodes.add(
                        CapturedTextNode(
                            topY = rect.top,
                            leftX = rect.left,
                            rect = rect,
                            text = cleaned,
                            className = className,
                            viewId = viewId,
                            outgoingHint = outgoingHint,
                            isFromDesc = fromDesc
                        )
                    )
                }
            }

            val count = node.childCount
            for (i in 0 until count) {
                walk(node.getChild(i), depth + 1)
            }
        }

        walk(rootNode, 0)

        val appLabel = friendlyAppLabel(pkg)
        val headerCutoffY = rootBounds.top + (screenHeight * 0.14f)
        val bodyTopY = rootBounds.top + (screenHeight * 0.08f)

        // 1. Extract Title / Header / Active URL from top app bar
        val headerCandidates = rawNodes
            .asSequence()
            .filter { it.rect.bottom <= headerCutoffY + (screenHeight * 0.04f) && it.rect.top >= rootBounds.top }
            .sortedWith(compareBy<CapturedTextNode> { it.topY }.thenBy { it.leftX })
            .map { it.text }
            .filter { isUsefulHeaderText(it) }
            .distinct()
            .take(2)
            .toList()
        val resolvedTitle = headerCandidates.joinToString(" • ")

        // 2. Collect visible body snippets (sorted top-to-bottom) for general screen understanding
        val orderedBody = rawNodes
            .asSequence()
            .filter { it.rect.top >= rootBounds.top && it.rect.height() > 6 }
            .sortedWith(compareBy<CapturedTextNode> { it.topY }.thenBy { it.leftX })
            .toList()

        val snippetsDedup = mutableListOf<String>()
        val seenSnippets = LinkedHashSet<String>()
        for (item in orderedBody) {
            val key = item.text.trim()
            if (isUsefulScreenSnippet(key) && key !in seenSnippets && !headerCandidates.contains(key)) {
                seenSnippets.add(key)
                snippetsDedup.add(key)
                if (snippetsDedup.size >= 28) break
            }
        }

        // 3. Identify chat messages if in a messaging app OR body shows bubble-style nodes
        val messagingApp = isMessagingPackage(pkg)
        val seenMsgs = LinkedHashSet<String>()
        val detectedMsgs = mutableListOf<DetectedChatMessage>()
        for (item in orderedBody) {
            if (item.rect.top < bodyTopY) continue
            if (!isLikelyChatMessage(item.text, item.rect)) continue
            if (item.text in seenMsgs) continue
            // Avoid accidentally pulling bottom bar tab labels into chat bubbles
            val nearBottomChrome = !messagingApp && item.rect.top > rootBounds.bottom - (screenHeight * 0.08f) && item.text.length < 18
            if (nearBottomChrome) continue

            val geoOutgoing = item.rect.centerX() > (rootBounds.left + screenWidth * 0.56f) &&
                item.rect.left > (rootBounds.left + screenWidth * 0.18f)
            val isOutgoing = item.outgoingHint ?: geoOutgoing

            seenMsgs.add(item.text)
            detectedMsgs.add(
                DetectedChatMessage(
                    id = "msg_${item.topY}_${item.text.hashCode()}",
                    text = item.text,
                    isOutgoing = isOutgoing
                )
            )
        }

        val finalMessages = if (messagingApp) {
            detectedMsgs.takeLast(16)
        } else {
            // For non-messaging apps (Chrome, Gmail, Notes, etc.), only surface _messages if
            // nothing broke into noise; keep snippets/summary as primary truth.
            detectedMsgs.filter { it.text.length >= 4 }.takeLast(12)
        }

        val draftHint = editableDrafts.firstOrNull().orEmpty()

        // Build compact structured digest for Gemini (~2400 chars max)
        val summaryBuilder = StringBuilder()
        summaryBuilder.append("App: ").append(appLabel)
        if (resolvedTitle.isNotBlank()) {
            summaryBuilder.append(" | Header: ").append(resolvedTitle)
        }
        summaryBuilder.append('\n')
        if (finalMessages.isNotEmpty() && messagingApp) {
            summaryBuilder.append("Conversation bubbles:\n")
            finalMessages.takeLast(14).forEach { msg ->
                val who = if (msg.isOutgoing) "Me" else "Them"
                summaryBuilder.append("- ").append(who).append(": ").append(msg.text).append('\n')
            }
        } else if (snippetsDedup.isNotEmpty()) {
            summaryBuilder.append("Visible screen text:\n")
            var charBudget = 2200
            for (line in snippetsDedup) {
                if (charBudget <= 0) break
                val trimmedLine = line.take(360)
                summaryBuilder.append("- ").append(trimmedLine).append('\n')
                charBudget -= trimmedLine.length + 3
            }
        }
        if (draftHint.isNotBlank()) {
            summaryBuilder.append("Current draft in input box: ").append(draftHint.take(400)).append('\n')
        }

        _activePackage.value = pkg
        _activeAppLabel.value = appLabel
        _chatTitle.value = resolvedTitle
        _messages.value = finalMessages
        _screenSnippets.value = snippetsDedup
        _screenSummary.value = summaryBuilder.toString().trim()
        _editorDraftHint.value = draftHint
    }

    private fun isLikelyReadableContainerDesc(className: String, viewId: String, desc: String): Boolean {
        if (desc.length < 3) return false
        if (IGNORED_UI_LABELS.contains(desc.lowercase())) return false
        return viewId.contains("message") ||
            viewId.contains("msg") ||
            viewId.contains("chat") ||
            viewId.contains("bubble") ||
            viewId.contains("comment") ||
            viewId.contains("post") ||
            viewId.contains("article") ||
            className.contains("ChatMessage", ignoreCase = true) ||
            className.contains("WebView", ignoreCase = true) ||
            desc.contains(' ')
    }

    private fun cleanCapturedText(raw: String, fromDesc: Boolean): Pair<String, Boolean?> {
        var text = raw.replace(Regex("\\s+"), " ").trim()
        var outgoingHint: Boolean? = null

        if (fromDesc) {
            val lower = text.lowercase()
            when {
                lower.startsWith("you said:") || lower.startsWith("you:") ||
                    lower.startsWith("sent,") || lower.startsWith("sent.") ||
                    lower.startsWith("أنت:") || lower.startsWith("انت:") ||
                    lower.startsWith("تم الإرسال") -> {
                    outgoingHint = true
                    text = text.replaceFirst(
                        Regex("^(?:you said:|you:|sent,|sent\\.|أنت:|انت:|تم الإرسال[,.:\\s]*)\\s*", RegexOption.IGNORE_CASE),
                        ""
                    ).trim()
                }
                lower.startsWith("received,") || lower.startsWith("incoming,") ||
                    lower.startsWith("رسالة واردة") -> {
                    outgoingHint = false
                    text = text.replaceFirst(
                        Regex("^(?:received,|incoming,|رسالة واردة[,.:\\s]*)\\s*", RegexOption.IGNORE_CASE),
                        ""
                    ).trim()
                }
            }
            // Strip trailing timestamp badges like ", 10:42 PM" or ", Read" often appended by Messenger/Telegram
            text = text.replace(
                Regex("(?:,\\s*(?:\\d{1,2}:\\d{2}(?:\\s?(?:AM|PM|am|pm|ص|م))?|seen|read|delivered|تمت القراءة|مرسلة)|\\s+(?:\\d{1,2}:\\d{2}(?:\\s?(?:AM|PM|am|pm|ص|م))?|تمت القراءة|مرسلة))$", RegexOption.IGNORE_CASE),
                ""
            ).trim()
        }

        return text to outgoingHint
    }

    private fun isUsefulHeaderText(text: String): Boolean {
        if (text.length < 2 || text.length > 90) return false
        val lower = text.lowercase()
        if (IGNORED_UI_LABELS.contains(lower)) return false
        if (TIMESTAMP_REGEX.matches(text)) return false
        if (PURE_PUNCT_OR_NUMBERS_REGEX.matches(text)) return false
        if (lower in HEADER_CHROME_LABELS) return false
        return true
    }

    private fun isUsefulScreenSnippet(text: String): Boolean {
        if (text.length < 2) return false
        val lower = text.lowercase()
        if (IGNORED_UI_LABELS.contains(lower)) return false
        if (HEADER_CHROME_LABELS.contains(lower)) return false
        if (TIMESTAMP_REGEX.matches(text)) return false
        if (PURE_PUNCT_OR_NUMBERS_REGEX.matches(text)) return false
        return true
    }

    private fun isLikelyChatMessage(text: String, rect: Rect): Boolean {
        if (text.isEmpty() || text.length > 700) return false
        if (rect.width() < 10) return false

        val lower = text.lowercase()
        if (IGNORED_UI_LABELS.contains(lower)) return false
        if (HEADER_CHROME_LABELS.contains(lower)) return false
        if (TIMESTAMP_REGEX.matches(text)) return false
        if (PURE_PUNCT_OR_NUMBERS_REGEX.matches(text)) return false
        return true
    }

    private fun findActiveAppRootNode(): AccessibilityNodeInfo? {
        val activeWindows = runCatching { windows }.getOrNull().orEmpty()
        val bestWindow = activeWindows
            .filter { win ->
                val pkg = win.root?.packageName?.toString().orEmpty()
                win.type == AccessibilityWindowInfo.TYPE_APPLICATION &&
                    win.root != null &&
                    pkg != packageName &&
                    !isSystemUiPackage(pkg)
            }
            .maxByOrNull { win ->
                val r = Rect()
                win.getBoundsInScreen(r)
                val focusBonus = if (win.isFocused) 1_000_000 else 0
                val activeBonus = if (win.isActive) 500_000 else 0
                val area = (r.width().coerceAtLeast(1) * r.height().coerceAtLeast(1)) / 1000
                focusBonus + activeBonus + area
            }

        return bestWindow?.root ?: rootInActiveWindow?.takeIf {
            val pkg = it.packageName?.toString().orEmpty()
            pkg != packageName && !isSystemUiPackage(pkg)
        }
    }

    /**
     * Attempts to locate and click the visible Send button in the active messaging app.
     * Used only when the user explicitly turns on Auto-Send in Auto Pilot.
     */
    fun performSendButtonClick(): Boolean {
        val root = findActiveAppRootNode() ?: return false
        val candidate = findSendButtonNode(root, 0) ?: return false
        return candidate.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun findSendButtonNode(node: AccessibilityNodeInfo?, depth: Int): AccessibilityNodeInfo? {
        if (node == null || depth > 28) return null
        if (!node.isVisibleToUser) return null

        if (node.isClickable) {
            val desc = node.contentDescription?.toString()?.lowercase().orEmpty()
            val label = node.text?.toString()?.lowercase().orEmpty()
            val viewId = node.viewIdResourceName?.lowercase().orEmpty()

            val matchesDescOrLabel = SEND_KEYWORDS.any { kw ->
                desc == kw || desc.contains("send message") || desc.contains("إرسال") ||
                    desc.contains("ارسال") || label == kw
            }
            val matchesViewId = SEND_ID_HINTS.any { hint -> viewId.endsWith(hint) || viewId.contains(hint) }

            if ((matchesDescOrLabel || matchesViewId) &&
                !desc.contains("voice") && !desc.contains("mic") && !desc.contains("audio") &&
                !desc.contains("صوت") && !desc.contains("ميكروفون")
            ) {
                return node
            }
        }

        for (i in 0 until node.childCount) {
            val found = findSendButtonNode(node.getChild(i), depth + 1)
            if (found != null) return found
        }
        return null
    }

    private fun isSystemUiPackage(pkg: String): Boolean =
        pkg == "com.android.systemui" ||
            pkg == "android" ||
            pkg.contains("inputmethod") ||
            pkg.contains("honeyboard") ||
            pkg.contains("launcher")

    private fun isMessagingPackage(pkg: String): Boolean =
        pkg.contains("whatsapp") ||
            pkg.contains("telegram") ||
            pkg.contains("nekogram") ||
            pkg.contains("orca") ||
            pkg.contains("messenger") ||
            pkg.contains("instagram") ||
            pkg.contains("signal") ||
            pkg.contains("discord") ||
            pkg.contains("snapchat") ||
            pkg.contains("viber") ||
            pkg.contains("messaging") ||
            pkg.contains("mms")

    private fun friendlyAppLabel(pkg: String): String = when {
        pkg.contains("whatsapp.w4b") -> "WhatsApp Bus."
        pkg.contains("whatsapp") -> "WhatsApp"
        pkg.contains("telegram") || pkg.contains("nekogram") -> "Telegram"
        pkg.contains("instagram") -> "Instagram"
        pkg.contains("orca") || pkg.contains("messenger") -> "Messenger"
        pkg.contains("signal") -> "Signal"
        pkg.contains("discord") -> "Discord"
        pkg.contains("snapchat") -> "Snapchat"
        pkg.contains("chrome") -> "Chrome"
        pkg.contains("sbrowser") -> "Samsung Internet"
        pkg.contains("firefox") || pkg.contains("mozilla") -> "Firefox"
        pkg.contains("emmx") || pkg.contains("edge") -> "Edge"
        pkg.contains("gm") && pkg.contains("google") -> "Gmail"
        pkg.contains("twitter") || pkg.contains("x.android") -> "X"
        pkg.contains("reddit") -> "Reddit"
        pkg.contains("youtube") -> "YouTube"
        pkg.contains("notes") || pkg.contains("keep") -> "Notes"
        pkg.contains("messaging") || pkg.contains("mms") -> "Messages"
        else -> pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }

    companion object {
        @Volatile
        private var instance: SmartKeyChatReaderService? = null

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _activePackage = MutableStateFlow("")
        val activePackage: StateFlow<String> = _activePackage.asStateFlow()

        private val _messages = MutableStateFlow<List<DetectedChatMessage>>(emptyList())
        val messages: StateFlow<List<DetectedChatMessage>> = _messages.asStateFlow()

        private val _activeAppLabel = MutableStateFlow("")
        val activeAppLabel: StateFlow<String> = _activeAppLabel.asStateFlow()

        private val _chatTitle = MutableStateFlow("")
        val chatTitle: StateFlow<String> = _chatTitle.asStateFlow()

        private val _screenSnippets = MutableStateFlow<List<String>>(emptyList())
        val screenSnippets: StateFlow<List<String>> = _screenSnippets.asStateFlow()

        private val _screenSummary = MutableStateFlow("")
        val screenSummary: StateFlow<String> = _screenSummary.asStateFlow()

        private val _editorDraftHint = MutableStateFlow("")
        val editorDraftHint: StateFlow<String> = _editorDraftHint.asStateFlow()

        private val TIMESTAMP_REGEX = Regex(
            "^(\\d{1,2}:\\d{2}(\\s?(AM|PM|am|pm|ص|م))?|today|yesterday|اليوم|أمس|امس|seen|delivered|read|تمت القراءة|مرسلة)$",
            RegexOption.IGNORE_CASE
        )
        private val PURE_PUNCT_OR_NUMBERS_REGEX = Regex("^[\\d\\s:.,/\\-+•✓✔|%]+$")
        private val IGNORED_UI_LABELS = setOf(
            "message", "type a message", "write a message", "send", "online", "typing...",
            "recording audio...", "search", "cancel", "reply", "forward", "copy", "delete",
            "more options", "attach", "camera", "emoji", "stickers", "voice message",
            "رسالة", "اكتب رسالة", "إرسال", "ارسال", "متصل الآن", "يكتب الآن...", "جاري التسجيل...",
            "بحث", "إلغاء", "رد", "تحويل", "نسخ", "حذف", "خيارات إضافية", "مرفق", "كاميرا"
        )
        private val HEADER_CHROME_LABELS = setOf(
            "home", "tabs", "switch or close tabs", "more", "menu", "back", "navigate up",
            "voice call", "video call", "search", "clear", "close", "new tab", "share",
            "رجوع", "الصفحة الرئيسية", "القائمة", "مكالمة صوتية", "مكالمة فيديو", "تبويب جديد"
        )
        private val SEND_KEYWORDS = listOf("send", "إرسال", "ارسال", "envoyer", "enviar")
        private val SEND_ID_HINTS = listOf(
            "/send", "send_btn", "send_button", "ib_send", "btn_send", "msg_send", "composer_send"
        )

        fun refreshSnapshot() {
            instance?.refreshNow()
        }

        fun tryClickSendButton(): Boolean =
            instance?.performSendButtonClick() ?: false

        fun isServiceEnabled(context: Context): Boolean {
            if (_isConnected.value && instance != null) return true
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val expected = ComponentName(context, SmartKeyChatReaderService::class.java).flattenToString()
            val expectedShort = "${context.packageName}/${SmartKeyChatReaderService::class.java.name}"
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledServices)
            while (splitter.hasNext()) {
                val component = splitter.next()
                if (component.equals(expected, ignoreCase = true) ||
                    component.equals(expectedShort, ignoreCase = true)
                ) {
                    return true
                }
            }
            return false
        }

        fun openAccessibilitySettings(context: Context) {
            runCatching {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }
}
