package io.github.shujahash.eligibility.explain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Calls a local Ollama server (https://ollama.com) through its /api/chat endpoint. */
@Component
public class OllamaExplanationModel implements ExplanationModel {

    private final RestClient client;
    private final JsonMapper jsonMapper;
    private final String model;

    public OllamaExplanationModel(@Value("${explainer.ollama.base-url:http://localhost:11434}") String baseUrl,
                                  @Value("${explainer.ollama.model:llama3.2:3b}") String model,
                                  JsonMapper jsonMapper) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(60));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.jsonMapper = jsonMapper;
        this.model = model;
    }

    @Override
    public String name() {
        return model;
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        Map<String, Object> request = Map.of(
                "model", model,
                "stream", false,
                "options", Map.of("temperature", 0.0),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)));

        String body = client.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonMapper.writeValueAsString(request))
                .retrieve()
                .body(String.class);

        ChatResponse response = jsonMapper.readValue(body, ChatResponse.class);
        if (response.message() == null || response.message().content() == null
                || response.message().content().isBlank()) {
            throw new IllegalStateException("Empty response from Ollama");
        }
        return response.message().content().trim();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ChatResponse(ChatMessage message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ChatMessage(String role, String content) {
    }
}
