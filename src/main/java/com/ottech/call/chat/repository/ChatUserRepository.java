package com.ottech.call.chat.repository;

import com.ottech.call.chat.entity.ChatUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatUserRepository extends JpaRepository<ChatUser, Long> {

    Optional<ChatUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
