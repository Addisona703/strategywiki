package com.strategywiki.copilot.rule.model;

import java.util.List;

public record MatchedRule(
        Long ruleId,
        String name,
        Integer priority,
        String explanation,
        List<String> recommendations,
        List<String> risks
) {
}
