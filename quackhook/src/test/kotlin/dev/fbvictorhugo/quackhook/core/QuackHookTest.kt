package dev.fbvictorhugo.quackhook.core

import dev.fbvictorhugo.quackhook.transport.HttpTransport
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class QuackHookTest {

    /**
     * Helper Mock Transport to avoid real network calls in unit tests.
     */
    private class MockTransport(
        val response: WebhookResponse = WebhookResponse(200, "OK", ""),
        val onPost: (url: String, body: JsonObject) -> Unit = { _, _ -> }
    ) : HttpTransport {
        override suspend fun post(url: String, body: JsonObject): WebhookResponse {
            onPost(url, body)
            return response
        }
    }

    @Test
    fun `send with DSL should call transport with correct URL and body`() = runBlocking {
        var capturedUrl: String? = null
        var capturedBody: JsonObject? = null

        val mockTransport = MockTransport { url, body ->
            capturedUrl = url
            capturedBody = body
        }

        val webhookUrl = "https://example.com/webhook"
        val quackHook = QuackHook(webhookUrl, mockTransport)

        val response = quackHook.send {
            json {
                put("key", "value")
            }
        }

        assertEquals(200, response.code)
        assertEquals(webhookUrl, capturedUrl)
        assertNotNull(capturedBody)
        assertEquals(JsonPrimitive("value"), capturedBody!!["key"])
    }

    @Test
    fun `send with explicit template should work`() = runBlocking {
        val mockTransport = MockTransport()
        val quackHook = QuackHook("https://example.com", mockTransport)

        val response = quackHook.send {
            template(object : WebhookTemplate {
                override fun toJson() = JsonObject(mapOf("test" to JsonPrimitive(true)))
            })
        }

        assertEquals(200, response.code)
    }

    @Test(expected = IllegalStateException::class)
    fun `send without configuring template should throw exception`() = runBlocking {
        val quackHook = QuackHook("https://example.com")
        quackHook.send {
            // Nothing here
        }
        Unit
    }

    @Test
    fun `direct send with template should work`() = runBlocking {
        val mockTransport = MockTransport()
        val quackHook = QuackHook("https://example.com", mockTransport)

        val template = object : WebhookTemplate {
            override fun toJson() = JsonObject(emptyMap())
        }

        val response = quackHook.send(template)
        assertEquals(200, response.code)
    }
}
