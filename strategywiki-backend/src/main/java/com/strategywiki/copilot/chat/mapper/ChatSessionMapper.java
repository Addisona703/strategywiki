package com.strategywiki.copilot.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.strategywiki.copilot.chat.entity.ChatSessionEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ChatSessionMapper extends BaseMapper<ChatSessionEntity> {

    @Update("""
            UPDATE chat_session
            SET update_time = CURRENT_TIMESTAMP
            WHERE id = #{sessionId}
            """)
    int touch(@Param("sessionId") String sessionId);
}
