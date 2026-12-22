package com.ottech.call.voice.websocket;

import com.ottech.call.voice.service.SignalingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
@RequiredArgsConstructor
public class SignalingHandler extends TextWebSocketHandler {

    private final SignalingService signaling;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        if (!signaling.connect(session)) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("Invalid or duplicate user"));
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        signaling.relay(session, message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        signaling.disconnect(session);
    }
}
