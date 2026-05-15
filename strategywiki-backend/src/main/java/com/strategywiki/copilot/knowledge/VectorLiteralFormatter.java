package com.strategywiki.copilot.knowledge;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class VectorLiteralFormatter {

    public String format(List<Double> vector) {
        if (vector == null || vector.isEmpty()) {
            throw new IllegalArgumentException("Embedding vector must not be empty");
        }
        return "[" + String.join(",", vector.stream().map(String::valueOf).toList()) + "]";
    }
}
