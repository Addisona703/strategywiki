package com.strategywiki.copilot.feedback.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("user_feedback")
public class UserFeedbackEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long messageId;

    private String rating;

    private String comment;

    private LocalDateTime createTime;
}
