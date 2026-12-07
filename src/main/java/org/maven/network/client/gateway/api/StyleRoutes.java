package org.maven.network.client.gateway.api;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.config.section.Storage;
import org.maven.config.section.Ui;
import org.maven.network.client.access.HostGuard;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST-маршруты визуального оформления, тем, аватаров и локального бутстрапа
 */
public final class StyleRoutes {
    private static final List<String> IMG_EXTS = List.of(".png", ".webp", ".jpg", ".jpeg", ".gif", ".svg");

    private StyleRoutes() {
    }

    public static void register(RoutesConfig routes, ConfigManager configManager, ObjectMapper mapper) {
        routes.get("/api/local-bootstrap", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isLocalRequest(ctx.ip())) {
                ctx.status(403).result("{\"error\":\"LOCAL_ONLY\"}");
                return;
            }
            var settings = configManager.getSettings();
            Path clientCfgPath = settings.storage().dirClientSettings();
            Map<String, Object> result = new LinkedHashMap<>();
            if (Files.exists(clientCfgPath)) {
                JsonNode existing = mapper.readTree(clientCfgPath.toFile());
                if (existing.isObject()) {
                    existing.properties().forEach(e -> result.put(e.getKey(), mapper.convertValue(e.getValue(), Object.class)));
                }
            }
            result.put("maxChatDomMessages", settings.ui().maxChatDomMessages());
            result.put("fontScalePercent", settings.ui().fontScalePercent());
            result.put("enableFullscreen", settings.ui().window().enableFullscreen());
            result.put("browserLaunchAttempts", settings.logic().browserLaunchAttempts());
            result.put("browserLaunchIntervalMs", settings.logic().browserLaunchIntervalMs());
            ctx.result(mapper.writeValueAsString(result));
        });

        routes.post("/api/save-graphics", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isLocalRequest(ctx.ip())) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }
            JsonNode body = mapper.readTree(ctx.body());
            Settings old = configManager.getSettings();
            Ui.WindowConfig oldWin = old.ui().window();
            Ui.WindowConfig nextWin = new Ui.WindowConfig(
                    oldWin.title(),
                    oldWin.width(),
                    oldWin.height(),
                    body.path("enableFullscreen").asBoolean(oldWin.enableFullscreen()),
                    oldWin.enableDevMode()
            );
            Ui nextUi = new Ui(
                    nextWin,
                    body.path("defaultTheme").asString(old.ui().defaultTheme()),
                    body.path("maxChatDomMessages").asInt(old.ui().maxChatDomMessages()),
                    body.path("fontScalePercent").asInt(old.ui().fontScalePercent())
            );
            configManager.setSettings(new Settings(nextUi, old.logic(), old.network(), old.storage()));
            configManager.saveSettingsFile();
            ctx.result("{\"ok\":true}");
        });

        routes.get("/api/themes", ctx -> {
            var storage = configManager.getSettings().storage();
            Path defThemes = storage.dirDataDef().resolve(Storage.FRONTEND_REL_THEMES_DIR);
            var themes = scanThemes(defThemes, storage.dirDataMod(), mapper);
            ctx.contentType("application/json; charset=utf-8").result(mapper.writeValueAsString(themes));
        });

        routes.get("/api/agent-avatar", ctx -> handleAvatarRequest(ctx, configManager));
    }

    private static Collection<Map<String, String>> scanThemes(Path defThemesDir, Path modsRootDir, ObjectMapper mapper) {
        Map<String, Map<String, String>> themesMap = new LinkedHashMap<>();
        collectThemesFromDir(defThemesDir, "tl", themesMap, mapper);
        if (Files.isDirectory(modsRootDir)) {
            try (var modStream = Files.list(modsRootDir)) {
                modStream.filter(Files::isDirectory).sorted().limit(org.maven.core.state.EntityId.MAX_MOD_INDEX)
                        .forEach(modDir -> collectThemesFromDir(modDir.resolve(Storage.FRONTEND_REL_THEMES_DIR), "custom", themesMap, mapper));
            } catch (Exception ignored) {}
        }
        return themesMap.values();
    }

    private static void collectThemesFromDir(Path dirRoot, String defCategory, Map<String, Map<String, String>> out, ObjectMapper mapper) {
        if (!Files.isDirectory(dirRoot)) return;
        try (var stream = Files.list(dirRoot)) {
            stream.filter(Files::isDirectory).forEach(dir -> {
                String id = dir.getFileName().toString();
                if (!Files.exists(dir.resolve("palette.css"))) return;
                String name = id;
                String category = (id.contains("joke") || id.contains("dojo")) ? "special" : defCategory;
                String icon = Files.exists(dir.resolve("icon.png")) ? Storage.FRONTEND_WEB_THEMES_URL + id + "/icon.png" : "";
                String sprite = Files.exists(dir.resolve("sprite.png")) ? Storage.FRONTEND_WEB_THEMES_URL + id + "/sprite.png" : "🛒";
                String errorSprite = Files.exists(dir.resolve("sprite_error.png")) ? Storage.FRONTEND_WEB_THEMES_URL + id + "/sprite_error.png" : "💀";
                Path metaFile = dir.resolve("theme.json");
                if (Files.exists(metaFile)) {
                    try {
                        JsonNode meta = mapper.readTree(metaFile.toFile());
                        name = meta.path("name").asString(name);
                        category = meta.path("category").asString(category);
                        icon = meta.path("icon").asString(icon);
                        sprite = meta.path("sprite").asString(sprite);
                        errorSprite = meta.path("errorSprite").asString(errorSprite);
                    } catch (Exception ignored) {}
                }
                out.put(id, Map.of("id", id, "name", name, "category", category, "icon", icon, "sprite", sprite, "errorSprite", errorSprite));
            });
        } catch (Exception ignored) {}
    }


    private static void handleAvatarRequest(Context ctx, ConfigManager configManager) throws Exception {
        String customPath = ctx.queryParam("customPath");
        if (customPath != null && !customPath.isBlank()) {
            Path file = Path.of(customPath.trim()).toAbsolutePath().normalize();
            if (isAllowedImage(file)) { serveImage(ctx, file); return; }
            ctx.status(404).result("");
            return;
        }
        String theme = sanitize(ctx.queryParam("theme"));
        String role = sanitize(ctx.queryParam("role"));
        String slot = sanitize(ctx.queryParam("slot"));
        if (theme.isEmpty() || role.isEmpty()) { ctx.status(204).result(""); return; }
        Path avatarsDir = configManager.getSettings().storage().dirDataDef()
                .resolve(Storage.FRONTEND_REL_THEMES_DIR).resolve(theme).resolve("avatars").toAbsolutePath().normalize();
        if (Files.isDirectory(avatarsDir)) {
            Path found = findAvatar(avatarsDir, "agent_" + role + "_" + slot);
            if (found == null) found = findAvatar(avatarsDir, "agent_" + role);
            if (found != null) { serveImage(ctx, found); return; }
        }
        ctx.status(204).result("");
    }

    private static Path findAvatar(Path dir, String baseName) {
        for (String ext : IMG_EXTS) {
            Path candidate = dir.resolve(baseName + ext);
            if (Files.isRegularFile(candidate)) return candidate;
        }
        return null;
    }

    private static boolean isAllowedImage(Path file) {
        if (!Files.isRegularFile(file)) return false;
        String lower = file.getFileName().toString().toLowerCase();
        return IMG_EXTS.stream().anyMatch(lower::endsWith);
    }

    private static void serveImage(Context ctx, Path file) throws Exception {
        String lower = file.getFileName().toString().toLowerCase();
        String mime = lower.endsWith(".svg") ? "image/svg+xml" : lower.endsWith(".webp") ? "image/webp" : (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) ? "image/jpeg" : lower.endsWith(".gif") ? "image/gif" : "image/png";
        ctx.contentType(mime).result(Files.readAllBytes(file));
    }

    private static String sanitize(String raw) {
        return raw == null ? "" : raw.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
