package com.strategywiki.copilot.situation.controller;

import com.strategywiki.copilot.situation.SituationAnalysisService;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeRequest;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/situation")
public class SituationAnalysisController {

    private final SituationAnalysisService situationAnalysisService;

    public SituationAnalysisController(SituationAnalysisService situationAnalysisService) {
        this.situationAnalysisService = situationAnalysisService;
    }

    @PostMapping("/analyze")
    public SituationAnalyzeResponse analyze(@Valid @RequestBody SituationAnalyzeRequest request) {
        return situationAnalysisService.analyze(request);
    }
}
