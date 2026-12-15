package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ImageUtils {
    private const val MAX_DIMENSION = 1280
    private const val MAX_PDF_PAGES = 4

    fun createCameraPhotoUri(context: Context): Uri {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "question_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
    }

    /**
     * Decodes, downscales (for low-RAM phones & low data usage), and optionally crops a URI bitmap.
     */
    suspend fun loadCompressedBitmap(
        context: Context,
        uri: Uri,
        cropLeftFraction: Float = 0f,
        cropTopFraction: Float = 0f,
        cropRightFraction: Float = 1f,
        cropBottomFraction: Float = 1f,
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

            var sampleSize = 1
            while (
                boundsOpts.outWidth / sampleSize > MAX_DIMENSION * 2 ||
                boundsOpts.outHeight / sampleSize > MAX_DIMENSION * 2
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val left = (decoded.width * cropLeftFraction.coerceIn(0f, 0.9f)).roundToInt()
            val top = (decoded.height * cropTopFraction.coerceIn(0f, 0.9f)).roundToInt()
            val right = (decoded.width * cropRightFraction.coerceIn(0.1f, 1f)).roundToInt()
            val bottom = (decoded.height * cropBottomFraction.coerceIn(0.1f, 1f)).roundToInt()
            val cropW = max(1, right - left)
            val cropH = max(1, bottom - top)

            val cropped = if (left > 0 || top > 0 || cropW < decoded.width || cropH < decoded.height) {
                Bitmap.createBitmap(decoded, left, top, min(cropW, decoded.width - left), min(cropH, decoded.height - top))
            } else {
                decoded
            }

            val maxSide = max(cropped.width, cropped.height)
            if (maxSide > MAX_DIMENSION) {
                val scale = MAX_DIMENSION.toFloat() / maxSide.toFloat()
                Bitmap.createScaledBitmap(
                    cropped,
                    max(1, (cropped.width * scale).roundToInt()),
                    max(1, (cropped.height * scale).roundToInt()),
                    true,
                )
            } else {
                cropped
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Renders up to 4 pages of a PDF question paper using native Android PdfRenderer
     * so Gemini Vision can analyze scanned or text PDFs with zero third-party PDF bloat.
     */
    suspend fun renderPdfPagesToBitmaps(
        context: Context,
        pdfUri: Uri,
        maxPages: Int = MAX_PDF_PAGES,
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val pages = mutableListOf<Bitmap>()
        try {
            context.contentResolver.openFileDescriptor(pdfUri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = min(renderer.pageCount, maxPages)
                    for (index in 0 until count) {
                        renderer.openPage(index).use { page ->
                            val scale = min(
                                MAX_DIMENSION.toFloat() / max(1, page.width),
                                MAX_DIMENSION.toFloat() / max(1, page.height),
                            ).coerceAtMost(2f)
                            val width = max(1, (page.width * scale).roundToInt())
                            val height = max(1, (page.height * scale).roundToInt())
                            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bitmap)
                            canvas.drawColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            pages.add(bitmap)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Gracefully return any pages rendered so far or empty list
        }
        pages
    }
}
