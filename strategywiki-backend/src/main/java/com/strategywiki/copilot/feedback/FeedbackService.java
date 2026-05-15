package com.strategywiki.copilot.feedback;

import com.strategywiki.copilot.chat.entity.ChatMessageEntity;
import com.strategywiki.copilot.chat.mapper.ChatMessageMapper;
import com.strategywiki.copilot.common.exception.BusinessException;
import com.strategywiki.copilot.common.response.ErrorCode;
import com.strategywiki.copilot.feedback.dto.FeedbackRequest;
import com.strategywiki.copilot.feedback.dto.FeedbackResponse;
import com.strategywiki.copilot.feedback.entity.UserFeedbackEntity;
import com.strategywiki.copilot.feedback.mapper.UserFeedbackMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {

    private final UserFeedbackMapper userFeedbackMapper;
    private final ChatMessageMapper chatMessageMapper;

    public FeedbackService(UserFeedbackMapper userFeedbackMapper, ChatMessageMapper chatMessageMapper) {
        this.userFeedbackMapper = userFeedbackMapper;
        this.chatMessageMapper = chatMessageMapper;
    }

    @Transactional
    public FeedbackResponse submit(FeedbackRequest request) {
        ChatMessageEntity message = chatMessageMapper.selectById(request.messageId());
        if (message == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "messageId 对应的回答不存在");
        }
        if (!"assistant".equals(message.getRole())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "只能对助手回答提交反馈");
        }

        UserFeedbackEntity entity = new UserFeedbackEntity();
        entity.setMessageId(request.messageId());
        entity.setRating(request.rating());
        entity.setComment(normalizeComment(request.comment()));
        userFeedbackMapper.insert(entity);

        return new FeedbackResponse(entity.getId(), entity.getMessageId(), entity.getRating(), true);
    }

    private String normalizeComment(String comment) {
        if (comment == null || comment.isBlank()) {
            return null;
        }
        return comment.trim();
    }
}
