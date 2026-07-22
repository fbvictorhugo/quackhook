package dev.fbvictorhugo.quackhook.transport

import dev.fbvictorhugo.quackhook.core.WebhookResponse
import kotlinx.serialization.json.JsonObject

/**
 * Abstraction over an HTTP transport used to POST JSON payloads to webhooks.
 *
 * Implementations should perform the network request and return a
 * [WebhookResponse]. This abstraction allows swapping the underlying HTTP
 * implementation in tests or advanced configurations.
 */
interface HttpTransport {
    /** POST the given JSON body to the specified URL and return the response. */
    suspend fun post(
        url: String,
        body: JsonObject
    ): WebhookResponse
}