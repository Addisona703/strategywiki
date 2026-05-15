package com.strategywiki.copilot.knowledge;

import org.springframework.stereotype.Component;

@Component
public class TextCleaner {

    public String clean(String content) {
        if (content == null) {
            return "";
        }
        return content.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
