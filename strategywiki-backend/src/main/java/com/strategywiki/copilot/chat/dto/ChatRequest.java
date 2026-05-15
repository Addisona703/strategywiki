package com.strategywiki.copilot.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @Size(max = 64, message = "sessionId 长度不能超过 64")
        String sessionId,

        @NotBlank(message = "message 不能为空")
        @Size(max = 1000, message = "message 长度不能超过 1000")
        String message
) {
}
