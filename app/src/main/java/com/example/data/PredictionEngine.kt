package com.example.data

import android.text.InputType
import android.view.inputmethod.EditorInfo
import kotlin.math.abs

data class SmartSuggestion(
    val label: String,
    val insertText: String,
    val replaceChars: Int = 0,
    val addTrailingSpace: Boolean = true,
    val isSymbolHelper: Boolean = false
)

object PredictionEngine {

    private val englishDictionary = listOf(
        "the", "that", "this", "there", "their", "they", "thank", "thanks", "think", "things",
        "hello", "hey", "hi", "how", "hope", "happy", "home", "have", "here", "help",
        "good", "great", "going", "getting", "morning", "night", "today", "tomorrow", "tonight",
        "please", "perfect", "people", "phone", "photo", "project", "awesome", "amazing", "always",
        "about", "after", "again", "almost", "already", "also", "around", "because", "before",
        "better", "between", "birthday", "breakfast", "brother", "build", "business", "call",
        "camera", "can", "could", "coffee", "coming", "complete", "congrats", "cool", "day",
        "dinner", "doing", "done", "dont", "don't", "email", "emoji", "enjoy", "enough", "every",
        "everything", "excited", "family", "favorite", "favourite", "feeling", "finally", "first",
        "food", "forever", "friend", "friends", "from", "funny", "game", "glad",
        "goodnight", "guess", "hard", "having", "head", "heart", "house", "however", "hungry",
        "idea", "important", "inside", "instead", "interesting", "just", "keep", "keyboard", "kind",
        "know", "later", "laugh", "learn", "leave", "let's", "life", "light", "like", "listen",
        "little", "live", "looking", "love", "lovely", "lunch", "make", "making", "many", "maybe",
        "mean", "meet", "meeting", "message", "might", "minutes", "miss", "moment", "money", "more",
        "most", "much", "music", "must", "name", "near", "need", "never", "news", "next", "nice",
        "nothing", "now", "number", "okay", "only", "open", "order", "other", "outside", "over",
        "party", "peace", "person", "place", "plan", "play", "point", "possible", "pretty",
        "probably", "problem", "promise", "question", "quick", "quiet", "quite", "ready", "really",
        "reason", "remember", "reply", "right", "room", "running", "safe", "same", "saying",
        "school", "second", "seeing", "seems", "send", "sending", "serious", "share", "should",
        "show", "since", "sister", "sleep", "small", "smart", "smartkey", "smile", "something",
        "sometimes", "soon", "sorry", "sound", "sounds", "special", "start", "still", "stop",
        "story", "strong", "study", "such", "summer", "sunny", "super", "sure", "sweet", "system",
        "take", "taking", "talk", "talking", "team", "tell", "text", "than", "that's", "them",
        "then", "these", "thing", "thinking", "those", "though", "thought", "through", "time",
        "tired", "together", "told", "took", "travel", "true", "trying", "turn", "under",
        "understand", "until", "update", "using", "usually", "very", "video", "visit", "wait",
        "waiting", "wake", "walk", "want", "wanted", "warm", "watch", "water", "weather",
        "weekend", "welcome", "well", "went", "were", "what", "when", "where", "which", "while",
        "who", "whole", "why", "will", "with", "without", "wonderful", "work", "working", "world",
        "worry", "would", "write", "writing", "wrong", "yeah", "year", "years", "yesterday", "you",
        "your", "you're", "yourself", "yes", "and", "are", "for", "not", "but", "was", "all", "out"
    )

