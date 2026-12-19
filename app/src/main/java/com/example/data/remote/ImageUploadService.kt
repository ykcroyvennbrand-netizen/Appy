package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.core.graphics.scale
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

class ImageUploadNotConfiguredException :
    Exception("External image hosting is not configured in Secrets.")

class ImageUploadService {
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    fun isUploadConfigured(): Boolean {
        val customUrl = BuildConfig.IMAGE_UPLOAD_URL.trim()
        val cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME.trim()
        val preset = BuildConfig.CLOUDINARY_UPLOAD_PRESET.trim()
        return (customUrl.startsWith("https://") && !customUrl.contains("YOUR_")) ||
            (cloudName.isNotBlank() && !cloudName.startsWith("YOUR_") &&
                preset.isNotBlank() && !preset.startsWith("YOUR_"))
    }

    suspend fun compressUriToJpeg(context: Context, uri: Uri, maxDim: Int = 1024): Result<ByteArray> =
        withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val rawW = boundsOpts.outWidth
                val rawH = boundsOpts.outHeight
                if (rawW <= 0 || rawH <= 0) {
                    return@withContext Result.failure(IllegalArgumentException("Unable to read selected image."))
                }
                var sampleSize = 1
                while (rawW / sampleSize > maxDim * 2 || rawH / sampleSize > maxDim * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Failed to decode image."))

                val largest = max(decoded.width, decoded.height)
                val scaled = if (largest > maxDim) {
                    val ratio = maxDim.toFloat() / largest.toFloat()
                    decoded.scale(
                        (decoded.width * ratio).roundToInt().coerceAtLeast(1),
                        (decoded.height * ratio).roundToInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    decoded
                }

                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
                if (scaled !== decoded) scaled.recycle()
                decoded.recycle()
                Result.success(out.toByteArray())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ImageUploadService", "Compression failed", e)
                Result.failure(e)
            }
        }

    suspend fun uploadImage(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val customUrl = BuildConfig.IMAGE_UPLOAD_URL.trim()
        val cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME.trim()
        val preset = BuildConfig.CLOUDINARY_UPLOAD_PRESET.trim()

        if (!isUploadConfigured()) {
            return@withContext Result.failure(ImageUploadNotConfiguredException())
        }

        val bytes = compressUriToJpeg(context, uri).getOrElse {
            return@withContext Result.failure(it)
        }

        try {
            val targetUrl = if (customUrl.startsWith("https://")) {
                customUrl
            } else {
                "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
            }

            val bodyBuilder = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    "upload_${System.currentTimeMillis()}.jpg",
                    bytes.toRequestBody("image/jpeg".toMediaType())
                )

            if (!customUrl.startsWith("https://")) {
                bodyBuilder.addFormDataPart("upload_preset", preset)
            }

            val request = Request.Builder()
                .url(targetUrl)
                .post(bodyBuilder.build())
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("Image upload failed (HTTP ${response.code}): ${raw.take(200)}")
                    )
                }
                val json = JSONObject(raw)
                val httpsUrl = json.optString("secure_url")
                    .ifBlank { json.optString("url") }
                    .ifBlank { json.optJSONObject("data")?.optString("url").orEmpty() }
                if (httpsUrl.startsWith("https://")) {
                    Result.success(httpsUrl)
                } else if (httpsUrl.startsWith("http://")) {
                    Result.success(httpsUrl.replaceFirst("http://", "https://"))
                } else {
                    Result.failure(IllegalStateException("Upload service did not return a valid image URL."))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ImageUploadService", "Upload failed", e)
            Result.failure(e)
        }
    }
}
