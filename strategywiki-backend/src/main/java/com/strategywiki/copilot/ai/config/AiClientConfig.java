package com.strategywiki.copilot.ai.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.ai.ChatModelClient;
import com.strategywiki.copilot.ai.EmbeddingModelClient;
import com.strategywiki.copilot.ai.provider.DashScopeChatModelClient;
import com.strategywiki.copilot.ai.provider.DashScopeEmbeddingModelClient;
import com.strategywiki.copilot.ai.provider.DeepSeekChatModelClient;
import com.strategywiki.copilot.ai.provider.UnsupportedEmbeddingModelClient;
import com.strategywiki.copilot.common.properties.AiProviderProperties;
import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiClientConfig {

    @Bean
    HttpClient aiHttpClient() {
        return HttpClient.newHttpClient();
    }

    @Bean
    ChatModelClient chatModelClient(
            AiProviderProperties properties,
            HttpClient aiHttpClient,
            ObjectMapper objectMapper
    ) {
        return switch (normalize(properties.chatProvider())) {
            case "deepseek" -> new DeepSeekChatModelClient(properties.deepseek(), aiHttpClient, objectMapper);
            case "dashscope" -> new DashScopeChatModelClient(properties.dashscope(), aiHttpClient, objectMapper);
            default -> throw new IllegalArgumentException("Unsupported chat provider: " + properties.chatProvider());
        };
    }

    @Bean
    EmbeddingModelClient embeddingModelClient(
            AiProviderProperties properties,
            HttpClient aiHttpClient,
            ObjectMapper objectMapper
    ) {
        return switch (normalize(properties.embeddingProvider())) {
            case "dashscope" -> new DashScopeEmbeddingModelClient(properties.dashscope(), aiHttpClient, objectMapper);
            case "deepseek" -> new UnsupportedEmbeddingModelClient("deepseek");
            default -> throw new IllegalArgumentException("Unsupported embedding provider: " + properties.embeddingProvider());
        };
    }

    private String normalize(String provider) {
        return provider == null ? "" : provider.trim().toLowerCase();
    }
}
