package com.strategywiki.copilot.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.strategywiki.copilot.chat.dto.ChatRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class ChatRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidMessageWithOptionalSessionId() {
        assertThat(validator.validate(new ChatRequest(null, "山脉对学院有什么帮助？"))).isEmpty();
        assertThat(validator.validate(new ChatRequest("chat_session_1", "德国适合走科技胜利吗？"))).isEmpty();
    }

    @Test
    void rejectsBlankMessageAndOversizedFields() {
        ChatRequest request = new ChatRequest("s".repeat(65), " ");

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("sessionId", "message");
    }

    @Test
    void rejectsLongMessage() {
        assertThat(validator.validate(new ChatRequest(null, "a".repeat(1001))))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("message");
    }
}
