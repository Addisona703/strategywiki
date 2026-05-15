package com.strategywiki.copilot.situation.dto;

import java.util.List;

public record MatchedRuleInfo(
        Long ruleId,
        String name,
        Integer priority,
        String explanation,
        List<String> recommendations,
        List<String> risks
) {
}
