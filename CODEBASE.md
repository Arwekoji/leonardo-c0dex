# Full Project Codebase: leonardo-c0dex

## Directory Tree
```text
NOTES.md
pom.xml
configs/agents.json
configs/client_settings.json
configs/config.json
configs/ipmirrors.json
configs/trusted_tokens.json
src/main/java/org/maven/Initializer.java
src/main/java/org/maven/Main.java
src/main/java/org/maven/package-info.java
src/main/java/org/maven/config/AgentsService.java
src/main/java/org/maven/config/ConfigManager.java
src/main/java/org/maven/config/Settings.java
src/main/java/org/maven/config/section/Logic.java
src/main/java/org/maven/config/section/Network.java
src/main/java/org/maven/config/section/Storage.java
src/main/java/org/maven/config/section/Ui.java
src/main/java/org/maven/core/state/World.java
src/main/java/org/maven/network/Metrics.java
src/main/java/org/maven/network/package-info.java
src/main/java/org/maven/network/agents/bridges/Bridge.java
src/main/java/org/maven/network/agents/bridges/api/BridgeHttpApi.java
src/main/java/org/maven/network/agents/bridges/browser/BridgeBrowserTab.java
src/main/java/org/maven/network/agents/bridges/browser/TabFinder.java
src/main/java/org/maven/network/agents/bridges/local/BridgeLocalNet.java
src/main/java/org/maven/network/agents/flow/AgentRouter.java
src/main/java/org/maven/network/agents/flow/ChatCounter.java
src/main/java/org/maven/network/agents/flow/CooldownTimer.java
src/main/java/org/maven/network/agents/flow/TurnCoordinator.java
src/main/java/org/maven/network/agents/flow/TurnPipeline.java
src/main/java/org/maven/network/agents/format/Prompt.java
src/main/java/org/maven/network/agents/format/Reply.java
src/main/java/org/maven/network/agents/format/Tab.java
src/main/java/org/maven/network/client/access/ConnectionGuard.java
src/main/java/org/maven/network/client/access/HostGuard.java
src/main/java/org/maven/network/client/access/KeyGenerator.java
src/main/java/org/maven/network/client/access/PacketCipher.java
src/main/java/org/maven/network/client/format/Packet.java
src/main/java/org/maven/network/client/format/Session.java
src/main/java/org/maven/network/client/gateway/WebGateway.java
src/main/java/org/maven/network/client/gateway/api/BridgeAgentsUi.java
src/main/java/org/maven/network/client/gateway/api/NetworkRoutes.java
src/main/java/org/maven/network/client/gateway/api/StyleRoutes.java
src/main/java/org/maven/network/client/gateway/socket/SessionRegistry.java
src/main/java/org/maven/network/client/gateway/socket/SocketGateway.java
src/main/java/org/maven/render/TrayManager.java
src/main/java/org/maven/render/Window.java
src/main/java/org/maven/util/design/writer/Logger.java
src/main/java/org/maven/util/design/writer/TextTemplates.java
src/main/java/org/maven/util/design/writer/WriterConsole.java
src/main/java/org/maven/util/design/writer/WriterFile.java
src/main/java/org/maven/util/service/reader/ReaderFile.java
src/main/resources/FOLDER_DESCRIPTION.MD
src/test/java/org/maven/network/model/ClientSessionTest.java
src/test/java/org/maven/network/model/PacketTest.java
src/test/java/org/maven/network/service/ConnectionGuardTest.java
src/test/java/utils/calculations/RunTimer.java
src/test/java/utils/design/TextTemplatesAdvanced.java
src/test/java/utils/design/WriterConsoleAdvanced.java
src/test/java/utils/design/markdown/AnsiCodex.java
src/test/java/utils/design/markdown/AnsiRule.java
src/test/java/utils/design/markdown/Markdown.java
src/test/java/utils/standalone/ProjectTree.java
```

---
## File: `NOTES.md`
```md
**Стек:**

Язык и платформа - 25 java

Сборщик - Maven

Серверный слой/сеть - Javalin (HTTP + WebSocket) + Jackson (JSON)

Десктопная оболочка - Avaje WebView (Обертка над системным Edge WebView2)

Фронтенд/UI - HTML5/CSS3/Vanilla JS (PWA на Android)

Интеграция с браузером и сеть - Crhome/Edge Extension (Manifest V3) + Tailscale (VPN-туннель для android)
```

---
## File: `pom.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>Leonardo_C0dex</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>25</maven.compiler.source>
        <maven.compiler.target>25</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Source: https://mvnrepository.com/artifact/io.javalin/javalin -->
        <!-- Серверный слой и сеть: HTTP + WebSocket -->
        <dependency>
            <groupId>io.javalin</groupId>
            <artifactId>javalin</artifactId>
            <version>7.2.4</version>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/io.avaje.webview/avaje-webview -->
        <!-- Десктопная оболочка: Avaje WebView (Обертка над системным Edge WebView2) -->
        <dependency>
            <groupId>io.avaje.webview</groupId>
            <artifactId>avaje-webview</artifactId>
            <version>0.31</version>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/tools.jackson.core/jackson-databind -->
        <!-- Сервер: Работа с JSON -->
        <dependency>
            <groupId>tools.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>3.3.0</version>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/org.slf4j/slf4j-simple -->
        <!-- Зависимость для Javalin -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-simple</artifactId>
            <version>2.0.20</version>
        </dependency>

        <!-- JUnit тесты 5 версии -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.11.3</version>
            <scope>test</scope> <!-- Важная приписка, чтобы финальная сборка не включала тесты-->
        </dependency>

        <!-- Библиотека для эмуляции сетевых подключений -->
        <!-- Source: https://mvnrepository.com/artifact/org.mockito/mockito-core -->
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>5.24.0</version>
            <scope>test</scope>
        </dependency>

        <dependency>
            <groupId>net.java.dev.jna</groupId>
            <artifactId>jna-platform</artifactId>
            <version>5.14.0</version>
        </dependency>
    </dependencies>
