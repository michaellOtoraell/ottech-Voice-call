# ottech-call

In-app messaging and app-to-app voice calls. Spring Boot 3.4, Java 21, Maven, PostgreSQL, JPA, Lombok.
The browser UI is plain HTML, JavaScript and Bootstrap (CDN CSS), served by Spring Boot itself.

## Run
1. Start PostgreSQL (or point DB_URL, DB_USERNAME, DB_PASSWORD at your own):
       docker compose up -d
2. Start the app:
       mvn spring-boot:run
3. Open http://localhost:8080 in two browser tabs, join with different names, chat, and press Call.

Tests (no database needed): `mvn test`

## Structure
    com.ottech.call
    |-- voice     controller, service, helper, dto, config, websocket   (calls)
    |-- chat      controller, service, helper, dto, entity, repository   (messaging)
    `-- shared    config, dto (ApiResponse), exception, helper           (used by both)

## REST endpoints (all return { success, message, data, timestamp })
    POST /api/chat/users/join            { "username": "alice" }
    GET  /api/chat/users
    POST /api/chat/messages              { "sender", "recipient", "content" }
    GET  /api/chat/messages?viewer=&peer=&afterId=0
    GET  /api/chat/messages/unread?user=
    GET  /api/voice/online
    GET  /api/voice/config               (STUN servers for WebRTC)
    WS   /ws?user=alice                  (call signaling)

## Notes
- No passwords yet: a username is an identity. Add authentication (JWT) before real use.
- Microphone access needs https, except on localhost.
- Free STUN only. Add a TURN server (coturn) if calls fail on strict networks.
- Chat refreshes by polling every few seconds. WebSocket push can replace it later.
