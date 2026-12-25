package com.example.data

import android.content.Context
import android.graphics.Typeface
import android.util.Log
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "IosEmojiFontManager"

sealed interface IosEmojiFontState {
    data object NotInstalled : IosEmojiFontState
    data class Downloading(
        val progress: Float,
        val downloadedMb: Float,
        val totalMb: Float
    ) : IosEmojiFontState
    data class Ready(val sizeMb: Float, val verifiedSafe: Boolean = true) : IosEmojiFontState
    data class Error(val message: String) : IosEmojiFontState
}

object IosEmojiFontManager {

    private const val FONT_SOURCE_URL = "https://raw.githubusercontent.com/aboaljoodx/ios-emoji-font/main/Emoji_under_25MB.ttf"
    private const val FONT_DIR = "fonts"
    private const val FONT_FILE_NAME = "smartkey_emoji_pack.ttf"
    private const val MIN_VALID_BYTES = 1_000_000L
    private const val MAX_VALID_BYTES = 28L * 1024L * 1024L

    private val _state = MutableStateFlow<IosEmojiFontState>(IosEmojiFontState.NotInstalled)
    val state: StateFlow<IosEmojiFontState> = _state.asStateFlow()

    private val _fontFamily = MutableStateFlow<FontFamily?>(null)
    val fontFamily: StateFlow<FontFamily?> = _fontFamily.asStateFlow()

    private fun getFontFile(context: Context): File {
        val dir = File(context.applicationContext.filesDir, FONT_DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, FONT_FILE_NAME)
    }

    /**
     * Strict static TrueType / OpenType SFNT header & table directory check.
     * Ensures the file is purely a valid font resource (not HTML, APK, DEX, ZIP, or executable).
     */
    fun verifySafeTrueTypeFont(file: File): Boolean {
        if (!file.exists() || !file.isFile) return false
        val len = file.length()
        if (len !in MIN_VALID_BYTES..MAX_VALID_BYTES) return false

        return try {
            RandomAccessFile(file, "r").use { raf ->
                val header = ByteArray(12)
                if (raf.read(header) != 12) return false

                val b0 = header[0].toInt() and 0xFF
                val b1 = header[1].toInt() and 0xFF
                val b2 = header[2].toInt() and 0xFF
                val b3 = header[3].toInt() and 0xFF
                val tag = String(header, 0, 4, Charsets.US_ASCII)

                val isTtfVersion = b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00
                val isValidSfnt = isTtfVersion || tag == "true" || tag == "OTTO" || tag == "ttcf"
                if (!isValidSfnt) return false

                if (tag == "ttcf") {
                    return len >= 32
                }

                val numTables = ((header[4].toInt() and 0xFF) shl 8) or (header[5].toInt() and 0xFF)
                if (numTables !in 4..128) return false

                val dirBytesSize = numTables * 16
                if (12L + dirBytesSize > len) return false

                val dirBytes = ByteArray(dirBytesSize)
                raf.readFully(dirBytes)

                val tables = HashSet<String>(numTables)
                for (i in 0 until numTables) {
                    val off = i * 16
                    val tableName = String(dirBytes, off, 4, Charsets.US_ASCII)
                    val tableOffset = readUInt32(dirBytes, off + 8)
                    val tableLength = readUInt32(dirBytes, off + 12)
                    if (tableOffset < 12L || tableOffset + tableLength > len) {
                        return false
                    }
                    tables.add(tableName)
                }

                // Must contain core TrueType tables and an emoji/glyph payload table
                val hasCore = "head" in tables && "cmap" in tables && "hhea" in tables && "maxp" in tables
                val hasGlyphOrEmoji = "sbix" in tables || "CBDT" in tables || "COLR" in tables || "glyf" in tables || "CFF " in tables
                hasCore && hasGlyphOrEmoji
            }
        } catch (e: Exception) {
            Log.w(TAG, "TTF security verification failed", e)
            false
        }
    }

    private fun readUInt32(buf: ByteArray, idx: Int): Long {
        return ((buf[idx].toLong() and 0xFF) shl 24) or
            ((buf[idx + 1].toLong() and 0xFF) shl 16) or
            ((buf[idx + 2].toLong() and 0xFF) shl 8) or
            (buf[idx + 3].toLong() and 0xFF)
    }

