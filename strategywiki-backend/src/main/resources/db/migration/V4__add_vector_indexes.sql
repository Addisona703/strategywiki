CREATE INDEX IF NOT EXISTS idx_wiki_document_category
    ON wiki_document(category);

CREATE INDEX IF NOT EXISTS idx_wiki_document_status
    ON wiki_document(status);

CREATE INDEX IF NOT EXISTS idx_wiki_document_metadata_json
    ON wiki_document USING gin (metadata_json);

CREATE INDEX IF NOT EXISTS idx_wiki_chunk_document_id
    ON wiki_chunk(document_id);

CREATE INDEX IF NOT EXISTS idx_wiki_chunk_enabled
    ON wiki_chunk(enabled);

CREATE INDEX IF NOT EXISTS idx_wiki_chunk_metadata_json
    ON wiki_chunk USING gin (metadata_json);

CREATE INDEX IF NOT EXISTS idx_wiki_chunk_embedding_hnsw
    ON wiki_chunk USING hnsw (embedding vector_cosine_ops);

CREATE INDEX IF NOT EXISTS idx_strategy_rule_scenario_enabled_priority
    ON strategy_rule(scenario, enabled, priority DESC);

CREATE INDEX IF NOT EXISTS idx_strategy_rule_conditions_json
    ON strategy_rule USING gin (conditions_json);

CREATE INDEX IF NOT EXISTS idx_chat_message_session_id
    ON chat_message(session_id);

CREATE INDEX IF NOT EXISTS idx_retrieval_log_session_id
    ON retrieval_log(session_id);

CREATE INDEX IF NOT EXISTS idx_retrieval_log_message_id
    ON retrieval_log(message_id);

CREATE INDEX IF NOT EXISTS idx_user_feedback_message_id
    ON user_feedback(message_id);
