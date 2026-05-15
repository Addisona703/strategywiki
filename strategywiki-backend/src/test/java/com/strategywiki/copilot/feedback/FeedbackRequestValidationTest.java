package com.strategywiki.copilot.feedback;

import static org.assertj.core.api.Assertions.assertThat;

import com.strategywiki.copilot.feedback.dto.FeedbackRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class FeedbackRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsLikeAndDislikeRatings() {
        assertThat(validator.validate(new FeedbackRequest(1L, "like", "不错"))).isEmpty();
        assertThat(validator.validate(new FeedbackRequest(1L, "dislike", null))).isEmpty();
    }

    @Test
    void rejectsInvalidRatingAndLongComment() {
        String longComment = "a".repeat(501);

        assertThat(validator.validate(new FeedbackRequest(1L, "neutral", longComment)))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("rating", "comment");
    }

    @Test
    void rejectsMissingMessageId() {
        assertThat(validator.validate(new FeedbackRequest(null, "like", null)))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("messageId");
    }
}
