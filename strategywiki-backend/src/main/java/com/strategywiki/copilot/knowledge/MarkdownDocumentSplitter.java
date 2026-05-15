package com.strategywiki.copilot.knowledge;

import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.knowledge.model.DocumentChunkDraft;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MarkdownDocumentSplitter {

    private final RagProperties ragProperties;

    public MarkdownDocumentSplitter(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    public List<DocumentChunkDraft> split(String title, String content) {
        int maxChars = ragProperties.maxChunkChars();
        int overlapChars = Math.min(100, Math.max(0, maxChars / 5));
        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String paragraph : content.split("\\n\\s*\\n")) {
            String normalized = paragraph.trim();
            if (normalized.isBlank()) {
                continue;
            }
            if (normalized.length() > maxChars) {
                flush(chunks, current);
                splitLongParagraph(chunks, normalized, maxChars, overlapChars);
                continue;
            }
            if (!current.isEmpty() && current.length() + normalized.length() + 2 > maxChars) {
                flush(chunks, current);
            }
            if (!current.isEmpty()) {
                current.append("\n\n");
            }
            current.append(normalized);
        }
        flush(chunks, current);

        List<DocumentChunkDraft> drafts = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            drafts.add(new DocumentChunkDraft(i, title, chunk, estimateTokenCount(chunk)));
        }
        return drafts;
    }

    private void splitLongParagraph(List<String> chunks, String paragraph, int maxChars, int overlapChars) {
        int start = 0;
        while (start < paragraph.length()) {
            int end = Math.min(paragraph.length(), start + maxChars);
            chunks.add(paragraph.substring(start, end).trim());
            if (end == paragraph.length()) {
                break;
            }
            start = Math.max(end - overlapChars, start + 1);
        }
    }

    private void flush(List<String> chunks, StringBuilder current) {
        if (!current.isEmpty()) {
            chunks.add(current.toString());
            current.setLength(0);
        }
    }

    private int estimateTokenCount(String content) {
        return Math.max(1, (int) Math.ceil(content.length() / 1.8));
    }
}
