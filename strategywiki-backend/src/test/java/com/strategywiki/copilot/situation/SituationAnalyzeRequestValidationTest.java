package com.strategywiki.copilot.situation;

import static org.assertj.core.api.Assertions.assertThat;

import com.strategywiki.copilot.situation.dto.SituationAnalyzeRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class SituationAnalyzeRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsCompleteSituationRequest() {
        SituationAnalyzeRequest request = new SituationAnalyzeRequest(
                "文明6",
                "德国",
                "科技胜利",
                45,
                4,
                List.of("山脉", "丘陵"),
                "阿兹特克",
                "高",
                "我需要决定先铺学院还是补兵"
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rejectsRequiredBlankFieldsAndEmptyTerrains() {
        SituationAnalyzeRequest request = new SituationAnalyzeRequest(
                "",
                " ",
                "",
                45,
                4,
                Collections.emptyList(),
                null,
                null,
                null
        );

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("game", "civilization", "goal", "terrains");
    }

    @Test
    void rejectsOutOfRangeNumbersAndOversizedText() {
        SituationAnalyzeRequest request = new SituationAnalyzeRequest(
                "文明6",
                "德国",
                "科技胜利",
                0,
                201,
                List.of("山脉", "a".repeat(33)),
                "n".repeat(65),
                "t".repeat(33),
                "d".repeat(1001)
        );

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("turn", "cityCount", "terrains[1].<list element>", "neighbor", "neighborThreat", "description");
    }
}
