package com.strategywiki.copilot.knowledge.controller;

import com.strategywiki.copilot.knowledge.KnowledgeIngestionService;
import com.strategywiki.copilot.knowledge.model.IngestionResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeIngestionService ingestionService;

    public KnowledgeController(KnowledgeIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/ingest")
    public IngestionResult ingestBuiltinDocuments() {
        return ingestionService.ingestBuiltinDocuments();
    }
}
