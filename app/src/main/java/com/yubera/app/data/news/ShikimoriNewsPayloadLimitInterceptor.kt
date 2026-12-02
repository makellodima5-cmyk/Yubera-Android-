package com.yubera.app.data.news

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody
import okio.Buffer
import okio.ForwardingSource
import okio.Source
import okio.buffer

internal class ShikimoriNewsPayloadLimitInterceptor(
    private val maxBytes: Long = MAX_NEWS_LIST_RESPONSE_BYTES
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val request = response.request
        if (request.url.encodedPath != "/api/topics" || request.url.queryParameter("forum") != "news") return response
        val body = response.body ?: return response
        if (body.contentLength() > maxBytes) {
            response.close()
            throw IOException("Shikimori news page exceeds the $maxBytes byte limit.")
        }
        val boundedSource = limitNewsResponseSource(body.source(), maxBytes).buffer()
        val limitedBody = object : ResponseBody() {
            override fun contentType() = body.contentType()
            override fun contentLength() = body.contentLength()
            override fun source() = boundedSource
        }
        return response.newBuilder().body(limitedBody).build()
    }

    companion object {
        const val MAX_NEWS_LIST_RESPONSE_BYTES = 250_000L
    }
}

internal fun limitNewsResponseSource(source: Source, maxBytes: Long): Source =
    object : ForwardingSource(source) {
        private var bytesRead = 0L

        override fun read(sink: Buffer, byteCount: Long): Long {
            if (byteCount == 0L) return 0L
            if (bytesRead >= maxBytes) {
                val probe = Buffer()
                val extra = super.read(probe, 1L)
                if (extra == -1L) return -1L
                close()
                throw IOException("Shikimori news page exceeds the $maxBytes byte limit.")
            }
            val allowed = minOf(byteCount, maxBytes - bytesRead)
            val read = super.read(sink, allowed)
            if (read > 0L) bytesRead += read
            return read
        }
    }
