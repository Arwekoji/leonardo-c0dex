package org.maven.network.agents.flow;

import org.maven.config.ConfigManager;
import org.maven.core.state.EntityId;
import org.maven.core.state.World;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.bridges.api.BridgeHttpApi;
import org.maven.network.agents.bridges.browser.BridgeBrowserTab;
import org.maven.network.agents.bridges.local.BridgeLocalNet;
import org.maven.network.agents.format.Reply;
import org.maven.network.agents.format.ReplyCleaner;
import org.maven.network.client.format.Packet;
import org.maven.network.client.format.Session;
import org.maven.network.client.gateway.socket.SocketGateway;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Координатор игровых ходов: маршрутизация пакетов по слоям EntityId и запуск оркестра
 */
public class TurnCoordinator {
    private final TurnPipeline pipeline;
    private final SocketGateway gateway;
    private final World world;
    private final ObjectMapper mapper;
    private final List<String> recentHistory = new CopyOnWriteArrayList<>();

    public TurnCoordinator(ConfigManager configManager, SocketGateway gateway, World world, ObjectMapper mapper) {
        this.gateway = gateway;
        this.world = world;
        this.mapper = mapper;

        var agentsPath = configManager.getSettings().storage().dirAgents();
        Map<String, Bridge> bridges = Map.of(
                "API", new BridgeHttpApi(mapper),
                "LOCAL_APP", new BridgeLocalNet(mapper),
                "BROWSER_TAB", new BridgeBrowserTab(mapper),
                "HIDDEN_TAB", new BridgeBrowserTab(mapper)
        );

        AgentRouter router = new AgentRouter(agentsPath, mapper, bridges);
        this.pipeline = new TurnPipeline(router, agentsPath, mapper);
    }

    public void handlePacket(Session session, Packet.FromClient packet) {
        Packet.FromClient.Event event = packet.event();
        long targetId = packet.dataId();
        EntityId.Domain domain = EntityId.domainOf(targetId);
        String payload = packet.payload() != null ? String.valueOf(packet.payload()).trim() : "";

        if (event == Packet.FromClient.Event.PLAYER_TURN && !payload.isBlank()) {
            if (domain != EntityId.Domain.ACTOR) {
                gateway.sendPacket(session, Packet.FromServer.error(
                        world.currentTurn(), EntityId.SYSTEM_CORE, "Ход игрока требует ID из домена ACTOR", new AtomicBoolean(false)));
                return;
            }
            Thread.ofVirtual().start(() -> processPlayerTurn(targetId, payload));
        } else if (event == Packet.FromClient.Event.WORLD_PULSE) {
            Thread.ofVirtual().start(() -> processPlayerTurn(EntityId.WORLD_MAIN, "[WORLD PULSE] Advance world events and ambient scene details."));
        } else {
            WriterConsole.printLog("Пакет [" + event + "] (домен=" + domain + ", id=" + targetId + "): " + payload);
        }
    }

    private void processPlayerTurn(long sourceId, String actionText) {
        if (pipeline.isBusy()) return;

        long turn = world.currentTurn();
        gateway.setBusy(true);
        gateway.broadcast(Packet.FromServer.status(turn, EntityId.WORLD_MAIN, new AtomicBoolean(true)));

        try {
            Map<String, Reply> replies = pipeline.runTurn(actionText, List.copyOf(recentHistory));
            Reply narrator = replies.get("narrator");

            if (narrator != null && narrator.ok()) {
                var cleanedNarrator = ReplyCleaner.cleanAndExtract(narrator.text(), mapper);
                List<Map<String, String>> allTags = new ArrayList<>(cleanedNarrator.tags());

                extractNotes(replies).forEach((role, noteText) -> {
                    var cleanedNote = ReplyCleaner.cleanAndExtract(noteText, mapper);
                    allTags.addAll(cleanedNote.tags());
                    if (!cleanedNote.narrative().isBlank()) {
                        allTags.add(Map.of("label", role, "detail", cleanedNote.narrative()));
                    }
                });

                recentHistory.add("Player: " + actionText);
                recentHistory.add("Narrator: " + cleanedNarrator.narrative());
                while (recentHistory.size() > 16) {
                    recentHistory.removeFirst();
                }

                long nextTurn = world.nextTurn();
                Map<String, Object> resultPayload = Map.of(
                        "turn", nextTurn,
                        "actorId", sourceId,
                        "playerAction", actionText,
                        "narrator", cleanedNarrator.narrative(),
                        "tags", allTags
                );
                gateway.broadcast(Packet.FromServer.message(
                        nextTurn, EntityId.WORLD_MAIN, Packet.FromServer.Event.STATE_UPDATE, resultPayload, new AtomicBoolean(false)
                ));
            } else {
                String err = narrator != null ? narrator.errorCode() + ": " + narrator.errorMessage() : "UNKNOWN_AI_ERROR";
                gateway.broadcast(Packet.FromServer.error(turn, EntityId.WORLD_MAIN, err, new AtomicBoolean(false)));
            }
        } catch (Exception e) {
            gateway.broadcast(Packet.FromServer.error(turn, EntityId.WORLD_MAIN, "PIPELINE_EXCEPTION: " + e.getMessage(), new AtomicBoolean(false)));
        } finally {
            gateway.setBusy(false);
            gateway.broadcast(Packet.FromServer.status(world.currentTurn(), EntityId.WORLD_MAIN, new AtomicBoolean(false)));
        }
    }

    private Map<String, String> extractNotes(Map<String, Reply> replies) {
        Map<String, String> map = new LinkedHashMap<>();
        replies.forEach((role, reply) -> {
            if (!"narrator".equals(role) && reply.ok() && !reply.text().isBlank()) {
                map.put(role, reply.text());
            }
        });
        return map;
    }

    public void shutdown() {
        pipeline.shutdown();
    }
}
