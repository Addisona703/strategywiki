package com.strategywiki.copilot.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.ai.ChatModelClient;
import com.strategywiki.copilot.ai.model.AiModelInfo;
import com.strategywiki.copilot.ai.model.ChatMessage;
import com.strategywiki.copilot.ai.model.ChatResult;
import com.strategywiki.copilot.chat.dto.ChatRequest;
import com.strategywiki.copilot.chat.dto.ChatResponse;
import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.log.RetrievalLogService;
import com.strategywiki.copilot.rag.RagRetriever;
import com.strategywiki.copilot.rag.model.RagSearchResponse;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final RagRetriever ragRetriever;
    private final ChatModelClient chatModelClient;
    private final ChatPromptBuilder promptBuilder;
    private final ChatSessionService chatSessionService;
    private final RetrievalLogService retrievalLogService;
    private final RagProperties ragProperties;
    private final ObjectMapper objectMapper;

    public ChatService(
            RagRetriever ragRetriever,
            ChatModelClient chatModelClient,
            ChatPromptBuilder promptBuilder,
            ChatSessionService chatSessionService,
            RetrievalLogService retrievalLogService,
            RagProperties ragProperties,
            ObjectMapper objectMapper
    ) {
        this.ragRetriever = ragRetriever;
        this.chatModelClient = chatModelClient;
        this.promptBuilder = promptBuilder;
        this.chatSessionService = chatSessionService;
        this.retrievalLogService = retrievalLogService;
        this.ragProperties = ragProperties;
        this.objectMapper = objectMapper;
    }

    public ChatResponse chat(ChatRequest request) {
        long startedAt = System.currentTimeMillis();
        String sessionId = chatSessionService.ensureSession(request.sessionId(), request.message());
        chatSessionService.saveUserMessage(sessionId, request.message());

        RagSearchResponse rag = ragRetriever.search(request.message());
        ChatResult result = chatModelClient.generate(new com.strategywiki.copilot.ai.model.ChatRequest(
                List.of(
                        ChatMessage.system(promptBuilder.systemPrompt()),
                        ChatMessage.user(promptBuilder.userPrompt(request.message(), rag.context()))
                ),
                ragProperties.answerMaxTokens(),
                0.3
        ));

        Long assistantMessageId = chatSessionService.saveAssistantMessage(
                sessionId,
                result.content(),
                toMetadataJson(result.provider(), result.model())
        );
        retrievalLogService.recordChatRetrieval(
                sessionId,
                assistantMessageId,
                rag.query(),
                rag.chunks(),
                result.promptTokens(),
                result.completionTokens(),
                System.currentTimeMillis() - startedAt
        );

        return new ChatResponse(
                sessionId,
                assistantMessageId,
                result.content(),
                new AiModelInfo(result.provider(), result.model()),
                rag.embeddingModel(),
                rag.sources()
        );
    }

    private String toMetadataJson(String provider, String model) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "provider", provider == null ? "" : provider,
                    "model", model == null ? "" : model
            ));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize chat metadata", ex);
        }
    }
}
