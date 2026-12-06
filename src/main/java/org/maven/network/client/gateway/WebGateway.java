package org.maven.network.client.gateway;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.network.Metrics;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.gateway.api.BridgeAgentsUi;
import org.maven.network.client.gateway.api.NetworkRoutes;
import org.maven.network.client.gateway.api.StyleRoutes;
import org.maven.network.client.gateway.socket.SocketGateway;
import tools.jackson.databind.ObjectMapper;
import org.maven.config.section.Storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Главный входной шлюз локального сервера (поднятие Javalin, статика и маршрутизация)
 */
public class WebGateway {
    private Javalin app;

    public void start(ConfigManager configManager, ConnectionGuard guard, SocketGateway socketGateway, ObjectMapper mapper) {
        Settings config = configManager.getSettings();

        if (this.app != null)
            throw new IllegalStateException("Сервер уже запущен!");
        if (socketGateway == null)
            throw new IllegalArgumentException("Отсутствует настроенный WebSocket");

        Path defClientDir = config.storage().dirDataDef().resolve(Storage.FRONTEND_REL_CLIENT_DIR);
        Path modsRootDir = config.storage().dirDataMod();

        this.app = Javalin.create(cfg -> {
            cfg.jetty.host = "0.0.0.0";
            cfg.jetty.port = config.network().serverPort();
            cfg.jetty.modifyWebSocketServletFactory(f ->
                    f.setIdleTimeout(Duration.ofMinutes(config.network().maxTimeoutMinutes())));

            if (Files.isDirectory(modsRootDir)) {
                try (var modStream = Files.list(modsRootDir)) {
                    var modDirs = modStream.filter(Files::isDirectory).sorted().toList();
                    if (modDirs.size() > org.maven.core.state.EntityId.MAX_MOD_INDEX) {
                        org.maven.util.design.writer.WriterConsole.printWarn(
                                "Обнаружено модов: " + modDirs.size() + ". Активны только первые " + org.maven.core.state.EntityId.MAX_MOD_INDEX);
                    }
                    modDirs.stream().limit(org.maven.core.state.EntityId.MAX_MOD_INDEX).forEach(modDir -> {
                        Path modClientDir = modDir.resolve(Storage.FRONTEND_REL_CLIENT_DIR);
                        if (Files.isDirectory(modClientDir)) {
                            cfg.staticFiles.add(sf -> {
                                sf.hostedPath = "/";
                                sf.directory = modClientDir.toString();
                                sf.location = Location.EXTERNAL;
                            });
                        }
                    });
                } catch (Exception ignored) {
                }
            }

            if (!Files.isDirectory(defClientDir)) {
                throw new IllegalArgumentException("Отсутствует папка " + defClientDir);
            }
            cfg.staticFiles.add(sf -> {
                sf.hostedPath = "/";
                sf.directory = defClientDir.toString();
                sf.location = Location.EXTERNAL;
            });

            cfg.routes.ws("/ws", ws -> {
                ws.onConnect(socketGateway::onConnect);
                ws.onMessage(socketGateway::onMessage);
                ws.onClose(socketGateway::onClose);
                ws.onError(socketGateway::onError);
            });

            cfg.routes.before("/api/*", ctx -> ctx.attribute("reqStartNs", System.nanoTime()));
            cfg.routes.after("/api/*", ctx -> {
                Long start = ctx.attribute("reqStartNs");
                if (start != null) {
                    Metrics.recordHttp((System.nanoTime() - start) / 1_000_000L);
                }
            });

            StyleRoutes.register(cfg.routes, configManager, mapper);
            NetworkRoutes.register(cfg.routes, configManager, guard, socketGateway, mapper);
            BridgeAgentsUi.register(cfg.routes, configManager, guard, mapper);
        });

        this.app.start();
        CompletableFuture.runAsync(() -> NetworkRoutes.warmupExternalIp(config, mapper));
    }

    public void stop() {
        if (this.app != null) {
            this.app.stop();
            this.app = null;
        }
    }
}