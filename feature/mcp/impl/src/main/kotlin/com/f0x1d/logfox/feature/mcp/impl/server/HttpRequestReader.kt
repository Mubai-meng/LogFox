package com.f0x1d.logfox.feature.mcp.impl.server

import java.io.ByteArrayOutputStream
import java.io.InputStream

internal object HttpRequestReader {

    private const val MAX_BODY_BYTES = 1_048_576

    fun read(input: InputStream): McpHttpRequest? {
        val requestLine = readLine(input) ?: return null
        val parts = requestLine.split(' ').filter { part -> part.isNotBlank() }

        if (parts.size < 2) return null

        val method = parts[0].uppercase()
        val path = parts[1].substringBefore('?')

        val headers = mutableMapOf<String, String>()

        while (true) {
            val line = readLine(input) ?: break

            if (line.isEmpty()) break

            val separator = line.indexOf(':')

            if (separator <= 0) continue

            headers[line.substring(0, separator).trim().lowercase()] =
                line.substring(separator + 1).trim()
        }

        val body = if (headers["transfer-encoding"]?.contains("chunked", ignoreCase = true) == true) {
            readChunked(input)
        } else {
            readBody(input, headers["content-length"]?.toIntOrNull() ?: 0)
        }

        return McpHttpRequest(
            method = method,
            path = path,
            headers = headers,
            body = body,
        )
    }

    private fun readLine(input: InputStream): String? {
        val buffer = ByteArrayOutputStream()
        var byte = input.read()

        if (byte == -1) return null

        while (byte != -1 && byte != '\n'.code) {
            if (byte != '\r'.code) buffer.write(byte)

            byte = input.read()
        }

        return buffer.toString(Charsets.UTF_8.name())
    }

    private fun readBody(input: InputStream, length: Int): String {
        if (length <= 0) return ""

        require(length <= MAX_BODY_BYTES) { "Request body is too large" }

        val bytes = ByteArray(length)
        var offset = 0

        while (offset < length) {
            val read = input.read(bytes, offset, length - offset)

            if (read <= 0) break

            offset += read
        }

        return String(bytes, 0, offset, Charsets.UTF_8)
    }

    private fun readChunked(input: InputStream): String {
        val result = ByteArrayOutputStream()

        while (true) {
            val sizeLine = readLine(input) ?: break
            val size = sizeLine.substringBefore(';').trim().toIntOrNull(16) ?: break

            if (size == 0) {
                readLine(input)
                break
            }

            require(result.size() + size <= MAX_BODY_BYTES) { "Request body is too large" }

            val chunk = ByteArray(size)
            var offset = 0

            while (offset < size) {
                val read = input.read(chunk, offset, size - offset)

                if (read <= 0) break

                offset += read
            }

            result.write(chunk, 0, offset)
            readLine(input)
        }

        return result.toString(Charsets.UTF_8.name())
    }
}