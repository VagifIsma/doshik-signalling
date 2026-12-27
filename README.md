# DOSHIK WebSocket signalling

The signalling module from a WebRTC prototype. A Spring Boot handler relays JSON messages between peers in one shared room. Media stays outside the signalling server.

## Interactive demo

Run `gradle bootRun` and open [the local relay](http://127.0.0.1:8080/). A single page connects two WebSocket clients. Send a message from A, switch to B and reply. Both clients respond to the server heartbeat. No camera, microphone or external connection is needed.

```mermaid
flowchart LR
    A[Peer A] <--> S[WebSocket relay] <--> B[Peer B]
```

Use JDK 25 and Gradle 9.5.1. Run `gradle test` and then `gradle bootRun`. Connect two local clients to `ws://127.0.0.1:8080/signal`. Send `{"type":"hello","senderId":"a","senderName":"Ada"}` from one and watch the other receive it. Reply to ping with `{"type":"pong"}`.

This local prototype uses same-origin browser checks and binds to loopback. Every connected peer can see messages. It lacks authentication and isolated rooms. Use synthetic data only.

## License

[MIT](LICENSE) for the author’s original contributions only. This permission applies only to original material owned by Vagif Ismayilov. It does not cover other contributors' work, third-party code, competition frameworks, datasets, models, artwork or external services. Their respective terms continue to apply.
