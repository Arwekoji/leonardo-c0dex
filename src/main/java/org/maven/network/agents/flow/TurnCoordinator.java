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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Координатор игровых ходов, синхронизации истории и живых статусов агентов
 */
public class TurnCoordinator {
    private static final Map<String, String> DEFAULT_NAMES = Map.of(
            "narrator", "Рассказчик",
            "mechanic", "Механик",
            "director", "Режиссёр",
            "critic", "Критик"
    );

    private final TurnPipeline pipeline;
    private final SocketGateway gateway;
    private final World world;
    private final ObjectMapper mapper;
    private final Path agentsPath;
    private final BridgeBrowserTab browserBridge;
    private final Map<String, Bridge> bridges;
    private final List<String> recentHistory = new CopyOnWriteArrayList<>();
    private final Map<String, String> liveStates = new ConcurrentHashMap<>();
    private final Map<String, String> liveDetails = new ConcurrentHashMap<>();
    private volatile String currentPacing = "FREE_ROAM";

    public TurnCoordinator(ConfigManager configManager, SocketGateway gateway, World world, ObjectMapper mapper) {
        this.gateway = gateway;
        this.world = world;
        this.mapper = mapper;
        this.agentsPath = configManager.getSettings().storage().dirAgents();
        this.browserBridge = new BridgeBrowserTab(
                mapper,
                configManager.getSettings().storage().dirDataMod(),
                configManager.getSettings().logic()
        );

        this.bridges = Map.of(
                "API", new BridgeHttpApi(mapper),
                "LOCAL_APP", new BridgeLocalNet(mapper),
                "BROWSER_TAB", browserBridge,
                "HIDDEN_TAB", browserBridge
        );

        AgentRouter router = new AgentRouter(agentsPath, mapper, bridges);
        this.pipeline = new TurnPipeline(router, agentsPath, mapper);
        this.pipeline.setStatusListener((roleId, state, detail) -> {
            liveStates.put(roleId, state);
            liveDetails.put(roleId, detail == null ? "" : detail);
            broadcastAgentRoster();
        });
    }

    public void onClientConnected(Session session) {
        Thread.ofVirtual().start(() -> {
            sendAgentRoster(session);
            sendHistorySnapshot(session);
        });
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildAgentRoster() {
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            Map<String, Object> allCfg = AgentsService.getConfigSnapshot(agentsPath, mapper);
            boolean autonomous = allCfg.get("narrator") instanceof Map<?, ?> nm && Boolean.TRUE.equals(nm.get("autonomous"));
            List<String> activeSupportNames = new ArrayList<>();
            for (String sup : List.of("critic", "director", "mechanic")) {
                if (pipeline.isRoleActive(allCfg, sup)) {
                    activeSupportNames.add(resolveDisplayName((Map<String, Object>) allCfg.get(sup), sup));
                }
            }

            for (String roleId : List.of("narrator", "critic", "director", "mechanic")) {
                if (!pipeline.isRoleActive(allCfg, roleId)) continue;
                Map<String, Object> roleMap = (Map<String, Object>) allCfg.get(roleId);
                Map<String, Object> primary = (Map<String, Object>) roleMap.get("primary");
                Map<String, Object> fallback = (Map<String, Object>) roleMap.get("fallback");

                String displayName = resolveDisplayName(roleMap, roleId);
                String avatar = primary != null && primary.get("customAvatar") != null ? primary.get("customAvatar").toString().trim() : "";
                String color = primary != null && primary.get("accentColor") != null ? primary.get("accentColor").toString().trim() : "";

                int slowAfterSec = 90;
                if (primary != null && primary.get("timeoutSec") instanceof Number n) slowAfterSec = Math.max(1, n.intValue());
                else if (fallback != null && fallback.get("timeoutSec") instanceof Number n) slowAfterSec = Math.max(1, n.intValue());

                boolean ready = isChannelReady(primary) || (fallback != null && Boolean.TRUE.equals(fallback.get("enabled")) && isChannelReady(fallback));
                String state = liveStates.getOrDefault(roleId, "IDLE");
                String detail = liveDetails.getOrDefault(roleId, "");
                if (!ready && ("IDLE".equals(state) || "DISCONNECTED".equals(state))) {
                    state = "DISCONNECTED";
                    detail = "Внешний браузер или вкладка с драйвером не найдены";
                }

                String afterName = ("narrator".equals(roleId) && !autonomous && !activeSupportNames.isEmpty())
                        ? String.join(", ", activeSupportNames) : "Игрока";

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("role", roleId);
                item.put("name", displayName);
                item.put("avatar", avatar);
                item.put("color", color);
                item.put("state", state);
                item.put("detail", detail);
                item.put("afterName", afterName);
                item.put("autonomous", autonomous);
                item.put("slowAfterSec", slowAfterSec);
                list.add(item);
            }
        } catch (Exception ignored) {}
        return list;
    }

    @SuppressWarnings("unchecked")
    private String resolveDisplayName(Map<String, Object> roleMap, String roleId) {
        if (roleMap != null && roleMap.get("primary") instanceof Map<?, ?> p && p.get("name") != null) {
            String n = p.get("name").toString().trim();
            if (!n.isBlank()) return n;
        }
        return DEFAULT_NAMES.getOrDefault(roleId, roleId);
    }

    private boolean isChannelReady(Map<String, Object> ch) {
        if (ch == null || Boolean.FALSE.equals(ch.get("enabled"))) return false;
        String proto = ch.get("protocol") != null ? ch.get("protocol").toString() : "API";
        Bridge b = bridges.get(proto);
        return b != null && b.isReady(ch);
    }


    public void broadcastAgentRoster() {
        gateway.broadcast(Packet.FromServer.message(
                world.currentTurn(), EntityId.SYSTEM_CORE, Packet.FromServer.Event.AGENT_STATE, buildAgentRoster(), new AtomicBoolean(gateway.getBusy())
        ));
    }

    public void sendAgentRoster(Session session) {
        gateway.sendPacket(session, Packet.FromServer.message(
                world.currentTurn(), EntityId.SYSTEM_CORE, Packet.FromServer.Event.AGENT_STATE, buildAgentRoster(), new AtomicBoolean(gateway.getBusy())
        ));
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
            liveStates.clear();
            liveDetails.clear();
            onClientConnected(session);
        } else if (event == Packet.FromClient.Event.SET_PACING && !payload.isBlank()) {
            this.currentPacing = payload;
            WriterConsole.printLog("Темп игры изменён при ходе: " + payload);
        } else if (event == Packet.FromClient.Event.PLAYER_TURN && !payload.isBlank()) {
            if (domain != EntityId.Domain.ACTOR) {
                gateway.sendPacket(session, Packet.FromServer.error(
                        world.currentTurn(), EntityId.SYSTEM_CORE, "Ход игрока требует ID из домена ACTOR", new AtomicBoolean(false)));
                return;
            }
            Thread.ofVirtual().start(() -> processPlayerTurn(targetId, payload));
        } else if (event == Packet.FromClient.Event.WORLD_PULSE) {
            Thread.ofVirtual().start(() -> processPlayerTurn(EntityId.WORLD_MAIN, "[WORLD PULSE] Advance world events and ambient scene details."));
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
            broadcastAgentRoster();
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
