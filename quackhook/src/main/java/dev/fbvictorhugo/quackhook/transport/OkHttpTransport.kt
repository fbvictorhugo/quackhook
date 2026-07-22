package dev.fbvictorhugo.quackhook.transport

import dev.fbvictorhugo.quackhook.core.WebhookResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Default HttpTransport implementation using OkHttp3.
 *
 * Performs a blocking POST on an IO dispatcher and returns a [WebhookResponse].
 * You can provide a custom [OkHttpClient] to tweak timeouts or add interceptors.
 */
internal class OkHttpTransport(
    private val client: OkHttpClient = OkHttpClient()
) : HttpTransport {
    override suspend fun post(
        url: String,
        body: JsonObject
    ): WebhookResponse = withContext(Dispatchers.IO) {
        try {
            val json = Json.encodeToString(JsonObject.serializer(), body)
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = json.toRequestBody(mediaType)
            val request = Request.Builder().url(url).post(requestBody).build()
            client.newCall(request).execute().use { response ->
                val respBody = response.body.string()
                WebhookResponse(response.code, response.message, respBody)
            }
        } catch (t: Throwable) {
            WebhookResponse(-1, t.message ?: "error", null)
        }
    }
}