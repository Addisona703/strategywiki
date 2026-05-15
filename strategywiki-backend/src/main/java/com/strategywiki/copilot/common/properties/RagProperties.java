package com.strategywiki.copilot.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "strategywiki.rag")
public record RagProperties(
        Integer topK,
        Integer maxChunkChars,
        Integer maxContextChars,
        Integer maxRules,
        Integer maxHistoryMessages,
        Integer answerMaxTokens,
        Integer embeddingDimensions
) {

    public RagProperties {
        topK = topK == null ? 5 : topK;
        maxChunkChars = maxChunkChars == null ? 800 : maxChunkChars;
        maxContextChars = maxContextChars == null ? 4000 : maxContextChars;
        maxRules = maxRules == null ? 5 : maxRules;
        maxHistoryMessages = maxHistoryMessages == null ? 4 : maxHistoryMessages;
        answerMaxTokens = answerMaxTokens == null ? 1200 : answerMaxTokens;
        embeddingDimensions = embeddingDimensions == null ? 1536 : embeddingDimensions;
    }
}
