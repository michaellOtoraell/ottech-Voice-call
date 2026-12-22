package com.ottech.call.voice.service;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps track of who is online (one WebSocket session per username).
 */
@Service
public class PresenceService {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /** Returns false when the username is already online. */
    public boolean register(String user, WebSocketSession session) {
        return sessions.putIfAbsent(user, session) == null;
    }

    /** Returns true only if this exact session was the registered one. */
    public boolean remove(String user, WebSocketSession session) {
        return sessions.remove(user, session);
    }

    public Optional<WebSocketSession> find(String user) {
        return Optional.ofNullable(sessions.get(user));
    }

    public Collection<WebSocketSession> allSessions() {
        return sessions.values();
    }

    public List<String> onlineUsers() {
        return sessions.keySet().stream().sorted().toList();
    }
}
