package org.maven.network.agents.bridges.browser;

import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Обнаружение установленных/запущенных браузеров, запуск в режиме CDP и фильтрация вкладок по драйверам
 */
public final class TabFinder {
    private static final List<Integer> DEFAULT_CDP_PORTS = List.of(9222, 9223, 9224, 9225);
    private static final Pattern DEBUG_PORT_PATTERN = Pattern.compile("--remote-debugging-port=(\\d+)");
    private static final Duration CDP_PROBE_TIMEOUT = Duration.ofSeconds(2);
    private static final HttpClient CDP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(350)).build();

    private record BrowserDef(String id, String name, String exe, List<String> paths) {}
    private record PortProbeResult(int port, String endpoint, String browser, int totalPages, List<Map<String, Object>> matchedTabs) {}

    private static final List<BrowserDef> KNOWN_BROWSERS = List.of(
            new BrowserDef("firefox", "Mozilla Firefox", "firefox.exe", List.of(
                    "C:\\Program Files\\Mozilla Firefox\\firefox.exe",
                    "C:\\Program Files (x86)\\Mozilla Firefox\\firefox.exe")),
            new BrowserDef("edge", "Microsoft Edge", "msedge.exe", List.of(
                    "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
                    "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe")),
            new BrowserDef("chrome", "Google Chrome", "chrome.exe", List.of(
                    "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                    "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe")),
            new BrowserDef("yandex", "Yandex Browser", "browser.exe", List.of(
                    System.getenv("LOCALAPPDATA") + "\\Yandex\\YandexBrowser\\Application\\browser.exe")),
            new BrowserDef("brave", "Brave Browser", "brave.exe", List.of(
                    "C:\\Program Files\\BraveSoftware\\Brave-Browser\\Application\\brave.exe")),
            new BrowserDef("opera", "Opera", "opera.exe", List.of(
                    System.getenv("LOCALAPPDATA") + "\\Programs\\Opera\\opera.exe"))
    );

    private TabFinder() {}

    public static Map<String, Object> discover(String customEndpoint, Path modsRootDir, ObjectMapper mapper) {
        Set<Integer> portsToScan = new LinkedHashSet<>(DEFAULT_CDP_PORTS);
        if (customEndpoint != null && !customEndpoint.isBlank()) {
            try {
                int port = URI.create(customEndpoint.trim()).getPort();
                if (port > 0) portsToScan.add(port);
            } catch (Exception ignored) {}
        }

        List<DriverRegistry.DriverSpec> drivers = DriverRegistry.loadAll(modsRootDir, mapper);
        Map<String, Map<String, Object>> browsers = collectInstalledAndRunning(portsToScan);
        List<Map<String, Object>> activeEndpoints = new ArrayList<>();
        List<Map<String, Object>> matchedTabs = new ArrayList<>();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = portsToScan.stream()
                    .map(p -> CompletableFuture.supplyAsync(() -> probeSinglePort(p, drivers, mapper), executor))
                    .toList();

            for (var f : futures) {
                PortProbeResult res = f.join();
                if (res != null) {
                    activeEndpoints.add(Map.of(
                            "endpoint", res.endpoint(),
                            "port", res.port(),
                            "browser", res.browser(),
                            "totalTabs", res.totalPages()
                    ));
                    markBrowserReady(browsers, res.browser(), res.port(), res.totalPages());
                    matchedTabs.addAll(res.matchedTabs());
                }
            }
        }

        return Map.of(
                "cdpAvailable", !activeEndpoints.isEmpty(),
                "browsers", new ArrayList<>(browsers.values()),
                "endpoints", activeEndpoints,
                "tabs", matchedTabs
        );
    }

    public static boolean launchBrowser(String browserId, int port, Path profileDir) {
        BrowserDef def = KNOWN_BROWSERS.stream()
                .filter(b -> b.id().equalsIgnoreCase(browserId) || b.exe().equalsIgnoreCase(browserId))
                .findFirst().orElse(null);
        if (def == null) return false;

        String exePath = findExecutable(def);
        if (exePath == null) return false;

        try {
            Files.createDirectories(profileDir);
            List<String> cmd = new ArrayList<>();
            cmd.add(exePath);
            cmd.add("--remote-debugging-port=" + port);
            if (!"firefox".equals(def.id())) {
                cmd.add("--user-data-dir=" + profileDir.toAbsolutePath());
                cmd.add("--remote-allow-origins=*");
                cmd.add("--no-first-run");
            }
            new ProcessBuilder(cmd).start();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String findExecutable(BrowserDef def) {
        for (String p : def.paths()) {
            if (p != null && Files.exists(Path.of(p))) return p;
        }
        return ProcessHandle.allProcesses()
                .map(ph -> ph.info().command().orElse(""))
                .filter(c -> c.toLowerCase().endsWith(def.exe()))
                .findFirst().orElse(null);
    }

    private static Map<String, Map<String, Object>> collectInstalledAndRunning(Set<Integer> portsToScan) {
        Map<String, Map<String, Object>> map = new LinkedHashMap<>();
        for (BrowserDef def : KNOWN_BROWSERS) {
            if (findExecutable(def) != null) {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("id", def.id());
                entry.put("name", def.name());
                entry.put("cdpPort", null);
                entry.put("cdpReady", false);
                entry.put("totalTabs", 0);
                map.put(def.id(), entry);
            }
        }

        ProcessHandle.allProcesses().forEach(ph -> {
            String cmd = ph.info().command().orElse("");
            if (cmd.isBlank()) return;
            String exe = Path.of(cmd).getFileName().toString().toLowerCase();
            BrowserDef def = KNOWN_BROWSERS.stream().filter(b -> b.exe().equals(exe)).findFirst().orElse(null);
            if (def == null) return;

            Integer port = extractDebugPort(ph.info());
            if (port != null) portsToScan.add(port);

            map.compute(def.id(), (k, existing) -> {
                Map<String, Object> entry = existing != null ? existing : new LinkedHashMap<>();
                entry.put("id", def.id());
                entry.put("name", def.name());
                entry.putIfAbsent("cdpPort", port);
                entry.putIfAbsent("cdpReady", false);
                entry.putIfAbsent("totalTabs", 0);
                if (port != null) entry.put("cdpPort", port);
                return entry;
            });
        });
        return map;
    }

    private static PortProbeResult probeSinglePort(int port, List<DriverRegistry.DriverSpec> drivers, ObjectMapper mapper) {
        String baseUrl = "http://127.0.0.1:" + port;
        try {
            HttpResponse<String> verResp = CDP_CLIENT.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/json/version")).timeout(CDP_PROBE_TIMEOUT).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (verResp.statusCode() != 200) return null;

            String version = mapper.readTree(verResp.body()).path("Browser").asString("Chromium");
            int totalPages = 0;
            List<Map<String, Object>> matchedTabs = new ArrayList<>();

            HttpResponse<String> listResp = CDP_CLIENT.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/json/list")).timeout(CDP_PROBE_TIMEOUT).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            if (listResp.statusCode() == 200) {
                JsonNode arr = mapper.readTree(listResp.body());
                if (arr.isArray()) {
                    for (JsonNode t : arr) {
                        String id = t.path("id").asString("");
                        String url = t.path("url").asString("");
                        String wsUrl = t.path("webSocketDebuggerUrl").asString("");
                        if (!"page".equals(t.path("type").asString("")) || id.isBlank()) continue;
                        if (url.startsWith("chrome://") || url.startsWith("edge://") || url.startsWith("about:")) continue;

                        totalPages++;
                        DriverRegistry.DriverSpec matchedDriver = drivers.stream()
                                .filter(d -> d.matchesUrl(url))
                                .findFirst().orElse(null);
                        if (matchedDriver == null) continue;

                        if (wsUrl.isBlank()) {
                            wsUrl = "ws://127.0.0.1:" + port + "/devtools/page/" + id;
                        }
                        String title = t.path("title").asString("");
                        matchedTabs.add(Map.of(
                                "id", id,
                                "endpoint", baseUrl,
                                "title", title.isBlank() ? url : title,
                                "url", url,
                                "wsUrl", wsUrl,
                                "driverId", matchedDriver.id(),
                                "driverTag", matchedDriver.tag()
                        ));
                    }
                }
            }
            return new PortProbeResult(port, baseUrl, version, totalPages, matchedTabs);
        } catch (Exception e) {
            WriterConsole.printLog("[CDP] Ошибка опроса порта " + port + ": " + e.getMessage());
            return null;
        }
    }

    private static Integer extractDebugPort(ProcessHandle.Info info) {
        String full = info.commandLine().orElse(info.arguments().map(a -> String.join(" ", a)).orElse(""));
        Matcher m = DEBUG_PORT_PATTERN.matcher(full);
        return m.find() ? Integer.parseInt(m.group(1)) : null;
    }

    private static void markBrowserReady(Map<String, Map<String, Object>> browsers, String version, int port, int totalPages) {
        String lower = version.toLowerCase();
        String id = lower.contains("firefox") ? "firefox"
                : lower.contains("edg") ? "edge"
                  : lower.contains("yabrowser") ? "yandex"
                    : lower.contains("brave") ? "brave"
                      : lower.contains("opr") ? "opera" : "chrome";
        Map<String, Object> entry = browsers.get(id);
        if (entry != null) {
            entry.put("cdpReady", true);
            entry.put("cdpPort", port);
            entry.put("totalTabs", totalPages);
        }
    }
}