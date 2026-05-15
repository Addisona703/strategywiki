package com.strategywiki.copilot.rule.model;

import java.util.List;

public record SituationFacts(
        String game,
        String civilization,
        String goal,
        Integer turn,
        Integer cityCount,
        List<String> terrains,
        String neighbor,
        String neighborThreat,
        String description,
        List<String> weaknesses
) {
}