</project>
```

---
## File: `configs/agents.json`
```json
{
  "narrator" : {
    "allowParallel" : false,
    "primary" : {
      "enabled" : true,
      "name" : "123",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "BROWSER_TAB",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "http://127.0.0.1:9222",
      "model" : "123 - Поиск в Google",
      "targetUrlPattern" : "https://www.google.com/search?q=123&oq=123&gs_lcrp=EgZjaHJvbWUyBggAEEUYOTISCAEQABhDGIMBGLEDGIAEGIoFMhIIAhAAGEMYgwEYsQMYgAQYigUyCggDEAAYgAQYtAcyEggEEAAYQxiDARixAxiABBiKBTISCAUQLhhDGIMBGLEDGIAEGIoFMhIIBhAAGEMYgwEYsQMYgAQYigUyBggHEEUYPNIBBzc1MWowajeoAgiwAgE&sourceid=chrome&source=chrome.ob&ie=UTF-8",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 28,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true,
      "browserId" : "chrome"
    },
    "fallback" : {
      "enabled" : false,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "HIDDEN_TAB",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  },
  "mechanic" : {
    "allowParallel" : true,
    "primary" : {
      "enabled" : true,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "BROWSER_TAB",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true,
      "browserId" : "firefox"
    },
    "fallback" : {
      "enabled" : false,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "HIDDEN_TAB",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  },
  "director" : {
    "allowParallel" : true,
    "primary" : {
      "enabled" : true,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "API",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    },
    "fallback" : {
      "enabled" : false,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "LOCAL_APP",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  },
  "critic" : {
    "allowParallel" : true,
    "primary" : {
      "enabled" : true,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "LOCAL_APP",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    },
    "fallback" : {
      "enabled" : false,
      "name" : "",
      "accentColor" : "",
      "customAvatar" : "",
      "protocol" : "HIDDEN_TAB",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "",
      "model" : "",
      "targetUrlPattern" : "",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  }
}
```

---
## File: `configs/client_settings.json`
```json
{
  "token": "af7ed906-8569-4876-b318-f9c3b203d20e",
  "serverIp": "127.0.0.1",
  "serverPort": "8080",
  "encryption": true,
  "devMode": false
}
```

---
## File: `configs/config.json`
```json
{
  "ui" : {
    "window" : {
      "title" : "Leonardo Codex",
      "width" : 800,
      "height" : 600,
      "enableDevMode" : true
    },
    "defaultTheme" : "tl3-medieval",
    "maxChatDomMessages" : 60
  },
  "logic" : { },
  "network" : {
    "serverPort" : 8080,
    "maxTrustedDevices" : 256,
    "maxMessagesPerSecond" : 20,
    "maxTimeoutMinutes" : 60,
    "encryptionEnabled" : true
  },
  "storage" : {
    "dirDataDef" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/data/",
    "dirDataMod" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/mods/",
    "dirLogSystem" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/logs/system.log",
    "dirLogError" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/logs/errors.log",
    "dirIpMirrors" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/configs/ipmirrors.json",
    "dirClientSettings" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/configs/client_settings.json",
    "dirAgents" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/configs/agents.json"
  }
}
```

---
## File: `configs/ipmirrors.json`
```json
[
  "https://bitrix24.ru",
  "https://ifconfig.me",
  "https://ident.me",
  "https://ipify.org"
]
```

---
## File: `configs/trusted_tokens.json`
```json
[
  "af7ed906-8569-4876-b318-f9c3b203d20e",
  "03d7b489-d14c-4283-b772-43eb0a178a16",
  "3873ca26-11f8-4b76-9646-ce0e2b7a7520",
  "d6af9802-f7ec-40f1-b286-255af144826c",
  "c6b0b73c-de58-49c7-8274-24126a7b8725",
  "c64b0473-c6f4-4c48-9004-b243d1406bea",
  "a83ba2de-e6b8-4496-b8cc-ce5889103c61",
  "1f78b729-a0e7-4aba-abf8-300ab505cb06",
  "d6829a7b-56e0-4d18-997d-6493bc81a55b"
]
```

---
## File: `src/main/java/org/maven/Initializer.java`
```java
package org.maven;

import org.maven.config.ConfigManager;
import org.maven.core.state.World;
import org.maven.network.Metrics;
import org.maven.network.agents.flow.TurnCoordinator;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.KeyGenerator;
import org.maven.network.client.gateway.WebGateway;
import org.maven.network.client.gateway.socket.SocketGateway;
import org.maven.render.Window;
import org.maven.util.design.writer.Logger;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Односторонний скрипт жизненного цикла программы
 */
public class Initializer {
    private static final Path DEFAULT_PATH_CONFIG = Path.of("configs/config.json");

    /**
     * Запускает жизненный цикл программы
     * @param args Аргументы точки входа
     */
    public void start(String[] args) {
        ObjectMapper mapper  = new ObjectMapper();
        ConfigManager config = new ConfigManager(DEFAULT_PATH_CONFIG, mapper);

        try {
            World worldState = new World();
            ConnectionGuard guard = new ConnectionGuard(config.getSettings().network());
            KeyGenerator.load(guard, config.getSettings(), mapper);

            // Если это первый запуск и токенов ещё нет — создаём и сохраняем на диск первый ключ
            Path clientCfgPath = config.getSettings().storage().dirClientSettings();
            String hostToken;
            if (guard.getTrustedTokensSnapshot().isEmpty()) {
                hostToken = KeyGenerator.issueToken(guard, config.getSettings(), mapper);
                WriterConsole.printLog("Создан первичный ключ доступа: " + hostToken);
            } else {
                hostToken = guard.getTrustedTokensSnapshot().iterator().next();
                WriterConsole.printLog("Загружено доверенных ключей: " + guard.getTrustedTokensSnapshot().size());
            }

            if (hostToken != null && Files.notExists(clientCfgPath)) {
                Files.createDirectories(clientCfgPath.getParent());
                String initClientJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(Map.of(
                        "token", hostToken,
                        "serverIp", "127.0.0.1",
                        "serverPort", String.valueOf(config.getSettings().network().serverPort()),
                        "encryption", config.getSettings().network().encryptionEnabled(),
                        "devMode", config.getSettings().ui().window().enableDevMode()
                ));
                Files.writeString(clientCfgPath, initClientJson);
            }

            SocketGateway socketGateway = new SocketGateway(config.getSettings().network(), mapper, guard, worldState);
            TurnCoordinator turnCoordinator = new TurnCoordinator(config, socketGateway, worldState, mapper);
            socketGateway.setPacketListener(turnCoordinator::handlePacket);


            WebGateway gateway = new WebGateway();
            gateway.start(config, guard, socketGateway, mapper);
            Runtime.getRuntime().addShutdownHook(new Thread(gateway::stop));

            Window window = new Window();
            window.open(config.getSettings()); // Waiting process

            // Когда окно закрывается, останавливаем сервер и печатаем итог телеметрии сессии
            turnCoordinator.shutdown();
            gateway.stop();
            var m = Metrics.snapshot();
            WriterConsole.printLog(String.format(
                    "Итог сессии: WS (вх: %s / исх: %s), Блок: %s, Спам: %s, Битых: %s | HTTP ср: %s мс",
                    m.get("wsIn"), m.get("wsOut"), m.get("blocked"), m.get("rateLimited"), m.get("badPackets"), m.get("httpAvgMs")
            ));
        } catch (Throwable error) {
            Logger.error(config.getSettings(), error);
        }
        System.exit(0); // Защита от зомби процесса
    }
}

```

---
## File: `src/main/java/org/maven/Main.java`
```java
package org.maven;

import org.maven.util.design.writer.TextTemplates;
import org.maven.util.design.writer.WriterFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.maven.util.design.writer.WriterConsole.printError;

/**
 * Entry point
 */
public class Main {
    /**
     * Starts server and server's UI with try-catch universal defense
     * @param args Arguments of entry point
     */
    public static void main(String[] args) {
        try {
            new Initializer().start(args);
        } catch (Throwable error) {
            printError(error);
            try { // try to save log file
                WriterFile.appendText(Path.of("crash_report.log"), TextTemplates.getAlertMessage("ERR", error, "MAIN ERROR"));
            } catch (IOException e) {
                printError(e);
            }
            System.exit(1); // Close process with error #1 (Zombie defense)
        }
    }
}

/*

[ 1. UI / Клиент (data/client) ]  ──(WebSocket / HTTP JSON)──┐
                                                             ▼
[ 2. Сеть и Оболочка (network + render) ]  ──(передаёт Packet)──► [ 3. Игровой движок (engine) ]
                                                                     │          ▲
                                                       (даёт задачи) │          │ (возвращает JSON/текст)
                                                                     ▼          │
                                                               [ 4. Мозги ИИ (agents) ]
                                                                     │
                                            ┌────────────────────────┴────────────────────────┐
                                            ▼                                                 ▼
                           [ 5. Ядро данных (state + config + util) ] ◄─────────────── (читает/пишет мир)


 */
```

---
## File: `src/main/java/org/maven/package-info.java`
```java
/**
 *                PROJECT MAP
 * <b>LEONARDO CODEX — Root Architecture Map</b>
 *
 * <pre>
 *                     [ Main / Initializer ]  (Assembly &amp; Lifecycle)
 *                               │
 *          ┌────────────────────┼────────────────────┐
 *          ▼                    ▼                    ▼
 *     [ render ]          [ network ]            [ core ]
 *   (Window &amp; Tray)    (client + agents)     (World &amp; Engine)
 *          │                    │                    │
 *          └────────────────────┼────────────────────┘
 *                               ▼
 *                     [ config ] ──► [ util ]
 *                    (JSON &amp; IO)   (Base Tools)
 * </pre>
 *
 * <h3>Module Boundaries &amp; Dependency Rules</h3>
 * <ul>
 *   <li><b>{@code util}</b> — Independent helpers (logging, file IO, formatting). Knows nothing about other project packages.</li>
 *   <li><b>{@code config}</b> — Settings and JSON storage ({@code configs/*.json}). Depends only on {@code util}.</li>
 *   <li><b>{@code core}</b> — GURPS game state ({@code World}), character sheets, and turn engine. Depends only on {@code config} and {@code util}.</li>
 *   <li><b>{@code network}</b> — External communications split into two sub-domains:
 *     <ul>
 *       <li>{@code network.client} — Player/UI transport (Javalin HTTP, WebSocket, encryption, tokens).</li>
 *       <li>{@code network.agents} — AI providers (HTTP LLM APIs, browser CDP bridge, cooldown queues).</li>
 *     </ul>
 *     Depends on {@code core}, {@code config}, and {@code util}. Never touches {@code render}.
 *   </li>
 *   <li><b>{@code render}</b> — Native desktop host window (WebView2) and system tray. Depends only on {@code config} and {@code util}.</li>
 * </ul>
 */
package org.maven;

```

---
## File: `src/main/java/org/maven/config/AgentsService.java`
```java
package org.maven.config;

import org.maven.config.section.Storage;
import org.maven.util.design.writer.WriterFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Управляет чтением, кэшированием и сохранением конфигурации ИИ-агентов (configs/agents.json)
 */
public final class AgentsService {
    private static final List<String> ROLES = List.of("narrator", "mechanic", "director", "critic");
    private static volatile Map<String, Object> cachedConfig = null;

    private AgentsService() {
    }

    public static String loadRawJson(ObjectMapper mapper) throws IOException {
        return loadRawJson(Storage.defaults().dirAgents(), mapper);
    }

    public static synchronized String loadRawJson(Path targetPath, ObjectMapper mapper) throws IOException {
        if (Files.notExists(targetPath)) {
            Map<String, Object> defaults = buildDefaults();
            WriterFile.saveJson(targetPath, defaults, mapper);
            cachedConfig = defaults;
        }
        String raw = Files.readString(targetPath);
        if (cachedConfig == null) {
            cachedConfig = mapper.readValue(raw, Map.class);
        }
        return raw;
    }

    public static void saveRawJson(String rawBody, ObjectMapper mapper) throws IOException {
        saveRawJson(Storage.defaults().dirAgents(), rawBody, mapper);
    }

    @SuppressWarnings("unchecked")
    public static synchronized void saveRawJson(Path targetPath, String rawBody, ObjectMapper mapper) throws IOException {
        Map<String, Object> parsed = mapper.readValue(rawBody, Map.class);
        WriterFile.saveJson(targetPath, parsed, mapper);
        cachedConfig = parsed;
    }

    public static synchronized Map<String, Object> getConfigSnapshot(Path targetPath, ObjectMapper mapper) throws IOException {
        if (cachedConfig == null) {
            loadRawJson(targetPath, mapper);
        }
        return cachedConfig;
    }

    private static Map<String, Object> buildDefaults() {
        Map<String, Object> root = new LinkedHashMap<>();
        for (String role : ROLES) {
            Map<String, Object> roleBlock = new LinkedHashMap<>();
            roleBlock.put("allowParallel", !"narrator".equals(role));
            roleBlock.put("primary", defaultChannel(true));
            roleBlock.put("fallback", defaultChannel(false));
            root.put(role, roleBlock);
        }
        return root;
    }

    private static Map<String, Object> defaultChannel(boolean enabled) {
        Map<String, Object> ch = new LinkedHashMap<>();
        ch.put("enabled", enabled);
        ch.put("name", "");
        ch.put("accentColor", "");
        ch.put("customAvatar", "");
        ch.put("protocol", "API");
        ch.put("endpoint", "https://openrouter.ai");
        ch.put("model", "");
        ch.put("targetUrlPattern", "");
        ch.put("apiKey", "");
        ch.put("cooldownSec", 5);
        ch.put("maxMessagesBeforeReset", 0);
        ch.put("systemPrompt", "");
        ch.put("injectPromptOnFirstMsg", true);
        return ch;
    }
}
```

---
## File: `src/main/java/org/maven/config/ConfigManager.java`
```java
package org.maven.config;

import org.maven.util.design.writer.Logger;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Управление настройками системы
 */
public class ConfigManager {
    private final ObjectMapper mapper;
    private Settings settings;
    private final Path configPath; // Есть соблазн брать напрямую из Initializer, но еще должны быть тесты

    /**
     * Конструктор, загружает настройки из файла или подгружает их на диск при отсутствии и берет дефолтные
     * @param configPath
     * @param mapper
     */
    public ConfigManager(Path configPath, ObjectMapper mapper) {
        // TODO: На будущее: Добавить проверку для слишком малых экранов, чтобы прога не запускалась на чем то меньшем, чем 800х600 или смартфонах
        this.mapper = mapper;
        this.configPath = configPath;
        loadSettingsFile();
    }

    /**
     * Геттер для взятия записи настроек
     * @return Запись настроек
     */
    public Settings getSettings() {
        return settings;
    }

    /**
     * Создание актуальных настроек системы. Иммутабельные, старые соберет сборщик мусора. Можно делать в любой момент жизненного цикла
     * @param settings Новые настройки извне
     */
    public void setSettings(Settings settings) {
        this.settings = settings;
    }

    // Создается новый settings. Лучше только при запуске игры

    /**
     * Загружает настройки из файла или подгружает их на диск при отсутствии и берет дефолтные
     */
    public void loadSettingsFile() {
        try {
            if(configPath == null || Files.notExists(configPath)) {
                setSettings(Settings.defaults());
                saveSettingsFile();
            } else
                setSettings(mapper.readValue(configPath.toFile(), Settings.class));
        } catch (Exception error) {
            WriterConsole.printError(error);
            setSettings(Settings.defaults());
        }
    }

    /**
     * Сохранение актуальных настроек в дефолтную папку
     */
    public void saveSettingsFile() {
        // Содержимое settings отправляется в файл. Лучше пореже
        try {
            if(configPath == null)
                return;

            if(configPath.getParent() != null)
                Files.createDirectories(configPath.getParent()); // Создаем папку в нужном месте, если нет файла, но есть путь

            mapper.writerWithDefaultPrettyPrinter().writeValue(configPath.toFile(), getSettings());
        } catch (Exception error) {
            WriterConsole.printError(error);
        }
    }
}
```

---
## File: `src/main/java/org/maven/config/Settings.java`
```java
package org.maven.config;

import java.nio.file.Path;
import org.maven.config.section.*;

/**
 * Универсальная запись с настройками приложения
 */
public record Settings(
        Ui ui, Logic logic, Network network, Storage storage
) {
    public Settings {
        if(ui == null)       ui      = Ui.defaults();
        if(logic == null)    logic   = Logic.defaults();
        if(network == null)  network = Network.defaults();
        if(storage == null)  storage = Storage.defaults();
    }

    /**
     * Фабричный конструктор с дефолтными настройками
     *
     * @return Настройки по умолчанию
     */
    public static Settings defaults() {
        return new Settings(
                Ui.defaults(),
                Logic.defaults(),
                Network.defaults(),
                Storage.defaults()
        );
    }
}

```

---
## File: `src/main/java/org/maven/config/section/Logic.java`
```java
package org.maven.config.section;

/**
 * Запись настроек логики, в т.ч. агентов
 */
public record Logic() {
    // ======================== DEFAULT CONSTANTS ========================
    // ===================================================================

    /**
     * Компактный защитный конструктор
     */
    public Logic {
    }

    /**
     * Фабричный конструктор настроек по умолчанию
     * @return Настройки по умолчанию
     */
    public static Logic defaults() {
        return new Logic();
    }
}
```

---
## File: `src/main/java/org/maven/config/section/Network.java`
```java
package org.maven.config.section;

/**
 * Запись настроек параметров сети
 * @param serverPort
 * @param maxTrustedDevices Количество допустимых сохраненных соединений
 * @param maxMessagesPerSecond Максимум запросов в секунду от одного клиента
 */
public record Network(int serverPort, int maxTrustedDevices, int maxMessagesPerSecond, int maxTimeoutMinutes, boolean encryptionEnabled) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final int DEFAULT_PORT = 8080;
    public static final int DEFAULT_MAX_TRUSTED_DEVICES = 256;
    public static final int DEFAULT_MAX_MESSAGES_PER_SECOND = 20;
    public static final int DEFAULT_MAX_TIMEOUT_MINUTES = 60;
    public static final boolean DEFAULT_ENCRYPTION_ENABLED = true;
    // ===================================================================
    public static final int WS_POLICY_VIOLATION = 1008; // Стандартный код WebSocket, означающий нарушение политики доступа
    public static final int MAX_RAW_MESSAGE_LENGTH = 256 * 1024; // Максимальный размер сообщений (256 кб)
    public static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    public static final int GCM_IV_LENGTH = 12;      // 96 бит — стандарт для GCM
    public static final int GCM_TAG_LENGTH_BITS = 128; // 16 байт защиты от подмены данных

    /**
     * Компактный защитный конструктор
     */
    public Network {
        if (serverPort <= 0 || serverPort > 65535)                    serverPort            = DEFAULT_PORT;
        if (maxTrustedDevices <= 0 || maxTrustedDevices > 256)        maxTrustedDevices     = DEFAULT_MAX_TRUSTED_DEVICES;
        if (maxMessagesPerSecond <= 0 || maxMessagesPerSecond > 250)  maxMessagesPerSecond  = DEFAULT_MAX_MESSAGES_PER_SECOND;
        if (maxTimeoutMinutes <= 0 || maxTimeoutMinutes > 1440)       maxTimeoutMinutes     = DEFAULT_MAX_MESSAGES_PER_SECOND;
    }

    /**
     * Фабричный конструктор настроек по умолчанию
     * @return Настройки по умолчанию
     */
    public static Network defaults() {
        return new Network(
                DEFAULT_PORT,
                DEFAULT_MAX_TRUSTED_DEVICES,
                DEFAULT_MAX_MESSAGES_PER_SECOND,
                DEFAULT_MAX_TIMEOUT_MINUTES,
                DEFAULT_ENCRYPTION_ENABLED
        );
    }
}
```

---
## File: `src/main/java/org/maven/config/section/Storage.java`
```java
package org.maven.config.section;

import java.nio.file.Path;

/**
 * Запись настроек путей IO файлов
 *
 * @param dirDataDef
 * @param dirDataMod
 */
public record Storage(Path dirDataDef, Path dirDataMod, Path dirLogSystem, Path dirLogError, Path dirIpMirrors, Path dirClientSettings, Path dirAgents) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final Path DEFAULT_DATA_DEF = Path.of("data");
    public static final Path DEFAULT_DATA_MOD = Path.of("mods"); // TODO: Потом добавить систему модинга
    public static final Path DEFAULT_IP_MIRRORS_PATH = Path.of("configs/ipmirrors.json");
    public static final Path DEFAULT_CLIENT_CONFIG_DIR = Path.of("configs/client_settings.json");
    public static final Path DEFAULT_AGENTS_DIR = Path.of("configs/agents.json");
    public static final Path DEFAULT_LOG_SYSTEM_PATH = Path.of("logs/system.log");
    public static final Path DEFAULT_LOG_ERROR_PATH = Path.of("logs/errors.log");
    // ===================================================================
    public static final Path FILE_TRUSTED_TOKENS = Path.of("configs/trusted_tokens.json");
    // ========================= FRONTEND HIERARCHY ======================
    public static final Path FRONTEND_REL_CLIENT_DIR = Path.of("client");
    public static final Path FRONTEND_REL_THEMES_DIR   = Path.of("client/_shared/themes");
    public static final Path FRONTEND_FILE_APP_ICON    = DEFAULT_DATA_DEF.resolve("client/_shared/assets/app-icon.ico");
    public static final String FRONTEND_WEB_THEMES_URL = "/_shared/themes/";
    public static final String FRONTEND_DESKTOP_ENTRY_ROUTE = "/app/desktop/index.html";
    // ===================================================================


    /**
     * Компактный защитный конструктор
     */
    public Storage {
        if (dirDataDef == null) dirDataDef = DEFAULT_DATA_DEF;
        if (dirDataMod == null) dirDataMod = DEFAULT_DATA_MOD;
        if (dirIpMirrors == null) dirIpMirrors = DEFAULT_IP_MIRRORS_PATH;
        if (dirClientSettings == null) dirClientSettings = DEFAULT_CLIENT_CONFIG_DIR;
        if (dirLogSystem == null) dirLogSystem = DEFAULT_LOG_SYSTEM_PATH;
        if (dirLogError == null) dirLogError = DEFAULT_LOG_ERROR_PATH;
        if (dirAgents == null) dirAgents = DEFAULT_AGENTS_DIR;
    }

    /**
     * Фабричный конструктор настроек по умолчанию
     *
     * @return Настройки по умолчанию
     */
    public static Storage defaults() {
        return new Storage(
                DEFAULT_DATA_DEF,
                DEFAULT_DATA_MOD,
                DEFAULT_LOG_SYSTEM_PATH,
                DEFAULT_LOG_ERROR_PATH,
                DEFAULT_IP_MIRRORS_PATH,
                DEFAULT_CLIENT_CONFIG_DIR,
                DEFAULT_AGENTS_DIR);
    }
}
```

---
## File: `src/main/java/org/maven/config/section/Ui.java`
```java
package org.maven.config.section;

/**
 * Запись настроек интерфейса приложения
 *
 * @param window             Настройки локального окна на ПК-сервере
 * @param defaultTheme       Тема оформления по умолчанию (например, "tl3-medieval")
 * @param maxChatDomMessages Лимит одновременно отрисованных сообщений в ленте (защита от перегрузки DOM)
 */
public record Ui(WindowConfig window, String defaultTheme, int maxChatDomMessages) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final String DEFAULT_THEME = "tl3-medieval";
    public static final int DEFAULT_MAX_CHAT_DOM = 60;
    public static final int MIN_CHAT_DOM = 20;
    // ===================================================================

    public Ui {
        if (window == null) window = WindowConfig.defaults();
        if (defaultTheme == null || defaultTheme.isBlank()) defaultTheme = DEFAULT_THEME;
        if (maxChatDomMessages < MIN_CHAT_DOM) maxChatDomMessages = DEFAULT_MAX_CHAT_DOM;
    }

    public static Ui defaults() {
        return new Ui(WindowConfig.defaults(), DEFAULT_THEME, DEFAULT_MAX_CHAT_DOM);
    }

    /**
     * Параметры нативного окна запускаемого на ПК-сервере (Desktop)
     */
    public record WindowConfig(String title, int width, int height, boolean enableDevMode) {
        // ======================== DEFAULT CONSTANTS ========================
        public static final String DEFAULT_TITLE = "Leonardo Codex";
        public static final int DEFAULT_MIN_WIDTH = 800;
        public static final int DEFAULT_MIN_HEIGHT = 600;
        public static final boolean DEFAULT_DEV_MODE = false;
        // ===================================================================

        public WindowConfig {
            if (title == null || title.isBlank()) title = DEFAULT_TITLE;
            if (width < DEFAULT_MIN_WIDTH) width = DEFAULT_MIN_WIDTH;
            if (height < DEFAULT_MIN_HEIGHT) height = DEFAULT_MIN_HEIGHT;
        }

        public static WindowConfig defaults() {
            return new WindowConfig(DEFAULT_TITLE, DEFAULT_MIN_WIDTH, DEFAULT_MIN_HEIGHT, DEFAULT_DEV_MODE);
        }
    }
}

```

---
## File: `src/main/java/org/maven/core/state/World.java`
```java
package org.maven.core.state;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Данные о текущем мире
 */
public class World {
    private final AtomicLong turnGlobal = new AtomicLong(1L);

    public long nextTurn() {
        return turnGlobal.incrementAndGet();
    }

    public long currentTurn() {
        return turnGlobal.get();
    }
}

```

---
## File: `src/main/java/org/maven/network/Metrics.java`
```java
package org.maven.network;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Потокобезопасное табло сетевой телеметрии и статистики ИИ-агентов (без спама в консоль)
 */
public final class Metrics {
    private static final LongAdder wsIn = new LongAdder();
    private static final LongAdder wsOut = new LongAdder();
    private static final LongAdder blocked = new LongAdder();
    private static final LongAdder rateLimited = new LongAdder();
    private static final LongAdder badPackets = new LongAdder();

    private static final LongAdder httpCount = new LongAdder();
    private static final LongAdder httpTotalMs = new LongAdder();
    private static final AtomicLong httpMaxMs = new AtomicLong(0);

    private static final LongAdder aiTurns = new LongAdder();
    private static final LongAdder aiTotalMs = new LongAdder();
    private static final LongAdder aiFallbacks = new LongAdder();

    private Metrics() {
    }

    public static void incWsIn() { wsIn.increment(); }
    public static void incWsOut() { wsOut.increment(); }
    public static void incBlocked() { blocked.increment(); }
    public static void incRateLimited() { rateLimited.increment(); }
    public static void incBadPacket() { badPackets.increment(); }

    public static void recordHttp(long durationMs) {
        httpCount.increment();
        httpTotalMs.add(durationMs);
        httpMaxMs.accumulateAndGet(durationMs, Math::max);
    }

    public static void recordAiTurn(long durationMs) {
        aiTurns.increment();
        aiTotalMs.add(durationMs);
    }

    public static void incAiFallback() { aiFallbacks.increment(); }

    public static void reset() {
        wsIn.reset();
        wsOut.reset();
        blocked.reset();
        rateLimited.reset();
        badPackets.reset();
        httpCount.reset();
        httpTotalMs.reset();
        httpMaxMs.set(0);
        aiTurns.reset();
        aiTotalMs.reset();
        aiFallbacks.reset();
    }

    public static Map<String, Object> snapshot() {
        long reqs = httpCount.sum();
        long turns = aiTurns.sum();
        return Map.of(
                "wsIn", wsIn.sum(),
                "wsOut", wsOut.sum(),
                "blocked", blocked.sum(),
                "rateLimited", rateLimited.sum(),
                "badPackets", badPackets.sum(),
                "httpAvgMs", reqs > 0 ? (httpTotalMs.sum() / reqs) : 0,
                "httpMaxMs", httpMaxMs.get(),
                "aiTurns", turns,
                "aiAvgMs", turns > 0 ? (aiTotalMs.sum() / turns) : 0,
                "aiFallbacks", aiFallbacks.sum()
        );
    }
}

```

---
## File: `src/main/java/org/maven/network/package-info.java`
```java
/**
 * TODO: Добавить описание роли элемента.
 */
package org.maven.network;

/*
Алгоритм модуля коннекта сервер <-> клиенты:

  [Шаг 1: Протокол конвертов] ──▶ [Шаг 2: КПП пропусков] ──▶ [Шаг 3: Паспорт клиента]
        (Packet       )              (ConnectionGuard)                (ClientSession)
                                                                       │
  [Шаг 6: Стыковка в ядре] ◀──── [Шаг 5: Шлюз Javalin] ◀──── [Шаг 4: Диспетчер-арбитр]
   (Initializer + Window + UI)      (ServerLauncher)            (SocketHandler)
 */
```

---
## File: `src/main/java/org/maven/network/agents/bridges/Bridge.java`
```java
package org.maven.network.agents.bridges;

import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;

import java.util.Map;

/**
 * Единый интерфейс канала связи с нейросетью (API, локальная модель, внешний браузер, скрытая вкладка)
 */
public interface Bridge {

    /**
     * Отправляет запрос в нейросеть по настройкам конкретного слота (primary или fallback)
     *
     * @param channelConfig Настройки канала из agents.json
     * @param prompt        Сформированный пакет запроса
     * @return Ответ нейросети или описание ошибки для переключения на дублёра
     */
    Reply ask(Map<String, Object> channelConfig, Prompt prompt);

    /**
     * Быстрая проверка готовности канала (доступность порта, DOM-элементов или валидность настроек)
     */
    boolean isReady(Map<String, Object> channelConfig);
}

```

---
## File: `src/main/java/org/maven/network/agents/bridges/api/BridgeHttpApi.java`
```java
package org.maven.network.agents.bridges.api;

import org.maven.network.Metrics;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Мост к облачным HTTP API (OpenRouter, OpenAI, DeepSeek, Groq и др.)
 */
public class BridgeHttpApi implements Bridge {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper;

    public BridgeHttpApi(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) {
        String ep = str(cfg, "apiEndpoint", str(cfg, "endpoint", ""));
        String model = str(cfg, "apiModel", str(cfg, "model", ""));
        String key = str(cfg, "apiKey", "");
        return !ep.isBlank() && !model.isBlank() && !key.isBlank();
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        if (!isReady(cfg)) {
            return Reply.failure("CONFIG_INVALID", "Не задан endpoint, модель или API-ключ", 0);
        }

        try {
            String baseUrl = str(cfg, "apiEndpoint", str(cfg, "endpoint", "https://openrouter.ai")).replaceAll("/+$", "");
            String url = baseUrl.endsWith("/chat/completions") ? baseUrl : baseUrl + "/v1/chat/completions";
            String model = str(cfg, "apiModel", str(cfg, "model", ""));
            String apiKey = str(cfg, "apiKey", "");

            List<Map<String, String>> messages = new ArrayList<>();
            if (prompt.systemPrompt() != null && !prompt.systemPrompt().isBlank()) {
                messages.add(Map.of("role", "system", "content", prompt.systemPrompt().trim()));
            }
            if (!prompt.resetChat() && prompt.history() != null) {
                for (String h : prompt.history()) {
                    messages.add(Map.of("role", "user", "content", h));
                }
            }
            messages.add(Map.of("role", "user", "content", prompt.userMessage()));

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", num(cfg, "temperature", 0.7));
            int maxTokens = (int) num(cfg, "maxTokens", 2048);
            if (maxTokens > 0) body.put("max_tokens", maxTokens);

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));

            applyCustomHeaders(reqBuilder, str(cfg, "customHeaders", ""));

            HttpResponse<String> resp = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - startNs) / 1_000_000L;

            if (resp.statusCode() == 401 || resp.statusCode() == 403) {
                return Reply.failure("AUTH_ERROR", "Ошибка авторизации API (" + resp.statusCode() + ")", ms);
            }
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                return Reply.failure("HTTP_" + resp.statusCode(), "HTTP " + resp.statusCode() + ": " + resp.body(), ms);
            }

            JsonNode root = mapper.readTree(resp.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                return Reply.failure("EMPTY_REPLY", "Пустой ответ от модели", ms);
            }

            Metrics.recordAiTurn(ms);
            return Reply.success(content.trim(), ms);
        } catch (Exception e) {
            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return Reply.failure("NETWORK_ERROR", e.getMessage(), ms);
        }
    }

    private void applyCustomHeaders(HttpRequest.Builder builder, String jsonHeaders) {
        if (jsonHeaders.isBlank()) return;
        try {
            JsonNode node = mapper.readTree(jsonHeaders);
            if (node.isObject()) {
                node.properties().forEach(entry -> builder.header(entry.getKey(), entry.getValue().asText("")));
            }
        } catch (Exception ignored) {
        }
    }

    private static String str(Map<String, Object> map, String key, String def) {
        Object val = map.get(key);
        return val != null && !val.toString().isBlank() ? val.toString().trim() : def;
    }

    private static double num(Map<String, Object> map, String key, double def) {
        Object val = map.get(key);
        if (val instanceof Number n) return n.doubleValue();
        try {
            return val != null ? Double.parseDouble(val.toString()) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/bridges/browser/BridgeBrowserTab.java`
```java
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

```

---
## File: `src/main/java/org/maven/network/agents/bridges/browser/TabFinder.java`
```java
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
 * Обнаружение установленных/запущенных браузеров, запуск в режиме CDP и сканирование вкладок
 */
public final class TabFinder {
    private static final List<Integer> DEFAULT_CDP_PORTS = List.of(9222, 9223, 9224, 9225);
    private static final Pattern DEBUG_PORT_PATTERN = Pattern.compile("--remote-debugging-port=(\\d+)");
    private static final HttpClient CDP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(350)).build();

    private record BrowserDef(String id, String name, String exe, List<String> paths) {}
    private record PortProbeResult(int port, String endpoint, String browser, List<Map<String, Object>> tabs) {}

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

    public static Map<String, Object> discover(String customEndpoint, ObjectMapper mapper) {
        Set<Integer> portsToScan = new LinkedHashSet<>(DEFAULT_CDP_PORTS);
        if (customEndpoint != null && !customEndpoint.isBlank()) {
            try {
                int port = URI.create(customEndpoint.trim()).getPort();
                if (port > 0) portsToScan.add(port);
            } catch (Exception ignored) {}
        }

        Map<String, Map<String, Object>> browsers = collectInstalledAndRunning(portsToScan);
        List<Map<String, Object>> activeEndpoints = new ArrayList<>();
        List<Map<String, Object>> openTabs = new ArrayList<>();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = portsToScan.stream()
                    .map(p -> CompletableFuture.supplyAsync(() -> probeSinglePort(p, mapper), executor))
                    .toList();

            for (var f : futures) {
                PortProbeResult res = f.join();
                if (res != null) {
                    activeEndpoints.add(Map.of("endpoint", res.endpoint(), "port", res.port(), "browser", res.browser()));
                    markBrowserReady(browsers, res.browser(), res.port());
                    openTabs.addAll(res.tabs());
                }
            }
        }

        WriterConsole.printLog("[CDP] Найдено портов: " + activeEndpoints.size() + ", вкладок: " + openTabs.size());

        return Map.of(
                "cdpAvailable", !activeEndpoints.isEmpty(),
                "browsers", new ArrayList<>(browsers.values()),
                "endpoints", activeEndpoints,
                "tabs", openTabs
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
                if (port != null) entry.put("cdpPort", port);
                return entry;
            });
        });
        return map;
    }

    private static PortProbeResult probeSinglePort(int port, ObjectMapper mapper) {
        String baseUrl = "http://127.0.0.1:" + port;
        try {
            HttpResponse<String> verResp = CDP_CLIENT.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/json/version")).timeout(Duration.ofSeconds(2)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (verResp.statusCode() != 200) return null;

            String version = mapper.readTree(verResp.body()).path("Browser").asString("Chromium");
            List<Map<String, Object>> tabs = new ArrayList<>();

            HttpResponse<String> listResp = CDP_CLIENT.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/json/list")).timeout(Duration.ofSeconds(2)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (listResp.statusCode() != 200) {
                org.maven.util.design.writer.WriterConsole.printLog("[CDP] /json/list HTTP " + listResp.statusCode() + ": " + listResp.body());
            } else {
                JsonNode arr = mapper.readTree(listResp.body());
                if (arr.isArray()) {
                    for (JsonNode t : arr) {
                        String id = t.path("id").asString("");
                        String url = t.path("url").asString("");
                        String wsUrl = t.path("webSocketDebuggerUrl").asString("");
                        if (!"page".equals(t.path("type").asString("")) || id.isBlank()) continue;
                        if (url.startsWith("chrome://") || url.startsWith("edge://") || url.startsWith("about:")) continue;
                        if (wsUrl.isBlank()) {
                            wsUrl = "ws://127.0.0.1:" + port + "/devtools/page/" + id;
                        }
                        String title = t.path("title").asString("");
                        tabs.add(Map.of("id", id, "endpoint", baseUrl,
                                "title", title.isBlank() ? url : title, "url", url, "wsUrl", wsUrl));
                    }
                }
            }
            return new PortProbeResult(port, baseUrl, version, tabs);
        } catch (Exception e) {
            org.maven.util.design.writer.WriterConsole.printLog("[CDP] Ошибка опроса порта " + port + ": " + e);
            return null;
        }
    }

    private static Integer extractDebugPort(ProcessHandle.Info info) {
        String full = info.commandLine().orElse(info.arguments().map(a -> String.join(" ", a)).orElse(""));
        Matcher m = DEBUG_PORT_PATTERN.matcher(full);
        return m.find() ? Integer.parseInt(m.group(1)) : null;
    }

    private static void markBrowserReady(Map<String, Map<String, Object>> browsers, String version, int port) {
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
        }
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/bridges/local/BridgeLocalNet.java`
```java
package org.maven.network.agents.bridges.local;

