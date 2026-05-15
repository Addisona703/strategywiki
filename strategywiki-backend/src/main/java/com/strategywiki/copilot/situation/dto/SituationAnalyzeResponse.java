package com.strategywiki.copilot.situation.dto;

import com.strategywiki.copilot.ai.model.AiModelInfo;
import com.strategywiki.copilot.rag.model.SourceInfo;
import java.util.List;

public record SituationAnalyzeResponse(
        String sessionId,
        Long messageId,
        String summary,
        List<String> priorities,
        List<String> techSuggestions,
        List<String> citySuggestions,
        List<String> militarySuggestions,
        List<String> risks,
        String answer,
        AiModelInfo chatModel,
        AiModelInfo embeddingModel,
        List<MatchedRuleInfo> matchedRules,
        List<SourceInfo> sources
) {
}
