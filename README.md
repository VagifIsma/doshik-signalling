# DOSHIK WebSocket signalling

The signalling module from a WebRTC prototype. A Spring Boot handler relays JSON messages between peers in one shared room. Media stays outside the signalling server.

```mermaid
flowchart LR
    A[Peer A] <--> S[WebSocket relay] <--> B[Peer B]
```

Use JDK 25 and Gradle 9.5.1. Run `gradle test` and then `gradle bootRun`. Connect two local clients to `ws://127.0.0.1:8080/signal`. Send `{"type":"hello","senderId":"a","senderName":"Ada"}` from one and watch the other receive it. Reply to ping with `{"type":"pong"}`.

This local prototype uses same-origin browser checks and binds to loopback. Every connected peer can see messages. It lacks authentication and isolated rooms. Use synthetic data only.
