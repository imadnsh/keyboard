package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class ApkExtractResult(
    val fileName: String,
    val displayPath: String,
    val sizeBytes: Long,
    val uri: Uri?
) {
    val formattedSizeMb: String
        get() = String.format(Locale.US, "%.2f MB", sizeBytes / (1024.0 * 1024.0))
}

object ApkExtractor {

    suspend fun extractToDownloads(context: Context): Result<ApkExtractResult> = withContext(Dispatchers.IO) {
        runCatching {
            val appCtx = context.applicationContext
            val pm = appCtx.packageManager
            val appInfo = pm.getApplicationInfo(appCtx.packageName, 0)
            val sourceApk = File(appInfo.sourceDir)
            require(sourceApk.exists() && sourceApk.canRead()) {
                "Unable to access installed APK file."
            }

            val pkgInfo = pm.getPackageInfo(appCtx.packageName, 0)
            val rawVersion = pkgInfo.versionName ?: "1.0"
            val safeVersion = rawVersion.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val baseFileName = "SmartKey_v${safeVersion}.apk"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = appCtx.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, baseFileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }

                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create APK entry in Download folder.")

                try {
                    var copiedBytes = 0L
                    resolver.openOutputStream(uri)?.use { out ->
                        sourceApk.inputStream().use { input ->
                            copiedBytes = input.copyTo(out, bufferSize = 64 * 1024)
                            out.flush()
                        }
                    } ?: error("Unable to open Download stream for writing.")

                    val publishValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    resolver.update(uri, publishValues, null, null)

                    val actualName = queryDisplayName(appCtx, uri) ?: baseFileName
                    ApkExtractResult(
                        fileName = actualName,
                        displayPath = "/sdcard/Download/$actualName",
                        sizeBytes = if (copiedBytes > 0L) copiedBytes else sourceApk.length(),
                        uri = uri
                    )
                } catch (t: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw t
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }
                val outFile = File(downloadsDir, baseFileName)
                sourceApk.inputStream().use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                        output.flush()
                    }
                }
                MediaScannerConnection.scanFile(
                    appCtx,
                    arrayOf(outFile.absolutePath),
                    arrayOf("application/vnd.android.package-archive"),
                    null
                )
                ApkExtractResult(
                    fileName = outFile.name,
                    displayPath = "/sdcard/Download/${outFile.name}",
                    sizeBytes = outFile.length(),
                    uri = Uri.fromFile(outFile)
                )
            }
        }
    }

    fun buildShareIntent(result: ApkExtractResult): Intent? {
        val uri = result.uri ?: return null
        if (uri.scheme != "content") return null
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, result.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else null
        }
    }.getOrNull()
}
