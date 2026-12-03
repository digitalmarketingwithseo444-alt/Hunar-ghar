package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object ImageUtils {
  private const val MAX_DIMENSION = 480
  private const val JPEG_QUALITY = 72
  private const val DATA_URI_PREFIX = "data:image/jpeg;base64,"

  suspend fun uriToCompressedDataUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
      try {
        val resolver = context.contentResolver
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val origW = boundsOptions.outWidth
        val origH = boundsOptions.outHeight
        if (origW <= 0 || origH <= 0) return@withContext null

        var sampleSize = 1
        while (origW / sampleSize > MAX_DIMENSION * 2 || origH / sampleSize > MAX_DIMENSION * 2) {
          sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded =
          resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
          } ?: return@withContext null

        val scale = minOf(
          1f,
          MAX_DIMENSION.toFloat() / maxOf(decoded.width, decoded.height).toFloat(),
        )
        val scaled =
          if (scale < 1f) {
            val w = (decoded.width * scale).toInt().coerceAtLeast(1)
            val h = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, w, h, true).also {
              if (it !== decoded) decoded.recycle()
            }
          } else {
            decoded
          }

        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
        scaled.recycle()

        val bytes = baos.toByteArray()
        if (bytes.size > 105_000) {
          // Re-compress slightly tighter so multiple images easily fit inside Firestore doc rules
          val reDecoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
          val baos2 = ByteArrayOutputStream()
          reDecoded.compress(Bitmap.CompressFormat.JPEG, 52, baos2)
          reDecoded.recycle()
          DATA_URI_PREFIX + Base64.encodeToString(baos2.toByteArray(), Base64.NO_WRAP)
        } else {
          DATA_URI_PREFIX + Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
      } catch (_: Exception) {
        null
      }
    }

  fun decodeDataUriToBitmap(dataUri: String): ImageBitmap? {
    if (!dataUri.startsWith("data:image/")) return null
    val base64Part = dataUri.substringAfter("base64,", "")
    if (base64Part.isBlank()) return null
    return try {
      val bytes = Base64.decode(base64Part, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
      null
    }
  }
}
