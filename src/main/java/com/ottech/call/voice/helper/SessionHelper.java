package com.ottech.call.voice.helper;

import com.ottech.call.shared.helper.UsernameRules;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

public final class SessionHelper {

    private SessionHelper() {
    }

    /** Reads ?user= from the WebSocket URL. Returns null when missing or invalid. */
    public static String userOf(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) {
            return null;
        }
        String raw = UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("user");
        return UsernameRules.isValid(raw) ? UsernameRules.normalize(raw) : null;
    }
}
