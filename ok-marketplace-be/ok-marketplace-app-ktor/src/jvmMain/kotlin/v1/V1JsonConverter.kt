package ru.otus.otuskotlin.marketplace.app.ktor.v1

import io.ktor.http.ContentType
import io.ktor.http.content.OutgoingContent
import io.ktor.http.content.TextContent
import io.ktor.http.withCharsetIfNeeded
import io.ktor.serialization.ContentConverter
import io.ktor.util.reflect.TypeInfo
import io.ktor.util.reflect.reifiedType
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readRemaining
import tools.jackson.databind.json.JsonMapper
import java.nio.charset.Charset

/**
 * Content converter that (de)serializes v1 transport models with the
 * Jackson 3 mapper [ru.otus.otuskotlin.marketplace.api.v1.apiV1Mapper].
 *
 * Ktor's built-in `jackson()` module is based on Jackson 2
 * (com.fasterxml.jackson.*), so the Jackson 3 mapper cannot be plugged
 * into it — this converter registers the same mapper directly in
 * ContentNegotiation instead.
 */
class V1JsonConverter(private val mapper: JsonMapper) : ContentConverter {

    override suspend fun serialize(
        contentType: ContentType,
        charset: Charset,
        typeInfo: TypeInfo,
        value: Any?,
    ): OutgoingContent = TextContent(
        text = mapper.writeValueAsString(value),
        contentType = contentType.withCharsetIfNeeded(charset),
    )

    override suspend fun deserialize(
        charset: Charset,
        typeInfo: TypeInfo,
        content: ByteReadChannel,
    ): Any? {
        val text = content.readRemaining().readText(charset)
        val javaType = mapper.typeFactory.constructType(typeInfo.reifiedType)
        return mapper.readValue(text, javaType)
    }
}
