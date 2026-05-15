package com.strategywiki.copilot.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.strategywiki.copilot.knowledge.entity.WikiChunkEntity;
import com.strategywiki.copilot.rag.model.RetrievedChunk;
import java.util.List;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface WikiChunkMapper extends BaseMapper<WikiChunkEntity> {

    @Delete("DELETE FROM wiki_chunk WHERE document_id = #{documentId}")
    int deleteByDocumentId(@Param("documentId") Long documentId);

    @Insert("""
            INSERT INTO wiki_chunk
                (document_id, chunk_index, title, content, token_count, embedding, metadata_json, enabled)
            VALUES
                (#{entity.documentId}, #{entity.chunkIndex}, #{entity.title}, #{entity.content},
                 #{entity.tokenCount}, #{embeddingVector}::vector, #{metadataJson}::jsonb, true)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "entity.id")
    int insertWithVector(
            @Param("entity") WikiChunkEntity entity,
            @Param("embeddingVector") String embeddingVector,
            @Param("metadataJson") String metadataJson
    );

    @Select("""
            SELECT
                c.id AS chunk_id,
                c.document_id,
                d.title AS document_title,
                d.source_url,
                c.chunk_index,
                c.title,
                c.content,
                GREATEST(0, 1 - (c.embedding <=> #{queryVector}::vector)) AS score
            FROM wiki_chunk c
            JOIN wiki_document d ON d.id = c.document_id
            WHERE c.enabled = true
              AND c.embedding IS NOT NULL
              AND d.status = 'indexed'
            ORDER BY c.embedding <=> #{queryVector}::vector
            LIMIT #{topK}
            """)
    @ConstructorArgs({
            @Arg(column = "chunk_id", javaType = Long.class),
            @Arg(column = "document_id", javaType = Long.class),
            @Arg(column = "document_title", javaType = String.class),
            @Arg(column = "source_url", javaType = String.class),
            @Arg(column = "chunk_index", javaType = Integer.class),
            @Arg(column = "title", javaType = String.class),
            @Arg(column = "content", javaType = String.class),
            @Arg(column = "score", javaType = Double.class)
    })
    List<RetrievedChunk> searchByVector(
            @Param("queryVector") String queryVector,
            @Param("topK") int topK
    );
}
