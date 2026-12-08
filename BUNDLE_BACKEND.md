# Backend & Configs: leonardo-c0dex

## Directory Tree
```text
pom.xml
NOTES.md
configs/agents.json
configs/client_settings.json
configs/config.json
configs/ipmirrors.json
configs/trusted_tokens.json
configs/drivers/agents/chatgpt.json
configs/drivers/agents/deepseek.json
configs/drivers/agents/gemini.json
configs/drivers/agents/google_ai.json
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
src/main/java/org/maven/core/state/EntityId.java
src/main/java/org/maven/core/state/World.java
src/main/java/org/maven/network/Metrics.java
src/main/java/org/maven/network/package-info.java
src/main/java/org/maven/network/agents/bridges/Bridge.java
src/main/java/org/maven/network/agents/bridges/api/BridgeHttpApi.java
src/main/java/org/maven/network/agents/bridges/browser/BridgeBrowserTab.java
src/main/java/org/maven/network/agents/bridges/browser/DomScripts.java
src/main/java/org/maven/network/agents/bridges/browser/DriverRegistry.java
src/main/java/org/maven/network/agents/bridges/browser/TabFinder.java
src/main/java/org/maven/network/agents/bridges/local/BridgeLocalNet.java
src/main/java/org/maven/network/agents/flow/AgentRouter.java
src/main/java/org/maven/network/agents/flow/ChatCounter.java
src/main/java/org/maven/network/agents/flow/CooldownTimer.java
src/main/java/org/maven/network/agents/flow/TurnCoordinator.java
src/main/java/org/maven/network/agents/flow/TurnPipeline.java
src/main/java/org/maven/network/agents/format/Prompt.java
src/main/java/org/maven/network/agents/format/Reply.java
src/main/java/org/maven/network/agents/format/ReplyCleaner.java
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
## File: `NOTES.md`
```md
**Стек:**

Язык и платформа - 25 java

Сборщик - Maven

Серверный слой/сеть - Javalin (HTTP + WebSocket) + Jackson (JSON)

Десктопная оболочка - Avaje WebView (Обертка над системным Edge WebView2)

Фронтенд/UI - HTML5/CSS3/Vanilla JS (PWA на Android)

Интеграция с браузером и сеть - Crhome/Edge Extension (Manifest V3) + Tailscale (VPN-туннель для android)

Мы разрабатываем десктопное и мобильное приложение **Leonardo C0dex** (GURPS AI Orchestrator).

### 1. Стек и архитектура
* **Бэкенд:** Java 25, Maven, Javalin 7 (HTTP + WebSocket с шифрованием AES-256-GCM через `PacketCipher`), Jackson 3 (`tools.jackson.databind`), JNA (управление окном и системным треем Windows).
* **Десктопная оболочка:** Avaje WebView (`WebView2`).
* **Фронтенд:** Vanilla JS + HTML5/CSS3 без фреймворков (`data/client/`).
* **Актуальные бандлы кода репозитория:**
    * Бэкенд и конфиги: `https://githubusercontent.com`
    * Фронтенд: `https://githubusercontent.com`

### 2. Жёсткие правила работы (строго соблюдать!)
1. **Сначала согласование, потом код:** перед тем как писать код, кратко согласуй схему/структуру и дождись явного одобрения.
2. **Никаких обрывков и точечных вставок без координат:** выдавай код либо **целиковыми файлами** (если файл компактный), либо **целиковыми методами** с точным указанием имени файла и класса/модуля.
3. **Жёсткий лимит объёма на один ответ:** не больше 1–2 файлов (~120–150 строк кода суммарно за сообщение), чтобы не перегружать чат и браузер.
4. **Никаких магических чисел и хардкода словарей по темам:** все таймауты/лимиты — в конфигах/константах; все ресурсы тем — строго через файловую структуру папок тем.

### 3. Текущее состояние проекта (что уже готово)
* Реализована 3-колоночная оболочка (`desktop`) и адаптив (`mobile`), 5-кнопочная корона оверлеев (Кампании, Кодекс, Настройки, Тактика, Карта мира) с автоматической подгонкой нижней границы над статусбаром агентов.
* Реализован структурированный парсер DOM внешнего браузера (`DomScripts.java` → `{ text, blocks }`), очистка JSON-пакетов в кликабельные теги (`ReplyCleaner.java`), подсветка синтаксиса блоков кода с бейджем языка, рендер ссылок и цитат.
* Реализована нижняя полоса статусов (`chat-status.js` + `TurnCoordinator.java`) с именами ролей в порядке `Рассказчик → Критик → Режиссёр → Механик`, 4-цветной индикацией (`IDLE`, `WORKING`, `SLOW` по настроенному таймауту, `ERROR/DISCONNECTED`), каруселью режимов (`Свободный / Кадр / Раунд / Импульс`) с блокировкой поля ввода при «Импульсе» и полосой присутствия Рассказчика с остановкой анимации при сбое.
* Реализована секция «Графика» (выбор темы с предпросмотром, горизонтальная карусель масштаба шрифтов `rem`, лимит сообщений в чате, тумблер полноэкранного режима с учётом панели задач Windows) с фиксацией изменений по кнопке `✔ Подтвердить`.
* Реализован пульт ИИ-агентов (`agents.html` / `agents-row.js` / `modal-prompt.js`) с автономным режимом Рассказчика (приглушающим субагентов) и мульти-промптами.

### 4. Ближайшие задачи (начинаем с них после подтверждения)
1. **Каскадная система иконок и спрайтов тем:**
   Согласовать и внедрить структуру внутри каждой папки темы (`<theme_id>/palette.css`, `theme.json`, `icons/avatars/<narrator|critic|director|mechanic>`, `icons/others/<theme|sprite|sprite_error>`) по каскаду: **файл в папке темы → текстовый символ в `theme.json` → стоковый дефолт ядра**.
2. **Обнаружение и запуск Microsoft Edge и Mozilla Firefox в режиме CDP (`TabFinder.java` / `BridgeAgentsUi.java`):**
    * Выделять каждому браузеру свободный порт из списка портов CDP, чтобы Edge не конфликтовал с Chrome на порту `9222`.
    * Запускать Firefox с отдельным профилем (`-profile` + `-no-remote`) и поддерживать его опрос без жёсткой зависимости от `/json/version`.
3. **Дальнейший план (после закрытия п. 1–2):**
   Переход к игровому ядру GURPS (`CharacterSheet`, движок бросков `3d6` в `DiceRoller`, оживление листа персонажа слева и лотка дайсов справа).

Прочитай оба бандла по ссылкам выше и подтверди готовность, начиная с **обсуждения и согласования схемы для Задачи 1 (каскадные иконки тем)** — код пока не пиши.

