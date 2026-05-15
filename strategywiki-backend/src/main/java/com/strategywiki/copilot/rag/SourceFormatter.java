package com.strategywiki.copilot.rag;

import com.strategywiki.copilot.rag.model.RetrievedChunk;
import com.strategywiki.copilot.rag.model.SourceInfo;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SourceFormatter {

    public List<SourceInfo> toSources(List<RetrievedChunk> chunks) {
        Map<String, SourceInfo> sources = new LinkedHashMap<>();
        for (RetrievedChunk chunk : chunks) {
            String key = chunk.documentId() + ":" + chunk.chunkIndex();
            sources.putIfAbsent(key, new SourceInfo(
                    chunk.chunkId(),
                    chunk.documentId(),
                    chunk.documentTitle(),
                    chunk.sourceUrl(),
                    chunk.chunkIndex(),
                    chunk.score()
            ));
        }
        return List.copyOf(sources.values());
    }

    public String toPromptContext(List<RetrievedChunk> chunks) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            RetrievedChunk chunk = chunks.get(i);
            builder.append("[")
                    .append(i + 1)
                    .append("] ")
                    .append(chunk.documentTitle())
                    .append(" / chunk ")
                    .append(chunk.chunkIndex())
                    .append("\n")
                    .append(chunk.content())
                    .append("\n\n");
        }
        return builder.toString().trim();
    }
}
