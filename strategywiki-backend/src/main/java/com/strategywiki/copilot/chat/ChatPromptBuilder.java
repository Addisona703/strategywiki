package com.strategywiki.copilot.chat;

import org.springframework.stereotype.Component;

@Component
public class ChatPromptBuilder {

    private static final String SYSTEM_PROMPT = """
            你是 StrategyWiki Copilot，一个面向策略游戏玩家的中文 AI 助手。
            请严格基于参考资料回答用户问题；如果资料不足，请明确说明不确定，不要编造。
            回答要清晰、适合玩家理解，并尽量给出可执行建议。
            对新手问题少堆术语，对机制问题给例子，对攻略问题给明确优先级。
            """;

    public String systemPrompt() {
        return SYSTEM_PROMPT;
    }

    public String userPrompt(String question, String context) {
        String safeContext = context == null || context.isBlank()
                ? "没有检索到可用资料。"
                : context;
        return """
                用户问题：
                %s

                参考资料：
                %s

                请按以下结构输出：
                1. 直接回答
                2. 解释原因
                3. 如有必要，给出下一步建议
                4. 在结尾列出引用来源名称；如果参考资料不足，请说明不足之处
                """.formatted(question, safeContext);
    }
}
