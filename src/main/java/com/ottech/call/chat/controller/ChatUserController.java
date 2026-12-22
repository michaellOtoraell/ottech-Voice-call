package com.ottech.call.chat.controller;

import com.ottech.call.chat.dto.JoinRequest;
import com.ottech.call.chat.dto.UserResponse;
import com.ottech.call.chat.service.ChatUserService;
import com.ottech.call.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat/users")
@RequiredArgsConstructor
public class ChatUserController {

    private final ChatUserService service;

    @PostMapping("/join")
    public ApiResponse<UserResponse> join(@Valid @RequestBody JoinRequest request) {
        return ApiResponse.ok(service.join(request.username()));
    }

    @GetMapping
    public ApiResponse<List<UserResponse>> list() {
        return ApiResponse.ok(service.list());
    }
}
