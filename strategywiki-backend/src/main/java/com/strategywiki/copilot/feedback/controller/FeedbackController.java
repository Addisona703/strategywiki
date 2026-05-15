package com.strategywiki.copilot.feedback.controller;

import com.strategywiki.copilot.feedback.FeedbackService;
import com.strategywiki.copilot.feedback.dto.FeedbackRequest;
import com.strategywiki.copilot.feedback.dto.FeedbackResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public FeedbackResponse submit(@Valid @RequestBody FeedbackRequest request) {
        return feedbackService.submit(request);
    }
}
