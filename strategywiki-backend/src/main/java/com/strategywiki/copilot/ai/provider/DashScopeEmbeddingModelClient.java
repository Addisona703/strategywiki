package com.strategywiki.copilot.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.ai.AiProviderException;
import com.strategywiki.copilot.ai.EmbeddingModelClient;
import com.strategywiki.copilot.ai.model.EmbeddingResult;
import com.strategywiki.copilot.common.properties.AiProviderProperties.Provider;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashScopeEmbeddingModelClient implements EmbeddingModelClient {

    private final Provider provider;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public DashScopeEmbeddingModelClient(Provider provider, HttpClient httpClient, ObjectMapper objectMapper) {
        this.provider = provider;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public EmbeddingResult embed(String text) {
        if (provider.apiKey() == null || provider.apiKey().isBlank()) {
            throw new AiProviderException("dashscope API key is not configured");
        }
        try {
            Map<String, Object> payload = Map.of(
                    "model", provider.embeddingModel(),
                    "input", text
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(trimSlash(provider.baseUrl()) + "/embeddings"))
                    .header("Authorization", "Bearer " + provider.apiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AiProviderException("dashscope embedding request failed: " + response.body());
            }

            JsonNode embeddingNode = objectMapper.readTree(response.body())
                    .path("data")
                    .path(0)
                    .path("embedding");
            List<Double> vector = new ArrayList<>();
            embeddingNode.forEach(value -> vector.add(value.asDouble()));
            return new EmbeddingResult(vector, "dashscope", provider.embeddingModel());
        } catch (AiProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiProviderException("dashscope embedding request failed", ex);
        }
    }

    private String trimSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
