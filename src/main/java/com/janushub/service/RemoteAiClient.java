package com.janushub.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.janushub.service.OpenAiService.AiResult;

@Service
public class RemoteAiClient {

    @Value("${llm.remote.url:}")
    private String url;

    @Value("${llm.remote.token:}")
    private String token;

    @Value("${llm.remote.timeout-seconds:180}")
    private long timeoutSeconds;

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public AiResult query(String question, String username, String role) throws Exception {
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("llm.remote.url no configurada");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("LLM_REMOTE_TOKEN no configurado");
        }

        Map<String, String> payload = Map.of(
            "question", question,
            "username", username == null ? "" : username,
            "role",     role == null ? "" : role
        );

        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(timeoutSeconds))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + token)
            .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
            .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) {
            throw new RuntimeException("Backend remoto de IA respondió HTTP " + resp.statusCode());
        }

        Map<?, ?> json = mapper.readValue(resp.body(), Map.class);
        return new AiResult((String) json.get("answer"), (String) json.get("actionResult"));
    }
}
