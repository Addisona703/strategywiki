package com.strategywiki.copilot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan({
        "com.strategywiki.copilot.knowledge.mapper",
        "com.strategywiki.copilot.chat.mapper",
        "com.strategywiki.copilot.log.mapper",
        "com.strategywiki.copilot.rule.mapper",
        "com.strategywiki.copilot.feedback.mapper"
})
public class StrategyWikiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StrategyWikiApplication.class, args);
    }
}
