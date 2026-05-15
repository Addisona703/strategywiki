package com.strategywiki.copilot.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.strategywiki.copilot.log.entity.RetrievalLogEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;

public interface RetrievalLogMapper extends BaseMapper<RetrievalLogEntity> {

    @Insert("""
            INSERT INTO retrieval_log
                (session_id, message_id, query, matched_rules_json, retrieved_chunks_json,
                 prompt_tokens, completion_tokens, latency_ms)
            VALUES
                (#{entity.sessionId}, #{entity.messageId}, #{entity.query},
                 #{matchedRulesJson}::jsonb, #{retrievedChunksJson}::jsonb,
                 #{entity.promptTokens}, #{entity.completionTokens}, #{entity.latencyMs})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "entity.id")
    int insertWithJson(
            @Param("entity") RetrievalLogEntity entity,
            @Param("matchedRulesJson") String matchedRulesJson,
            @Param("retrievedChunksJson") String retrievedChunksJson
    );
}
