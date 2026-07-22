package dev.fbvictorhugo.quackhook.core

import dev.fbvictorhugo.quackhook.transport.HttpTransport
import dev.fbvictorhugo.quackhook.transport.OkHttpTransport

/**
 * Primary client for delivering webhook messages.
 *
 * Construct with a target webhook URL and (optionally) a custom HttpTransport.
 * Use send { ... } with the DSL provided by QuackScope to build and deliver
 * JSON/Discord payloads.
 *
 * Example:
 * val quackHook = QuackHook("https://example.com/api/hook/123")
 * val response = runBlocking { quackHook.send { json { put("k","v") } } }
 */
class QuackHook(
    private val webhookUrl: String,
    private val transport: HttpTransport = OkHttpTransport()
) {

    /**
     * Sends a prepared WebhookTemplate to the configured webhook URL.
     * Returns a [WebhookResponse] containing HTTP status and body.
     */
    suspend fun send(
        template: WebhookTemplate
    ): WebhookResponse {
        return transport.post(webhookUrl, template.toJson())
    }

    /**
     * DSL entry point. Provide a block that configures a [QuackScope] and builds
     * a template (for example `json { ... }` or `discord { ... }`). The resulting
     * template is sent to the webhook.
     *
     * Throws IllegalStateException if no template was configured inside the block.
     */
    suspend fun send(block: QuackScope.() -> Unit): WebhookResponse {
        val scope = QuackScope()
        scope.block()
        val template =
            scope.template ?: throw IllegalStateException("No template configured in DSL block")
        return send(template)
    }

}