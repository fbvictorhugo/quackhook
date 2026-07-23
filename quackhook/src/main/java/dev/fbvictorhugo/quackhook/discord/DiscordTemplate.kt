package dev.fbvictorhugo.quackhook.discord

import dev.fbvictorhugo.quackhook.core.WebhookTemplate
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant

/**
 * DSL builder for crafting Discord-compatible webhook payloads.
 *
 * Use inside QuackScope.send { discord { ... } } to set username, content,
 * tts, allowed mentions and embeds. The resulting template serializes to
 * the JSON expected by Discord Incoming Webhooks.
 *
 * Reference: https://discord.com/developers/docs/resources/webhook#execute-webhook
 */
class DiscordBuilder {
    var username: String? = null
    var content: String? = null
    var avatarUrl: String? = null
    var tts: Boolean? = null
    var threadName: String? = null
    var allowedMentions: JsonObject? = null
    private val embeds = mutableListOf<JsonObject>()

    /** Add an embed using the [EmbedBuilder] DSL. */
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
                avatarUrl?.let { put("avatar_url", it) }
                content?.let { put("content", it) }
                tts?.let { put("tts", it) }
                threadName?.let { put("thread_name", it) }
                allowedMentions?.let { put("allowed_mentions", it) }
                if (embeds.isNotEmpty()) put("embeds", JsonArray(embeds))
            }
        }
    }

    /** DSL builder for a Discord embed object. */
    class EmbedBuilder {
        var title: String? = null
        var description: String? = null
        var url: String? = null
        var color: Int? = null
        var timestamp: String? = null // ISO8601 timestamp
        var footer: JsonObject? = null
        var image: JsonObject? = null
        var thumbnail: JsonObject? = null
        var author: JsonObject? = null
        private val fields = mutableListOf<JsonObject>()

        /** Add a field to the embed. */
        fun field(name: String, value: String, inline: Boolean = false) {
            fields.add(buildJsonObject {
                put("name", name)
                put("value", value)
                put("inline", inline)
            })
        }

        /** Add a field to the embed using a DSL block. */
        fun field(block: FieldBuilder.() -> Unit) {
            val builder = FieldBuilder()
            builder.block()
            fields.add(builder.build())
        }

        /** Build the JsonObject representation of the embed. */
        fun build(): JsonObject = buildJsonObject {
            title?.let { put("title", it) }
            description?.let { put("description", it) }
            url?.let { put("url", it) }
            color?.let { put("color", it) }
            timestamp?.let { put("timestamp", it) }
            footer?.let { put("footer", it) }
            image?.let { put("image", it) }
            thumbnail?.let { put("thumbnail", it) }
            author?.let { put("author", it) }
            if (fields.isNotEmpty()) put("fields", JsonArray(fields))
        }
    }

    /** DSL builder for embed footer. */
    class FooterBuilder {
        var text: String? = null
        var iconUrl: String? = null

        fun build(): JsonObject = buildJsonObject {
            text?.let { put("text", it) }
            iconUrl?.let { put("icon_url", it) }
        }
    }

    /** DSL builder for embed author. */
    class AuthorBuilder {
        var name: String? = null
        var url: String? = null
        var iconUrl: String? = null

        fun build(): JsonObject = buildJsonObject {
            name?.let { put("name", it) }
            url?.let { put("url", it) }
            iconUrl?.let { put("icon_url", it) }
        }
    }

    /** DSL builder for embed fields. */
    class FieldBuilder {
        var name: String? = null
        var value: String? = null
        var inline: Boolean? = null

        fun build(): JsonObject = buildJsonObject {
            name?.let { put("name", it) }
            value?.let { put("value", it) }
            inline?.let { put("inline", it) }
        }
    }

    /**
     * DSL builder for message allowed mentions.
     *
     * IMPORTANT: Discord validation rules:
     * 1. If you use [everyone], the message can mention @everyone and @here.
     * 2. If you want to mention specific roles or users, use [roles] or [users] with their IDs.
     *
     * Reference: https://discord.com/developers/docs/resources/channel#allowed-mentions-object
     */
    class AllowedMentionsBuilder {
        val parse = mutableListOf<String>()
        val roles = mutableListOf<String>()
        val users = mutableListOf<String>()
        var repliedUser: Boolean? = null

        fun build(): JsonObject = buildJsonObject {
            if (parse.isNotEmpty()) put("parse", JsonArray(parse.map { JsonPrimitive(it) }))
            if (roles.isNotEmpty()) put("roles", JsonArray(roles.map { JsonPrimitive(it) }))
            if (users.isNotEmpty()) put("users", JsonArray(users.map { JsonPrimitive(it) }))
            repliedUser?.let { put("replied_user", it) }
        }
    }
}

/** Set the message username that will appear in Discord. */
fun DiscordBuilder.username(u: String) {
    username = u
}

