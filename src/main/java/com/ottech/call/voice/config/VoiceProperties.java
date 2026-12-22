package com.ottech.call.voice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app.voice")
public record VoiceProperties(List<String> stunUrls) {

    public VoiceProperties {
        stunUrls = stunUrls == null ? List.of() : List.copyOf(stunUrls);
    }
}
