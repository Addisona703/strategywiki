package com.strategywiki.copilot.chat;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChatPromptBuilderTest {

    @Test
    void userPromptIncludesQuestionContextAndNoFabricationGuidance() {
        ChatPromptBuilder builder = new ChatPromptBuilder();

        String prompt = builder.userPrompt("德国适合走科技胜利吗？", "德国适合依靠工业区和生产力推进科技胜利。");

        assertThat(prompt)
                .contains("德国适合走科技胜利吗？")
                .contains("德国适合依靠工业区和生产力推进科技胜利。")
                .contains("引用来源名称")
                .contains("资料不足");
    }

    @Test
    void userPromptMarksEmptyContextAsUnavailable() {
        ChatPromptBuilder builder = new ChatPromptBuilder();

        String prompt = builder.userPrompt("山脉对学院有什么帮助？", "");

        assertThat(prompt).contains("没有检索到可用资料。");
    }
}
