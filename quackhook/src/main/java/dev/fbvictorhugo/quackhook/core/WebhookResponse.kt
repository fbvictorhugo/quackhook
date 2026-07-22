package dev.fbvictorhugo.quackhook.core

/**
 * HTTP response returned by the webhook endpoint.
 *
 * - [code]: HTTP status code, or -1 for internal errors.
 * - [message]: response message or error description.
 * - [body]: response body as string when available.
 */
data class WebhookResponse(
    val code: Int,
    val message: String,
    val body: String?
)