package com.yogeshpaliyal.deepr.data

import com.yogeshpaliyal.deepr.util.normalizeLink
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.charset
import io.ktor.http.contentType

class NetworkRepository(
    val httpParser: HtmlParser,
    private val httpClient: HttpClient = HttpClient(CIO),
) {
    suspend fun getLinkInfo(url: String): Result<LinkInfo> {
        val normalizedUrl = normalizeLink(url)
        try {
            var response = fetch(normalizedUrl, CRAWLER_USER_AGENT)
            if (response.status.value != 200) {
                // Some sites (Wikipedia among them) refuse requests that claim to be a
                // well-known crawler but don't come from that crawler, so try once more
                // with a regular user agent before giving up.
                response = fetch(normalizedUrl, FALLBACK_USER_AGENT)
            }
            if (response.status.value != 200) {
                return Result.failure(Exception("Failed to fetch data from $normalizedUrl, status code: ${response.status.value}"))
            }
            // Read raw bytes and let the parser pick the charset: the Content-Type header
            // first, then the page's own <meta charset>. Decoding as text up front assumed
            // UTF-8 and garbled pages served in other encodings, such as windows-1251.
            val bytes: ByteArray = response.body()
            return Result.success(
                httpParser.getTitleAndImageFromHtml(
                    bytes,
                    runCatching { response.contentType()?.charset()?.name() }.getOrNull(),
                    normalizedUrl,
                ),
            )
        } catch (e: Exception) {
            return Result.failure(
                Exception(
                    "Error fetching data from $normalizedUrl: ${e.message}",
                    e,
                ),
            )
        }
    }

    private suspend fun fetch(
        url: String,
        userAgent: String,
    ): HttpResponse =
        httpClient.get(url) {
            header(HttpHeaders.UserAgent, userAgent)
        }

    private companion object {
        const val CRAWLER_USER_AGENT = "facebookexternalhit/1.1"
        const val FALLBACK_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}