    private val arabicDictionary = listOf(
        "السلام", "عليكم", "ورحمة", "الله", "وبركاته", "أهلاً", "مرحبا", "كيف", "حالك", "الحمد",
        "لله", "شكراً", "جزيلاً", "عفواً", "من", "فضلك", "صباح", "الخير", "النور", "مساء",
        "تصبح", "على", "خير", "إن", "شاء", "ما", "تبارك", "جميل", "جداً", "ممتاز",
        "رائع", "حبيبي", "أخي", "أختي", "صديقي", "اليوم", "غداً", "أمس", "الآن", "لاحقاً",
        "قريباً", "سريع", "جديد", "قديم", "كبير", "صغير", "سعيد", "فرح", "مبروك", "ألف",
        "كل", "عام", "وأنتم", "بخير", "رمضان", "كريم", "عيد", "نعم", "لا",
        "طيب", "تمام", "حاضر", "أكيد", "ممكن", "طبعاً", "موافق", "آسف", "عذراً",
        "بأس", "مشكلة", "حل", "فكرة", "مشروع", "عمل", "دراسة", "جامعة", "مدرسة", "بيت",
        "منزل", "سيارة", "طريق", "وصلت", "في", "الطريق", "انتظرني", "دقائق", "ساعة", "وقت",
        "قهوة", "شاي", "ماء", "طعام", "غداء", "عشاء", "فطور", "لذيذ", "صحة", "عافية",
        "لوحة", "مفاتيح", "ذكية", "تطبيق", "أندرويد", "هاتف", "رسالة", "اتصال", "صور", "فيديو",
        "موسيقى", "كتاب", "قراءة", "كتابة", "ترجمة", "مساعدة", "إعدادات", "تحديث", "حفظ", "إرسال",
        "أحبك", "اشتقت", "لك", "كثيراً", "يسعدك", "يوفقك", "يعطيك", "العافية", "تسلم",
        "يسلمو", "هلا", "والله", "أهلين", "منور", "يا", "غالي", "عيوني", "قلبي", "روحي",
        "حسناً", "لماذا", "متى", "أين", "ماذا", "هل", "أنا", "أنت", "نحن", "هم", "هذا", "هذه",
        "البرنامج", "الكيبورد", "الجهاز", "الشاشة", "الصوت", "الخط", "الحافظة", "ممتازة", "بسرعة"
    )

    private val autoReplaceMap = mapOf(
        "teh" to "the",
        "hte" to "the",
        "adn" to "and",
        "taht" to "that",
        "wiht" to "with",
        "dont" to "don't",
        "cant" to "can't",
        "wont" to "won't",
        "im" to "I'm",
        "ive" to "I've",
        "youre" to "you're",
        "thats" to "that's",
        "recieve" to "receive",
        "seperate" to "separate",
        "definately" to "definitely",
        "السلامم" to "السلام",
        "مرحباا" to "مرحبا",
        "شكراا" to "شكراً",
        "انشاء" to "إن شاء"
    )

    private val nextWordEnglish = mapOf(
        "how" to listOf("are", "is", "about"),
        "are" to listOf("you", "we", "they"),
        "good" to listOf("morning", "evening", "luck"),
        "thank" to listOf("you", "you!", "God"),
        "on" to listOf("my", "the", "time"),
        "my" to listOf("way", "friend", "phone"),
        "i" to listOf("am", "will", "love"),
        "see" to listOf("you", "that", "later"),
        "let's" to listOf("go", "meet", "start")
    )

    private val nextWordArabic = mapOf(
        "السلام" to listOf("عليكم", "عليكم ورحمة الله"),
        "عليكم" to listOf("ورحمة", "السلام", "جميعاً"),
        "كيف" to listOf("حالك", "الحال", "الأخبار"),
        "صباح" to listOf("الخير", "النور", "الورد"),
        "مساء" to listOf("الخير", "النور", "الفل"),
        "الحمد" to listOf("لله", "لله دائماً"),
        "إن" to listOf("شاء الله", "كان"),
        "شاء" to listOf("الله", "الله قريباً"),
        "يعطيك" to listOf("العافية", "الصحة"),
        "جزاك" to listOf("الله خيراً", "الله كل خير"),
        "كل" to listOf("عام", "خير", "شيء")
    )

    private val commonTlds = listOf(
        ".com", ".net", ".org", ".io", ".app", ".dev", ".ai", ".me",
        ".co.uk", ".co", ".info", ".sa", ".ae", ".eg", ".sy", ".de", ".fr"
    )

