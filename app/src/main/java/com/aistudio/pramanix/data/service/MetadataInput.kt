package com.aistudio.pramanix.data.service

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Bound decoded metadata bytes before JSON parsing; always close the network stream. */
internal fun readBoundedMetadata(input: InputStream, maximum: Int = 262144): String {
    require(maximum in 1..262144)
    return input.use { stream ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            require(output.size() + count <= maximum) {
                "Metadata response too large. Use a smaller source."
            }
            output.write(buffer, 0, count)
        }
        output.toByteArray().toString(Charsets.UTF_8)
    }
}
