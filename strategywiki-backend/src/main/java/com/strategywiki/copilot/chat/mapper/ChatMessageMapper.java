package com.strategywiki.copilot.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.strategywiki.copilot.chat.entity.ChatMessageEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;

public interface ChatMessageMapper extends BaseMapper<ChatMessageEntity> {

    @Insert("""
            INSERT INTO chat_message (session_id, role, content, metadata_json)
            VALUES (#{entity.sessionId}, #{entity.role}, #{entity.content}, #{metadataJson}::jsonb)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "entity.id")
    int insertWithMetadata(
            @Param("entity") ChatMessageEntity entity,
            @Param("metadataJson") String metadataJson
    );
}
