# 🦆 QuackHook

> QuackHook - Simple, elegant and extensible webhook client for Kotlin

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

### JSON example:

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

### Discord example:

```kotlin
val webhookUrl = "https://discord.com/api/webhooks/......."
val quackHook = QuackHook(webhookUrl)

val response = runBlocking {
    quackHook.send {
        discord {
            username("QuackHook")
            content("see below for the quack")
            embed {
                title("Duck Duck")
                description("QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK QuacK")
                color(0xFFFF00)
            }
        }
    }
}
```

# 💡 Testing tip

For quick manual testing, use the public test endpoint at https://amigododev.com/webhook-catcher. It
accepts JSON payloads and is useful to verify requests without configuring a real service.

# HTTP client

QuackHook uses **OkHttp (okhttp3)** as its HTTP client. This provides a fast and reliable transport for
webhook delivery. You can replace or customize the HTTP client if needed in advanced setups.
