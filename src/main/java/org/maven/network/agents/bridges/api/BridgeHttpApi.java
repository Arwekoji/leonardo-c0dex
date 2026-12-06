package org.maven.network.agents.bridges.api;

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
 * Мост к облачным HTTP API (OpenRouter, OpenAI, DeepSeek, Groq и др.)
 */
public class BridgeHttpApi implements Bridge {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper;

    public BridgeHttpApi(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) {
        String ep = str(cfg, "apiEndpoint", str(cfg, "endpoint", ""));
        String model = str(cfg, "apiModel", str(cfg, "model", ""));
        String key = str(cfg, "apiKey", "");
        return !ep.isBlank() && !model.isBlank() && !key.isBlank();
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        if (!isReady(cfg)) {
            return Reply.failure("CONFIG_INVALID", "Не задан endpoint, модель или API-ключ", 0);
        }

        try {
            String baseUrl = str(cfg, "apiEndpoint", str(cfg, "endpoint", "https://openrouter.ai")).replaceAll("/+$", "");
            String url = baseUrl.endsWith("/chat/completions") ? baseUrl : baseUrl + "/v1/chat/completions";
            String model = str(cfg, "apiModel", str(cfg, "model", ""));
            String apiKey = str(cfg, "apiKey", "");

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
            body.put("temperature", num(cfg, "temperature", 0.7));
            int maxTokens = (int) num(cfg, "maxTokens", 2048);
            if (maxTokens > 0) body.put("max_tokens", maxTokens);

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));

            applyCustomHeaders(reqBuilder, str(cfg, "customHeaders", ""));

            HttpResponse<String> resp = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - startNs) / 1_000_000L;

            if (resp.statusCode() == 401 || resp.statusCode() == 403) {
                return Reply.failure("AUTH_ERROR", "Ошибка авторизации API (" + resp.statusCode() + ")", ms);
            }
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                return Reply.failure("HTTP_" + resp.statusCode(), "HTTP " + resp.statusCode() + ": " + resp.body(), ms);
            }

            JsonNode root = mapper.readTree(resp.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                return Reply.failure("EMPTY_REPLY", "Пустой ответ от модели", ms);
            }

            Metrics.recordAiTurn(ms);
            return Reply.success(content.trim(), ms);
        } catch (Exception e) {
            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return Reply.failure("NETWORK_ERROR", e.getMessage(), ms);
        }
    }

    private void applyCustomHeaders(HttpRequest.Builder builder, String jsonHeaders) {
        if (jsonHeaders.isBlank()) return;
        try {
            JsonNode node = mapper.readTree(jsonHeaders);
            if (node.isObject()) {
                node.properties().forEach(entry -> builder.header(entry.getKey(), entry.getValue().asText("")));
            }
        } catch (Exception ignored) {
        }
    }

    private static String str(Map<String, Object> map, String key, String def) {
        Object val = map.get(key);
        return val != null && !val.toString().isBlank() ? val.toString().trim() : def;
    }

    private static double num(Map<String, Object> map, String key, double def) {
        Object val = map.get(key);
        if (val instanceof Number n) return n.doubleValue();
        try {
            return val != null ? Double.parseDouble(val.toString()) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
