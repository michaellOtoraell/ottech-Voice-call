package com.ottech.call.chat.helper;

import com.ottech.call.chat.dto.MessageResponse;
import com.ottech.call.chat.dto.UserResponse;
import com.ottech.call.chat.entity.ChatMessage;
import com.ottech.call.chat.entity.ChatUser;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {

    public UserResponse toUser(ChatUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getCreatedAt());
    }

    public MessageResponse toMessage(ChatMessage message) {
        return new MessageResponse(message.getId(), message.getSender(), message.getRecipient(),
                message.getContent(), message.getCreatedAt());
    }
}
