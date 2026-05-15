package com.strategywiki.copilot.ai.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.common.properties.AiProviderProperties.Provider;
import java.net.http.HttpClient;

public class DashScopeChatModelClient extends OpenAiCompatibleChatModelClient {

    public DashScopeChatModelClient(Provider provider, HttpClient httpClient, ObjectMapper objectMapper) {
        super("dashscope", provider, httpClient, objectMapper);
    }
}
