package dev.fbvictorhugo.quackhook.discord

import dev.fbvictorhugo.quackhook.core.WebhookTemplate
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * DSL builder for crafting Discord-compatible webhook payloads.
 *
 * Use inside QuackScope.send { discord { ... } } to set username, content and
 * embeds. The resulting template serializes to the JSON expected by Discord
 * Incoming Webhooks.
 */
class DiscordBuilder {
    private var username: String? = null
    private var content: String? = null
    private val embeds = mutableListOf<JsonObject>()

    /** Set the message username that will appear in Discord. */
    fun username(u: String) {
        username = u
    }

    /** Set the main content text for the message. */
    fun content(c: String) {
        content = c
    }

    /** Add an embed using the simple [EmbedBuilder] DSL. */
    fun embed(block: EmbedBuilder.() -> Unit) {
        val b = EmbedBuilder()
        b.block()
        embeds.add(b.build())
    }

    /** Build the final [WebhookTemplate] that serializes to Discord JSON. */
    fun build(): WebhookTemplate = object : WebhookTemplate {
        override fun toJson(): JsonObject {
            return buildJsonObject {
                username?.let { put("username", it) }
                content?.let { put("content", it) }
                if (embeds.isNotEmpty()) put("embeds", JsonArray(embeds))
            }
        }
    }

    /** Simple builder for a Discord embed object. */
    class EmbedBuilder {
        private var title: String? = null
        private var description: String? = null
        private var color: Int? = null

        /** Set the embed title. */
        fun title(t: String) {
            title = t
        }

        /** Set the embed description. */
        fun description(d: String) {
            description = d
        }

        /** Set the embed color (RGB integer). */
        fun color(c: Int) {
            color = c
        }

        /** Build the JsonObject representation of the embed. */
        fun build(): JsonObject = buildJsonObject {
            title?.let { put("title", it) }
            description?.let { put("description", it) }
            color?.let { put("color", it) }
        }
    }
}