import org.maven.network.Metrics;
import org.maven.network.agents.bridges.Bridge;
import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Мост к локальной нейросети (Ollama, LM Studio, llama.cpp) без API-ключа
 */
public class BridgeLocalNet implements Bridge {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper;

    public BridgeLocalNet(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public boolean isReady(Map<String, Object> cfg) {
        String ep = str(cfg, "localEndpoint", "http://127.0.0.1:11434");
        String model = str(cfg, "localModel", "");
        return !ep.isBlank() && !model.isBlank();
    }

    @Override
    public Reply ask(Map<String, Object> cfg, Prompt prompt) {
        long startNs = System.nanoTime();
        if (!isReady(cfg)) {
            return Reply.failure("CONFIG_INVALID", "Не указана локальная модель или адрес сервера", 0);
        }

        try {
            String baseUrl = str(cfg, "localEndpoint", "http://127.0.0.1:11434").replaceAll("/+$", "");
            String url = baseUrl.endsWith("/chat/completions") ? baseUrl : baseUrl + "/v1/chat/completions";
            String model = str(cfg, "localModel", "");

            List<Map<String, String>> messages = new ArrayList<>();
            if (prompt.systemPrompt() != null && !prompt.systemPrompt().isBlank()) {
                messages.add(Map.of("role", "system", "content", prompt.systemPrompt().trim()));
            }
            if (!prompt.resetChat() && prompt.history() != null) {
                for (String h : prompt.history()) {
                    messages.add(Map.of("role", "user", "content", h));
                }
            }
            messages.add(Map.of("role", "user", "content", prompt.userMessage()));

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("stream", false);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(120))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - startNs) / 1_000_000L;

            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                return Reply.failure("LOCAL_HTTP_" + resp.statusCode(), "Локальный сервер вернул HTTP " + resp.statusCode(), ms);
            }

            JsonNode root = mapper.readTree(resp.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                return Reply.failure("EMPTY_REPLY", "Пустой ответ от локальной модели", ms);
            }

