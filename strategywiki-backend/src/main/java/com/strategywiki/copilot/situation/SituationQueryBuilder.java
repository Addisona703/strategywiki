package com.strategywiki.copilot.situation;

import com.strategywiki.copilot.rule.model.SituationFacts;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SituationQueryBuilder {

    public String build(SituationFacts facts) {
        List<String> parts = new ArrayList<>();
        add(parts, facts.game());
        add(parts, facts.civilization());
        add(parts, facts.goal());
        add(parts, facts.turn() == null ? null : facts.turn() + " 回合");
        add(parts, facts.cityCount() == null ? null : facts.cityCount() + " 城");
        if (facts.terrains() != null && !facts.terrains().isEmpty()) {
            parts.add(String.join(" ", facts.terrains()));
        }
        add(parts, facts.neighbor().isBlank() ? null : "邻居 " + facts.neighbor());
        add(parts, facts.neighborThreat().isBlank() ? null : "邻居威胁 " + facts.neighborThreat());
        add(parts, facts.description());
        return String.join(" ", parts);
    }

    private void add(List<String> parts, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(value);
        }
    }
}
