package com.ottech.call.voice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ottech.call.shared.helper.UsernameRules;
import com.ottech.call.voice.helper.SessionHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * Relays WebRTC signaling messages (offer, answer, ice, hangup) between two users.
 * Audio never passes through the server.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SignalingService {

    private static final Set<String> ALLOWED_TYPES = Set.of("offer", "answer", "ice", "hangup");

    private final PresenceService presence;
    private final ObjectMapper mapper;

    /** Registers the session. Returns false when the username is invalid or already online. */
    public boolean connect(WebSocketSession session) throws IOException {
        String user = SessionHelper.userOf(session);
        if (user == null || !presence.register(user, session)) {
            log.warn("Rejected WebSocket connection for user '{}'", user);
            return false;
        }
        log.info("User online: {}", user);
        broadcastOnline();
        return true;
    }

    public void relay(WebSocketSession session, String payload) throws IOException {
        String from = SessionHelper.userOf(session);
        if (from == null || presence.find(from).filter(s -> s.getId().equals(session.getId())).isEmpty()) {
            return;
        }

        JsonNode node;
        try {
            node = mapper.readTree(payload);
        } catch (JsonProcessingException e) {
            log.debug("Ignoring malformed signaling message from {}", from);
            return;
        }
        if (!(node instanceof ObjectNode msg) || !ALLOWED_TYPES.contains(msg.path("type").asText())) {
            return;
        }

        String to = UsernameRules.normalize(msg.path("to").asText());
        Optional<WebSocketSession> target = presence.find(to);
        if (target.isPresent()) {
            msg.put("from", from); // set by the server so a client cannot fake the sender
            send(target.get(), msg.toString());
        }
    }

    public void disconnect(WebSocketSession session) throws IOException {
        String user = SessionHelper.userOf(session);
        if (user != null && presence.remove(user, session)) {
            log.info("User offline: {}", user);
            broadcastOnline();
        }
    }

    private void broadcastOnline() throws IOException {
        ObjectNode out = mapper.createObjectNode().put("type", "users");
        out.set("data", mapper.valueToTree(presence.onlineUsers()));
        String json = out.toString();
        for (WebSocketSession s : presence.allSessions()) {
            send(s, json);
        }
    }

    private void send(WebSocketSession session, String json) throws IOException {
        synchronized (session) { // a session allows only one send at a time
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(json));
            }
        }
    }
}
