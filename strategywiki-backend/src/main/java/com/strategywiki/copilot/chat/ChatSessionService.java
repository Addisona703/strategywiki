package com.strategywiki.copilot.chat;

import com.strategywiki.copilot.chat.entity.ChatMessageEntity;
import com.strategywiki.copilot.chat.entity.ChatSessionEntity;
import com.strategywiki.copilot.chat.mapper.ChatMessageMapper;
import com.strategywiki.copilot.chat.mapper.ChatSessionMapper;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatSessionService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    public ChatSessionService(ChatSessionMapper chatSessionMapper, ChatMessageMapper chatMessageMapper) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
    }

    @Transactional
    public String ensureSession(String sessionId, String firstMessage) {
        String resolvedSessionId = normalizeSessionId(sessionId);
        ChatSessionEntity existing = chatSessionMapper.selectById(resolvedSessionId);
        if (existing == null) {
            ChatSessionEntity session = new ChatSessionEntity();
            session.setId(resolvedSessionId);
            session.setTitle(toTitle(firstMessage));
            chatSessionMapper.insert(session);
        } else {
            chatSessionMapper.touch(resolvedSessionId);
        }
        return resolvedSessionId;
    }

    public Long saveUserMessage(String sessionId, String content) {
        return saveMessage(sessionId, "user", content, "{}");
    }

    public Long saveAssistantMessage(String sessionId, String content, String metadataJson) {
        return saveMessage(sessionId, "assistant", content, metadataJson);
    }

    private Long saveMessage(String sessionId, String role, String content, String metadataJson) {
        ChatMessageEntity message = new ChatMessageEntity();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        chatMessageMapper.insertWithMetadata(message, metadataJson == null ? "{}" : metadataJson);
        return message.getId();
    }

    private String normalizeSessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return "chat_" + UUID.randomUUID().toString().replace("-", "");
        }
        return sessionId.trim();
    }

    private String toTitle(String message) {
        String text = message == null ? "新对话" : message.trim().replaceAll("\\s+", " ");
        if (text.isBlank()) {
            return "新对话";
        }
        return text.length() > 40 ? text.substring(0, 40) : text;
    }
}
