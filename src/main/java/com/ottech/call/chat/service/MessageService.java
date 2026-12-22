package com.ottech.call.chat.service;

import com.ottech.call.chat.dto.MessageResponse;
import com.ottech.call.chat.dto.SendMessageRequest;
import com.ottech.call.chat.entity.ChatMessage;
import com.ottech.call.chat.helper.ChatMapper;
import com.ottech.call.chat.repository.ChatMessageRepository;
import com.ottech.call.shared.exception.BadRequestException;
import com.ottech.call.shared.helper.UsernameRules;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final int HISTORY_LIMIT = 100;

    private final ChatMessageRepository repository;
    private final ChatUserService users;
    private final ChatMapper mapper;

    @Transactional
    public MessageResponse send(SendMessageRequest request) {
        String sender = UsernameRules.require(request.sender());
        String recipient = UsernameRules.require(request.recipient());
        if (sender.equals(recipient)) {
            throw new BadRequestException("You cannot message yourself");
        }
        users.requireExists(sender);
        users.requireExists(recipient);

        ChatMessage saved = repository.save(ChatMessage.builder()
                .sender(sender)
                .recipient(recipient)
                .content(request.content().trim())
                .build());
        return mapper.toMessage(saved);
    }

    /**
     * Messages between viewer and peer. With afterId = 0 returns the latest page of history,
     * otherwise only messages newer than afterId. Marks the peer's messages as seen.
     */
    @Transactional
    public List<MessageResponse> conversation(String viewerRaw, String peerRaw, long afterId) {
        String viewer = UsernameRules.require(viewerRaw);
        String peer = UsernameRules.require(peerRaw);
        users.requireExists(viewer);
        users.requireExists(peer);

        repository.markSeen(peer, viewer);

        List<ChatMessage> found;
        if (afterId <= 0) {
            found = new ArrayList<>(repository.findLatest(viewer, peer, PageRequest.of(0, HISTORY_LIMIT)));
            Collections.reverse(found);
        } else {
            found = repository.findAfter(viewer, peer, afterId);
        }
        return found.stream().map(mapper::toMessage).toList();
    }

    /** Unread message count per sender. */
    @Transactional(readOnly = true)
    public Map<String, Long> unread(String userRaw) {
        String user = UsernameRules.require(userRaw);
        Map<String, Long> result = new HashMap<>();
        repository.countUnread(user).forEach(row -> result.put(row.getSender(), row.getTotal()));
        return result;
    }
}
