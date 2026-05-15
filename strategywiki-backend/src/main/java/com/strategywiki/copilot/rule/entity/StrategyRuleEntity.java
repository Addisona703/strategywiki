package com.strategywiki.copilot.rule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("strategy_rule")
public class StrategyRuleEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String scenario;

    private Integer priority;

    private String conditionsJson;

    private String actionsJson;

    private String explanation;

    private Boolean enabled;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
