package com.tradevision.ai.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Downscales wide / zoomed-out trading screenshots just enough to stay within
 * multimodal API limits while keeping Y-axis labels legible.
 */
object ImageProcessor {

    private const val MAX_ANALYSIS_DIMENSION = 2400
    private const val MAX_PREVIEW_DIMENSION = 900

    /** Decodes, rotates (EXIF) and normalises a gallery/camera/share URI. */
    fun decodeSource(context: Context, uri: Uri): Bitmap? = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return null

        val exif = runCatching { ExifInterface(ByteArrayInputStream(bytes)) }.getOrNull()
        val rotation = when (
            exif?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeStream(ByteArrayInputStream(bytes), null, bounds)

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        // Power-of-two sample first (memory efficient), then exact scale.
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_ANALYSIS_DIMENSION * 2) {
            sample *= 2
        }

        val decoded = BitmapFactory.decodeStream(
            ByteArrayInputStream(bytes),
            null,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null

        val scale = min(
            1f,
            MAX_ANALYSIS_DIMENSION.toFloat() / max(decoded.width, decoded.height)
        )
        val step1 = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                max(1, (decoded.width * scale).toInt()),
                max(1, (decoded.height * scale).toInt()),
                true
            ).also { if (it !== decoded) decoded.recycle() }
        } else decoded

        if (rotation == 0f) return step1

        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(step1, 0, 0, step1.width, step1.height, matrix, true)
        if (rotated !== step1) step1.recycle()
        rotated
    }.getOrNull()

    /** Small decorated bitmap for preview / history thumbnails. */
    fun decodePreview(path: String, maxDimension: Int = MAX_PREVIEW_DIMENSION): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > maxDimension * 2) sample *= 2

        val decoded = BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null

        val scale = min(1f, maxDimension.toFloat() / max(decoded.width, decoded.height))
        if (scale >= 1f) decoded else Bitmap.createScaledBitmap(
            decoded,
            max(1, (decoded.width * scale).toInt()),
            max(1, (decoded.height * scale).toInt()),
            true
        )
    }.getOrNull()

    fun toBase64(bitmap: Bitmap): String {
        val bytes = java.io.ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            out.toByteArray()
        }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
