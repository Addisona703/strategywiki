package com.strategywiki.copilot.chat.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("chat_session")
public class ChatSessionEntity {

    @TableId
    private String id;

    private String title;

    private String summary;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
