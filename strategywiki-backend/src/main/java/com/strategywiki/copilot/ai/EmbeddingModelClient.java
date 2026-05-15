package com.strategywiki.copilot.ai;

import com.strategywiki.copilot.ai.model.EmbeddingResult;

public interface EmbeddingModelClient {

    EmbeddingResult embed(String text);
}
