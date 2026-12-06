package org.maven.network.agents.bridges.local;

import org.maven.network.Metrics;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Мост к локальной нейросети (Ollama, LM Studio, llama.cpp) без API-ключа
 */
public class BridgeLocalNet implements Bridge {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper;

    public BridgeLocalNet(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) {
        String ep = str(cfg, "localEndpoint", "http://127.0.0.1:11434");
        String model = str(cfg, "localModel", "");
        return !ep.isBlank() && !model.isBlank();
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        if (!isReady(cfg)) {
            return Reply.failure("CONFIG_INVALID", "Не указана локальная модель или адрес сервера", 0);
        }

        try {
            String baseUrl = str(cfg, "localEndpoint", "http://127.0.0.1:11434").replaceAll("/+$", "");
            String url = baseUrl.endsWith("/chat/completions") ? baseUrl : baseUrl + "/v1/chat/completions";
            String model = str(cfg, "localModel", "");

            List<Map<String, String>> messages = new ArrayList<>();
            if (prompt.systemPrompt() != null && !prompt.systemPrompt().isBlank()) {
                messages.add(Map.of("role", "system", "content", prompt.systemPrompt().trim()));
            }
            if (!prompt.resetChat() && prompt.history() != null) {
                for (String h : prompt.history()) {
                    messages.add(Map.of("role", "user", "content", h));
                }
            }
            messages.add(Map.of("role", "user", "content", prompt.userMessage()));

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("stream", false);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(120))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - startNs) / 1_000_000L;

            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                return Reply.failure("LOCAL_HTTP_" + resp.statusCode(), "Локальный сервер вернул HTTP " + resp.statusCode(), ms);
            }

            JsonNode root = mapper.readTree(resp.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                return Reply.failure("EMPTY_REPLY", "Пустой ответ от локальной модели", ms);
            }

            Metrics.recordAiTurn(ms);
            return Reply.success(content.trim(), ms);
        } catch (Exception e) {
            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return Reply.failure("LOCAL_OFFLINE", "Локальная модель недоступна: " + e.getMessage(), ms);
        }
    }

    private static String str(Map<String, Object> map, String key, String def) {
        Object val = map.get(key);
        return val != null && !val.toString().isBlank() ? val.toString().trim() : def;
    }
}
