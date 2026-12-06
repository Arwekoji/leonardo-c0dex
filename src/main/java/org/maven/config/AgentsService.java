package org.maven.config;

import org.maven.config.section.Storage;
import org.maven.util.design.writer.WriterFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Управляет чтением, кэшированием и сохранением конфигурации ИИ-агентов (configs/agents.json)
 */
public final class AgentsService {
    private static final List<String> ROLES = List.of("narrator", "mechanic", "director", "critic");
    private static volatile Map<String, Object> cachedConfig = null;

    private AgentsService() {
    }

    public static String loadRawJson(ObjectMapper mapper) throws IOException {
        return loadRawJson(Storage.defaults().dirAgents(), mapper);
    }

    public static synchronized String loadRawJson(Path targetPath, ObjectMapper mapper) throws IOException {
        if (Files.notExists(targetPath)) {
            Map<String, Object> defaults = buildDefaults();
            WriterFile.saveJson(targetPath, defaults, mapper);
            cachedConfig = defaults;
        }
        String raw = Files.readString(targetPath);
        if (cachedConfig == null) {
            cachedConfig = mapper.readValue(raw, Map.class);
        }
        return raw;
    }

    public static void saveRawJson(String rawBody, ObjectMapper mapper) throws IOException {
        saveRawJson(Storage.defaults().dirAgents(), rawBody, mapper);
    }

    @SuppressWarnings("unchecked")
    public static synchronized void saveRawJson(Path targetPath, String rawBody, ObjectMapper mapper) throws IOException {
        Map<String, Object> parsed = mapper.readValue(rawBody, Map.class);
        WriterFile.saveJson(targetPath, parsed, mapper);
        cachedConfig = parsed;
    }

    public static synchronized Map<String, Object> getConfigSnapshot(Path targetPath, ObjectMapper mapper) throws IOException {
        if (cachedConfig == null) {
            loadRawJson(targetPath, mapper);
        }
        return cachedConfig;
    }

    private static Map<String, Object> buildDefaults() {
        Map<String, Object> root = new LinkedHashMap<>();
        for (String role : ROLES) {
            Map<String, Object> roleBlock = new LinkedHashMap<>();
            roleBlock.put("allowParallel", !"narrator".equals(role));
            roleBlock.put("primary", defaultChannel(true));
            roleBlock.put("fallback", defaultChannel(false));
            root.put(role, roleBlock);
        }
        return root;
    }

    private static Map<String, Object> defaultChannel(boolean enabled) {
        Map<String, Object> ch = new LinkedHashMap<>();
        ch.put("enabled", enabled);
        ch.put("name", "");
        ch.put("accentColor", "");
        ch.put("customAvatar", "");
        ch.put("protocol", "API");
        ch.put("endpoint", "https://openrouter.ai");
        ch.put("model", "");
        ch.put("targetUrlPattern", "");
        ch.put("apiKey", "");
        ch.put("cooldownSec", 5);
        ch.put("maxMessagesBeforeReset", 0);
        ch.put("systemPrompt", "");
        ch.put("injectPromptOnFirstMsg", true);
        return ch;
    }
}