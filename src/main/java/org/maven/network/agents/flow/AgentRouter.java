package org.maven.network.agents.flow;

import org.maven.config.AgentsService;
import org.maven.network.Metrics;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Маршрутизатор запросов: выбор моста по протоколу и резервирование (Основной -> Дублёр)
 */
public class AgentRouter {
    private final Path agentsPath;
    private final ObjectMapper mapper;
    private final Map<String, Bridge> bridges;
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final ChatCounter chatCounter = new ChatCounter();

    public AgentRouter(Path agentsPath, ObjectMapper mapper, Map<String, Bridge> bridges) {
        this.agentsPath = agentsPath;
        this.mapper = mapper;
        this.bridges = bridges;
    }

    @SuppressWarnings("unchecked")
    public Reply dispatch(String roleId, String userMessage, List<String> history) {
        Map<String, Object> allAgents;
        try {
            allAgents = AgentsService.getConfigSnapshot(agentsPath, mapper);
        } catch (Exception e) {
            return Reply.failure("CONFIG_ERROR", "Ошибка чтения agents.json: " + e.getMessage(), 0);
        }

        Object roleObj = allAgents.get(roleId);
        if (!(roleObj instanceof Map<?, ?> roleMap)) {
            return Reply.failure("ROLE_MISSING", "Роль не найдена в agents.json: " + roleId, 0);
        }

        Map<String, Object> primaryCfg = (Map<String, Object>) roleMap.get("primary");
        Map<String, Object> fallbackCfg = (Map<String, Object>) roleMap.get("fallback");

        Reply primaryReply = executeSlot(roleId, "primary", primaryCfg, userMessage, history);
        if (primaryReply.ok()) {
            return primaryReply;
        }

        WriterConsole.printLog("[" + roleId + "] Основной канал дал сбой (" + primaryReply.errorCode() + "): " + primaryReply.errorMessage());

        if (fallbackCfg != null && Boolean.TRUE.equals(fallbackCfg.get("enabled"))) {
            Metrics.incAiFallback();
            WriterConsole.printLog("[" + roleId + "] Переключение на Дублёра...");
            return executeSlot(roleId, "fallback", fallbackCfg, userMessage, history);
        }

        return primaryReply;
    }

    private Reply executeSlot(String roleId, String slot, Map<String, Object> cfg, String userMessage, List<String> history) {
        if (cfg == null) {
            return Reply.failure("SLOT_NULL", "Конфигурация слота отсутствует", 0);
        }

        String protocol = str(cfg, "protocol", "API");
        Bridge bridge = bridges.get(protocol);
        if (bridge == null) {
            return Reply.failure("NO_BRIDGE", "Неизвестный протокол: " + protocol, 0);
        }

        String slotKey = roleId + ":" + slot;
        int cooldownSec = num(cfg, "cooldownSec", 5);
        int maxReset = num(cfg, "maxMessagesBeforeReset", 0);
        String sysPrompt = str(cfg, "systemPrompt", "");
        String turnPrompt = str(cfg, "turnPrompt", "");
        String pulsePrompt = str(cfg, "pulsePrompt", "");
        boolean injectFirst = !Boolean.FALSE.equals(cfg.get("injectPromptOnFirstMsg"));

        String effectiveUserMsg = userMessage;
        if ("narrator".equals(roleId)) {
            boolean isPulse = userMessage.contains("[WORLD PULSE]");
            String extra = isPulse ? pulsePrompt : turnPrompt;
            if (!extra.isBlank()) {
                effectiveUserMsg = "[NARRATOR DIRECTIVE]\n" + extra + "\n\n" + userMessage;
            }
        }

        cooldownTimer.awaitReady(slotKey, cooldownSec);
        boolean shouldReset = chatCounter.shouldResetAndIncrement(slotKey, maxReset);

        Prompt prompt = new Prompt(roleId, sysPrompt, effectiveUserMsg, history, shouldReset, injectFirst);
        Reply reply = bridge.ask(cfg, prompt);

        if (reply.ok()) {
            cooldownTimer.markDone(slotKey);
        } else {
            chatCounter.resetSlot(slotKey);
        }
        return reply;
    }

    public void resetSession() {
        cooldownTimer.resetAll();
        chatCounter.resetAll();
    }

    private static String str(Map<String, Object> map, String key, String def) {
        Object val = map.get(key);
        return val != null ? val.toString().trim() : def;
    }

    private static int num(Map<String, Object> map, String key, int def) {
        Object val = map.get(key);
        if (val instanceof Number n) return n.intValue();
        try {
            return val != null ? Integer.parseInt(val.toString()) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
