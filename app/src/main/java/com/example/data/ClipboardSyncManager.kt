package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "ClipboardSyncManager"
private const val MEDIA_DIR = "clipboard_media"
private const val SYNC_PREFS = "smartkey_clip_sync"
private const val KEY_LAST_SIG = "last_clip_sig"
private const val KEY_RECENT_SIGS = "recent_clip_sigs"
private const val MAX_RECENT_SIGS = 24
private const val MAX_CLIPBOARD_ITEMS = 40

object ClipboardSyncManager {

    private val syncMutex = Mutex()

    private fun getMediaDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, MEDIA_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun loadRecentSigs(prefs: android.content.SharedPreferences): MutableList<String> {
        val raw = prefs.getString(KEY_RECENT_SIGS, null).orEmpty()
        if (raw.isBlank()) return mutableListOf()
        return raw.split('\n').filter { it.isNotBlank() }.toMutableList()
    }

    private fun recordSig(prefs: android.content.SharedPreferences, sig: String) {
        val list = loadRecentSigs(prefs)
        list.remove(sig)
        list.add(0, sig)
        val trimmed = list.take(MAX_RECENT_SIGS)
        prefs.edit()
            .putString(KEY_LAST_SIG, sig)
            .putString(KEY_RECENT_SIGS, trimmed.joinToString("\n"))
            .apply()
    }

