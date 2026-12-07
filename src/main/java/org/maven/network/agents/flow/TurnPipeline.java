package org.maven.network.agents.flow;

import org.maven.config.AgentsService;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Конвейер игрового хода с публикацией живых статусов агентов
 */
public class TurnPipeline {
    public static final List<String> ALL_ROLES = List.of("narrator", "critic", "director", "mechanic");
    private static final List<String> SUPPORT_ROLES = List.of("critic", "director", "mechanic");

    @FunctionalInterface
    public interface StatusListener {
        void onAgentState(String roleId, String state, String detail);
    }

    private final AgentRouter router;
    private final Path agentsPath;
    private final ObjectMapper mapper;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private volatile StatusListener statusListener;

    public TurnPipeline(AgentRouter router, Path agentsPath, ObjectMapper mapper) {
        this.router = router;
        this.agentsPath = agentsPath;
        this.mapper = mapper;
    }

    public void setStatusListener(StatusListener listener) {
        this.statusListener = listener;
    }

    public boolean isBusy() {
        return busy.get();
    }

    private void emit(String roleId, String state, String detail) {
        StatusListener l = this.statusListener;
        if (l != null) l.onAgentState(roleId, state, detail);
    }

    public Map<String, Reply> runTurn(String playerAction, List<String> recentHistory) {
        if (!busy.compareAndSet(false, true)) {
            return Map.of("narrator", Reply.failure("PIPELINE_BUSY", "Оркестр уже обрабатывает предыдущий ход", 0));
        }

        try {
            Map<String, Object> cfg = AgentsService.getConfigSnapshot(agentsPath, mapper);
            Map<String, Reply> results = new LinkedHashMap<>();
            boolean autonomous = isFlagEnabled(cfg, "narrator", "autonomous");

            if (!autonomous) {
                List<String> activeSupport = SUPPORT_ROLES.stream().filter(r -> isRoleActive(cfg, r)).toList();
                if (!activeSupport.isEmpty()) {
                    emit("narrator", "WAITING", "В ожидании остальных");
                }

                Map<String, CompletableFuture<Reply>> asyncTasks = new LinkedHashMap<>();
                for (String roleId : activeSupport) {
                    if (isFlagEnabled(cfg, roleId, "allowParallel")) {
                        emit(roleId, "WORKING", "");
                        asyncTasks.put(roleId, CompletableFuture.supplyAsync(() -> dispatchWithState(roleId, playerAction, recentHistory), pool));
                    } else {
                        results.put(roleId, dispatchWithState(roleId, playerAction, recentHistory));
                    }
                }
                for (var entry : asyncTasks.entrySet()) {
                    results.put(entry.getKey(), entry.getValue().join());
                }
            }

            StringBuilder narratorInput = new StringBuilder();
            narratorInput.append("[PLAYER ACTION]\n").append(playerAction).append("\n");
            for (String roleId : SUPPORT_ROLES) {
                Reply r = results.get(roleId);
                if (r != null && r.ok() && !r.text().isBlank()) {
                    narratorInput.append("\n[").append(roleId.toUpperCase()).append(" NOTES]\n").append(r.text()).append("\n");
                }
            }

            Reply narratorReply = dispatchWithState("narrator", narratorInput.toString(), recentHistory);
            results.put("narrator", narratorReply);
            return results;
        } catch (Exception e) {
            emit("narrator", "ERROR", e.getMessage());
            return Map.of("narrator", Reply.failure("CONFIG_ERROR", e.getMessage(), 0));
        } finally {
            busy.set(false);
        }
    }

    private Reply dispatchWithState(String roleId, String input, List<String> history) {
        emit(roleId, "WORKING", "");
        Reply reply = router.dispatch(roleId, input, history);
        if (reply.ok()) {
            emit(roleId, "IDLE", "");
        } else {
            emit(roleId, "ERROR", reply.errorCode() + ": " + reply.errorMessage());
        }
        return reply;
    }

    @SuppressWarnings("unchecked")
    public boolean isRoleActive(Map<String, Object> allCfg, String roleId) {
        if (!(allCfg.get(roleId) instanceof Map<?, ?> roleMap)) return false;
        Map<String, Object> primary = (Map<String, Object>) roleMap.get("primary");
        Map<String, Object> fallback = (Map<String, Object>) roleMap.get("fallback");
        return (primary != null && !Boolean.FALSE.equals(primary.get("enabled")))
                || (fallback != null && Boolean.TRUE.equals(fallback.get("enabled")));
    }

    private boolean isFlagEnabled(Map<String, Object> allCfg, String roleId, String flagName) {
        if (!(allCfg.get(roleId) instanceof Map<?, ?> roleMap)) return false;
        return Boolean.TRUE.equals(roleMap.get(flagName));
    }

    public void shutdown() {
        pool.shutdownNow();
    }
}