    fun ensureLoaded(context: Context): Boolean {
        val file = getFontFile(context)
        if (!file.exists() || !verifySafeTrueTypeFont(file)) {
            if (file.exists()) {
                runCatching { file.delete() }
            }
            if (_state.value !is IosEmojiFontState.Downloading) {
                _state.value = IosEmojiFontState.NotInstalled
                _fontFamily.value = null
            }
            return false
        }
        if (_fontFamily.value != null && _state.value is IosEmojiFontState.Ready) {
            return true
        }
        return try {
            val tf = Typeface.createFromFile(file)
            _fontFamily.value = FontFamily(tf)
            _state.value = IosEmojiFontState.Ready(
                sizeMb = file.length() / (1024f * 1024f),
                verifiedSafe = true
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load verified emoji font", e)
            _fontFamily.value = null
            _state.value = IosEmojiFontState.Error("تعذر تشغيل ملف الخط")
            false
        }
    }

    suspend fun downloadFont(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (_state.value is IosEmojiFontState.Downloading) return@withContext false
        val appCtx = context.applicationContext
        val targetFile = getFontFile(appCtx)
        val tmpFile = File(targetFile.parentFile, "$FONT_FILE_NAME.tmp")
        var conn: HttpURLConnection? = null
        try {
            if (!FONT_SOURCE_URL.startsWith("https://")) {
                _state.value = IosEmojiFontState.Error("الاتصال غير آمن")
                return@withContext false
            }
            _state.value = IosEmojiFontState.Downloading(0f, 0f, 0f)
            conn = (URL(FONT_SOURCE_URL).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 20_000
                readTimeout = 30_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SmartKey-Android")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                _state.value = IosEmojiFontState.Error("تعذر الاتصال حالياً (HTTP $code)")
                return@withContext false
            }
            val totalBytes = conn.contentLengthLong.coerceAtLeast(0L)
            if (totalBytes > MAX_VALID_BYTES) {
                _state.value = IosEmojiFontState.Error("حجم الملف يتجاوز الحد الآمن")
                return@withContext false
            }

            var downloaded = 0L
            var lastEmit = 0L
            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        downloaded += read
                        if (downloaded > MAX_VALID_BYTES) {
                            throw SecurityException("Font exceeded safe size cap")
                        }
                        output.write(buffer, 0, read)
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 120L) {
                            lastEmit = now
                            val pct = if (totalBytes > 0L) (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
                            _state.value = IosEmojiFontState.Downloading(
                                progress = pct,
                                downloadedMb = downloaded / (1024f * 1024f),
                                totalMb = if (totalBytes > 0L) totalBytes / (1024f * 1024f) else 0f
                            )
                        }
                    }
                }
            }

            if (!verifySafeTrueTypeFont(tmpFile)) {
                runCatching { tmpFile.delete() }
                _state.value = IosEmojiFontState.Error("فشل فحص الأمان: الملف ليس خط TTF صالحاً")
                return@withContext false
            }

            // Pre-verify Typeface creation before promoting temp file
            val parsedTf = runCatching { Typeface.createFromFile(tmpFile) }.getOrNull()
            if (parsedTf == null) {
                runCatching { tmpFile.delete() }
                _state.value = IosEmojiFontState.Error("ملف الخط غير متوافق مع النظام")
                return@withContext false
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.copyTo(targetFile, overwrite = true)
                tmpFile.delete()
            }
            val ok = ensureLoaded(appCtx)
            if (!ok) {
                _state.value = IosEmojiFontState.Error("تعذر تفعيل الخط المحمّل")
            }
            ok
        } catch (e: Exception) {
            Log.w(TAG, "iOS emoji font download/verify failed", e)
            runCatching { tmpFile.delete() }
            _state.value = IosEmojiFontState.Error("تحقق من اتصال الإنترنت ثم أعد المحاولة")
            false
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    fun deleteFont(context: Context) {
        val f = getFontFile(context)
        runCatching { f.delete() }
        _fontFamily.value = null
        _state.value = IosEmojiFontState.NotInstalled
    }
}
