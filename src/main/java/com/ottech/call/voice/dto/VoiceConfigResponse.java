package com.ottech.call.voice.dto;

import java.util.List;

public record VoiceConfigResponse(List<IceServer> iceServers) {

    public record IceServer(List<String> urls) {
    }
}
