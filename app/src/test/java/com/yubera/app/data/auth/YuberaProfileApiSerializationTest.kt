package com.yubera.app.data.auth

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class YuberaProfileApiSerializationTest {
    private val json = Json

    @Serializable
    private data class BooleanPayload(
        @Serializable(with = JsonBooleanIntSerializer::class)
        val value: Boolean
    )

    @Test
    fun decodesSqliteZeroAndOneAsBooleans() {
        assertEquals(false, json.decodeFromString<BooleanPayload>("{\"value\":0}").value)
        assertEquals(true, json.decodeFromString<BooleanPayload>("{\"value\":1}").value)
    }

    @Test
    fun decodesJsonBooleanLiterals() {
        assertEquals(false, json.decodeFromString<BooleanPayload>("{\"value\":false}").value)
        assertEquals(true, json.decodeFromString<BooleanPayload>("{\"value\":true}").value)
    }

    @Test
    fun rejectsUnsupportedNumericBooleanValues() {
        assertThrows(SerializationException::class.java) {
            json.decodeFromString<BooleanPayload>("{\"value\":2}")
        }
    }
}