            Metrics.recordAiTurn(ms);
            return Reply.success(content.trim(), ms);
        } catch (Exception e) {
            long ms = (System.nanoTime() - startNs) / 1_000_000L;
            return Reply.failure("LOCAL_OFFLINE", "Локальная модель недоступна: " + e.getMessage(), ms);
        }
    }

    private static String str(Map<String, Object> map, String key, String def) {
        Object val = map.get(key);
        return val != null && !val.toString().isBlank() ? val.toString().trim() : def;
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/flow/AgentRouter.java`
```java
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
        boolean injectFirst = !Boolean.FALSE.equals(cfg.get("injectPromptOnFirstMsg"));

        cooldownTimer.awaitReady(slotKey, cooldownSec);
        boolean shouldReset = chatCounter.shouldResetAndIncrement(slotKey, maxReset);

        Prompt prompt = new Prompt(roleId, sysPrompt, userMessage, history, shouldReset, injectFirst);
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

```

---
## File: `src/main/java/org/maven/network/agents/flow/ChatCounter.java`
```java
package org.maven.network.agents.flow;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Счётчик сообщений в текущей ветке диалога для авто-сброса контекста
 */
public class ChatCounter {
    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    /**
     * Проверяет, нужно ли начать новый чистый чат перед отправкой следующего сообщения,
     * и увеличивает счётчик.
     *
     * @param slotKey  Уникальный ключ канала (например, "narrator:primary")
     * @param maxLimit Порог сообщений до сброса (0 = не сбрасывать никогда)
     * @return true, если нужно сбросить чат и заново передать системный промпт
     */
    public boolean shouldResetAndIncrement(String slotKey, int maxLimit) {
        AtomicInteger count = counters.computeIfAbsent(slotKey, k -> new AtomicInteger(0));
        int current = count.get();

        if (current == 0) {
            count.incrementAndGet();
            return true; // Самое первое сообщение в сессии — всегда инициализируем промпт
        }

        if (maxLimit > 0 && current >= maxLimit) {
            count.set(1);
            return true;
        }

        count.incrementAndGet();
        return false;
    }

    public void resetSlot(String slotKey) {
        counters.remove(slotKey);
    }

    public void resetAll() {
        counters.clear();
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/flow/CooldownTimer.java`
```java
package org.maven.network.agents.flow;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Контроль задержек (кулдаунов) между запросами для каждого слота агента
 */
public class CooldownTimer {
    private final Map<String, Long> lastReplyTimestamps = new ConcurrentHashMap<>();

    /**
     * Выдерживает оставшееся время паузы перед новым запросом, если кулдаун ещё не прошёл
     */
    public void awaitReady(String slotKey, int cooldownSec) {
        if (cooldownSec <= 0) return;
        Long lastMs = lastReplyTimestamps.get(slotKey);
        if (lastMs == null) return;

        long waitMs = (cooldownSec * 1000L) - (System.currentTimeMillis() - lastMs);
        if (waitMs > 0) {
            try {
                Thread.sleep(waitMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Фиксирует момент успешного получения ответа
     */
    public void markDone(String slotKey) {
        lastReplyTimestamps.put(slotKey, System.currentTimeMillis());
    }

    public void resetAll() {
        lastReplyTimestamps.clear();
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/flow/TurnCoordinator.java`
```java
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

```

---
## File: `src/main/java/org/maven/network/agents/flow/TurnPipeline.java`
```java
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
 * Конвейер игрового хода: аналитики (Механик, Режиссёр, Критик) -> Рассказчик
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

    /**
     * Выполняет полный цикл обработки хода игрока
     */
    public Map<String, Reply> runTurn(String playerAction, List<String> recentHistory) {
        if (!busy.compareAndSet(false, true)) {
            return Map.of("narrator", Reply.failure("PIPELINE_BUSY", "Оркестр уже обрабатывает предыдущий ход", 0));
        }

        try {
            Map<String, Object> cfg = AgentsService.getConfigSnapshot(agentsPath, mapper);
            Map<String, Reply> results = new LinkedHashMap<>();
            Map<String, CompletableFuture<Reply>> asyncTasks = new LinkedHashMap<>();

            // 1. Запускаем вспомогательные роли (параллельно или последовательно по настройке)
            for (String roleId : SUPPORT_ROLES) {
                if (!isRoleActive(cfg, roleId)) continue;
                boolean parallel = isParallelAllowed(cfg, roleId);

                if (parallel) {
                    asyncTasks.put(roleId, CompletableFuture.supplyAsync(
                            () -> router.dispatch(roleId, playerAction, recentHistory), pool));
                } else {
                    results.put(roleId, router.dispatch(roleId, playerAction, recentHistory));
                }
            }

            for (var entry : asyncTasks.entrySet()) {
                results.put(entry.getKey(), entry.getValue().join());
            }

            // 2. Формируем компактную сводку для Рассказчика (на английском для экономии токенов)
            StringBuilder narratorInput = new StringBuilder();
            narratorInput.append("[PLAYER ACTION]\n").append(playerAction).append("\n");

            for (String roleId : SUPPORT_ROLES) {
                Reply r = results.get(roleId);
                if (r != null && r.ok() && !r.text().isBlank()) {
                    narratorInput.append("\n[").append(roleId.toUpperCase()).append(" NOTES]\n").append(r.text()).append("\n");
                }
            }

            // 3. Финальное слово Рассказчика
            Reply narratorReply = router.dispatch("narrator", narratorInput.toString(), recentHistory);
            results.put("narrator", narratorReply);
            return results;
        } catch (Exception e) {
            return Map.of("narrator", Reply.failure("CONFIG_ERROR", e.getMessage(), 0));
        } finally {
            busy.set(false);
        }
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

    private boolean isParallelAllowed(Map<String, Object> allCfg, String roleId) {
        if (!(allCfg.get(roleId) instanceof Map<?, ?> roleMap)) return false;
        return Boolean.TRUE.equals(roleMap.get("allowParallel"));
    }

    public void shutdown() {
        pool.shutdownNow();
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/format/Prompt.java`
```java
package org.maven.network.agents.format;

import java.util.List;

/**
 * Запрос к ИИ-агенту для одного игрового цикла
 *
 * @param roleId         Идентификатор роли (narrator, mechanic, director, critic)
 * @param systemPrompt   Системная инструкция роли
 * @param userMessage    Текущий ввод игрока или сводка от других агентов
 * @param history        Краткий контекст предыдущих реплик (если мост без внутренней памяти)
 * @param resetChat      Нужно ли начать новый чистый диалог перед отправкой
 * @param injectSystem   Вклеить ли системный промпт в первое сообщение нового чата
 */
public record Prompt(
        String roleId,
        String systemPrompt,
        String userMessage,
        List<String> history,
        boolean resetChat,
        boolean injectSystem
) {
    public String buildMergedMessage() {
        if (injectSystem && systemPrompt != null && !systemPrompt.isBlank()) {
            return "[SYSTEM INSTRUCTION]\n" + systemPrompt.trim() + "\n\n[REQUEST]\n" + userMessage;
        }
        return userMessage;
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/format/Reply.java`
```java
package org.maven.network.agents.format;

/**
 * Ответ ИИ-агента или описание сбоя канала
 *
 * @param ok           Успешно ли получен осмысленный ответ
 * @param text         Текст ответа нейросети (при ok == true)
 * @param errorCode    Код сбоя (TIMEOUT, AUTH_ERROR, CONTENT_FILTER, DOM_MISSING, NETWORK_ERROR)
 * @param errorMessage Человекочитаемое описание ошибки для лога и телеметрии
 * @param latencyMs    Время генерации ответа в миллисекундах
 */
public record Reply(
        boolean ok,
        String text,
        String errorCode,
        String errorMessage,
        long latencyMs
) {
    public static Reply success(String text, long latencyMs) {
        return new Reply(true, text, "", "", latencyMs);
    }

    public static Reply failure(String errorCode, String errorMessage, long latencyMs) {
        return new Reply(false, "", errorCode, errorMessage, latencyMs);
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/format/Tab.java`
```java
package org.maven.network.agents.format;

/**
 * Описание открытой вкладки браузера с поддержкой CDP
 *
 * @param id          Внутренний ID вкладки в браузере
 * @param title       Заголовок вкладки
 * @param url         Полный URL открытой страницы
 * @param wsDebugUrl  WebSocket-адрес для управления вкладкой по протоколу CDP
 * @param endpoint    Базовый адрес порта отладки (например, http://127.0.0.1:9222)
 */
public record Tab(
        String id,
        String title,
        String url,
        String wsDebugUrl,
        String endpoint
) {
}

```

---
## File: `src/main/java/org/maven/network/client/access/ConnectionGuard.java`
```java
package org.maven.network.client.access;

import org.maven.config.section.Network;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Функция, отвечающая за допуск внешних соединений к серверу и организацию разрешений
 */
public class ConnectionGuard {
    private final Network config;
    private final Map<String, String> trustedTokens = new ConcurrentHashMap<>(); // Реестр постоянных токенов UUID доверенных устройств. Хранится на диске

    /**
     * Базовый конструктор
     *
     * @param config Сетевые настройки приложения
     */
    public ConnectionGuard(Network config) {
        if (config == null)
            throw new IllegalArgumentException("Конфигурация сети не может быть null");
        if (config.maxTrustedDevices() <= 0 || config.maxTrustedDevices() > 256)
            throw new IllegalArgumentException("Неверное число разрешенных устройств");

        this.config = config;
    }

    /**
     * Создает токен-ключ для подключения (Передается вручную по безопасным каналам) в списке разрешенных, пока допускает лимит
     *
     * @return Новый токен для подключения
     */
    public synchronized String generateToken() { // synchronized - Означает, что одновременно может обрабатываться лишь 1 запрос
        if (config.maxTrustedDevices() <= trustedTokens.size())
            return null;

        String newToken = UUID.randomUUID().toString();
        trustedTokens.put(PacketCipher.getTokenId(newToken), newToken);
        return newToken;
    }

    /**
     * Проверяет входящие подключения на наличие в списке разрешенных (После оформления всех коннектов в начале сессии)
     *
     * @param token Ключ, присланный клиентом при попытке входа (сверяется с реестром выданных токенов)
     * @return true, если ключ найден в реестре доверенных устройств
     */
    public boolean isAllowed(String token) { // synchronized не нужен, т.к. условия проверки не меняются внутри метода
        if (token == null || token.isBlank())
            return false; // Выброс исключения в сетевом коде открывает дыру для DDoS. Поэтому только молчаливый выход

        return trustedTokens.containsKey(token);
    }

    /**
     * Запрет выбранному токену на дальнейшее подключение
     *
     * @param token Токен, который нужно запретить
     * @return Успешность запрета токена
     */
    public boolean revokeAccess(String token) {
        if (token == null || token.isBlank())
            return false;

        return trustedTokens.remove(PacketCipher.getTokenId(token)) != null;
    }

    public String resolveToken(String tokenId) {
        if (tokenId == null || tokenId.isBlank())
            return null;
        return trustedTokens.get(tokenId);
    }

    // Collection - Это одновременно и List и Set и Queue. По правилу оформления лучше делать вход более универсальным

    /**
     * Загружает извне (Не определено откуда) список ранее сохраненных разрешенных устройств/токенов
     *
     * @param savedTokens Список сохраненных устройств
     */
    public synchronized void loadTrustedTokens(Collection<String> savedTokens) {
        if (savedTokens == null)
            return;

        for (String token : savedTokens) {
            if (config.maxTrustedDevices() <= trustedTokens.size())
                break;

            if (token != null && !token.isBlank())
                trustedTokens.put(PacketCipher.getTokenId(token), token);
        }
    }

    /**
     * Отдает наружу копию актуального списка разрешенных токенов
     *
     * @return Копия списка разрешенных токенов из оперативной памяти
     */
    public Set<String> getTrustedTokensSnapshot() {
        return Set.copyOf(trustedTokens.values());
    }
}

    /* Set/Map - Семейства аналогов списков, хранящих данные хаотично, но с быстрым поиском по содержимому, а не по индексу.
    Map - добавляет ключ, по которому можно искать

    Hash* - Быстрый поиск О(1), однопоточный, хаотичное хранение
    LinkedHash* - Сохраняет порядок добавления
    Tree* - Всегда сортирует ключи
    ConcurrentHashMap - Только Map. Многопоточный, Быстрый поиск О(1). Минусы: Не хранит null и тяжелее, чем Hash*
     */
```

---
## File: `src/main/java/org/maven/network/client/access/HostGuard.java`
```java
package org.maven.network.client.access;

import io.javalin.http.Context;

import java.net.InetAddress;

/**
 * Проверка прав доступа локального хоста для административных REST-запросов
 */
public final class HostGuard {
    private HostGuard() {
    }

    public static boolean isLocalRequest(String remoteIp) {
        if (remoteIp == null || remoteIp.isBlank()) return false;
        try {
            String clean = remoteIp.replace("[", "").replace("]", "").split("%")[0];
            return InetAddress.getByName(clean).isLoopbackAddress();
        } catch (Exception e) {
            return "localhost".equalsIgnoreCase(remoteIp);
        }
    }

    public static boolean isAuthorized(Context ctx, ConnectionGuard guard) {
        if (!isLocalRequest(ctx.ip())) return false;
        String authToken = ctx.header("X-Auth-Token");
        if (authToken == null || authToken.isBlank()) return false;
        return guard.getTrustedTokensSnapshot().contains(authToken.trim());
    }
}

```

---
## File: `src/main/java/org/maven/network/client/access/KeyGenerator.java`
```java
package org.maven.network.client.access;

import org.maven.config.Settings;
import org.maven.config.section.Storage;
import org.maven.util.design.writer.Logger;
import org.maven.util.design.writer.WriterFile;
import org.maven.util.service.reader.ReaderFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

/**
 * Сервис сохранения и загрузки реестра доверенных ключей на диск
 */
public final class KeyGenerator {

    private KeyGenerator() {}

    public static void save(ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return;

        try {
            WriterFile.saveJson(Storage.FILE_TRUSTED_TOKENS, guard.getTrustedTokensSnapshot(), mapper);
        } catch (Exception e) {
            Logger.error(config, e, "Ошибка сохранения реестра доверенных токенов");

        }
    }

    public static void load(ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return;

        try {
            Set<String> tokens = ReaderFile.loadJson(
                    Storage.FILE_TRUSTED_TOKENS,
                    new TypeReference<Set<String>>() {},
                    mapper
            );
            if (tokens != null) {
                guard.loadTrustedTokens(tokens);
            }
        } catch (Exception e) {
            Logger.error(config, e, "Ошибка загрузки реестра доверенных токенов");
        }
    }

    /**
     * Выпускает новый пропуск, сразу сохраняет обновлённый реестр на диск и возвращает токен
     */
    public static String issueToken(ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return null;

        String newToken = guard.generateToken();
        if (newToken != null) {
            save(guard, config, mapper);
        }
        return newToken;
    }

    /**
     * Отзывает пропуск и сразу обновляет файл на диске
     */
    public static boolean revokeToken(String rawToken, ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return false;

        boolean removed = guard.revokeAccess(rawToken);
        if (removed) {
            save(guard, config, mapper);
        }
        return removed;
    }
}

```

---
## File: `src/main/java/org/maven/network/client/access/PacketCipher.java`
```java
package org.maven.network.client.access;

import org.maven.config.section.Network;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Криптографический модуль для преобразования сетевых пакетов (AES-256-GCM)
 */
public final class PacketCipher {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PacketCipher() {}// Утилитарный класс, экземпляры не создаются

    /**
     * Формирует безопасный публичный идентификатор токена (первые 16 hex-символов SHA-256).
     * Используется при рукопожатии, чтобы не передавать секретный токен в URL открытым текстом.
     */
    public static String getTokenId(String rawToken) {
        if (rawToken == null || rawToken.isBlank())
            throw new IllegalArgumentException("Токен не может быть пустым");

        byte[] hash = sha256(rawToken);
        return HexFormat.of().formatHex(hash, 0, 8); // Первые 8 байт = 16 символов
    }

    /**
     * Преобразует текстовый токен устройства в 256-битный ключ шифрования AES.
     */
    public static SecretKey deriveKey(String rawToken) {
        if (rawToken == null || rawToken.isBlank())
            throw new IllegalArgumentException("Токен не может быть пустым");

        byte[] keyBytes = sha256(rawToken); // SHA-256 всегда дает ровно 32 байта (256 бит)
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Шифрует строку JSON в формат Base64([12 байт IV][Шифротекст + GCM Tag]).
     */
    public static String encrypt(String plainText, SecretKey key) throws GeneralSecurityException {
        if (plainText == null || key == null)
            throw new IllegalArgumentException("Данные и ключ для шифрования обязательны");

        byte[] iv = new byte[Network.GCM_IV_LENGTH];
        SECURE_RANDOM.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(Network.CIPHER_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(Network.GCM_TAG_LENGTH_BITS, iv));

        byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Склеиваем IV и зашифрованные данные в один массив
        byte[] packetBytes = new byte[Network.GCM_IV_LENGTH + cipherText.length];
        System.arraycopy(iv, 0, packetBytes, 0, Network.GCM_IV_LENGTH);
        System.arraycopy(cipherText, 0, packetBytes, Network.GCM_IV_LENGTH, cipherText.length);

        return Base64.getEncoder().encodeToString(packetBytes);
    }

    /**
     * Расшифровывает строку Base64 обратно в чистый JSON.
     * Выбросит GeneralSecurityException, если ключ неверный или пакет был изменен по дороге.
     */
    public static String decrypt(String base64Payload, SecretKey key) throws GeneralSecurityException {
        if (base64Payload == null || base64Payload.isBlank() || key == null)
            throw new IllegalArgumentException("Шифротекст и ключ обязательны");

        byte[] packetBytes = Base64.getDecoder().decode(base64Payload);
        if (packetBytes.length <= Network.GCM_IV_LENGTH + (Network.GCM_TAG_LENGTH_BITS / 8))
            throw new GeneralSecurityException("Пакет поврежден или слишком короткий");

        byte[] iv = Arrays.copyOfRange(packetBytes, 0, Network.GCM_IV_LENGTH);
        byte[] cipherText = Arrays.copyOfRange(packetBytes, Network.GCM_IV_LENGTH, packetBytes.length);

        Cipher cipher = Cipher.getInstance(Network.CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(Network.GCM_TAG_LENGTH_BITS, iv));

        byte[] plainBytes = cipher.doFinal(cipherText);
        return new String(plainBytes, StandardCharsets.UTF_8);
    }

    private static byte[] sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 не поддерживается текущей JVM", e);
        }
    }
}

```

---
## File: `src/main/java/org/maven/network/client/format/Packet.java`
```java
package org.maven.network.client.format;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.concurrent.atomic.AtomicBoolean;

/** Бланки сообщений для вебсокета */
public interface Packet {

    static void validateArguments(long worldVersion, long dataId, Enum<?> event) { // Enum<?> - это абстрактный класс, а не интерфейс
        if (worldVersion <= 0L) // Отсутствующее поле превращается в 0
            throw new IllegalArgumentException("Версия мира не является допустимым числом");
        if (dataId <= 0L)
            throw new IllegalArgumentException("Не указан ID объекта для обработки");
        if (event == null)
            throw new IllegalArgumentException("Не указан тип события для обработки");
    }

    /**
     * Пакет сообщений от сервера к клиенту
     *
     * @param worldVersion Условная версия системы. Обновляется с каждым подтверждением
     * @param dataId       ID обьекта, который пытается обработать запрос
     * @param event        Тип события, действие
     * @param payload      Содержимое сообщения. Трактуется как инструкция к указанному действию
     * @param status       Статус сервера. Экономит лишние запросы, так как клиент знает всегда что стало с сервером ПОСЛЕ этого сообщения
     */
    record FromServer(long worldVersion, long dataId, Event event, Object payload, ServerStatus status) implements Packet {
        public enum Event {ERROR, STATUS, STATE_UPDATE, SNAPSHOT}

        public enum ServerStatus {
            IDLE, BUSY;

            public static ServerStatus fromAtomicBool(AtomicBoolean isBusy) {
                return isBusy.get() ? BUSY : IDLE;
            }
        }

        /** Компактный защитный конструктор */
        public FromServer {
            validateArguments(worldVersion, dataId, event);
            if (status == null)
                throw new IllegalArgumentException("ServerStatus: Поле обязательно к заполнению");
        }

        public static FromServer status(long worldVersion, long dataId, AtomicBoolean serverStatus) {
            return new FromServer(worldVersion, dataId, Event.STATUS, null, ServerStatus.fromAtomicBool(serverStatus));
        }

        public static FromServer error(long worldVersion, long dataId, String alarmText, AtomicBoolean serverStatus) {
            return new FromServer(worldVersion, dataId, Event.ERROR, alarmText, ServerStatus.fromAtomicBool(serverStatus));
        }

        public static FromServer message(long worldVersion, long dataId, Event event, Object payload, AtomicBoolean serverStatus) {
            return new FromServer(worldVersion, dataId, event, payload, ServerStatus.fromAtomicBool(serverStatus));
        }
    }

    /**
     * Пакет сообщений от клиента к серверу
     *
     * @param worldVersion Условная версия системы. Обновляется с каждым подтверждением и начинается с 1. Для первичного формирования берется серверная переменная
     * @param dataId       ID обьекта, который пытается обработать запрос
     * @param event        Тип события, действие
     * @param payload      Содержимое сообщения. Трактуется как инструкция к указанному действию
     */
    @JsonIgnoreProperties(ignoreUnknown = true) // Игнорировать неизвестные поля
    record FromClient(long worldVersion, long dataId, Event event, Object payload) implements Packet {
        public enum Event {ERROR, PLAYER_TURN, ACKNOWLEDGMENT, SYNC_REQUEST}

        /** Компактный защитный конструктор */
        public FromClient {
            validateArguments(worldVersion, dataId, event);
            if (payload == null && (event == Event.PLAYER_TURN || event == Event.ERROR))
                throw new IllegalArgumentException("Payload: Поле обязательно к заполнению");
        }

        /* Фабричные конструкторы для пакетов от клиента не имеют смысла - они формируются не на сервере, а только трактуются */
    }
}

```

---
## File: `src/main/java/org/maven/network/client/format/Session.java`
```java
package org.maven.network.client.format;

import io.javalin.websocket.WsContext;
import org.maven.config.section.Network;
import org.maven.network.client.access.PacketCipher;

import javax.crypto.SecretKey;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Данные о подключенной сессии
 */
public class Session {
    private final String deviceToken; // id устройства
    private final String uuid; // id сессии/вкладки
    private final SecretKey cipherKey;
    private final String clientIp;
    // ----------------------  AntiSpam Metrics  ----------------------
    private final AtomicInteger messagesCounter = new AtomicInteger(0);
    private final AtomicLong lastTime = new AtomicLong();
    // ----------------------------------------------------------------
    //private final AtomicBoolean waitAnswer;
    private final Network config;
    private final WsContext wsContext; // Сетевой контекст, связь через Javalin и JSON пакеты

    /**
     * Базовый конструктор
     *
     * @param deviceToken Токен устройства
     * @param config      Сетевые настройки сервера
     * @param wsContext   Сетевой контекст (Обертка Javalin)
     */
    public Session(String deviceToken, Network config, WsContext wsContext) {
        if (deviceToken == null || deviceToken.isBlank())
            throw new IllegalArgumentException("Токен устройства не может быть пустым");
        if (wsContext == null)
            throw new IllegalArgumentException("WsContext не может быть null");
        if (config == null)
            throw new IllegalArgumentException("Отсутствует сетевая конфигурация");

        this.deviceToken = deviceToken;
        this.config = config;
        this.wsContext = wsContext;
        this.uuid = UUID.randomUUID().toString();
        this.cipherKey = PacketCipher.deriveKey(deviceToken);
        String ip = "127.0.0.1/localhost";
        if (wsContext.session.getRemoteSocketAddress() instanceof java.net.InetSocketAddress addr) {
            String rawIp = addr.getAddress().getHostAddress();
            if ("127.0.0.1".equals(rawIp) || "0:0:0:0:0:0:0:1".equals(rawIp) || "::1".equals(rawIp)) {
                ip = "127.0.0.1/localhost";
            } else {
                ip = rawIp;
            }
        }
        this.clientIp = ip;


        lastTime.set(System.currentTimeMillis());
    }

    /**
     * Проверка на количество сообщений в секунду
     *
     * @return false если зафиксирован спам
     */
    public boolean checkSpamRate() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastTime.get() > 1000L) {
            lastTime.set(currentTime);
            messagesCounter.set(0);
        }

        return messagesCounter.incrementAndGet() <= config.maxMessagesPerSecond();
    }

    /**
     * Действие: Отправить клиенту сообщение
     *
     * @param jsonMessage Сообщение на языке JSON
     */
    public void send(String jsonMessage) {
        if (jsonMessage != null && wsContext.session.isOpen())
            wsContext.send(jsonMessage);
    }

    /**
     * Действие: Закрыть сессию
     */
    public void disconnect() {
        if (wsContext.session.isOpen())
            wsContext.closeSession();
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public String getUuid() {
        return uuid;
    }

    public SecretKey getCipherKey() {
        return cipherKey;
    }

    public String getClientIp() {
        return clientIp;
    }
}

```

---
## File: `src/main/java/org/maven/network/client/gateway/WebGateway.java`
```java
package org.maven.network.client.gateway;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.network.Metrics;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.gateway.api.BridgeAgentsUi;
import org.maven.network.client.gateway.api.NetworkRoutes;
import org.maven.network.client.gateway.api.StyleRoutes;
import org.maven.network.client.gateway.socket.SocketGateway;
import tools.jackson.databind.ObjectMapper;
import org.maven.config.section.Storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Главный входной шлюз локального сервера (поднятие Javalin, статика и маршрутизация)
 */
public class WebGateway {
    private Javalin app;

    public void start(ConfigManager configManager, ConnectionGuard guard, SocketGateway socketGateway, ObjectMapper mapper) {
        Settings config = configManager.getSettings();

        if (this.app != null)
            throw new IllegalStateException("Сервер уже запущен!");
        if (socketGateway == null)
            throw new IllegalArgumentException("Отсутствует настроенный WebSocket");

        Path defClientDir = config.storage().dirDataDef().resolve(Storage.FRONTEND_REL_CLIENT_DIR);
        Path modsRootDir = config.storage().dirDataMod();

        this.app = Javalin.create(cfg -> {
            cfg.jetty.host = "0.0.0.0";
            cfg.jetty.port = config.network().serverPort();
            cfg.jetty.modifyWebSocketServletFactory(f ->
                    f.setIdleTimeout(Duration.ofMinutes(config.network().maxTimeoutMinutes())));

            if (Files.isDirectory(modsRootDir)) {
                try (var modStream = Files.list(modsRootDir)) {
                    modStream.filter(Files::isDirectory).forEach(modDir -> {
                        Path modClientDir = modDir.resolve(Storage.FRONTEND_REL_CLIENT_DIR);
                        if (Files.isDirectory(modClientDir)) {
                            cfg.staticFiles.add(sf -> {
                                sf.hostedPath = "/";
                                sf.directory = modClientDir.toString();
                                sf.location = Location.EXTERNAL;
                            });
                        }
                    });
                } catch (Exception ignored) {
                }
            }

            if (!Files.isDirectory(defClientDir)) {
                throw new IllegalArgumentException("Отсутствует папка " + defClientDir);
            }
            cfg.staticFiles.add(sf -> {
                sf.hostedPath = "/";
                sf.directory = defClientDir.toString();
                sf.location = Location.EXTERNAL;
            });

            cfg.routes.ws("/ws", ws -> {
                ws.onConnect(socketGateway::onConnect);
                ws.onMessage(socketGateway::onMessage);
                ws.onClose(socketGateway::onClose);
                ws.onError(socketGateway::onError);
            });

            cfg.routes.before("/api/*", ctx -> ctx.attribute("reqStartNs", System.nanoTime()));
            cfg.routes.after("/api/*", ctx -> {
                Long start = ctx.attribute("reqStartNs");
                if (start != null) {
                    Metrics.recordHttp((System.nanoTime() - start) / 1_000_000L);
                }
            });

            StyleRoutes.register(cfg.routes, configManager, mapper);
            NetworkRoutes.register(cfg.routes, configManager, guard, socketGateway, mapper);
            BridgeAgentsUi.register(cfg.routes, configManager, guard, mapper);
        });

        this.app.start();
        CompletableFuture.runAsync(() -> NetworkRoutes.warmupExternalIp(config, mapper));
    }

    public void stop() {
        if (this.app != null) {
            this.app.stop();
            this.app = null;
        }
    }
}
```

---
## File: `src/main/java/org/maven/network/client/gateway/api/BridgeAgentsUi.java`
```java
package org.maven.network.client.gateway.api;

import io.javalin.config.RoutesConfig;
import org.maven.config.AgentsService;
import org.maven.config.ConfigManager;
import org.maven.network.agents.bridges.browser.TabFinder;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.HostGuard;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.Map;

/**
 * REST-мост между панелью настроек UI и конфигурацией / поиском ИИ-агентов
 */
public final class BridgeAgentsUi {
    private BridgeAgentsUi() {
    }

    public static void register(RoutesConfig routes, ConfigManager configManager, ConnectionGuard guard, ObjectMapper mapper) {
        routes.get("/api/agents", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(401).result("{\"error\":\"Unauthorized\"}");
                return;
            }
            Path agentsPath = configManager.getSettings().storage().dirAgents();
            ctx.contentType("application/json; charset=UTF-8")
                    .result(AgentsService.loadRawJson(agentsPath, mapper));
        });

        routes.post("/api/save-agents", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"error\":\"Forbidden\"}");
                return;
            }
            Path agentsPath = configManager.getSettings().storage().dirAgents();
            AgentsService.saveRawJson(agentsPath, ctx.body(), mapper);
            ctx.contentType("application/json; charset=UTF-8").result("{\"ok\":true}");
        });

        routes.get("/api/browser-discovery", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(401).result("{\"error\":\"Unauthorized\"}");
                return;
            }
            var discovery = TabFinder.discover(ctx.queryParam("endpoint"), mapper);
            ctx.contentType("application/json; charset=UTF-8")
                    .result(mapper.writeValueAsString(discovery));
        });

        routes.post("/api/browser-launch", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"error\":\"Forbidden\"}");
                return;
            }
            JsonNode body = mapper.readTree(ctx.body());
            String browserId = body.path("browserId").asString("");
            int port = body.path("port").asInt(9222);
            Path profileDir = configManager.getSettings().storage().dirDataDef()
                    .resolve("server/browser_profile_" + (browserId.isBlank() ? "default" : browserId));

            boolean launched = TabFinder.launchBrowser(browserId, port, profileDir);
            ctx.contentType("application/json; charset=UTF-8")
                    .result(mapper.writeValueAsString(Map.of("ok", launched, "port", port)));
        });
    }
}

```

---
## File: `src/main/java/org/maven/network/client/gateway/api/NetworkRoutes.java`
```java
package org.maven.network.client.gateway.api;

import io.javalin.config.RoutesConfig;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.config.section.Network;
import org.maven.config.section.Storage;
import org.maven.config.section.Ui;
import org.maven.network.Metrics;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.HostGuard;
import org.maven.network.client.access.KeyGenerator;
import org.maven.network.client.gateway.socket.SocketGateway;
import org.maven.util.design.writer.WriterFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REST-маршруты управления сетевыми параметрами хоста и доверенными токенами
 */
public final class NetworkRoutes {
    private static final HttpClient IP_PROBE_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(1500))
            .build();
    private static volatile String cachedExternalIp = null;

    private NetworkRoutes() {
    }

    public static void register(
            RoutesConfig routes,
            ConfigManager configManager,
            ConnectionGuard guard,
            SocketGateway socketGateway,
            ObjectMapper mapper
    ) {
        routes.get("/api/net-info", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            Settings cur = configManager.getSettings();
            int port = cur.network().serverPort();

            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(401).result(mapper.writeValueAsString(Map.of(
                        "localIp", "—", "extIp", "—", "port", port,
                        "encryption", cur.network().encryptionEnabled(), "devMode", false, "tokens", List.of()
                )));
                return;
            }

            List<Map<String, Object>> tokens = new ArrayList<>();
            for (String t : guard.getTrustedTokensSnapshot()) {
                String clientIp = socketGateway.getTokenClientIp(t);
                boolean online = (clientIp != null);
                tokens.add(Map.of("token", t, "online", online, "ip", online ? clientIp : ""));
            }

            ctx.result(mapper.writeValueAsString(Map.of(
                    "localIp", getLocalLanIp(),
                    "extIp", getExternalIp(cur, mapper),
                    "port", port,
                    "encryption", cur.network().encryptionEnabled(),
                    "devMode", cur.ui().window().enableDevMode(),
                    "tokens", tokens,
                    "metrics", Metrics.snapshot()
            )));
        });

        routes.post("/api/save-network", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }

            JsonNode body = mapper.readTree(ctx.body());
            Settings old = configManager.getSettings();

            Network updatedNet = new Network(
                    body.path("serverPort").asInt(old.network().serverPort()),
                    old.network().maxTrustedDevices(),
                    old.network().maxMessagesPerSecond(),
                    old.network().maxTimeoutMinutes(),
                    body.path("encryption").asBoolean(old.network().encryptionEnabled())
            );
            Ui.WindowConfig updatedWin = new Ui.WindowConfig(
                    old.ui().window().title(),
                    old.ui().window().width(),
                    old.ui().window().height(),
                    body.path("devMode").asBoolean(old.ui().window().enableDevMode())
            );
            Ui updatedUi = new Ui(updatedWin, old.ui().defaultTheme(), old.ui().maxChatDomMessages());

            configManager.setSettings(new Settings(updatedUi, old.logic(), updatedNet, old.storage()));
            configManager.saveSettingsFile();
            socketGateway.updateConfig(updatedNet);
            ctx.result("{\"ok\":true}");
        });

        routes.post("/api/tokens/issue", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result(mapper.writeValueAsString(Map.of("ok", false, "error", "FORBIDDEN_IP:" + ctx.ip())));
                return;
            }

            String newToken = KeyGenerator.issueToken(guard, configManager.getSettings(), mapper);
            if (newToken == null) {
                ctx.status(400).result("{\"ok\":false,\"error\":\"MAX_TOKENS_REACHED\"}");
                return;
            }
            ctx.result(mapper.writeValueAsString(Map.of("ok", true, "token", newToken)));
        });

        routes.post("/api/tokens/revoke", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }
            if (guard.getTrustedTokensSnapshot().size() <= 1) {
                ctx.status(400).result("{\"ok\":false,\"error\":\"LAST_TOKEN_PROTECTED\"}");
                return;
            }

            String targetToken = mapper.readTree(ctx.body()).path("token").asString("");
            boolean revoked = KeyGenerator.revokeToken(targetToken, guard, configManager.getSettings(), mapper);
            if (revoked) socketGateway.kickDevice(targetToken);
            ctx.result(mapper.writeValueAsString(Map.of("ok", revoked)));
        });

        routes.post("/api/metrics/reset", ctx -> {
            if (!HostGuard.isAuthorized(ctx, guard)) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }
            Metrics.reset();
            ctx.contentType("application/json; charset=utf-8").result("{\"ok\":true}");
        });
    }

    public static void warmupExternalIp(Settings settings, ObjectMapper mapper) {
        getExternalIp(settings, mapper);
    }

    private static String getLocalLanIp() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            String ip = socket.getLocalAddress().getHostAddress();
            if (ip != null && !ip.startsWith("127.")) return ip;
        } catch (Exception ignored) {
        }
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private static String getExternalIp(Settings settings, ObjectMapper mapper) {
        if (cachedExternalIp != null) return cachedExternalIp;
        List<String> defaults = List.of("https://bitrix24.ru", "https://ifconfig.me", "https://ident.me", "https://ipify.org");
        Path target = (settings != null && settings.storage().dirIpMirrors() != null)
                ? settings.storage().dirIpMirrors() : Storage.DEFAULT_IP_MIRRORS_PATH;

        List<String> urls = defaults;
        try {
            if (Files.notExists(target)) {
                WriterFile.saveJson(target, defaults, mapper);
            } else {
                List<String> loaded = mapper.readValue(target.toFile(), new TypeReference<>() {
                });
                if (loaded != null && !loaded.isEmpty()) urls = loaded;
            }
        } catch (Exception ignored) {
        }

        for (String url : urls) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMillis(1500)).GET().build();
                String body = IP_PROBE_CLIENT.send(req, HttpResponse.BodyHandlers.ofString()).body().trim();
                if (body.matches("^(\\d{1,3}\\.){3}\\d{1,3}$")) {
                    cachedExternalIp = body;
                    return body;
                }
            } catch (Exception ignored) {
            }
        }
        return "Недоступен";
    }
}

