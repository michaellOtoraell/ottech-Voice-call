package com.ottech.call.chat.service;

import com.ottech.call.chat.dto.UserResponse;
import com.ottech.call.chat.entity.ChatUser;
import com.ottech.call.chat.helper.ChatMapper;
import com.ottech.call.chat.repository.ChatUserRepository;
import com.ottech.call.shared.exception.NotFoundException;
import com.ottech.call.shared.helper.UsernameRules;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatUserService {

    private final ChatUserRepository repository;
    private final ChatMapper mapper;

    /** Returns the user, creating it on first use. */
    @Transactional
    public UserResponse join(String rawUsername) {
        String username = UsernameRules.require(rawUsername);
        ChatUser user = repository.findByUsername(username)
                .orElseGet(() -> repository.save(ChatUser.builder().username(username).build()));
        return mapper.toUser(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return repository.findAll(Sort.by("username")).stream().map(mapper::toUser).toList();
    }

    @Transactional(readOnly = true)
    public void requireExists(String username) {
        if (!repository.existsByUsername(username)) {
            throw new NotFoundException("User not found: " + username);
        }
    }
}
