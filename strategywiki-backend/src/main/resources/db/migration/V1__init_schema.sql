CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE wiki_document (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    category VARCHAR(64),
    version VARCHAR(64),
    source_type VARCHAR(64),
    source_url TEXT,
    content_hash VARCHAR(128),
    status VARCHAR(32) NOT NULL DEFAULT 'indexed',
    metadata_json JSONB,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wiki_chunk (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES wiki_document(id),
    chunk_index INT NOT NULL,
    title VARCHAR(255),
    content TEXT NOT NULL,
    token_count INT,
    embedding VECTOR(1536),
    metadata_json JSONB,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_wiki_chunk_document_index UNIQUE (document_id, chunk_index)
);

CREATE TABLE strategy_rule (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    scenario VARCHAR(64) NOT NULL,
    priority INT NOT NULL DEFAULT 0,
    conditions_json JSONB NOT NULL,
    actions_json JSONB NOT NULL,
    explanation TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE chat_session (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255),
    summary TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE chat_message (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(64),
    role VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    metadata_json JSONB,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE retrieval_log (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(64),
    message_id BIGINT,
    query TEXT NOT NULL,
    matched_rules_json JSONB,
    retrieved_chunks_json JSONB,
    prompt_tokens INT,
    completion_tokens INT,
    latency_ms BIGINT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_feedback (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT,
    rating VARCHAR(32) NOT NULL,
    comment TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE chat_message
    ADD CONSTRAINT fk_chat_message_session
        FOREIGN KEY (session_id) REFERENCES chat_session(id);

ALTER TABLE retrieval_log
    ADD CONSTRAINT fk_retrieval_log_session
        FOREIGN KEY (session_id) REFERENCES chat_session(id);

ALTER TABLE retrieval_log
    ADD CONSTRAINT fk_retrieval_log_message
        FOREIGN KEY (message_id) REFERENCES chat_message(id);

ALTER TABLE user_feedback
    ADD CONSTRAINT fk_user_feedback_message
        FOREIGN KEY (message_id) REFERENCES chat_message(id);
