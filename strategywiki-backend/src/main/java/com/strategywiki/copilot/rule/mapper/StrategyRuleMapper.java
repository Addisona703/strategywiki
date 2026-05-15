package com.strategywiki.copilot.rule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.strategywiki.copilot.rule.entity.StrategyRuleEntity;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface StrategyRuleMapper extends BaseMapper<StrategyRuleEntity> {

    @Select("""
            SELECT id,
                   name,
                   scenario,
                   priority,
                   conditions_json::text AS conditions_json,
                   actions_json::text AS actions_json,
                   explanation,
                   enabled,
                   create_time,
                   update_time
            FROM strategy_rule
            WHERE enabled = true
              AND scenario = #{scenario}
            ORDER BY priority DESC, id ASC
            """)
    List<StrategyRuleEntity> selectEnabledByScenario(String scenario);
}
