package com.strategywiki.copilot.rag.model;

import com.strategywiki.copilot.ai.model.AiModelInfo;
import java.util.List;

public record RagSearchResponse(
        String query,
        List<RetrievedChunk> chunks,
        List<SourceInfo> sources,
        String context,
        AiModelInfo embeddingModel
) {
}
