package com.ottech.call.chat.dto;

import com.ottech.call.shared.helper.UsernameRules;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank(message = "is required")
        @Pattern(regexp = UsernameRules.REGEX, message = UsernameRules.MESSAGE)
        String sender,

        @NotBlank(message = "is required")
        @Pattern(regexp = UsernameRules.REGEX, message = UsernameRules.MESSAGE)
        String recipient,

        @NotBlank(message = "cannot be empty")
        @Size(max = 2000, message = "must be at most 2000 characters")
        String content) {
}
