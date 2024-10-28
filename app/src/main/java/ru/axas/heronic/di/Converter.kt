package ru.axas.heronic.di

import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Retrofit
import ru.axas.heronic.models.api.RudApi
import java.lang.reflect.Type

//class ImageOrJsonConverterFactory : Converter.Factory() {
//    override fun responseBodyConverter(
//        type: Type,
//        annotations: Array<Annotation>,
//        retrofit: Retrofit
//    ): Converter<ResponseBody, *> {
//        return ImageOrJsonConverter()
//    }
//}
//
//class ImageOrJsonConverter : Converter<ResponseBody, Any> {
//    override fun convert(value: ResponseBody): Any? {
//        return try {
//            val contentType = value.contentType()
//            when {
//                contentType?.subtype == "json" -> { // Проверка на JSON
//                    val json = value.string()
//                    val type = serializer<RudApi<ResponseBody>>()
//                    Json.decodeFromString(type, json)
//                }
//
//                contentType?.type == "image" -> { // Проверка на изображение
//                    value.bytes()  // Получаем байты изображения
//                }
//
//                else -> throw IllegalArgumentException("Unsupported Content Type")
//            }
//        } catch (e: Exception) {
//            null
//        }
//    }
//}