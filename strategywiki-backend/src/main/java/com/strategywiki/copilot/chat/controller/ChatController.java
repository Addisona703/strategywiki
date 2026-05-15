package com.strategywiki.copilot.chat.controller;

import com.strategywiki.copilot.chat.ChatService;
import com.strategywiki.copilot.chat.dto.ChatRequest;
import com.strategywiki.copilot.chat.dto.ChatResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Executor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Validated
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final Executor applicationTaskExecutor;

    public ChatController(ChatService chatService, Executor applicationTaskExecutor) {
        this.chatService = chatService;
        this.applicationTaskExecutor = applicationTaskExecutor;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.chat(request);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(
            @RequestParam(required = false) @Size(max = 64, message = "sessionId 长度不能超过 64") String sessionId,
            @RequestParam @NotBlank(message = "message 不能为空") @Size(max = 1000, message = "message 长度不能超过 1000") String message
    ) {
        SseEmitter emitter = new SseEmitter(120_000L);
        applicationTaskExecutor.execute(() -> {
            try {
                ChatResponse response = chatService.chat(new ChatRequest(sessionId, message));
                send(emitter, "meta", Map.of(
                        "sessionId", response.sessionId(),
                        "messageId", response.messageId(),
                        "chatModel", response.chatModel(),
                        "embeddingModel", response.embeddingModel()
                ));
                send(emitter, "answer", response.answer());
                send(emitter, "sources", response.sources());
                send(emitter, "done", "[DONE]");
                emitter.complete();
            } catch (Exception ex) {
                try {
                    send(emitter, "error", ex.getMessage() == null ? "stream failed" : ex.getMessage());
                } catch (IOException ignored) {
                    // The client may already be gone.
                }
                emitter.completeWithError(ex);
            }
        });
        return emitter;
    }

    private void send(SseEmitter emitter, String eventName, Object data) throws IOException {
        emitter.send(SseEmitter.event().name(eventName).data(data));
    }
}
