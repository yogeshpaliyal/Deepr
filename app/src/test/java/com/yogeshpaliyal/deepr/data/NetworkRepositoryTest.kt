package com.yogeshpaliyal.deepr.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for NetworkRepository to ensure URL normalization works correctly
 */
class NetworkRepositoryTest {
    private val mockHtmlContent =
        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta property="og:title" content="Test Title" />
            <meta property="og:image" content="https://example.com/image.jpg" />
        </head>
        <body>
            <h1>Test Page</h1>
        </body>
        </html>
        """.trimIndent()

    @Test
    fun getLinkInfo_normalizesUrlWithoutScheme() =
        runTest {
            // Create a mock HTTP client that tracks the URL it received
            var receivedUrl: String? = null
            val mockEngine =
                MockEngine { request ->
                    receivedUrl = request.url.toString()
                    respond(
                        content = mockHtmlContent,
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val httpClient = HttpClient(mockEngine)
            val htmlParser = HtmlParser()
            val repository = NetworkRepository(htmlParser, httpClient)

            // Test with URL without https://
            val result = repository.getLinkInfo("example.com")

            // Verify the URL was normalized to include https://
            assertTrue(result.isSuccess)
            assertEquals("https://example.com/", receivedUrl)
        }

    @Test
    fun getLinkInfo_preservesUrlWithScheme() =
        runTest {
            var receivedUrl: String? = null
            val mockEngine =
                MockEngine { request ->
                    receivedUrl = request.url.toString()
                    respond(
                        content = mockHtmlContent,
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val httpClient = HttpClient(mockEngine)
            val htmlParser = HtmlParser()
            val repository = NetworkRepository(htmlParser, httpClient)

            // Test with URL that already has https://
            val result = repository.getLinkInfo("https://example.com")

            // Verify the URL was not modified
            assertTrue(result.isSuccess)
            assertEquals("https://example.com/", receivedUrl)
        }

    @Test
    fun getLinkInfo_normalizesUrlWithPath() =
        runTest {
            var receivedUrl: String? = null
            val mockEngine =
                MockEngine { request ->
                    receivedUrl = request.url.toString()
                    respond(
                        content = mockHtmlContent,
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val httpClient = HttpClient(mockEngine)
            val htmlParser = HtmlParser()
            val repository = NetworkRepository(htmlParser, httpClient)

            // Test with URL without https:// but with path
            val result = repository.getLinkInfo("example.com/path")

            // Verify the URL was normalized and path preserved
            assertTrue(result.isSuccess)
            assertEquals("https://example.com/path", receivedUrl)
        }

    @Test
    fun getLinkInfo_handlesHttpStatusError() =
        runTest {
            val mockEngine =
                MockEngine {
                    respond(
                        content = "",
                        status = HttpStatusCode.NotFound,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val httpClient = HttpClient(mockEngine)
            val htmlParser = HtmlParser()
            val repository = NetworkRepository(htmlParser, httpClient)

            val result = repository.getLinkInfo("example.com")

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull()?.message?.contains("404") == true)
        }

    @Test
    fun getLinkInfo_extractsTitleFromHtml() =
        runTest {
            val mockEngine =
                MockEngine {
                    respond(
                        content = mockHtmlContent,
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val httpClient = HttpClient(mockEngine)
            val htmlParser = HtmlParser()
            val repository = NetworkRepository(htmlParser, httpClient)

            val result = repository.getLinkInfo("example.com")

            assertTrue(result.isSuccess)
            val linkInfo = result.getOrNull()
            assertEquals("Test Title", linkInfo?.title)
            assertEquals("https://example.com/image.jpg", linkInfo?.image)
        }

    @Test
    fun getLinkInfo_sendsUserAgentHeader() =
        runTest {
            // Create a mock HTTP client that captures the User-Agent header
            var receivedUserAgent: String? = null
            val mockEngine =
                MockEngine { request ->
                    receivedUserAgent = request.headers["User-Agent"]
                    respond(
                        content = mockHtmlContent,
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val httpClient = HttpClient(mockEngine)
            val htmlParser = HtmlParser()
            val repository = NetworkRepository(htmlParser, httpClient)

            val result = repository.getLinkInfo("example.com")

            // Verify the User-Agent header was sent
            assertTrue(result.isSuccess)
            assertEquals(
                "facebookexternalhit/1.1",
                receivedUserAgent,
            )
        }

    @Test
    fun getLinkInfo_decodesCharsetFromMetaTag() =
        runTest {
            // Page in windows-1251 that only declares its charset in a <meta> tag (#483)
            val html =
                """
                <html><head>
                <meta http-equiv="Content-Type" content="text/html; charset=windows-1251">
                <title>Профсоюз Народный Контроль</title>
                </head><body></body></html>
                """.trimIndent()
            val mockEngine =
                MockEngine {
                    respond(
                        content = html.toByteArray(charset("windows-1251")),
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html"),
                    )
                }

            val repository = NetworkRepository(HtmlParser(), HttpClient(mockEngine))

            val result = repository.getLinkInfo("https://example.com")

            assertEquals("Профсоюз Народный Контроль", result.getOrNull()?.title)
        }

    @Test
    fun getLinkInfo_decodesCharsetFromContentTypeHeader() =
        runTest {
            val html = "<html><head><title>Кириченко Сергій</title></head><body></body></html>"
            val mockEngine =
                MockEngine {
                    respond(
                        content = html.toByteArray(charset("windows-1251")),
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html; charset=windows-1251"),
                    )
                }

            val repository = NetworkRepository(HtmlParser(), HttpClient(mockEngine))

            val result = repository.getLinkInfo("https://example.com")

            assertEquals("Кириченко Сергій", result.getOrNull()?.title)
        }

    @Test
    fun getLinkInfo_keepsUtf8CyrillicTitle() =
        runTest {
            val html = "<html><head><title>Ересь жидовствующих — Википедия</title></head></html>"
            val mockEngine =
                MockEngine {
                    respond(
                        content = html.toByteArray(Charsets.UTF_8),
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "text/html; charset=UTF-8"),
                    )
                }

            val repository = NetworkRepository(HtmlParser(), HttpClient(mockEngine))

            val result = repository.getLinkInfo("https://ru.wikipedia.org/wiki/Test")

            assertEquals("Ересь жидовствующих — Википедия", result.getOrNull()?.title)
        }

    @Test
    fun getLinkInfo_retriesWithRegularUserAgentWhenCrawlerIsRefused() =
        runTest {
            val userAgents = mutableListOf<String?>()
            val mockEngine =
                MockEngine { request ->
                    val userAgent = request.headers["User-Agent"]
                    userAgents += userAgent
                    if (userAgent == "facebookexternalhit/1.1") {
                        respond(
                            content = "",
                            status = HttpStatusCode.Forbidden,
                            headers = headersOf("Content-Type", "text/html"),
                        )
                    } else {
                        respond(
                            content = mockHtmlContent,
                            status = HttpStatusCode.OK,
                            headers = headersOf("Content-Type", "text/html"),
                        )
                    }
                }

            val repository = NetworkRepository(HtmlParser(), HttpClient(mockEngine))

            val result = repository.getLinkInfo("https://example.com")

            assertTrue(result.isSuccess)
            assertEquals("Test Title", result.getOrNull()?.title)
            assertEquals(2, userAgents.size)
        }
}
