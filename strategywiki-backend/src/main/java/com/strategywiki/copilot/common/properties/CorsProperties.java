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
        allowedOrigins = allowedOrigins == null ? List.of("http://localhost:5173") : allowedOrigins;
        allowedMethods = allowedMethods == null ? List.of("GET", "POST", "PUT", "DELETE", "OPTIONS") : allowedMethods;
        allowedHeaders = allowedHeaders == null ? List.of("*") : allowedHeaders;
        allowCredentials = allowCredentials == null ? true : allowCredentials;
        maxAge = maxAge == null ? 3600L : maxAge;
    }
}
