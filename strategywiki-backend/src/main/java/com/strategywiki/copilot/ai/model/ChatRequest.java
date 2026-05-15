package com.strategywiki.copilot.ai.model;

import java.util.List;

public record ChatRequest(
        List<ChatMessage> messages,
        Integer maxTokens,
        Double temperature
) {
}
