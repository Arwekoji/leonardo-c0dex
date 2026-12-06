package org.maven.network.agents.bridges.browser;

import org.maven.config.section.Storage;
import org.maven.core.state.EntityId;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Изолированный реестр декларативных драйверов веб-сервисов ИИ (configs/drivers/agents/*.json)
 */
public final class DriverRegistry {

    public record DriverSpec(
            String id,
            String tag,
            String name,
            List<String> urlPatterns,
            String inputSelector,
            String sendButtonSelector,
            String replyContainerSelector,
            String newChatButtonSelector,
            List<String> stripPrefixes,
            List<String> stripSuffixes
    ) {
        public boolean matchesUrl(String url) {
            if (url == null || url.isBlank()) return false;
            String lower = url.toLowerCase();
            return urlPatterns.stream().anyMatch(p -> !p.isBlank() && lower.contains(p.toLowerCase()));
        }
    }

    private DriverRegistry() {}

    public static List<DriverSpec> loadAll(Path modsRootDir, ObjectMapper mapper) {
        Map<String, DriverSpec> drivers = new LinkedHashMap<>();
        scanDir(Storage.DEFAULT_DRIVERS_DIR, mapper, drivers);

        if (modsRootDir != null && Files.isDirectory(modsRootDir)) {
            try (var stream = Files.list(modsRootDir)) {
                stream.filter(Files::isDirectory)
                        .sorted()
                        .limit(EntityId.MAX_MOD_INDEX)
                        .forEach(modDir -> scanDir(modDir.resolve("drivers/agents"), mapper, drivers));
            } catch (Exception ignored) {}
        }

        WriterConsole.printLog("[DriverRegistry] Загружены драйверы из " + Storage.DEFAULT_DRIVERS_DIR.toAbsolutePath() + ": " + drivers.keySet());

        return List.copyOf(drivers.values());
    }

    public static DriverSpec findForUrl(String url, Path modsRootDir, ObjectMapper mapper) {
        for (DriverSpec spec : loadAll(modsRootDir, mapper)) {
            if (spec.matchesUrl(url)) return spec;
        }
        return null;
    }

    private static void scanDir(Path dir, ObjectMapper mapper, Map<String, DriverSpec> out) {
        if (dir == null || !Files.isDirectory(dir)) return;
        try (var files = Files.list(dir)) {
            files.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json"))
                    .sorted()
                    .forEach(file -> {
                        try {
                            DriverSpec spec = parseDriver(file, mapper);
                            if (spec != null) out.put(spec.id(), spec);
                        } catch (Exception e) {
                            WriterConsole.printWarn("[DriverRegistry] Повреждён драйвер " + file.getFileName() + ": " + e.getMessage());
                        }
                    });
        } catch (Exception ignored) {}
    }

    private static DriverSpec parseDriver(Path file, ObjectMapper mapper) throws Exception {
        JsonNode root = mapper.readTree(file.toFile());
        String id = root.path("id").asString("").trim();
        if (id.isBlank()) return null;

        String tag = root.path("tag").asString(id.toUpperCase()).trim();
        String name = root.path("name").asString(id).trim();
        JsonNode sel = root.path("selectors");

        return new DriverSpec(
                id,
                tag,
                name,
                readStringList(root.path("urlPatterns")),
                sel.path("input").asString("div[contenteditable='true'], textarea"),
                sel.path("sendButton").asString("button[aria-label*='Send'], button[aria-label*='Отправить']"),
                sel.path("replyContainer").asString(""),
                sel.path("newChatButton").asString(""),
                readStringList(root.path("stripPrefixes")),
                readStringList(root.path("stripSuffixes"))
        );
    }

    private static List<String> readStringList(JsonNode arr) {
        if (!arr.isArray()) return List.of();
        List<String> list = new ArrayList<>();
        for (JsonNode n : arr) {
            String val = n.asString("").trim();
            if (!val.isBlank()) list.add(val);
        }
        return List.copyOf(list);
    }
}
