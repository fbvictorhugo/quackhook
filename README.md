# 🦆 QuackHook
> QuackHook - Simple, elegant and extensible webhook client for Kotlin


# Flow
```mermaid
flowchart LR

    Event([⚡ Event])

    Builder["📝 Message Builder"]

    Template["🎨 Template"]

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

- [x] General Message
- [x] Discord
- [ ] Slack
- [ ] Microsoft Teams
