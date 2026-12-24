package com.example.ime

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Rect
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
 * Opt-in Android AccessibilityService that allows Auto Pilot & Crazy Auto Pilot to:
 * 1) Read the visible messages in the active conversation (not just the clipboard).
 * 2) Let the user pick the exact message bubble to reply to.
 * 3) Optionally tap the active app's Send button when Auto-Send is explicitly turned on.
 */
class SmartKeyChatReaderService : AccessibilityService() {

    private var lastScanMs = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isConnected.value = true
        scanActiveChatWindow(force = true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString().orEmpty()
        if (pkg.isEmpty() || pkg == packageName || isSystemUiPackage(pkg)) return
        val now = System.currentTimeMillis()
        if (now - lastScanMs < 450L) return
        scanActiveChatWindow(force = false)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        _isConnected.value = false
        _messages.value = emptyList()
        _activeAppLabel.value = ""
        super.onDestroy()
    }

    fun refreshNow() {
        scanActiveChatWindow(force = true)
    }

    private fun scanActiveChatWindow(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastScanMs < 350L) return
        lastScanMs = now

        val rootNode = findActiveAppRootNode() ?: return
        val pkg = rootNode.packageName?.toString().orEmpty()
        if (pkg.isBlank() || pkg == packageName || isSystemUiPackage(pkg)) return

        val bounds = Rect()
        rootNode.getBoundsInScreen(bounds)
        val screenWidth = bounds.width().coerceAtLeast(1)
        val screenHeight = bounds.height().coerceAtLeast(1)

        val rawCandidates = mutableListOf<Triple<Int, String, Boolean>>() // topY, text, isOutgoing
        collectMessageCandidates(
            node = rootNode,
            screenWidth = screenWidth,
            screenHeight = screenHeight,
            out = rawCandidates,
            depth = 0
        )

        val deduped = mutableListOf<DetectedChatMessage>()
        val seen = LinkedHashSet<String>()
        rawCandidates
            .sortedBy { it.first }
            .forEach { (topY, text, isOutgoing) ->
                val key = text.trim()
                if (key.isNotEmpty() && key !in seen) {
                    seen.add(key)
                    deduped.add(
                        DetectedChatMessage(
                            id = "msg_${topY}_${key.hashCode()}",
                            text = key,
                            isOutgoing = isOutgoing
                        )
                    )
                }
            }

        // Keep the latest 14 visible messages (newest at the end)
        val finalMessages = deduped.takeLast(14)
        if (finalMessages.isNotEmpty()) {
            _messages.value = finalMessages
            _activeAppLabel.value = friendlyAppLabel(pkg)
        }
    }

    private fun collectMessageCandidates(
        node: AccessibilityNodeInfo?,
        screenWidth: Int,
        screenHeight: Int,
        out: MutableList<Triple<Int, String, Boolean>>,
        depth: Int
    ) {
        if (node == null || depth > 28) return
        if (!node.isVisibleToUser) return

        // Skip editable input fields so the user's draft isn't mistaken for a chat bubble
        if (node.isEditable) return

        val className = node.className?.toString().orEmpty()
        val text = node.text?.toString()?.trim().orEmpty()
        val rect = Rect()
        node.getBoundsInScreen(rect)

        val isTextNode = className.contains("TextView", ignoreCase = true) ||
            (node.childCount == 0 && text.isNotEmpty())

        if (isTextNode && text.isNotEmpty()) {
            // Skip top app bar (header/title) and bottom composer bar
            val inChatBody = rect.top > (screenHeight * 0.08f) && rect.bottom < (screenHeight * 0.94f)
            if (inChatBody && isLikelyChatMessage(text, rect, screenWidth)) {
                val centerX = rect.centerX()
                val isOutgoing = centerX > (screenWidth * 0.54f) && rect.left > (screenWidth * 0.22f)
                out.add(Triple(rect.top, text, isOutgoing))
                return
            }
        }

        val count = node.childCount
        for (i in 0 until count) {
            collectMessageCandidates(
                node = node.getChild(i),
                screenWidth = screenWidth,
                screenHeight = screenHeight,
                out = out,
                depth = depth + 1
            )
        }
    }

    private fun isLikelyChatMessage(text: String, rect: Rect, screenWidth: Int): Boolean {
        if (text.length < 2) return false
        if (text.length > 500) return false
        if (rect.width() < (screenWidth * 0.08f)) return false

        val lower = text.lowercase()
        if (IGNORED_UI_LABELS.contains(lower)) return false
        if (TIMESTAMP_REGEX.matches(text)) return false
        if (PURE_PUNCT_OR_NUMBERS_REGEX.matches(text)) return false
        return true
    }

    private fun findActiveAppRootNode(): AccessibilityNodeInfo? {
        val activeWindows = runCatching { windows }.getOrNull().orEmpty()
        val appWindow = activeWindows.firstOrNull { win ->
            win.type == AccessibilityWindowInfo.TYPE_APPLICATION &&
                win.root != null &&
                win.root?.packageName?.toString() != packageName &&
                !isSystemUiPackage(win.root?.packageName?.toString().orEmpty())
        }
        return appWindow?.root ?: rootInActiveWindow?.takeIf {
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
            pkg.contains("launcher")

    private fun friendlyAppLabel(pkg: String): String = when {
        pkg.contains("whatsapp.w4b") -> "WhatsApp Bus."
        pkg.contains("whatsapp") -> "WhatsApp"
        pkg.contains("telegram") || pkg.contains("nekogram") -> "Telegram"
        pkg.contains("instagram") -> "Instagram"
        pkg.contains("orca") || pkg.contains("messenger") -> "Messenger"
        pkg.contains("signal") -> "Signal"
        pkg.contains("discord") -> "Discord"
        pkg.contains("snapchat") -> "Snapchat"
        pkg.contains("messaging") || pkg.contains("mms") -> "Messages"
        else -> pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }

    companion object {
        @Volatile
        private var instance: SmartKeyChatReaderService? = null

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _messages = MutableStateFlow<List<DetectedChatMessage>>(emptyList())
        val messages: StateFlow<List<DetectedChatMessage>> = _messages.asStateFlow()

        private val _activeAppLabel = MutableStateFlow("")
        val activeAppLabel: StateFlow<String> = _activeAppLabel.asStateFlow()

        private val TIMESTAMP_REGEX = Regex(
            "^(\\d{1,2}:\\d{2}(\\s?(AM|PM|am|pm|ص|م))?|today|yesterday|اليوم|أمس|امس|seen|delivered|read|تمت القراءة|مرسلة)$"
        )
        private val PURE_PUNCT_OR_NUMBERS_REGEX = Regex("^[\\d\\s:.,/\\-+•✓✔]+$")
        private val IGNORED_UI_LABELS = setOf(
            "message", "type a message", "write a message", "send", "online", "typing...",
            "recording audio...", "search", "cancel", "reply", "forward", "copy", "delete",
            "رسالة", "اكتب رسالة", "إرسال", "ارسال", "متصل الآن", "يكتب الآن...", "جاري التسجيل...",
            "بحث", "إلغاء", "رد", "تحويل", "نسخ", "حذف"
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
