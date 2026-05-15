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
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DashScope embedding model client.
 *
 * @author KEYKB
 */
public class DashScopeEmbeddingModelClient implements EmbeddingModelClient {

    private static final String PROVIDER_NAME = "dashscope";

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
        validateConfig(text);

        try {
            Map<String, Object> payload = Map.of(
                    "model", provider.embeddingModel(),
                    "input", text
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(buildEmbeddingUrl()))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + provider.apiKey())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AiProviderException(
                        "dashscope embedding request failed, status="
                                + response.statusCode()
                                + ", body="
                                + response.body()
                );
            }

            List<Double> vector = parseEmbedding(response.body());

            return new EmbeddingResult(vector, PROVIDER_NAME, provider.embeddingModel());
        } catch (AiProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiProviderException("dashscope embedding request failed", ex);
        }
    }

    private void validateConfig(String text) {
        if (text == null || text.isBlank()) {
            throw new AiProviderException("embedding text must not be blank");
        }
        if (provider.apiKey() == null || provider.apiKey().isBlank()) {
            throw new AiProviderException("dashscope API key is not configured");
        }
        if (provider.baseUrl() == null || provider.baseUrl().isBlank()) {
            throw new AiProviderException("dashscope base url is not configured");
        }
        if (provider.embeddingModel() == null || provider.embeddingModel().isBlank()) {
            throw new AiProviderException("dashscope embedding model is not configured");
        }
    }

    private String buildEmbeddingUrl() {
        return trimSlash(provider.baseUrl()) + "/embeddings";
    }

    private List<Double> parseEmbedding(String responseBody) throws Exception {
        JsonNode embeddingNode = objectMapper.readTree(responseBody)
                .path("data")
                .path(0)
                .path("embedding");

        // 校验是否向量化成功，避免出现空向量
        if (!embeddingNode.isArray() || embeddingNode.isEmpty()) {
            throw new AiProviderException("dashscope embedding response missing embedding: " + responseBody);
        }

        List<Double> vector = new ArrayList<>(embeddingNode.size());
        embeddingNode.forEach(value -> vector.add(value.asDouble()));

        return vector;
    }

    private String trimSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}