    private val commonEmailDomains = listOf(
        "gmail.com", "outlook.com", "hotmail.com", "yahoo.com", "icloud.com", "proton.me"
    )

    fun isUrlInput(inputType: Int, imeOptions: Int): Boolean {
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val actionId = imeOptions and EditorInfo.IME_MASK_ACTION
        return variation == InputType.TYPE_TEXT_VARIATION_URI ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT ||
            actionId == EditorInfo.IME_ACTION_GO
    }

    fun isEmailInput(inputType: Int): Boolean {
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
    }

    fun extractLastWord(text: String): String {
        if (text.isEmpty() || text[text.lastIndex].isWhitespace()) return ""
        var end = text.length
        var start = end - 1
        while (start >= 0 && !text[start].isWhitespace()) {
            start--
        }
        return text.substring(start + 1, end)
    }

    fun isSmartHelperToken(token: String): Boolean {
        return token in setOf(
            "/", "//", ":", "://", "?", "&", "=", "@", ".", "_", "-",
            "https://", "http://", "www.", ".com", ".net", ".org", ".io",
            ".app", ".dev", ".ai", ".me", ".co.uk", ".co", ".info",
            ".sa", ".ae", ".eg", ".sy", ".de", ".fr", "8080"
        ) || commonEmailDomains.contains(token)
    }

