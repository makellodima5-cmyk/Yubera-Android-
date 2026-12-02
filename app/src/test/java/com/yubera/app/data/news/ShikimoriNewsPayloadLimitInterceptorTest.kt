package com.yubera.app.data.news

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import okio.Buffer

class ShikimoriNewsPayloadLimitInterceptorTest {
    @Test
    fun permitsPayloadBelowLimit() {
        val input = Buffer().write(ByteArray(100) { 1 })
        val limited = limitNewsResponseSource(input, 250_000L)
        val output = Buffer()
        assertEquals(100L, limited.read(output, 256L))
        assertEquals(-1L, limited.read(output, 256L))
        assertEquals(100L, output.size)
    }

    @Test
    fun rejectsPayloadOverLimitWithoutWritingBytesBeyondLimit() {
        val limit = 250_000L
        val input = Buffer().write(ByteArray(limit.toInt() + 100) { 1 })
        val limited = limitNewsResponseSource(input, limit)
        val output = Buffer()
        var thrown = false
        try {
            while (limited.read(output, 8_192L) != -1L) Unit
        } catch (_: IOException) {
            thrown = true
        }
        assertTrue(thrown)
        assertEquals(limit, output.size)
    }

    @Test
    fun permitsExactlyLimitSizedPayload() {
        val limit = 256L
        val input = Buffer().write(ByteArray(limit.toInt()) { 1 })
        val limited = limitNewsResponseSource(input, limit)
        val output = Buffer()
        while (limited.read(output, 128L) != -1L) Unit
        assertEquals(limit, output.size)
    }
}
