package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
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

private const val TAG = "IosEmojiFontManager"

data class DownloadedTtfCandidate(
    val name: String,
    val sizeMb: Float,
    val uri: Uri? = null,
    val file: File? = null
)

sealed interface IosEmojiFontState {
    data object NotInstalled : IosEmojiFontState
    data class Importing(
        val progress: Float,
        val fileName: String = ""
    ) : IosEmojiFontState
    data class Ready(
        val sizeMb: Float,
        val verifiedSafe: Boolean = true,
        val fileName: String = "custom_emoji.ttf"
    ) : IosEmojiFontState
    data class Error(val message: String) : IosEmojiFontState
}

/**
 * Manages user-supplied custom emoji/font .ttf files imported locally from Downloads
 * or the system file picker. Zero external font download URLs are bundled or contacted;
 * every imported .ttf is statically verified (SFNT tables & bounds) before activation.
 */
object IosEmojiFontManager {

    private const val FONT_DIR = "fonts"
    private const val FONT_FILE_NAME = "smartkey_emoji_pack.ttf"
    private const val FONT_META_NAME = "smartkey_emoji_pack.name"
    private const val MIN_VALID_BYTES = 10_000L
    private const val MAX_VALID_BYTES = 60L * 1024L * 1024L

    private val _state = MutableStateFlow<IosEmojiFontState>(IosEmojiFontState.NotInstalled)
    val state: StateFlow<IosEmojiFontState> = _state.asStateFlow()

    private val _fontFamily = MutableStateFlow<FontFamily?>(null)
    val fontFamily: StateFlow<FontFamily?> = _fontFamily.asStateFlow()

    private fun getFontDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, FONT_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getFontFile(context: Context): File = File(getFontDir(context), FONT_FILE_NAME)

    private fun getMetaFile(context: Context): File = File(getFontDir(context), FONT_META_NAME)

    private fun readSavedFontName(context: Context): String {
        val meta = getMetaFile(context)
        return runCatching {
            if (meta.exists()) meta.readText().trim().takeIf { it.isNotEmpty() } else null
        }.getOrNull() ?: "custom_emoji.ttf"
    }

    private fun saveFontName(context: Context, name: String) {
        runCatching {
            getMetaFile(context).writeText(name.trim().ifEmpty { "custom_emoji.ttf" })
        }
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

                val hasCore = "head" in tables && "cmap" in tables && "hhea" in tables && "maxp" in tables
                val hasGlyphOrEmoji = "sbix" in tables ||
                    "CBDT" in tables ||
                    "CBLC" in tables ||
                    "COLR" in tables ||
                    "SVG " in tables ||
                    "glyf" in tables ||
                    "CFF " in tables ||
                    "CFF2" in tables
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
            if (_state.value !is IosEmojiFontState.Importing) {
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
                verifiedSafe = true,
                fileName = readSavedFontName(context)
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load verified custom font", e)
            _fontFamily.value = null
            _state.value = IosEmojiFontState.Error("تعذر تشغيل ملف الخط")
            false
        }
    }

