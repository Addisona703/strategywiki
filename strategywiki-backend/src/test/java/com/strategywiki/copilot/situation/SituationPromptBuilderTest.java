package com.strategywiki.copilot.situation;

import static org.assertj.core.api.Assertions.assertThat;

import com.strategywiki.copilot.rule.model.MatchedRule;
import com.strategywiki.copilot.rule.model.SituationFacts;
import java.util.List;
import org.junit.jupiter.api.Test;

class SituationPromptBuilderTest {

    private final SituationPromptBuilder promptBuilder = new SituationPromptBuilder();

    @Test
    void buildsPromptWithFactsRulesAndContext() {
        SituationFacts facts = new SituationFacts(
                "文明6",
                "德国",
                "科技胜利",
                45,
                4,
                List.of("山脉", "丘陵"),
                "阿兹特克",
                "高",
                "我不知道接下来该补兵还是铺学院",
                List.of()
        );
        List<MatchedRule> rules = List.of(new MatchedRule(
                1L,
                "科技胜利山脉学院优先",
                100,
                "山脉相邻加成可以显著提高学院价值。",
                List.of("优先在山脉附近规划学院"),
                List.of("不要让边境城市完全裸铺学院")
        ));

        String prompt = promptBuilder.userPrompt(facts, rules, "[来源] 德国科技胜利攻略");

        assertThat(prompt)
                .contains("文明 / 国家：德国")
                .contains("目标路线：科技胜利")
                .contains("地形特征：山脉、丘陵")
                .contains("科技胜利山脉学院优先")
                .contains("优先在山脉附近规划学院")
                .contains("[来源] 德国科技胜利攻略")
                .contains("未来 20-30 回合优先级");
    }
}
