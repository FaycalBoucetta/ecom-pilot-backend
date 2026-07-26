package com.ecompilot.repository;

import com.ecompilot.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT m FROM ChatMessage m WHERE (m.sender.id = :userId AND m.recipient.id = :partnerId) OR (m.sender.id = :partnerId AND m.recipient.id = :userId) ORDER BY m.timestamp DESC")
    Page<ChatMessage> findMessagesBetweenUsers(@Param("userId") Long userId, @Param("partnerId") Long partnerId, Pageable pageable);

    @Query("SELECT m FROM ChatMessage m WHERE (m.sender.id = :userId AND m.recipient.id = :partnerId) OR (m.sender.id = :partnerId AND m.recipient.id = :userId) ORDER BY m.timestamp DESC LIMIT 1")
    ChatMessage findTopMessageBetweenUsers(@Param("userId") Long userId, @Param("partnerId") Long partnerId);

    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.sender.id = :partnerId AND m.recipient.id = :userId AND m.status != 'read'")
    long countUnreadMessages(@Param("userId") Long userId, @Param("partnerId") Long partnerId);

    @Query("SELECT m FROM ChatMessage m WHERE m.sender.id = :partnerId AND m.recipient.id = :userId AND m.status != 'read'")
    List<ChatMessage> findUnreadMessagesFromPartner(@Param("userId") Long userId, @Param("partnerId") Long partnerId);
}
