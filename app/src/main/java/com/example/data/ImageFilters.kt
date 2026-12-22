package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object ImageFilterEngine {

    private val decodedCache = object : LruCache<String, ImageBitmap>(18) {}

    fun matrixValues(filter: ImageFilter): FloatArray = when (filter) {
        ImageFilter.ORIGINAL -> floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        ImageFilter.WARM_FILM -> floatArrayOf(
            1.12f, 0.04f, 0f, 0f, 8f,
            0.02f, 1.02f, 0.02f, 0f, 4f,
            0f, 0f, 0.88f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        )
        ImageFilter.NOIR -> floatArrayOf(
            0.34f, 0.56f, 0.14f, 0f, -12f,
            0.34f, 0.56f, 0.14f, 0f, -12f,
            0.34f, 0.56f, 0.14f, 0f, -12f,
            0f, 0f, 0f, 1f, 0f
        )
        ImageFilter.GOLDEN -> floatArrayOf(
            1.22f, 0.06f, 0f, 0f, 14f,
            0.04f, 1.06f, 0f, 0f, 6f,
            0f, 0f, 0.72f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        )
        ImageFilter.SAGE -> floatArrayOf(
            0.90f, 0.06f, 0.02f, 0f, 0f,
            0.04f, 1.05f, 0.04f, 0f, 4f,
            0.02f, 0.06f, 0.92f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        )
        ImageFilter.SEPIA -> floatArrayOf(
            0.393f, 0.769f, 0.189f, 0f, 8f,
            0.349f, 0.686f, 0.168f, 0f, 4f,
            0.272f, 0.534f, 0.131f, 0f, -2f,
            0f, 0f, 0f, 1f, 0f
        )
        ImageFilter.VINTAGE -> floatArrayOf(
            0.96f, 0.12f, 0.04f, 0f, 16f,
            0.06f, 0.92f, 0.06f, 0f, 10f,
            0.02f, 0.08f, 0.80f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    fun composeColorFilter(filter: ImageFilter): ColorFilter? {
        if (filter == ImageFilter.ORIGINAL) return null
        return ColorFilter.colorMatrix(ComposeColorMatrix(matrixValues(filter)))
    }

    fun bundledDrawableRes(key: String?): Int = when (key) {
        "mara_terracotta" -> R.drawable.img_mara_terracotta
        "mara_rust_chic" -> R.drawable.img_mara_rust_chic
        "mara_black_dress" -> R.drawable.img_mara_black_dress
        "mara_cobalt" -> R.drawable.img_mara_cobalt
        "mara_floral" -> R.drawable.img_mara_floral
        "mara_soft_glow" -> R.drawable.img_mara_soft_glow
        "mara_serene" -> R.drawable.img_mara_serene
        "mara_puffs" -> R.drawable.img_mara_puffs
        "mara_striped_turn" -> R.drawable.img_mara_striped_turn
        "mara_blue_stripe" -> R.drawable.img_mara_blue_stripe
        "mara_denim_smile" -> R.drawable.img_mara_denim_smile
        "mara_doorway" -> R.drawable.img_mara_doorway
        else -> R.drawable.img_mara_terracotta
    }

    fun decodeBase64Image(base64: String, cacheKey: String): ImageBitmap? {
        decodedCache.get(cacheKey)?.let { return it }
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val imageBitmap = bitmap.asImageBitmap()
            decodedCache.put(cacheKey, imageBitmap)
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    data class EncodedPhoto(
        val base64: String,
        val aspectRatio: Double
    )

    suspend fun loadPreviewBitmap(context: Context, uri: Uri, maxDim: Int = 960): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
                val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            } catch (_: Exception) {
                null
            }
        }

    suspend fun encodeFilteredPhoto(
        context: Context,
        uri: Uri,
        filter: ImageFilter,
        maxDim: Int = 640
    ): Result<EncodedPhoto> = withContext(Dispatchers.IO) {
        try {
            val source = loadPreviewBitmap(context, uri, maxDim)
                ?: return@withContext Result.failure(IllegalArgumentException("Could not read selected image."))
            val scale = maxDim.toFloat() / max(source.width, source.height).toFloat()
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    source,
                    (source.width * scale).roundToInt().coerceAtLeast(1),
                    (source.height * scale).roundToInt().coerceAtLeast(1),
                    true
                )
            } else {
                source
            }
            val filtered = applyFilterToBitmap(scaled, filter)
            val aspect = (filtered.width.toDouble() / filtered.height.toDouble()).coerceIn(0.45, 2.2)

            var quality = 78
            var encoded: String
            do {
                val out = ByteArrayOutputStream()
                filtered.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                quality -= 10
            } while (encoded.length > 480_000 && quality >= 38)

            if (encoded.length > 520_000) {
                return@withContext Result.failure(
                    IllegalStateException("Image is too large even after compression. Try a smaller photo.")
                )
            }
            Result.success(EncodedPhoto(base64 = encoded, aspectRatio = aspect))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun applyFilterToBitmap(source: Bitmap, filter: ImageFilter): Bitmap {
        if (filter == ImageFilter.ORIGINAL) return source
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(matrixValues(filter)))
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        while ((width / inSampleSize) > maxDim * 2 || (height / inSampleSize) > maxDim * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
