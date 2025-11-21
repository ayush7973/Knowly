package com.spring.KnowlyWithRag.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.KnowlyWithRag.model.ResumeChunk;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.apache.coyote.http11.Constants.a;

@Service
public class RagChatService {

    private final EmbeddingGeneratorService embedding;
    private final VectorDatabaseService store;
    private OkHttpClient client= new OkHttpClient();
    private final ObjectMapper mapper= new ObjectMapper();

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    private final String CHAT_URL="https://api.openai.com/v1/chat/completions";


    public RagChatService(EmbeddingGeneratorService embedding, VectorDatabaseService store) {
        this.embedding = embedding;
        this.store = store;
    }

    public String answer(String question) throws Exception{
        List<Double> vec = embedding.embed(question); // ✅ List<Double>
        String qVec = EmbeddingGeneratorService.toVectorLiteral(vec);
        List<ResumeChunk> matches= store.search(qVec,3);

        String context = matches.stream()
                .map(c->c.chunkText)
                .reduce("",(a,b)->a +"\n\n" + b);
        String payload= """
          {
            "model": "gpt-4o-mini",
            "messages": [
             {"role": "system", "content": "You are an expert HR assistant."},
             {"role": "user", "content": "Context:\\\\n%s\\\\n\\\\nQuestion: %s"}
             ]   
          }
          """.formatted(context,question);

        Request request= new Request.Builder()
                .url(CHAT_URL)
                .addHeader("Authorization", "Bearer " +apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(payload, MediaType.parse("application/json")))
                .build();

        Response resp= client.newCall(request).execute();
        return mapper.readTree(resp.body().string())
                .path("choices").get(0).path("message").path("content").asText();

    }
}
