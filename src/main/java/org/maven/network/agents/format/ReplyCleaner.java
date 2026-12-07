package org.maven.network.agents.format;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Извлекает структурированные JSON-команды в теги, сохраняя обычные блоки кода отдельно от текста
 */
public final class ReplyCleaner {
    private ReplyCleaner() {}

    public record CodeBlock(String lang, String code) {}
    public record Cleaned(String narrative, List<CodeBlock> codeBlocks, List<Map<String, String>> tags) {}

    public static Cleaned cleanAndExtract(String rawInput, ObjectMapper mapper) {
        if (rawInput == null || rawInput.isBlank()) return new Cleaned("", List.of(), List.of());

        String text = rawInput;
        List<CodeBlock> rawBlocks = new ArrayList<>();

        if (rawInput.startsWith("{") && rawInput.contains("\"blocks\"")) {
            try {
                JsonNode root = mapper.readTree(rawInput);
                if (root.has("text") && root.has("blocks")) {
                    text = root.path("text").asString("");
                    for (JsonNode b : root.path("blocks")) {
                        rawBlocks.add(new CodeBlock(b.path("lang").asString(""), b.path("code").asString("")));
                    }
                }
            } catch (Exception ignored) {}
        }

        List<Map<String, String>> tags = new ArrayList<>();
        List<CodeBlock> keptBlocks = new ArrayList<>();

        // 1. Разделяем блоки из DOM: валидный JSON уходит в теги, обычный код остаётся для отрисовки в рамке
        for (int i = 0; i < rawBlocks.size(); i++) {
            CodeBlock cb = rawBlocks.get(i);
            String trimmedCode = cb.code().trim();
            String token = "\u001F" + i + "\u001F";
            if (isJsonPayload(trimmedCode, mapper)) {
                tags.add(buildTag(trimmedCode, mapper));
                text = text.replace(token, "");
            } else {
                int newIdx = keptBlocks.size();
                keptBlocks.add(cb);
                text = text.replace(token, "\u001F" + newIdx + "\u001F");
            }
        }

        // 2. Извлекаем инлайн-JSON объекты (если модель вернула их прямо в тексте без <pre>)
        StringBuilder narrativeBuf = new StringBuilder();
        int len = text.length();
        int i = 0;
        while (i < len) {
            char c = text.charAt(i);
            if (c == '{') {
                int end = findBalancedEnd(text, i);
                if (end > i) {
                    String candidate = text.substring(i, end + 1);
                    if (isJsonPayload(candidate, mapper)) {
                        tags.add(buildTag(candidate, mapper));
                        i = end + 1;
                        continue;
                    }
                }
            }
            narrativeBuf.append(c);
            i++;
        }

        String cleanNarrative = narrativeBuf.toString()
                .replaceAll("(?im)^```(?:json)?\\s*$", "")
                .replaceAll("(?im)^json\\s*$", "")
                .replaceAll("(?im)^(?:Копировать код|Copy code)\\s*$", "")
                .replaceFirst("^\\s*[^\\p{L}\\p{N}<#*>\\u001F]{1,2}\\s*\\n+", "")
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        return new Cleaned(cleanNarrative, keptBlocks, tags);
    }

    private static boolean isJsonPayload(String s, ObjectMapper mapper) {
        if (!((s.startsWith("{") && s.endsWith("}")) || (s.startsWith("[") && s.endsWith("]")))) return false;
        try {
            JsonNode node = mapper.readTree(s);
            return (node.isObject() && !node.isEmpty()) || (node.isArray() && !node.isEmpty());
        } catch (Exception e) {
            return false;
        }
    }

    private static int findBalancedEnd(String s, int start) {
        int depth = 0;
        boolean inStr = false;
        boolean esc = false;
        for (int idx = start; idx < s.length(); idx++) {
            char ch = s.charAt(idx);
            if (esc) { esc = false; continue; }
            if (ch == '\\') { esc = true; continue; }
            if (ch == '"') { inStr = !inStr; continue; }
            if (!inStr) {
                if (ch == '{') depth++;
                else if (ch == '}') {
                    depth--;
                    if (depth == 0) return idx;
                }
            }
        }
        return -1;
    }

    private static Map<String, String> buildTag(String rawJson, ObjectMapper mapper) {
        try {
            JsonNode node = mapper.readTree(rawJson);
            String label = node.path("type").asString("");
            if (label.isBlank() && node.isObject() && !node.isEmpty()) label = node.propertyNames().iterator().next();
            if (label.isBlank()) label = "JSON";
            String pretty = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
            return Map.of("label", label.toUpperCase(), "detail", pretty);
        } catch (Exception e) {
            return Map.of("label", "JSON", "detail", rawJson);
        }
    }
}
