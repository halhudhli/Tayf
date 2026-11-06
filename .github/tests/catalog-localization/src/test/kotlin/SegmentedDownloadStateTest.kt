package com.nuvio.app.features.downloads

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SegmentedDownloadStateTest {
    @Test fun `ranges cover every byte once including short and uneven files`() {
        for (total in listOf(1L, 7L, 29L, 24L * 1024 * 1024 + 3, Long.MAX_VALUE)) {
            val parts = splitSegmentedDownload(total, 8)
            assertEquals(0L, parts.first().start)
            assertEquals(total, parts.last().end)
            assertTrue(parts.all { it.end > it.start })
            assertTrue(parts.zipWithNext().all { (left, right) -> left.end == right.start })
        }
    }

    @Test fun `resume preserves independent offsets rather than using sparse file length`() {
        val parsed = parseSegmentedResume(listOf("100", "0,50,20", "50,100,50"), 100, 100)
        assertEquals(listOf(20L, 50L), parsed?.map { it.downloaded })
        assertEquals(70L, parsed?.sumOf { it.downloaded })
    }

    @Test fun `metadata with gaps overlaps and missing final bytes cannot be resumed`() {
        listOf(listOf("0,40,20", "50,100,20"), listOf("0,60,20", "50,100,20"),
            listOf("0,50,20"), listOf("1,100,20"), listOf("0,101,20")).forEach { rows ->
            assertNull(parseSegmentedResume(listOf("100") + rows, 100, 100))
        }
    }

    @Test fun `truncated files and impossible saved offsets restart safely`() {
        assertNull(parseSegmentedResume(listOf("100", "0,50,40", "50,100,30"), 100, 60))
        assertNull(parseSegmentedResume(listOf("100", "0,100,-1"), 100, 100))
        assertNull(parseSegmentedResume(listOf("100", "0,100,101"), 100, 100))
        assertNull(parseSegmentedResume(listOf("100", "0,100,9999999999999999999999"), 100, 100))
        assertNull(parseSegmentedResume(listOf("99", "0,100,20"), 100, 100))
        assertNull(parseSegmentedResume(listOf("0", "0,0,0"), 0, 0))
    }

    @Test fun `range responses must match start end and full resource size`() {
        assertTrue(matchesSegmentedRange("bytes 20-49/100", 20, 49, 100))
        listOf("bytes 19-49/100", "bytes 20-50/100", "bytes 20-49/101", "bytes 20-49/*", "bytes 20-49/9999999999999999999999", "not a range").forEach {
            assertFalse(matchesSegmentedRange(it, 20, 49, 100))
        }
        assertFalse(matchesSegmentedRange(null, 20, 49, 100))
    }
}
