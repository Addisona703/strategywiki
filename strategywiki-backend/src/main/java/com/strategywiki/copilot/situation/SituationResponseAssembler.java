package com.strategywiki.copilot.situation;

import com.strategywiki.copilot.ai.model.AiModelInfo;
import com.strategywiki.copilot.rag.model.SourceInfo;
import com.strategywiki.copilot.rule.model.MatchedRule;
import com.strategywiki.copilot.rule.model.SituationFacts;
import com.strategywiki.copilot.situation.dto.MatchedRuleInfo;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeResponse;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SituationResponseAssembler {

    public SituationAnalyzeResponse assemble(
            String sessionId,
            Long messageId,
            SituationFacts facts,
            List<MatchedRule> matchedRules,
            String answer,
            AiModelInfo chatModel,
            AiModelInfo embeddingModel,
            List<SourceInfo> sources
    ) {
        return new SituationAnalyzeResponse(
                sessionId,
                messageId,
                buildSummary(facts),
                recommendations(matchedRules),
                filterRecommendations(matchedRules, "学院", "科研", "科技"),
                filterRecommendations(matchedRules, "城市", "区域", "工业区", "住房", "商业中心", "矿山"),
                filterRecommendations(matchedRules, "防御", "远程单位", "城防", "军事", "侦察"),
                risks(matchedRules),
                answer,
                chatModel,
                embeddingModel,
                matchedRules.stream().map(this::toInfo).toList(),
                sources
        );
    }

    private String buildSummary(SituationFacts facts) {
        String phase = facts.turn() == null ? "当前" : facts.turn() <= 60 ? "前期" : facts.turn() <= 140 ? "中期" : "后期";
        String threat = facts.neighborThreat().isBlank() ? "" : " + " + facts.neighborThreat() + "威胁邻居";
        return "%s是%s%s%s局势。".formatted(
                facts.civilization(),
                facts.goal(),
                phase,
                threat
        );
    }

    private List<String> recommendations(List<MatchedRule> matchedRules) {
        return matchedRules.stream()
                .flatMap(rule -> rule.recommendations().stream())
                .distinct()
                .toList();
    }

    private List<String> filterRecommendations(List<MatchedRule> matchedRules, String... keywords) {
        return recommendations(matchedRules).stream()
                .filter(recommendation -> containsAny(recommendation, keywords))
                .toList();
    }

    private List<String> risks(List<MatchedRule> matchedRules) {
        return matchedRules.stream()
                .flatMap(rule -> rule.risks().stream())
                .distinct()
                .toList();
    }

    private boolean containsAny(String text, String... keywords) {
        if (text == null) {
            return false;
        }
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private MatchedRuleInfo toInfo(MatchedRule rule) {
        return new MatchedRuleInfo(
                rule.ruleId(),
                rule.name(),
                rule.priority(),
                rule.explanation(),
                rule.recommendations(),
                rule.risks()
        );
    }
}
