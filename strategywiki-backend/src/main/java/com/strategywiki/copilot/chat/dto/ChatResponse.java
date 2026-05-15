package com.strategywiki.copilot.chat.dto;

import com.strategywiki.copilot.ai.model.AiModelInfo;
import com.strategywiki.copilot.rag.model.SourceInfo;
import java.util.List;

public record ChatResponse(
        String sessionId,
        Long messageId,
        String answer,
        AiModelInfo chatModel,
        AiModelInfo embeddingModel,
        List<SourceInfo> sources
) {
}
