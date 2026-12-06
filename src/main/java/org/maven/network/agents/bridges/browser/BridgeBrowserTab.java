package org.maven.network.agents.bridges.browser;

import org.maven.network.Metrics;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Мост управления внешней вкладкой браузера через WebSocket CDP (Runtime.evaluate)
 */
public class BridgeBrowserTab implements Bridge {
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper;
    private final AtomicInteger cmdSeq = new AtomicInteger(1);

    public BridgeBrowserTab(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) {
        return findTargetWsUrl(cfg) != null;
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        String wsUrl = findTargetWsUrl(cfg);
        if (wsUrl == null) {
            return Reply.failure("TAB_NOT_FOUND", "Вкладка браузера не найдена или порт CDP закрыт", 0);
        }

        try {
            String payloadText = prompt.buildMergedMessage();
            String escapedText = mapper.writeValueAsString(payloadText);

            // Универсальный скрипт вставки запроса в поле ввода веб-чата (Gemini, ChatGPT, DeepSeek, Claude, Qwen)
            String injectJs = """
                    (() => {
                      const el = document.querySelector('div[contenteditable="true"][role="textbox"], div[contenteditable="true"], textarea');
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
                        const btn = document.querySelector('button[aria-label*="Send"], button[aria-label*="Отправить"], button[data-testid="send-button"]');
                        if (btn && !btn.disabled) btn.click();
                        else el.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', code: 'Enter', keyCode: 13, bubbles: true }));
                      }, 150);
                      return 'SENT';
                    })()
                    """.formatted(escapedText, escapedText, escapedText);

            String injectRes = evalCdp(wsUrl, injectJs);
            if ("NO_INPUT".equals(injectRes)) {
                long ms = (System.nanoTime() - startNs) / 1_000_000L;
                return Reply.failure("DOM_MISSING", "Поле ввода не найдено на странице вкладки", ms);
            }

            // Ожидание стабилизации последнего ответа в DOM (до 90 секунд)
            String readJs = """
                    (() => {
                      const nodes = document.querySelectorAll('message-content, [data-message-author-role="assistant"], .ds-markdown, .prose');
                      if (!nodes.length) return '';
                      return (nodes[nodes.length - 1].innerText || '').trim();
                    })()
                    """;

            String prevText = "";
            int stableTicks = 0;
            for (int i = 0; i < 90; i++) {
                Thread.sleep(1000);
                String current = evalCdp(wsUrl, readJs);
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
                    ? Reply.failure("TIMEOUT", "Таймаут ожидания ответа от вкладки браузера", ms)
                    : Reply.success(prevText, ms);
        } catch (Exception e) {
            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return Reply.failure("CDP_ERROR", e.getMessage(), ms);
        }
    }

    @SuppressWarnings("unchecked")
    private String findTargetWsUrl(Map<String, Object> cfg) {
        String endpoint = cfg.get("endpoint") != null ? cfg.get("endpoint").toString() : "";
        String targetTitle = cfg.get("model") != null ? cfg.get("model").toString() : "";
        String targetUrl = cfg.get("targetUrlPattern") != null ? cfg.get("targetUrlPattern").toString() : "";

        Map<String, Object> disc = TabFinder.discover(endpoint, mapper);
        List<Map<String, Object>> tabs = (List<Map<String, Object>>) disc.get("tabs");
        if (tabs == null || tabs.isEmpty()) return null;

        for (Map<String, Object> t : tabs) {
            String url = String.valueOf(t.get("url"));
            String title = String.valueOf(t.get("title"));
            if (!targetUrl.isBlank() && url.contains(targetUrl)) return String.valueOf(t.get("wsUrl"));
            if (!targetTitle.isBlank() && title.contains(targetTitle)) return String.valueOf(t.get("wsUrl"));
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
