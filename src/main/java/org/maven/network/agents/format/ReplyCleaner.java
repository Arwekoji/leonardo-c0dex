package org.maven.network.agents.format;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Очищает сырой текст веб-страницы от служебного мусора браузера и извлекает JSON-теги (с учётом 1 уровня вложенности)
 */
public final class ReplyCleaner {
    private static final List<String> LABEL_KEYS = List.of("title", "name", "id", "key", "type");

    private ReplyCleaner() {}

    public record Cleaned(String narrative, List<Map<String, String>> tags) {}

    public static Cleaned cleanAndExtract(String rawText, ObjectMapper mapper) {
        if (rawText == null || rawText.isBlank()) {
            return new Cleaned("", List.of());
        }

        String text = rawText.replace("\r\n", "\n");

        // 1. Убираем служебную шапку Google AI Mode
        text = text.replaceFirst("^Ответ в режиме ИИ,\\s*исходный запрос:\\s*\"[^\"]*\"\\s*", "");
        text = text.replaceFirst("^AI Overview,\\s*original query:\\s*\"[^\"]*\"\\s*", "");

        // 2. Убираем служебный подвал страницы
        for (String marker : List.of(
                "\nПоказать ещё",
                "\nПерейти к предыдущему запросу",
                "\nЗадайте вопрос",
                "\nAsk anything",
                "\nСоздать общедоступную ссылку"
        )) {
            int idx = text.indexOf(marker);
            if (idx >= 0) text = text.substring(0, idx);
        }

        // 3. Извлекаем все JSON-объекты {...} и превращаем их в теги
        List<Map<String, String>> tags = new ArrayList<>();
        String withoutJson = stripAndCollectJsonObjects(text, mapper, tags);

        // 4. Убираем остатки кодовых обёрток и сжимаем лишние пустые строки
        String cleanNarrative = withoutJson
                .replaceAll("(?im)^```(?:json)?\\s*$", "")
                .replaceAll("(?im)^json\\s*$", "")
                .replaceAll("(?im)^(?:Копировать код|Copy code)\\s*$", "")
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        return new Cleaned(cleanNarrative, tags);
    }

    private static String stripAndCollectJsonObjects(String src, ObjectMapper mapper, List<Map<String, String>> tags) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < src.length()) {
            int start = src.indexOf('{', i);
            if (start < 0) {
                out.append(src, i, src.length());
                break;
            }
            int end = findMatchingBrace(src, start);
            if (end > start) {
                String candidate = src.substring(start, end + 1);
                if (tryExtractJson(candidate, mapper, tags)) {
                    out.append(src, i, start);
                    i = end + 1;
                    continue;
                }
            }
            out.append(src, i, start + 1);
            i = start + 1;
        }
        return out.toString();
    }

    private static int findMatchingBrace(String s, int openPos) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = openPos; i < s.length(); i++) {
            char c = s.charAt(i);
            if (escaped) { escaped = false; continue; }
            if (c == '\\' && inString) { escaped = true; continue; }
            if (c == '"') { inString = !inString; continue; }
            if (!inString) {
                if (c == '{') depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) return i;
                }
            }
        }
        return -1;
    }

    private static boolean tryExtractJson(String jsonStr, ObjectMapper mapper, List<Map<String, String>> out) {
        try {
            JsonNode node = mapper.readTree(jsonStr);
            if (!node.isObject() || node.isEmpty()) return false;

            node.properties().forEach(entry -> {
                String key = entry.getKey();
                JsonNode valNode = entry.getValue();

                if (valNode.isArray() && !valNode.isEmpty()) {
                    expandArrayOneLevel(key, valNode, out);
                } else {
                    String val = valNode.isValueNode() ? valNode.asString("") : valNode.toPrettyString();
                    out.add(makeTag(key, val));
                }
            });
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void expandArrayOneLevel(String parentKey, JsonNode arrNode, List<Map<String, String>> out) {
        boolean hasNamedObjects = true;
        for (JsonNode item : arrNode) {
            if (!item.isObject() || extractSemanticLabel(item).isBlank()) {
                hasNamedObjects = false;
                break;
            }
        }

        if (hasNamedObjects) {
            for (JsonNode item : arrNode) {
                String subLabel = extractSemanticLabel(item);
                out.add(makeTag(parentKey + ": " + subLabel, item.toPrettyString()));
            }
        } else {
            out.add(makeTag(parentKey + " (" + arrNode.size() + ")", arrNode.toPrettyString()));
        }
    }

    private static String extractSemanticLabel(JsonNode obj) {
        for (String candidateKey : LABEL_KEYS) {
            JsonNode v = obj.get(candidateKey);
            if (v != null && v.isValueNode() && !v.asString("").isBlank()) {
                return v.asString("").trim();
            }
        }
        return "";
    }

    private static Map<String, String> makeTag(String label, String detail) {
        Map<String, String> tag = new LinkedHashMap<>();
        tag.put("label", label);
        tag.put("detail", detail);
        return tag;
    }
}
