package com.strategywiki.copilot.situation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SituationAnalyzeRequest(
        @NotBlank(message = "game 不能为空")
        @Size(max = 64, message = "game 长度不能超过 64")
        String game,

        @NotBlank(message = "civilization 不能为空")
        @Size(max = 64, message = "civilization 长度不能超过 64")
        String civilization,

        @NotBlank(message = "goal 不能为空")
        @Size(max = 64, message = "goal 长度不能超过 64")
        String goal,

        @Min(value = 1, message = "turn 不能小于 1")
        @Max(value = 1000, message = "turn 不能超过 1000")
        Integer turn,

        @Min(value = 1, message = "cityCount 不能小于 1")
        @Max(value = 200, message = "cityCount 不能超过 200")
        Integer cityCount,

        @NotEmpty(message = "terrains 不能为空")
        @Size(max = 12, message = "terrains 最多填写 12 项")
        List<@Size(max = 32, message = "terrain 长度不能超过 32") String> terrains,

        @Size(max = 64, message = "neighbor 长度不能超过 64")
        String neighbor,

        @Size(max = 32, message = "neighborThreat 长度不能超过 32")
        String neighborThreat,

        @Size(max = 1000, message = "description 长度不能超过 1000")
        String description
) {
}
