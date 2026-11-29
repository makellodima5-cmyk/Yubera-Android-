package com.yubera.app.data.player

import com.yubera.app.core.player.KodikLinkPolicy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KodikRepositoryTest {
    @Test
    fun acceptsOnlyTrustedHttpsPlayerHosts() {
        assertTrue(KodikLinkPolicy.isTrustedHttpsUrl("https://kodik.info/embed/123"))
        assertTrue(KodikLinkPolicy.isTrustedHttpsUrl("https://sub.kodikplayer.com/123"))
        assertTrue(KodikLinkPolicy.isTrustedHttpsUrl("https://kodikres.com/seria/123"))
        assertFalse(KodikLinkPolicy.isTrustedHttpsUrl("http://kodik.info/embed/123"))
        assertFalse(KodikLinkPolicy.isTrustedHttpsUrl("https://kodik.info.evil.example/embed/123"))
        assertFalse(KodikLinkPolicy.isTrustedHttpsUrl("https://kodikplayer.com.attacker.example/123"))
        assertFalse(KodikLinkPolicy.isTrustedHttpsUrl("https://user@kodikplayer.com/123"))
        assertFalse(KodikLinkPolicy.isTrustedHttpsUrl("https://kodikplayer.com:444/123"))
        assertFalse(KodikLinkPolicy.isTrustedHttpsUrl("https://example.com/embed/123"))
    }

    @Test
    fun sameHostPolicyAcceptsNavigationWithinOneTrustedProvider() {
        assertTrue(KodikLinkPolicy.isSameTrustedHost(
            "https://kodikplayer.com/seria/1",
            "https://kodikplayer.com/assets/player.js"
        ))
        assertFalse(KodikLinkPolicy.isSameTrustedHost(
            "https://kodikplayer.com/seria/1",
            "https://kodik.info/seria/1"
        ))
        assertFalse(KodikLinkPolicy.isSameTrustedHost(
            "https://kodikplayer.com/seria/1",
            "https://evil.example/seria/1"
        ))
    }

    @Test
    fun filtersUnsafeLinksAndDuplicateEpisodeNumbers() = runTest {
        val api = FakeKodikApi(
            KodikResponseDto(
                sources = listOf(
                    KodikSourceDto(
                        id = "1",
                        title = "Озвучка",
                        episodes = listOf(
                            KodikEpisodeDto(1, "Первая", "https://kodik.info/episode/1"),
                            KodikEpisodeDto(1, "Дубликат", "https://kodik.info/episode/1-copy"),
                            KodikEpisodeDto(2, "Вторая", "https://evil.example/episode/2")
                        )
                    )
                )
            )
        )

        val result = RemoteKodikRepository(api).getSources("123")

        assertEquals(1, result.size)
        assertEquals(listOf(1), result.single().episodes.map { it.number })
        assertEquals("https://kodik.info/episode/1", result.single().episodes.single().link)
    }

    @Test
    fun acceptsWorldArtCinemaCatalogIdsAndPassesThemToTheWebsiteApi() = runTest {
        val api = FakeKodikApi(KodikResponseDto())

        RemoteKodikRepository(api).getSources("wa-cinema-73880")

        assertTrue(api.called)
        assertEquals("wa-cinema-73880", api.requestedAnimeId)
    }

    @Test
    fun rejectsMalformedAndZeroAnimeIdsBeforeNetworkCall() = runTest {
        val malformedApi = FakeKodikApi(KodikResponseDto())
        var malformedFailed = false
        try {
            RemoteKodikRepository(malformedApi).getSources("../123")
        } catch (_: IllegalArgumentException) {
            malformedFailed = true
        }
        assertTrue(malformedFailed)
        assertFalse(malformedApi.called)

        val zeroApi = FakeKodikApi(KodikResponseDto())
        var zeroFailed = false
        try {
            RemoteKodikRepository(zeroApi).getSources("wa-cinema-0")
        } catch (_: IllegalArgumentException) {
            zeroFailed = true
        }
        assertTrue(zeroFailed)
        assertFalse(zeroApi.called)
    }

    private class FakeKodikApi(
        private val response: KodikResponseDto
    ) : KodikApi {
        var called = false
        var requestedAnimeId: String? = null
        override suspend fun getSources(animeId: String): KodikResponseDto {
            called = true
            requestedAnimeId = animeId
            return response
        }
    }
}
