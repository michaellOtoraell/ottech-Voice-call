package com.ottech.call.voice.controller;

import com.ottech.call.shared.dto.ApiResponse;
import com.ottech.call.voice.dto.VoiceConfigResponse;
import com.ottech.call.voice.service.VoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/voice")
@RequiredArgsConstructor
public class VoiceController {

    private final VoiceService service;

    @GetMapping("/online")
    public ApiResponse<List<String>> online() {
        return ApiResponse.ok(service.onlineUsers());
    }

    @GetMapping("/config")
    public ApiResponse<VoiceConfigResponse> config() {
        return ApiResponse.ok(service.iceConfig());
    }
}
