package com.example.DOSHIK;


import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class SignallingHandler extends TextWebSocketHandler {

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        JsonNode jsonNode = objectMapper.readTree(payload);

        // Пинг-Понг: Обновляем таймер жизни сессии
        if (jsonNode.has("type") && jsonNode.get("type").asText().equals("pong")) {
            session.getAttributes().put("lastHeartbeat", System.currentTimeMillis());
            return;
        }

        // Кэшируем данные пользователя
        if (jsonNode.has("senderId")) {
            session.getAttributes().put("peerId", jsonNode.get("senderId").asText());
        }
        if (jsonNode.has("senderName")) {
            session.getAttributes().put("peerName", jsonNode.get("senderName").asText());
        }

        session.getAttributes().put("lastHeartbeat", System.currentTimeMillis());

        // Рассылаем остальным в комнате
        broadcastToRoom(session, message);
    }

    private void broadcastToRoom(WebSocketSession senderSession, TextMessage message) {
        for (WebSocketSession session : rooms.getOrDefault("default", new CopyOnWriteArrayList<>())) {
            if (session.isOpen() && !session.getId().equals(senderSession.getId())) {
                try {
                    send(session, message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        rooms.computeIfAbsent("default", k -> new CopyOnWriteArrayList<>()).add(session);
        session.getAttributes().put("lastHeartbeat", System.currentTimeMillis());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        rooms.getOrDefault("default", new CopyOnWriteArrayList<>()).remove(session);

        String peerId = (String) session.getAttributes().get("peerId");
        String peerName = (String) session.getAttributes().get("peerName");

        if (peerId != null) {
            if (peerName == null || peerName.isEmpty()) peerName = "Участник";
            String leaveMsg = objectMapper.writeValueAsString(java.util.Map.of(
                    "type", "user-left", "senderId", peerId, "senderName", peerName));
            broadcastToRoom(session, new TextMessage(leaveMsg));
        }
    }

    // Планировщик очистки мертвых душ (Зомби-сессий)
    @Scheduled(fixedRate = 30000)
    public void checkZombies() {
        long now = System.currentTimeMillis();
        for (WebSocketSession session : rooms.getOrDefault("default", new CopyOnWriteArrayList<>())) {
            Long lastHeartbeat = (Long) session.getAttributes().get("lastHeartbeat");

            if (lastHeartbeat != null && (now - lastHeartbeat > 65000)) {
                try {
                    session.close(CloseStatus.SESSION_NOT_RELIABLE);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (session.isOpen()) {
                try {
                    send(session, new TextMessage("{\"type\":\"ping\"}"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void send(WebSocketSession session, TextMessage message) throws IOException {
        synchronized (session) {
            if (session.isOpen()) session.sendMessage(message);
        }
    }
}
