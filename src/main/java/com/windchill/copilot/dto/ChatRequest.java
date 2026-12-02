package com.windchill.copilot.dto;

public record ChatRequest(
        String conversationId,
        String question
) {
}

