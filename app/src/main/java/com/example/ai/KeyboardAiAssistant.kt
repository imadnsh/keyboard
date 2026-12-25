package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "KeyboardAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class WritingAssistStyle(val label: String, val instruction: String) {
    FIX_GRAMMAR("Spelling and grammar", "Fix spelling, punctuation, and grammar while keeping the original language (English or Arabic) and meaning. Return only the corrected text."),
    PROFESSIONAL("Professional", "Rewrite the text in a clear, polite, professional tone in the same language (English or Arabic). Return only the rewritten text."),
    CASUAL("Casual", "Rewrite the text in a warm, friendly, natural casual tone in the same language (English or Arabic). Return only the rewritten text."),
    POLITE("Polite", "Rewrite the text to sound extra respectful, courteous, and considerate in the same language (English or Arabic). Return only the rewritten text."),
    CONCISE("Concise", "Rewrite the text to be shorter, clearer, and straight to the point without losing meaning, in the same language (English or Arabic). Return only the rewritten text."),
    EMOJIFY("Add emojis", "Enhance the text with fitting, expressive emojis while keeping the original message and language (English or Arabic). Return only the enhanced text."),
    SUMMARISE("Summarise", "Summarise the key points concisely in the same language (English or Arabic). Return only the summary."),
    BULLET_POINT("Bullet point", "Convert this text into clean, easy-to-scan bullet points in the same language (English or Arabic). Return only the bullet points."),
    TABLE("Table", "Organize the key details of this text into a clean, readable text table format in the same language (English or Arabic). Return only the formatted table."),
    COMPOSER("Composer", "Compose a complete, natural message based on the user's request/topic in the requested language (or matching the prompt's language). Return only the composed message.")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

sealed interface SuggestedRepliesUiState {
    data object Idle : SuggestedRepliesUiState
    data object Loading : SuggestedRepliesUiState
    data class Success(val replies: List<String>) : SuggestedRepliesUiState
    data class Error(val message: String) : SuggestedRepliesUiState
}

enum class AutoPilotVibe(
    val displayName: String,
    val emoji: String,
    val isCrazy: Boolean,
    val promptDirective: String
) {
    SMART("ذكي", "🎯", false, "Smart, natural, context-aware, and balanced."),
    SHORT("مختصر", "⚡", false, "Ultra-concise, crisp, one short sentence max."),
    FORMAL("رسمي", "💼", false, "Respectful, polished, polite, and professional."),
    WARM("لطيف", "💙", false, "Warm, friendly, caring, and approachable."),
    HYPE("ناري", "🔥", true, "High-energy, hyped, enthusiastic, group-chat fire energy with fitting emojis."),
    SAVAGE("قصف خفيف", "😈", true, "Playful witty comeback / friendly roast, clever and funny without being cruel or hateful."),
    POETIC("درامي", "🎭", true, "Over-the-top dramatic, cinematic, witty storytelling flair with expressive emojis."),
    MEME("طقطقة", "🤪", true, "Meme-y, chaotic funny friend vibe, punchy humor and unexpected comedic twist.");

    companion object {
        fun normalVibes(): List<AutoPilotVibe> = entries.filter { !it.isCrazy }
        fun crazyVibes(): List<AutoPilotVibe> = entries.filter { it.isCrazy }
        fun fromStored(name: String, isCrazy: Boolean): AutoPilotVibe =
            runCatching { valueOf(name) }.getOrNull()?.takeIf { it.isCrazy == isCrazy }
                ?: if (isCrazy) HYPE else SMART
    }
}

enum class AutoPilotDialect(val displayName: String, val directive: String) {
    AUTO("تلقائي", "Match the exact language and dialect of the incoming message (English or Arabic)."),
    LEVANTINE("شامي", "Write in natural, smooth Levantine Arabic (لهجة شامية طبيعية وخفيفة)."),
    GULF("خليجي", "Write in natural, friendly Gulf Arabic (لهجة خليجية لطيفة)."),
    MSA("فصحى", "Write in clear, modern standard Arabic (عربية فصحى حديثة وبسيطة)."),
    ENGLISH("EN", "Write in natural modern English.");

