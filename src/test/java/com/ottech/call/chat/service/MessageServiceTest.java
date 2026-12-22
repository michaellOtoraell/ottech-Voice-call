package com.ottech.call.chat.service;

import com.ottech.call.chat.dto.SendMessageRequest;
import com.ottech.call.chat.helper.ChatMapper;
import com.ottech.call.chat.repository.ChatMessageRepository;
import com.ottech.call.shared.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    ChatMessageRepository repository;

    @Mock
    ChatUserService users;

    @Mock
    ChatMapper mapper;

    @InjectMocks
    MessageService service;

    @Test
    void rejectsMessageToSelf() {
        SendMessageRequest request = new SendMessageRequest("alice", "alice", "hello");
        assertThrows(BadRequestException.class, () -> service.send(request));
        verifyNoInteractions(repository);
    }
}
