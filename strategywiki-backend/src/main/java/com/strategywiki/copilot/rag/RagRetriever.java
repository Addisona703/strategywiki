package com.strategywiki.copilot.rag;

import com.strategywiki.copilot.ai.EmbeddingModelClient;
import com.strategywiki.copilot.ai.model.AiModelInfo;
import com.strategywiki.copilot.ai.model.EmbeddingResult;
import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.knowledge.VectorLiteralFormatter;
import com.strategywiki.copilot.knowledge.mapper.WikiChunkMapper;
import com.strategywiki.copilot.rag.model.RagSearchResponse;
import com.strategywiki.copilot.rag.model.RetrievedChunk;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RagRetriever {

    private final EmbeddingModelClient embeddingModelClient;
    private final WikiChunkMapper chunkMapper;
    private final RagProperties ragProperties;
    private final RagContextTrimmer contextTrimmer;
    private final SourceFormatter sourceFormatter;
    private final VectorLiteralFormatter vectorLiteralFormatter;

    public RagRetriever(
            EmbeddingModelClient embeddingModelClient,
            WikiChunkMapper chunkMapper,
            RagProperties ragProperties,
            RagContextTrimmer contextTrimmer,
            SourceFormatter sourceFormatter,
            VectorLiteralFormatter vectorLiteralFormatter
    ) {
        this.embeddingModelClient = embeddingModelClient;
        this.chunkMapper = chunkMapper;
        this.ragProperties = ragProperties;
        this.contextTrimmer = contextTrimmer;
        this.sourceFormatter = sourceFormatter;
        this.vectorLiteralFormatter = vectorLiteralFormatter;
    }

    public RagSearchResponse search(String query) {
        EmbeddingResult embedding = embeddingModelClient.embed(query);
        List<Double> queryVector = embedding.vector();
        validateEmbeddingDimensions(queryVector, embedding.model());
        List<RetrievedChunk> chunks = chunkMapper.searchByVector(
                vectorLiteralFormatter.format(queryVector),
                ragProperties.topK()
        );
        List<RetrievedChunk> trimmedChunks = contextTrimmer.trim(chunks);
        return new RagSearchResponse(
                query,
                trimmedChunks,
                sourceFormatter.toSources(trimmedChunks),
                sourceFormatter.toPromptContext(trimmedChunks),
                new AiModelInfo(embedding.provider(), embedding.model())
        );
    }

    private void validateEmbeddingDimensions(List<Double> embedding, String model) {
        if (embedding.size() != ragProperties.embeddingDimensions()) {
            throw new IllegalStateException(
                    "Embedding vector dimension mismatch for model %s: expected %d but got %d"
                            .formatted(model, ragProperties.embeddingDimensions(), embedding.size())
            );
        }
    }
}
