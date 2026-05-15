package com.strategywiki.copilot.rule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.strategywiki.copilot.rule.entity.StrategyRuleEntity;
import com.strategywiki.copilot.rule.mapper.StrategyRuleMapper;
import com.strategywiki.copilot.rule.model.MatchedRule;
import com.strategywiki.copilot.rule.model.SituationFacts;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class StrategyRuleMatcherTest {

    private final StrategyRuleMapper mapper = Mockito.mock(StrategyRuleMapper.class);
    private final StrategyRuleMatcher matcher = new StrategyRuleMatcher(mapper, new ObjectMapper());

    @Test
    void matchesEnabledSituationRulesByConditionsAndLimit() {
        when(mapper.selectEnabledByScenario(StrategyRuleMatcher.SITUATION_ANALYSIS_SCENARIO))
                .thenReturn(List.of(
                        rule(1L, "科技胜利山脉学院优先", 100,
                                "{\"goal\":\"科技胜利\",\"terrains\":[\"山脉\"]}",
                                "{\"recommendations\":[\"优先在山脉附近规划学院\"],\"risks\":[\"不要裸铺学院\"]}"),
                        rule(2L, "德国工业区", 95,
                                "{\"civilization\":\"德国\",\"goal\":\"科技胜利\"}",
                                "{\"recommendations\":[\"学院后规划工业区\"],\"risks\":[\"生产力不足会拖慢项目\"]}"),
                        rule(3L, "文化补强", 60,
                                "{\"weaknesses\":[\"文化落后\"]}",
                                "{\"recommendations\":[\"补纪念碑\"],\"risks\":[\"政策卡解锁慢\"]}")
                ));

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

        List<MatchedRule> matchedRules = matcher.matchForSituation(facts, 2);

        assertThat(matchedRules).extracting(MatchedRule::name)
                .containsExactly("科技胜利山脉学院优先", "德国工业区");
        assertThat(matchedRules.getFirst().recommendations()).containsExactly("优先在山脉附近规划学院");
        assertThat(matchedRules.getFirst().risks()).containsExactly("不要裸铺学院");
    }

    @Test
    void supportsNumericAndThreatConditions() {
        when(mapper.selectEnabledByScenario(StrategyRuleMatcher.SITUATION_ANALYSIS_SCENARIO))
                .thenReturn(List.of(
                        rule(1L, "前期高威胁邻居优先防御", 90,
                                "{\"maxTurn\":60,\"neighborThreat\":\"高\"}",
                                "{\"recommendations\":[\"补远程单位\"],\"risks\":[\"忽视早战压力\"]}"),
                        rule(2L, "后期规则", 10,
                                "{\"minTurn\":120}",
                                "{\"recommendations\":[\"冲项目\"],\"risks\":[]}")
                ));

        SituationFacts facts = new SituationFacts(
                "文明6",
                "德国",
                "科技胜利",
                45,
                4,
                List.of("山脉"),
                "阿兹特克",
                "高",
                "",
                List.of()
        );

        assertThat(matcher.matchForSituation(facts, 5)).extracting(MatchedRule::name)
                .containsExactly("前期高威胁邻居优先防御");
    }

    private StrategyRuleEntity rule(Long id, String name, Integer priority, String conditionsJson, String actionsJson) {
        StrategyRuleEntity entity = new StrategyRuleEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setScenario(StrategyRuleMatcher.SITUATION_ANALYSIS_SCENARIO);
        entity.setPriority(priority);
        entity.setConditionsJson(conditionsJson);
        entity.setActionsJson(actionsJson);
        entity.setExplanation(name + "说明");
        entity.setEnabled(true);
        return entity;
    }
}
