package com.osint.breachshield.gateway.util

import com.google.gson.JsonParser
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

data class ParsedPairingPayload(
    val serverUrl: String,
    val pairCode: String? = null,
    val expiresAt: Long? = null
)

object ServerPairingParser {

    /**
     * Parses:
     * 1. `breachshield://pair?url=http%3A%2F%2F192.168.1.42%3A5000&code=ABCD-1234&exp=...`
     * 2. JSON object `{"url":"...","code":"...","exp":...}`
     * 3. Plain HTTP/HTTPS server URL `http://192.168.1.42:5000`
     */
    fun parse(rawText: String): ParsedPairingPayload? {
        val text = rawText.trim()
        if (text.isBlank()) return null

        // 1. JSON payload
        if (text.startsWith("{")) {
            return try {
                val json = JsonParser.parseString(text).asJsonObject
                val rawUrl = json.get("url")?.takeIf { !it.isJsonNull }?.asString
                    ?: json.get("serverUrl")?.takeIf { !it.isJsonNull }?.asString
                    ?: ""
                val normalized = normalizeHttpUrl(rawUrl) ?: return null
                val code = (json.get("code")?.takeIf { !it.isJsonNull }?.asString
                    ?: json.get("pairCode")?.takeIf { !it.isJsonNull }?.asString)
                    ?.trim()?.ifBlank { null }
                val exp = json.get("exp")?.takeIf { !it.isJsonNull }?.asLong?.takeIf { it > 0L }
                ParsedPairingPayload(serverUrl = normalized, pairCode = code, expiresAt = exp)
            } catch (_: Exception) {
                null
            }
        }

        // 2. breachshield://pair?... deep link
        if (text.startsWith("breachshield://", ignoreCase = true)) {
            return try {
                val uri = URI(text)
                val queryParams = parseQueryParams(uri.rawQuery.orEmpty())
                val rawUrl = queryParams["url"].orEmpty()
                val normalized = normalizeHttpUrl(rawUrl) ?: return null
                val code = queryParams["code"]?.trim()?.ifBlank { null }
                val exp = queryParams["exp"]?.toLongOrNull()
                ParsedPairingPayload(serverUrl = normalized, pairCode = code, expiresAt = exp)
            } catch (_: Exception) {
                null
            }
        }

        // 3. Direct http(s):// URL
        val normalized = normalizeHttpUrl(text) ?: return null
        return ParsedPairingPayload(serverUrl = normalized)
    }

    fun normalizeHttpUrl(input: String): String? {
        val trimmed = input.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            trimmed
        } else {
            "http://$trimmed"
        }
        return try {
            val uri = URI(withScheme)
            val scheme = uri.scheme?.lowercase()
            if ((scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()) {
                withScheme
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseQueryParams(rawQuery: String): Map<String, String> {
        if (rawQuery.isBlank()) return emptyMap()
        val result = mutableMapOf<String, String>()
        for (pair in rawQuery.split("&")) {
            val idx = pair.indexOf('=')
            if (idx > 0) {
                val key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name())
                val value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name())
                result[key] = value
            }
        }
        return result
    }
}
