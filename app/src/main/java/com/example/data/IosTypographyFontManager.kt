package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.FileProvider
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

private const val TAG = "IosTypographyFontMgr"

sealed interface IosTypographyFontState {
    data object NotInstalled : IosTypographyFontState
    data class Downloading(
        val progress: Float,
        val stepLabel: String
    ) : IosTypographyFontState
    data class Ready(
        val hasArabic: Boolean,
        val hasLatin: Boolean,
        val totalMb: Float
    ) : IosTypographyFontState
    data class Error(val message: String) : IosTypographyFontState
}

/**
 * Downloads and strictly verifies Apple SF Arabic & SF Pro TrueType/OpenType fonts.
 * Stored inside app-private storage (zero broad storage permissions required),
 * with safe MediaStore/FileProvider export for system-wide font installers on Samsung/Android.
 */
object IosTypographyFontManager {

    private const val SF_ARABIC_URL =
        "https://raw.githubusercontent.com/dpejoh/apple-typography-for-android/main/SFArabic.ttf"
    private const val SF_PRO_PRIMARY_URL =
        "https://raw.githubusercontent.com/sahibjotsaggu/San-Francisco-Pro-Fonts/master/SF-Pro.ttf"
    private const val SF_PRO_FALLBACK_URL =
        "https://raw.githubusercontent.com/sahibjotsaggu/San-Francisco-Pro-Fonts/master/SF-Pro-Text-Regular.otf"

    private const val FONT_DIR = "fonts"
    private const val SF_ARABIC_FILE = "SFArabic.ttf"
    private const val SF_PRO_FILE = "SFPro.ttf"

    private const val MIN_FONT_BYTES = 12_000L
    private const val MAX_FONT_BYTES = 35L * 1024L * 1024L

    private val _state = MutableStateFlow<IosTypographyFontState>(IosTypographyFontState.NotInstalled)
    val state: StateFlow<IosTypographyFontState> = _state.asStateFlow()

    private val _arabicFontFamily = MutableStateFlow<FontFamily?>(null)
    val arabicFontFamily: StateFlow<FontFamily?> = _arabicFontFamily.asStateFlow()

    private val _latinFontFamily = MutableStateFlow<FontFamily?>(null)
    val latinFontFamily: StateFlow<FontFamily?> = _latinFontFamily.asStateFlow()

    private fun getFontDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, FONT_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getArabicFontFile(context: Context): File = File(getFontDir(context), SF_ARABIC_FILE)
    private fun getLatinFontFile(context: Context): File = File(getFontDir(context), SF_PRO_FILE)

