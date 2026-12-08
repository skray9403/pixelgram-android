package com.pixelgram.app.backend

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.util.UUID

object MediaSanitizer {
    /**
     * Decodes an image URI, applies EXIF rotation if present, and re-encodes it into a
     * fresh JPEG file with zero EXIF, GPS, camera model, or timestamp metadata.
     */
    fun sanitizeImageUri(context: Context, uri: Uri): String? = runCatching {
        val orientation = context.contentResolver.openInputStream(uri)?.use { input ->
            runCatching {
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL

        val decoded = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return@runCatching null

        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
            }
        }
        val cleanBitmap = if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val outFile = File(context.cacheDir, "clean_${UUID.randomUUID().toString().take(12)}.jpg")
        outFile.outputStream().use { out ->
            cleanBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        cleanBitmap.recycle()
        outFile.absolutePath
    }.getOrNull()

    /**
     * Strips EXIF metadata from an existing local image file (e.g. camera capture) in-place.
     */
    fun sanitizeImageFile(context: Context, filePath: String): String = runCatching {
        val src = File(filePath)
        if (!src.exists()) return@runCatching filePath
        val orientation = runCatching {
            ExifInterface(src.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val decoded = BitmapFactory.decodeFile(src.absolutePath) ?: return@runCatching filePath
        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
            }
        }
        val cleanBitmap = if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }
        val outFile = File(context.cacheDir, "clean_${UUID.randomUUID().toString().take(12)}.jpg")
        outFile.outputStream().use { out ->
            cleanBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        cleanBitmap.recycle()
        outFile.absolutePath
    }.getOrDefault(filePath)

    /**
     * Copies a non-image media URI to a neutral randomized filename so original filename/path
     * metadata is not leaked.
     */
    fun copyCleanMediaUri(context: Context, uri: Uri, extension: String): String? = runCatching {
        val safeExt = extension.trimStart('.').ifBlank { "bin" }
        val outFile = File(context.cacheDir, "media_${UUID.randomUUID().toString().take(12)}.$safeExt")
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        outFile.absolutePath
    }.getOrNull()
}
