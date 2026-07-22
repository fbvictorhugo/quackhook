package dev.fbvictorhugo.quackhook.core

import dev.fbvictorhugo.quackhook.discord.DiscordBuilder
import dev.fbvictorhugo.quackhook.general.JsonTemplate

/**
 * DSL scope available inside QuackHook.send { } blocks.
 *
 * Use the helper methods to choose which template type to build for the
 * webhook payload. After the block executes, the chosen template is available
 * to the QuackHook client for delivery.
 */
class QuackScope {
    internal var template: WebhookTemplate? = null

    /**
     * Configure a Discord payload using the Discord DSL.
     */
    fun discord(block: DiscordBuilder.() -> Unit) {
        val b = DiscordBuilder()
        b.block()
        template = b.build()
    }

    /**
     * Build a generic JSON payload using the JsonTemplate DSL.
     */
    fun json(block: JsonTemplate.() -> Unit) {
        val b = JsonTemplate()
        b.block()
        template = b.build()
    }

    /**
     * Use an already-built WebhookTemplate directly.
     */
    fun template(t: WebhookTemplate) {
        template = t
    }
}