```

---
## File: `configs/agents.json`
```json
{
  "narrator" : {
    "autonomous" : true,
    "allowParallel" : false,
    "primary" : {
      "enabled" : true,
      "name" : "Кусс",
      "accentColor" : "",
      "customAvatar" : "data:image/webp;base64,UklGRrgMAABXRUJQVlA4WAoAAAAgAAAAfwAAfwAASUNDUMgBAAAAAAHIAAAAAAQwAABtbnRyUkdCIFhZWiAH4AABAAEAAAAAAABhY3NwAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAQAA9tYAAQAAAADTLQAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAlkZXNjAAAA8AAAACRyWFlaAAABFAAAABRnWFlaAAABKAAAABRiWFlaAAABPAAAABR3dHB0AAABUAAAABRyVFJDAAABZAAAAChnVFJDAAABZAAAAChiVFJDAAABZAAAAChjcHJ0AAABjAAAADxtbHVjAAAAAAAAAAEAAAAMZW5VUwAAAAgAAAAcAHMAUgBHAEJYWVogAAAAAAAAb6IAADj1AAADkFhZWiAAAAAAAABimQAAt4UAABjaWFlaIAAAAAAAACSgAAAPhAAAts9YWVogAAAAAAAA9tYAAQAAAADTLXBhcmEAAAAAAAQAAAACZmYAAPKnAAANWQAAE9AAAApbAAAAAAAAAABtbHVjAAAAAAAAAAEAAAAMZW5VUwAAACAAAAAcAEcAbwBvAGcAbABlACAASQBuAGMALgAgADIAMAAxADZWUDggygoAAHAsAJ0BKoAAgAA+USSNRKOiIRSLHiw4BQSxgGlwQsZQ30IuDXAe26PmL86D0v+cB1LHoAdLjkMrJP9L4a+OL2bJRuL+q377zb71fjhqBext3R1j/W+gF7T/bP1l5D/s30Nd5995/5vsAfzz+y+rD/i/+nym/U/7P/AL/NP7L6VXsW/bP2QP15OjrNpfvU0NlvmjhquX93L6MyDseL4GODPUERMsa+bnxkZ1zBPA7XVQJlkD1/15+Uf9L97+vI1OwUoIivdY1jLw49G6jhAJwiZxW1KXrFEL1M0VVYZ0q7JLCShjBR15o1DE+4ESRWmrwFI14M3s03+lQdOwvoXWZZhfqGPbr0TfW3mRSQ6UAgsi3z38085fnzYTeJ+fRXHoOVjeSqk7QxfEj2lEgaCEx9fSd0LztQdEfjxl0Bs81+tie3G/Gne+UeIqcUWSzaWTeFojIgiXSBLyGvdAjkU488RWRaTctKnYJjbPfAAA/v3lJ3yezyP74WLHM05ZXaEOpFjjJJbGZJoFr3OWkxVKZ28Y+aJk8tNwUn+VqnsltKbcX5rjpRJefB96BsFI9BiG0xQ9uaDX3euXXodeBHgOilqIXOzhO6QmRTQBVM08FClLjb4uVMlFV+BQ3RBetjYx/quHUc1z8Tl6UJz2ZgxdJ72BTNhML6yfa4yKscTs4TkVZB91GmgTRu6hunRZ5MDzDeSOMhH48l8QbAzKRZsw+AYFgj8x1f0T/c8hfFwr6w81OEcSfwT3oIv4gOZ0TomOC36mC4NmnQioZmIP7vFOu9mGxwD9ZberfB3LsXz3slPH8EeRzR1hxcaLV0mMnq94e9CDaVrgL1xz2sS+qL5/NouSy/i/chFVhjdhExuVQr2sy9NfHbDZc9wK/4TB0avipAt9qWpB1LFFlg9yfzq+NnumJsOEFZBiREjyX0ntefSw4kO7W5EUMmyjymyRxhoAWZMFPE0Wwjnpcp86/QqiNYdfaWNCPxryGAeHKvLU6ExtM2YPX60KQXOEliG3qaVCa9B+doLZG7VnCgo7wW8Kjscf3bqpYbT++oyrCLFmljAJKBaB/I9tmEBErpOcgUu2NaPNUHS/bXw0qYe+Md5dAxxyH+CDsloDcoCy7/zF/c+l9vvP5pkSAApVnzFyfcMNh4oL6H+jXXxKCB4xwyxHUv76D9LyrdEW47K1R/jYbAJG/my9BTs27gybIF5W2x+/oSJjsa7M366J2OTA5ea9YYPMUssOhCW2SMMNnp5gCdzVFhHqOWHIyZa4VkzM3az8O09MAvxbgO4y1PXGLvLb4zoYnA/6goWxqZwJklAJdp/GqHPVZnSXYExsz5/f2T4jy+XGhj6FaEq4cUXYZCnWVOPpt7yX2woPB1YmaBJ2ET2hHC+VkjAOpF30Y6S/MJ8hRfxymvI6n0Ljf2J/soMNXkIfYQucw+i/cVMmxQnZhnvbufK8l5Gj237a5RVFfBWq508d4IlbeoSng5IFxiyWRBkuwMfIQCEOLg6zwawDkIBTe1Wx1AVCQXsYkM98nzaCTeDHmQ/11Rm8ZVHVPhkPIhOW6xLKHNuhak1ZAp3r57kcRfDTqxiS1DQj8A6JVnhCiPPX20CdkOL8phaqaGyUoKmqODvttQZm2PxeEN7NBbIGHPsM2HJgfbbWilGCI0IGvCNPVOKoDsY23jYKNTyXz/Ujok/6DqMjyDfc0aJ0gt+1IZbC2YXvsMOPzJ/fs0wAXJPvwMSjaYELaUXEY4KHi8AONqqM/mNMYoysDEmT3+Ek0KzAWc8Gp0rHm3mKpJpCJQdCdpl4iy8DRDEVq5/a5QG7lUHnWQbzLhNheOy3JH9AAgIie+8/p79C45a70yKaHhkL1CX1ZGfn458NctpzVVq0cXcnOZ5w25Ez075rxdWQ0RmpEeUFNVq8Y8Lbm2nzQ0dowugBR08px9aT+hsvCfIenlsewHrSXwxmLG8A/WdemZaEul0qVQSyIHsASIq01aSBMe0dblcBCwB5kCVvp9HhCZzh5pAWnvbXZsyJ0wWfsIseZqQyspr6vxH/TPGlrYYJjejTKD1fj+8lpWzHrSQSr9iVknDfRo+02tTTvUNv+C9G3fWU1nHfLc4ZH8gVJTMXv7eYEQF2Zu4vpnMTRsPkGckGI6BEwJk3P3IYyQuGxMym7hcg8ac6h5tBeXAH/dK3l+eExpG5qBni5b7xjDnKNqWQe4eahP95iGkbXyK/6u6NedNwFQZojCtMRaN7tcUJEMo21A9mUp0bdzjXcp89BMuInHBrPpUGd0CHXANlyALNEj1IJpmVn/MBikhii8ibHYMXhebp7jhxjMDLZFL+eeXiw95UcuPMiXSG3VHnH3CsEeAhWAb1f0wSBQ9c+Lt+cFLqAzkqJg0+O4Fqpkpvx5/aWmE/020Di8kwoY+UQ8tZrXvPknPDj8Q6Zn7E8RnfncBb50qX7M1PN+yezdjHXc3fiZVJnx6X9fbpRJ5j+wgplQqCft0PZo+Ocbr2dd1CqrYkC68ZHM1ZciVsHi+dov1XKCQS4elLe1OrcKmLROou7d5M85pVp+i4OoI78DzF47Vlp+5Ts7FHk9UzrIt/SfIF5drRHpqqGkIphVwdnRXvge7Uvl47Amx513dpGfTw0sSsgXZZ+wHWXrx1XqNRUU5xOCp2A7BkJ+zwhELY8mMSWc37DjM0aGxlIgPsX7bW3+kVAD22ppm2XI38SeQyQlMMJZekYbKtMOAE5ezWDYjUUcZoMeOfsukGBfe/cVgVy5Sc/znDEzxVki0xu3wPJFfJeEZlKUvvKWCMUVg6eeLKqWjCQNRmkp06HR41bK+tDzlr1dNbj7jvt2MJKCmbqPmK4YUHoNLE54WvI7t5tC8I/8ZR3AOUZHHG5zFBsUqMUPu1E4QN0eyHP6YZLH44WW9/mdONdYHxYmx8dt35eU9EEKTuoq95vgd8wmCUrNSdmkBtM55230asmMf7MFVlduT7HjQhPAHKqHbvr8GBIINjqxIvD2ocI4FxsyhrxvkRjDtUuXrX9aANnCM16vd8av0xZ2iN3YyYeup1cA8A1DF3uyNt9l4Wq45qf+YMyllJvUFD699SDI6UhWIvmol/Tdb6gkXZi8fa+AVT485/ysQS78OkeZ9aClduVTL35xIRe6Haxvgg3QIvmquLt7YSQ85GiHR4FNfPlvFiDFRSlT9lUegW/S6aPIEkaeXtb/jEEABS84bVlNO0i5nj5SQBDnpcEjIjY57TlPdoxJm9mzv31Ef/Xl3NdHZV6AcRTZrkYiGTyRkvf7TL77auHPQVi1GTHSBdsg/afNbohNtyx+fDyXWhqshHiBY7MpU96ZFmwBmZMq9+qKYR+HVAfHI/cW40bGfAqeQ0NrBkfE23yC9oJLVsi978Rt709Byy6L4EYScWqevQXhXBuQrMgT/da4o0qjkGATHwAAggG5IvByF91jGSozMPwgUvvny/szJgZ4CZE3Tn1KfOll2l6XkNmwUN2YD87scSxUN8xQ4zytt31KRXlQsv6dFmtrtiSsqECauuEkWjr5nxiAyajl86ozZt5hetW3vRcZPCDTcLalfixsVMgn+rrOcWQn3KkAkaFY4lZ/fX6fYDFrWQ8PGgojEb1R85818/4McgLsMBlOdX08xGEpWHHSbxu0IPykWd+AkApGG6EMmrJwY/6CVwzvXYlcYwAAAA",
      "protocol" : "BROWSER_TAB",
      "hiddenService" : "gemini",
      "hiddenUrl" : "https://google.com",
      "hiddenStatus" : "NONE",
      "endpoint" : "http://127.0.0.1:9222",
      "model" : "карри рецепт - Поиск в Google",
      "targetUrlPattern" : "https://www.google.com/search",
      "apiEndpoint" : "https://openrouter.ai",
      "apiModel" : "",
      "apiKey" : "",
      "temperature" : 0.7,
      "maxTokens" : 2048,
      "customHeaders" : "",
      "localEndpoint" : "http://127.0.0.1:11434",
      "localModel" : "",
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
      "cooldownSec" : 0,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  },
  "mechanic" : {
    "autonomous" : false,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  },
  "director" : {
    "autonomous" : false,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
      "cooldownSec" : 5,
      "maxMessagesBeforeReset" : 0,
      "systemPrompt" : "",
      "injectPromptOnFirstMsg" : true
    }
  },
  "critic" : {
    "autonomous" : false,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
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
      "turnPrompt" : "",
      "pulsePrompt" : "",
      "timeoutSec" : 90,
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
      "enableFullscreen" : true,
      "enableDevMode" : true
    },
    "defaultTheme" : "tl02-bronze",
    "maxChatDomMessages" : 20,
    "fontScalePercent" : 100
  },
  "logic" : {
    "browserLaunchAttempts" : 6,
    "browserLaunchIntervalMs" : 1200,
    "cdpConnectTimeoutMs" : 5000,
    "cdpEvalTimeoutMs" : 25000,
    "cdpMaxPollSeconds" : 90
  },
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
    "dirAgents" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/configs/agents.json",
    "dirAgentDrivers" : "file:///C:/Users/twi/IdeaProjects/Leonardo_C0dex/configs/drivers/agents/"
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
  "03d7b489-d14c-4283-b772-43eb0a178a16",
  "af7ed906-8569-4876-b318-f9c3b203d20e"
]
```

---
## File: `configs/drivers/agents/chatgpt.json`
```json
{
  "id": "chatgpt",
  "tag": "GPT",
  "name": "ChatGPT",
  "urlPatterns": ["chatgpt.com", "chat.openai.com"],
  "selectors": {
    "input": "#prompt-textarea, div[contenteditable='true']",
    "sendButton": "button[data-testid='send-button'], button[aria-label*='Send']",
    "userContainer": "[data-message-author-role='user']",
    "replyContainer": "[data-message-author-role='assistant']",
    "newChatButton": "a[href='/'], button[data-testid='create-new-chat-button']",
    "exclude": [
      "[data-testid='webpage-citation-pill']",
      "sup"
    ]
  }
}
```

---
## File: `configs/drivers/agents/deepseek.json`
```json
{
  "id": "deepseek",
  "tag": "DEEPSEEK",
  "name": "DeepSeek Chat",
  "urlPatterns": ["chat.deepseek.com"],
  "selectors": {
    "input": "textarea",
    "sendButton": "div[role='button'][aria-disabled='false']",
    "userContainer": "div[class*='fbb737a4'], [data-role='user']",
    "replyContainer": ".ds-markdown",
    "newChatButton": "div[class*='new-chat'], button[aria-label*='New chat']",
    "exclude": [
      ".ds-markdown-cite",
      "sup"
    ]
  }
}
```

---
## File: `configs/drivers/agents/gemini.json`
```json
{
  "id": "gemini",
  "tag": "GEMINI",
  "name": "Google Gemini",
  "urlPatterns": ["gemini.google.com"],
  "selectors": {
    "input": "div[contenteditable='true'][role='textbox'], rich-textarea div[contenteditable='true']",
    "sendButton": "button[aria-label*='Send'], button[aria-label*='Отправить'], button.send-button",
    "userContainer": "user-query, .user-query-container",
    "replyContainer": "message-content",
    "newChatButton": "a[href='/app'], button[aria-label*='New chat'], button[aria-label*='Новый чат']",
    "exclude": [
      "sources-carousel-inline",
      "sup",
      ".response-footer"
    ]
  }
}
```

---
## File: `configs/drivers/agents/google_ai.json`
```json
{
  "id": "google_ai",
  "tag": "GOOGLE",
  "name": "Google AI Mode",
  "urlPatterns": ["google.com/search", "google.ru/search", "google./aimode", "google.ru/aimode"],
  "selectors": {
    "input": "textarea[placeholder*='Задайте'], textarea[placeholder*='Ask'], div[contenteditable='true'], textarea",
    "sendButton": "button[aria-label*='Отправить'], button[aria-label*='Send']",
    "userContainer": "",
    "replyContainer": "div[data-subtree='aimc'], div[data-attrid='wa:/description']",
    "newChatButton": "",
    "exclude": [
      "g-scrolling-carousel",
      "sup"
    ]
  }
}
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
            socketGateway.setConnectListener(turnCoordinator::onClientConnected);

            WebGateway gateway = new WebGateway();
            gateway.start(config, guard, socketGateway, mapper);
            Runtime.getRuntime().addShutdownHook(new Thread(gateway::stop));

            Window window = new Window();
            window.open(config); // Waiting process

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
 * Запись настроек логики и таймаутов взаимодействия с ИИ-агентами
 */
