DROP INDEX IF EXISTS idx_wiki_chunk_embedding_hnsw;

UPDATE wiki_chunk
SET embedding = NULL,
    update_time = CURRENT_TIMESTAMP
WHERE embedding IS NOT NULL;

ALTER TABLE wiki_chunk
    ALTER COLUMN embedding TYPE VECTOR(1024);

CREATE INDEX IF NOT EXISTS idx_wiki_chunk_embedding_hnsw
    ON wiki_chunk USING hnsw (embedding vector_cosine_ops);
