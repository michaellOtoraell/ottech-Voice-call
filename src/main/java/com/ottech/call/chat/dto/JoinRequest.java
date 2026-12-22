package com.ottech.call.chat.dto;

import com.ottech.call.shared.helper.UsernameRules;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record JoinRequest(
        @NotBlank(message = "is required")
        @Pattern(regexp = UsernameRules.REGEX, message = UsernameRules.MESSAGE)
        String username) {
}