public record Logic(
        int browserLaunchAttempts,
        int browserLaunchIntervalMs,
        int cdpConnectTimeoutMs,
        int cdpEvalTimeoutMs,
        int cdpMaxPollSeconds
) {
    public static final int DEFAULT_BROWSER_LAUNCH_ATTEMPTS = 6;
    public static final int DEFAULT_BROWSER_LAUNCH_INTERVAL_MS = 1200;
    public static final int DEFAULT_CDP_CONNECT_TIMEOUT_MS = 5000;
    public static final int DEFAULT_CDP_EVAL_TIMEOUT_MS = 25000;
    public static final int DEFAULT_CDP_MAX_POLL_SECONDS = 90;

    public Logic {
        if (browserLaunchAttempts <= 0 || browserLaunchAttempts > 30) browserLaunchAttempts = DEFAULT_BROWSER_LAUNCH_ATTEMPTS;
        if (browserLaunchIntervalMs < 200 || browserLaunchIntervalMs > 10000) browserLaunchIntervalMs = DEFAULT_BROWSER_LAUNCH_INTERVAL_MS;
        if (cdpConnectTimeoutMs < 1000 || cdpConnectTimeoutMs > 30000) cdpConnectTimeoutMs = DEFAULT_CDP_CONNECT_TIMEOUT_MS;
        if (cdpEvalTimeoutMs < 3000 || cdpEvalTimeoutMs > 120000) cdpEvalTimeoutMs = DEFAULT_CDP_EVAL_TIMEOUT_MS;
        if (cdpMaxPollSeconds < 10 || cdpMaxPollSeconds > 300) cdpMaxPollSeconds = DEFAULT_CDP_MAX_POLL_SECONDS;
    }

    public static Logic defaults() {
        return new Logic(
                DEFAULT_BROWSER_LAUNCH_ATTEMPTS,
                DEFAULT_BROWSER_LAUNCH_INTERVAL_MS,
                DEFAULT_CDP_CONNECT_TIMEOUT_MS,
                DEFAULT_CDP_EVAL_TIMEOUT_MS,
                DEFAULT_CDP_MAX_POLL_SECONDS
        );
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
public record Storage(
        Path dirDataDef,
        Path dirDataMod,
        Path dirLogSystem,
        Path dirLogError,
        Path dirIpMirrors,
        Path dirClientSettings,
        Path dirAgents,
        Path dirAgentDrivers) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final Path DEFAULT_DATA_DEF = Path.of("data");
    public static final Path DEFAULT_DATA_MOD = Path.of("mods"); // TODO: Потом добавить систему модинга
    public static final Path DEFAULT_IP_MIRRORS_PATH = Path.of("configs/ipmirrors.json");
    public static final Path DEFAULT_CLIENT_CONFIG_DIR = Path.of("configs/client_settings.json");
    public static final Path DEFAULT_AGENTS_DIR = Path.of("configs/agents.json");
    public static final Path DEFAULT_LOG_SYSTEM_PATH = Path.of("logs/system.log");
    public static final Path DEFAULT_LOG_ERROR_PATH = Path.of("logs/errors.log");
    public static final Path DEFAULT_DRIVERS_DIR = Path.of("configs/drivers/agents");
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
        if (dirAgentDrivers == null) dirAgentDrivers = DEFAULT_DRIVERS_DIR;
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
                DEFAULT_AGENTS_DIR,
                DEFAULT_DRIVERS_DIR);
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
 * @param defaultTheme       Тема оформления по умолчанию
 * @param maxChatDomMessages Единый лимит сообщений для основного чата и чата субагентов (минимум 10)
 * @param fontScalePercent   Масштаб всех шрифтов интерфейса в процентах (80..150)
 */
public record Ui(WindowConfig window, String defaultTheme, int maxChatDomMessages, int fontScalePercent) {
    public static final String DEFAULT_THEME = "tl3-medieval";
    public static final int DEFAULT_MAX_CHAT_DOM = 20;
    public static final int MIN_CHAT_DOM = 10;
    public static final int DEFAULT_FONT_SCALE = 100;

    public Ui {
        if (window == null) window = WindowConfig.defaults();
        if (defaultTheme == null || defaultTheme.isBlank()) defaultTheme = DEFAULT_THEME;
        if (maxChatDomMessages < MIN_CHAT_DOM) maxChatDomMessages = DEFAULT_MAX_CHAT_DOM;
        if (fontScalePercent < 80 || fontScalePercent > 150) fontScalePercent = DEFAULT_FONT_SCALE;
    }

    public static Ui defaults() {
        return new Ui(WindowConfig.defaults(), DEFAULT_THEME, DEFAULT_MAX_CHAT_DOM, DEFAULT_FONT_SCALE);
    }

    public record WindowConfig(String title, int width, int height, boolean enableFullscreen, boolean enableDevMode) {
        public static final String DEFAULT_TITLE = "Leonardo C0dex";
        public static final int DEFAULT_MIN_WIDTH = 800;
        public static final int DEFAULT_MIN_HEIGHT = 600;
        public static final boolean DEFAULT_FULLSCREEN = true;
        public static final boolean DEFAULT_DEV_MODE = false;

        public WindowConfig {
            if (title == null || title.isBlank()) title = DEFAULT_TITLE;
            if (width < DEFAULT_MIN_WIDTH) width = DEFAULT_MIN_WIDTH;
            if (height < DEFAULT_MIN_HEIGHT) height = DEFAULT_MIN_HEIGHT;
        }

        public static WindowConfig defaults() {
            return new WindowConfig(DEFAULT_TITLE, DEFAULT_MIN_WIDTH, DEFAULT_MIN_HEIGHT, DEFAULT_FULLSCREEN, DEFAULT_DEV_MODE);
        }
    }
}

```

---
## File: `src/main/java/org/maven/core/state/EntityId.java`
```java
package org.maven.core.state;

/**
 * 53-битный многослойный регистр идентификаторов (совместим с JS Number.MAX_SAFE_INTEGER).
 * Раскладка (сверху вниз):
 * [ 7 бит: Мод (0..127) | 4 бита: Домен (1..15) | 6 бит: Категория (1..63) | 36 бит: Номер сущности ]
 */
public final class EntityId {
    public static final int MOD_BITS      = 7;
    public static final int DOMAIN_BITS   = 4;
    public static final int CATEGORY_BITS = 6;
    public static final int LOCAL_BITS    = 36;

    public static final int CATEGORY_SHIFT = LOCAL_BITS;                     // 36
    public static final int DOMAIN_SHIFT   = CATEGORY_SHIFT + CATEGORY_BITS; // 42
    public static final int MOD_SHIFT      = DOMAIN_SHIFT + DOMAIN_BITS;     // 46

    public static final long LOCAL_MASK    = (1L << LOCAL_BITS) - 1L;        // 0xF_FFFF_FFFFL
    public static final int MAX_CATEGORY   = (1 << CATEGORY_BITS) - 1;       // 63
    public static final int MAX_DOMAIN     = (1 << DOMAIN_BITS) - 1;         // 15
    public static final int MAX_MOD_INDEX  = (1 << MOD_BITS) - 1;            // 127 (0 = базовое ядро)
    public static final long MAX_SAFE_JS   = (1L << 53) - 1L;              // 9_007_199_254_740_991L

    /** Слой 2: Домен подсистемы (1..15) */
    public enum Domain {
        SYSTEM(1),
        WORLD(2),
        ACTOR(3),
        OBJECT(4),
        NARRATIVE(5),
        TACTICAL(6);

        private final int code;
        Domain(int code) { this.code = code; }
        public int code() { return code; }

        public static Domain fromCode(int code) {
            for (Domain d : values()) {
                if (d.code == code) return d;
            }
            return null;
        }
    }

    /** Слой 3: Категории внутри доменов (1..63) */
    public static final class Category {
        private Category() {}
        // SYSTEM (1)
        public static final int SYS_CORE          = 1;
        public static final int SYS_DICE_TRAY     = 2;
        public static final int SYS_AGENT_CHANNEL = 3;
        // WORLD (2)
        public static final int WORLD_GLOBAL      = 1;
        public static final int WORLD_REGION      = 2;
        public static final int WORLD_SECTOR      = 3;
        // ACTOR (3)
        public static final int ACTOR_PLAYER      = 1;
        public static final int ACTOR_NPC         = 2;
        public static final int ACTOR_CREATURE    = 3;
        // OBJECT (4)
        public static final int OBJ_WEAPON        = 1;
        public static final int OBJ_ARMOR         = 2;
        public static final int OBJ_ITEM          = 3;
        // NARRATIVE (5)
        public static final int NAR_QUEST         = 1;
        public static final int NAR_CODEX         = 2;
        // TACTICAL (6)
        public static final int TAC_HEX           = 1;
    }

    // Зарезервированные синглтоны базового ядра (modIndex = 0, localId = 1)
    public static final long SYSTEM_CORE    = pack(0, Domain.SYSTEM, Category.SYS_CORE, 1L);
    public static final long DICE_TRAY      = pack(0, Domain.SYSTEM, Category.SYS_DICE_TRAY, 1L);
    public static final long WORLD_MAIN     = pack(0, Domain.WORLD, Category.WORLD_GLOBAL, 1L);
    public static final long PLAYER_DEFAULT = pack(0, Domain.ACTOR, Category.ACTOR_PLAYER, 1L);

    private EntityId() {}

    public static long pack(int modIndex, Domain domain, int category, long localId) {
        if (modIndex < 0 || modIndex > MAX_MOD_INDEX) {
            throw new IllegalArgumentException("EntityId: Номер мода вне диапазона (0.." + MAX_MOD_INDEX + "): " + modIndex);
        }
        if (domain == null) {
            throw new IllegalArgumentException("EntityId: Домен не может быть null");
        }
        if (category <= 0 || category > MAX_CATEGORY) {
            throw new IllegalArgumentException("EntityId: Категория вне диапазона (1.." + MAX_CATEGORY + "): " + category);
        }
        if (localId <= 0L || localId > LOCAL_MASK) {
            throw new IllegalArgumentException("EntityId: Номер сущности вне диапазона (1.." + LOCAL_MASK + "): " + localId);
        }

        return ((long) modIndex << MOD_SHIFT)
                | ((long) domain.code() << DOMAIN_SHIFT)
                | ((long) category << CATEGORY_SHIFT)
                | localId;
    }

    public static long packCore(Domain domain, int category, long localId) {
        return pack(0, domain, category, localId);
    }

    public static int modIndexOf(long dataId) {
        return (int) ((dataId >>> MOD_SHIFT) & MAX_MOD_INDEX);
    }

    public static Domain domainOf(long dataId) {
        int code = (int) ((dataId >>> DOMAIN_SHIFT) & MAX_DOMAIN);
        return Domain.fromCode(code);
    }

    public static int categoryOf(long dataId) {
        return (int) ((dataId >>> CATEGORY_SHIFT) & MAX_CATEGORY);
    }

    public static long localIdOf(long dataId) {
        return dataId & LOCAL_MASK;
    }

    /**
     * Проверяет, что ID ненулевой (0 = битый пакет), укладывается в 53 бита JS и содержит валидные слои
     */
    public static boolean isValid(long dataId) {
        if (dataId <= 0L || dataId > MAX_SAFE_JS) return false;
        return domainOf(dataId) != null && categoryOf(dataId) > 0 && localIdOf(dataId) > 0L;
    }
}

```

---
## File: `src/main/java/org/maven/core/state/World.java`
```java
package org.maven.core.state;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Данные о текущем мире и генератор многослойных идентификаторов сущностей
 */
public class World {
    private final AtomicLong turnGlobal = new AtomicLong(1L);
    private final ConcurrentHashMap<Long, AtomicLong> idCounters = new ConcurrentHashMap<>();

    public long nextTurn() {
        return turnGlobal.incrementAndGet();
    }

    public long currentTurn() {
        return turnGlobal.get();
    }

    /**
     * Выдаёт следующий уникальный 53-битный dataId (1 — резерв под синглтоны, новые сущности идут с 2)
     */
    public long allocateId(int modIndex, EntityId.Domain domain, int category) {
        long bucketKey = ((long) modIndex << 16) | ((long) domain.code() << 8) | category;
        AtomicLong seq = idCounters.computeIfAbsent(bucketKey, k -> new AtomicLong(1L));
        return EntityId.pack(modIndex, domain, category, seq.incrementAndGet());
    }

    public long allocateCoreId(EntityId.Domain domain, int category) {
        return allocateId(0, domain, category);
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

/*

Принцип наименований классов:
Oneword.java - статический класс, обертка
TwoWords.java - Автономный сервис, который может свободно работать внутри пакета
TreeTextWords - Сервис, который является мостом с другим пакетом ЛИБО внутренней зависимостью, которая только принимает данные внутрь и работает с ними
Контекст имен должен быть понятен из названий пакетов, поэтому, за исключением случаев стокового синтаксиса, классы должны называться как можно компактнее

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



```

---
## File: `src/main/java/org/maven/network/agents/bridges/browser/DomScripts.java`
```java
package org.maven.network.agents.bridges.browser;

import tools.jackson.databind.ObjectMapper;

/**
 * Структурированный сериализатор DOM -> { text, blocks } без строковых костылей
 */
final class DomScripts {
    private DomScripts() {}

    static String buildSerializerFn(DriverRegistry.DriverSpec drv, ObjectMapper mapper) throws Exception {
        String excludeJson = mapper.writeValueAsString(drv.excludeSelectors());
        String userSelJson = mapper.writeValueAsString(drv.userContainerSelector());
        return """
                const extractEmbeddedQuery = (node) => {
                  const h = node.querySelector('[data-ignore-copy]');
                  if (!h) return '';
                  const raw = (h.textContent || '').trim();
                  const firstQ = raw.indexOf('"');
                  const lastQ = raw.lastIndexOf('"');
                  return (firstQ >= 0 && lastQ > firstQ) ? raw.slice(firstQ + 1, lastQ).trim() : '';
                };

                const serializeNode = (node, stripUserBlocks = false) => {
                  const liveEls = Array.from(node.querySelectorAll('*'));
                  const hiddenFlags = liveEls.map(el => {
                    if (el.tagName === 'BR' || el.tagName === 'WBR') return false;
                    const st = window.getComputedStyle(el);
                    return st.display === 'none' || st.visibility === 'hidden' || el.getAttribute('aria-hidden') === 'true';
                  });

                  const clone = node.cloneNode(true);
                  const cloneEls = Array.from(clone.querySelectorAll('*'));
                  for (let i = cloneEls.length - 1; i >= 0; i--) {
                    if (hiddenFlags[i]) cloneEls[i].remove();
                  }

                  const trash = [
                    '[data-ignore-copy]', 'button', 'svg', '[role="button"]', '[role="status"]',
                    '[role="alert"]', '[role="dialog"]', '[aria-live]', 'style', 'script',
                    'nav', 'header', 'footer', 'form', 'textarea', '[contenteditable="true"]',
                    'img', 'video', '[hidden]', ...%s
                  ];
                  if (stripUserBlocks && %s) trash.push(%s);
                  trash.forEach(q => {
                    if (!q) return;
                    try { clone.querySelectorAll(q).forEach(n => n.remove()); } catch (_) {}
                  });

                  const blocks = [];
                  let lastLang = '';
                  const walk = (el, depth = 0) => {
                    if (el.nodeType === 3) return el.textContent.replace(/\\s+/g, ' ');
                    if (el.nodeType !== 1) return '';
                    const tag = el.tagName;

                    if (tag === 'PRE') {
                      const codeEl = el.querySelector('code') || el;
                      const raw = (codeEl.innerText || codeEl.textContent || '')
                        .replace(/\\r\\n/g, '\\n').replace(/\\n{2,}/g, '\\n').replace(/^\\n+|\\n+$/g, '');
                      const lang = lastLang || (codeEl.className.match(/language-([a-zA-Z0-9#+-]+)/) || [])[1] || '';
                      lastLang = '';
                      if (!raw) return '';
                      const idx = blocks.length;
                      blocks.push({ lang, code: raw });
                      return '\\n\\u001F' + idx + '\\u001F\\n';
                    }

                    const kids = () => Array.from(el.childNodes).map(c => walk(c, depth)).join('');

                    if (tag === 'BR') return '\\n';
                    if (tag === 'HR') return '\\n---\\n';
                    if (tag === 'STRONG' || tag === 'B') { const t = kids().trim(); return t ? ' **' + t + '** ' : ''; }
                    if (tag === 'EM' || tag === 'I') { const t = kids().trim(); return t ? ' *' + t + '* ' : ''; }
                    if (tag === 'CODE') { const t = kids().trim(); return t ? ' `' + t + '` ' : ''; }
                    if (tag === 'A') {
                      const href = (el.getAttribute('href') || '').trim();
                      const label = kids().replace(/\\s+/g, ' ').trim();
                      if (!href || href.startsWith('javascript:')) return label;
                      const cleanTitle = label && !label.startsWith('http') ? label : href.replace(/^https?:\\/\\/(www\\.)?/, '').split(/[/?#]/)[0];
                      return ' [' + cleanTitle + '](' + href + ') ';
                    }
                    if (/^H[1-4]$/.test(tag)) {
                      const t = kids().trim();
                      return t ? '\\n\\n' + '#'.repeat(Number(tag[1])) + ' ' + t + '\\n\\n' : '';
                    }
                    if (tag === 'BLOCKQUOTE') {
                      const t = kids().trim();
                      return t ? '\\n' + t.split('\\n').map(l => '> ' + l.trim()).join('\\n') + '\\n' : '';
                    }
                    if (tag === 'UL' || tag === 'OL') {
                      return '\\n' + Array.from(el.children).map(c => walk(c, depth + 1)).join('') + '\\n';
                    }
                    if (tag === 'LI') {
                      const t = kids().trim();
                      return t ? '\\n' + '  '.repeat(Math.max(0, depth - 1)) + '• ' + t + '\\n' : '';
                    }
                    if (tag === 'TR') {
                      const cells = Array.from(el.children).map(td => walk(td, depth).trim()).filter(Boolean);
                      return cells.length ? '| ' + cells.join(' | ') + ' |\\n' : '';
                    }
                    if (tag === 'P') { const t = kids().trim(); return t ? '\\n\\n' + t + '\\n\\n' : ''; }
                    if (tag === 'DIV' || tag === 'SECTION' || tag === 'ARTICLE') {
                      const rawTxt = (el.textContent || '').trim();
                      const nextEl = el.nextElementSibling;
                      const nextIsPre = nextEl && (nextEl.tagName === 'PRE' || nextEl.querySelector('pre'));
                      if (nextIsPre && /^[a-zA-Z0-9#+-]{1,15}$/.test(rawTxt)) { lastLang = rawTxt.toLowerCase(); return ''; }
                      const t = kids();
                      return t.trim() ? t + '\\n' : '';
                    }
                    return kids();
                  };

                  const text = walk(clone).replace(/[ \\t]+\\n/g, '\\n').replace(/\\n{3,}/g, '\\n\\n').trim();
                  return { text, blocks };
                };
                """.formatted(excludeJson, userSelJson, userSelJson);
    }

    static String buildExtractLastJs(DriverRegistry.DriverSpec drv, ObjectMapper mapper) throws Exception {
        String sel = mapper.writeValueAsString(drv.replyContainerSelector());
        return "(() => { const sel = " + sel + "; if (!sel) return ''; const list = document.querySelectorAll(sel); if (!list.length) return ''; "
                + buildSerializerFn(drv, mapper) + " return JSON.stringify(serializeNode(list[list.length - 1], true)); })()";
    }

    static String buildExtractHistoryJs(DriverRegistry.DriverSpec drv, ObjectMapper mapper) throws Exception {
        String userSel = mapper.writeValueAsString(drv.userContainerSelector());
        String aiSel = mapper.writeValueAsString(drv.replyContainerSelector());
        return """
                (() => {
                  const uSel = %s, aSel = %s;
                  if (!aSel) return '[]';
                  %s
                  const items = [];
                  if (uSel) document.querySelectorAll(uSel).forEach(el => items.push({ role: 'player', el }));
                  document.querySelectorAll(aSel).forEach(el => items.push({ role: 'narrator', el }));
                  items.sort((a, b) => (a.el.compareDocumentPosition(b.el) & Node.DOCUMENT_POSITION_FOLLOWING) ? -1 : 1);
                  const out = [];
                  for (const it of items) {
                    if (it.role === 'narrator') {
                      const embQ = extractEmbeddedQuery(it.el);
                      if (embQ) out.push({ role: 'player', text: embQ, blocks: [] });
                      const res = serializeNode(it.el, true);
                      if (res.text || res.blocks.length) out.push({ role: 'narrator', text: res.text, blocks: res.blocks });
                    } else {
                      const res = serializeNode(it.el, false);
                      if (res.text) out.push({ role: 'player', text: res.text, blocks: [] });
                    }
                  }
                  return JSON.stringify(out);
                })()
                """.formatted(userSel, aiSel, buildSerializerFn(drv, mapper));
    }
}

```

---
## File: `src/main/java/org/maven/network/agents/bridges/browser/DriverRegistry.java`
```java
package org.maven.network.agents.bridges.browser;

import org.maven.config.section.Storage;
import org.maven.core.state.EntityId;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Реестр декларативных DOM-драйверов веб-сервисов ИИ (configs/drivers/agents/*.json)
 */
public final class DriverRegistry {

    public record DriverSpec(
            String id, String tag, String name, List<String> urlPatterns,
            String inputSelector, String sendButtonSelector,
            String userContainerSelector, String replyContainerSelector,
            String newChatButtonSelector, List<String> excludeSelectors
    ) {
        public boolean matchesUrl(String url) {
            if (url == null || url.isBlank()) return false;
            String lower = url.toLowerCase();
            return urlPatterns.stream().anyMatch(p -> !p.isBlank() && lower.contains(p.toLowerCase()));
        }
    }

    private DriverRegistry() {}

    public static List<DriverSpec> loadAll(Path modsRootDir, ObjectMapper mapper) {
        Map<String, DriverSpec> drivers = new LinkedHashMap<>();
        scanDir(Storage.DEFAULT_DRIVERS_DIR, mapper, drivers);
        if (modsRootDir != null && Files.isDirectory(modsRootDir)) {
            try (var stream = Files.list(modsRootDir)) {
                stream.filter(Files::isDirectory).sorted().limit(EntityId.MAX_MOD_INDEX)
                        .forEach(modDir -> scanDir(modDir.resolve("drivers/agents"), mapper, drivers));
            } catch (Exception ignored) {}
        }
        return List.copyOf(drivers.values());
    }

    public static DriverSpec findForUrl(String url, Path modsRootDir, ObjectMapper mapper) {
        for (DriverSpec spec : loadAll(modsRootDir, mapper)) {
            if (spec.matchesUrl(url)) return spec;
        }
        return null;
    }

    private static void scanDir(Path dir, ObjectMapper mapper, Map<String, DriverSpec> out) {
        if (dir == null || !Files.isDirectory(dir)) return;
        try (var files = Files.list(dir)) {
            files.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")).sorted().forEach(file -> {
                try {
                    DriverSpec spec = parseDriver(file, mapper);
                    if (spec != null) out.put(spec.id(), spec);
                } catch (Exception e) {
                    WriterConsole.printWarn("[DriverRegistry] Повреждён драйвер " + file.getFileName() + ": " + e.getMessage());
                }
            });
        } catch (Exception ignored) {}
    }

    private static DriverSpec parseDriver(Path file, ObjectMapper mapper) throws Exception {
        JsonNode root = mapper.readTree(file.toFile());
        String id = root.path("id").asString("").trim();
        if (id.isBlank()) return null;

        JsonNode sel = root.path("selectors");
        return new DriverSpec(
                id,
                root.path("tag").asString(id.toUpperCase()).trim(),
                root.path("name").asString(id).trim(),
                readStringList(root.path("urlPatterns")),
                sel.path("input").asString("div[contenteditable='true'], textarea"),
                sel.path("sendButton").asString("button[aria-label*='Send'], button[aria-label*='Отправить']"),
                sel.path("userContainer").asString(""),
                sel.path("replyContainer").asString(""),
                sel.path("newChatButton").asString(""),
                readStringList(sel.path("exclude"))
        );
    }

    private static List<String> readStringList(JsonNode arr) {
        if (!arr.isArray()) return List.of();
        List<String> list = new ArrayList<>();
        for (JsonNode n : arr) {
            String val = n.asString("").trim();
            if (!val.isBlank()) list.add(val);
        }
        return List.copyOf(list);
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
        String turnPrompt = str(cfg, "turnPrompt", "");
        String pulsePrompt = str(cfg, "pulsePrompt", "");
        boolean injectFirst = !Boolean.FALSE.equals(cfg.get("injectPromptOnFirstMsg"));

        String effectiveUserMsg = userMessage;
        boolean isPulse = userMessage.contains("[WORLD PULSE]");
        String extra = ("narrator".equals(roleId) && isPulse) ? pulsePrompt : turnPrompt;
        if (!extra.isBlank()) {
            effectiveUserMsg = "[" + roleId.toUpperCase() + " DIRECTIVE]\n" + extra + "\n\n" + userMessage;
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

```

---
## File: `src/main/java/org/maven/network/agents/flow/TurnPipeline.java`
```java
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
## File: `src/main/java/org/maven/network/agents/format/ReplyCleaner.java`
```java
package org.maven.network.agents.format;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Извлекает структурированные JSON-команды в теги, сохраняя обычные блоки кода отдельно от текста
 */
public final class ReplyCleaner {
    private ReplyCleaner() {}

    public record CodeBlock(String lang, String code) {}
    public record Cleaned(String narrative, List<CodeBlock> codeBlocks, List<Map<String, String>> tags) {}

    public static Cleaned cleanAndExtract(String rawInput, ObjectMapper mapper) {
        if (rawInput == null || rawInput.isBlank()) return new Cleaned("", List.of(), List.of());

        String text = rawInput;
        List<CodeBlock> rawBlocks = new ArrayList<>();

        if (rawInput.startsWith("{") && rawInput.contains("\"blocks\"")) {
            try {
                JsonNode root = mapper.readTree(rawInput);
                if (root.has("text") && root.has("blocks")) {
                    text = root.path("text").asString("");
                    for (JsonNode b : root.path("blocks")) {
                        rawBlocks.add(new CodeBlock(b.path("lang").asString(""), b.path("code").asString("")));
                    }
                }
            } catch (Exception ignored) {}
        }

        List<Map<String, String>> tags = new ArrayList<>();
        List<CodeBlock> keptBlocks = new ArrayList<>();

        // 1. Разделяем блоки из DOM: валидный JSON уходит в теги, обычный код остаётся для отрисовки в рамке
        for (int i = 0; i < rawBlocks.size(); i++) {
            CodeBlock cb = rawBlocks.get(i);
            String trimmedCode = cb.code().trim();
            String token = "\u001F" + i + "\u001F";
            if (isJsonPayload(trimmedCode, mapper)) {
                tags.add(buildTag(trimmedCode, mapper));
                text = text.replace(token, "");
            } else {
                int newIdx = keptBlocks.size();
                keptBlocks.add(cb);
                text = text.replace(token, "\u001F" + newIdx + "\u001F");
            }
        }

        // 2. Извлекаем инлайн-JSON объекты (если модель вернула их прямо в тексте без <pre>)
        StringBuilder narrativeBuf = new StringBuilder();
        int len = text.length();
        int i = 0;
        while (i < len) {
            char c = text.charAt(i);
            if (c == '{') {
                int end = findBalancedEnd(text, i);
                if (end > i) {
                    String candidate = text.substring(i, end + 1);
                    if (isJsonPayload(candidate, mapper)) {
                        tags.add(buildTag(candidate, mapper));
                        i = end + 1;
                        continue;
                    }
                }
            }
            narrativeBuf.append(c);
            i++;
        }

        String cleanNarrative = narrativeBuf.toString()
                .replaceAll("(?im)^```(?:json)?\\s*$", "")
                .replaceAll("(?im)^json\\s*$", "")
                .replaceAll("(?im)^(?:Копировать код|Copy code)\\s*$", "")
                .replaceFirst("^\\s*[^\\p{L}\\p{N}<#*>\\u001F]{1,2}\\s*\\n+", "")
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        return new Cleaned(cleanNarrative, keptBlocks, tags);
    }

    private static boolean isJsonPayload(String s, ObjectMapper mapper) {
        if (!((s.startsWith("{") && s.endsWith("}")) || (s.startsWith("[") && s.endsWith("]")))) return false;
        try {
            JsonNode node = mapper.readTree(s);
            return (node.isObject() && !node.isEmpty()) || (node.isArray() && !node.isEmpty());
        } catch (Exception e) {
            return false;
        }
    }

    private static int findBalancedEnd(String s, int start) {
        int depth = 0;
        boolean inStr = false;
        boolean esc = false;
        for (int idx = start; idx < s.length(); idx++) {
            char ch = s.charAt(idx);
            if (esc) { esc = false; continue; }
            if (ch == '\\') { esc = true; continue; }
            if (ch == '"') { inStr = !inStr; continue; }
            if (!inStr) {
                if (ch == '{') depth++;
                else if (ch == '}') {
                    depth--;
                    if (depth == 0) return idx;
                }
            }
        }
        return -1;
    }

    private static Map<String, String> buildTag(String rawJson, ObjectMapper mapper) {
        try {
            JsonNode node = mapper.readTree(rawJson);
            String label = node.path("type").asString("");
            if (label.isBlank() && node.isObject() && !node.isEmpty()) label = node.propertyNames().iterator().next();
            if (label.isBlank()) label = "JSON";
            String pretty = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
            return Map.of("label", label.toUpperCase(), "detail", pretty);
        } catch (Exception e) {
            return Map.of("label", "JSON", "detail", rawJson);
        }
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
import org.maven.core.state.EntityId;

import java.util.concurrent.atomic.AtomicBoolean;

/** Бланки сообщений для вебсокета */
public interface Packet {

    static void validateArguments(long worldVersion, long dataId, Enum<?> event) {
        if (worldVersion <= 0L)
            throw new IllegalArgumentException("Версия мира не является допустимым числом");
        if (!EntityId.isValid(dataId))
            throw new IllegalArgumentException("Некорректный или битый 53-битный ID объекта: " + dataId);
        if (event == null)
            throw new IllegalArgumentException("Не указан тип события для обработки");
    }

    record FromServer(long worldVersion, long dataId, Event event, Object payload, ServerStatus status) implements Packet {
        public enum Event {ERROR, STATUS, STATE_UPDATE, SNAPSHOT, AGENT_STATE}

        public enum ServerStatus {
            IDLE, BUSY;

            public static ServerStatus fromAtomicBool(AtomicBoolean isBusy) {
                return isBusy.get() ? BUSY : IDLE;
            }
        }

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

    @JsonIgnoreProperties(ignoreUnknown = true)
    record FromClient(long worldVersion, long dataId, Event event, Object payload) implements Packet {
        public enum Event {ERROR, PLAYER_TURN, WORLD_PULSE, SET_PACING, ROLL_COMMIT, ACKNOWLEDGMENT, SYNC_REQUEST}

        public FromClient {
            validateArguments(worldVersion, dataId, event);
            if (payload == null && (event == Event.PLAYER_TURN || event == Event.ERROR))
                throw new IllegalArgumentException("Payload: Поле обязательно к заполнению");
        }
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
                    var modDirs = modStream.filter(Files::isDirectory).sorted().toList();
                    if (modDirs.size() > org.maven.core.state.EntityId.MAX_MOD_INDEX) {
                        org.maven.util.design.writer.WriterConsole.printWarn(
                                "Обнаружено модов: " + modDirs.size() + ". Активны только первые " + org.maven.core.state.EntityId.MAX_MOD_INDEX);
                    }
                    modDirs.stream().limit(org.maven.core.state.EntityId.MAX_MOD_INDEX).forEach(modDir -> {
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
            var discovery = TabFinder.discover(ctx.queryParam("endpoint"), configManager.getSettings().storage().dirDataMod(), mapper);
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
                    old.ui().window().enableFullscreen(),
                    body.path("devMode").asBoolean(old.ui().window().enableDevMode())
            );
            Ui updatedUi = new Ui(updatedWin, old.ui().defaultTheme(), old.ui().maxChatDomMessages(), old.ui().fontScalePercent());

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
import org.maven.config.Settings;
import org.maven.config.section.Storage;
import org.maven.config.section.Ui;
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
            var settings = configManager.getSettings();
            Path clientCfgPath = settings.storage().dirClientSettings();
            Map<String, Object> result = new LinkedHashMap<>();
            if (Files.exists(clientCfgPath)) {
                JsonNode existing = mapper.readTree(clientCfgPath.toFile());
                if (existing.isObject()) {
                    existing.properties().forEach(e -> result.put(e.getKey(), mapper.convertValue(e.getValue(), Object.class)));
                }
            }
            result.put("maxChatDomMessages", settings.ui().maxChatDomMessages());
            result.put("fontScalePercent", settings.ui().fontScalePercent());
            result.put("enableFullscreen", settings.ui().window().enableFullscreen());
            result.put("browserLaunchAttempts", settings.logic().browserLaunchAttempts());
            result.put("browserLaunchIntervalMs", settings.logic().browserLaunchIntervalMs());
            ctx.result(mapper.writeValueAsString(result));
        });

        routes.post("/api/save-graphics", ctx -> {
            ctx.contentType("application/json; charset=utf-8");
            if (!HostGuard.isLocalRequest(ctx.ip())) {
                ctx.status(403).result("{\"ok\":false}");
                return;
            }
            JsonNode body = mapper.readTree(ctx.body());
            Settings old = configManager.getSettings();
            Ui.WindowConfig oldWin = old.ui().window();
            Ui.WindowConfig nextWin = new Ui.WindowConfig(
                    oldWin.title(),
                    oldWin.width(),
                    oldWin.height(),
                    body.path("enableFullscreen").asBoolean(oldWin.enableFullscreen()),
                    oldWin.enableDevMode()
            );
            Ui nextUi = new Ui(
                    nextWin,
                    body.path("defaultTheme").asString(old.ui().defaultTheme()),
                    body.path("maxChatDomMessages").asInt(old.ui().maxChatDomMessages()),
                    body.path("fontScalePercent").asInt(old.ui().fontScalePercent())
            );
            configManager.setSettings(new Settings(nextUi, old.logic(), old.network(), old.storage()));
            configManager.saveSettingsFile();
            ctx.result("{\"ok\":true}");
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
                modStream.filter(Files::isDirectory).sorted().limit(org.maven.core.state.EntityId.MAX_MOD_INDEX)
                        .forEach(modDir -> collectThemesFromDir(modDir.resolve(Storage.FRONTEND_REL_THEMES_DIR), "custom", themesMap, mapper));
            } catch (Exception ignored) {}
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
                String sprite = Files.exists(dir.resolve("sprite.png")) ? Storage.FRONTEND_WEB_THEMES_URL + id + "/sprite.png" : "🛒";
                String errorSprite = Files.exists(dir.resolve("sprite_error.png")) ? Storage.FRONTEND_WEB_THEMES_URL + id + "/sprite_error.png" : "💀";
                Path metaFile = dir.resolve("theme.json");
                if (Files.exists(metaFile)) {
                    try {
                        JsonNode meta = mapper.readTree(metaFile.toFile());
                        name = meta.path("name").asString(name);
                        category = meta.path("category").asString(category);
                        icon = meta.path("icon").asString(icon);
                        sprite = meta.path("sprite").asString(sprite);
                        errorSprite = meta.path("errorSprite").asString(errorSprite);
                    } catch (Exception ignored) {}
                }
                out.put(id, Map.of("id", id, "name", name, "category", category, "icon", icon, "sprite", sprite, "errorSprite", errorSprite));
            });
        } catch (Exception ignored) {}
    }


    private static void handleAvatarRequest(Context ctx, ConfigManager configManager) throws Exception {
        String customPath = ctx.queryParam("customPath");
        if (customPath != null && !customPath.isBlank()) {
            Path file = Path.of(customPath.trim()).toAbsolutePath().normalize();
            if (isAllowedImage(file)) { serveImage(ctx, file); return; }
            ctx.status(404).result("");
            return;
        }
        String theme = sanitize(ctx.queryParam("theme"));
        String role = sanitize(ctx.queryParam("role"));
        String slot = sanitize(ctx.queryParam("slot"));
        if (theme.isEmpty() || role.isEmpty()) { ctx.status(204).result(""); return; }
        Path avatarsDir = configManager.getSettings().storage().dirDataDef()
                .resolve(Storage.FRONTEND_REL_THEMES_DIR).resolve(theme).resolve("avatars").toAbsolutePath().normalize();
        if (Files.isDirectory(avatarsDir)) {
            Path found = findAvatar(avatarsDir, "agent_" + role + "_" + slot);
            if (found == null) found = findAvatar(avatarsDir, "agent_" + role);
            if (found != null) { serveImage(ctx, found); return; }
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
        String mime = lower.endsWith(".svg") ? "image/svg+xml" : lower.endsWith(".webp") ? "image/webp" : (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) ? "image/jpeg" : lower.endsWith(".gif") ? "image/gif" : "image/png";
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
import org.maven.core.state.EntityId;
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
            broadcast(Packet.FromServer.status(worldState.currentTurn(), EntityId.SYSTEM_CORE, isBusy));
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
import org.maven.core.state.EntityId;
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
import java.util.function.Consumer;

/**
 * Шлюз WebSocket-соединений: приём трафика, валидация, расшифровка и передача пакетов в ядро
 */
public class SocketGateway {
    private final SessionRegistry registry;
    private final ConnectionGuard guard;
    private final ObjectMapper mapper;
    private final World worldState;

    private volatile BiConsumer<Session, Packet.FromClient> packetListener;
    private volatile Consumer<Session> connectListener;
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

    public void setConnectListener(Consumer<Session> connectListener) {
        this.connectListener = connectListener;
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
        registry.sendPacket(session, Packet.FromServer.status(worldState.currentTurn(), EntityId.SYSTEM_CORE, registry.busyFlag()));

        Consumer<Session> onConnectCb = this.connectListener;
        if (onConnectCb != null) onConnectCb.accept(session);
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

    public void onClose(WsCloseContext ctx) { registry.remove(ctx.sessionId()); }
    public void onError(WsErrorContext ctx) { registry.remove(ctx.sessionId()); }

    private void sendError(Session session, String reason) {
        registry.sendPacket(session, Packet.FromServer.error(worldState.currentTurn(), EntityId.SYSTEM_CORE, reason, registry.busyFlag()));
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

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import io.avaje.webview.Webview;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.config.section.Storage;
import org.maven.config.section.Ui;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;

public class Window {
    public static Webview shell;
    private final TrayManager trayManager = new TrayManager();

    private interface User32Ex extends StdCallLibrary {
        User32Ex INSTANCE = Native.load("user32", User32Ex.class, W32APIOptions.DEFAULT_OPTIONS);
        boolean SystemParametersInfoW(int uiAction, int uiParam, WinDef.RECT pvParam, int fWinIni);
        int GetDpiForWindow(WinDef.HWND hwnd);
        boolean SetWindowPos(WinDef.HWND hWnd, WinDef.HWND hWndInsertAfter, int X, int Y, int cx, int cy, int uFlags);
    }

    private void applyWorkAreaBounds(WinDef.HWND hwnd, WinDef.RECT workArea, boolean fs, int customW, int customH) {
        if (hwnd == null) return;
        int dpi = User32Ex.INSTANCE.GetDpiForWindow(hwnd);
        double scale = dpi > 0 ? (dpi / 96.0) : 1.0;

        int physMaxW = workArea.right - workArea.left;
        int physMaxH = workArea.bottom - workArea.top;
        int targetW = fs ? physMaxW : Math.min((int) Math.round(customW * scale), physMaxW);
        int targetH = fs ? physMaxH : Math.min((int) Math.round(customH * scale), physMaxH);
        int targetX = fs ? workArea.left : workArea.left + Math.max(0, (physMaxW - targetW) / 2);
        int targetY = fs ? workArea.top : workArea.top + Math.max(0, (physMaxH - targetH) / 2);

        User32Ex.INSTANCE.SetWindowPos(hwnd, null, targetX, targetY, targetW, targetH, 0x0004 | 0x0040);
    }

    public void open(ConfigManager configManager) {
        Settings settings = configManager.getSettings();
        String title = settings.ui().window().title();

        WinDef.RECT workArea = new WinDef.RECT();
        User32Ex.INSTANCE.SystemParametersInfoW(0x0030, 0, workArea, 0);
        int maxW = Math.max(800, workArea.right - workArea.left);
        int maxH = Math.max(600, workArea.bottom - workArea.top);

        boolean fs = settings.ui().window().enableFullscreen();
        int initW = fs ? maxW : Math.max(800, Math.min(settings.ui().window().width(), maxW));
        int initH = fs ? maxH : Math.max(600, Math.min(settings.ui().window().height(), maxH));

        shell = Webview.builder()
                .title(title)
                .width(initW)
                .height(initH)
                .enableDeveloperTools(settings.ui().window().enableDevMode())
                .build();

        final WinDef.HWND[] hwndRef = new WinDef.HWND[1];

        try {
            Path iconPath = Storage.FRONTEND_FILE_APP_ICON.toAbsolutePath();
            if (Files.exists(iconPath)) shell.setIcon(iconPath);

            shell.onCloseRequested(() -> {
                if (trayManager.isAllowClose()) return true;
                shell.hideWindow();
                return false;
            });

            shell.bind("nativeExitApp", (args) -> { trayManager.requestFullExit(); return "true"; });

            shell.bind("nativeSetFullscreen", (args) -> {
                boolean nextFs = args != null && args.contains("true");
                Settings cur = configManager.getSettings();
                Ui.WindowConfig nextWin = new Ui.WindowConfig(cur.ui().window().title(), cur.ui().window().width(), cur.ui().window().height(), nextFs, cur.ui().window().enableDevMode());
                configManager.setSettings(new Settings(new Ui(nextWin, cur.ui().defaultTheme(), cur.ui().maxChatDomMessages(), cur.ui().fontScalePercent()), cur.logic(), cur.network(), cur.storage()));
                configManager.saveSettingsFile();
                shell.dispatch(() -> applyWorkAreaBounds(hwndRef[0], workArea, nextFs, nextWin.width(), nextWin.height()));
                return "true";
            });

            shell.bind("nativeSaveWindowBounds", (args) -> {
                try {
                    Settings cur = configManager.getSettings();
                    if (cur.ui().window().enableFullscreen()) return "ignored";
                    ObjectMapper mapper = new ObjectMapper();
                    String clean = args.trim().startsWith("[") ? mapper.readValue(args.trim(), String.class) : args.trim();
                    JsonNode node = mapper.readTree(clean);
                    int rawW = node.path("width").asInt(initW);
                    int rawH = node.path("height").asInt(initH);
                    int w = Math.max(800, Math.min(rawW, maxW));
                    int h = Math.max(600, Math.min(rawH, maxH));

                    Ui.WindowConfig nextWin = new Ui.WindowConfig(cur.ui().window().title(), w, h, false, cur.ui().window().enableDevMode());
                    configManager.setSettings(new Settings(new Ui(nextWin, cur.ui().defaultTheme(), cur.ui().maxChatDomMessages(), cur.ui().fontScalePercent()), cur.logic(), cur.network(), cur.storage()));
                    configManager.saveSettingsFile();
                    if (w != rawW || h != rawH) shell.dispatch(() -> shell.setSize(w, h));
                    return "true";
                } catch (Exception e) { return "false"; }
            });

            shell.bind("nativeLoadSettings", (args) -> {
                try {
                    Path path = settings.storage().dirClientSettings();
                    return Files.exists(path) ? Files.readString(path) : "{}";
                } catch (Exception e) { return "{}"; }
            });

            shell.bind("nativeSaveSettings", (args) -> {
                try {
                    if (args == null || args.isEmpty()) return "false";
                    String cleanJson = args.trim().startsWith("[") ? new ObjectMapper().readValue(args.trim(), String.class) : args.trim();
                    Path path = settings.storage().dirClientSettings();
                    if (path.getParent() != null) Files.createDirectories(path.getParent());
                    Files.writeString(path, cleanJson);
                    return "true";
                } catch (Exception e) { return "false"; }
            });

            shell.dispatch(() -> {
                long rawPtr = shell.nativeWindowPointer().address();
                hwndRef[0] = new WinDef.HWND(Pointer.createConstant(rawPtr));
                trayManager.attach(hwndRef[0], title, Storage.FRONTEND_FILE_APP_ICON.toString());
                applyWorkAreaBounds(hwndRef[0], workArea, fs, initW, initH);
            });

            shell.navigate("http://localhost:" + settings.network().serverPort() + Storage.FRONTEND_DESKTOP_ENTRY_ROUTE);
            shell.run();
        } finally {
            trayManager.dispose();
            if (shell != null) { try { shell.close(); } catch (Exception ignored) {} shell = null; }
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

