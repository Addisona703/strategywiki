package com.strategywiki.copilot.feedback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.strategywiki.copilot.chat.entity.ChatMessageEntity;
import com.strategywiki.copilot.chat.mapper.ChatMessageMapper;
import com.strategywiki.copilot.common.exception.BusinessException;
import com.strategywiki.copilot.feedback.dto.FeedbackRequest;
import com.strategywiki.copilot.feedback.dto.FeedbackResponse;
import com.strategywiki.copilot.feedback.entity.UserFeedbackEntity;
import com.strategywiki.copilot.feedback.mapper.UserFeedbackMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class FeedbackServiceTest {

    private final UserFeedbackMapper feedbackMapper = Mockito.mock(UserFeedbackMapper.class);
    private final ChatMessageMapper chatMessageMapper = Mockito.mock(ChatMessageMapper.class);
    private final FeedbackService feedbackService = new FeedbackService(feedbackMapper, chatMessageMapper);

    @Test
    void submitsFeedbackForAssistantMessage() {
        ChatMessageEntity assistantMessage = new ChatMessageEntity();
        assistantMessage.setId(100L);
        assistantMessage.setRole("assistant");
        when(chatMessageMapper.selectById(100L)).thenReturn(assistantMessage);
        doAnswer(invocation -> {
            UserFeedbackEntity entity = invocation.getArgument(0);
            entity.setId(10L);
            return 1;
        }).when(feedbackMapper).insert(any(UserFeedbackEntity.class));

        FeedbackResponse response = feedbackService.submit(new FeedbackRequest(100L, "like", " 回答清楚 "));

        assertThat(response.feedbackId()).isEqualTo(10L);
        assertThat(response.messageId()).isEqualTo(100L);
        assertThat(response.rating()).isEqualTo("like");
        assertThat(response.success()).isTrue();

        ArgumentCaptor<UserFeedbackEntity> captor = ArgumentCaptor.forClass(UserFeedbackEntity.class);
        verify(feedbackMapper).insert(captor.capture());
        assertThat(captor.getValue().getComment()).isEqualTo("回答清楚");
    }

    @Test
    void rejectsMissingMessage() {
        when(chatMessageMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> feedbackService.submit(new FeedbackRequest(999L, "dislike", null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不存在");
    }

    @Test
    void rejectsUserMessage() {
        ChatMessageEntity userMessage = new ChatMessageEntity();
        userMessage.setId(101L);
        userMessage.setRole("user");
        when(chatMessageMapper.selectById(101L)).thenReturn(userMessage);

        assertThatThrownBy(() -> feedbackService.submit(new FeedbackRequest(101L, "like", null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("助手回答");
    }
}
