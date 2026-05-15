package com.strategywiki.copilot.feedback.dto;

public record FeedbackResponse(
        Long feedbackId,
        Long messageId,
        String rating,
        boolean success
) {
}
