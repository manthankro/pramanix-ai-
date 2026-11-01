package com.aistudio.pramanix

import com.aistudio.pramanix.data.service.readBoundedMetadata
import java.io.ByteArrayInputStream
import org.junit.Assert.*
import org.junit.Test

class MetadataInputTest {
    @Test fun oversizedMetadataClosesTheStream() {
        var closed = false
        val stream = object : ByteArrayInputStream(ByteArray(262145)) {
            override fun close() { closed = true; super.close() }
        }
        assertThrows(IllegalArgumentException::class.java) { readBoundedMetadata(stream) }
        assertTrue(closed)
    }

    @Test fun utf8SurvivesSmallReadChunksAndExactBudget() {
        val expected = "{\"title\":\"界\"}"
        val bytes = expected.toByteArray(Charsets.UTF_8)
        val stream = object : ByteArrayInputStream(bytes) {
            override fun read(buffer: ByteArray, offset: Int, count: Int): Int =
                super.read(buffer, offset, minOf(count, 1))
        }
        assertEquals(expected, readBoundedMetadata(stream, bytes.size))
    }
}
