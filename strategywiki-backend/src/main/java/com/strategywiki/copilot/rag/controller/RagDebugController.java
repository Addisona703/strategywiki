package com.strategywiki.copilot.rag.controller;

import com.strategywiki.copilot.rag.RagRetriever;
import com.strategywiki.copilot.rag.model.RagSearchResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/rag")
public class RagDebugController {

    private final RagRetriever ragRetriever;

    public RagDebugController(RagRetriever ragRetriever) {
        this.ragRetriever = ragRetriever;
    }

    @GetMapping("/search")
    public RagSearchResponse search(@RequestParam @NotBlank String query) {
        return ragRetriever.search(query);
    }
}
