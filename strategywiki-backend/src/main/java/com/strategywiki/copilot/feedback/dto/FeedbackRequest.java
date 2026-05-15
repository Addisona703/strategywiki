package com.strategywiki.copilot.feedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FeedbackRequest(
        @NotNull(message = "messageId 不能为空")
        Long messageId,

        @NotBlank(message = "rating 不能为空")
        @Pattern(regexp = "like|dislike", message = "rating 只能是 like 或 dislike")
        String rating,

        @Size(max = 500, message = "comment 长度不能超过 500")
        String comment
) {
}