```

---
## File: `src/main/java/org/maven/network/client/gateway/api/StyleRoutes.java`
```java
package org.maven.network.client.gateway.api;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import org.maven.config.ConfigManager;
import org.maven.config.section.Storage;
import org.maven.network.client.access.HostGuard;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST-маршруты визуального оформления, тем, аватаров и локального бутстрапа
 */
public final class StyleRoutes {
    private static final List<String> IMG_EXTS = List.of(".png", ".webp", ".jpg", ".jpeg", ".gif", ".svg");

    private StyleRoutes() {
    }

    public static void register(RoutesConfig routes, ConfigManager configManager, ObjectMapper mapper) {
        routes.get("/api/local-bootstrap", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isLocalRequest(ctx.ip())) {
                ctx.status(403).result("{\"error\":\"LOCAL_ONLY\"}");
                return;
            }
            Path clientCfgPath = configManager.getSettings().storage().dirClientSettings();
            ctx.result(Files.exists(clientCfgPath) ? Files.readString(clientCfgPath) : "{}");
        });

        routes.get("/api/themes", ctx -> {
            var storage = configManager.getSettings().storage();
            Path defThemes = storage.dirDataDef().resolve(Storage.FRONTEND_REL_THEMES_DIR);
            var themes = scanThemes(defThemes, storage.dirDataMod(), mapper);
            ctx.contentType("application/json; charset=utf-8").result(mapper.writeValueAsString(themes));
        });

        routes.get("/api/agent-avatar", ctx -> handleAvatarRequest(ctx, configManager));
    }

    private static Collection<Map<String, String>> scanThemes(Path defThemesDir, Path modsRootDir, ObjectMapper mapper) {
        Map<String, Map<String, String>> themesMap = new LinkedHashMap<>();
        collectThemesFromDir(defThemesDir, "tl", themesMap, mapper);

        if (Files.isDirectory(modsRootDir)) {
            try (var modStream = Files.list(modsRootDir)) {
                modStream.filter(Files::isDirectory).forEach(modDir ->
                        collectThemesFromDir(modDir.resolve(Storage.FRONTEND_REL_THEMES_DIR), "custom", themesMap, mapper));
            } catch (Exception ignored) {
            }
        }
        return themesMap.values();
    }

    private static void collectThemesFromDir(Path dirRoot, String defCategory, Map<String, Map<String, String>> out, ObjectMapper mapper) {
        if (!Files.isDirectory(dirRoot)) return;
        try (var stream = Files.list(dirRoot)) {
            stream.filter(Files::isDirectory).forEach(dir -> {
                String id = dir.getFileName().toString();
                if (!Files.exists(dir.resolve("palette.css"))) return;

                String name = id;
                String category = (id.contains("joke") || id.contains("dojo")) ? "special" : defCategory;
                String icon = Files.exists(dir.resolve("icon.png")) ? Storage.FRONTEND_WEB_THEMES_URL + id + "/icon.png" : "";

                Path metaFile = dir.resolve("theme.json");
                if (Files.exists(metaFile)) {
                    try {
                        JsonNode meta = mapper.readTree(metaFile.toFile());
                        name = meta.path("name").asString(name);
                        category = meta.path("category").asString(category);
                        icon = meta.path("icon").asString(icon);
                    } catch (Exception ignored) {
                    }
                }
                out.put(id, Map.of("id", id, "name", name, "category", category, "icon", icon));
            });
        } catch (Exception ignored) {
        }
    }

    private static void handleAvatarRequest(Context ctx, ConfigManager configManager) throws Exception {
        String customPath = ctx.queryParam("customPath");
        if (customPath != null && !customPath.isBlank()) {
            Path file = Path.of(customPath.trim()).toAbsolutePath().normalize();
            if (isAllowedImage(file)) {
                serveImage(ctx, file);
                return;
            }
            ctx.status(404).result("");
            return;
        }

        String theme = sanitize(ctx.queryParam("theme"));
        String role = sanitize(ctx.queryParam("role"));
        String slot = sanitize(ctx.queryParam("slot"));
        if (theme.isEmpty() || role.isEmpty()) {
            ctx.status(204).result("");
            return;
        }

        Path avatarsDir = configManager.getSettings().storage().dirDataDef()
                .resolve(Storage.FRONTEND_REL_THEMES_DIR).resolve(theme).resolve("avatars").toAbsolutePath().normalize();

        if (Files.isDirectory(avatarsDir)) {
            Path found = findAvatar(avatarsDir, "agent_" + role + "_" + slot);
            if (found == null) found = findAvatar(avatarsDir, "agent_" + role);
            if (found != null) {
                serveImage(ctx, found);
                return;
            }
        }
        ctx.status(204).result("");
    }

    private static Path findAvatar(Path dir, String baseName) {
        for (String ext : IMG_EXTS) {
            Path candidate = dir.resolve(baseName + ext);
            if (Files.isRegularFile(candidate)) return candidate;
        }
        return null;
    }

    private static boolean isAllowedImage(Path file) {
        if (!Files.isRegularFile(file)) return false;
        String lower = file.getFileName().toString().toLowerCase();
        return IMG_EXTS.stream().anyMatch(lower::endsWith);
    }

    private static void serveImage(Context ctx, Path file) throws Exception {
        String lower = file.getFileName().toString().toLowerCase();
        String mime = lower.endsWith(".svg") ? "image/svg+xml"
                : lower.endsWith(".webp") ? "image/webp"
                  : (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) ? "image/jpeg"
                    : lower.endsWith(".gif") ? "image/gif"
                      : "image/png";
        ctx.contentType(mime).result(Files.readAllBytes(file));
    }

    private static String sanitize(String raw) {
        return raw == null ? "" : raw.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}

```

---
## File: `src/main/java/org/maven/network/client/gateway/socket/SessionRegistry.java`
```java
package org.maven.network.client.gateway.socket;

import org.maven.config.section.Network;
import org.maven.core.state.World;
import org.maven.network.Metrics;
import org.maven.network.client.access.PacketCipher;
import org.maven.network.client.format.Packet;
import org.maven.network.client.format.Session;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.security.GeneralSecurityException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Реестр активных WebSocket-сессий, рассылка пакетов и статус занятости сервера
 */
public class SessionRegistry {
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper;
    private final World worldState;
    private final AtomicBoolean isBusy = new AtomicBoolean(false);
    private volatile Network config;

    public SessionRegistry(Network config, ObjectMapper mapper, World worldState) {
        this.config = config;
        this.mapper = mapper;
        this.worldState = worldState;
    }

    public void register(String sessionId, Session session) {
        sessions.put(sessionId, session);
    }

    public Session get(String sessionId) {
        return sessions.get(sessionId);
    }

    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

    public void sendPacket(Session session, Packet.FromServer packet) {
        if (session == null || packet == null) return;
        try {
            String payload = mapper.writeValueAsString(packet);
            if (config.encryptionEnabled()) {
                payload = PacketCipher.encrypt(payload, session.getCipherKey());
            }
            session.send(payload);
            Metrics.incWsOut();
        } catch (JacksonException | GeneralSecurityException ignored) {
        }
    }

    public void broadcast(Packet.FromServer packet) {
        if (packet == null || sessions.isEmpty()) return;
        try {
            String json = mapper.writeValueAsString(packet);
            for (Session session : sessions.values()) {
                String payload = config.encryptionEnabled()
                        ? PacketCipher.encrypt(json, session.getCipherKey()) : json;
                session.send(payload);
                Metrics.incWsOut();
            }
        } catch (JacksonException | GeneralSecurityException ignored) {
        }
    }

    public void kickDevice(String deviceToken) {
        if (deviceToken == null || deviceToken.isBlank()) return;
        sessions.entrySet().removeIf(entry -> {
            Session s = entry.getValue();
            if (deviceToken.equals(s.getDeviceToken())) {
                s.disconnect();
                return true;
            }
            return false;
        });
    }

    public String getTokenClientIp(String token) {
        if (token == null || token.isBlank()) return null;
        for (Session s : sessions.values()) {
            if (token.equals(s.getDeviceToken())) {
                return s.getClientIp() != null ? s.getClientIp() : "Online";
            }
        }
        return null;
    }

    public int getCountClients() {
        return sessions.size();
    }

    public boolean getBusy() {
        return isBusy.get();
    }

    public AtomicBoolean busyFlag() {
        return isBusy;
    }

    public void setBusy(boolean busyStatus) {
        if (isBusy.getAndSet(busyStatus) != busyStatus) {
            broadcast(Packet.FromServer.status(worldState.currentTurn(), 1L, isBusy));
        }
    }

    public void updateConfig(Network newConfig) {
        if (newConfig != null) this.config = newConfig;
    }
}

```

---
## File: `src/main/java/org/maven/network/client/gateway/socket/SocketGateway.java`
```java
package org.maven.network.client.gateway.socket;

import io.javalin.websocket.WsCloseContext;
import io.javalin.websocket.WsConnectContext;
import io.javalin.websocket.WsErrorContext;
import io.javalin.websocket.WsMessageContext;
import org.maven.config.section.Network;
import org.maven.core.state.World;
import org.maven.network.Metrics;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.PacketCipher;
import org.maven.network.client.format.Packet;
import org.maven.network.client.format.Session;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.security.GeneralSecurityException;
import java.util.function.BiConsumer;

/**
 * Шлюз WebSocket-соединений: приём трафика, валидация, расшифровка и передача пакетов в ядро
 */
public class SocketGateway {
    private final SessionRegistry registry;
    private final ConnectionGuard guard;
    private final ObjectMapper mapper;
    private final World worldState;

    private volatile BiConsumer<Session, Packet.FromClient> packetListener;
    private volatile Network config;

    public SocketGateway(Network config, ObjectMapper mapper, ConnectionGuard guard, World worldState) {
        if (config == null || mapper == null || guard == null || worldState == null) {
            throw new IllegalArgumentException("Отсутствуют обязательные зависимости для SocketGateway");
        }
        this.config = config;
        this.mapper = mapper;
        this.guard = guard;
        this.worldState = worldState;
        this.registry = new SessionRegistry(config, mapper, worldState);
    }

    public void setPacketListener(BiConsumer<Session, Packet.FromClient> packetListener) {
        this.packetListener = packetListener;
    }

    public void onConnect(WsConnectContext ctx) {
        String rawToken = guard.resolveToken(ctx.queryParam("token"));
        if (rawToken == null) {
            ctx.closeSession(config.WS_POLICY_VIOLATION, "Unauthorized");
            Metrics.incBlocked();
            return;
        }

        registry.kickDevice(rawToken);
        Session session = new Session(rawToken, config, ctx);
        registry.register(ctx.sessionId(), session);
        registry.sendPacket(session, Packet.FromServer.status(worldState.currentTurn(), 1L, registry.busyFlag()));
    }