    /**
     * Scans accessible Downloads entries (zero broad storage permissions) for .ttf / .otf files
     * the app can already see without opening the file picker.
     */
    suspend fun scanAccessibleDownloadsTtf(context: Context): List<DownloadedTtfCandidate> = withContext(Dispatchers.IO) {
        val results = mutableListOf<DownloadedTtfCandidate>()
        val seenNames = HashSet<String>()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            runCatching {
                val projection = arrayOf(
                    MediaStore.Downloads._ID,
                    MediaStore.Downloads.DISPLAY_NAME,
                    MediaStore.Downloads.SIZE
                )
                context.applicationContext.contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    null,
                    null,
                    "${MediaStore.Downloads.DATE_MODIFIED} DESC"
                )?.use { cursor ->
                    val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    val nameIdx = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                    while (cursor.moveToNext()) {
                        val name = cursor.getString(nameIdx).orEmpty()
                        val lower = name.lowercase()
                        if (lower.endsWith(".ttf") || lower.endsWith(".otf")) {
                            val id = cursor.getLong(idIdx)
                            val size = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                            val uri = android.content.ContentUris.withAppendedId(
                                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                id
                            )
                            if (seenNames.add(name)) {
                                results.add(
                                    DownloadedTtfCandidate(
                                        name = name,
                                        sizeMb = size / (1024f * 1024f),
                                        uri = uri
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        @Suppress("DEPRECATION")
        runCatching {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            downloadsDir?.listFiles()?.forEach { f ->
                val lower = f.name.lowercase()
                if (f.isFile && f.canRead() && (lower.endsWith(".ttf") || lower.endsWith(".otf"))) {
                    if (seenNames.add(f.name)) {
                        results.add(
                            DownloadedTtfCandidate(
                                name = f.name,
                                sizeMb = f.length() / (1024f * 1024f),
                                file = f
                            )
                        )
                    }
                }
            }
        }

        results
    }

    suspend fun importFontFromCandidate(context: Context, candidate: DownloadedTtfCandidate): Boolean {
        candidate.uri?.let { return importFontFromUri(context, it, candidate.name) }
        candidate.file?.let { return importFontFromFile(context, it) }
        return false
    }

    suspend fun importFontFromFile(context: Context, sourceFile: File): Boolean = withContext(Dispatchers.IO) {
        if (_state.value is IosEmojiFontState.Importing) return@withContext false
        val appCtx = context.applicationContext
        val targetFile = getFontFile(appCtx)
        val tmpFile = File(targetFile.parentFile, "$FONT_FILE_NAME.tmp")
        try {
            val name = sourceFile.name
            _state.value = IosEmojiFontState.Importing(0.1f, name)
            if (!sourceFile.exists() || !sourceFile.canRead()) {
                _state.value = IosEmojiFontState.Error("تعذر قراءة الملف المحدد")
                return@withContext false
            }
            if (sourceFile.length() > MAX_VALID_BYTES) {
                _state.value = IosEmojiFontState.Error("حجم الملف يتجاوز 60 MB")
                return@withContext false
            }
            sourceFile.inputStream().use { input ->
                FileOutputStream(tmpFile).use { output ->
                    input.copyTo(output)
                }
            }
            promoteVerifiedTempFile(appCtx, tmpFile, targetFile, name)
        } catch (e: Exception) {
            Log.w(TAG, "Local file font import failed", e)
            runCatching { tmpFile.delete() }
            _state.value = IosEmojiFontState.Error("تعذر استيراد ملف الخط")
            false
        }
    }

    suspend fun importFontFromUri(
        context: Context,
        uri: Uri,
        fallbackName: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (_state.value is IosEmojiFontState.Importing) return@withContext false
        val appCtx = context.applicationContext
        val targetFile = getFontFile(appCtx)
        val tmpFile = File(targetFile.parentFile, "$FONT_FILE_NAME.tmp")
        try {
            var resolvedName = fallbackName.orEmpty()
            var totalSize = 0L
            appCtx.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nIdx >= 0 && resolvedName.isBlank()) {
                        resolvedName = cursor.getString(nIdx).orEmpty()
                    }
                    if (sIdx >= 0) {
                        totalSize = cursor.getLong(sIdx).coerceAtLeast(0L)
                    }
                }
            }
            if (resolvedName.isBlank()) {
                resolvedName = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "custom_font.ttf" } ?: "custom_font.ttf"
            }

            if (totalSize > MAX_VALID_BYTES) {
                _state.value = IosEmojiFontState.Error("حجم الملف يتجاوز 60 MB")
                return@withContext false
            }

            _state.value = IosEmojiFontState.Importing(0.05f, resolvedName)

            val inputStream = appCtx.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                _state.value = IosEmojiFontState.Error("تعذر فتح الملف المختار")
                return@withContext false
            }

            var copied = 0L
            var lastEmit = 0L
            inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        copied += read
                        if (copied > MAX_VALID_BYTES) {
                            throw SecurityException("Font exceeded safe size cap")
                        }
                        output.write(buffer, 0, read)
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 90L) {
                            lastEmit = now
                            val pct = if (totalSize > 0L) (copied.toFloat() / totalSize.toFloat()).coerceIn(0f, 1f) else 0.5f
                            _state.value = IosEmojiFontState.Importing(pct, resolvedName)
                        }
                    }
                }
            }

            promoteVerifiedTempFile(appCtx, tmpFile, targetFile, resolvedName)
        } catch (e: Exception) {
            Log.w(TAG, "Custom TTF import failed", e)
            runCatching { tmpFile.delete() }
            _state.value = IosEmojiFontState.Error("تعذر قراءة الملف — تأكد أنه بصيغة .ttf أو .otf صالحة")
            false
        }
    }

    private fun promoteVerifiedTempFile(
        appCtx: Context,
        tmpFile: File,
        targetFile: File,
        displayName: String
    ): Boolean {
        if (!verifySafeTrueTypeFont(tmpFile)) {
            runCatching { tmpFile.delete() }
            _state.value = IosEmojiFontState.Error("الملف المختار ليس خط .ttf / .otf صالحاً وآمنًا")
            return false
        }

        val parsedTf = runCatching { Typeface.createFromFile(tmpFile) }.getOrNull()
        if (parsedTf == null) {
            runCatching { tmpFile.delete() }
            _state.value = IosEmojiFontState.Error("ملف الخط غير متوافق مع النظام")
            return false
        }

        if (targetFile.exists()) targetFile.delete()
        if (!tmpFile.renameTo(targetFile)) {
            tmpFile.copyTo(targetFile, overwrite = true)
            tmpFile.delete()
        }
        saveFontName(appCtx, displayName)
        _fontFamily.value = null
        val ok = ensureLoaded(appCtx)
        if (!ok) {
            _state.value = IosEmojiFontState.Error("تعذر تفعيل الخط المضاف")
        }
        return ok
    }

    fun buildOpenDownloadsTtfIntent(): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf(
                    "font/ttf",
                    "font/otf",
                    "application/x-font-ttf",
                    "application/font-sfnt",
                    "application/octet-stream",
                    "*/*"
                )
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                putExtra(
                    DocumentsContract.EXTRA_INITIAL_URI,
                    Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload")
                )
            }
        }
    }

    fun deleteFont(context: Context) {
        runCatching { getFontFile(context).delete() }
        runCatching { getMetaFile(context).delete() }
        _fontFamily.value = null
        _state.value = IosEmojiFontState.NotInstalled
    }
}
