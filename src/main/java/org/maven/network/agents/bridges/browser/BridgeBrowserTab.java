package org.maven.network.agents.bridges.browser;

import org.maven.config.section.Logic;
import org.maven.config.section.Storage;
import org.maven.network.Metrics;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Мост управления внешней вкладкой браузера по спецификации DOM-драйвера
 */
public class BridgeBrowserTab implements Bridge {
    private static final int POLL_INTERVAL_MS = 1000;
    private static final int STABLE_TICKS_REQUIRED = 2;
    private static final int INJECT_SUBMIT_DELAY_MS = 250;
    private static final int CHAT_RESET_DELAY_MS = 1200;

    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private final Path modsRootDir;
    private final Logic logicCfg;
    private final AtomicInteger cmdSeq = new AtomicInteger(1);

    private record MatchedTab(String wsUrl, String url, DriverRegistry.DriverSpec driver) {}

    public BridgeBrowserTab(ObjectMapper mapper) {
        this(mapper, Storage.DEFAULT_DATA_MOD, Logic.defaults());
    }

    public BridgeBrowserTab(ObjectMapper mapper, Path modsRootDir) {
        this(mapper, modsRootDir, Logic.defaults());
    }

    public BridgeBrowserTab(ObjectMapper mapper, Path modsRootDir, Logic logicCfg) {
        this.mapper = mapper;
        this.modsRootDir = modsRootDir;
        this.logicCfg = logicCfg != null ? logicCfg : Logic.defaults();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(this.logicCfg.cdpConnectTimeoutMs()))
                .build();
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) { return resolveTabAndDriver(cfg) != null; }

    public List<String> fetchHistory(Map<String, Object> cfg) {
        MatchedTab target = resolveTabAndDriver(cfg);
        if (target == null) return List.of();
        try {
            String json = evalCdp(target.wsUrl(), DomScripts.buildExtractHistoryJs(target.driver(), mapper));
            JsonNode arr = mapper.readTree(json);
            if (!arr.isArray()) return List.of();
            List<String> list = new ArrayList<>();
            for (JsonNode n : arr) list.add(mapper.writeValueAsString(n));
            return list;
        } catch (Exception e) {
            return List.of();
        }
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        MatchedTab target = resolveTabAndDriver(cfg);
        if (target == null) return Reply.failure("TAB_NOT_FOUND", "Подходящая вкладка с драйвером не найдена", 0);

        DriverRegistry.DriverSpec drv = target.driver();
        String wsUrl = target.wsUrl();

        try {
            if (prompt.resetChat() && !drv.newChatButtonSelector().isBlank()) {
                String resetJs = "(() => { const b = document.querySelector(" + mapper.writeValueAsString(drv.newChatButtonSelector()) + "); if (b) { b.click(); return 'RESET'; } return 'NO'; })()";
                if ("RESET".equals(evalCdp(wsUrl, resetJs))) Thread.sleep(CHAT_RESET_DELAY_MS);
            }

            String payloadText = prompt.buildMergedMessage();
            String escText = mapper.writeValueAsString(payloadText);
            String injectJs = """
                    (() => {
                      const inputs = Array.from(document.querySelectorAll(%s));
                      const el = inputs[inputs.length - 1];
                      if (!el) return 'NO_INPUT';
                      el.focus();
                      if (el.tagName === 'TEXTAREA' || el.tagName === 'INPUT') {
                        el.select();
                        if (!document.execCommand('insertText', false, %s)) {
                          Object.getOwnPropertyDescriptor(window.HTMLTextAreaElement.prototype, 'value').set.call(el, %s);
                          el.dispatchEvent(new Event('input', { bubbles: true }));
                        }
                      } else {
                        document.execCommand('selectAll', false, null);
                        document.execCommand('insertText', false, %s);
                      }
                      setTimeout(() => {
                        const sel = %s;
                        const btns = sel ? Array.from(document.querySelectorAll(sel)).filter(b => !b.disabled) : [];
                        const btn = btns[btns.length - 1];
                        if (btn) btn.click();
                        else el.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', code: 'Enter', keyCode: 13, which: 13, bubbles: true }));
                      }, %d);
                      return 'SENT';
                    })()
                    """.formatted(mapper.writeValueAsString(drv.inputSelector()), escText, escText, escText, mapper.writeValueAsString(drv.sendButtonSelector()), INJECT_SUBMIT_DELAY_MS);

            String extractJs = DomScripts.buildExtractLastJs(drv, mapper);
            String baselineDom = evalCdp(wsUrl, extractJs);

            if ("NO_INPUT".equals(evalCdp(wsUrl, injectJs))) {
                return Reply.failure("DOM_MISSING", "Поле ввода не найдено [" + drv.tag() + "]", elapsedMs(startNs));
            }

            String prevText = "";
            int stableTicks = 0;
            int maxIterations = logicCfg.cdpMaxPollSeconds();
            for (int i = 0; i < maxIterations; i++) {
                Thread.sleep(POLL_INTERVAL_MS);
                String currentRaw = evalCdp(wsUrl, extractJs);
                String current = (currentRaw == null || currentRaw.equals(baselineDom)) ? "" : currentRaw.trim();
                int pPos = current.lastIndexOf(payloadText.trim());
                if (pPos >= 0) current = current.substring(pPos + payloadText.trim().length()).trim();

                if (!current.isBlank() && current.equals(prevText)) {
                    if (++stableTicks >= STABLE_TICKS_REQUIRED) {
                        long ms = elapsedMs(startNs);
                        Metrics.recordAiTurn(ms);
                        return Reply.success(current, ms);
                    }
                } else {
                    prevText = current;
                    stableTicks = 0;
                }
            }
            long ms = elapsedMs(startNs);
            return prevText.isBlank() ? Reply.failure("TIMEOUT", "Таймаут [" + drv.tag() + "]", ms) : Reply.success(prevText, ms);
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            String reason = cause.getMessage() != null && !cause.getMessage().isBlank()
                    ? cause.getMessage()
                    : cause.getClass().getSimpleName() + " (вкладка не ответила вовремя)";
            return Reply.failure("CDP_ERROR", reason, elapsedMs(startNs));
        }
    }

    private long elapsedMs(long startNs) {
        return (System.nanoTime() - startNs) / 1_000_000L;
    }

    @SuppressWarnings("unchecked")
    private MatchedTab resolveTabAndDriver(Map<String, Object> cfg) {
        String endpoint = cfg.get("endpoint") != null ? cfg.get("endpoint").toString() : "";
        String targetTitle = cfg.get("model") != null ? cfg.get("model").toString() : "";
        String baseUrl = (cfg.get("targetUrlPattern") != null ? cfg.get("targetUrlPattern").toString() : "").split("\\?")[0];

        Map<String, Object> disc = TabFinder.discover(endpoint, modsRootDir, mapper);
        List<Map<String, Object>> tabs = (List<Map<String, Object>>) disc.get("tabs");
        if (tabs == null) return null;

        for (Map<String, Object> t : tabs) {
            String url = String.valueOf(t.get("url"));
            String title = String.valueOf(t.get("title"));
            if ((!targetTitle.isBlank() && title.contains(targetTitle)) || (!baseUrl.isBlank() && url.startsWith(baseUrl))) {
                DriverRegistry.DriverSpec drv = DriverRegistry.findForUrl(url, modsRootDir, mapper);
                if (drv != null) return new MatchedTab(String.valueOf(t.get("wsUrl")), url, drv);
            }
        }
        return null;
    }

    private String evalCdp(String wsUrl, String jsExpression) throws Exception {
        int id = cmdSeq.getAndIncrement();
        CompletableFuture<String> res = new CompletableFuture<>();
        StringBuilder buf = new StringBuilder();
        long timeoutMs = logicCfg.cdpEvalTimeoutMs();

        WebSocket ws = httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofMillis(logicCfg.cdpConnectTimeoutMs()))
                .buildAsync(URI.create(wsUrl), new WebSocket.Listener() {
                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        buf.append(data);
                        if (last) {
                            try {
                                JsonNode root = mapper.readTree(buf.toString());
                                if (root.path("id").asInt() == id) {
                                    res.complete(root.path("result").path("result").path("value").asString(""));
                                }
                            } catch (Exception e) { res.completeExceptionally(e); }
                            buf.setLength(0);
                        }
                        webSocket.request(1);
                        return null;
                    }

                    @Override
                    public void onError(WebSocket webSocket, Throwable error) {
                        res.completeExceptionally(error);
                    }

                    @Override
                    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                        if (!res.isDone()) res.completeExceptionally(new IllegalStateException("CDP WebSocket закрыт (" + statusCode + ")"));
                        return null;
                    }
                }).get(timeoutMs, TimeUnit.MILLISECONDS);
        try {
            ws.sendText(mapper.writeValueAsString(Map.of("id", id, "method", "Runtime.evaluate", "params", Map.of("expression", jsExpression, "returnByValue", true))), true)
                    .get(timeoutMs, TimeUnit.MILLISECONDS);
            return res.get(timeoutMs, TimeUnit.MILLISECONDS);
        } finally {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "done");
        }
    }
}


