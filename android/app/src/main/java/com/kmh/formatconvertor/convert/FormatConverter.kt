package com.kmh.formatconvertor.convert

import android.content.Context
import android.net.Uri
import java.io.File

data class ConversionOutput(
    val file: File,
    val mimeType: String
)

class UnsupportedFormatException(message: String) : IllegalStateException(message)

interface FormatConverter {
    val categoryId: String

    fun supports(categoryId: String, source: String, target: String): Boolean

    suspend fun convert(
        context: Context,
        input: Uri,
        source: String,
        target: String
    ): ConversionOutput
}

object ConverterRegistry {
    private val converters: List<FormatConverter> = listOf(ImageConverter)

    suspend fun convert(
        context: Context,
        categoryId: String,
        source: String,
        target: String,
        input: Uri
    ): ConversionOutput {
        if (source.equals(target, ignoreCase = true)) {
            throw UnsupportedFormatException("源格式与目标格式相同，请选择不同格式。")
        }

        val converter = converters.firstOrNull {
            it.supports(categoryId, source, target)
        } ?: throw UnsupportedFormatException(
            "当前开源版本尚未集成 $source → $target 的本地编码引擎。" +
                "界面格式表已预留，可在 ConverterRegistry 中接入 FFmpeg、Media3 或文档转换服务。"
        )

        return converter.convert(context, input, source, target)
    }
}
