package org.maven.network.agents.bridges.browser;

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
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Мост управления внешней вкладкой браузера по спецификации драйвера (configs/drivers/agents/*.json)
 */
public class BridgeBrowserTab implements Bridge {
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper;
    private final Path modsRootDir;
    private final AtomicInteger cmdSeq = new AtomicInteger(1);

    private record MatchedTab(String wsUrl, String url, DriverRegistry.DriverSpec driver) {}

    public BridgeBrowserTab(ObjectMapper mapper) {
        this(mapper, Storage.DEFAULT_DATA_MOD);
    }

    public BridgeBrowserTab(ObjectMapper mapper, Path modsRootDir) {
        this.mapper = mapper;
        this.modsRootDir = modsRootDir;
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) {
        return resolveTabAndDriver(cfg) != null;
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        MatchedTab target = resolveTabAndDriver(cfg);
        if (target == null) {
            return Reply.failure("TAB_NOT_FOUND", "Подходящая вкладка с активным драйвером не найдена", 0);
        }

        DriverRegistry.DriverSpec drv = target.driver();
        String wsUrl = target.wsUrl();

        try {
            if (prompt.resetChat() && !drv.newChatButtonSelector().isBlank()) {
                String resetJs = """
                        (() => {
                          const btn = document.querySelector(%s);
                          if (btn) { btn.click(); return 'RESET'; }
                          return 'NO_BTN';
                        })()
                        """.formatted(mapper.writeValueAsString(drv.newChatButtonSelector()));
                if ("RESET".equals(evalCdp(wsUrl, resetJs))) {
                    Thread.sleep(1200);
                }
            }

            String payloadText = prompt.buildMergedMessage();
            String escapedText = mapper.writeValueAsString(payloadText);
            String escapedInputSel = mapper.writeValueAsString(drv.inputSelector());
            String escapedSendSel = mapper.writeValueAsString(drv.sendButtonSelector());

            String injectJs = """
                    (() => {
                      const el = document.querySelector(%s);
                      if (!el) return 'NO_INPUT';
                      el.focus();
                      if (el.tagName === 'TEXTAREA') {
                        const setter = Object.getOwnPropertyDescriptor(window.HTMLTextAreaElement.prototype, 'value').set;
                        setter.call(el, %s);
                        el.dispatchEvent(new Event('input', { bubbles: true }));
                      } else {
                        el.innerText = %s;
                        el.dispatchEvent(new InputEvent('input', { bubbles: true, data: %s }));
                      }
                      setTimeout(() => {
                        const sendSel = %s;
                        const btn = sendSel ? document.querySelector(sendSel) : null;
                        if (btn && !btn.disabled) btn.click();
                        else el.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', code: 'Enter', keyCode: 13, bubbles: true }));
                      }, 180);
                      return 'SENT';
                    })()
                    """.formatted(escapedInputSel, escapedText, escapedText, escapedText, escapedSendSel);

            String extractJs = buildExtractJs(drv);
            String baselineDom = evalCdp(wsUrl, extractJs);

            String injectRes = evalCdp(wsUrl, injectJs);
            if ("NO_INPUT".equals(injectRes)) {
                long ms = (System.nanoTime() - startNs) / 1_000_000L;
                return Reply.failure("DOM_MISSING", "Поле ввода не найдено по селектору драйвера [" + drv.tag() + "]", ms);
            }

            String prevText = "";
            int stableTicks = 0;
            for (int i = 0; i < 90; i++) {
                Thread.sleep(1000);
                String currentRaw = evalCdp(wsUrl, extractJs);
                String current = cleanWithDriverRules(currentRaw, baselineDom, payloadText, drv);

                if (!current.isBlank() && current.equals(prevText)) {
                    if (++stableTicks >= 2) {
                        long ms = (System.nanoTime() - startNs) / 1_000_000L;
                        Metrics.recordAiTurn(ms);
                        return Reply.success(current, ms);
                    }
                } else {
                    prevText = current;
                    stableTicks = 0;
                }
            }

            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return prevText.isBlank()
                    ? Reply.failure("TIMEOUT", "Таймаут ожидания ответа от [" + drv.tag() + "]", ms)
                    : Reply.success(prevText, ms);
        } catch (Exception e) {
            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return Reply.failure("CDP_ERROR", e.getMessage(), ms);
        }
    }

    private String buildExtractJs(DriverRegistry.DriverSpec drv) throws Exception {
        String containerSel = mapper.writeValueAsString(drv.replyContainerSelector());
        return """
                (() => {
                  const sel = %s;
                  let target = null;
                  if (sel) {
                    const list = document.querySelectorAll(sel);
                    if (list.length) target = list[list.length - 1];
                  }
                  if (!target) target = document.body;

                  const clone = target.cloneNode(true);
                  clone.querySelectorAll('button, svg, [role="button"], style, script, nav, header, footer, textarea, [contenteditable="true"]').forEach(n => n.remove());

                  const codeBlocks = [];
                  clone.querySelectorAll('pre').forEach(pre => {
                    const codeEl = pre.querySelector('code') || pre;
                    const rawCode = (codeEl.innerText || '').trim();
                    if (rawCode) codeBlocks.push('\\n```json\\n' + rawCode + '\\n```\\n');
                    pre.remove();
                  });

                  clone.querySelectorAll('h1, h2, h3, h4').forEach(h => {
                    const lvl = '#'.repeat(Number(h.tagName[1]) || 2);
                    h.textContent = '\\n\\n' + lvl + ' ' + h.textContent.trim() + '\\n';
                  });
                  clone.querySelectorAll('li').forEach(li => {
                    li.textContent = '\\n• ' + li.textContent.trim();
                  });
                  clone.querySelectorAll('p, blockquote, tr').forEach(p => {
                    p.appendChild(document.createTextNode('\\n\\n'));
                  });

                  const cleanText = (clone.innerText || '').trim();
                  return cleanText + (codeBlocks.length ? '\\n' + codeBlocks.join('\\n') : '');
                })()
                """.formatted(containerSel);
    }

    private String cleanWithDriverRules(String raw, String baseline, String sentPrompt, DriverRegistry.DriverSpec drv) {
        if (raw == null || raw.isBlank()) return "";
        if (baseline != null && raw.equals(baseline)) return "";

        String text = raw;
        int promptPos = text.lastIndexOf(sentPrompt.trim());
        if (promptPos >= 0) {
            text = text.substring(promptPos + sentPrompt.trim().length());
        }

        for (String prefix : drv.stripPrefixes()) {
            int pIdx = text.indexOf(prefix);
            if (pIdx >= 0 && pIdx < 120) {
                int lineEnd = text.indexOf('\n', pIdx);
                text = lineEnd >= 0 ? text.substring(lineEnd + 1) : "";
            }
        }
        for (String suffix : drv.stripSuffixes()) {
            int sIdx = text.indexOf(suffix);
            if (sIdx >= 0) text = text.substring(0, sIdx);
        }
        return text.trim();
    }

    @SuppressWarnings("unchecked")
    private MatchedTab resolveTabAndDriver(Map<String, Object> cfg) {
        String endpoint = cfg.get("endpoint") != null ? cfg.get("endpoint").toString() : "";
        String targetTitle = cfg.get("model") != null ? cfg.get("model").toString() : "";
        String targetUrl = cfg.get("targetUrlPattern") != null ? cfg.get("targetUrlPattern").toString() : "";
        String baseTargetUrl = targetUrl.split("\\?")[0];

        Map<String, Object> disc = TabFinder.discover(endpoint, modsRootDir, mapper);
        List<Map<String, Object>> tabs = (List<Map<String, Object>>) disc.get("tabs");
        if (tabs == null || tabs.isEmpty()) return null;

        for (Map<String, Object> t : tabs) {
            String url = String.valueOf(t.get("url"));
            String title = String.valueOf(t.get("title"));
            boolean match = (!targetTitle.isBlank() && title.contains(targetTitle))
                    || (!baseTargetUrl.isBlank() && url.startsWith(baseTargetUrl));
            if (match) {
                DriverRegistry.DriverSpec drv = DriverRegistry.findForUrl(url, modsRootDir, mapper);
                if (drv != null) {
                    return new MatchedTab(String.valueOf(t.get("wsUrl")), url, drv);
                }
            }
        }
        return null;
    }

    private String evalCdp(String wsUrl, String jsExpression) throws Exception {
        int id = cmdSeq.getAndIncrement();
        CompletableFuture<String> resultFuture = new CompletableFuture<>();
        StringBuilder frameBuf = new StringBuilder();

        WebSocket ws = httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .buildAsync(URI.create(wsUrl), new WebSocket.Listener() {
                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        frameBuf.append(data);
                        if (last) {
                            try {
                                JsonNode root = mapper.readTree(frameBuf.toString());
                                if (root.path("id").asInt() == id) {
                                    resultFuture.complete(root.path("result").path("result").path("value").asString(""));
                                }
                            } catch (Exception e) {
                                resultFuture.completeExceptionally(e);
                            }
                            frameBuf.setLength(0);
                        }
                        webSocket.request(1);
                        return null;
                    }
                }).get(5, TimeUnit.SECONDS);

        try {
            String cmd = mapper.writeValueAsString(Map.of(
                    "id", id,
                    "method", "Runtime.evaluate",
                    "params", Map.of("expression", jsExpression, "returnByValue", true)
            ));
            ws.sendText(cmd, true).get(3, TimeUnit.SECONDS);
            return resultFuture.get(8, TimeUnit.SECONDS);
        } finally {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "done");
        }
    }
}