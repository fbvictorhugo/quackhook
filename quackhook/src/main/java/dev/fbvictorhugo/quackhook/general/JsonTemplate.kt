package dev.fbvictorhugo.quackhook.general

import dev.fbvictorhugo.quackhook.core.WebhookTemplate
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * Simple builder for constructing a JSON payload as a [WebhookTemplate].
 *
 * Supports putting primitive types, JsonElement values, explicit nulls, and
 * nested objects via putObject { ... }.
 *
 * Example:
 * json {
 *   put("name", "Duck")
 *   putObject("meta") { put("age", 2) }
 * }
 */
class JsonTemplate {
    private val entries = mutableMapOf<String, JsonElement>()

    /** Put a string value under the given key. */
    fun put(key: String, value: String) {
        entries[key] = JsonPrimitive(value)
    }

    /** Put a numeric value under the given key. */
    fun put(key: String, value: Number) {
        entries[key] = JsonPrimitive(value)
    }

    /** Put a boolean value under the given key. */
    fun put(key: String, value: Boolean) {
        entries[key] = JsonPrimitive(value)
    }

    /** Put a raw JsonElement under the given key. */
    fun put(key: String, value: JsonElement) {
        entries[key] = value
    }

    /** Put an explicit null under the given key. */
    fun putNull(key: String) {
        entries[key] = JsonNull
    }

    /** Build a nested object using another JsonTemplate block. */
    fun putObject(key: String, block: JsonTemplate.() -> Unit) {
        val b = JsonTemplate()
        b.block()
        entries[key] = b.build().toJson()
    }

    /** Finalize and return a [WebhookTemplate] that serializes this JSON. */
    fun build(): WebhookTemplate = object : WebhookTemplate {
        override fun toJson(): JsonObject = buildJsonObject {
            for ((k, v) in entries) put(k, v)
        }
    }
}
