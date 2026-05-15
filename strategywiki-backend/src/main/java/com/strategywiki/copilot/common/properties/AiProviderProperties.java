package com.strategywiki.copilot.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "strategywiki.ai")
public record AiProviderProperties(
        String chatProvider,
        String embeddingProvider,
        Provider dashscope,
        Provider deepseek
) {

    public AiProviderProperties {
        chatProvider = chatProvider == null ? "dashscope" : chatProvider;
        embeddingProvider = embeddingProvider == null ? "dashscope" : embeddingProvider;
        dashscope = dashscope == null ? Provider.dashscopeDefaults() : dashscope;
        deepseek = deepseek == null ? Provider.deepseekDefaults() : deepseek;
    }

    public record Provider(
            String baseUrl,
            String apiKey,
            String chatModel,
            String embeddingModel
    ) {

        public static Provider dashscopeDefaults() {
            return new Provider(
                    "https://dashscope.aliyuncs.com/compatible-mode/v1",
                    "",
                    "qwen-plus",
                    "text-embedding-v3"
            );
        }

        public static Provider deepseekDefaults() {
            return new Provider(
                    "https://api.deepseek.com",
                    "",
                    "deepseek-chat",
                    ""
            );
        }
    }
}
