package com.windchill.copilot.dto;

import java.util.List;

public record ChatResponse(
        String conversationId,
        String answer,
        List<SourceCitation> sources
) {
}
