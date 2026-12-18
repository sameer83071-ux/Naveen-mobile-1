package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import java.io.ByteArrayOutputStream
import java.io.File

object ImageUtils {

    fun createTempCameraUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /**
     * Compresses an Android photo URI into a lightweight Base64 JPEG data URI (<120 KB)
     * so multiple photos persist reliably inside Firestore documents.
     */
    fun encodeUriToDataUrl(context: Context, uri: Uri, maxDim: Int = 640): String? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val width = boundsOpts.outWidth
            val height = boundsOpts.outHeight
            if (width <= 0 || height <= 0) return null

            var sampleSize = 1
            while ((width / sampleSize) > maxDim * 2 || (height / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scale = minOf(
                maxDim.toFloat() / decoded.width.coerceAtLeast(1),
                maxDim.toFloat() / decoded.height.coerceAtLeast(1),
                1f
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }

            var quality = 75
            var bytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                bytes = out.toByteArray()
                quality -= 15
            } while (bytes.size > 110_000 && quality >= 30)

            scaled.recycle()
            "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64Bitmap(dataUrl: String): Bitmap? {
        return try {
            val base64 = dataUrl.substringAfter("base64,", "")
            if (base64.isEmpty()) return null
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    fun bundledDrawableRes(key: String): Int? = when (key) {
        "res:hero_flagship" -> R.drawable.img_hero_flagship_1797592353380
        "res:banner_exchange" -> R.drawable.img_banner_exchange_1797592353915
        "res:banner_accessories" -> R.drawable.img_banner_accessories_1797592353890
        "res:phone_showcase" -> R.drawable.img_phone_showcase_1797592372973
        else -> null
    }
}

@Composable
fun ShopProductImage(
    imageSource: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackKey: String = "res:phone_showcase"
) {
    val bundled = remember(imageSource) { ImageUtils.bundledDrawableRes(imageSource) }
    val bitmap = remember(imageSource) {
        if (imageSource.startsWith("data:image")) ImageUtils.decodeBase64Bitmap(imageSource) else null
    }

    when {
        bundled != null -> {
            Image(
                painter = painterResource(id = bundled),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        bitmap != null -> {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        imageSource.startsWith("http://") || imageSource.startsWith("https://") -> {
            AsyncImage(
                model = imageSource,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                error = painterResource(
                    id = ImageUtils.bundledDrawableRes(fallbackKey)
                        ?: R.drawable.img_phone_showcase_1797592372973
                ),
                placeholder = painterResource(
                    id = ImageUtils.bundledDrawableRes(fallbackKey)
                        ?: R.drawable.img_phone_showcase_1797592372973
                )
            )
        }
        else -> {
            val fallbackRes = ImageUtils.bundledDrawableRes(fallbackKey)
            if (fallbackRes != null) {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale
                )
            } else {
                Box(
                    modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Smartphone,
                        contentDescription = contentDescription,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxSize(0.4f)
                    )
                }
            }
        }
    }
}
