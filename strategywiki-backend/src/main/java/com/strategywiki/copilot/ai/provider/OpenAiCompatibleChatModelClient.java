package com.strategywiki.copilot.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.ai.AiProviderException;
import com.strategywiki.copilot.ai.ChatModelClient;
import com.strategywiki.copilot.ai.model.ChatRequest;
import com.strategywiki.copilot.ai.model.ChatResult;
import com.strategywiki.copilot.common.properties.AiProviderProperties.Provider;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

abstract class OpenAiCompatibleChatModelClient implements ChatModelClient {

    private final String providerName;
    private final Provider provider;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    OpenAiCompatibleChatModelClient(
            String providerName,
            Provider provider,
            HttpClient httpClient,
            ObjectMapper objectMapper
    ) {
        this.providerName = providerName;
        this.provider = provider;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatResult generate(ChatRequest request) {
        ensureApiKey();
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", provider.chatModel());
            payload.put("messages", request.messages());
            payload.put("temperature", request.temperature() == null ? 0.3 : request.temperature());
            if (request.maxTokens() != null) {
                payload.put("max_tokens", request.maxTokens());
            }

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(trimSlash(provider.baseUrl()) + "/chat/completions"))
                    .header("Authorization", "Bearer " + provider.apiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AiProviderException(providerName + " chat request failed: " + response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            JsonNode usage = root.path("usage");
            return new ChatResult(
                    content,
                    providerName,
                    provider.chatModel(),
                    intOrNull(usage, "prompt_tokens"),
                    intOrNull(usage, "completion_tokens")
            );
        } catch (AiProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiProviderException(providerName + " chat request failed", ex);
        }
    }

    private void ensureApiKey() {
        if (provider.apiKey() == null || provider.apiKey().isBlank()) {
            throw new AiProviderException(providerName + " API key is not configured");
        }
    }

    private String trimSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private Integer intOrNull(JsonNode node, String fieldName) {
        JsonNode value = node.path(fieldName);
        return value.isNumber() ? value.asInt() : null;
    }
}