    public void onMessage(WsMessageContext ctx) {
        Session session = registry.get(ctx.sessionId());
        Metrics.incWsIn();

        if (session == null) {
            ctx.closeSession(config.WS_POLICY_VIOLATION, "Session not registered");
            return;
        }
        if (!session.checkSpamRate()) {
            sendError(session, "RATE_LIMIT_EXCEEDED");
            Metrics.incRateLimited();
            return;
        }

        String raw = ctx.message();
        if (raw == null || raw.length() > config.MAX_RAW_MESSAGE_LENGTH) {
            sendError(session, "PAYLOAD_TOO_LARGE");
            Metrics.incBadPacket();
            return;
        }

        String json = raw;
        if (config.encryptionEnabled()) {
            try {
                json = PacketCipher.decrypt(raw, session.getCipherKey());
            } catch (GeneralSecurityException | IllegalArgumentException e) {
                sendError(session, "DECRYPTION_FAILED");
                Metrics.incBadPacket();
                return;
            }
        }

        try {
            Packet.FromClient packet = mapper.readValue(json, Packet.FromClient.class);
            BiConsumer<Session, Packet.FromClient> listener = this.packetListener;
            if (listener != null) listener.accept(session, packet);
        } catch (ValueInstantiationException e) {
            sendError(session, e.getCause() != null ? e.getCause().getMessage() : "INVALID_JSON");
            Metrics.incBadPacket();
        } catch (JacksonException e) {
            sendError(session, "INVALID_JSON");
            Metrics.incBadPacket();
        }
    }

    public void onClose(WsCloseContext ctx) {
        registry.remove(ctx.sessionId());
    }

    public void onError(WsErrorContext ctx) {
        registry.remove(ctx.sessionId());
    }

    private void sendError(Session session, String reason) {
        registry.sendPacket(session, Packet.FromServer.error(worldState.currentTurn(), 1L, reason, registry.busyFlag()));
    }

    public void sendPacket(Session session, Packet.FromServer packet) { registry.sendPacket(session, packet); }
    public void broadcast(Packet.FromServer packet) { registry.broadcast(packet); }
    public void kickDevice(String token) { registry.kickDevice(token); }
    public String getTokenClientIp(String token) { return registry.getTokenClientIp(token); }
    public int getCountClients() { return registry.getCountClients(); }
    public boolean getBusy() { return registry.getBusy(); }
    public void setBusy(boolean busy) { registry.setBusy(busy); }

    public void updateConfig(Network newConfig) {
        if (newConfig != null) {
            this.config = newConfig;
            registry.updateConfig(newConfig);
        }
    }
}

```

---
## File: `src/main/java/org/maven/render/TrayManager.java`
```java
package org.maven.render;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.BaseTSD;
import com.sun.jna.platform.win32.Guid;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Системный трей Windows (Shell_NotifyIconW) на системном классе окна STATIC
 */
public final class TrayManager {
    private static final int WM_USER = 0x0400;
    private static final int WM_TRAYICON = WM_USER + 42;
    private static final int WM_LBUTTONDBLCLK = 0x0203;
    private static final int WM_RBUTTONUP = 0x0205;
    private static final int GWLP_WNDPROC = -4;

    private static final int NIM_ADD = 0x00000000;
    private static final int NIM_DELETE = 0x00000002;
    private static final int NIF_MESSAGE = 0x00000001;
    private static final int NIF_ICON = 0x00000002;
    private static final int NIF_TIP = 0x00000004;

    private static final int TPM_RETURNCMD = 0x0100;
    private static final int TPM_RIGHTBUTTON = 0x0002;
    private static final int TPM_BOTTOMALIGN = 0x0020;
    private static final int MF_STRING = 0x00000000;
    private static final int MF_SEPARATOR = 0x00000800;

    private static final int ID_TRAY_OPEN = 1001;
    private static final int ID_TRAY_EXIT = 1002;

    private WinDef.HWND appHwnd;

    private interface StdCallWindowProc extends StdCallLibrary.StdCallCallback {
        WinDef.LRESULT callback(WinDef.HWND hwnd, int uMsg, WinDef.WPARAM wParam, WinDef.LPARAM lParam);
    }

    @Structure.FieldOrder({"cbSize", "hWnd", "uID", "uFlags", "uCallbackMessage", "hIcon", "szTip",
            "dwState", "dwStateMask", "szInfo", "uTimeoutOrVersion", "szInfoTitle", "dwInfoFlags", "guidItem", "hBalloonIcon"})
    public static class NOTIFYICONDATAW extends Structure {
        public int cbSize;
        public WinDef.HWND hWnd;
        public int uID;
        public int uFlags;
        public int uCallbackMessage;
        public WinDef.HICON hIcon;
        public char[] szTip = new char[128];
        public int dwState;
        public int dwStateMask;
        public char[] szInfo = new char[256];
        public int uTimeoutOrVersion;
        public char[] szInfoTitle = new char[64];
        public int dwInfoFlags;
        public Guid.GUID guidItem = new Guid.GUID();
        public WinDef.HICON hBalloonIcon;

        public NOTIFYICONDATAW() {
            this.cbSize = size();
        }
    }

    private interface Shell32Ex extends StdCallLibrary {
        Shell32Ex INSTANCE = Native.load("shell32", Shell32Ex.class, W32APIOptions.DEFAULT_OPTIONS);
        boolean Shell_NotifyIconW(int dwMessage, NOTIFYICONDATAW lpData);
    }

    private interface User32Ex extends StdCallLibrary {
        User32Ex INSTANCE = Native.load("user32", User32Ex.class, W32APIOptions.DEFAULT_OPTIONS);

        WinDef.HWND CreateWindowExW(int dwExStyle, WString lpClassName, WString lpWindowName, int dwStyle,
                                    int x, int y, int nWidth, int nHeight, WinDef.HWND hWndParent,
                                    WinDef.HMENU hMenu, WinDef.HINSTANCE hInstance, Pointer lpParam);
        BaseTSD.LONG_PTR SetWindowLongPtrW(WinDef.HWND hWnd, int nIndex, StdCallWindowProc newProc);
        BaseTSD.LONG_PTR SetWindowLongPtrW(WinDef.HWND hWnd, int nIndex, BaseTSD.LONG_PTR newProc);
        WinDef.LRESULT CallWindowProcW(BaseTSD.LONG_PTR lpPrevWndFunc, WinDef.HWND hWnd, int Msg, WinDef.WPARAM wParam, WinDef.LPARAM lParam);
        WinDef.HMENU CreatePopupMenu();
        boolean AppendMenuW(WinDef.HMENU hMenu, int uFlags, int uIDNewItem, WString lpNewItem);
        int TrackPopupMenu(WinDef.HMENU hMenu, int uFlags, int x, int y, int nReserved, WinDef.HWND hWnd, Pointer prcRect);
        boolean DestroyMenu(WinDef.HMENU hMenu);
    }

    private WinDef.HWND msgHwnd;
    private WinDef.HICON trayHicon;
    private BaseTSD.LONG_PTR origProc;
    private StdCallWindowProc msgProc;
    private volatile boolean allowClose = false;
    private volatile boolean iconAdded = false;

    public boolean isAllowClose() {
        return allowClose;
    }

