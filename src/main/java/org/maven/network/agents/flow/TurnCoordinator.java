package org.maven.network.agents.flow;

import org.maven.config.AgentsService;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Координатор игровых ходов и синхронизации истории диалога из вкладки Рассказчика
 */
public class TurnCoordinator {
    private final TurnPipeline pipeline;
    private final SocketGateway gateway;
    private final World world;
    private final ObjectMapper mapper;
    private final Path agentsPath;
    private final BridgeBrowserTab browserBridge;
    private final List<String> recentHistory = new CopyOnWriteArrayList<>();

    public TurnCoordinator(ConfigManager configManager, SocketGateway gateway, World world, ObjectMapper mapper) {
        this.gateway = gateway;
        this.world = world;
        this.mapper = mapper;
        this.agentsPath = configManager.getSettings().storage().dirAgents();
        this.browserBridge = new BridgeBrowserTab(mapper, configManager.getSettings().storage().dirDataMod());

        Map<String, Bridge> bridges = Map.of(
                "API", new BridgeHttpApi(mapper),
                "LOCAL_APP", new BridgeLocalNet(mapper),
                "BROWSER_TAB", browserBridge,
                "HIDDEN_TAB", browserBridge
        );

        AgentRouter router = new AgentRouter(agentsPath, mapper, bridges);
        this.pipeline = new TurnPipeline(router, agentsPath, mapper);
    }

    public void onClientConnected(Session session) {
        Thread.ofVirtual().start(() -> sendHistorySnapshot(session));
    }

    @SuppressWarnings("unchecked")
    public void sendHistorySnapshot(Session session) {
        try {
            Map<String, Object> allCfg = AgentsService.getConfigSnapshot(agentsPath, mapper);
            if (!(allCfg.get("narrator") instanceof Map<?, ?> narMap)) return;
            Map<String, Object> primary = (Map<String, Object>) narMap.get("primary");
            if (primary == null || !"BROWSER_TAB".equals(primary.get("protocol"))) return;

            List<String> rawItems = browserBridge.fetchHistory(primary);
            if (rawItems.isEmpty()) return;

            List<Map<String, Object>> cleanedList = new ArrayList<>();
            for (String itemJson : rawItems) {
                JsonNode node = mapper.readTree(itemJson);
                String role = node.path("role").asString("narrator");
                if ("player".equals(role)) {
                    String cleanUser = node.path("text").asString("").replaceFirst("(?s).*?\\[PLAYER ACTION\\]\\s*", "").trim();
                    if (!cleanUser.isBlank()) {
                        cleanedList.add(Map.of("cls", "player", "text", cleanUser, "codeBlocks", List.of(), "tags", List.of()));
                    }
                } else {
                    var cleaned = ReplyCleaner.cleanAndExtract(itemJson, mapper);
                    if (!cleaned.narrative().isBlank() || !cleaned.codeBlocks().isEmpty() || !cleaned.tags().isEmpty()) {
                        cleanedList.add(Map.of("cls", "narrator", "text", cleaned.narrative(), "codeBlocks", cleaned.codeBlocks(), "tags", cleaned.tags()));
                    }
                }
            }
            if (!cleanedList.isEmpty()) {
                gateway.sendPacket(session, Packet.FromServer.message(
                        world.currentTurn(), EntityId.WORLD_MAIN, Packet.FromServer.Event.SNAPSHOT, cleanedList, new AtomicBoolean(gateway.getBusy())
                ));
            }
        } catch (Exception e) {
            WriterConsole.printLog("[HistorySync] Не удалось загрузить историю вкладки: " + e.getMessage());
        }
    }

    public void handlePacket(Session session, Packet.FromClient packet) {
        Packet.FromClient.Event event = packet.event();
        long targetId = packet.dataId();
        EntityId.Domain domain = EntityId.domainOf(targetId);
        String payload = packet.payload() != null ? String.valueOf(packet.payload()).trim() : "";

        if (event == Packet.FromClient.Event.SYNC_REQUEST) {
            onClientConnected(session);
        } else if (event == Packet.FromClient.Event.PLAYER_TURN && !payload.isBlank()) {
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
                    if (!cleanedNote.narrative().isBlank()) allTags.add(Map.of("label", role, "detail", cleanedNote.narrative()));
                });
                recentHistory.add("Player: " + actionText);
                recentHistory.add("Narrator: " + cleanedNarrator.narrative());
                while (recentHistory.size() > 16) recentHistory.removeFirst();

                long nextTurn = world.nextTurn();
                gateway.broadcast(Packet.FromServer.message(nextTurn, EntityId.WORLD_MAIN, Packet.FromServer.Event.STATE_UPDATE,
                        Map.of("turn", nextTurn, "actorId", sourceId, "playerAction", actionText,
                                "narrator", cleanedNarrator.narrative(), "codeBlocks", cleanedNarrator.codeBlocks(), "tags", allTags),
                        new AtomicBoolean(false)));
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
            if (!"narrator".equals(role) && reply.ok() && !reply.text().isBlank()) map.put(role, reply.text());
        });
        return map;
    }

    public void shutdown() { pipeline.shutdown(); }
}
