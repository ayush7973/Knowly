CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS resume_chunks (
  id SERIAL PRIMARY KEY,
  doc_id TEXT,
  filename TEXT,
  chunk_index INT,
  chunk_text TEXT,
  embedding vector(1536)
);

CREATE INDEX IF NOT EXISTS resume_chunks_embedding_idx
ON resume_chunks USING ivfflat (embedding vector_l2_ops) WITH (lists = 100);