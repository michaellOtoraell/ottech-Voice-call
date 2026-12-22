package com.ottech.call.chat.repository;

import com.ottech.call.chat.entity.ChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    /** Newest first. Used for the first load of a conversation. */
    @Query("select m from ChatMessage m "
            + "where (m.sender = :a and m.recipient = :b) or (m.sender = :b and m.recipient = :a) "
            + "order by m.id desc")
    List<ChatMessage> findLatest(@Param("a") String a, @Param("b") String b, Pageable pageable);

    /** Oldest first. Used for polling new messages. */
    @Query("select m from ChatMessage m "
            + "where m.id > :afterId and ((m.sender = :a and m.recipient = :b) or (m.sender = :b and m.recipient = :a)) "
            + "order by m.id asc")
    List<ChatMessage> findAfter(@Param("a") String a, @Param("b") String b, @Param("afterId") long afterId);

    @Modifying(clearAutomatically = true)
    @Query("update ChatMessage m set m.seen = true "
            + "where m.sender = :sender and m.recipient = :recipient and m.seen = false")
    int markSeen(@Param("sender") String sender, @Param("recipient") String recipient);

    @Query("select m.sender as sender, count(m) as total from ChatMessage m "
            + "where m.recipient = :recipient and m.seen = false group by m.sender")
    List<UnreadCount> countUnread(@Param("recipient") String recipient);

    interface UnreadCount {
        String getSender();

        long getTotal();
    }
}
