package com.strategywiki.copilot.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "strategywiki.knowledge")
public record KnowledgeProperties(
        String documentsLocation
) {

    public KnowledgeProperties {
        documentsLocation = documentsLocation == null || documentsLocation.isBlank()
                ? "classpath*:documents/*.md"
                : documentsLocation;
    }
}
