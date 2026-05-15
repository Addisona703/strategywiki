package com.strategywiki.copilot.ai.model;

public record ChatResult(
        String content,
        String provider,
        String model,
        Integer promptTokens,
        Integer completionTokens
) {
}