    public void attach(WinDef.HWND appHwnd, String appTitle, String iconRelativePath) {
        try {
            this.appHwnd = appHwnd;
            WinDef.HMODULE hInst = Kernel32.INSTANCE.GetModuleHandle(null);
            msgHwnd = User32Ex.INSTANCE.CreateWindowExW(
                    0, new WString("STATIC"), new WString("TrayHelper"), 0,
                    0, 0, 0, 0, null, null, hInst, null
            );
            if (msgHwnd == null) return;

            msgProc = (h, uMsg, wParam, lParam) -> {
                if (uMsg == WM_TRAYICON) {
                    int ev = lParam.intValue() & 0xFFFF;
                    if (ev == WM_LBUTTONDBLCLK) {
                        restoreWindow();
                    } else if (ev == WM_RBUTTONUP) {
                        showContextMenu(h);
                    }
                    return new WinDef.LRESULT(0);
                }
                return User32Ex.INSTANCE.CallWindowProcW(origProc, h, uMsg, wParam, lParam);
            };
            origProc = User32Ex.INSTANCE.SetWindowLongPtrW(msgHwnd, GWLP_WNDPROC, msgProc);

            Path iconPath = Path.of(iconRelativePath).toAbsolutePath();
            if (Files.exists(iconPath)) {
                trayHicon = new WinDef.HICON(
                        User32.INSTANCE.LoadImage(null, iconPath.toString(), WinUser.IMAGE_ICON, 16, 16, WinUser.LR_LOADFROMFILE)
                );
            }

            NOTIFYICONDATAW nid = new NOTIFYICONDATAW();
            nid.hWnd = msgHwnd;
            nid.uID = 1;
            nid.uFlags = NIF_MESSAGE | NIF_TIP | (trayHicon != null ? NIF_ICON : 0);
            nid.uCallbackMessage = WM_TRAYICON;
            nid.hIcon = trayHicon;

            String tip = appTitle + " (Сервер активен)";
            char[] tipChars = tip.toCharArray();
            System.arraycopy(tipChars, 0, nid.szTip, 0, Math.min(tipChars.length, 127));

            iconAdded = Shell32Ex.INSTANCE.Shell_NotifyIconW(NIM_ADD, nid);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showContextMenu(WinDef.HWND helperHwnd) {
        WinDef.HMENU hMenu = User32Ex.INSTANCE.CreatePopupMenu();
        if (hMenu == null) return;

        try {
            User32Ex.INSTANCE.AppendMenuW(hMenu, MF_STRING, ID_TRAY_OPEN, new WString("Открыть окно"));
            User32Ex.INSTANCE.AppendMenuW(hMenu, MF_SEPARATOR, 0, null);
            User32Ex.INSTANCE.AppendMenuW(hMenu, MF_STRING, ID_TRAY_EXIT, new WString("Выход"));

            WinDef.POINT pt = new WinDef.POINT();
            User32.INSTANCE.GetCursorPos(pt);
            User32.INSTANCE.SetForegroundWindow(helperHwnd);

            int cmd = User32Ex.INSTANCE.TrackPopupMenu(
                    hMenu, TPM_RETURNCMD | TPM_RIGHTBUTTON | TPM_BOTTOMALIGN,
                    pt.x, pt.y, 0, helperHwnd, null
            );

            if (cmd == ID_TRAY_OPEN) {
                restoreWindow();
            } else if (cmd == ID_TRAY_EXIT) {
                requestFullExit();
            }
        } finally {
            User32Ex.INSTANCE.DestroyMenu(hMenu);
        }
    }

    public void restoreWindow() {
        if (Window.shell != null) {
            Window.shell.dispatch(() -> {
                if (Window.shell != null) {
                    Window.shell.showWindow();
                    Window.shell.focusWindow();
                }
            });
        }
    }

    public void requestFullExit() {
        allowClose = true;
        dispose();
        if (appHwnd != null) {
            User32.INSTANCE.PostMessage(appHwnd, 0x0010, new WinDef.WPARAM(0), new WinDef.LPARAM(0));
        }
    }

    public void dispose() {
        if (iconAdded && msgHwnd != null) {
            NOTIFYICONDATAW nid = new NOTIFYICONDATAW();
            nid.hWnd = msgHwnd;
            nid.uID = 1;
            Shell32Ex.INSTANCE.Shell_NotifyIconW(NIM_DELETE, nid);
            iconAdded = false;
        }
        if (msgHwnd != null) {
            if (origProc != null) {
                User32Ex.INSTANCE.SetWindowLongPtrW(msgHwnd, GWLP_WNDPROC, origProc);
                origProc = null;
            }
            User32.INSTANCE.DestroyWindow(msgHwnd);
            msgHwnd = null;
        }
        if (trayHicon != null) {
            User32.INSTANCE.DestroyIcon(trayHicon);
            trayHicon = null;
        }
    }
}

```

---
## File: `src/main/java/org/maven/render/Window.java`
```java
package org.maven.render;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import io.avaje.webview.Webview;
import org.maven.config.Settings;
import org.maven.config.section.Storage;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Windows окно с интерфейсом сервера
 */
public class Window {
    public static Webview shell;
    private final TrayManager trayManager = new TrayManager();


    public void open(Settings settings) {
        String title = settings.ui().window().title();

        shell = Webview.builder()
                .title(title)
                .width(settings.ui().window().width())
                .height(settings.ui().window().height())
                .enableDeveloperTools(settings.ui().window().enableDevMode())
                .build();

        try {
            Path iconPath = Storage.FRONTEND_FILE_APP_ICON.toAbsolutePath();
            if (Files.exists(iconPath)) {
                shell.setIcon(iconPath);
            }

            shell.onCloseRequested(() -> {
                if (trayManager.isAllowClose()) {
                    return true;
                }
                shell.hideWindow();
                return false;
            });

            shell.bind("nativeLoadSettings", (args) -> {
                try {
                    Path path = settings.storage().dirClientSettings();
                    return Files.exists(path) ? Files.readString(path) : "{}";
                } catch (Exception e) {
                    return "{}";
                }
            });

            shell.bind("nativeSaveSettings", (args) -> {
                try {
                    if (args == null || args.isEmpty()) return "false";
                    String cleanJson = args.trim();
                    if (cleanJson.startsWith("[") && cleanJson.endsWith("]")) {
                        cleanJson = new tools.jackson.databind.ObjectMapper().readValue(cleanJson, String.class);
                    }
                    Path path = settings.storage().dirClientSettings();
                    if (path.getParent() != null) Files.createDirectories(path.getParent());
                    Files.writeString(path, cleanJson);
                    return "true";
                } catch (Exception e) {
                    return "false";
                }
            });

            shell.dispatch(() -> {
                long rawPtr = shell.nativeWindowPointer().address();
                WinDef.HWND hwnd = new WinDef.HWND(Pointer.createConstant(rawPtr));
                trayManager.attach(hwnd, title, Storage.FRONTEND_FILE_APP_ICON.toString());
            });

            String url = "http://localhost:" + settings.network().serverPort() + Storage.FRONTEND_DESKTOP_ENTRY_ROUTE;
            shell.navigate(url);
            shell.run();
        } finally {
            trayManager.dispose();
            if (shell != null) {
                try {
                    shell.close();
                } catch (Exception ignored) {
                }
                shell = null;
            }
        }
    }
}

```

---
## File: `src/main/java/org/maven/util/design/writer/Logger.java`
```java
package org.maven.util.design.writer;

import org.maven.config.Settings;

import static org.maven.util.design.writer.WriterConsole.*;
import static org.maven.util.design.writer.WriterFile.*;

/**
 * Единый фасад логирования: дублирует сообщения в консоль (с ANSI-тегами) и в файлы (очищенными от тегов).
 */
public final class Logger {

    private Logger() {}

    /**
     * Записывает обычное информационное сообщение в консоль и system.log
     */
    public static void log(Settings config, String message) {
        if (message == null) return;

        WriterConsole.printLog(message);
        if (config != null)
            saveLogLog(config, message);
    }

    /**
     * Записывает предупреждение в консоль и system.log
     */
    public static void warn(Settings config, String message) {
        if (message == null) return;

        printWarn(message);
        if (config != null) {
            saveLogWarn(config, message);
        }
    }

    /**
     * Записывает ошибку с полным стектрейсом в консоль и error.log
     */
    public static void error(Settings config, Throwable error, String description) {
        if (error == null && description == null) return;

        if (error != null)
            printError(error);
        else
            printWarn(description); // Если исключения нет, но есть описание ошибки

        if (config != null)
            saveLogError(config, error, description);
    }

    /**
     * Удобная перегрузка для ошибок, когда есть только само исключение без доп. текста
     */
    public static void error(Settings config, Throwable error) {
        error(config, error, null);
    }
}

```

---
## File: `src/main/java/org/maven/util/design/writer/TextTemplates.java`
```java
package org.maven.util.design.writer;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;

/** Set of text templates for different sources */
public class TextTemplates {
    public static final String DEFAULT_LINE_SEGMENT = "─";
    public static final int DEFAULT_LINE_LENGTH = 55;

    public static String getLine(String lineSegment, int lineLength) {
        return lineSegment.repeat(lineLength);
    }

    public static String getLine(int lineLength) {
        return DEFAULT_LINE_SEGMENT.repeat(lineLength);
    }

    public static String getLine(String lineSegment) {
        return lineSegment.repeat(DEFAULT_LINE_LENGTH);
    }

    public static String getLine() {
        return DEFAULT_LINE_SEGMENT.repeat(DEFAULT_LINE_LENGTH);
    }

    public static String getAlertMessage(String type, Throwable error, String alertDesc) {
        LocalDateTime clock = LocalDateTime.now();
        int ms = clock.get(ChronoField.MILLI_OF_SECOND);

        // Normalize first argument - type of alert. SB because it is faster than formatter
        StringBuilder alertTextBlock = new StringBuilder();

        // DateTime Stamp
        alertTextBlock
                .append("[")
                .append((type == null || type.isBlank()) ? "MSG" : type)
                .append("] ")
                .append(clock.toLocalDate().toString())
                .append("/")
                .append(clock.toLocalTime().truncatedTo(ChronoUnit.SECONDS))
                .append(".")
                .append(ms / 100)
                .append((ms / 10) % 10)
                .append(ms % 10)
                .append(" : (");

        // Normalize second and third arguments - error name and custom description if exist
        String errorName = (error == null) ? "n/e" : error.getClass().getSimpleName();
        alertTextBlock
                .append(errorName.equals("") ? "error" : errorName)
                .append(")")
                .append((alertDesc == null || alertDesc.isBlank()) ? "" : (" : " + alertDesc));

        // Set additional description for error
        if (error != null) {
            StringWriter sw = new StringWriter();
            error.printStackTrace(new PrintWriter(sw)); // Get full description of error
            alertTextBlock
                    .append(System.lineSeparator())
                    .append("---error_full_description---")
                    .append(System.lineSeparator())
                    .append("+++")
                    .append(System.lineSeparator())
                    .append(sw)
                    .append("+++");
        }

        return alertTextBlock.toString();
    }
}

```

---
## File: `src/main/java/org/maven/util/design/writer/WriterConsole.java`
```java
package org.maven.util.design.writer;


/**
 * TODO: Добавить описание роли элемента.
 */
public class WriterConsole {

    // ================= PRINT (NO) MARKDOWN ===============
    public static void print(String text) {
        System.out.print(text);
    }

    public static void println(String text) {
        System.out.println(text);
    }

    // ============== LINE PATTERN ==============
    public static void printLine(String lineSegment, int lineLength) {
        println(TextTemplates.getLine(lineSegment, lineLength));
    }

    public static void printLine(int lineLength) {
        println(TextTemplates.getLine(lineLength));
    }

    public static void printLine(String lineSegment) {
        println(TextTemplates.getLine(lineSegment));
    }

    public static void printLine() {
        println(TextTemplates.getLine());
    }

    public static void printEmptyLine() {
        System.out.println();
    }

    public static void printEmptyLine(int quantity) {
        for (int i = 0; i < quantity; i++)
            printEmptyLine();
    }

    // ================= ERROR PATTERNS ==============
    public static void printLog(String message) {
        println(TextTemplates.getAlertMessage("LOG", null, message));
    }

    public static void printWarn(String message) {
        println(TextTemplates.getAlertMessage("WRN", null, message));
    }

    public static void printError(Throwable error) {
        println(TextTemplates.getAlertMessage("ERR", error, null));
    }

    public static <T extends Throwable> T printAndGetError(T error) {
        printError(error);
        return error;
    }

    public static <T extends Throwable> void printAndThrowError(T error) throws T {
        printError(error);
        throw error;
    }
}
```

---
## File: `src/main/java/org/maven/util/design/writer/WriterFile.java`
```java
package org.maven.util.design.writer;

import org.maven.config.Settings;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/**
 * Утилита атомарной записи и чтения файлов
 */
public final class WriterFile {

    private WriterFile() {
    }

    /**
     * Атомарно перезаписывает файл текстом (UTF-8) через временный .tmp файл
     */
    public static void writeText(Path filePath, String content) throws IOException {
        if (filePath == null || content == null)
            throw new IllegalArgumentException("Путь и содержимое файла не могут быть null");

        if (filePath.getParent() != null)
            Files.createDirectories(filePath.getParent());

        Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        Files.writeString(tempFile, content, StandardCharsets.UTF_8);
        Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Сохраняет любой объект в JSON-файл с красивыми отступами
     */
    public static void saveJson(Path filePath, Object data, ObjectMapper mapper) throws IOException {
        if (data == null || mapper == null)
            throw new IllegalArgumentException("Данные и ObjectMapper обязательны");

        String json;
        if (data instanceof String str) {
            json = str;
        } else {
            tools.jackson.core.util.DefaultPrettyPrinter printer = new tools.jackson.core.util.DefaultPrettyPrinter();
            printer.indentArraysWith(tools.jackson.core.util.DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
            json = mapper.writer().with(printer).writeValueAsString(data);
        }

        writeText(filePath, json);
    }


    /**
     * Дописывает строку текста в конец файла (используется для логов)
     */
    public static void appendText(Path filePath, String line) throws IOException {
        if (filePath == null || line == null)
            throw new IllegalArgumentException("Путь и строка лога не могут быть null");

        if (filePath.getParent() != null)
            Files.createDirectories(filePath.getParent());

        Files.writeString(
                filePath,
                line + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    // ================= LOG & ERROR PATTERNS ==============
    public static void saveLogLog(Settings config, String message) {
        if (config == null || message == null) return;
        writeAlert(config.storage().dirLogSystem(), TextTemplates.getAlertMessage("LOG", null, message));
    }

    public static void saveLogWarn(Settings config, String message) {
        if (config == null || message == null) return;
        writeAlert(config.storage().dirLogSystem(), TextTemplates.getAlertMessage("WRN", null, message));
    }

    public static void saveLogError(Settings config, Throwable error, String description) {
        if (config == null || (error == null && description == null)) return;

        String alert = TextTemplates.getAlertMessage("ERR", error, description);
        writeAlert(config.storage().dirLogError(), alert);

        if (error != null) {
            java.io.StringWriter sw = new java.io.StringWriter();
            error.printStackTrace(new java.io.PrintWriter(sw));
            try {
                appendText(config.storage().dirLogError(), "ErrorFullDescription:\n" + sw);
            } catch (IOException ignored) {
            }
        }
    }

    private static void writeAlert(Path logPath, String taggedAlert) {
        try {
            appendText(logPath, taggedAlert);
        } catch (IOException e) {
            WriterConsole.printError(e);
        }
    }
}

```

---
## File: `src/main/java/org/maven/util/service/reader/ReaderFile.java`
```java
package org.maven.util.service.reader;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Читает информацию из файлов
 */
public class ReaderFile {

    private ReaderFile() {}

    /**
     * Читает JSON-файл в указанный класс (возвращает null, если файла ещё нет)
     */
    public static <T> T loadJson(Path filePath, Class<T> type, ObjectMapper mapper) throws IOException {
        if (filePath == null || Files.notExists(filePath) || Files.size(filePath) == 0L)
            return null;

        return mapper.readValue(filePath.toFile(), type);
    }

    /**
     * Читает JSON-файл в сложный тип (например, List<String> или Set<String>)
     */
    public static <T> T loadJson(Path filePath, TypeReference<T> typeRef, ObjectMapper mapper) throws IOException {
        if (filePath == null || Files.notExists(filePath) || Files.size(filePath) == 0L)
            return null;

        return mapper.readValue(filePath.toFile(), typeRef);
    }
}

```

---
## File: `src/test/java/org/maven/network/model/ClientSessionTest.java`
```java
package org.maven.network.model;

import io.javalin.websocket.WsContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.maven.config.section.Network;
import org.maven.network.client.format.Session;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Набор модульных тестов для проверки паспорта подключённой сессии (ClientSession).
 * Использует Mockito для имитации сетевого контекста Javalin (WsContext) и сессии Jetty.
 */
public class ClientSessionTest {

    private Network config;
    private WsContext mockWsContext;
    private org.eclipse.jetty.websocket.api.Session mockJettySession;
    private Session clientSession;

    @BeforeEach
    void setUp() throws Exception {
        // Лимит 3 сообщения в секунду для удобной проверки границы спама
        config = new Network(8080, 10, 3, 1, true);

        // Создаём моки (управляемые пустышки) сетевого контекста Javalin и сессии Jetty
        mockWsContext = mock(WsContext.class);
        mockJettySession = mock(org.eclipse.jetty.websocket.api.Session.class);

        // Записываем mockJettySession в final-поле wsContext.session, чтобы работало wsContext.session.isOpen()
        Field sessionField = WsContext.class.getField("session");
        sessionField.setAccessible(true);
        sessionField.set(mockWsContext, mockJettySession);

        // По умолчанию имитируем, что вкладка браузера открыта
        when(mockJettySession.isOpen()).thenReturn(true);

        clientSession = new Session("device-token-123", config, mockWsContext);
    }

    /**
     * ТЕСТ 1: Отрицательный сценарий (Защита конструктора от кривых аргументов).
     * Крайние случаи:
     * 1) deviceToken равен null, пустой строке "" или пробелам "   "
     * 2) config равен null
     * 3) wsContext равен null
     * Приём: assertThrows проверяет выброс IllegalArgumentException.
     */
    @Test
    void invalidConstructorArgumentsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new Session(null, config, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("", config, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("   ", config, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("valid-token", null, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("valid-token", config, null));
    }

    /**
     * ТЕСТ 2: Положительный сценарий (Корректная инициализация полей паспорта).
     * Проверяет сохранение deviceToken и автогенерацию уникального непустого uuid сессии.
     */
    @Test
    void validCreationInitializesFields() {
        assertEquals("device-token-123", clientSession.getDeviceToken());
        assertNotNull(clientSession.getUuid());
        assertFalse(clientSession.getUuid().isBlank());
    }

    /**
     * ТЕСТ 3: Положительный и отрицательный сценарии антифлуда (Порог сообщений в секунду).
     * Крайние случаи:
     * - Граничное значение: 3-е сообщение при лимите 3 проходит (true).
     * - Превышение лимита: 4-е и 5-е сообщения в ту же секунду блокируются (false).
     */
    @Test
    void checkSpamRateBlocksExcessMessagesWithinOneSecond() {
        assertTrue(clientSession.checkSpamRate(), "1-е сообщение должно пройти");
        assertTrue(clientSession.checkSpamRate(), "2-е сообщение должно пройти");
        assertTrue(clientSession.checkSpamRate(), "3-е сообщение (ровно по лимиту) должно пройти");

        assertFalse(clientSession.checkSpamRate(), "4-е сообщение должно считаться спамом");
        assertFalse(clientSession.checkSpamRate(), "5-е сообщение должно считаться спамом");
    }

    /**
     * ТЕСТ 4: Положительный сценарий сброса счётчика антифлуда после паузы.
     * Крайний случай:
     * - После блокировки за спам клиент выжидает > 1000 мс, окно сбрасывается,
     * и следующее сообщение снова проходит (true).
     * Приём: Thread.sleep(1050) имитирует реальную паузу в 1.05 секунды.
     */
    @Test
    void checkSpamRateResetsAfterOneSecondWindow() throws InterruptedException {
        assertTrue(clientSession.checkSpamRate());
        assertTrue(clientSession.checkSpamRate());
        assertTrue(clientSession.checkSpamRate());
        assertFalse(clientSession.checkSpamRate()); // Упёрлись в потолок

        Thread.sleep(1050);

        assertTrue(clientSession.checkSpamRate(), "После паузы > 1 сек счётчик должен сброситься");
    }

    /**
     * ТЕСТ 5: Положительный и отрицательный сценарии отправки сообщений (send).
     * Крайние случаи:
     * 1) Отправка валидного JSON при открытом соединении -> вызывается wsContext.send(...) ровно 1 раз.
     * 2) Передача null при открытом соединении -> игнорируется (send не вызывается).
     * 3) Отправка при закрытой вкладке (isOpen == false) -> в закрытый сокет ничего не отправляется.
     * Приём: Mockito verify(..., times(N)) и verifyNoInteractions(...) проверяют вызовы методов.
     */
    @Test
    void sendRespectsOpenStateAndIgnoresNull() {
        // 1. Положительный сценарий: канал открыт, валидный JSON отправляется
        clientSession.send("{\"event\":\"PING\"}");
        verify(mockWsContext, times(1)).send("{\"event\":\"PING\"}");

        // 2. Крайний случай: null игнорируется
        clientSession.send(null);
        verifyNoMoreInteractions(mockWsContext);

        // 3. Отрицательный сценарий: вкладка закрыта, отправка не происходит
        when(mockJettySession.isOpen()).thenReturn(false);
        clientSession.send("{\"event\":\"AFTER_CLOSE\"}");
        verifyNoMoreInteractions(mockWsContext);
    }

    /**
     * ТЕСТ 6: Положительный и крайний сценарии принудительного закрытия (disconnect).
     * Проверяет, что closeSession() вызывается только когда соединение действительно открыто.
     */
    @Test
    void disconnectClosesOpenSessionSafely() {
        // 1. Положительный: соединение открыто -> closeSession() вызывается 1 раз
        clientSession.disconnect();
        verify(mockWsContext, times(1)).closeSession();

        // 2. Крайний случай: соединение уже закрыто -> повторный disconnect() ничего не делает
        when(mockJettySession.isOpen()).thenReturn(false);
        clientSession.disconnect();
        verifyNoMoreInteractions(mockWsContext);
    }
}

```

---
## File: `src/test/java/org/maven/network/model/PacketTest.java`
```java
package org.maven.network.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.maven.network.client.format.Packet.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Структура тестов:
 * FromServer / FromClient (x2)
 * Отсутствие служебных полей (1). Ожидание: Должна быть ошибка (Киббез)
 * Проверка служебных полей на пустоту, кроме Server: STATUS (3)
 * Наличие важных полей + FromClient: Наличие неважных полей (2 + 1)
 *
 * Проверка обязательных полей:
 * - turnID (Всегда, х1)
 * - event (Всегда, х1)
 * Проверка необязательных полей
 */


/**
 * JUnit тесты для connection/Packet.java
 */
public class PacketTest {
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Тестирование на поступление лишних метаданных от клиента. Ожидание: Никакой реакции
     */
    @Test
    public void validClientExtraField() {
        // Подготовка данных
        String json = """
                {"turnId": 1, "event": "PLAYER_TURN", "payload": "Шаг вперёд", "extraField": 123}
                """;

        // Действие
        FromClient packet = mapper.readValue(json, FromClient.class);

        // Проверка, аналог equals, но для JUnit
        assertEquals(1L, packet.worldVersion());
        assertEquals(FromClient.Event.PLAYER_TURN, packet.event());
        assertEquals("Шаг вперёд", packet.payload());
    }

    /**
     * Тест на ловлю ошибок в сообщении, где нет важных служебных полей
     * @param invalidJson Сломанное сообщение
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "{\"event\": \"PLAYER_TURN\", \"payload\": \"Шаг вперёд\"}",
            "{\"turnId\": 1, \"payload\": \"Шаг вперёд\"}"
    })
    public void invalidClientNoneField(String invalidJson) {
        // Проверка действия на вывод ошибки. Лямбда-выражение без обьявления переменной
        assertThrows(ValueInstantiationException.class, () -> mapper.readValue(invalidJson, FromClient.class));
    }

    /**
     * Тест на ловлю ошибок в сообщении, где нет важных служебных полей
     * @param invalidJson Сломанное сообщение
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "{\"turnId\": 1, \"event\": \"STATUS\", \"payload\": \"UgaBuga\"}",
            "{\"turnId\": 1, \"payload\": \"UgaBuga\", \"status\": \"IDLE\"}",
            "{\"event\": \"STATUS\", \"payload\": \"UgaBuga\", \"status\": \"IDLE\"}"
    })
    public void invalidServerNoneField(String invalidJson) {
        assertThrows(ValueInstantiationException.class, () -> mapper.readValue(invalidJson, FromServer.class));
    }

    /**
     * Тест на ловлю ошибок в сообщении, где нет payload, а он нужен
     * @param event Тип события
     */
    @ParameterizedTest
    @EnumSource(value = FromClient.Event.class, names = {"PLAYER_TURN", "ERROR"})
    public void invalidClientActionNoPayload(FromClient.Event event) {
        String json = String.format("""
                {"turnId": 1, "event": "%s"}
                """, event);

        assertThrows(ValueInstantiationException.class, () -> mapper.readValue(json, FromClient.class));
    }

    /**
     * Тест на успешное прохождение сообщений, где payload не нужен
     * @param event Тип события
     */
    @ParameterizedTest
    @EnumSource(value = FromClient.Event.class, names = {"ACKNOWLEDGMENT", "SYNC_REQUEST"})
    public void validClientActionPayload(FromClient.Event event) {
        String json = String.format("""
                {"turnId": 1, "event": "%s"}
                """, event);

        FromClient packet = mapper.readValue(json, FromClient.class);

        assertNull(packet.payload());
    }

    /**
     * Тест на успешное прохождение сообщений, где payload не нужен
     */
    @Test
    public void validServerActionPayload() {
        String json = "{\"turnId\": 1, \"event\": \"STATUS\", \"status\": \"IDLE\"}";

        FromServer packet = mapper.readValue(json, FromServer.class);

        assertNull(packet.payload());
    }

    /**
     * Тест на правильную сериализацию сообщений с сервера (Проверка на правильное наименование полей и их значений)
     */
    @Test
    public void validServerFactoriesSerialization() {
        FromServer statusPacket = FromServer.status(5L, 1L, new AtomicBoolean(true));
        FromServer errorPacket = FromServer.error(5L, 1L, "Сервер занят",new AtomicBoolean(true));

        String statusJson = mapper.writeValueAsString(statusPacket);
        String errorJson = mapper.writeValueAsString(errorPacket);

        assertTrue(statusJson.contains("\"turnId\":5"));
        assertTrue(statusJson.contains("\"event\":\"STATUS\""));
        assertTrue(statusJson.contains("\"status\":\"BUSY\""));

        assertTrue(errorJson.contains("\"event\":\"ERROR\""));
        assertTrue(errorJson.contains("\"payload\":\"Сервер занят\""));
    }
}

```

---
## File: `src/test/java/org/maven/network/service/ConnectionGuardTest.java`
```java
package org.maven.network.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.maven.config.section.Network;
import org.maven.network.client.access.ConnectionGuard;

import java.util.Arrays;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ConnectionGuardTest {
    private ConnectionGuard guard;

    /** Создается свежий экземпляр с лимитом в 2 устройства перед каждым тестом*/
    @BeforeEach
    void setUp() {
        guard = new ConnectionGuard(new Network(8080, 2, 20, 1, true));
    }

    /** Проверка реакции конструктора на отсутствие настроек*/
    @Test
    void invalidConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new ConnectionGuard(null));
    }

    /** Проверка токена на правильность генерации и допуск неправильных токенов*/
    @Test
    void generateAndAllowToken() {
        String token = guard.generateToken();

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(guard.isAllowed(token));

        assertFalse(guard.isAllowed(null));
        assertFalse(guard.isAllowed(""));
        assertFalse(guard.isAllowed("   "));
        assertFalse(guard.isAllowed("random-invalid-token"));
    }

    /** Проверка поведения системы при превышении лимита токенов*/
    @Test
    void enforceMaxTrustedDevicesLimit() {
        String first = guard.generateToken();
        String second = guard.generateToken();
        String third = guard.generateToken(); // Должен упереться в лимит 2

        assertNotNull(first);
        assertNotNull(second);
        assertNull(third);
        assertEquals(2, guard.getTrustedTokensSnapshot().size());
    }

    /** Проверка возможности удаления токенов*/
    @Test
    void revokeAccess() {
        String token = guard.generateToken();
        assertTrue(guard.isAllowed(token));

        assertTrue(guard.revokeAccess(token));
        assertFalse(guard.isAllowed(token));

        // Повторный отзыв и отзыв пустоты должны возвращать false
        assertFalse(guard.revokeAccess(token));
        assertFalse(guard.revokeAccess(null));
        assertFalse(guard.revokeAccess(""));
    }

    /** Проверка достоверности и иммутабельности списка токенов */
    @Test
    void loadAndSnapshotIsolation() {
        // Передаём список с мусором и превышением лимита (лимит = 2)
        guard.loadTrustedTokens(Arrays.asList("token-1", null, "", "   ", "token-2", "token-3"));

        Set<String> snapshot = guard.getTrustedTokensSnapshot();

        assertEquals(2, snapshot.size());
        assertTrue(snapshot.contains("token-1"));
        assertTrue(snapshot.contains("token-2"));
        assertFalse(snapshot.contains("token-3"));

        // Проверяем, что снимок нельзя изменить извне
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("hacked-token"));
    }

    /** Тест поведения при многопоточной обработке сигналов*/
    @Test
    void concurrentTokenGenerationRespectsLimit() throws InterruptedException {
        int threadsCount = 20;
        java.util.concurrent.CountDownLatch startSignal = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch doneSignal = new java.util.concurrent.CountDownLatch(threadsCount);
        java.util.List<String> issuedTokens = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

        try (java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(threadsCount)) {
            for (int i = 0; i < threadsCount; i++) {
                executor.submit(() -> {
                    try {
                        startSignal.await(); // Все 20 потоков ждут у стартовой черты
                        String token = guard.generateToken();
                        if (token != null) {
                            issuedTokens.add(token);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneSignal.countDown();
                    }
                });
            }

            startSignal.countDown(); // Одновременный выстрел стартового пистолета для всех 20 потоков
            doneSignal.await();      // Ждём, пока все 20 потоков отработают
        }

        assertEquals(2, issuedTokens.size());
        assertEquals(2, guard.getTrustedTokensSnapshot().size());
    }

}
```

---
## File: `src/test/java/utils/calculations/RunTimer.java`
```java
package utils.calculations;

import java.time.Duration;
import java.time.LocalTime;

import static org.maven.util.design.writer.WriterConsole.printLog;

/** Time measurement of method efficiency */
public class RunTimer {
    private static LocalTime lastTimeSample = LocalTime.now();

    // ================ RUN TIMER ================

    /** Set start point of timer */
    public static void setTimer() {
        lastTimeSample = LocalTime.now();
    }

    /** Declare timer result and set new start point */
    public static void setTimerAndDeclare() {
        lastTimeSample = LocalTime.now();
        declareTimer();
    }

    /** Declare timer result */
    public static void declareTimer() {
        LocalTime currentTime = LocalTime.now();
        printLog("Timer: <g>%s<g> between [<m>%s<m>] and [<m>%s<m>]".formatted(
                Duration.between(lastTimeSample, currentTime).toMillis(),
                lastTimeSample, currentTime
        ));
    }
}
```

---
## File: `src/test/java/utils/design/TextTemplatesAdvanced.java`
```java
package utils.design;

import utils.design.markdown.Markdown;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;

/**
 * TODO: Добавить описание роли элемента.
 */
public class TextTemplatesAdvanced {
    private final static String DEFAULT_COLOR = "w";
    private final static String DEFAULT_ERROR_TAG = "<r>";

    /** Returns colored console alert with already processed tags */
    public static String getAlertMessageMD(String colorTag, String type, Throwable error, String alertDesc) {
        LocalDateTime clock = LocalDateTime.now();
        int ms = clock.get(ChronoField.MILLI_OF_SECOND);

        // SB because it is faster than formatter
        StringBuilder alertTextBlock = new StringBuilder();
        StringBuilder textConstructor = new StringBuilder();
        if (colorTag == null || colorTag.isBlank())
            colorTag = DEFAULT_COLOR;

        // Colored header
        textConstructor
                .append("[<")
                .append(colorTag)
                .append(">")
                .append((type == null || type.isBlank()) ? "MSG" : type)
                .append("<")
                .append(colorTag)
                .append(">] ");

        alertTextBlock.append(Markdown.renderTags(textConstructor.toString()));
        textConstructor.setLength(0);

        // DateTime Stamp and error header without ansi codes
        alertTextBlock
                .append(clock.toLocalDate().toString())
                .append("/")
                .append(clock.toLocalTime().truncatedTo(ChronoUnit.SECONDS))
                .append(".")
                .append(ms / 100)
                .append((ms / 10) % 10)
                .append(ms % 10)
                .append(" : (")
                .append(error == null ? "n/e" : error.getClass().getSimpleName().isEmpty() ? "error" : error.getClass().getSimpleName())
                .append(")");

        // alert custom description with ansi codes
        textConstructor.append((alertDesc == null || alertDesc.isBlank()) ? "" : (" : *" + alertDesc + "*"));
        alertTextBlock.append(Markdown.renderTags(textConstructor.toString()));

        // Set additional description for error
        if (error != null) {
            StringWriter sw = new StringWriter();
            error.printStackTrace(new PrintWriter(sw)); // Get full description of error
            alertTextBlock
                    .append(System.lineSeparator())
                    .append(Markdown.renderTags(DEFAULT_ERROR_TAG))
                    .append("---error_full_description---")
                    .append(System.lineSeparator())
                    .append("+++")
                    .append(System.lineSeparator())
                    .append(sw)
                    .append("+++")
                    .append(Markdown.renderTags(DEFAULT_ERROR_TAG));
        }

        return alertTextBlock.toString();
    }


    /**
     * Выводит в консоль блок текста с разделителем и заголовком задачи
     *
     * @param taskNumber    Номер задачи
     * @param taskClassName Название класса в задаче
     */
    public static String getTaskSeparator(int taskNumber, String taskClassName) {
        return String.format("""
                
                ---
                **<g>Task #%d<g>** (Class *%s*):
                
                """, taskNumber, taskClassName);
    }

    /**
     * Парсит заданную строку по настраиваемым тегам, формируя строку таблицы с заданными параметрами ширины столбцов
     *
     * @param input        Строка для парсинга
     * @param separatorTag Набор символов, которые парсер воспринимает как тег
     * @param separatorCol Комбинация символов, которая заменяет тег-сепаратор
     * @param colsSize     Массив с набором размеров для каждого столбца. Не может быть меньше 1, но может быть меньше числа столбцов
     * @return Отформатированная по правилам таблицы строка
     */
    public static String getCols(String input, String separatorTag, String separatorCol, int[] colsSize) {
        if (input == null || input.isEmpty() || colsSize.length < 1)
            return input;

        String[] cols = input.split(separatorTag);

        StringBuilder output = new StringBuilder(input.length() * 2);

        for (int i = 0; i < cols.length; i++) {
            int colSize = colsSize[Math.min(colsSize.length - 1, i)];
            output.append(
                    String.format("%-" + colSize + "s" + separatorCol, cols[i])
            );
        }

        return output.toString();
    }

    /**
     * Парсит заданную строку по настраиваемым тегам, формируя строку таблицы с заданным параметром ширины столбцов
     *
     * @param input        Строка для парсинга
     * @param separatorTag Набор символов, которые парсер воспринимает как тег
     * @param separatorCol Комбинация символов, которая заменяет тег-сепаратор
     * @param colsSize     Фиксированный размер ширины каждого столбца
     * @return Отформатированная по правилам таблицы строка
     */
    public static String getCols(String input, String separatorTag, String separatorCol, int colsSize) {
        return getCols(input, separatorTag, separatorCol, new int[]{colsSize});
    }
}

```

---
## File: `src/test/java/utils/design/WriterConsoleAdvanced.java`
```java
package utils.design;

/**
 * Console printer of markdown templates
 */
public class WriterConsoleAdvanced {

}
```

---
## File: `src/test/java/utils/design/markdown/AnsiCodex.java`
```java
package utils.design.markdown;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.maven.util.design.writer.TextTemplates.getLine;


/**
 * Набор полноценных тегов для использования в тексте
 */
public class AnsiCodex extends Markdown {
    public static final AnsiRule[] TAGS = {
            // Кастомные шаблоны
            new AnsiRule(
                    "---",
                    90 + AnsiRule.SGR_BASE_END + getLine() + AnsiRule.SGR_BASE_START + String.valueOf(AnsiRule.COLOR_FORETEXT_END),
                    AnsiRule.RESET, false
            ),  // Horisontal Rule
            // Discord-like Markdown теги
            new AnsiRule("***", "1;3"),                             // Жирный курсив
            new AnsiRule("**", 1),                                  // Жирный или увеличение яркости
            new AnsiRule("*",  3, 23),                      // Курсив
            new AnsiRule("__", 4, 24),                      // Подчеркивание
            new AnsiRule("||", 8, 28),                      // Спойлер
            new AnsiRule("~~", 9, 29),                      // Зачеркивание
            new AnsiRule("`", 90, AnsiRule.COLOR_BACKTEXT_END),     // Тёмный фон
            // Дополнительные возможности ANSI SGR (Скорей всего не отобразятся)
            new AnsiRule("<0>",   2, 22),                // Блёклый
            new AnsiRule("<$>",   5, 25),                // Мигание, медленное
            new AnsiRule("<$$>",  6, 25),                // Мигание, частое
            new AnsiRule("<->",   7, 27),                // Негатив (фон <-> текст)
            new AnsiRule("<[]>", 51, 54),                // Обрамлённый текст
            new AnsiRule("<()>", 52, 54),                // Окружённый текст
            new AnsiRule("<|>",  53, 55),                // Надчёркнутый текст
            new AnsiRule("<+>",  60, 65),                // Одинарное подчеркивание идеограммы
            new AnsiRule("<++>", 61, 65),                // Двойное подчеркивание идеограммы
            new AnsiRule("</>",  62, 65),                // Одинарное надчеркивание идеограммы
            new AnsiRule("<//>", 63, 65),                // Двойное надчеркивание идеограммы
            new AnsiRule("<'>",  64, 65),                // Обозначение ударения в идеограмме
            // Примитивные цвета текста и фона
            new AnsiRule("<d>", 30, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<dd>", 40, AnsiRule.COLOR_BACKTEXT_END),   // Black
            new AnsiRule("<r>", 31, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<rr>", 41, AnsiRule.COLOR_BACKTEXT_END),   // Red
            new AnsiRule("<g>", 32, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<gg>", 42, AnsiRule.COLOR_BACKTEXT_END),   // Green
            new AnsiRule("<y>", 33, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<yy>", 43, AnsiRule.COLOR_BACKTEXT_END),   // Yellow
            new AnsiRule("<b>", 34, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<bb>", 44, AnsiRule.COLOR_BACKTEXT_END),   // Blue
            new AnsiRule("<m>", 35, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<mm>", 45, AnsiRule.COLOR_BACKTEXT_END),   // Magenta
            new AnsiRule("<c>", 36, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<cc>", 46, AnsiRule.COLOR_BACKTEXT_END),   // Cyan
            new AnsiRule("<w>", 37, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<ww>", 47, AnsiRule.COLOR_BACKTEXT_END),   // White
            // Примитивные яркие цвета текста и фона
            new AnsiRule("<D>", 90, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<DD>", 100, AnsiRule.COLOR_BACKTEXT_END),   // Black
            new AnsiRule("<R>", 91, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<RR>", 101, AnsiRule.COLOR_BACKTEXT_END),   // Red
            new AnsiRule("<G>", 92, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<GG>", 102, AnsiRule.COLOR_BACKTEXT_END),   // Green
            new AnsiRule("<Y>", 93, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<YY>", 103, AnsiRule.COLOR_BACKTEXT_END),   // Yellow
            new AnsiRule("<B>", 94, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<BB>", 104, AnsiRule.COLOR_BACKTEXT_END),   // Blue
            new AnsiRule("<M>", 95, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<MM>", 105, AnsiRule.COLOR_BACKTEXT_END),   // Magenta
            new AnsiRule("<C>", 96, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<CC>", 106, AnsiRule.COLOR_BACKTEXT_END),   // Cyan
            new AnsiRule("<W>", 97, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<WW>", 107, AnsiRule.COLOR_BACKTEXT_END),   // White
            // Особые шрифты (Скорей всего не отобразятся)
            new AnsiRule("<f1>", 11, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f2>", 12, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f3>", 13, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f4>", 14, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f5>", 15, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f6>", 16, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f7>", 17, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f8>", 18, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f9>", 19, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f10>",20, AnsiRule.SPECIAL_FONT_END)
    };

    private static final Pattern RGB_PATTERN = Pattern.compile(
            "<([fb])RGB\\((\\d{1,3}),\\s*(\\d{1,3}),\\s*(\\d{1,3})\\)>(.*?)</\\1RGB\\(\\2,\\s*\\3,\\s*\\4\\)>",
            Pattern.DOTALL
    );

    public static String replaceColorTags(String text) {
        Matcher matcher = RGB_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            boolean isFore = matcher.group(1).equals("f"); // "f" -> текст, "b" -> фон
            int r = Math.clamp(Integer.parseInt(matcher.group(2)), 0, 255);
            int g = Math.clamp(Integer.parseInt(matcher.group(3)), 0, 255);
            int b = Math.clamp(Integer.parseInt(matcher.group(4)), 0, 255);
            String content = matcher.group(5);

            // Формируем открывающий и закрывающий ANSI-теги через твой AnsiRule.getTag()
            String startTag = AnsiRule.getTag((isFore ? "38;2;" : "48;2;") + "%d;%d;%d".formatted(r, g, b));
            String endTag = AnsiRule.getTag(String.valueOf(isFore ? AnsiRule.COLOR_FORETEXT_END : AnsiRule.COLOR_BACKTEXT_END));

            String replacement = startTag + content + endTag;
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public static String stripColorTags(String text) {
        if (text == null) return "";
        return RGB_PATTERN.matcher(text).replaceAll("$5");
    }

}


```

---
## File: `src/test/java/utils/design/markdown/AnsiRule.java`
```java
package utils.design.markdown;

import org.jspecify.annotations.NonNull;

/**
 * Набор ANSI кодировок для формирования тега псевдографики
 *
 * @param tag Ansi-код, который определяет тип форматирования
 * @param ansiStart Типовой открывающий Ansi-код
 * @param ansiEnd   Типовой закрывающий Ansi-код
 * @param isPair    Требует ли тег пару для форматирования текста между. Если нет, это текстовый шаблон
 */
public record AnsiRule(String tag, String ansiStart, String ansiEnd, boolean isPair) {
    public static final String SGR_BASE_START = "\u001B[";
    public static final String SGR_BASE_END = "m";
    public static final String RESET = "0";
    public static final int COLOR_FORETEXT_END = 39;
    public static final int COLOR_BACKTEXT_END = 49;
    public static final int SPECIAL_FONT_END = 10;

    /**
     * Конструктор правила/тега
     *
     * @param tagStart  Как выглядит тег до форматирования
     * @param ansiStart ANSI код тега, который открывает форматирование
     * @param ansiEnd   ANSI код тега, который закрывает форматирование
     */
    public AnsiRule(String tagStart, int ansiStart, int ansiEnd) {
        this(tagStart, String.valueOf(ansiStart), String.valueOf(ansiEnd), true);
    }

    public AnsiRule(String tagStart, int ansiStart) {
        this(tagStart, String.valueOf(ansiStart), RESET, true);
    }

    public AnsiRule(String tagStart, String ansiStart) {
        this(tagStart, ansiStart, RESET, true);
    }

    @Override
    public String toString() {
        return getTag(ansiStart);
    }

    public String getStart() {
        return toString();
    }

    public String getEnd() {
        return getTag(ansiEnd);
    }

    public static String getTag(String tag) {
        return SGR_BASE_START + tag + SGR_BASE_END;
    }
}
```

---
## File: `src/test/java/utils/design/markdown/Markdown.java`
```java
package utils.design.markdown;

import java.util.ArrayList;

/**
 * TODO: Добавить описание роли элемента.
 */
public class Markdown {
    private static final boolean DO_RENDER_TAGS = true;

    /**
     * Парсит текст по системе тегов и рендерит кастомную псевдографику согласно заданным правилам. Отключается флагом FLAG_ANSI_RENDER
     *
     * @param input Текст для форматирования с тегами
     * @return Отформатированный текст с ansi кодами вместо тегов
     */
    public static String renderTags(String input) {
        if (input == null || input.isBlank()) return "";
        if (!DO_RENDER_TAGS) return input;

        input = AnsiCodex.replaceColorTags(input);

        ArrayList<AnsiRule> openRules = new ArrayList<>();                    // Регистратор открытых тегов
        StringBuilder output = new StringBuilder(input.length() * 2); // Выделяем память с запасом, чтобы не тратить ресурс ЦП на операции расширения
        int i = 0;

        while (i < input.length()) {
            boolean isTag = false;
            for (AnsiRule rule : AnsiCodex.TAGS)                   // Сперва цикл ищет подходящие теги или сдвигает символ на шаг вперед по изначальной строке
                if (input.startsWith(rule.tag(), i)) {
                    boolean isOpen = false;                             // Если найден подходящий тег
                    isTag = true;

                    if (rule.isPair())
                        for (AnsiRule openRule : openRules)           // То идет проверка на "открытость" данного тега
                            if (rule.equals(openRule)) {                    // Если тег открыт, то он закрывается и вставляется Ansi завершения форматирования
                                isOpen = true;
                                break;
                            }
                    if (isOpen) {                                       // Если тег открыт, то он закрывается и вставляется Ansi завершения форматирования
                        openRules.remove(rule);
                        output.append(rule.getEnd());
                    } else {                                            // Иначе тег наоборот открывается и вставляется Ansi начала форматирования
                        if (rule.isPair())
                            openRules.add(rule);

                        output.append(rule.getStart());
                    }
                    i += rule.tag().length();                             // Незачем обрабатывать символы, лежащие внутри обработанного тега
                    break;
                }
            if (!isTag)
                output.append(input.charAt(i++));
        }

        return output.toString();
    }
}
```

---
## File: `src/test/java/utils/standalone/ProjectTree.java`
```java
package utils.standalone;

import org.maven.util.design.writer.WriterConsole;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.maven.util.design.writer.WriterConsole.println;

/**
 * Утилита генерации актуального дерева каталогов проекта
 */
public final class ProjectTree {

    private static final Set<String> IGNORED_DIRS = Set.of(
            ".git", ".gitignore", ".idea", "target", "build", "out", "node_modules", ".gradle", ".mvn"
    );

    private ProjectTree() {
    }

    static void main() {
        generate2Console(Path.of("."));
    }

    /**
     * Генерирует дерево каталогов от корня проекта и записывает в указанный файл
     */
    public static void generate2Console(Path rootDir) {
        if (rootDir == null) return;

        List<String> lines = new ArrayList<>();
        lines.add(rootDir.toAbsolutePath().normalize().getFileName() + "/");

        try {
            buildTree(rootDir, "", lines);
            println(String.join(System.lineSeparator(), lines));
        } catch (IOException e) {
            WriterConsole.printError(e);
        }
    }

    private static void buildTree(Path currentDir, String prefix, List<String> lines) throws IOException {
        if (!Files.isDirectory(currentDir)) return;

        List<Path> entries;
        try (Stream<Path> stream = Files.list(currentDir)) {
            entries = stream
                    .filter(p -> !IGNORED_DIRS.contains(p.getFileName().toString()))
                    .sorted(Comparator
                            .comparing((Path p) -> !Files.isDirectory(p))
                            .thenComparing(p -> p.getFileName().toString().toLowerCase()))
                    .toList();
        }

        for (int i = 0; i < entries.size(); i++) {
            Path entry = entries.get(i);
            boolean isLast = (i == entries.size() - 1);
            String connector = isLast ? "└── " : "├── ";
            String name = entry.getFileName().toString() + (Files.isDirectory(entry) ? "/" : "");

            lines.add(prefix + connector + name);

            if (Files.isDirectory(entry)) {
                String nextPrefix = prefix + (isLast ? "    " : "│   ");
                buildTree(entry, nextPrefix, lines);
            }
        }
    }
}
```

