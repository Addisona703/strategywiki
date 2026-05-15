package com.strategywiki.copilot.log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("retrieval_log")
public class RetrievalLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sessionId;

    private Long messageId;

    private String query;

    private String matchedRulesJson;

    private String retrievedChunksJson;

    private Integer promptTokens;

    private Integer completionTokens;

    private Long latencyMs;

    private LocalDateTime createTime;
}
