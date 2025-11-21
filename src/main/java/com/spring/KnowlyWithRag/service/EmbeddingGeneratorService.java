package com.spring.KnowlyWithRag.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.geom.RectangularShape;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

@Service
public class EmbeddingGeneratorService {
    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    private final OkHttpClient client= new OkHttpClient();
    private final ObjectMapper mapper= new ObjectMapper();
    private final String EMBED_URL="https://api.openai.com/v1/embeddings";

    public List<Double> embed(String text) throws Exception {

        String requestBody = """
        {
          "model": "text-embedding-3-small",
          "input": "%s"
        }
        """.formatted(text);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(EMBED_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        JsonNode dataNode = root.path("data");
        if (dataNode.isMissingNode() || dataNode.size() == 0) {
            throw new RuntimeException("Embedding API returned no data: " + response.body());
        }

        JsonNode embeddingNode = dataNode.get(0).path("embedding");
        if (embeddingNode.isMissingNode()) {
            throw new RuntimeException("No embedding found in response: " + response.body());
        }

        List<Double> vector = new ArrayList<>();
        for (JsonNode num : embeddingNode) {
            vector.add(num.asDouble());
        }

        return vector;
    }


    public static String toVectorLiteral(List<Double> vec){
        return "[" + String.join(",", vec.stream().map(String::valueOf).toList())+ "]";

    }


}
