package com.strategywiki.copilot.ai.model;

import java.util.List;

public record EmbeddingResult(
        List<Double> vector,
        String provider,
        String model
) {
}
