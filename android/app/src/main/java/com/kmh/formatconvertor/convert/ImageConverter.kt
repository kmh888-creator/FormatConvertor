package com.kmh.formatconvertor.convert

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object ImageConverter : FormatConverter {

    private val writableTargets = setOf("JPG", "JPEG", "PNG", "WEBP", "BMP")

    override val categoryId: String = "image"

    override fun supports(categoryId: String, source: String, target: String): Boolean {
        return categoryId == this.categoryId && target.uppercase() in writableTargets
    }

    override suspend fun convert(
        context: Context,
        input: Uri,
        source: String,
        target: String
    ): ConversionOutput = withContext(Dispatchers.IO) {
        val bitmap = decodeRotatedBitmap(context, input)
            ?: throw IOException("无法解码该图片，请确认文件未损坏或格式受系统支持。")

        val outputDirectory = File(context.cacheDir, "converted").apply { mkdirs() }
        val extension = when (target.uppercase()) {
            "JPEG" -> "jpg"
            else -> target.lowercase()
        }
        val outputFile = File(
            outputDirectory,
            "format_convertor_${System.currentTimeMillis()}.$extension"
        )

        FileOutputStream(outputFile).use { stream ->
            when (target.uppercase()) {
                "JPG", "JPEG" -> {
                    val opaque = flattenOnWhite(bitmap)
                    opaque.compress(Bitmap.CompressFormat.JPEG, 92, stream)
                    if (opaque !== bitmap) opaque.recycle()
                }

                "PNG" -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                "WEBP" -> bitmap.compress(Bitmap.CompressFormat.WEBP, 92, stream)
                "BMP" -> writeBmp24(bitmap, stream)
                else -> throw UnsupportedFormatException(
                    "当前内置图片引擎支持导出 JPG、PNG、WEBP、BMP；$target 编码可通过扩展转换器接入。"
                )
            }
        }

        if (!outputFile.exists() || outputFile.length() == 0L) {
            outputFile.delete()
            throw IOException("图片写出失败。")
        }

        ConversionOutput(outputFile, mimeType(target))
    }

    private fun decodeRotatedBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return null

        val orientation = resolver.openInputStream(uri)?.use { input ->
            ExifInterface(input).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return decoded
        }

        return try {
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated !== decoded) decoded.recycle()
            rotated
        } catch (_: OutOfMemoryError) {
            decoded
        }
    }

    private fun flattenOnWhite(source: Bitmap): Bitmap {
        if (!source.hasAlpha()) return source
        val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(source, 0f, 0f, null)
        return result
    }

    private fun writeBmp24(bitmap: Bitmap, output: OutputStream) {
        val width = bitmap.width
        val height = bitmap.height
        val rowSize = (width * 3 + 3) and 3.inv()
        val pixelDataSize = rowSize * height
        val fileSize = 54 + pixelDataSize

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val header = ByteBuffer.allocate(54).order(ByteOrder.LITTLE_ENDIAN)
        header.put('B'.code.toByte())
        header.put('M'.code.toByte())
        header.putInt(fileSize)
        header.putInt(0)
        header.putInt(54)
        header.putInt(40)
        header.putInt(width)
        header.putInt(height)
        header.putShort(1)
        header.putShort(24)
        header.putInt(0)
        header.putInt(pixelDataSize)
        header.putInt(2835)
        header.putInt(2835)
        header.putInt(0)
        header.putInt(0)
        output.write(header.array())

        val row = ByteArray(rowSize)
        for (y in height - 1 downTo 0) {
            var cursor = 0
            for (x in 0 until width) {
                val color = pixels[y * width + x]
                row[cursor++] = Color.blue(color).toByte()
                row[cursor++] = Color.green(color).toByte()
                row[cursor++] = Color.red(color).toByte()
            }
            while (cursor < rowSize) row[cursor++] = 0
            output.write(row)
        }
        output.flush()
    }

    private fun mimeType(target: String): String = when (target.uppercase()) {
        "PNG" -> "image/png"
        "WEBP" -> "image/webp"
        "BMP" -> "image/bmp"
        else -> "image/jpeg"
    }
}
