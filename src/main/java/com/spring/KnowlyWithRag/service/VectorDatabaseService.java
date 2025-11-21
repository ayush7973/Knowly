package com.spring.KnowlyWithRag.service;


import com.spring.KnowlyWithRag.model.ResumeChunk;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.util.List;

@Service
public class VectorDatabaseService {

    private final JdbcTemplate jdbc;


    public VectorDatabaseService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void storeChunk(String docId, String filename, int i, String txt, String embeddingLiteral){
        jdbc.update("""
                INSERT INTO resume_chunks(doc_id, filename, chunk_index, chunk_text, embedding)
                VALUES(?,?,?,?,?::vector)
                """, docId, filename, i, txt, embeddingLiteral);

    }
    public List<ResumeChunk> search(String vectorLiteral, int topK){

        return jdbc.query("""
                SELECT * FROM resume_chunks
                ORDER BY embedding <-> (?::vector)
                LIMIT ?
                """, new Object[]{ vectorLiteral, topK},(ResultSet rs, int row)->
                new ResumeChunk(rs.getLong("id"),
                        rs.getString("doc_id"),
                        rs.getString("filename"),
                        rs.getInt("chunk_index"),
                        rs.getString("chunk_text"))

        );
    }
}
