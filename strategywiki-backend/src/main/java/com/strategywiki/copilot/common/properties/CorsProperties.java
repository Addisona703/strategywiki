package com.strategywiki.copilot.common.properties;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "strategywiki.cors")
public record CorsProperties(
        List<String> allowedOrigins,
        List<String> allowedMethods,
        List<String> allowedHeaders,
        Boolean allowCredentials,
        Long maxAge
) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null
                ? List.of(
                        "http://localhost:5173",
                        "http://127.0.0.1:5173",
                        "http://localhost:5174",
                        "http://127.0.0.1:5174"
                )
                : allowedOrigins;
        allowedMethods = allowedMethods == null ? List.of("GET", "POST", "PUT", "DELETE", "OPTIONS") : allowedMethods;
        allowedHeaders = allowedHeaders == null ? List.of("*") : allowedHeaders;
        allowCredentials = allowCredentials == null ? true : allowCredentials;
        maxAge = maxAge == null ? 3600L : maxAge;
    }
}
