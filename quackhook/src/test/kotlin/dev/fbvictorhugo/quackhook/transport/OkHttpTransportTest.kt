package dev.fbvictorhugo.quackhook.transport

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class OkHttpTransportTest {

    @Test
    fun `post should return error response on invalid URL`() = runBlocking {
        val transport = OkHttpTransport()
        val response = transport.post("https://invalid-url-12345.com", JsonObject(emptyMap()))
        
        assertEquals(-1, response.code)
        assertNotNull(response.message)
    }
}
