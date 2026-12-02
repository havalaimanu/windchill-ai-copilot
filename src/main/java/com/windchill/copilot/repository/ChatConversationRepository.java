package com.windchill.copilot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.windchill.copilot.entity.ChatConversation;

public interface ChatConversationRepository
        extends JpaRepository<ChatConversation, String> {

    List<ChatConversation>findAllByOrderByUpdatedAtDesc();
    
    
}
