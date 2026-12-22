package com.ottech.call.chat.dto;

import java.time.Instant;

public record MessageResponse(Long id, String sender, String recipient, String content, Instant createdAt) {
}
