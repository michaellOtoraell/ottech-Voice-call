package com.ottech.call.chat.controller;

import com.ottech.call.chat.dto.MessageResponse;
import com.ottech.call.chat.dto.SendMessageRequest;
import com.ottech.call.chat.service.MessageService;
import com.ottech.call.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService service;

    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponse>> send(@Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.send(request)));
    }

    @GetMapping
    public ApiResponse<List<MessageResponse>> conversation(@RequestParam String viewer,
                                                           @RequestParam String peer,
                                                           @RequestParam(defaultValue = "0") long afterId) {
        return ApiResponse.ok(service.conversation(viewer, peer, afterId));
    }

    @GetMapping("/unread")
    public ApiResponse<Map<String, Long>> unread(@RequestParam String user) {
        return ApiResponse.ok(service.unread(user));
    }
}
