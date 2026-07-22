package dev.fbvictorhugo.quackhook.core

import kotlinx.serialization.json.JsonObject

/**
 * A serializable template that can be converted to a JSON payload for sending
 * to webhooks. Implementations should return a JsonObject from [toJson].
 */
interface WebhookTemplate {
    /** Convert the template to a JsonObject ready for HTTP transport. */
    fun toJson(): JsonObject
}