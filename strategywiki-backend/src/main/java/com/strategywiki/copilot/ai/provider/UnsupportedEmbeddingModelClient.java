package com.strategywiki.copilot.ai.provider;

import com.strategywiki.copilot.ai.AiProviderException;
import com.strategywiki.copilot.ai.EmbeddingModelClient;
import com.strategywiki.copilot.ai.model.EmbeddingResult;

public class UnsupportedEmbeddingModelClient implements EmbeddingModelClient {

    private final String providerName;

    public UnsupportedEmbeddingModelClient(String providerName) {
        this.providerName = providerName;
    }

    @Override
    public EmbeddingResult embed(String text) {
        throw new AiProviderException(providerName + " embedding is not supported. Configure DashScope embedding instead.");
    }
}
