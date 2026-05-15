package com.strategywiki.copilot.ai.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.common.properties.AiProviderProperties.Provider;
import java.net.http.HttpClient;

public class DeepSeekChatModelClient extends OpenAiCompatibleChatModelClient {

    public DeepSeekChatModelClient(Provider provider, HttpClient httpClient, ObjectMapper objectMapper) {
        super("deepseek", provider, httpClient, objectMapper);
    }
}