    fun clearLastSyncSignature(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_LAST_SIG).apply()
    }

    suspend fun syncFromSystemClipboard(
        context: Context,
        repository: KeyboardSettingsRepository,
        saveImages: Boolean = true
    ): ClipboardEntry? = syncMutex.withLock {
        withContext(Dispatchers.IO) {
            val appCtx = context.applicationContext
            val cm = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return@withContext null
            var clip = runCatching { cm.primaryClip }.getOrNull()
            if (clip == null || clip.itemCount <= 0) {
                delay(80L)
                clip = runCatching { cm.primaryClip }.getOrNull()
            }
            if (clip == null || clip.itemCount <= 0) return@withContext null

            val prefs = appCtx.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            val lastSig = prefs.getString(KEY_LAST_SIG, null)
            val newEntries = mutableListOf<ClipboardEntry>()
            val desc = clip.description
            val ownAuthority = "${appCtx.packageName}.fileprovider"

            val descLooksLikeImage = desc != null && (
                desc.hasMimeType("image/*") ||
                    desc.hasMimeType("image/png") ||
                    desc.hasMimeType("image/jpeg") ||
                    desc.hasMimeType("image/webp") ||
                    desc.hasMimeType("image/heic") ||
                    desc.hasMimeType("image/heif")
                )

            for (i in 0 until clip.itemCount.coerceAtMost(5)) {
                val item = clip.getItemAt(i)
                val uri = item.uri

                // Never re-import images we just copied out of SmartKey ourselves
                if (uri != null && uri.authority == ownAuthority) {
                    continue
                }

                val mimeType = uri?.let { runCatching { appCtx.contentResolver.getType(it) }.getOrNull() }
                val uriLooksLikeImage = uri != null && (
                    mimeType?.startsWith("image/") == true ||
                        descLooksLikeImage ||
                        uri.toString().contains("screenshot", ignoreCase = true) ||
                        uri.toString().contains("images/media", ignoreCase = true)
                    )

                if (uriLooksLikeImage && saveImages && uri != null) {
                    // Retry once after short delay because Android/Samsung may notify before PNG flushes
                    var saved = saveUriImageToVault(appCtx, uri)
                    if (saved == null) {
                        delay(350L)
                        saved = saveUriImageToVault(appCtx, uri)
                    }
                    if (saved != null) {
                        val (file, hash) = saved
                        val sig = "img:$hash"
                        if (lastSig != sig) {
                            val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                            newEntries.add(
                                ClipboardEntry(
                                    id = UUID.randomUUID().toString(),
                                    text = "لقطة شاشة • $stamp",
                                    isPinned = false,
                                    timestampMs = System.currentTimeMillis(),
                                    imagePath = file.absolutePath
                                )
                            )
                            recordSig(prefs, sig)
                        }
                        continue
                    }
                }

                // Fallback: check raw text (supports Chrome, web browsers, long passages up to 50k chars)
                val rawText = runCatching {
                    val direct = item.text?.toString()
                    if (!direct.isNullOrBlank()) {
                        direct
                    } else {
                        item.coerceToText(appCtx)?.toString()
                            ?: item.htmlText?.let {
                                android.text.Html.fromHtml(it, android.text.Html.FROM_HTML_MODE_LEGACY).toString()
                            }
                    }
                }.getOrNull()?.trim()

                if (!rawText.isNullOrEmpty() && rawText.length <= 50_000) {
                    // Ignore bare content:// URIs if we failed to decode them as images
                    if (uriLooksLikeImage && rawText.startsWith("content://")) continue
                    val sig = "txt:${sha256(rawText.toByteArray()).take(24)}"
                    if (lastSig != sig) {
                        newEntries.add(
                            ClipboardEntry(
                                id = UUID.randomUUID().toString(),
                                text = rawText,
                                isPinned = false,
                                timestampMs = System.currentTimeMillis(),
                                imagePath = null
                            )
                        )
                        recordSig(prefs, sig)
                    }
                }
            }

            if (newEntries.isNotEmpty()) {
                mergeEntries(repository, newEntries)
                newEntries.firstOrNull()
            } else {
                null
            }
        }
    }

    suspend fun importMediaUris(
        context: Context,
        uris: List<Uri>,
        repository: KeyboardSettingsRepository
    ): Int = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext 0
        val appCtx = context.applicationContext
        val entries = mutableListOf<ClipboardEntry>()
        val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        uris.take(10).forEach { uri ->
            val saved = saveUriImageToVault(appCtx, uri)
            if (saved != null) {
                entries.add(
                    ClipboardEntry(
                        id = UUID.randomUUID().toString(),
                        text = "لقطة شاشة • $stamp",
                        isPinned = false,
                        timestampMs = System.currentTimeMillis(),
                        imagePath = saved.first.absolutePath
                    )
                )
            }
        }
        if (entries.isNotEmpty()) {
            mergeEntries(repository, entries)
        }
        entries.size
    }

    private suspend fun mergeEntries(
        repository: KeyboardSettingsRepository,
        incoming: List<ClipboardEntry>
    ) {
        repository.updateSettings { s ->
            val topExisting = s.clipboardItems.firstOrNull()
            val incomingEntry = incoming.firstOrNull()
            if (incomingEntry != null && topExisting != null && isSameEntry(topExisting, incomingEntry)) {
                return@updateSettings s
            }
            val pinned = s.clipboardItems.filter { it.isPinned }
            val unpinned = s.clipboardItems.filterNot { it.isPinned }
            val dedupIncoming = incoming.filter { inc ->
                pinned.none { isSameEntry(it, inc) }
            }
            val filteredExistingUnpinned = unpinned.filter { old ->
                dedupIncoming.none { inc -> isSameEntry(old, inc) }
            }
            val merged = (pinned + dedupIncoming + filteredExistingUnpinned).take(MAX_CLIPBOARD_ITEMS)
            s.copy(clipboardItems = merged)
        }
    }

    private fun isSameEntry(a: ClipboardEntry, b: ClipboardEntry): Boolean {
        if (a.imagePath != null || b.imagePath != null) {
            return a.imagePath == b.imagePath
        }
        return a.text == b.text
    }

    private fun readImageBytes(context: Context, uri: Uri): ByteArray? {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                if (bytes.isNotEmpty()) return bytes
            }
        }
        runCatching {
            context.contentResolver.openTypedAssetFileDescriptor(uri, "image/*", null)?.use { afd ->
                afd.createInputStream()?.use { stream ->
                    val bytes = stream.readBytes()
                    if (bytes.isNotEmpty()) return bytes
                }
            }
        }
        return null
    }

    private fun saveUriImageToVault(context: Context, uri: Uri): Pair<File, String>? {
        return try {
            val bytes = readImageBytes(context, uri) ?: return null
            if (bytes.isEmpty()) return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null

            val digest = sha256(bytes).take(16)
            val target = File(getMediaDir(context), "shot_$digest.jpg")
            if (!target.exists()) {
                val maxDim = maxOf(opts.outWidth, opts.outHeight).coerceAtLeast(1)
                val sample = if (maxDim > 1280) (maxDim / 1280).coerceAtLeast(1) else 1
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp: Bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
                FileOutputStream(target).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                bmp.recycle()
            }
            target to digest
        } catch (e: Exception) {
            Log.w(TAG, "Unable to read clipboard image URI: $uri", e)
            null
        }
    }

    fun getContentUriForImage(context: Context, imagePath: String): Uri? {
        return try {
            val file = File(imagePath)
            if (!file.exists()) return null
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get FileProvider URI for $imagePath", e)
            null
        }
    }

    fun copyImageToSystemClipboard(context: Context, imagePath: String): Boolean {
        val uri = getContentUriForImage(context, imagePath) ?: return false
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        val name = File(imagePath).name
        if (name.startsWith("shot_") && name.endsWith(".jpg")) {
            val digest = name.removePrefix("shot_").removeSuffix(".jpg")
            val prefs = context.applicationContext.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            recordSig(prefs, "img:$digest")
        }
        cm.setPrimaryClip(ClipData.newUri(context.contentResolver, "SmartKey Screenshot", uri))
        return true
    }

    fun copyTextToSystemClipboard(context: Context, text: String): Boolean {
        if (text.isBlank()) return false
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        val prefs = context.applicationContext.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        recordSig(prefs, "txt:${sha256(text.toByteArray()).take(24)}")
        cm.setPrimaryClip(ClipData.newPlainText("SmartKey Clipboard", text))
        return true
    }

    private fun sha256(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
