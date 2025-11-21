package com.spring.KnowlyWithRag.controller;

import com.spring.KnowlyWithRag.service.DocumentTextExtractorService;
import com.spring.KnowlyWithRag.service.EmbeddingGeneratorService;
import com.spring.KnowlyWithRag.service.TextChunkingService;
import com.spring.KnowlyWithRag.service.VectorDatabaseService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Text;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/resume")
public class ResumeUploadController {

    private final DocumentTextExtractorService extractor;
    private final TextChunkingService chunker;
    private final EmbeddingGeneratorService embedder;
    private final VectorDatabaseService store;


    public ResumeUploadController(DocumentTextExtractorService extractor, TextChunkingService chunker, EmbeddingGeneratorService embedder, VectorDatabaseService store) {
        this.extractor = extractor;
        this.chunker = chunker;
        this.embedder = embedder;
        this.store = store;
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file")MultipartFile file){
        try{
            String docId= UUID.randomUUID().toString();
            String text=extractor.extractText(file.getInputStream());
            var chunks= chunker.chunk(text);

            for(int i=0; i<chunks.size(); i++){
                List<Double> rawEmbedding = embedder.embed(chunks.get(i));
                String vec = EmbeddingGeneratorService.toVectorLiteral(rawEmbedding);

                store.storeChunk(docId, file.getOriginalFilename(), i, chunks.get(i), vec);

            }
            return " Resume uploaded. Document Id: "+ docId;


        }
        catch (Exception e) {
            return "Error"+ e.getMessage();
        }
    }
}
