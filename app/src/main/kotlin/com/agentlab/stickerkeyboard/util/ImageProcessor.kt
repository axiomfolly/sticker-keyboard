package com.agentlab.stickerkeyboard.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream

object ImageProcessor {

    fun processAndSave(context: Context, uri: Uri, destFile: File): Boolean {
        return try {
            val bitmap = decodeBitmap(context, uri) ?: return false
            val rotated = correctExifRotation(context, uri, bitmap)
            val cropped = centerCrop(rotated, 512, 512)
            saveAsWebP(cropped, destFile)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun decodeBitmap(context: Context, uri: Uri): Bitmap? {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }

    private fun correctExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val rotation = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (e: Exception) {
            0f
        }

        return if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else {
            bitmap
        }
    }

    private fun centerCrop(bitmap: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap {
        val srcWidth = bitmap.width.coerceAtLeast(1)
        val srcHeight = bitmap.height.coerceAtLeast(1)

        val scale = maxOf(
            targetWidth.toFloat() / srcWidth,
            targetHeight.toFloat() / srcHeight
        )

        val scaledWidth = (srcWidth * scale).toInt().coerceAtLeast(1)
        val scaledHeight = (srcHeight * scale).toInt().coerceAtLeast(1)

        val scaled = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)

        val x = ((scaledWidth - targetWidth) / 2).coerceAtLeast(0)
        val y = ((scaledHeight - targetHeight) / 2).coerceAtLeast(0)

        val cropWidth = targetWidth.coerceAtMost(scaledWidth - x)
        val cropHeight = targetHeight.coerceAtMost(scaledHeight - y)

        return Bitmap.createBitmap(scaled, x, y, cropWidth, cropHeight)
    }

    private fun saveAsWebP(bitmap: Bitmap, destFile: File): Boolean {
        destFile.parentFile?.mkdirs()

        // Try lossless first
        destFile.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSLESS, 100, out)
        }

        if (destFile.length() < 100 * 1024) return true

        // Lossy fallback
        var quality = 90
        while (quality >= 10) {
            destFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, out)
            }
            if (destFile.length() < 100 * 1024) return true
            quality -= 10
        }

        return destFile.length() < 100 * 1024
    }
}
