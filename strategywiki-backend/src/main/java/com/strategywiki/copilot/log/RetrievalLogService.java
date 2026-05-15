package com.strategywiki.copilot.log;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.log.entity.RetrievalLogEntity;
import com.strategywiki.copilot.log.mapper.RetrievalLogMapper;
import com.strategywiki.copilot.rag.model.RetrievedChunk;
import com.strategywiki.copilot.rule.model.MatchedRule;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RetrievalLogService {

    private final RetrievalLogMapper retrievalLogMapper;
    private final ObjectMapper objectMapper;

    public RetrievalLogService(RetrievalLogMapper retrievalLogMapper, ObjectMapper objectMapper) {
        this.retrievalLogMapper = retrievalLogMapper;
        this.objectMapper = objectMapper;
    }

    public void recordChatRetrieval(
            String sessionId,
            Long messageId,
            String query,
            List<RetrievedChunk> chunks,
            Integer promptTokens,
            Integer completionTokens,
            long latencyMs
    ) {
        RetrievalLogEntity entity = new RetrievalLogEntity();
        entity.setSessionId(sessionId);
        entity.setMessageId(messageId);
        entity.setQuery(query);
        entity.setPromptTokens(promptTokens);
        entity.setCompletionTokens(completionTokens);
        entity.setLatencyMs(latencyMs);
        retrievalLogMapper.insertWithJson(entity, "[]", toJson(chunks));
    }

    public void recordSituationRetrieval(
            String sessionId,
            Long messageId,
            String query,
            List<MatchedRule> matchedRules,
            List<RetrievedChunk> chunks,
            Integer promptTokens,
            Integer completionTokens,
            long latencyMs
    ) {
        RetrievalLogEntity entity = new RetrievalLogEntity();
        entity.setSessionId(sessionId);
        entity.setMessageId(messageId);
        entity.setQuery(query);
        entity.setPromptTokens(promptTokens);
        entity.setCompletionTokens(completionTokens);
        entity.setLatencyMs(latencyMs);
        retrievalLogMapper.insertWithJson(entity, toJson(matchedRules), toJson(chunks));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize retrieval log payload", ex);
        }
    }
}
