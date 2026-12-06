package org.maven.network.client.gateway.api;

import io.javalin.config.RoutesConfig;
import org.maven.config.AgentsService;
import org.maven.config.ConfigManager;
import org.maven.network.agents.bridges.browser.TabFinder;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.HostGuard;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.Map;

/**
 * REST-мост между панелью настроек UI и конфигурацией / поиском ИИ-агентов
 */
public final class BridgeAgentsUi {
    private BridgeAgentsUi() {
    }

    public static void register(RoutesConfig routes, ConfigManager configManager, ConnectionGuard guard, ObjectMapper mapper) {
        routes.get("/api/agents", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(401).result("{\"error\":\"Unauthorized\"}");
                return;
            }
            Path agentsPath = configManager.getSettings().storage().dirAgents();
            ctx.contentType("application/json; charset=UTF-8")
                    .result(AgentsService.loadRawJson(agentsPath, mapper));
        });

        routes.post("/api/save-agents", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"error\":\"Forbidden\"}");
                return;
            }
            Path agentsPath = configManager.getSettings().storage().dirAgents();
            AgentsService.saveRawJson(agentsPath, ctx.body(), mapper);
            ctx.contentType("application/json; charset=UTF-8").result("{\"ok\":true}");
        });

        routes.get("/api/browser-discovery", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(401).result("{\"error\":\"Unauthorized\"}");
                return;
            }
            var discovery = TabFinder.discover(ctx.queryParam("endpoint"), configManager.getSettings().storage().dirDataMod(), mapper);
            ctx.contentType("application/json; charset=UTF-8")
                    .result(mapper.writeValueAsString(discovery));
        });

        routes.post("/api/browser-launch", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"error\":\"Forbidden\"}");
                return;
            }
            JsonNode body = mapper.readTree(ctx.body());
            String browserId = body.path("browserId").asString("");
            int port = body.path("port").asInt(9222);
            Path profileDir = configManager.getSettings().storage().dirDataDef()
                    .resolve("server/browser_profile_" + (browserId.isBlank() ? "default" : browserId));

            boolean launched = TabFinder.launchBrowser(browserId, port, profileDir);
            ctx.contentType("application/json; charset=UTF-8")
                    .result(mapper.writeValueAsString(Map.of("ok", launched, "port", port)));
        });
    }
}