/** Set the main content text for the message. */
fun DiscordBuilder.content(c: String) {
    content = c
}

/** Set the avatar URL for the message. */
fun DiscordBuilder.avatarUrl(url: String) {
    avatarUrl = url
}

/** Set if the message should be Text-to-Speech (TTS). */
fun DiscordBuilder.tts(enabled: Boolean) {
    tts = enabled
}

/**
 * Set the thread name (only for Forum or Media channels).
 * This will create a new thread with this name.
 */
fun DiscordBuilder.threadName(name: String) {
    threadName = name
}

/** Configure allowed mentions for the message. */
fun DiscordBuilder.allowedMentions(block: DiscordBuilder.AllowedMentionsBuilder.() -> Unit) {
    val b = DiscordBuilder.AllowedMentionsBuilder()
    b.block()
    allowedMentions = b.build()
}

/** Set the embed title. */
fun DiscordBuilder.EmbedBuilder.title(t: String) {
    title = t
}

/** Set the embed description. */
fun DiscordBuilder.EmbedBuilder.description(d: String) {
    description = d
}

/** Set the embed URL. */
fun DiscordBuilder.EmbedBuilder.url(u: String) {
    url = u
}

/** Set the embed color (RGB integer). */
fun DiscordBuilder.EmbedBuilder.color(c: Int) {
    color = c
}

/** Set the embed color using a Hex string (e.g., "#3498db"). */
fun DiscordBuilder.EmbedBuilder.color(hex: String) {
    val h = hex.removePrefix("#")
    color = h.toIntOrNull(16)
}

/** Set the embed timestamp (ISO8601 string). */
fun DiscordBuilder.EmbedBuilder.timestamp(isoTimestamp: String) {
    timestamp = isoTimestamp
}

/** Set the embed timestamp from epoch milliseconds. */
fun DiscordBuilder.EmbedBuilder.timestamp(millis: Long) {
    timestamp = Instant.ofEpochMilli(millis).toString()
}

/** Set the embed timestamp to the current time. */
fun DiscordBuilder.EmbedBuilder.timestampNow() {
    timestamp = Instant.now().toString()
}

/** Set the embed image URL. */
fun DiscordBuilder.EmbedBuilder.image(url: String) {
    image = buildJsonObject { put("url", url) }
}

/** Set the embed thumbnail URL. */
fun DiscordBuilder.EmbedBuilder.thumbnail(url: String) {
    thumbnail = buildJsonObject { put("url", url) }
}

/** Configure the embed footer. */
fun DiscordBuilder.EmbedBuilder.footer(block: DiscordBuilder.FooterBuilder.() -> Unit) {
    val builder = DiscordBuilder.FooterBuilder()
    builder.block()
    footer = builder.build()
}

/** Configure the embed author. */
fun DiscordBuilder.EmbedBuilder.author(block: DiscordBuilder.AuthorBuilder.() -> Unit) {
    val builder = DiscordBuilder.AuthorBuilder()
    builder.block()
    author = builder.build()
}

/** Set the footer text. */
fun DiscordBuilder.FooterBuilder.text(t: String) {
    text = t
}

/** Set the footer icon URL. */
fun DiscordBuilder.FooterBuilder.iconUrl(url: String) {
    iconUrl = url
}

/** Set the embed author name. */
fun DiscordBuilder.AuthorBuilder.name(n: String) {
    name = n
}

/** Set the embed author URL. */
fun DiscordBuilder.AuthorBuilder.url(u: String) {
    url = u
}

/** Set the embed author icon URL. */
fun DiscordBuilder.AuthorBuilder.iconUrl(url: String) {
    iconUrl = url
}

/** Set the embed field name. */
fun DiscordBuilder.FieldBuilder.name(n: String) {
    name = n
}

/** Set the embed field value. */
fun DiscordBuilder.FieldBuilder.value(v: String) {
    value = v
}

/** Set the embed field inline flag. */
fun DiscordBuilder.FieldBuilder.inline(i: Boolean) {
    inline = i
}

/** Allow mentioning @everyone and @here. */
fun DiscordBuilder.AllowedMentionsBuilder.everyone() {
    parse.add("everyone")
}

/**
 * Specify specific role IDs that can be mentioned in the message content.
 * This prevents accidental mass mentions while allowing specific ones.
 */
fun DiscordBuilder.AllowedMentionsBuilder.roles(vararg ids: String) {
    roles.addAll(ids)
}

/**
 * Specify specific user IDs that can be mentioned in the message content.
 */
fun DiscordBuilder.AllowedMentionsBuilder.users(vararg ids: String) {
    users.addAll(ids)
}

/**
 * Set whether to mention the author of the message being replied to.
 * (Relevant if this webhook is mimicking a reply).
 */
fun DiscordBuilder.AllowedMentionsBuilder.repliedUser(replied: Boolean) {
    repliedUser = replied
}
