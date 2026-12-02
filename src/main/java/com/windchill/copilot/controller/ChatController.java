
package com.windchill.copilot.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.windchill.copilot.dto.ChatRequest;
import com.windchill.copilot.dto.ChatResponse;
import com.windchill.copilot.dto.ChatMessageResponse;
import com.windchill.copilot.dto.ConversationResponse;
import com.windchill.copilot.services.ChatService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        String conversationId = request.conversationId();

        if (request.question() == null || request.question().isBlank()) {
            throw new IllegalArgumentException("Question cannot be empty");
        }

        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        return chatService.askQuestion(conversationId, request.question());
    }

    @GetMapping("/conversations")
    public List<ConversationResponse> getRecentConversations() {
        return chatService.getRecentConversations();
    }

    @GetMapping("/{conversationId}")
    public List<ChatMessageResponse> getConversationMessages(
            @PathVariable String conversationId) {

        try {
            return chatService.getConversationMessages(conversationId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    exception.getMessage()
            );
        }
    }
}
