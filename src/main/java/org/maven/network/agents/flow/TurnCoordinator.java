package org.maven.network.agents.flow;

import org.maven.config.AgentsService;
import org.maven.config.ConfigManager;
import org.maven.core.state.World;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.bridges.api.BridgeHttpApi;
import org.maven.network.agents.bridges.browser.BridgeBrowserTab;
import org.maven.network.agents.bridges.local.BridgeLocalNet;
import org.maven.network.agents.format.Reply;
import org.maven.network.client.format.Packet;
import org.maven.network.client.format.Session;
import org.maven.network.client.gateway.socket.SocketGateway;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Координатор игровых ходов: связывает входящие WebSocket-пакеты игроков с оркестром ИИ-агентов
 */
public class TurnCoordinator {
    private final TurnPipeline pipeline;
    private final SocketGateway gateway;
    private final World world;
    private final List<String> recentHistory = new CopyOnWriteArrayList<>();

    public TurnCoordinator(ConfigManager configManager, SocketGateway gateway, World world, ObjectMapper mapper) {
        this.gateway = gateway;
        this.world = world;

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
        String payload = packet.payload() != null ? String.valueOf(packet.payload()).trim() : "";

        if (event == Packet.FromClient.Event.PLAYER_TURN && !payload.isBlank()) {
            Thread.ofVirtual().start(() -> processPlayerTurn(payload));
        } else {
            WriterConsole.printLog("Пакет [" + event + "] от клиента: " + payload);
        }
    }

    private void processPlayerTurn(String actionText) {
        if (pipeline.isBusy()) return;

        long turn = world.currentTurn();
        AtomicBoolean busyFlag = new AtomicBoolean(true);
        gateway.setBusy(true);
        gateway.broadcast(Packet.FromServer.status(turn, 1L, busyFlag));

        try {
            Map<String, Reply> replies = pipeline.runTurn(actionText, List.copyOf(recentHistory));
            Reply narrator = replies.get("narrator");

            if (narrator != null && narrator.ok()) {
                recentHistory.add("Player: " + actionText);
                recentHistory.add("Narrator: " + narrator.text());
                while (recentHistory.size() > 16) {
                    recentHistory.removeFirst();
                }

                long nextTurn = world.nextTurn();
                Map<String, Object> resultPayload = Map.of(
                        "turn", nextTurn,
                        "playerAction", actionText,
                        "narrator", narrator.text(),
                        "notes", extractNotes(replies)
                );
                gateway.broadcast(Packet.FromServer.message(
                        nextTurn, 1L, Packet.FromServer.Event.STATE_UPDATE, resultPayload, new AtomicBoolean(false)
                ));
            } else {
                String err = narrator != null ? narrator.errorCode() + ": " + narrator.errorMessage() : "UNKNOWN_AI_ERROR";
                gateway.broadcast(Packet.FromServer.error(turn, 1L, err, new AtomicBoolean(false)));
            }
        } catch (Exception e) {
            gateway.broadcast(Packet.FromServer.error(turn, 1L, "PIPELINE_EXCEPTION: " + e.getMessage(), new AtomicBoolean(false)));
        } finally {
            gateway.setBusy(false);
            gateway.broadcast(Packet.FromServer.status(world.currentTurn(), 1L, new AtomicBoolean(false)));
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
