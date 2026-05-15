package com.strategywiki.copilot.rag;

import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.rag.model.RetrievedChunk;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RagContextTrimmer {

    private final RagProperties ragProperties;

    public RagContextTrimmer(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    public List<RetrievedChunk> trim(List<RetrievedChunk> chunks) {
        List<RetrievedChunk> result = new ArrayList<>();
        int usedChars = 0;
        for (RetrievedChunk chunk : chunks) {
            String content = chunk.content();
            if (content.length() > ragProperties.maxChunkChars()) {
                content = content.substring(0, ragProperties.maxChunkChars());
            }
            if (usedChars + content.length() > ragProperties.maxContextChars()) {
                break;
            }
            result.add(new RetrievedChunk(
                    chunk.chunkId(),
                    chunk.documentId(),
                    chunk.documentTitle(),
                    chunk.sourceUrl(),
                    chunk.chunkIndex(),
                    chunk.title(),
                    content,
                    chunk.score()
            ));
            usedChars += content.length();
        }
        return result;
    }
}
