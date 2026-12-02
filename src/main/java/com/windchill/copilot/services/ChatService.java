
package com.windchill.copilot.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import com.windchill.copilot.dto.ChatMessageResponse;
import com.windchill.copilot.dto.ChatResponse;
import com.windchill.copilot.dto.ConversationResponse;
import com.windchill.copilot.dto.SourceCitation;
import com.windchill.copilot.entity.ChatMessage;
import com.windchill.copilot.repository.ChatConversationRepository;
import com.windchill.copilot.repository.ChatMessageRepository;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final DocumentService documentService;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatConversationRepository chatCenvertionRepository;

    public ChatService(
            ChatClient.Builder builder,
            DocumentService documentService,
            ChatMessageRepository chatMessageRepository,
            ChatConversationRepository chatCenvertionRepository) {

        this.chatClient = builder.build();
        this.documentService = documentService;
        this.chatMessageRepository = chatMessageRepository;
        this.chatCenvertionRepository=chatCenvertionRepository;
    }

    public ChatResponse askQuestion(String conversationId, String question) {

        // Step 1: Retrieve previous conversation messages
        List<ChatMessage> history =
                chatMessageRepository
                        .findTop20ByConversationIdOrderByCreatedAtDesc(
                                conversationId);

        // Convert messages into chronological order
        Collections.reverse(history);

        StringBuilder conversationHistory = new StringBuilder();

        for (ChatMessage message : history) {
            conversationHistory
                    .append(message.getRole())
                    .append(": ")
                    .append(message.getContent())
                    .append("\n");
        }

        // Step 2: Search relevant PDF chunks from pgvector
        List<Document> documents =
                documentService.searchDocuments(question);

        // Step 3: Prepare document context and source details
        StringBuilder context = new StringBuilder();

        List<SourceCitation> sources = new ArrayList<>();
        Set<String> uniqueSources = new LinkedHashSet<>();

        if (documents != null) {

            for (Document document : documents) {

                String fileName = String.valueOf(
                        document.getMetadata().getOrDefault(
                                "source_file", "Unknown file"));

                String pageNumber = String.valueOf(
                        document.getMetadata().getOrDefault(
                                "page_number", "Unknown page"));

                context.append("Source: ")
                        .append(fileName)
                        .append(", Page: ")
                        .append(pageNumber)
                        .append("\n");

                context.append(document.getText())
                        .append("\n\n");

                // Avoid duplicate PDF citations
                String sourceKey = fileName + "|" + pageNumber;

                if (uniqueSources.add(sourceKey)) {
                    sources.add(
                            new SourceCitation(fileName, pageNumber));
                }
            }
        }

        // Step 4: Prepare prompt with conversation history and PDF context
        String prompt = """
                You are a Windchill AI assistant.

                Previous Conversation:
                %s

                Use the previous conversation to understand
                follow-up questions and references such as
                "it", "its", and "that".

                Answer factual questions using the uploaded
                document context and relevant previous answers.

                Do not invent facts or introduce unsupported
                information.

                If the required information is not available
                in the document context or previous conversation,
                clearly say that the uploaded documents do not
                contain the answer.

                Document Context:
                %s

                Current User Question:
                %s
                """.formatted(
                        conversationHistory,
                        context,
                        question);

        // Step 5: Send prompt to Groq
        String answer = chatClient.prompt()   //Starts an LLM request
                .user(prompt)   //	Sends your complete prompt
                .call()           //Executes the request
                .content();  //Gets the generated text answer

        // Step 6: Keep AI answer separate from PDF citations
        String response = answer;

        // Step 7: Save user question in PostgreSQL
        ChatMessage userMessage = new ChatMessage();

        userMessage.setConversationId(conversationId);
        userMessage.setRole("USER");
        userMessage.setContent(question);

        chatMessageRepository.save(userMessage);

        // Step 8: Save AI response in PostgreSQL
        ChatMessage assistantMessage = new ChatMessage();

        assistantMessage.setConversationId(conversationId);
        assistantMessage.setRole("ASSISTANT");
        assistantMessage.setContent(response);

        chatMessageRepository.save(assistantMessage);

        // Step 9: Return answer, conversation ID and citations
        return new ChatResponse(
                conversationId,
                response,
                sources
        );
    }
    

public List<ConversationResponse> getRecentConversations() {

    return chatCenvertionRepository.findAllByOrderByUpdatedAtDesc()
            .stream()
            .map(conversation -> new ConversationResponse(
                    conversation.getId(),
                    conversation.getTitle(),
                    conversation.getCreatedAt(),
                    conversation.getUpdatedAt()
            ))
            .toList();
}

public List<ChatMessageResponse> getConversationMessages(String conversationId) {

    if (!chatCenvertionRepository.existsById(conversationId)) {
        throw new IllegalArgumentException("Conversation not found");
    }

    return chatMessageRepository
            .findByConversationIdOrderByCreatedAtAsc(conversationId)
            .stream()
            .map(message -> new ChatMessageResponse(
                    message.getId(),
                    message.getRole(),
                    message.getContent(),
                    message.getCreatedAt()
            ))
            .toList();
}

    
}
