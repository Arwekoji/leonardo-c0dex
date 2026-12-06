package org.maven.network.agents.flow;

import org.maven.config.AgentsService;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Конвейер игрового хода: аналитики (Механик, Режиссёр, Критик) -> Рассказчик (или автономный режим)
 */
public class TurnPipeline {
    private static final List<String> SUPPORT_ROLES = List.of("mechanic", "director", "critic");

    private final AgentRouter router;
    private final Path agentsPath;
    private final ObjectMapper mapper;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final AtomicBoolean busy = new AtomicBoolean(false);

    public TurnPipeline(AgentRouter router, Path agentsPath, ObjectMapper mapper) {
        this.router = router;
        this.agentsPath = agentsPath;
        this.mapper = mapper;
    }

    public boolean isBusy() {
        return busy.get();
    }

    public Map<String, Reply> runTurn(String playerAction, List<String> recentHistory) {
        if (!busy.compareAndSet(false, true)) {
            return Map.of("narrator", Reply.failure("PIPELINE_BUSY", "Оркестр уже обрабатывает предыдущий ход", 0));
        }

        try {
            Map<String, Object> cfg = AgentsService.getConfigSnapshot(agentsPath, mapper);
            Map<String, Reply> results = new LinkedHashMap<>();

            // Если у Рассказчика включён автономный режим — пропускаем запуск и ожидание вторичных агентов
            if (!isNarratorAutonomous(cfg)) {
                Map<String, CompletableFuture<Reply>> asyncTasks = new LinkedHashMap<>();
                for (String roleId : SUPPORT_ROLES) {
                    if (!isRoleActive(cfg, roleId)) continue;
                    if (isFlagEnabled(cfg, roleId, "allowParallel")) {
                        asyncTasks.put(roleId, CompletableFuture.supplyAsync(
                                () -> router.dispatch(roleId, playerAction, recentHistory), pool));
                    } else {
                        results.put(roleId, router.dispatch(roleId, playerAction, recentHistory));
                    }
                }
                for (var entry : asyncTasks.entrySet()) {
                    results.put(entry.getKey(), entry.getValue().join());
                }
            }

            // Формируем запрос для Рассказчика (на английском для экономии токенов)
            StringBuilder narratorInput = new StringBuilder();
            narratorInput.append("[PLAYER ACTION]\n").append(playerAction).append("\n");

            for (String roleId : SUPPORT_ROLES) {
                Reply r = results.get(roleId);
                if (r != null && r.ok() && !r.text().isBlank()) {
                    narratorInput.append("\n[").append(roleId.toUpperCase()).append(" NOTES]\n").append(r.text()).append("\n");
                }
            }

            Reply narratorReply = router.dispatch("narrator", narratorInput.toString(), recentHistory);
            results.put("narrator", narratorReply);
            return results;
        } catch (Exception e) {
            return Map.of("narrator", Reply.failure("CONFIG_ERROR", e.getMessage(), 0));
        } finally {
            busy.set(false);
        }
    }

    private boolean isNarratorAutonomous(Map<String, Object> allCfg) {
        return isFlagEnabled(allCfg, "narrator", "autonomous");
    }

    @SuppressWarnings("unchecked")
    private boolean isRoleActive(Map<String, Object> allCfg, String roleId) {
        if (!(allCfg.get(roleId) instanceof Map<?, ?> roleMap)) return false;
        Map<String, Object> primary = (Map<String, Object>) roleMap.get("primary");
        Map<String, Object> fallback = (Map<String, Object>) roleMap.get("fallback");
        boolean pOk = primary != null && !Boolean.FALSE.equals(primary.get("enabled"));
        boolean fOk = fallback != null && Boolean.TRUE.equals(fallback.get("enabled"));
        return pOk || fOk;
    }

    private boolean isFlagEnabled(Map<String, Object> allCfg, String roleId, String flagName) {
        if (!(allCfg.get(roleId) instanceof Map<?, ?> roleMap)) return false;
        return Boolean.TRUE.equals(roleMap.get(flagName));
    }

    public void shutdown() {
        pool.shutdownNow();
    }
}