    fun urlAndEmailSuggestions(
        currentToken: String,
        isUrlField: Boolean = false,
        isEmailField: Boolean = false
    ): List<SmartSuggestion> {
        val raw = currentToken.trim()
        val lower = raw.lowercase()

        // Never hijack Arabic prose unless the token already has URL/email syntax
        val hasArabic = raw.any { it in '\u0600'..'\u06FF' }
        val hasSyntax = raw.contains('/') || raw.contains(':') || raw.contains('@') || raw.contains('?') || raw.contains('&')
        if (hasArabic && !hasSyntax) return emptyList()

        // 1. Empty token inside explicit URL or Email field
        if (raw.isEmpty()) {
            return when {
                isEmailField -> listOf(
                    SmartSuggestion("@", "@", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("gmail.com", "gmail.com", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion(".com", ".com", isSymbolHelper = true, addTrailingSpace = false)
                )
                isUrlField -> listOf(
                    SmartSuggestion("https://", "https://", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("www.", "www.", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false)
                )
                else -> emptyList()
            }
        }

        // 2. Email context (contains '@' or inside email field)
        if (lower.contains('@')) {
            val afterAt = lower.substringAfterLast('@')
            if (afterAt.isEmpty()) {
                return commonEmailDomains.take(3).map {
                    SmartSuggestion(it, it, isSymbolHelper = true, addTrailingSpace = false)
                }
            }
            if (!afterAt.contains('.')) {
                val matches = commonEmailDomains.filter { it.startsWith(afterAt) && it != afterAt }
                if (matches.isNotEmpty()) {
                    return matches.take(3).map {
                        SmartSuggestion(it, it, replaceChars = afterAt.length, isSymbolHelper = true, addTrailingSpace = false)
                    }
                }
                return listOf(
                    SmartSuggestion(".com", ".com", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion(".net", ".net", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion(".org", ".org", isSymbolHelper = true, addTrailingSpace = false)
                )
            }
            if (afterAt.endsWith('.')) {
                return listOf(".com", ".net", ".org").map {
                    SmartSuggestion(it, it, replaceChars = 1, isSymbolHelper = true, addTrailingSpace = false)
                }
            }
            val dotPart = afterAt.substringAfterLast('.')
            val tldMatches = commonTlds.filter { it.removePrefix(".").startsWith(dotPart) && it.removePrefix(".") != dotPart }
            if (tldMatches.isNotEmpty()) {
                return tldMatches.take(3).map {
                    SmartSuggestion(it, it, replaceChars = dotPart.length + 1, isSymbolHelper = true, addTrailingSpace = false)
                }
            }
            return emptyList()
        }

        if (isEmailField && !lower.contains('@')) {
            return listOf(
                SmartSuggestion("@", "@", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(".", ".", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("_", "_", isSymbolHelper = true, addTrailingSpace = false)
            )
        }

        // 3. Query string context (after '?')
        if (lower.contains('?')) {
            return listOf(
                SmartSuggestion("&", "&", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("=", "=", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false)
            )
        }

        // 4. Protocol / slash / colon progression
        if (lower == "http" || lower == "https" || lower == "ftp") {
            return listOf(
                SmartSuggestion("://", "://", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(":", ":", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false)
            )
        }
        if ((isUrlField && lower in listOf("h", "ht", "htt")) || lower in listOf("ht", "htt")) {
            return listOf(
                SmartSuggestion("https://", "https://", replaceChars = raw.length, isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("http://", "http://", replaceChars = raw.length, isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("www.", "www.", replaceChars = raw.length, isSymbolHelper = true, addTrailingSpace = false)
            )
        }
        if (lower.endsWith("://")) {
            return listOf(
                SmartSuggestion("www.", "www.", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(":", ":", isSymbolHelper = true, addTrailingSpace = false)
            )
        }
        if (lower.endsWith(":/")) {
            return listOf(
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("www.", "/www.", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(":", ":", isSymbolHelper = true, addTrailingSpace = false)
            )
        }
        if (lower.endsWith(":")) {
            return if (lower == "http:" || lower == "https:" || lower == "ftp:") {
                listOf(
                    SmartSuggestion("//", "//", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("www.", "//www.", isSymbolHelper = true, addTrailingSpace = false)
                )
            } else {
                listOf(
                    SmartSuggestion("8080", "8080", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                    SmartSuggestion("//", "//", isSymbolHelper = true, addTrailingSpace = false)
                )
            }
        }
        if (lower == "www") {
            return listOf(
                SmartSuggestion(".", ".", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(".com", ".com", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false)
            )
        }
        if (isUrlField && (lower == "w" || lower == "ww")) {
            return listOf(
                SmartSuggestion("www.", "www.", replaceChars = raw.length, isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("https://", "https://", replaceChars = raw.length, isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false)
            )
        }

        // 5. After stripping scheme, inspect host vs path
        val afterScheme = if (lower.contains("://")) lower.substringAfter("://") else lower
        val hasPathSlash = afterScheme.contains('/')
        val looksLikeUrl = isUrlField ||
            lower.contains("://") ||
            lower.startsWith("www.") ||
            hasPathSlash ||
            (afterScheme.contains('.') && afterScheme.all { it.isLetterOrDigit() || it in ".-_:/" })

        if (hasPathSlash) {
            return listOf(
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("?", "?", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(":", ":", isSymbolHelper = true, addTrailingSpace = false)
            )
        }

        if (looksLikeUrl && afterScheme.endsWith('.')) {
            return listOf(".com", ".net", ".org").map {
                SmartSuggestion(it, it, replaceChars = 1, isSymbolHelper = true, addTrailingSpace = false)
            }
        }

        // Partial TLD completion (e.g., "google.c" -> ".com", "site.o" -> ".org")
        if (looksLikeUrl && afterScheme.contains('.')) {
            val hostWithoutWww = afterScheme.removePrefix("www.")
            if (hostWithoutWww.contains('.')) {
                val afterLastDot = hostWithoutWww.substringAfterLast('.')
                val alreadyFullTld = commonTlds.any { it.removePrefix(".") == afterLastDot }
                if (alreadyFullTld || hostWithoutWww.contains(':')) {
                    return listOf(
                        SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                        SmartSuggestion(":", ":", isSymbolHelper = true, addTrailingSpace = false),
                        SmartSuggestion("?", "?", isSymbolHelper = true, addTrailingSpace = false)
                    )
                }
                val tldMatches = commonTlds.filter {
                    it.removePrefix(".").startsWith(afterLastDot) && it.removePrefix(".") != afterLastDot
                }
                if (tldMatches.isNotEmpty()) {
                    return tldMatches.take(2).map {
                        SmartSuggestion(it, it, replaceChars = afterLastDot.length + 1, isSymbolHelper = true, addTrailingSpace = false)
                    } + SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false)
                }
            }
        }

        // Plain domain stem inside explicit URL field (e.g., "google", "openai")
        if (isUrlField && afterScheme.isNotEmpty() && afterScheme.all { it.isLetterOrDigit() || it == '-' || it == '_' }) {
            return listOf(
                SmartSuggestion(".com", ".com", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion("/", "/", isSymbolHelper = true, addTrailingSpace = false),
                SmartSuggestion(":", ":", isSymbolHelper = true, addTrailingSpace = false)
            )
        }

        return emptyList()
    }

    fun resolveSmartSuggestion(
        label: String,
        currentToken: String,
        isUrlField: Boolean = false,
        isEmailField: Boolean = false
    ): SmartSuggestion? {
        return urlAndEmailSuggestions(currentToken, isUrlField, isEmailField)
            .firstOrNull { it.label == label }
    }

    fun suggestions(
        currentWord: String,
        previousWord: String,
        language: KeyboardLanguage,
        shortcuts: List<TextShortcut>,
        predictiveEnabled: Boolean,
        isUrlField: Boolean = false,
        isEmailField: Boolean = false
    ): List<String> {
        if (!predictiveEnabled) return emptyList()
        val trimmed = currentWord.trim()

        // Pro Feature: Context-aware URL / Email helper suggestions (/, :, ://, https://, www., .com, ?, &, @)
        val smartUrlSuggestions = urlAndEmailSuggestions(trimmed, isUrlField, isEmailField)
        if (smartUrlSuggestions.isNotEmpty()) {
            return smartUrlSuggestions.map { it.label }.take(3)
        }

        // Pro Feature: Inline Quick Math Calculator (e.g., "25*4=" -> "100")
        val mathResult = evaluateInlineMath(trimmed)
        if (mathResult != null) {
            return listOf(mathResult, "$trimmed$mathResult")
        }

        val shortcutMatches = shortcuts
            .filter { trimmed.isNotEmpty() && it.shortcut.equals(trimmed, ignoreCase = true) }
            .map { it.expansion }

        if (trimmed.isEmpty()) {
            val prev = previousWord.trim().lowercase()
            val next = if (language == KeyboardLanguage.ARABIC) {
                nextWordArabic[prev] ?: listOf("السلام", "مرحبا", "شكراً")
            } else {
                nextWordEnglish[prev] ?: listOf("I", "The", "Hello")
            }
            return next.take(3)
        }

        val dict = if (language == KeyboardLanguage.ARABIC) arabicDictionary else englishDictionary
        val normTrimmed = normalizeForMatch(trimmed, language)
        val prefixMatches = dict.filter {
            val normWord = normalizeForMatch(it, language)
            normWord.startsWith(normTrimmed) && !it.equals(trimmed, ignoreCase = true)
        }
        val containsMatches = if (prefixMatches.size < 3) {
            dict.filter {
                val normWord = normalizeForMatch(it, language)
                !normWord.startsWith(normTrimmed) && normWord.contains(normTrimmed)
            }
        } else emptyList()

        return (shortcutMatches + prefixMatches + containsMatches).distinct().take(3)
    }

    /**
     * Decodes a list of letter keys visited during a glide / swipe-to-type gesture into top word candidates.
     */
    fun decodeSwipe(
        visitedKeys: List<String>,
        language: KeyboardLanguage
    ): List<String> {
        val rawTrace = visitedKeys
            .flatMap { it.toList() }
            .map { ch ->
                val s = ch.toString()
                normalizeForMatch(s, language).firstOrNull() ?: ch.lowercaseChar()
            }
            .fold(mutableListOf<Char>()) { acc, c ->
                if (acc.lastOrNull() != c && (c.isLetter() || c == 'ء')) acc.add(c)
                acc
            }

        if (rawTrace.size < 2) return emptyList()

        val firstChar = rawTrace.first()
        val lastChar = rawTrace.last()
        val traceStr = rawTrace.joinToString("")
        val dict = if (language == KeyboardLanguage.ARABIC) arabicDictionary else englishDictionary

        val scored = dict.distinct().mapNotNull { candidate ->
            val normWord = normalizeForMatch(candidate, language)
                .filter { it.isLetter() || it == 'ء' }
            if (normWord.length < 2) return@mapNotNull null

            val wordFirst = normWord.first()
            val wordLast = normWord.last()

            // First key can differ by at most one intermediate neighbor, last key similarly
            val firstMatchesExact = wordFirst == firstChar
            val firstMatchesNear = firstMatchesExact || (rawTrace.size > 2 && wordFirst == rawTrace[1])
            val lastMatchesExact = wordLast == lastChar
            val lastMatchesNear = lastMatchesExact || (rawTrace.size > 2 && wordLast == rawTrace[rawTrace.lastIndex - 1])

            if (!firstMatchesNear || !lastMatchesNear) return@mapNotNull null

            // Check if candidate's normalized letters form a subsequence of the swiped trace
            var tIdx = 0
            var matched = 0
            for (ch in normWord) {
                val found = traceStr.indexOf(ch, startIndex = tIdx)
                if (found >= 0) {
                    matched++
                    tIdx = found // allow double-letter words on same key without consuming extra trace pos
                }
            }

            if (matched < normWord.length) {
                // Allow near-miss for longer words (>=4 chars with at most 1 missed internal char)
                if (normWord.length < 4 || matched < normWord.length - 1) return@mapNotNull null
            }

            var score = matched * 20
            if (firstMatchesExact) score += 35
            if (lastMatchesExact) score += 35
            if (matched == normWord.length) score += 25
            // Prefer words whose length closely fits the number of distinct key stops in trace
            val lengthDiff = abs(normWord.length - rawTrace.size)
            score -= lengthDiff * 6
            // Bonus if all letters of trace are tightly utilized
            if (rawTrace.size <= normWord.length + 2) score += 10

            candidate to score
        }.sortedByDescending { it.second }

        val topMatches = scored.map { it.first }.distinct().take(3)
        return if (topMatches.isNotEmpty()) {
            topMatches
        } else {
            // Clean compact fallback if user swiped a proper noun / rare word
            listOf(rawTrace.take(4).joinToString(""))
        }
    }

    private fun normalizeForMatch(input: String, language: KeyboardLanguage): String {
        if (language != KeyboardLanguage.ARABIC) return input.lowercase()
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                '\u064B', '\u064C', '\u064D', '\u064E', '\u064F', '\u0650', '\u0651', '\u0652', '\u0640' -> Unit
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun evaluateInlineMath(expr: String): String? {
        if (!expr.endsWith("=") || expr.length < 4) return null
        val body = expr.dropLast(1).trim()
        val match = Regex("^(-?\\d+(?:\\.\\d+)?)\\s*([+\\-*/×÷])\\s*(-?\\d+(?:\\.\\d+)?)$").find(body)
            ?: return null
        val a = match.groupValues[1].toDoubleOrNull() ?: return null
        val op = match.groupValues[2]
        val b = match.groupValues[3].toDoubleOrNull() ?: return null
        val res = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*", "×" -> a * b
            "/", "÷" -> if (b != 0.0) a / b else return null
            else -> return null
        }
        return if (res % 1.0 == 0.0) {
            res.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", res).trimEnd('0').trimEnd('.')
        }
    }

    fun autoCorrect(word: String, shortcuts: List<TextShortcut>, autoReplaceEnabled: Boolean): String? {
        val clean = word.trim()
        val shortcut = shortcuts.firstOrNull { it.shortcut.equals(clean, ignoreCase = true) }
        if (shortcut != null) return shortcut.expansion
        if (!autoReplaceEnabled) return null
        return autoReplaceMap[clean.lowercase()]
    }
}
