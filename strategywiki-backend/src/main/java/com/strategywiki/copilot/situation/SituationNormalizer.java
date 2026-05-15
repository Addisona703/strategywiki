package com.strategywiki.copilot.situation;

import com.strategywiki.copilot.rule.model.SituationFacts;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeRequest;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SituationNormalizer {

    public SituationFacts normalize(SituationAnalyzeRequest request) {
        String description = clean(request.description());
        return new SituationFacts(
                clean(request.game()),
                clean(request.civilization()),
                clean(request.goal()),
                request.turn(),
                request.cityCount(),
                normalizeList(request.terrains()),
                clean(request.neighbor()),
                normalizeThreat(request.neighborThreat()),
                description,
                inferWeaknesses(description)
        );
    }

    private List<String> normalizeList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String value : values) {
            String text = clean(value);
            if (!text.isBlank()) {
                normalized.add(text);
            }
        }
        return List.copyOf(normalized);
    }

    private String normalizeThreat(String threat) {
        String text = clean(threat);
        return switch (text.toLowerCase()) {
            case "high", "高威胁", "强", "危险" -> "高";
            case "medium", "mid", "中等", "一般" -> "中";
            case "low", "低威胁", "安全" -> "低";
            default -> text;
        };
    }

    private List<String> inferWeaknesses(String description) {
        if (description == null || description.isBlank()) {
            return List.of();
        }
        Set<String> weaknesses = new LinkedHashSet<>();
        if (description.contains("文化落后") || description.contains("文化低") || description.contains("政策慢")) {
            weaknesses.add("文化落后");
        }
        if (description.contains("金币不足") || description.contains("缺钱") || description.contains("经济差")) {
            weaknesses.add("金币不足");
        }
        return List.copyOf(weaknesses);
    }

    private String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }
}