    fun verifySafeFontFile(file: File): Boolean {
        if (!file.exists() || !file.isFile) return false
        val len = file.length()
        if (len !in MIN_FONT_BYTES..MAX_FONT_BYTES) return false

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
                if (tag == "ttcf") return len >= 32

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

                val hasCore = "head" in tables && "cmap" in tables && "hhea" in tables && "maxp" in tables
                val hasOutlines = "glyf" in tables || "CFF " in tables || "CFF2" in tables
                hasCore && hasOutlines
            }
        } catch (e: Exception) {
            Log.w(TAG, "SFNT font verification failed", e)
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
        val arabicFile = getArabicFontFile(context)
        val latinFile = getLatinFontFile(context)

        var hasArabic = false
        var hasLatin = false
        var totalBytes = 0L

        if (arabicFile.exists()) {
            if (verifySafeFontFile(arabicFile)) {
                val tf = runCatching { Typeface.createFromFile(arabicFile) }.getOrNull()
                if (tf != null) {
                    _arabicFontFamily.value = FontFamily(tf)
                    hasArabic = true
                    totalBytes += arabicFile.length()
                }
            } else {
                runCatching { arabicFile.delete() }
            }
        }
        if (!hasArabic) _arabicFontFamily.value = null

        if (latinFile.exists()) {
            if (verifySafeFontFile(latinFile)) {
                val tf = runCatching { Typeface.createFromFile(latinFile) }.getOrNull()
                if (tf != null) {
                    _latinFontFamily.value = FontFamily(tf)
                    hasLatin = true
                    totalBytes += latinFile.length()
                }
            } else {
                runCatching { latinFile.delete() }
            }
        }
        if (!hasLatin) _latinFontFamily.value = null

        if (hasArabic || hasLatin) {
            _state.value = IosTypographyFontState.Ready(
                hasArabic = hasArabic,
                hasLatin = hasLatin,
                totalMb = totalBytes / (1024f * 1024f)
            )
            return true
        }
        if (_state.value !is IosTypographyFontState.Downloading) {
            _state.value = IosTypographyFontState.NotInstalled
        }
        return false
    }

    suspend fun downloadFonts(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (_state.value is IosTypographyFontState.Downloading) return@withContext false
        val appCtx = context.applicationContext
        try {
            _state.value = IosTypographyFontState.Downloading(0.05f, "جاري تحميل خط الآيفون العربي...")
            val arabicOk = downloadSingleFont(
                url = SF_ARABIC_URL,
                targetFile = getArabicFontFile(appCtx),
                progressStart = 0.05f,
                progressSpan = 0.45f,
                stepLabel = "جاري تحميل وفحص الخط العربي..."
            )

            _state.value = IosTypographyFontState.Downloading(0.52f, "جاري تحميل خط الآيفون الإنجليزي...")
            var latinOk = downloadSingleFont(
                url = SF_PRO_PRIMARY_URL,
                targetFile = getLatinFontFile(appCtx),
                progressStart = 0.52f,
                progressSpan = 0.45f,
                stepLabel = "جاري تحميل وفحص خط SF Pro..."
            )
            if (!latinOk) {
                latinOk = downloadSingleFont(
                    url = SF_PRO_FALLBACK_URL,
                    targetFile = getLatinFontFile(appCtx),
                    progressStart = 0.52f,
                    progressSpan = 0.45f,
                    stepLabel = "جاري تحميل النسخة المتوافقة..."
                )
            }

            if (!arabicOk && !latinOk) {
                _state.value = IosTypographyFontState.Error("تعذر تحميل ملفات الخط، تحقق من الإنترنت")
                return@withContext false
            }

            val loaded = ensureLoaded(appCtx)
            if (!loaded) {
                _state.value = IosTypographyFontState.Error("تعذر تفعيل حزمة الخطوط")
            }
            loaded
        } catch (e: Exception) {
            Log.w(TAG, "Failed downloading iOS typography pack", e)
            _state.value = IosTypographyFontState.Error("تعذر إتمام التحميل، حاول مجدداً")
            false
        }
    }

    private fun downloadSingleFont(
        url: String,
        targetFile: File,
        progressStart: Float,
        progressSpan: Float,
        stepLabel: String
    ): Boolean {
        if (!url.startsWith("https://")) return false
        val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 20_000
                readTimeout = 30_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SmartKey-Android")
            }
            if (conn.responseCode !in 200..299) return false
            val total = conn.contentLengthLong.coerceAtLeast(0L)
            if (total > MAX_FONT_BYTES) return false

            var downloaded = 0L
            var lastEmit = 0L
            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        downloaded += read
                        if (downloaded > MAX_FONT_BYTES) {
                            throw SecurityException("Font exceeded safe size cap")
                        }
                        output.write(buffer, 0, read)
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 120L) {
                            lastEmit = now
                            val frac = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0.5f
                            _state.value = IosTypographyFontState.Downloading(
                                progress = (progressStart + frac * progressSpan).coerceIn(0f, 0.99f),
                                stepLabel = stepLabel
                            )
                        }
                    }
                }
            }

            if (!verifySafeFontFile(tmpFile)) {
                runCatching { tmpFile.delete() }
                return false
            }
            val tf = runCatching { Typeface.createFromFile(tmpFile) }.getOrNull()
            if (tf == null) {
                runCatching { tmpFile.delete() }
                return false
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.copyTo(targetFile, overwrite = true)
                tmpFile.delete()
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Single font download error for ${targetFile.name}", e)
            runCatching { tmpFile.delete() }
            false
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    /**
     * Exports verified TTF font files to public Downloads/SmartKey Fonts (API 29+ via MediaStore,
     * zero storage permission needed) so Samsung/Android users can apply them system-wide
     * (Instagram, Facebook, Messenger, WhatsApp) via theme/font installers like zFont 3.
     */
    suspend fun exportFontsToDownloads(context: Context): Int = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val sources = listOf(getArabicFontFile(appCtx), getLatinFontFile(appCtx))
            .filter { it.exists() && verifySafeFontFile(it) }
        if (sources.isEmpty()) return@withContext 0

        var savedCount = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = appCtx.contentResolver
            for (src in sources) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, src.name)
                        put(MediaStore.Downloads.MIME_TYPE, "font/ttf")
                        put(
                            MediaStore.Downloads.RELATIVE_PATH,
                            "${Environment.DIRECTORY_DOWNLOADS}/SmartKey Fonts"
                        )
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        resolver.openOutputStream(uri)?.use { out ->
                            src.inputStream().use { input -> input.copyTo(out) }
                        }
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        savedCount++
                    }
                }
            }
        }
        savedCount
    }

    fun buildShareFontsIntent(context: Context): Intent? {
        val appCtx = context.applicationContext
        val authority = "${appCtx.packageName}.fileprovider"
        val uris = ArrayList<Uri>()
        listOf(getArabicFontFile(appCtx), getLatinFontFile(appCtx)).forEach { f ->
            if (f.exists() && verifySafeFontFile(f)) {
                runCatching { FileProvider.getUriForFile(appCtx, authority, f) }.getOrNull()?.let {
                    uris.add(it)
                }
            }
        }
        if (uris.isEmpty()) return null

        return if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "font/ttf"
                putExtra(Intent.EXTRA_STREAM, uris.first())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "font/ttf"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    fun deleteFonts(context: Context) {
        runCatching { getArabicFontFile(context).delete() }
        runCatching { getLatinFontFile(context).delete() }
        _arabicFontFamily.value = null
        _latinFontFamily.value = null
        _state.value = IosTypographyFontState.NotInstalled
    }
}
