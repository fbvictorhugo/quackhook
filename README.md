# 🦆 QuackHook

[![Release](https://img.shields.io/github/v/release/fbvictorhugo/quackhook?style=flat)](https://github.com/fbvictorhugo/quackhook/releases)
[![Maven Package](https://img.shields.io/badge/GitHub%20Packages-Available-29903B?logo=github)](https://github.com/fbvictorhugo/quackhook/packages)
[![License](https://img.shields.io/github/license/fbvictorhugo/quackhook?style=flat)](https://github.com/fbvictorhugo/quackhook/blob/main/LICENSE)
![Language](https://img.shields.io/badge/language-Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![AI Assisted](https://img.shields.io/badge/AI-Assisted-0A66C2?style=flat)

**QuackHook** is a lightweight, high-performance, and type-safe webhook client for Kotlin.
It provides a beautiful DSL to craft and send payloads to various services with minimal boilerplate.

Built with **Kotlin Coroutines** and **OkHttp**, it's designed to be easily integrated into any
Kotlin project, whether you're building a backend service, a monitoring tool, or just want to send
automated notifications.

## ✨ Highlights

- **🦆 Fluent DSL**: Write clean and readable code to build complex payloads.
- **🚀 Built for Performance**: Non-blocking requests using Kotlin Coroutines.
- **🛠️ Extensible**: Easily swap the HTTP transport or add support for new services.
- **🎨 Rich Discord Support**: Full control over embeds, mentions, and message formatting.
- **📄 Generic JSON Support**: Send arbitrary JSON data to any webhook-compatible endpoint.

# Flow

## 🔄 Flow

```mermaid
flowchart LR
    Event([⚡ Event]) --> Builder["🎨 Template"]
    Builder --> Template["📝 Message Builder"]
    Template --> Quack{{🦆 QuackHook}}
    Quack --> Payload[📄 JSON Payload]
    Payload --> Destination[(🌐 Webhook Endpoint)]
```

## 🧩 Supported Templates

- [x] JSON Message
- [x] Discord
- [ ] Slack
- [ ] Microsoft Teams

## 📦 Installation

To consume the published package from GitHub Packages, add the repository and dependency to your
`build.gradle.kts`:

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/fbvictorhugo")
        credentials {
            username = project.findProperty("gpr.user")?.toString() ?: System.getenv("GITHUB_ACTOR")
            password = project.findProperty("gpr.key")?.toString() ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("dev.fbvictorhugo:quackhook:x.x.x")
}
```

> If you're using GitHub Actions or any environment with a scoped token, define `GITHUB_ACTOR` and
`GITHUB_TOKEN` or `gpr.user` and `gpr.key` in your `gradle.properties`.

## 🚀 Quick Start

### JSON payload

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

### Discord

See: [Intro to Discord Webhooks](https://support.discord.com/hc/articles/228383668)

QuackHook includes a dedicated DSL that maps directly to
the [Discord Webhook API](https://discord.com/developers/docs/resources/webhook#execute-webhook).

Key Discord capabilities:

- Markdown support in content and embeds
- Multiple embeds in a single message
- Smart timestamp formatting from `Instant` or `Long`
- Fine-grained mention control for `@everyone`, roles, and users
- Forum thread support via `thread_name`

#### A minimal Discord example:

```kotlin
val webhookUrl = "https://discord.com/api/webhooks/..."
val quackHook = QuackHook(webhookUrl)

runBlocking {
    quackHook.send {
        discord {
            username("Quack Commander")
            content("Greetings from the pond! 🦆✨")

            embed {
                title("QuackHook")
                description("A lightweight webhook client for Kotlin.")
            }
        }
    }
}
```

<details>
<summary><bold>Show the complete Discord example</bold></summary>

```kotlin
val webhookUrl = "https://discord.com/api/webhooks/..."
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

                color("#F1C40F")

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

                timestampNow()
            }

            embed {
                description("Join our community and help us build the best webhook library in the pond! 🌊")
                color("#3498DB")
            }
        }
    }
}
```

![DiscordMessage](/screenshots/discord_message.png)

</details>

---

# HTTP client

QuackHook uses OkHttp as its transport layer, which provides a fast and reliable delivery mechanism.
If needed, you can replace or customize the HTTP client in advanced setups.

```kotlin
val customClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .build()

val quackHook = QuackHook(webhookUrl, OkHttpTransport(customClient))
```

# 💡 Testing Tip

For quick manual testing, use the public test endpoint at https://amigododev.com/webhook-catcher.
It accepts JSON payloads and is useful to verify requests without configuring a real service.

