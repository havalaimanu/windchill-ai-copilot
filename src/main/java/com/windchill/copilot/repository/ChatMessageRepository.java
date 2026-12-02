package com.windchill.copilot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.windchill.copilot.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
	// Retrieve latest 20 messages for AI conversation memory
    List<ChatMessage> findTop20ByConversationIdOrderByCreatedAtDesc(
            String conversationId
    );

    // Retrieve all messages when opening an old conversation
    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(
            String conversationId
    );
}
