package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.util.ArrayDeque
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val TAG = "StickerRepository"
private const val STICKERS_DIR = "stickers_media"
private const val MAX_STICKER_DIM = 512

data class CustomSticker(
    val id: String,
    val filePath: String,
    val createdAt: Long
)

enum class StickerCutoutMode(val labelAr: String, val labelEn: String) {
    AUTO_CUTOUT("قص ذكي", "Auto Cutout"),
    ORIGINAL("الأصل", "Original"),
    ROUNDED("مربع ناعم", "Rounded"),
    CIRCLE("دائري", "Circle")
}

object StickerRepository {

    private val _stickers = MutableStateFlow<List<CustomSticker>>(emptyList())
    val stickers: StateFlow<List<CustomSticker>> = _stickers.asStateFlow()

    private fun getStickersDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, STICKERS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun reload(context: Context): List<CustomSticker> {
        val dir = getStickersDir(context)
        val list = dir.listFiles()
            ?.filter { it.isFile && (it.extension.equals("png", true) || it.extension.equals("webp", true)) }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                CustomSticker(
                    id = it.nameWithoutExtension,
                    filePath = it.absolutePath,
                    createdAt = it.lastModified()
                )
            }
            .orEmpty()
        _stickers.value = list
        return list
    }

    suspend fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int = 720): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                        decoder.isMutableRequired = true
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val largest = maxOf(info.size.width, info.size.height).coerceAtLeast(1)
                        if (largest > maxDim) {
                            val scale = maxDim.toFloat() / largest.toFloat()
                            decoder.setTargetSize(
                                (info.size.width * scale).toInt().coerceAtLeast(1),
                                (info.size.height * scale).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                } else {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, bounds)
                    }
                    val largest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                    var sample = 1
                    while (largest / sample > maxDim) sample *= 2
                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, opts)
                    }
                }
                raw?.copy(Bitmap.Config.ARGB_8888, true)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to decode sticker bitmap from $uri", e)
                null
            }
        }

    fun hasMeaningfulTransparency(bitmap: Bitmap): Boolean {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return false
        val stepX = (w / 16).coerceAtLeast(1)
        val stepY = (h / 16).coerceAtLeast(1)
        var transparentCount = 0
        var total = 0
        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                if (Color.alpha(bitmap.getPixel(x, y)) < 200) {
                    transparentCount++
                }
                total++
                x += stepX
            }
            y += stepY
        }
        return total > 0 && transparentCount.toFloat() / total.toFloat() >= 0.08f
    }

    suspend fun buildStickerPreview(
        source: Bitmap,
        mode: StickerCutoutMode,
        addWhiteOutline: Boolean
    ): Pair<Bitmap, Boolean> = withContext(Dispatchers.Default) {
        val alreadyTransparent = hasMeaningfulTransparency(source)
        var usedSmartAiCutout = false

        val cutout: Bitmap = when (mode) {
            StickerCutoutMode.ORIGINAL -> source.copy(Bitmap.Config.ARGB_8888, false)
            StickerCutoutMode.CIRCLE -> cropShapeBitmap(source, isCircle = true)
            StickerCutoutMode.ROUNDED -> cropShapeBitmap(source, isCircle = false)
            StickerCutoutMode.AUTO_CUTOUT -> {
                if (alreadyTransparent) {
                    usedSmartAiCutout = true
                    source.copy(Bitmap.Config.ARGB_8888, false)
                } else {
                    val mlResult = tryMlKitSubjectCutout(source)
                    if (mlResult != null) {
                        usedSmartAiCutout = true
                        mlResult
                    } else {
                        edgeFloodCutoutFallback(source)
                    }
                }
            }
        }

        val trimmed = trimTransparentBounds(cutout)
        if (trimmed !== cutout && cutout !== source) cutout.recycle()

        val scaled = scaleToMaxDim(trimmed, if (addWhiteOutline) MAX_STICKER_DIM - 32 else MAX_STICKER_DIM)
        if (scaled !== trimmed && trimmed !== source) trimmed.recycle()

        val finalBmp = if (addWhiteOutline) {
            addWhiteStickerOutline(scaled, strokePx = 14)
        } else {
            scaled
        }
        if (finalBmp !== scaled && scaled !== source) scaled.recycle()

        finalBmp to usedSmartAiCutout
    }

    private suspend fun tryMlKitSubjectCutout(source: Bitmap): Bitmap? {
        return withTimeoutOrNull(7_000L) {
            suspendCancellableCoroutine { cont ->
                try {
                    val options = SubjectSegmenterOptions.Builder()
                        .enableForegroundBitmap()
                        .build()
                    val segmenter = SubjectSegmentation.getClient(options)
                    val input = InputImage.fromBitmap(source, 0)
                    segmenter.process(input)
                        .addOnSuccessListener { result ->
                            val fg = result.foregroundBitmap
                            segmenter.close()
                            if (fg != null && hasMeaningfulTransparency(fg)) {
                                if (cont.isActive) cont.resume(fg)
                            } else {
                                if (cont.isActive) cont.resume(null)
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.w(TAG, "ML Kit subject cutout unavailable, falling back", e)
                            segmenter.close()
                            if (cont.isActive) cont.resume(null)
                        }
                } catch (e: Exception) {
                    Log.w(TAG, "ML Kit subject cutout error, falling back", e)
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    /**
     * Fast border-connected color flood-fill background remover used only when
     * ML Kit Subject Segmentation isn't downloaded yet on the device.
     */
    private fun edgeFloodCutoutFallback(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val pixels = IntArray(w * h)
        out.getPixels(pixels, 0, w, 0, 0, w, h)

        val visited = BooleanArray(w * h)
        val queue = ArrayDeque<Int>()

        fun seed(x: Int, y: Int) {
            val idx = y * w + x
            if (!visited[idx]) {
                visited[idx] = true
                queue.add(idx)
            }
        }

        // Seed along all 4 outer edges
        for (x in 0 until w) {
            seed(x, 0)
            seed(x, h - 1)
        }
        for (y in 0 until h) {
            seed(0, y)
            seed(w - 1, y)
        }

        // Average corner colors to detect uniform background reference
        val corners = listOf(
            pixels[0],
            pixels[w - 1],
            pixels[(h - 1) * w],
            pixels[(h - 1) * w + (w - 1)]
        )
        val refR = corners.map { Color.red(it) }.average().toInt()
        val refG = corners.map { Color.green(it) }.average().toInt()
        val refB = corners.map { Color.blue(it) }.average().toInt()
        val threshold = 48

        var removed = 0
        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            val c = pixels[idx]
            val dr = abs(Color.red(c) - refR)
            val dg = abs(Color.green(c) - refG)
            val db = abs(Color.blue(c) - refB)
            val dist = (dr + dg + db) / 3
            if (dist <= threshold) {
                pixels[idx] = Color.TRANSPARENT
                removed++
                val x = idx % w
                val y = idx / w
                if (x > 0 && !visited[idx - 1]) { visited[idx - 1] = true; queue.add(idx - 1) }
                if (x < w - 1 && !visited[idx + 1]) { visited[idx + 1] = true; queue.add(idx + 1) }
                if (y > 0 && !visited[idx - w]) { visited[idx - w] = true; queue.add(idx - w) }
                if (y < h - 1 && !visited[idx + w]) { visited[idx + w] = true; queue.add(idx + w) }
            }
        }

        // Safety guard: if flood fill wiped almost nothing or almost everything, keep original
        val ratio = removed.toFloat() / (w * h).toFloat().coerceAtLeast(1f)
        if (ratio !in 0.05f..0.92f) {
            out.recycle()
            return cropShapeBitmap(source, isCircle = false)
        }

        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun cropShapeBitmap(source: Bitmap, isCircle: Boolean): Bitmap {
        val size = min(source.width, source.height).coerceAtLeast(1)
        val left = (source.width - size) / 2
        val top = (source.height - size) / 2
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val path = Path()
        val rect = RectF(0f, 0f, size.toFloat(), size.toFloat())
        if (isCircle) {
            path.addOval(rect, Path.Direction.CW)
        } else {
            val radius = size * 0.22f
            path.addRoundRect(rect, radius, radius, Path.Direction.CW)
        }
        canvas.clipPath(path)
        canvas.drawBitmap(source, Rect(left, top, left + size, top + size), rect, paint)
        return output
    }

    private fun trimTransparentBounds(bitmap: Bitmap): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                if (Color.alpha(pixels[rowOffset + x]) > 20) {
                    if (x < minX) minX = x
                    if (y < minY) minY = y
                    if (x > maxX) maxX = x
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX <= minX || maxY <= minY) return bitmap
        val pad = 4
        val left = (minX - pad).coerceAtLeast(0)
        val top = (minY - pad).coerceAtLeast(0)
        val right = (maxX + pad).coerceAtMost(w - 1)
        val bottom = (maxY + pad).coerceAtMost(h - 1)
        val cropW = (right - left + 1).coerceAtLeast(1)
        val cropH = (bottom - top + 1).coerceAtLeast(1)
        if (cropW >= w - 4 && cropH >= h - 4) return bitmap
        return Bitmap.createBitmap(bitmap, left, top, cropW, cropH)
    }

    private fun scaleToMaxDim(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)
        if (largest <= maxDim) return bitmap
        val scale = maxDim.toFloat() / largest.toFloat()
        val newW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val newH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun addWhiteStickerOutline(subject: Bitmap, strokePx: Int): Bitmap {
        val margin = strokePx + 4
        val outW = subject.width + margin * 2
        val outH = subject.height + margin * 2
        val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // Draw white silhouette around a 16-angle ring for a crisp Samsung/WhatsApp sticker outline
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)
        }
        val steps = 16
        for (i in 0 until steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val dx = (cos(angle) * strokePx).toFloat()
            val dy = (sin(angle) * strokePx).toFloat()
            canvas.drawBitmap(subject, margin + dx, margin + dy, outlinePaint)
        }
        // Fill inner ring slightly so thin edges stay solid white
        for (i in 0 until 8) {
            val angle = (2.0 * Math.PI * i) / 8
            val dx = (cos(angle) * strokePx * 0.55f).toFloat()
            val dy = (sin(angle) * strokePx * 0.55f).toFloat()
            canvas.drawBitmap(subject, margin + dx, margin + dy, outlinePaint)
        }
        canvas.drawBitmap(subject, margin.toFloat(), margin.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG))
        return out
    }

    suspend fun saveStickerBitmap(context: Context, bitmap: Bitmap): CustomSticker? =
        withContext(Dispatchers.IO) {
            try {
                val dir = getStickersDir(context)
                val fileName = "stk_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.png"
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                val entry = CustomSticker(
                    id = file.nameWithoutExtension,
                    filePath = file.absolutePath,
                    createdAt = file.lastModified()
                )
                reload(context)
                entry
            } catch (e: Exception) {
                Log.w(TAG, "Failed to save sticker", e)
                null
            }
        }

    suspend fun quickImportUris(
        context: Context,
        uris: List<Uri>,
        mode: StickerCutoutMode = StickerCutoutMode.AUTO_CUTOUT,
        addWhiteOutline: Boolean = true
    ): Int = withContext(Dispatchers.IO) {
        var count = 0
        uris.take(15).forEach { uri ->
            val src = decodeScaledBitmap(context, uri) ?: return@forEach
            val (finalBmp, _) = buildStickerPreview(src, mode, addWhiteOutline)
            if (saveStickerBitmap(context, finalBmp) != null) {
                count++
            }
            if (finalBmp !== src) finalBmp.recycle()
            src.recycle()
        }
        count
    }

    fun deleteSticker(context: Context, sticker: CustomSticker) {
        runCatching { File(sticker.filePath).delete() }
        reload(context)
    }

    fun getContentUriForSticker(context: Context, filePath: String): Uri? {
        return try {
            val file = File(filePath)
            if (!file.exists()) return null
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get FileProvider URI for sticker $filePath", e)
            null
        }
    }

    fun copyStickerToSystemClipboard(context: Context, filePath: String): Boolean {
        val uri = getContentUriForSticker(context, filePath) ?: return false
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        cm.setPrimaryClip(ClipData.newUri(context.contentResolver, "SmartKey Sticker", uri))
        return true
    }
}
