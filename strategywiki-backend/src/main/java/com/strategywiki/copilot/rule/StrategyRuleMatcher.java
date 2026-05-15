package com.strategywiki.copilot.rule;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.rule.entity.StrategyRuleEntity;
import com.strategywiki.copilot.rule.mapper.StrategyRuleMapper;
import com.strategywiki.copilot.rule.model.MatchedRule;
import com.strategywiki.copilot.rule.model.SituationFacts;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class StrategyRuleMatcher {

    public static final String SITUATION_ANALYSIS_SCENARIO = "situation_analysis";

    private static final TypeReference<Map<String, Object>> JSON_OBJECT_TYPE = new TypeReference<>() {
    };

    private final StrategyRuleMapper strategyRuleMapper;
    private final ObjectMapper objectMapper;

    public StrategyRuleMatcher(StrategyRuleMapper strategyRuleMapper, ObjectMapper objectMapper) {
        this.strategyRuleMapper = strategyRuleMapper;
        this.objectMapper = objectMapper;
    }

    public List<MatchedRule> matchForSituation(SituationFacts facts, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return strategyRuleMapper.selectEnabledByScenario(SITUATION_ANALYSIS_SCENARIO).stream()
                .filter(rule -> matches(readJson(rule.getConditionsJson()), facts))
                .limit(limit)
                .map(this::toMatchedRule)
                .toList();
    }

    boolean matches(Map<String, Object> conditions, SituationFacts facts) {
        for (Map.Entry<String, Object> entry : conditions.entrySet()) {
            if (!matchesCondition(entry.getKey(), entry.getValue(), facts)) {
                return false;
            }
        }
        return true;
    }

    private boolean matchesCondition(String key, Object expected, SituationFacts facts) {
        return switch (key) {
            case "game" -> equalsText(facts.game(), expected);
            case "civilization" -> equalsText(facts.civilization(), expected);
            case "goal" -> equalsText(facts.goal(), expected);
            case "neighbor" -> equalsText(facts.neighbor(), expected);
            case "neighborThreat" -> equalsText(facts.neighborThreat(), expected);
            case "terrains" -> overlaps(facts.terrains(), expected);
            case "weaknesses" -> overlaps(facts.weaknesses(), expected);
            case "minTurn" -> facts.turn() != null && facts.turn() >= asInt(expected);
            case "maxTurn" -> facts.turn() != null && facts.turn() <= asInt(expected);
            case "minCityCount" -> facts.cityCount() != null && facts.cityCount() >= asInt(expected);
            case "maxCityCount" -> facts.cityCount() != null && facts.cityCount() <= asInt(expected);
            default -> false;
        };
    }

    private MatchedRule toMatchedRule(StrategyRuleEntity rule) {
        Map<String, Object> actions = readJson(rule.getActionsJson());
        return new MatchedRule(
                rule.getId(),
                rule.getName(),
                rule.getPriority(),
                rule.getExplanation(),
                asStringList(actions.get("recommendations")),
                asStringList(actions.get("risks"))
        );
    }

    private Map<String, Object> readJson(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, JSON_OBJECT_TYPE);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to parse strategy rule JSON", ex);
        }
    }

    private boolean equalsText(String actual, Object expected) {
        String normalizedActual = normalizeText(actual);
        String normalizedExpected = normalizeText(expected == null ? null : String.valueOf(expected));
        return !normalizedActual.isBlank() && normalizedActual.equals(normalizedExpected);
    }

    private boolean overlaps(List<String> actualValues, Object expected) {
        Set<String> actual = normalizeSet(actualValues);
        Set<String> expectedValues = normalizeSet(asStringList(expected));
        if (actual.isEmpty() || expectedValues.isEmpty()) {
            return false;
        }
        return actual.stream().anyMatch(expectedValues::contains);
    }

    private Set<String> normalizeSet(List<String> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String value : values) {
            String text = normalizeText(value);
            if (!text.isBlank()) {
                normalized.add(text);
            }
        }
        return normalized;
    }

    private List<String> asStringList(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof Iterable<?> iterable) {
            List<String> values = new ArrayList<>();
            for (Object item : iterable) {
                if (item != null) {
                    values.add(String.valueOf(item));
                }
            }
            return values;
        }
        return List.of(String.valueOf(value));
    }

    private int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }
}
