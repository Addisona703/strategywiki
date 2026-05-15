package com.strategywiki.copilot.knowledge;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.strategywiki.copilot.ai.EmbeddingModelClient;
import com.strategywiki.copilot.ai.model.EmbeddingResult;
import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.knowledge.entity.WikiChunkEntity;
import com.strategywiki.copilot.knowledge.entity.WikiDocumentEntity;
import com.strategywiki.copilot.knowledge.mapper.WikiChunkMapper;
import com.strategywiki.copilot.knowledge.mapper.WikiDocumentMapper;
import com.strategywiki.copilot.knowledge.model.DocumentChunkDraft;
import com.strategywiki.copilot.knowledge.model.IngestionResult;
import com.strategywiki.copilot.knowledge.model.KnowledgeDocument;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KnowledgeIngestionService {

    private final MarkdownDocumentLoader documentLoader;
    private final TextCleaner textCleaner;
    private final MarkdownDocumentSplitter documentSplitter;
    private final EmbeddingModelClient embeddingModelClient;
    private final WikiDocumentMapper documentMapper;
    private final WikiChunkMapper chunkMapper;
    private final VectorLiteralFormatter vectorLiteralFormatter;
    private final RagProperties ragProperties;

    public KnowledgeIngestionService(
            MarkdownDocumentLoader documentLoader,
            TextCleaner textCleaner,
            MarkdownDocumentSplitter documentSplitter,
            EmbeddingModelClient embeddingModelClient,
            WikiDocumentMapper documentMapper,
            WikiChunkMapper chunkMapper,
            VectorLiteralFormatter vectorLiteralFormatter,
            RagProperties ragProperties
    ) {
        this.documentLoader = documentLoader;
        this.textCleaner = textCleaner;
        this.documentSplitter = documentSplitter;
        this.embeddingModelClient = embeddingModelClient;
        this.documentMapper = documentMapper;
        this.chunkMapper = chunkMapper;
        this.vectorLiteralFormatter = vectorLiteralFormatter;
        this.ragProperties = ragProperties;
    }

    @Transactional
    public IngestionResult ingestBuiltinDocuments() {
        List<KnowledgeDocument> documents = documentLoader.loadDocuments();
        int chunkCount = 0;
        for (KnowledgeDocument document : documents) {
            String cleanContent = textCleaner.clean(document.content());
            if (cleanContent.isBlank()) {
                continue;
            }
            long documentId = upsertDocument(document);

            chunkMapper.deleteByDocumentId(documentId);
            List<DocumentChunkDraft> chunks = documentSplitter.split(document.title(), cleanContent);
            for (DocumentChunkDraft chunk : chunks) {
                EmbeddingResult embeddingResult = embeddingModelClient.embed(chunk.content());
                List<Double> embedding = embeddingResult.vector();
                validateEmbeddingDimensions(embedding, embeddingResult.model());
                WikiChunkEntity entity = new WikiChunkEntity();
                entity.setDocumentId(documentId);
                entity.setChunkIndex(chunk.chunkIndex());
                entity.setTitle(chunk.title());
                entity.setContent(chunk.content());
                entity.setTokenCount(chunk.tokenCount());
                chunkMapper.insertWithVector(
                        entity,
                        vectorLiteralFormatter.format(embedding),
                        "{\"source\":\"builtin_markdown\"}"
                );
                chunkCount++;
            }
        }
        return new IngestionResult(documents.size(), chunkCount);
    }

    private void validateEmbeddingDimensions(List<Double> embedding, String model) {
        if (embedding.size() != ragProperties.embeddingDimensions()) {
            throw new IllegalStateException(
                    "Embedding vector dimension mismatch for model %s: expected %d but got %d"
                            .formatted(model, ragProperties.embeddingDimensions(), embedding.size())
            );
        }
    }

    private long upsertDocument(KnowledgeDocument document) {
        WikiDocumentEntity existing = documentMapper.selectOne(new LambdaQueryWrapper<WikiDocumentEntity>()
                .eq(WikiDocumentEntity::getSourceUrl, document.sourceUrl())
                .last("LIMIT 1"));
        LocalDateTime now = LocalDateTime.now();
        if (existing != null) {
            documentMapper.markIndexed(existing.getId(), document.title(), document.contentHash());
            return existing.getId();
        }

        WikiDocumentEntity entity = new WikiDocumentEntity();
        entity.setTitle(document.title());
        entity.setCategory("custom");
        entity.setVersion("mvp");
        entity.setSourceType("builtin_markdown");
        entity.setSourceUrl(document.sourceUrl());
        entity.setContentHash(document.contentHash());
        entity.setStatus("indexed");
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        documentMapper.insertBuiltinDocument(entity, "{}");
        return entity.getId();
    }
}