    companion object {
        fun fromStored(name: String): AutoPilotDialect =
            runCatching { valueOf(name) }.getOrDefault(AUTO)
    }
}

sealed interface AutoPilotUiState {
    data object Idle : AutoPilotUiState
    data class Scanning(
        val isCrazy: Boolean,
        val vibe: AutoPilotVibe,
        val sourceMessage: String
    ) : AutoPilotUiState
    data class Streaming(
        val text: String,
        val isCrazy: Boolean,
        val vibe: AutoPilotVibe,
        val sourceMessage: String
    ) : AutoPilotUiState
    data class DraftReady(
        val text: String,
        val isCrazy: Boolean,
        val vibe: AutoPilotVibe,
        val sourceMessage: String
    ) : AutoPilotUiState
    data class Error(
        val message: String,
        val isCrazy: Boolean
    ) : AutoPilotUiState
}

class KeyboardAiAssistant {

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createTextModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createTextModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val creativeSchema = Schema.obj(
        properties = mapOf(
            "pairs" to Schema.array(
                items = Schema.string(description = "A creative 2-to-3 emoji combo sticker pair"),
                description = "List of 8 creative emoji pairs matching the mood or topic"
            ),
            "caption" to Schema.string(description = "A short playful caption in the user's language")
        )
    )

    private fun createCreativeConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = creativeSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryCreativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createCreativeConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackCreativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createCreativeConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val suggestedRepliesSchema = Schema.obj(
        properties = mapOf(
            "replies" to Schema.array(
                items = Schema.string(description = "A concise, natural suggested reply message"),
                description = "Exactly 3 distinct, natural reply options matching the incoming message language"
            )
        )
    )

