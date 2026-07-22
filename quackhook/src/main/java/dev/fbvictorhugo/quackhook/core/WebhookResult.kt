package dev.fbvictorhugo.quackhook.core


/**
 * Result of a webhook request.
 */
internal sealed interface WebhookResult {

    data class Success(
        val response: WebhookResponse
    ) : WebhookResult

    data class Error(
        val exception: Throwable
    ) : WebhookResult

}