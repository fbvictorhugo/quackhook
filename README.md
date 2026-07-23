# 🦆 QuackHook

![Status](https://img.shields.io/badge/status-in%20development-yellow)
![GitHub License](https://img.shields.io/github/license/fbvictorhugo/totem-core)
![Open Source](https://img.shields.io/badge/Open%20Source-Yes-green)
![Kotlin](https://img.shields.io/badge/framework-Kotlin-purple)
![AI Assisted](https://img.shields.io/badge/AI-Assisted-0A66C2)

**QuackHook** is a lightweight, high-performance, and type-safe webhook client for Kotlin. It provides a beautiful DSL to craft and send payloads to various services with minimal boilerplate.

Built with **Kotlin Coroutines** and **OkHttp**, it's designed to be easily integrated into any Kotlin project, whether you're building a backend service, a monitoring tool, or just want to send automated notifications.

### ✨ Key Features
- **🦆 Fluent DSL**: Write clean and readable code to build complex payloads.
- **🚀 Built for Performance**: Non-blocking requests using Kotlin Coroutines.
- **🛠️ Extensible**: Easily swap the HTTP transport or add support for new services.
- **🎨 Rich Discord Support**: Full control over embeds, mentions, and message formatting.
- **📄 Generic JSON Support**: Send arbitrary JSON data to any webhook-compatible endpoint.

# Flow

```mermaid
flowchart LR

    Event([⚡ Event])

    Builder["🎨 Template"]

    Template["📝 Message Builder"]

    Quack{{🦆 QuackHook}}

    Payload[📄 JSON Payload]

    Destination[(🌐 Webhook Endpoint)]

    Event --> Builder
    Builder --> Template
    Template --> Quack
    Quack --> Payload
    Payload --> Destination
```

# Template Supports

- [x] Json Message
- [x] Discord
- [ ] Slack
- [ ] Microsoft Teams

# Usage

### JSON:

```kotlin
val webhookUrl = "https://amigododev.com/api/hook/83d6d4e7418a47ba"
val quackHook = QuackHook(webhookUrl)

val response = runBlocking {
    quackHook.send {
        json {
            put("name", "DuckDuck")
            put("message", "QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK")
        }
    }
}
```

### Discord:

QuackHook provides a comprehensive DSL that maps directly to the [Discord Webhook API](https://discord.com/developers/docs/resources/webhook#execute-webhook). 

**Key Discord Capabilities:**
- **Markdown Support**: Full support for bold, italic, code blocks, and links in content and embeds.
- **Multiple Embeds**: Send up to 10 rich embeds in a single message.
- **Smart Timestamps**: Automatic ISO8601 formatting from `Instant` or `Long`.
- **Advanced Mentions**: Fine-grained control over `@everyone`, roles, and user mentions.
- **Forum Threads**: Support for the `thread_name` property in Forum channels.

Full usage example with all available features:

```kotlin
val webhookUrl = "https://discord.com/api/webhooks/......."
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
```

![DiscordMessage](/screenshots/discord_message.png)

# 💡 Testing tip

For quick manual testing, use the public test endpoint at https://amigododev.com/webhook-catcher. It
accepts JSON payloads and is useful to verify requests without configuring a real service.

# HTTP client

QuackHook uses **OkHttp (okhttp3)** as its HTTP client. This provides a fast and reliable transport
for webhook delivery. You can replace or customize the HTTP client if needed in advanced setups.

```kotlin
val customClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .build()

val quackHook = QuackHook(webhookUrl, OkHttpTransport(customClient))
```
