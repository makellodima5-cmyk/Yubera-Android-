package com.yubera.app.data.auth

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class YuberaProfileApiSerializationTest {
    private val json = Json

    @Test
    fun decodesSqliteZeroAndOneAsBooleans() {
        assertEquals(false, JsonBooleanIntSerializer.deserialize(json.parseToJsonElement("0").let { jsonDecoder(it) }))
        assertEquals(true, JsonBooleanIntSerializer.deserialize(jsonDecoder(json.parseToJsonElement("1"))))
    }

    @Test
    fun decodesJsonBooleanLiterals() {
        assertEquals(false, JsonBooleanIntSerializer.deserialize(jsonDecoder(json.parseToJsonElement("false"))))
        assertEquals(true, JsonBooleanIntSerializer.deserialize(jsonDecoder(json.parseToJsonElement("true"))))
    }

    @Test
    fun rejectsUnsupportedNumericBooleanValues() {
        assertThrows(SerializationException::class.java) {
            JsonBooleanIntSerializer.deserialize(jsonDecoder(json.parseToJsonElement("2")))
        }
    }

    private fun jsonDecoder(element: kotlinx.serialization.json.JsonElement): kotlinx.serialization.encoding.Decoder =
        object : kotlinx.serialization.json.JsonDecoder {
            override val serializersModule = kotlinx.serialization.modules.EmptySerializersModule()
            override val json = Json
            override fun decodeJsonElement() = element
            override fun decodeBoolean() = error("Expected JsonDecoder path")
            override fun beginStructure(descriptor: kotlinx.serialization.descriptors.SerialDescriptor) = error("Unused")
            override fun decodeNotNullMark() = true
            override fun decodeNull(): Nothing? = null
            override fun decodeValue() = error("Unused")
            override fun decodeString() = error("Unused")
            override fun decodeEnum(enumDescriptor: kotlinx.serialization.descriptors.SerialDescriptor) = error("Unused")
            override fun decodeByte() = error("Unused")
            override fun decodeShort() = error("Unused")
            override fun decodeInt() = error("Unused")
            override fun decodeLong() = error("Unused")
            override fun decodeFloat() = error("Unused")
            override fun decodeDouble() = error("Unused")
            override fun decodeChar() = error("Unused")
        }
}
