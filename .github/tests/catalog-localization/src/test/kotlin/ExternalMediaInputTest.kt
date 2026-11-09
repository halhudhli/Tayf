package com.nuvio.app.standalone
import kotlin.test.*

class ExternalMediaInputTest {
    @Test fun `device content and direct streams work while executable and private file schemes are rejected`() {
        assertEquals("content://media/external/video/12", externalMediaSource("content://media/external/video/12"))
        assertEquals("https://cdn.test/a.m3u8?key=fake", externalMediaSource(" HTTPS://cdn.test/a.m3u8?key=fake "))
        for (bad in listOf("javascript:alert(1)", "file:///data/user/0/app/private", "intent://open", "https://", "https:///a", "https://?a=1", "https://cdn.test/a\nX: y")) assertNull(externalMediaSource(bad))
    }
    @Test fun `Tayf colon headers and other player alternating headers both retain required authentication`() {
        assertEquals(mapOf("Authorization" to "Bearer fake", "User-Agent" to "Tayf"), externalMediaHeaders(listOf("Authorization: Bearer fake", "User-Agent: Tayf")))
        assertEquals(mapOf("Referer" to "https://origin.test/"), externalMediaHeaders(listOf("Referer", "https://origin.test/", "dangling")))
    }
    @Test fun `header injection and excessive inputs are bounded`() {
        assertTrue(externalMediaHeaders(listOf("Authorization: Bearer x\r\nCookie: y", "Bad Name: z")).isEmpty())
        assertTrue(externalMediaHeaders(listOf("X-Test: bad\u0001value")).isEmpty())
        assertTrue(externalMediaHeaders(List(200) { "X-$it: ok" }).size <= 128)
        assertNull(externalMediaSource("https://host/" + "a".repeat(17000)))
    }
    @Test fun `resume handles long movies without integer truncation or negative seeks`() {
        assertEquals(0L, externalMediaPosition(-8))
        assertEquals(4_000_000_000L, externalMediaPosition(4_000_000_000L))
    }
}
