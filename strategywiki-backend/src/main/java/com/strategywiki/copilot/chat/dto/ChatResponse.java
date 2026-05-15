package com.strategywiki.copilot.chat.dto;

import com.strategywiki.copilot.rag.model.SourceInfo;
import java.util.List;

public record ChatResponse(
        String sessionId,
        Long messageId,
        String answer,
        List<SourceInfo> sources
) {
}
