package com.ottech.call.voice.service;

import com.ottech.call.voice.config.VoiceProperties;
import com.ottech.call.voice.dto.VoiceConfigResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VoiceService {

    private final PresenceService presence;
    private final VoiceProperties properties;

    public List<String> onlineUsers() {
        return presence.onlineUsers();
    }

    public VoiceConfigResponse iceConfig() {
        List<VoiceConfigResponse.IceServer> servers = properties.stunUrls().isEmpty()
                ? List.of()
                : List.of(new VoiceConfigResponse.IceServer(properties.stunUrls()));
        return new VoiceConfigResponse(servers);
    }
}
