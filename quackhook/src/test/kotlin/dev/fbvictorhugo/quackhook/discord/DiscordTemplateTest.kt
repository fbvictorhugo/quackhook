package dev.fbvictorhugo.quackhook.discord

import dev.fbvictorhugo.quackhook.core.QuackHook
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscordTemplateTest {

    @Test
    fun `should support property-style DSL assignment for Discord content and embed fields`() {
        val builder = DiscordBuilder().apply {
            username = "Quack"
            content = "Hello"
            avatarUrl = "http://avatar.url"
            tts = true
            threadName = "My Thread"
            allowedMentions {
                everyone()
                roles("123", "456")
                users("789")
                repliedUser(false)
            }
            embed {
                title = "Embed Title"
                description = "Embed Desc"
                url = "http://embed.url"
                color = 0xFFFFFF
                timestamp = "2024-06-01T12:00:00Z"
                image("http://image.url")
                thumbnail("http://thumb.url")
                author {
                    name("Author")
                    url("http://author.url")
                    iconUrl("http://author.icon")
                }
                footer {
                    text("Footer")
                    iconUrl("http://footer.icon")
                }
                field("f1", "v1", true)
                field {
                    name("f2")
                    value("v2")
                    inline(false)
                }
            }
        }

        val json = builder.build().toJson()

        assertEquals("Quack", json["username"]?.jsonPrimitive?.content)
        assertEquals("Hello", json["content"]?.jsonPrimitive?.content)
        assertEquals("http://avatar.url", json["avatar_url"]?.jsonPrimitive?.content)
        assertEquals(true, json["tts"]?.jsonPrimitive?.boolean)
        assertEquals("My Thread", json["thread_name"]?.jsonPrimitive?.content)
    }

    @Test
    fun `should build correct Discord payload to real send`() {
        val webhookUrl = "https://discord.com/api/webhooks/......"
        val quackHook = QuackHook(webhookUrl)

        val response = runBlocking {
            quackHook.send {
                discord {
                    username("Quack Commander")
                    avatarUrl("https://picsum.photos/200")
                    content("Greetings from the pond! 🦆✨ @everyone")

                    allowedMentions {
                        everyone()
                        repliedUser(true)
                    }

                    embed {
                        title("🚀 QuackHook: The Future of Webhooks")
                        description("Simple, elegant, and extensible webhook client for Kotlin.")
                        url("https://github.com/fbvictorhugo/quackhook")

                        color("#F1C40F") // Yellow like a duck's beak!

                        author {
                            name("Duck Duck")
                            url("https://github.com/fbvictorhugo")
                            iconUrl("https://picsum.photos/200")
                        }

                        thumbnail("https://picsum.photos/200")


                        field(
                            "⭐ Star us on GitHub",
                            "[Click here!](https://github.com/fbvictorhugo/quackhook)",
                            inline = true
                        )
                        field("📦 Version", "`v1.0.0`", inline = true)
                        field("🚀 Status", "Operational", inline = true)

                        field {
                            name("🛠️ Technical Specs")
                            value("Built with Kotlin, Coroutines, and OkHttp. Designed to be lightweight and blazing fast.")
                            inline(false)
                        }

                        image("https://picsum.photos/200")

                        footer {
                            text("QuackHook Library • Keep Quacking!")
                            iconUrl("https://picsum.photos/200")
                        }

                        timestampNow() // timestamp("2024-06-01T12:00:00Z") or timestamp(1231233123)
                    }

                    // A second embed for extra "Quack"
                    embed {
                        description("Join our community and help us build the best webhook library in the pond! 🌊")
                        color("#3498DB")
                    }
                }
            }
        }

        println("Quack Response: ${response.code}")
        assertNotNull(response)
    }

    @Test
    fun `DiscordBuilder should build correct JSON payload`() {
        val builder = DiscordBuilder().apply {
            username("Quack")
            content("Hello")
            avatarUrl("http://avatar.url")
            tts(true)
            threadName("My Thread")
            allowedMentions {
                everyone()
                roles("123", "456")
                users("789")
                repliedUser(false)
            }
            embed {
                title("Embed Title")
                description("Embed Desc")
                url("http://embed.url")
                color("#FFFFFF")
                timestamp(1717243200000L) // 2024-06-01T12:00:00Z
                image("http://image.url")
                thumbnail("http://thumb.url")
                author {
                    name("Author")
                    url("http://author.url")
                    iconUrl("http://author.icon")
                }
                footer {
                    text("Footer")
                    iconUrl("http://footer.icon")
                }
                field("f1", "v1", true)
                field {
                    name("f2")
                    value("v2")
                    inline(false)
                }
            }
        }

        val json = builder.build().toJson()

        assertEquals("Quack", json["username"]?.jsonPrimitive?.content)
        assertEquals("Hello", json["content"]?.jsonPrimitive?.content)
        assertEquals("http://avatar.url", json["avatar_url"]?.jsonPrimitive?.content)
        assertEquals(true, json["tts"]?.jsonPrimitive?.boolean)
        assertEquals("My Thread", json["thread_name"]?.jsonPrimitive?.content)

        val allowed = json["allowed_mentions"] as JsonObject
        assertTrue(allowed["parse"]?.jsonArray?.contains(JsonPrimitive("everyone")) ?: false)
        assertTrue(allowed["roles"]?.jsonArray?.contains(JsonPrimitive("123")) ?: false)
        assertTrue(allowed["users"]?.jsonArray?.contains(JsonPrimitive("789")) ?: false)
        assertEquals(false, allowed["replied_user"]?.jsonPrimitive?.boolean)

        val embeds = json["embeds"]?.jsonArray
        assertNotNull(embeds)
        assertEquals(1, embeds!!.size)

        val embed = embeds[0] as JsonObject
        assertEquals("Embed Title", embed["title"]?.jsonPrimitive?.content)
        assertEquals("Embed Desc", embed["description"]?.jsonPrimitive?.content)
        assertEquals("http://embed.url", embed["url"]?.jsonPrimitive?.content)
        assertEquals(16777215, embed["color"]?.jsonPrimitive?.int) // #FFFFFF
        assertEquals("2024-06-01T12:00:00Z", embed["timestamp"]?.jsonPrimitive?.content)
        assertEquals(
            "http://image.url",
            (embed["image"] as JsonObject)["url"]?.jsonPrimitive?.content
        )
        assertEquals(
            "http://thumb.url",
            (embed["thumbnail"] as JsonObject)["url"]?.jsonPrimitive?.content
        )

        val author = embed["author"] as JsonObject
        assertEquals("Author", author["name"]?.jsonPrimitive?.content)
        assertEquals("http://author.url", author["url"]?.jsonPrimitive?.content)
        assertEquals("http://author.icon", author["icon_url"]?.jsonPrimitive?.content)

        val footer = embed["footer"] as JsonObject
        assertEquals("Footer", footer["text"]?.jsonPrimitive?.content)
        assertEquals("http://footer.icon", footer["icon_url"]?.jsonPrimitive?.content)

        val fields = embed["fields"]?.jsonArray
        assertEquals(2, fields?.size)
        assertEquals("f1", (fields!![0] as JsonObject)["name"]?.jsonPrimitive?.content)
        assertEquals(true, (fields[0] as JsonObject)["inline"]?.jsonPrimitive?.boolean)
        assertEquals("f2", (fields[1] as JsonObject)["name"]?.jsonPrimitive?.content)
        assertEquals(false, (fields[1] as JsonObject)["inline"]?.jsonPrimitive?.boolean)
    }

    @Test
    fun `DiscordBuilder should handle Int color and timestampNow`() {
        val builder = DiscordBuilder().apply {
            embed {
                color(0xFF0000)
                timestampNow()
            }
        }
        val json = builder.build().toJson()
        val embed = (json["embeds"] as JsonArray)[0] as JsonObject
        assertEquals(16711680, embed["color"]?.jsonPrimitive?.int)
        assertNotNull(embed["timestamp"])
    }

    @Test
    fun `DiscordBuilder should handle ISO timestamp string`() {
        val builder = DiscordBuilder().apply {
            embed {
                timestamp("2024-01-01T00:00:00Z")
            }
        }
        val json = builder.build().toJson()
        val embed = (json["embeds"] as JsonArray)[0] as JsonObject
        assertEquals("2024-01-01T00:00:00Z", embed["timestamp"]?.jsonPrimitive?.content)
    }

    @Test
    fun `DiscordBuilder should handle invalid color hex gracefully`() {
        val builder = DiscordBuilder().apply {
            embed {
                color("invalid")
            }
        }
        val json = builder.build().toJson()
        val embed = (json["embeds"] as JsonArray)[0] as JsonObject
        assertFalse(embed.containsKey("color"))
    }
}
