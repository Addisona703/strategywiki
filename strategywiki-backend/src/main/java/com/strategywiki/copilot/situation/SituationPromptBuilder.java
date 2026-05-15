package com.strategywiki.copilot.situation;

import com.strategywiki.copilot.rule.model.MatchedRule;
import com.strategywiki.copilot.rule.model.SituationFacts;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SituationPromptBuilder {

    private static final String SYSTEM_PROMPT = """
            你是 StrategyWiki Copilot 的策略游戏局势分析助手。
            请基于玩家局势、命中的确定性策略规则和参考资料生成建议。
            不要编造资料；如果资料不足，请明确说明不确定。
            规则用于稳定策略判断，参考资料用于解释依据和补充细节。
            """;

    public String systemPrompt() {
        return SYSTEM_PROMPT;
    }

    public String userPrompt(SituationFacts facts, List<MatchedRule> matchedRules, String context) {
        String safeContext = context == null || context.isBlank()
                ? "没有检索到可用资料。"
                : context;
        return """
                当前局势：
                %s

                命中规则：
                %s

                参考资料：
                %s

                请按以下结构输出：
                1. 局势判断
                2. 未来 20-30 回合优先级
                3. 科技建议
                4. 城市 / 区域建议
                5. 军事建议
                6. 风险提醒
                7. 引用来源名称
                """.formatted(formatFacts(facts), formatRules(matchedRules), safeContext);
    }

    private String formatFacts(SituationFacts facts) {
        return """
                游戏：%s
                文明 / 国家：%s
                目标路线：%s
                当前回合：%s
                城市数量：%s
                地形特征：%s
                邻居对象：%s
                邻居威胁：%s
                补充描述：%s
                """.formatted(
                facts.game(),
                facts.civilization(),
                facts.goal(),
                facts.turn() == null ? "未提供" : facts.turn(),
                facts.cityCount() == null ? "未提供" : facts.cityCount(),
                facts.terrains() == null || facts.terrains().isEmpty() ? "未提供" : String.join("、", facts.terrains()),
                facts.neighbor().isBlank() ? "未提供" : facts.neighbor(),
                facts.neighborThreat().isBlank() ? "未提供" : facts.neighborThreat(),
                facts.description().isBlank() ? "未提供" : facts.description()
        );
    }

    private String formatRules(List<MatchedRule> matchedRules) {
        if (matchedRules == null || matchedRules.isEmpty()) {
            return "没有命中内置规则。";
        }
        StringBuilder builder = new StringBuilder();
        for (MatchedRule rule : matchedRules) {
            builder.append("- ")
                    .append(rule.name())
                    .append("：")
                    .append(rule.explanation() == null ? "" : rule.explanation())
                    .append("\n  建议：")
                    .append(rule.recommendations().isEmpty() ? "未配置" : String.join("；", rule.recommendations()))
                    .append("\n  风险：")
                    .append(rule.risks().isEmpty() ? "未配置" : String.join("；", rule.risks()))
                    .append('\n');
        }
        return builder.toString();
    }
}
