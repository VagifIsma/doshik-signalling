package com.example.DOSHIK;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final SignallingHandler signallingHandler;

    // Инжектим наш обработчик сообщений (создадим его на следующем шаге)
    public WebSocketConfig(SignallingHandler signallingHandler) {
        this.signallingHandler = signallingHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(signallingHandler, "/signal");
    }
}