    private fun createRepliesConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = suggestedRepliesSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryRepliesModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createRepliesConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackRepliesModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createRepliesConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamWritingAssist(
        text: String,
        style: WritingAssistStyle,
        persona: String = "Neon",
        screenContext: String = ""
    ): Flow<AiUiState> = flow {
        emit(AiUiState.Loading)
        val personaNote = if (persona == "Helium") {
            "Assistant style: crisp, fast, and direct."
        } else {
            "Assistant style: thoughtful, natural, and polished."
        }
        val contextBlock = if (screenContext.isNotBlank()) {
            "\n\n[Visible Screen Context (for full situational understanding — reply naturally in the user's or screen's language when relevant)]\n$screenContext"
        } else ""
        val prompt = "${style.instruction}\n$personaNote$contextBlock\n\nTarget Text / Request:\n$text"
        val primary = if (persona == "Helium") fallbackModel else primaryModel
        val fallback = if (persona == "Helium") primaryModel else fallbackModel
        try {
            val result = runWithFallback(primary = primary, fallback = fallback) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(AiUiState.Streaming(accumulated.toString().trim()))
                    }
                }
                accumulated.toString().trim()
            }
            if (result.isNotBlank()) {
                emit(AiUiState.Success(result))
            } else {
                emit(AiUiState.Error("Writing assist returned an empty response."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Writing assist timed out", e)
            emit(AiUiState.Error("Writing assist timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Writing assist failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "Writing assist failed."))
        }
    }

    fun streamTranslation(
        text: String,
        sourceLang: String,
        targetLang: String
    ): Flow<AiUiState> = flow {
        emit(AiUiState.Loading)
        val srcDirective = if (sourceLang == "Auto") "the detected language" else sourceLang
        val prompt = "Translate the following text from $srcDirective to $targetLang naturally and accurately. Return only the translated text with no quotes or extra explanation.\n\nText:\n$text"
        try {
            val result = runWithFallback { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(AiUiState.Streaming(accumulated.toString().trim()))
                    }
                }
                accumulated.toString().trim()
            }
            if (result.isNotBlank()) {
                emit(AiUiState.Success(result))
            } else {
                emit(AiUiState.Error("Translation returned an empty response."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Translation timed out", e)
            emit(AiUiState.Error("Translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Translation failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "Translation failed."))
        }
    }

    suspend fun recognizeHandwriting(bitmap: Bitmap, languageHint: String): AiUiState {
        return try {
            val prompt = content {
                image(bitmap)
                text(
                    "Read the handwritten word or letter in this image (language hint: $languageHint, supports English and Arabic). Return ONLY the recognized text with no commentary."
                )
            }
            val text = runWithFallback { model ->
                model.generateContent(prompt).text.orEmpty().trim()
            }
            if (text.isNotBlank()) {
                AiUiState.Success(text)
            } else {
                AiUiState.Error("Could not recognize handwriting. Try writing more clearly.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Handwriting recognition timed out", e)
            AiUiState.Error("Handwriting recognition timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Handwriting recognition failed", e)
            AiUiState.Error(e.localizedMessage ?: "Handwriting recognition failed.")
        }
    }

    suspend fun generateCreativeEmojiPairs(topic: String): Result<Pair<List<String>, String>> {
        return try {
            val jsonString = runWithFallback(
                primary = primaryCreativeModel,
                fallback = fallbackCreativeModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(
                    "Generate 8 creative, expressive 2-to-3 emoji combo sticker pairs and a short playful caption for the mood or topic: \"$topic\"."
                ).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            val obj = JSONObject(jsonString)
            val arr = obj.getJSONArray("pairs")
            val pairs = (0 until arr.length()).map { arr.getString(it) }
            val caption = obj.optString("caption", "")
            Result.success(pairs to caption)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Creative emoji pairs failed", e)
            Result.failure(e)
        }
    }

    private fun buildAutoPilotPrompt(
        incomingMessage: String,
        persona: String,
        isCrazy: Boolean,
        vibe: AutoPilotVibe,
        dialect: AutoPilotDialect,
        chaosLevel: Int,
        quickIntent: String,
        variationSalt: Int,
        conversationContext: List<String> = emptyList(),
        appLabel: String = "",
        chatTitle: String = "",
        screenSummary: String = "",
        userDraft: String = ""
    ): String {
        val personaLine = if (persona == "Helium") {
            "Persona: Helium — ultra-fast, punchy, razor-sharp, no filler."
        } else {
            "Persona: Neon — charismatic, natural, expressive, human-like."
        }
        val modeLine = if (isCrazy) {
            val energy = when (chaosLevel.coerceIn(1, 3)) {
                1 -> "Mild spicy fun — lively, witty, 1-2 fitting emojis."
                2 -> "High-energy chaotic group-chat star — bold humor, unforgettable phrasing, 2-4 expressive emojis."
                else -> "MAXIMUM unhinged hilarious energy — wildly creative, dramatic comedic twist, punchy emojis, still completely safe and friendly."
            }
            "MODE: CRAZY AUTO PILOT 🔥. $energy"
        } else {
            "MODE: SMART AUTO PILOT ✈️. Calm, helpful, believable real-person text reply."
        }
        val appHeaderLine = listOfNotNull(
            appLabel.takeIf { it.isNotBlank() }?.let { "Active App: $it" },
            chatTitle.takeIf { it.isNotBlank() }?.let { "Header / Contact / Page: $it" }
        ).joinToString(" | ")
        val intentLine = if (quickIntent.isNotBlank()) "User intent/direction: $quickIntent." else ""
        val altLine = if (variationSalt > 0) "Give a fresh, completely different phrasing variation (#${variationSalt + 1})." else ""
        val threadBlock = if (conversationContext.isNotEmpty()) {
            val formatted = conversationContext.takeLast(14).joinToString("\n")
            "\nRecent conversation thread (who said what):\n$formatted\n"
        } else ""
        val screenBlock = if (screenSummary.isNotBlank()) {
            "\nVisible screen snapshot:\n${screenSummary.take(1800)}\n"
        } else ""
        val draftBlock = if (userDraft.isNotBlank()) {
            "\nUser's partial text currently in the input box (continue, refine, or adapt if relevant):\n\"${userDraft.take(350)}\"\n"
        } else ""

        return """
            $personaLine
            $modeLine
            ${if (appHeaderLine.isNotBlank()) appHeaderLine else ""}
            Vibe: ${vibe.promptDirective}
            Language/Dialect: ${dialect.directive}
            $intentLine
            $altLine
            Rules:
            - Write ONLY the reply/text itself (no quotes, no labels, no sender prefix, no explanation).
            - Understand whether the screen shows a chat conversation, email, social post/comment, or browser/search page, and respond naturally to fit that exact context.
            - Keep it concise and natural (1-2 short sentences unless dramatic vibe calls for slightly more punch).
            $screenBlock$threadBlock$draftBlock
            Target message / screen focus to respond to:
            "$incomingMessage"
        """.trimIndent()
    }

    fun streamAutoPilotReply(
        incomingMessage: String,
        persona: String = "Neon",
        isCrazy: Boolean = false,
        vibe: AutoPilotVibe = if (isCrazy) AutoPilotVibe.HYPE else AutoPilotVibe.SMART,
        dialect: AutoPilotDialect = AutoPilotDialect.AUTO,
        chaosLevel: Int = 2,
        quickIntent: String = "",
        variationSalt: Int = 0,
        conversationContext: List<String> = emptyList(),
        appLabel: String = "",
        chatTitle: String = "",
        screenSummary: String = "",
        userDraft: String = ""
    ): Flow<AutoPilotUiState> = flow {
        val trimmed = incomingMessage.trim().ifBlank { "مرحباً! كيف الحال؟" }
        emit(AutoPilotUiState.Scanning(isCrazy = isCrazy, vibe = vibe, sourceMessage = trimmed))
        val prompt = buildAutoPilotPrompt(
            incomingMessage = trimmed,
            persona = persona,
            isCrazy = isCrazy,
            vibe = vibe,
            dialect = dialect,
            chaosLevel = chaosLevel,
            quickIntent = quickIntent,
            variationSalt = variationSalt,
            conversationContext = conversationContext,
            appLabel = appLabel,
            chatTitle = chatTitle,
            screenSummary = screenSummary,
            userDraft = userDraft
        )
        val primary = if (persona == "Helium" || (!isCrazy && vibe == AutoPilotVibe.SHORT)) fallbackModel else primaryModel
        val fallback = if (primary === fallbackModel) primaryModel else fallbackModel
        try {
            val result = runWithFallback(primary = primary, fallback = fallback) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        val partial = accumulated.toString().trim().removeSurrounding("\"")
                        if (partial.isNotEmpty()) {
                            emit(
                                AutoPilotUiState.Streaming(
                                    text = partial,
                                    isCrazy = isCrazy,
                                    vibe = vibe,
                                    sourceMessage = trimmed
                                )
                            )
                        }
                    }
                }
                accumulated.toString().trim().removeSurrounding("\"")
            }
            if (result.isNotBlank()) {
                emit(
                    AutoPilotUiState.DraftReady(
                        text = result,
                        isCrazy = isCrazy,
                        vibe = vibe,
                        sourceMessage = trimmed
                    )
                )
            } else {
                emit(AutoPilotUiState.Error("Empty reply returned. Try again.", isCrazy))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Auto pilot stream timed out", e)
            emit(AutoPilotUiState.Error("Timed out. Tap retry.", isCrazy))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Auto pilot stream failed", e)
            emit(AutoPilotUiState.Error(e.localizedMessage ?: "Auto Pilot failed.", isCrazy))
        }
    }

    suspend fun generateAutoPilotReply(
        incomingMessage: String,
        persona: String,
        isCrazy: Boolean,
        vibe: AutoPilotVibe = if (isCrazy) AutoPilotVibe.HYPE else AutoPilotVibe.SMART,
        dialect: AutoPilotDialect = AutoPilotDialect.AUTO,
        chaosLevel: Int = 2,
        quickIntent: String = "",
        variationSalt: Int = 0
    ): Result<String> {
        return try {
            val prompt = buildAutoPilotPrompt(
                incomingMessage = incomingMessage.ifBlank { "Hello!" },
                persona = persona,
                isCrazy = isCrazy,
                vibe = vibe,
                dialect = dialect,
                chaosLevel = chaosLevel,
                quickIntent = quickIntent,
                variationSalt = variationSalt
            )
            val reply = runWithFallback(
                primary = if (persona == "Helium") fallbackModel else primaryModel,
                fallback = fallbackModel
            ) { model ->
                model.generateContent(prompt).text.orEmpty().trim().removeSurrounding("\"")
            }
            if (reply.isNotBlank()) {
                Result.success(reply)
            } else {
                Result.failure(IllegalStateException("Empty auto pilot reply"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Auto pilot failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateSuggestedReplies(
        incomingMessage: String,
        persona: String = "Neon",
        screenContext: String = "",
        appLabel: String = "",
        chatTitle: String = ""
    ): SuggestedRepliesUiState {
        return try {
            val toneHint = if (persona == "Helium") {
                "Keep replies quick, crisp, and practical."
            } else {
                "Make replies warm, natural, and varied (one short affirmative, one friendly/engaging, one polite/thoughtful)."
            }
            val meta = listOfNotNull(
                appLabel.takeIf { it.isNotBlank() }?.let { "App: $it" },
                chatTitle.takeIf { it.isNotBlank() }?.let { "Contact/Title: $it" }
            ).joinToString(" | ")
            val ctxBlock = if (screenContext.isNotBlank()) {
                "\nVisible screen/thread context:\n${screenContext.take(1500)}\n"
            } else ""
            val primary = if (persona == "Helium") fallbackRepliesModel else primaryRepliesModel
            val fallback = if (persona == "Helium") primaryRepliesModel else fallbackRepliesModel
            val jsonString = runWithFallback(primary = primary, fallback = fallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(
                    "Generate exactly 3 distinct, natural reply suggestions to the message/content below in the SAME language/dialect (English or Arabic). $toneHint\n$meta$ctxBlock\nTarget message:\n\"$incomingMessage\""
                ).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            val obj = JSONObject(jsonString)
            val arr = obj.getJSONArray("replies")
            val replies = (0 until arr.length())
                .map { arr.getString(it).trim() }
                .filter { it.isNotEmpty() }
                .take(4)
            if (replies.isNotEmpty()) {
                SuggestedRepliesUiState.Success(replies)
            } else {
                SuggestedRepliesUiState.Error("No reply suggestions returned. Try again.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Suggested replies timed out", e)
            SuggestedRepliesUiState.Error("Timed out generating replies. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Suggested replies failed", e)
            SuggestedRepliesUiState.Error(e.localizedMessage ?: "Could not generate suggested replies.")
        }
    }

    suspend fun testAiConnection(): Result<String> {
        val started = System.currentTimeMillis()
        return try {
            val reply = runWithFallback(
                primary = fallbackModel,
                fallback = primaryModel
            ) { model ->
                model.generateContent("Reply with OK").text.orEmpty().trim()
            }
            val elapsed = System.currentTimeMillis() - started
            if (reply.isNotBlank()) {
                Result.success("متصل بنجاح (${elapsed}ms): $reply")
            } else {
                Result.failure(IllegalStateException("Empty AI response"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI connection check failed", e)
            Result.failure(e)
        }
    }
}
