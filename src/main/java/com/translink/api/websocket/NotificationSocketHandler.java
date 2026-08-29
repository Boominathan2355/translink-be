package com.translink.api.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.translink.api.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pushes notifications to the recipient's open browser tabs.
 *
 * One user may have several sessions (multiple tabs/devices); every one of them
 * gets the event. Dead sessions are dropped on the first failed write.
 */
@Component
public class NotificationSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationSocketHandler.class);

    /** userId -> that user's live sessions. */
    private final Map<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper;

    public NotificationSocketHandler(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = userIdOf(session);
        if (userId == null) return;
        sessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.debug("WS connected user={} sessions={}", userId, sessions.get(userId).size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = userIdOf(session);
        if (userId == null) return;
        Set<WebSocketSession> open = sessions.get(userId);
        if (open == null) return;
        open.remove(session);
        if (open.isEmpty()) sessions.remove(userId);
    }

    /** Fan a freshly created notification out to the recipient's open tabs. */
    public void push(Notification notification, long unreadCount) {
        Set<WebSocketSession> open = sessions.get(notification.getRecipientUserId());
        if (open == null || open.isEmpty()) return;

        String payload;
        try {
            payload = mapper.writeValueAsString(Map.of(
                "type", "notification",
                "unreadCount", unreadCount,
                "notification", notification
            ));
        } catch (IOException e) {
            log.warn("Could not serialize notification {}", notification.getId(), e);
            return;
        }

        TextMessage message = new TextMessage(payload);
        for (WebSocketSession session : open) {
            try {
                // A session is single-threaded for writes; guard concurrent pushes.
                synchronized (session) {
                    if (session.isOpen()) session.sendMessage(message);
                }
            } catch (Exception e) {
                log.debug("Dropping dead WS session for user {}", notification.getRecipientUserId());
                open.remove(session);
            }
        }
    }

    private String userIdOf(WebSocketSession session) {
        Object id = session.getAttributes().get(JwtHandshakeInterceptor.USER_ID);
        return id == null ? null : id.toString();
    }
}
