package org.maven.network.client.gateway.api;

import io.javalin.config.RoutesConfig;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.config.section.Network;
import org.maven.config.section.Storage;
import org.maven.config.section.Ui;
import org.maven.network.Metrics;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.HostGuard;
import org.maven.network.client.access.KeyGenerator;
import org.maven.network.client.gateway.socket.SocketGateway;
import org.maven.util.design.writer.WriterFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REST-маршруты управления сетевыми параметрами хоста и доверенными токенами
 */
public final class NetworkRoutes {
    private static final HttpClient IP_PROBE_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(1500))
            .build();
    private static volatile String cachedExternalIp = null;

    private NetworkRoutes() {
    }

    public static void register(
            RoutesConfig routes,
            ConfigManager configManager,
            ConnectionGuard guard,
            SocketGateway socketGateway,
            ObjectMapper mapper
    ) {
        routes.get("/api/net-info", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            Settings cur = configManager.getSettings();
            int port = cur.network().serverPort();

            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(401).result(mapper.writeValueAsString(Map.of(
                        "localIp", "—", "extIp", "—", "port", port,
                        "encryption", cur.network().encryptionEnabled(), "devMode", false, "tokens", List.of()
                )));
                return;
            }

            List<Map<String, Object>> tokens = new ArrayList<>();
            for (String t : guard.getTrustedTokensSnapshot()) {
                String clientIp = socketGateway.getTokenClientIp(t);
                boolean online = (clientIp != null);
                tokens.add(Map.of("token", t, "online", online, "ip", online ? clientIp : ""));
            }

            ctx.result(mapper.writeValueAsString(Map.of(
                    "localIp", getLocalLanIp(),
                    "extIp", getExternalIp(cur, mapper),
                    "port", port,
                    "encryption", cur.network().encryptionEnabled(),
                    "devMode", cur.ui().window().enableDevMode(),
                    "tokens", tokens,
                    "metrics", Metrics.snapshot()
            )));
        });

        routes.post("/api/save-network", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }

            JsonNode body = mapper.readTree(ctx.body());
            Settings old = configManager.getSettings();

            Network updatedNet = new Network(
                    body.path("serverPort").asInt(old.network().serverPort()),
                    old.network().maxTrustedDevices(),
                    old.network().maxMessagesPerSecond(),
                    old.network().maxTimeoutMinutes(),
                    body.path("encryption").asBoolean(old.network().encryptionEnabled())
            );
            Ui.WindowConfig updatedWin = new Ui.WindowConfig(
                    old.ui().window().title(),
                    old.ui().window().width(),
                    old.ui().window().height(),
                    old.ui().window().enableFullscreen(),
                    body.path("devMode").asBoolean(old.ui().window().enableDevMode())
            );
            Ui updatedUi = new Ui(updatedWin, old.ui().defaultTheme(), old.ui().maxChatDomMessages(), old.ui().fontScalePercent());

            configManager.setSettings(new Settings(updatedUi, old.logic(), updatedNet, old.storage()));
            configManager.saveSettingsFile();
            socketGateway.updateConfig(updatedNet);
            ctx.result("{\"ok\":true}");
        });

        routes.post("/api/tokens/issue", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result(mapper.writeValueAsString(Map.of("ok", false, "error", "FORBIDDEN_IP:" + ctx.ip())));
                return;
            }

            String newToken = KeyGenerator.issueToken(guard, configManager.getSettings(), mapper);
            if (newToken == null) {
                ctx.status(400).result("{\"ok\":false,\"error\":\"MAX_TOKENS_REACHED\"}");
                return;
            }
            ctx.result(mapper.writeValueAsString(Map.of("ok", true, "token", newToken)));
        });

        routes.post("/api/tokens/revoke", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }
            if (guard.getTrustedTokensSnapshot().size() <= 1) {
                ctx.status(400).result("{\"ok\":false,\"error\":\"LAST_TOKEN_PROTECTED\"}");
                return;
            }

            String targetToken = mapper.readTree(ctx.body()).path("token").asString("");
            boolean revoked = KeyGenerator.revokeToken(targetToken, guard, configManager.getSettings(), mapper);
            if (revoked) socketGateway.kickDevice(targetToken);
            ctx.result(mapper.writeValueAsString(Map.of("ok", revoked)));
        });

        routes.post("/api/metrics/reset", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }
            Metrics.reset();
            ctx.contentType("application/json; charset=utf-8").result("{\"ok\":true}");
        });
    }

    public static void warmupExternalIp(Settings settings, ObjectMapper mapper) {
        getExternalIp(settings, mapper);
    }

    private static String getLocalLanIp() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            String ip = socket.getLocalAddress().getHostAddress();
            if (ip != null && !ip.startsWith("127.")) return ip;
        } catch (Exception ignored) {
        }
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private static String getExternalIp(Settings settings, ObjectMapper mapper) {
        if (cachedExternalIp != null) return cachedExternalIp;
        List<String> defaults = List.of("https://bitrix24.ru", "https://ifconfig.me", "https://ident.me", "https://ipify.org");
        Path target = (settings != null && settings.storage().dirIpMirrors() != null)
                ? settings.storage().dirIpMirrors() : Storage.DEFAULT_IP_MIRRORS_PATH;

        List<String> urls = defaults;
        try {
            if (Files.notExists(target)) {
                WriterFile.saveJson(target, defaults, mapper);
            } else {
                List<String> loaded = mapper.readValue(target.toFile(), new TypeReference<>() {
                });
                if (loaded != null && !loaded.isEmpty()) urls = loaded;
            }
        } catch (Exception ignored) {
        }

        for (String url : urls) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMillis(1500)).GET().build();
                String body = IP_PROBE_CLIENT.send(req, HttpResponse.BodyHandlers.ofString()).body().trim();
                if (body.matches("^(\\d{1,3}\\.){3}\\d{1,3}$")) {
                    cachedExternalIp = body;
                    return body;
                }
            } catch (Exception ignored) {
            }
        }
        return "Недоступен";
    }
}
