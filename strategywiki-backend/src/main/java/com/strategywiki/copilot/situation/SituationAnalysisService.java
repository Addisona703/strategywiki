package com.strategywiki.copilot.situation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.ai.ChatModelClient;
import com.strategywiki.copilot.ai.model.ChatMessage;
import com.strategywiki.copilot.ai.model.ChatResult;
import com.strategywiki.copilot.ai.model.AiModelInfo;
import com.strategywiki.copilot.chat.ChatSessionService;
import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.log.RetrievalLogService;
import com.strategywiki.copilot.rag.RagRetriever;
import com.strategywiki.copilot.rag.model.RagSearchResponse;
import com.strategywiki.copilot.rule.StrategyRuleMatcher;
import com.strategywiki.copilot.rule.model.MatchedRule;
import com.strategywiki.copilot.rule.model.SituationFacts;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeRequest;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeResponse;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SituationAnalysisService {

    private final SituationNormalizer normalizer;
    private final StrategyRuleMatcher ruleMatcher;
    private final SituationQueryBuilder queryBuilder;
    private final RagRetriever ragRetriever;
    private final SituationPromptBuilder promptBuilder;
    private final ChatModelClient chatModelClient;
    private final ChatSessionService chatSessionService;
    private final RetrievalLogService retrievalLogService;
    private final SituationResponseAssembler responseAssembler;
    private final RagProperties ragProperties;
    private final ObjectMapper objectMapper;

    public SituationAnalysisService(
            SituationNormalizer normalizer,
            StrategyRuleMatcher ruleMatcher,
            SituationQueryBuilder queryBuilder,
            RagRetriever ragRetriever,
            SituationPromptBuilder promptBuilder,
            ChatModelClient chatModelClient,
            ChatSessionService chatSessionService,
            RetrievalLogService retrievalLogService,
            SituationResponseAssembler responseAssembler,
            RagProperties ragProperties,
            ObjectMapper objectMapper
    ) {
        this.normalizer = normalizer;
        this.ruleMatcher = ruleMatcher;
        this.queryBuilder = queryBuilder;
        this.ragRetriever = ragRetriever;
        this.promptBuilder = promptBuilder;
        this.chatModelClient = chatModelClient;
        this.chatSessionService = chatSessionService;
        this.retrievalLogService = retrievalLogService;
        this.responseAssembler = responseAssembler;
        this.ragProperties = ragProperties;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SituationAnalyzeResponse analyze(SituationAnalyzeRequest request) {
        long startedAt = System.currentTimeMillis();
        SituationFacts facts = normalizer.normalize(request);
        String query = queryBuilder.build(facts);
        String sessionId = chatSessionService.ensureSession(null, "局势分析：" + query);
        chatSessionService.saveUserMessage(sessionId, toUserMessage(facts));

        List<MatchedRule> matchedRules = ruleMatcher.matchForSituation(facts, ragProperties.maxRules());
        RagSearchResponse rag = ragRetriever.search(query);
        ChatResult result = chatModelClient.generate(new com.strategywiki.copilot.ai.model.ChatRequest(
                List.of(
                        ChatMessage.system(promptBuilder.systemPrompt()),
                        ChatMessage.user(promptBuilder.userPrompt(facts, matchedRules, rag.context()))
                ),
                ragProperties.answerMaxTokens(),
                0.2
        ));

        Long assistantMessageId = chatSessionService.saveAssistantMessage(
                sessionId,
                result.content(),
                toMetadataJson(result.provider(), result.model(), matchedRules)
        );
        retrievalLogService.recordSituationRetrieval(
                sessionId,
                assistantMessageId,
                rag.query(),
                matchedRules,
                rag.chunks(),
                result.promptTokens(),
                result.completionTokens(),
                System.currentTimeMillis() - startedAt
        );

        return responseAssembler.assemble(
                sessionId,
                assistantMessageId,
                facts,
                matchedRules,
                result.content(),
                new AiModelInfo(result.provider(), result.model()),
                rag.embeddingModel(),
                rag.sources()
        );
    }

    private String toUserMessage(SituationFacts facts) {
        return "局势分析：%s %s %s %s回合 %s城 地形:%s 邻居:%s 威胁:%s %s".formatted(
                facts.game(),
                facts.civilization(),
                facts.goal(),
                facts.turn() == null ? "未知" : facts.turn(),
                facts.cityCount() == null ? "未知" : facts.cityCount(),
                String.join("、", facts.terrains()),
                facts.neighbor().isBlank() ? "未提供" : facts.neighbor(),
                facts.neighborThreat().isBlank() ? "未提供" : facts.neighborThreat(),
                facts.description()
        );
    }

    private String toMetadataJson(String provider, String model, List<MatchedRule> matchedRules) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "provider", provider == null ? "" : provider,
                    "model", model == null ? "" : model,
                    "matchedRules", matchedRules
            ));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize situation metadata", ex);
        }
    }
}
