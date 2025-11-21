package com.spring.KnowlyWithRag.model;

public class ResumeChunk{
    public Long id;
    public String docId;
    public String filename;
    public int chunkIndex;
    public String chunkText;

    public ResumeChunk(Long id, String docId, String filename, int chunkIndex, String chunkText) {
        this.id = id;
        this.docId = docId;
        this.filename = filename;
        this.chunkIndex = chunkIndex;
        this.chunkText = chunkText;
    }
}