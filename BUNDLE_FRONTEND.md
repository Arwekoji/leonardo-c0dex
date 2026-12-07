# Frontend (data/client): leonardo-c0dex

## Directory Tree
```text
data/client/_shared/core/network/crypto.js
data/client/_shared/core/network/network.js
data/client/_shared/core/storage/data-store.js
data/client/_shared/core/storage/entity-id.js
data/client/_shared/core/storage/file-bridge.js
data/client/_shared/core/systems/buttons.js
data/client/_shared/core/systems/theme-loader.js
data/client/_shared/styles/base.css
data/client/_shared/themes/dojo-joke/palette.css
data/client/_shared/themes/tl01-stone/palette.css
data/client/_shared/themes/tl02-bronze/palette.css
data/client/_shared/themes/tl03-medieval/palette.css
data/client/_shared/themes/tl04-windage/palette.css
data/client/_shared/themes/tl05-industrial/palette.css
data/client/_shared/themes/tl06-mechanic/palette.css
data/client/_shared/themes/tl07-atomic/palette.css
data/client/_shared/themes/tl08-digital/palette.css
data/client/_shared/themes/tl09-nanotech/palette.css
data/client/_shared/themes/tl10-cyberpunk/palette.css
data/client/_shared/themes/tl11-exotic/palette.css
data/client/_shared/themes/tl12-fantasy/palette.css
data/client/app/desktop/desktop.css
data/client/app/desktop/desktop.js
data/client/app/desktop/index.html
data/client/app/mobile/index.html
data/client/app/mobile/mobile.css
data/client/app/mobile/mobile.js
data/client/pages/central/campaigns/campaigns.html
data/client/pages/central/chat/chat-history.js
data/client/pages/central/chat/chat-status.js
data/client/pages/central/chat/chat.css
data/client/pages/central/chat/chat.html
data/client/pages/central/codex/codex.html
data/client/pages/central/settings/settings-desktop.html
data/client/pages/central/settings/settings-mobile.html
data/client/pages/central/settings/settings.css
data/client/pages/central/tactics/tactics.html
data/client/pages/central/worldmap/worldmap.html
data/client/pages/left/character-sheet/character.css
data/client/pages/left/character-sheet/character.html
data/client/pages/right/dice-tray/dice-tray.css
data/client/pages/right/dice-tray/dice-tray.html
data/client/pages/right/dice-tray/dice-tray.js
data/client/pages/shifter/search/dock.css
data/client/pages/shifter/search/dock.html
data/client/widgets/settings/agents/agents-row.js
data/client/widgets/settings/agents/agents-store.js
data/client/widgets/settings/agents/agents.css
data/client/widgets/settings/agents/agents.html
data/client/widgets/settings/agents/agents.js
data/client/widgets/settings/agents/modals/modal-api.js
data/client/widgets/settings/agents/modals/modal-identity.js
data/client/widgets/settings/agents/modals/modal-prompt.js
data/client/widgets/settings/agents/modals/modals.css
data/client/widgets/settings/agents/modes/mode-api.js
data/client/widgets/settings/agents/modes/mode-browser.js
data/client/widgets/settings/agents/modes/mode-hidden.js
data/client/widgets/settings/agents/modes/mode-local.js
data/client/widgets/settings/agents/modes/modes.css
data/client/widgets/settings/graphics/graphics.js
data/client/widgets/settings/host/host.js
```

---
## File: `data/client/_shared/core/network/crypto.js`
```js
/**
 * Криптографический модуль клиента (зеркало Java PacketCipher.java).
 * Использует SHA-256 для генерации публичного tokenId и AES-256-GCM для шифрования пакетов.
 */
const CoreCrypto = (() => {
    const encoder = new TextEncoder();
    const decoder = new TextDecoder();

    async function sha256Buffer(text) {
        return await crypto.subtle.digest('SHA-256', encoder.encode(text));
    }

    async function deriveAesKey(rawToken) {
        const keyMaterial = await sha256Buffer(rawToken);
        return await crypto.subtle.importKey(
            'raw',
            keyMaterial,
            { name: 'AES-GCM' },
            false,
            ['encrypt', 'decrypt']
        );
    }

    function arrayBufferToBase64(buffer) {
        const bytes = new Uint8Array(buffer);
        let binary = '';
        for (let i = 0; i < bytes.byteLength; i++) {
            binary += String.fromCharCode(bytes[i]);
        }
        return btoa(binary);
    }

    function base64ToUint8Array(base64) {
        const binary = atob(base64);
        const bytes = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
            bytes[i] = binary.charCodeAt(i);
        }
        return bytes;
    }

    return {
        /**
         * Вычисляет публичный 16-символьный ID токена для безопасной передачи в URL
         */
        async getTokenId(rawToken) {
            const hashBuffer = await sha256Buffer(rawToken);
            const hashArray = Array.from(new Uint8Array(hashBuffer));
            const hex = hashArray.map(b => b.toString(16).padStart(2, '0')).join('');
            return hex.substring(0, 16);
        },

        /**
         * Шифрует JSON-строку в формат Base64(IV [12 байт] + CipherText + GCM Tag)
         */
        async encrypt(plainText, rawToken) {
            const key = await deriveAesKey(rawToken);
            const iv = crypto.getRandomValues(new Uint8Array(12));
            const encrypted = await crypto.subtle.encrypt(
                { name: 'AES-GCM', iv: iv, tagLength: 128 },
                key,
                encoder.encode(plainText)
            );

            const combined = new Uint8Array(iv.byteLength + encrypted.byteLength);
            combined.set(iv, 0);
            combined.set(new Uint8Array(encrypted), iv.byteLength);
            return arrayBufferToBase64(combined.buffer);
        },

        /**
         * Расшифровывает входящий Base64-пакет от сервера
         */
        async decrypt(base64Payload, rawToken) {
            const key = await deriveAesKey(rawToken);
            const combined = base64ToUint8Array(base64Payload);
            const iv = combined.slice(0, 12);
            const cipherText = combined.slice(12);

            const decrypted = await crypto.subtle.decrypt(
                { name: 'AES-GCM', iv: iv, tagLength: 128 },
                key,
                cipherText
            );
            return decoder.decode(decrypted);
        }
    };
})();

```

---
## File: `data/client/_shared/core/network/network.js`
```js
/**
 * Сетевой транспорт клиента (WebSocket + протокол Packet).
 * Опирается на CoreCrypto, FileBridge и DataStore.
 */
const CoreNetwork = (() => {
    let ws = null;
    let accessToken = null;
    let serverHost = window.location.host;
    let encryptionEnabled = true;
    let localWorldVersion = 0;
    let onPacketCallback = null;
    let onStatusCallback = null;
    let manualClose = false;
    let reconnectTimer = null;

    async function resolveStartupConfig() {
        const cfg = await FileBridge.loadClientSettings();

        // Переопределение через URL (?token=...) если передано
        const params = new URLSearchParams(window.location.search);
        const urlToken = params.get('token');
        if (urlToken) {
            cfg.token = urlToken.trim();
            await FileBridge.saveClientSettings(cfg);
            window.history.replaceState({}, document.title, window.location.pathname);
        }

        // Только если нигде нет ключа — спрашиваем вручную
        if (!cfg.token) {
            const entered = prompt('Введите ключ доступа (токен), выданный хостом сервера:');
            if (entered && entered.trim()) {
                cfg.token = entered.trim();
                await FileBridge.saveClientSettings(cfg);
            }
        }

        DataStore.setNetConfig(cfg);
        return cfg;
    }

    function notifyStatus(state, text) {
        DataStore.setNetStatus({ state, text });
        if (onStatusCallback) onStatusCallback(state, text);
    }

    function clearReconnectTimer() {
        if (reconnectTimer) {
            clearTimeout(reconnectTimer);
            reconnectTimer = null;
        }
    }

    async function openSocket() {
        clearReconnectTimer();

        if (!accessToken) {
            notifyStatus('DISCONNECTED', 'Нет ключа доступа');
            return;
        }

        const tokenId = await CoreCrypto.getTokenId(accessToken);
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUrl = `${protocol}//${serverHost}/ws?token=${tokenId}`;

        notifyStatus('CONNECTING', 'Подключение к серверу...');
        const currentSocket = new WebSocket(wsUrl);
        ws = currentSocket;

        currentSocket.onopen = () => {
            if (ws !== currentSocket) return;
            notifyStatus('CONNECTED', 'Подключено');
        };

        currentSocket.onmessage = async (event) => {
            if (ws !== currentSocket) return;
            try {
                if (encryptionEnabled && typeof event.data === 'string' && event.data.trim().startsWith('{')) {
                    throw new Error('SERVER_ENCRYPTION_DISABLED');
                }

                const rawJson = encryptionEnabled
                    ? await CoreCrypto.decrypt(event.data, accessToken)
                    : event.data;

                const packet = JSON.parse(rawJson);

                if (typeof packet.worldVersion === 'number' && packet.worldVersion > localWorldVersion) {
                    localWorldVersion = packet.worldVersion;
                }

                if (onPacketCallback) onPacketCallback(packet);
            } catch (err) {
                console.error('[CoreNetwork] Ошибка шифрования/пакета:', err);
                const oldWs = ws;
                ws = null;
                try { oldWs.close(); } catch (_) {}
                notifyStatus('CRYPTO_ERROR', 'Режим шифрования не совпадает с сервером');
            }
        };

        currentSocket.onclose = (event) => {
            // Игнорируем закрытие старого, уже заменённого сокета!
            if (ws !== currentSocket) return;

            if (event.reason === 'Unauthorized' || event.code === 1008) {
                notifyStatus('UNAUTHORIZED', 'Ключ отклонён сервером');
            } else {
                notifyStatus('DISCONNECTED', 'Переподключение через 3с...');
                reconnectTimer = setTimeout(() => { openSocket(); }, 3000);
            }
        };

        currentSocket.onerror = (err) => {
            if (ws !== currentSocket) return;
            console.error('[CoreNetwork] Сетевая ошибка:', err);
            notifyStatus('ERROR', 'Ошибка сети');
        };
    }

    return {
        async connect({ onPacket, onStatus } = {}) {
            onPacketCallback = onPacket;
            onStatusCallback = onStatus;

            const cfg = await resolveStartupConfig();
            accessToken = cfg.token;
            encryptionEnabled = cfg.encryption;
            serverHost = cfg.serverIp && cfg.serverPort
                ? `${cfg.serverIp}:${cfg.serverPort}`
                : window.location.host;

            await openSocket();
        },

        async reconnect({ token, serverIp, serverPort, encryption } = {}) {
            clearReconnectTimer();

            if (typeof token === 'string') accessToken = token.trim();
            if (typeof encryption === 'boolean') encryptionEnabled = encryption;
            if (serverIp && serverPort) {
                serverHost = `${serverIp.trim()}:${String(serverPort).trim()}`;
            }

            const oldWs = ws;
            ws = null; // Сразу отвязываем старый сокет до вызова close()
            if (oldWs) {
                try { oldWs.close(); } catch (_) {}
            }

            await openSocket();
        },

        async send(event, payload = '', dataId = EntityId.SYSTEM_CORE) {
            if (!ws || ws.readyState !== WebSocket.OPEN) {
                console.warn('[CoreNetwork] Сокет не готов к отправке:', event);
                return false;
            }

            if (!EntityId.isValid(dataId)) {
                console.error('[CoreNetwork] Попытка отправить пакет с битым dataId:', dataId, event);
                return false;
            }

            const packet = {
                worldVersion: localWorldVersion > 0 ? localWorldVersion : 1,
                dataId: dataId,
                event: event,
                payload: typeof payload === 'string' ? payload : JSON.stringify(payload)
            };

            const jsonStr = JSON.stringify(packet);
            const wireData = encryptionEnabled
                ? await CoreCrypto.encrypt(jsonStr, accessToken)
                : jsonStr;

            ws.send(wireData);
            return true;
        },

        getToken() {
            return accessToken;
        }
    };
})();

```

---
## File: `data/client/_shared/core/storage/data-store.js`
```js
/**
 * Единое реактивное хранилище состояния клиента (Desktop и Mobile).
 * Не зависит от HTML-разметки: уведомляет подписчиков через шину событий.
 */
const DataStore = (() => {
    const state = {
        isServerHost: typeof FileBridge !== 'undefined' ? FileBridge.isServerHost() : false,
        netStatus: { state: 'DISCONNECTED', text: 'Ожидание сети' },
        netConfig: {
            token: '',
            serverIp: window.location.hostname || '127.0.0.1',
            serverPort: window.location.port || '8080',
            encryption: true,
            devMode: false
        },
        serverInfo: {
            localIp: '—',
            extIp: '—',
            port: '—',
            tokens: []
        },
        themes: [],
        activeThemeId: typeof FileBridge !== 'undefined' ? FileBridge.loadSavedThemeId() : 'tl3-medieval',
        activeCharacterId: typeof EntityId !== 'undefined' ? EntityId.PLAYER_DEFAULT : 0,
        pacingMode: 'FREE_ROAM',
        accumulatedRolls: []
    };

    const listeners = new Map();

    function on(event, handler) {
        if (!listeners.has(event)) {
            listeners.set(event, new Set());
        }
        listeners.get(event).add(handler);
        return () => off(event, handler);
    }

    function off(event, handler) {
        if (listeners.has(event)) {
            listeners.get(event).delete(handler);
        }
    }

    function emit(event, payload) {
        if (!listeners.has(event)) return;
        listeners.get(event).forEach(fn => {
            try {
                fn(payload, state);
            } catch (err) {
                console.error(`[DataStore] Ошибка в подписчике "${event}":`, err);
            }
        });
    }

    function setNetStatus(statusObj) {
        state.netStatus = statusObj;
        emit('net:status', state.netStatus);
    }

    function setNetConfig(cfg) {
        state.netConfig = { ...state.netConfig, ...cfg };
        emit('net:config', state.netConfig);
    }

    function setServerInfo(info) {
        state.serverInfo = { ...state.serverInfo, ...info };
        emit('net:serverInfo', state.serverInfo);
    }

    function setThemes(list) {
        state.themes = Array.isArray(list) ? list : [];
        emit('themes:loaded', state.themes);
    }

    function setActiveTheme(themeId) {
        state.activeThemeId = themeId;
        if (typeof FileBridge !== 'undefined') {
            FileBridge.saveThemeId(themeId);
        }
        emit('theme:changed', themeId);
    }

    function setPacingMode(mode) {
        state.pacingMode = mode;
        emit('pacing:changed', mode);
    }

    function addRoll(rollItem) {
        state.accumulatedRolls.push(rollItem);
        emit('rolls:changed', state.accumulatedRolls);
    }

    function removeRoll(index) {
        if (index >= 0 && index < state.accumulatedRolls.length) {
            state.accumulatedRolls.splice(index, 1);
            emit('rolls:changed', state.accumulatedRolls);
        }
    }

    function clearRolls() {
        state.accumulatedRolls.length = 0;
        emit('rolls:changed', state.accumulatedRolls);
    }

    return {
        state,
        on,
        off,
        emit,
        setNetStatus,
        setNetConfig,
        setServerInfo,
        setThemes,
        setActiveTheme,
        setPacingMode,
        addRoll,
        removeRoll,
        clearRolls
    };
})();

```

---
## File: `data/client/_shared/core/storage/entity-id.js`
```js
/**
 * 53-битный многослойный регистр идентификаторов (зеркало Java EntityId.java).
 * Раскладка (сверху вниз):
 * [ 7 бит: Мод (0..127) | 4 бита: Домен (1..15) | 6 бит: Категория (1..63) | 36 бит: Номер сущности ]
 * Значение 0 означает битый/невалидный пакет.
 */
const EntityId = (() => {
    const LOCAL_MOD   = 68719476736;       // 2^36
    const CAT_MUL     = 68719476736;       // 2^36
    const DOM_MUL     = 4398046511104;     // 2^42
    const MOD_MUL     = 70368744177664;    // 2^46
    const MAX_SAFE_JS = 9007199254740991;  // 2^53 - 1

    const MAX_MOD      = 127;
    const MAX_DOMAIN   = 15;
    const MAX_CATEGORY = 63;

    const Domain = Object.freeze({
        SYSTEM:    1,
        WORLD:     2,
        ACTOR:     3,
        OBJECT:    4,
        NARRATIVE: 5,
        TACTICAL:  6
    });

    const Category = Object.freeze({
        SYS_CORE:          1,
        SYS_DICE_TRAY:     2,
        SYS_AGENT_CHANNEL: 3,

        WORLD_GLOBAL:      1,
        WORLD_REGION:      2,
        WORLD_SECTOR:      3,

        ACTOR_PLAYER:      1,
        ACTOR_NPC:         2,
        ACTOR_CREATURE:    3,

        OBJ_WEAPON:        1,
        OBJ_ARMOR:         2,
        OBJ_ITEM:          3,

        NAR_QUEST:         1,
        NAR_CODEX:         2,

        TAC_HEX:           1
    });

    function pack(modIndex, domainCode, category, localId) {
        if (!Number.isInteger(modIndex) || modIndex < 0 || modIndex > MAX_MOD) {
            throw new Error(`EntityId: Некорректный индекс мода: ${modIndex}`);
        }
        if (!Number.isInteger(domainCode) || domainCode <= 0 || domainCode > MAX_DOMAIN) {
            throw new Error(`EntityId: Некорректный домен: ${domainCode}`);
        }
        if (!Number.isInteger(category) || category <= 0 || category > MAX_CATEGORY) {
            throw new Error(`EntityId: Некорректная категория: ${category}`);
        }
        if (!Number.isInteger(localId) || localId <= 0 || localId >= LOCAL_MOD) {
            throw new Error(`EntityId: Некорректный локальный ID: ${localId}`);
        }

        return (modIndex * MOD_MUL) + (domainCode * DOM_MUL) + (category * CAT_MUL) + localId;
    }

    function packCore(domainCode, category, localId) {
        return pack(0, domainCode, category, localId);
    }

    function modIndexOf(dataId) {
        return Math.floor(dataId / MOD_MUL) % 128;
    }

    function domainOf(dataId) {
        return Math.floor(dataId / DOM_MUL) % 16;
    }

    function categoryOf(dataId) {
        return Math.floor(dataId / CAT_MUL) % 64;
    }

    function localIdOf(dataId) {
        return dataId % LOCAL_MOD;
    }

    function isValid(dataId) {
        if (typeof dataId !== 'number' || !Number.isInteger(dataId) || dataId <= 0 || dataId > MAX_SAFE_JS) {
            return false;
        }
        return domainOf(dataId) > 0 && categoryOf(dataId) > 0 && localIdOf(dataId) > 0;
    }

    const SYSTEM_CORE    = pack(0, Domain.SYSTEM, Category.SYS_CORE, 1);
    const DICE_TRAY      = pack(0, Domain.SYSTEM, Category.SYS_DICE_TRAY, 1);
    const WORLD_MAIN     = pack(0, Domain.WORLD,  Category.WORLD_GLOBAL, 1);
    const PLAYER_DEFAULT = pack(0, Domain.ACTOR,  Category.ACTOR_PLAYER, 1);

    return Object.freeze({
        Domain,
        Category,
        SYSTEM_CORE,
        DICE_TRAY,
        WORLD_MAIN,
        PLAYER_DEFAULT,
        pack,
        packCore,
        modIndexOf,
        domainOf,
        categoryOf,
        localIdOf,
        isValid
    });
})();

```

---
## File: `data/client/_shared/core/storage/file-bridge.js`
```js
/**
 * Мост между фронтендом, нативным WebView (client_settings.json), localStorage и буфером обмена.
 * Не зависит от конкретной оболочки (Desktop / Mobile).
 */
const FileBridge = (() => {
    const STORAGE_NET_KEY = 'codex_net_settings_v1';
    const STORAGE_TOKEN_KEY = 'leonardo_access_token';
    const STORAGE_THEME_KEY = 'codex_active_theme_v1';

    function isNativeAvailable() {
        return typeof window.nativeLoadSettings === 'function';
    }

    function isServerHost() {
        return isNativeAvailable() || ['localhost', '127.0.0.1'].includes(window.location.hostname);
    }

    async function loadClientSettings() {
        const isLocalHost = ['localhost', '127.0.0.1'].includes(window.location.hostname);
        const defaults = {
            token: '',
            serverIp: window.location.hostname || '127.0.0.1',
            serverPort: window.location.port || '8080',
            encryption: true,
            devMode: false
        };

        // 1. ДЛЯ ЛОКАЛЬНОГО ХОСТА: запрашиваем конфиг напрямую у локального сервера (configs/client_settings.json)
        if (isLocalHost) {
            try {
                const resp = await fetch('/api/local-bootstrap', { cache: 'no-store' });
                if (resp.ok) {
                    let parsed = await resp.json();
                    if (Array.isArray(parsed) && parsed.length > 0) {
                        parsed = JSON.parse(parsed[0]);
                    }
                    const fresh = {
                        token: (parsed.token || parsed.accessToken || '').trim(),
                        serverIp: (parsed.serverIp || defaults.serverIp).trim(),
                        serverPort: String(parsed.serverPort || defaults.serverPort).trim(),
                        encryption: typeof parsed.encryption === 'boolean' ? parsed.encryption : true,
                        maxChatDomMessages: Math.max(10, Number(parsed.maxChatDomMessages) || 20),
                        fontScalePercent: Number(parsed.fontScalePercent) || 100,
                        enableFullscreen: typeof parsed.enableFullscreen === 'boolean' ? parsed.enableFullscreen : true,
                        browserLaunchAttempts: Number(parsed.browserLaunchAttempts) || 6,
                        browserLaunchIntervalMs: Number(parsed.browserLaunchIntervalMs) || 1200,
                        devMode: Boolean(parsed.devMode)
                    };
                    // Обновляем кэш localStorage свежими данными с диска
                    try {
                        localStorage.setItem(STORAGE_NET_KEY, JSON.stringify(fresh));
                        if (fresh.token) localStorage.setItem(STORAGE_TOKEN_KEY, fresh.token);
                    } catch (_) {}
                    return fresh;
                }
            } catch (err) {
                console.warn('[FileBridge] Ошибка /api/local-bootstrap:', err);
            }
            return defaults;
        }

        // 2. ДЛЯ ВНЕШНЕГО КЛИЕНТА (браузер / телефон по сети): читаем из localStorage
        try {
            const rawLs = localStorage.getItem(STORAGE_NET_KEY);
            if (rawLs) return { ...defaults, ...JSON.parse(rawLs) };
        } catch (_) {}

        const legacyToken = localStorage.getItem(STORAGE_TOKEN_KEY);
        if (legacyToken) defaults.token = legacyToken.trim();
        return defaults;
    }

    async function saveClientSettings(settingsObj) {
        const clean = {
            token: (settingsObj.token || '').trim(),
            serverIp: (settingsObj.serverIp || '127.0.0.1').trim(),
            serverPort: String(settingsObj.serverPort || '8080').trim(),
            encryption: Boolean(settingsObj.encryption),
            devMode: Boolean(settingsObj.devMode)
        };

        const jsonStr = JSON.stringify(clean, null, 2);

        try {
            localStorage.setItem(STORAGE_NET_KEY, jsonStr);
            if (clean.token) {
                localStorage.setItem(STORAGE_TOKEN_KEY, clean.token);
            }
        } catch (_) {}

        if (typeof window.nativeSaveSettings === 'function') {
            try {
                await window.nativeSaveSettings(jsonStr);
            } catch (err) {
                console.warn('[FileBridge] Ошибка записи nativeSaveSettings:', err);
            }
        }

        return clean;
    }

    function loadSavedThemeId(fallback = 'tl3-medieval') {
        try {
            return localStorage.getItem(STORAGE_THEME_KEY) || fallback;
        } catch (_) {
            return fallback;
        }
    }

    function saveThemeId(themeId) {
        try {
            if (themeId) localStorage.setItem(STORAGE_THEME_KEY, themeId);
        } catch (_) {}
    }

    async function copyText(text) {
        if (!text) return false;
        try {
            if (navigator.clipboard && window.isSecureContext) {
                await navigator.clipboard.writeText(text);
                return true;
            }
        } catch (_) {}

        // Резервный способ копирования через скрытое поле
        try {
            const ta = document.createElement('textarea');
            ta.value = text;
            ta.style.position = 'fixed';
            ta.style.opacity = '0';
            document.body.appendChild(ta);
            ta.select();
            const ok = document.execCommand('copy');
            document.body.removeChild(ta);
            return ok;
        } catch (_) {
            return false;
        }
    }

    return {
        isNativeAvailable,
        isServerHost,
        loadClientSettings,
        saveClientSettings,
        loadSavedThemeId,
        saveThemeId,
        copyText
    };
})();

```

---
## File: `data/client/_shared/core/systems/buttons.js`
```js
/**
 * Единый контроллер действий и реакций клиента (Desktop и Mobile).
 * Работает поверх DataStore, FileBridge, ThemeLoader и CoreNetwork.
 */
const CoreActions = (() => {
    function sendPlayerTurn(text) {
        const clean = (text || '').trim();
        if (!clean) return false;
        const actorId = DataStore.state.activeCharacterId || EntityId.PLAYER_DEFAULT;
        CoreNetwork.send('PLAYER_TURN', clean, actorId);
        return true;
    }

    function sendWorldPulse() {
        CoreNetwork.send('WORLD_PULSE', '', EntityId.WORLD_MAIN);
    }

    function setPacing(mode) {
        if (!mode) return;
        DataStore.setPacingMode(mode);
        CoreNetwork.send('SET_PACING', mode, EntityId.WORLD_MAIN);
    }

    function commitAccumulatedRolls() {
        const rolls = DataStore.state.accumulatedRolls;
        if (!rolls || rolls.length === 0) return false;
        CoreNetwork.send('ROLL_COMMIT', JSON.stringify(rolls), EntityId.DICE_TRAY);
        DataStore.clearRolls();
        return true;
    }

    function rollCustomDice(goal, formula = '3d6') {
        const cleanGoal = (goal || '').trim();
        if (!cleanGoal) return null;

        const cleanFormula = (formula || '3d6').trim();
        // Временный локальный генератор 3d6 до привязки серверного DiceRoller
        const d1 = Math.floor(Math.random() * 6) + 1;
        const d2 = Math.floor(Math.random() * 6) + 1;
        const d3 = Math.floor(Math.random() * 6) + 1;

        const item = {
            goal: cleanGoal,
            formula: cleanFormula,
            dice: [d1, d2, d3],
            total: d1 + d2 + d3
        };

        DataStore.addRoll(item);
        return item;
    }

    function authHeaders(extra = {}) {
        const token = CoreNetwork.getToken() || DataStore.state.netConfig.token || '';
        return {
            ...extra,
            'X-Auth-Token': token
        };
    }

    async function refreshServerNetInfo() {
        const isConnectedHost = DataStore.state.isServerHost
            && DataStore.state.netStatus.state === 'CONNECTED';

        if (!isConnectedHost) {
            DataStore.setServerInfo({
                localIp: '—',
                extIp: '—',
                port: '—',
                tokens: [],
                metrics: null
            });
            return null;
        }

        try {
            const r = await fetch('/api/net-info', {
                cache: 'no-store',
                headers: authHeaders()
            });
            if (!r.ok) {
                DataStore.setServerInfo({ localIp: '—', extIp: '—', port: '—', tokens: [], metrics: null });
                return null;
            }
            const info = await r.json();

            DataStore.setServerInfo({
                localIp: info.localIp || '127.0.0.1',
                extIp: info.extIp || 'Недоступен',
                port: String(info.port || '8080'),
                tokens: Array.isArray(info.tokens) ? info.tokens : [],
                metrics: info.metrics || null
            });

            DataStore.setNetConfig({
                encryption: Boolean(info.encryption),
                devMode: Boolean(info.devMode)
            });
            return info;
        } catch (_) {
            DataStore.setServerInfo({ localIp: '—', extIp: '—', port: '—', tokens: [], metrics: null });
            return null;
        }
    }

    async function saveNetworkSettings(nextNet) {
        const isActiveServer = DataStore.state.isServerHost
            && DataStore.state.netStatus.state === 'CONNECTED';

        const saved = await FileBridge.saveClientSettings(nextNet);

        if (isActiveServer) {
            try {
                await fetch('/api/save-network', {
                    method: 'POST',
                    headers: authHeaders({ 'Content-Type': 'application/json' }),
                    body: JSON.stringify(saved)
                });
            } catch (_) {}
        }

        DataStore.setNetConfig(saved);
        await CoreNetwork.reconnect(saved);
        return saved;
    }

    async function issueNewToken() {
        const r = await fetch('/api/tokens/issue', {
            method: 'POST',
            headers: authHeaders()
        });
        if (!r.ok) {
            const errText = await r.text();
            throw new Error(`${r.status}: ${errText}`);
        }
        await refreshServerNetInfo();
        return true;
    }

    async function revokeToken(token) {
        const r = await fetch('/api/tokens/revoke', {
            method: 'POST',
            headers: authHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify({ token })
        });
        if (r.ok) {
            await refreshServerNetInfo();
            return true;
        }
        return false;
    }

    function buildInviteMessage(targetToken, encChecked) {
        const info = DataStore.state.serverInfo;
        const cfg = DataStore.state.netConfig;

        const localVal = (info.localIp && info.localIp !== '—') ? info.localIp : cfg.serverIp;
        const extVal = (info.extIp && info.extIp !== '—') ? info.extIp : 'Недоступен';
        const portVal = (info.port && info.port !== '—') ? info.port : cfg.serverPort;
        const encState = (typeof encChecked === 'boolean' ? encChecked : cfg.encryption)
            ? 'Включено'
            : 'Отключено';

        return `Для подключения к серверу, установите следующие настройки:
Токен: ${targetToken}
IP (Локальный / Внешний): ${localVal} / ${extVal}
Порт сервера: ${portVal}
Шифрование: ${encState}`;
    }

    return {
        sendPlayerTurn,
        sendWorldPulse,
        setPacing,
        rollCustomDice,
        commitAccumulatedRolls,
        refreshServerNetInfo,
        saveNetworkSettings,
        issueNewToken,
        revokeToken,
        buildInviteMessage
    };
})();

```

---
## File: `data/client/_shared/core/systems/theme-loader.js`
```js
/**
 * Общий загрузчик и менеджер визуальных тем и масштаба шрифтов (Desktop и Mobile).
 */
const ThemeLoader = (() => {
    const FALLBACK_THEMES = [
        { id: 'tl03-medieval', name: 'Leonardo C0dex (TL3)', category: 'tl', icon: '' },
        { id: 'dojo-joke', name: 'TMNT Dojo (Joke)', category: 'special', icon: '' }
    ];

    async function fetchThemes() {
        try {
            const resp = await fetch('/api/themes', { cache: 'no-store' });
            if (resp.ok) {
                const list = await resp.json();
                if (Array.isArray(list) && list.length > 0) {
                    if (typeof DataStore !== 'undefined') DataStore.setThemes(list);
                    return list;
                }
            }
        } catch (err) {
            console.warn('[ThemeLoader] Не удалось загрузить /api/themes:', err);
        }
        if (typeof DataStore !== 'undefined') DataStore.setThemes(FALLBACK_THEMES);
        return FALLBACK_THEMES;
    }

    function applyThemeToDom(themeId) {
        if (!themeId) return;
        const link = document.getElementById('themeStylesheet');
        if (link) link.setAttribute('href', `/_shared/themes/${themeId}/palette.css`);

        const isDojo = themeId === 'dojo-joke';
        document.documentElement.setAttribute('data-theme', isDojo ? 'tmnt-dojo' : themeId);

        const titleEl = document.getElementById('appTitle');
        if (titleEl) titleEl.textContent = isDojo ? 'DOJO SCROLL' : 'LEONARDO C0DEX';
    }

    function applyFontScale(pct) {
        const clamped = Math.max(80, Math.min(150, Number(pct) || 100));
        document.documentElement.style.zoom = '';
        document.documentElement.style.fontSize = clamped + '%';
    }

    function commitTheme(themeId) {
        if (!themeId) return;
        applyThemeToDom(themeId);
        if (typeof DataStore !== 'undefined') DataStore.setActiveTheme(themeId);
        else if (typeof FileBridge !== 'undefined') FileBridge.saveThemeId(themeId);
    }

    async function initSavedTheme() {
        const themes = await fetchThemes();
        const savedId = typeof DataStore !== 'undefined'
            ? DataStore.state.activeThemeId
            : (typeof FileBridge !== 'undefined' ? FileBridge.loadSavedThemeId() : 'tl03-medieval');

        const validTheme = themes.find(t => t.id === savedId) || themes[0];
        if (validTheme) commitTheme(validTheme.id);

        const savedScale = DataStore.state.netConfig?.fontScalePercent || 100;
        applyFontScale(savedScale);
        return themes;
    }

    function switchViewportMode(isMobileMode) {
        const targetPath = isMobileMode ? '/app/mobile/index.html' : '/app/desktop/index.html';
        if (window.location.pathname !== targetPath) {
            const url = new URL(targetPath, window.location.origin);
            url.searchParams.set('openSettings', 'style');
            window.location.href = url.toString();
        }
    }

    return { fetchThemes, applyThemeToDom, applyFontScale, commitTheme, initSavedTheme, switchViewportMode };
})();

```

---
## File: `data/client/_shared/styles/base.css`
```css
/* ================= ОБЩИЙ БАЗОВЫЙ СЛОЙ (DESKTOP & MOBILE) ================= */
* {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
}

body {
    background-color: var(--bg-canvas);
    background-image: radial-gradient(rgba(92, 70, 50, 0.08) 1px, transparent 0);
    background-size: 18px 18px;
    color: var(--ink-main);
    font-family: var(--font-ui);
    height: 100vh;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    user-select: none;
}

.sec-title {
    font-family: var(--font-serif);
    font-size: 0.72rem;
    font-weight: bold;
    text-transform: uppercase;
    letter-spacing: 0.7px;
    border-bottom: 1px solid var(--border-ink);
    padding-bottom: 4px;
    color: var(--ink-muted);
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.empty-placeholder {
    font-size: 0.72rem;
    color: var(--ink-muted);
    font-style: italic;
    text-align: center;
    padding: 16px 8px;
    border: 1px dashed var(--border-ink);
    border-radius: 3px;
    opacity: 0.75;
}

.list-stack {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.mini-input {
    width: 100%;
    padding: 6px 8px;
    background: var(--bg-panel-alt);
    border: 1px solid var(--border-ink);
    border-radius: 3px;
    font-size: 0.75rem;
    color: var(--ink-main);
    outline: none;
}

.text-input {
    flex: 1;
    height: 100%;
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    padding: 0 12px;
    font-family: var(--font-ui);
    font-size: 0.85rem;
    color: var(--ink-main);
    outline: none;
}

.pill-btn {
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    padding: 5px 10px;
    font-size: 0.7rem;
    font-weight: 600;
    color: var(--ink-main);
    cursor: pointer;
    box-shadow: var(--shadow-panel);
}

.pill-btn:hover {
    filter: brightness(0.96);
}

.send-btn {
    height: 100%;
    padding: 0 16px;
    background: var(--ink-main);
    color: var(--bg-panel);
    border: none;
    border-radius: var(--radius-panel);
    font-weight: bold;
    font-size: 0.78rem;
    cursor: pointer;
}

.send-btn:hover {
    opacity: 0.9;
}

.send-btn.full-width {
    width: 100%;
    height: 34px;
    flex-shrink: 0;
}

/* ИНДИКАТОРЫ СЕТИ */
.net-status-wrap {
    display: flex;
    align-items: center;
    gap: 7px;
    font-weight: bold;
}

.net-dot {
    width: 9px;
    height: 9px;
    border-radius: 50%;
    display: inline-block;
    border: 1px solid var(--border-ink);
    flex-shrink: 0;
}

.net-dot.online {
    background-color: #2e8b57;
    box-shadow: 0 0 6px rgba(46, 139, 87, 0.7);
}

.net-dot.offline {
    background-color: #c0392b;
    box-shadow: 0 0 6px rgba(192, 57, 43, 0.6);
}

.net-dot.connecting {
    background-color: #d4ac0d;
}

```

---
## File: `data/client/_shared/themes/dojo-joke/palette.css`
```css
:root {
  --bg-canvas: #dcd3be;
  --bg-panel: #f6f1e3;
  --bg-panel-alt: #ece4d0;
  --bg-drawer: #e5dcc5;
  --ink-main: #181818;
  --ink-muted: #4a453c;
  --border-ink: #181818;
  --border-heavy: 2.5px solid #181818;
  --shadow-panel: 4px 4px 0px #181818;
  --radius-panel: 2px;
  --font-serif: "Segoe UI", "Trebuchet MS", sans-serif;
  --font-mono: "Consolas", "Courier New", monospace;
  --font-ui: "Segoe UI", system-ui, sans-serif;

  /* Agent Pigments */
  --col-leo: #1e6fd9;
  --col-don: #7b3fe4;
  --col-raph: #d62828;
  --col-mike: #f77f00;
  --col-sensei: #6b1d2f;
  --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl01-stone/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl02-bronze/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl03-medieval/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl04-windage/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl05-industrial/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl06-mechanic/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl07-atomic/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl08-digital/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl09-nanotech/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl10-cyberpunk/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl11-exotic/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/_shared/themes/tl12-fantasy/palette.css`
```css
:root {
    --bg-canvas: #e9dec8;
    --bg-panel: #f4ebd9;
    --bg-panel-alt: #ebe0ca;
    --bg-drawer: #e3d5ba;
    --ink-main: #2b2118;
    --ink-muted: #6b5846;
    --border-ink: #5c4632;
    --border-heavy: 1px solid #5c4632;
    --shadow-panel: 0 2px 8px rgba(43, 33, 24, 0.12);
    --radius-panel: 4px;
    --font-serif: "Georgia", "Times New Roman", serif;
    --font-mono: "Consolas", "Courier New", monospace;
    --font-ui: "Segoe UI", system-ui, sans-serif;

    /* Agent Pigments */
    --col-leo: #2b547e;     /* Рассказчик — Лазурит */
    --col-don: #6a4c93;     /* Механик — Аметист */
    --col-raph: #a63a3a;    /* Критик — Сангина */
    --col-mike: #c87d32;    /* Режиссёр NPC — Охра */
    --col-sensei: #5c2c35;  /* Ядро — Слива / Бордо */
    --active-band: var(--col-leo);
}
```

---
## File: `data/client/app/desktop/desktop.css`
```css
/* ================= TOP HEADER ================= */
header {
    height: 48px;
    background: var(--bg-panel);
    border-bottom: var(--border-heavy);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 14px;
    gap: 12px;
    z-index: 20;
    flex-shrink: 0;
}

.brand {
    display: flex;
    align-items: center;
    gap: 10px;
    min-width: 210px;
}

.hanko-seal {
    width: 28px;
    height: 28px;
    border: 2px solid var(--col-sensei);
    color: var(--col-sensei);
    font-family: var(--font-serif);
    font-weight: bold;
    font-size: 13px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: 2px;
    transition: transform 0.15s;
}

.hanko-seal:active { transform: scale(0.92); }

.brand-title {
    font-family: var(--font-serif);
    font-weight: bold;
    font-size: 14px;
    letter-spacing: 0.5px;
}

.brand-sub {
    font-size: 11px;
    color: var(--ink-muted);
    font-family: var(--font-mono);
}

/* CENTER 5-BUTTON CROWN */
.center-crown {
    display: flex;
    align-items: center;
    gap: 5px;
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    padding: 3px 6px;
    box-shadow: var(--shadow-panel);
}

.crown-btn {
    width: 30px;
    height: 28px;
    background: transparent;
    border: 1px solid transparent;
    border-radius: 3px;
    font-size: 14px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--ink-main);
    transition: all 0.15s;
    opacity: 0.72;
}

.crown-btn:hover { opacity: 1; background: var(--bg-panel); }
.crown-btn.active { opacity: 1; background: var(--col-leo); color: #fff; border-color: var(--border-ink); }

.crown-btn.crown-center {
    width: 48px;
    margin: 0 4px;
    border-left: 1.5px solid var(--border-ink);
    border-right: 1.5px solid var(--border-ink);
    border-radius: 2px;
    font-size: 15px;
}

.crown-btn.crown-center.active { background: var(--col-sensei); color: #fff; }

.brand-spacer { min-width: 210px; }

.canvas-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 84px;
    background: var(--bg-panel);
    border-bottom: var(--border-heavy);
    z-index: 15;
    display: none;
    flex-direction: column;
}

.canvas-overlay.visible { display: flex; }

.center-col.overlay-active .narrator-presence-bar {
    display: none !important;
}

.top-controls { display: flex; align-items: center; gap: 8px; }

.pacing-group {
    display: flex;
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    overflow: hidden;
}

.pacing-btn {
    background: var(--bg-panel-alt);
    border: none;
    border-right: 1px solid var(--border-ink);
    padding: 5px 9px;
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-main);
    cursor: pointer;
    transition: background 0.15s;
}

.pacing-btn:last-child { border-right: none; }
.pacing-btn.active { background: var(--ink-main); color: var(--bg-panel); }
.pacing-btn.combat-active { background: var(--col-raph); color: #fff; }

/* ================= WORKSPACE & 3-COLUMN LAYOUT ================= */
.workspace-wrap { flex: 1; display: flex; overflow: hidden; position: relative; }

main {
    flex: 1;
    display: grid;
    grid-template-columns: 270px minmax(360px, 1fr) 280px;
    gap: 10px;
    padding: 10px;
    overflow: hidden;
    min-width: 0;
}

.side-col {
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    box-shadow: var(--shadow-panel);
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

.panel-tabs {
    display: flex;
    border-bottom: var(--border-heavy);
    background: var(--bg-panel-alt);
    flex-shrink: 0;
}

.tab-btn {
    flex: 1;
    padding: 7px 4px;
    background: transparent;
    border: none;
    border-right: 1px solid var(--border-ink);
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-muted);
    cursor: pointer;
    transition: all 0.15s;
}

.tab-btn:last-child { border-right: none; }
.tab-btn:hover { color: var(--ink-main); }
.tab-btn.active { background: var(--bg-panel); color: var(--ink-main); box-shadow: inset 0 -2px 0 var(--col-leo); }

.panel-body { flex: 1; padding: 12px; overflow-y: auto; display: flex; flex-direction: column; }
.tab-pane { display: none; flex-direction: column; gap: 10px; }
.tab-pane.active { display: flex; }

/* ================= CENTER COLUMN & OVERLAY ================= */
.center-col {
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    box-shadow: var(--shadow-panel);
    display: grid;
    grid-template-rows: 1fr 0fr auto auto;
    transition: grid-template-rows 0.22s ease;
    overflow: hidden;
    position: relative;
}

.center-col.drawer-open { grid-template-rows: 1fr 1fr auto auto; }

.overlay-header {
    padding: 8px 14px;
    background: var(--bg-panel-alt);
    border-bottom: 1px solid var(--border-ink);
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    font-weight: bold;
}

.overlay-hint { font-family: var(--font-mono); font-size: 11px; color: var(--ink-muted); font-weight: normal; }
.overlay-content { flex: 1; padding: 16px; overflow-y: auto; display: flex; flex-direction: column; }

.agent-drawer {
    background: var(--bg-drawer);
    border-top: var(--border-heavy);
    overflow-y: auto;
    padding: 0 14px;
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.center-col.drawer-open .agent-drawer { padding: 10px 14px; }

.status-band {
    height: 34px;
    background: var(--bg-panel-alt);
    border-top: 3px solid var(--active-band);
    border-bottom: 1px solid var(--border-ink);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 12px;
    cursor: pointer;
    font-size: 11.5px;
    font-family: var(--font-mono);
}

.band-counters { display: flex; gap: 8px; align-items: center; }

.badge-dot {
    display: inline-flex;
    align-items: center;
    padding: 1px 6px;
    border-radius: 3px;
    background: var(--bg-panel);
    border: 1px solid var(--border-ink);
    font-size: 11px;
}

```

---
## File: `data/client/app/desktop/desktop.js`
```js
/**
 * Тонкая оболочка Desktop: загрузка зон (pages/) и склейка виджетов.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const OVERLAY_CONFIG = {
        campaigns: { title: '🗂 Кампании и сохранения', url: '/pages/central/campaigns/campaigns.html' },
        codex:     { title: '📚 Кодекс и архив мира',   url: '/pages/central/codex/codex.html' },
        settings:  { title: '⚙️ Настройки системы',     url: '/pages/central/settings/settings-desktop.html' },
        tactics:   { title: '⚔️ Тактическая карта боя', url: '/pages/central/tactics/tactics.html' },
        worldmap:  { title: '🌍 Карта региона и мира',  url: '/pages/central/worldmap/worldmap.html' }
    };

    const centerCol = document.getElementById('centerCol');
    const canvasOverlay = document.getElementById('canvasOverlay');
    const overlayTitle = document.getElementById('overlayTitle');
    const overlayContent = document.getElementById('overlayContent');
    const drawerArrow = document.getElementById('drawerArrow');
    const crownBtns = document.querySelectorAll('.crown-btn');

    let activeOverlayKey = null;
    let overlayCleanupFns = [];
    let wasDrawerOpenBeforeOverlay = false;

    async function mountHtml(selector, url) {
        const el = document.querySelector(selector);
        if (!el) return;
        const resp = await fetch(url, { cache: 'no-store' });
        if (resp.ok) el.innerHTML = await resp.text();
    }

    function syncOverlayBounds() {
        const band = document.getElementById('statusBand');
        if (!centerCol || !canvasOverlay || !band) return;
        const cRect = centerCol.getBoundingClientRect();
        const bRect = band.getBoundingClientRect();
        canvasOverlay.style.bottom = Math.max(0, Math.round(cRect.bottom - bRect.top)) + 'px';
    }

    function setAgentDrawerOpen(isOpen) {
        centerCol?.classList.toggle('drawer-open', isOpen);
        if (drawerArrow) drawerArrow.textContent = isOpen ? '▼ Лог агентов' : '▲ Лог агентов';
    }

    function closeOverlay(restoreDrawer = true) {
        overlayCleanupFns.forEach(fn => { try { fn(); } catch (_) {} });
        overlayCleanupFns = [];
        canvasOverlay.classList.remove('visible');
        centerCol?.classList.remove('overlay-active');
        crownBtns.forEach(b => b.classList.remove('active'));
        activeOverlayKey = null;
        if (restoreDrawer && wasDrawerOpenBeforeOverlay) {
            wasDrawerOpenBeforeOverlay = false;
            setAgentDrawerOpen(true);
        }
    }

    async function openOverlay(key) {
        const cfg = OVERLAY_CONFIG[key];
        if (!cfg) return;
        if (activeOverlayKey === key) { closeOverlay(true); return; }

        const hadOverlay = Boolean(activeOverlayKey);
        closeOverlay(false);
        if (!hadOverlay) {
            wasDrawerOpenBeforeOverlay = Boolean(centerCol?.classList.contains('drawer-open'));
        }
        setAgentDrawerOpen(false);

        activeOverlayKey = key;
        crownBtns.forEach(b => b.classList.toggle('active', b.dataset.overlay === key));
        overlayTitle.textContent = cfg.title;
        overlayContent.innerHTML = '<div class="empty-placeholder">Загрузка...</div>';
        centerCol?.classList.add('overlay-active');
        syncOverlayBounds();
        canvasOverlay.classList.add('visible');

        try {
            const resp = await fetch(cfg.url, { cache: 'no-store' });
            if (!resp.ok) throw new Error('HTTP ' + resp.status);
            overlayContent.innerHTML = await resp.text();

            if (key === 'settings') {
                if (typeof SettingsStyleWidget !== 'undefined') overlayCleanupFns.push(await SettingsStyleWidget.mount(overlayContent));
                if (typeof SettingsNetWidget !== 'undefined')   overlayCleanupFns.push(await SettingsNetWidget.mount(overlayContent));
                if (typeof SettingsAgentsWidget !== 'undefined') overlayCleanupFns.push(await SettingsAgentsWidget.mount(overlayContent));
            }
            syncOverlayBounds();
        } catch (err) {
            overlayContent.innerHTML = `<div class="empty-placeholder">Ошибка загрузки (${err.message})</div>`;
        }
    }
    function bindNavigationAndPanels() {
        crownBtns.forEach(btn => btn.addEventListener('click', () => openOverlay(btn.dataset.overlay)));

        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                if (ChatHistory.hasPinnedTooltip()) ChatHistory.unpinTooltip();
                else if (activeOverlayKey) closeOverlay(true);
            }
        });

        document.querySelectorAll('.panel-tabs').forEach(bar => {
            bar.querySelectorAll('.tab-btn').forEach(btn => {
                btn.addEventListener('click', () => {
                    const panel = bar.closest('.side-col');
                    bar.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
                    panel.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));
                    btn.classList.add('active');
                    document.getElementById(btn.dataset.tab)?.classList.add('active');
                });
            });
        });

        const dockWrap = document.getElementById('sideDockWrap');
        const dockHandle = document.getElementById('btnToggleDock');
        dockHandle?.addEventListener('click', () => {
            const open = dockWrap.classList.toggle('open');
            dockHandle.textContent = open ? '▶' : '◀';
        });

        document.getElementById('btnThemeSwitch')?.addEventListener('click', () => {
            const list = DataStore.state.themes;
            if (!list || list.length === 0) return;
            const idx = list.findIndex(t => t.id === DataStore.state.activeThemeId);
            ThemeLoader.commitTheme(list[(idx + 1) % list.length].id);
        });

        document.getElementById('hankoSeal')?.addEventListener('click', () => {
            if (typeof window.nativeExitApp === 'function') window.nativeExitApp();
        });

        document.getElementById('statusBand')?.addEventListener('click', () => {
            if (activeOverlayKey) return;
            const open = centerCol?.classList.toggle('drawer-open');
            if (drawerArrow) drawerArrow.textContent = open ? '▼ Лог агентов' : '▲ Лог агентов';
        });

        let resizeTimer = null;
        window.addEventListener('resize', () => {
            syncOverlayBounds();
            clearTimeout(resizeTimer);
            resizeTimer = setTimeout(() => {
                if (typeof window.nativeSaveWindowBounds === 'function') {
                    window.nativeSaveWindowBounds(JSON.stringify({ width: window.outerWidth, height: window.outerHeight }));
                }
            }, 500);
        });
    }

    function bindChatInput() {
        const userInput = document.getElementById('userInput');
        const autoResizeInput = () => {
            if (!userInput) return;
            userInput.style.height = 'auto';
            userInput.style.height = Math.min(userInput.scrollHeight, 120) + 'px';
            syncOverlayBounds();
        };
        userInput?.addEventListener('input', autoResizeInput);

        const sendTurn = () => {
            const sendBtn = document.getElementById('sendBtn');
            if (sendBtn?.disabled) return;
            const mode = ChatStatusController.getSelectedMode();
            CoreActions.setPacing(mode.id);
            if (mode.id === 'WORLD_PULSE') {
                CoreActions.sendWorldPulse();
                return;
            }
            const text = userInput.value.trim();
            if (CoreActions.sendPlayerTurn(text)) {
                ChatHistory.append('player', text);
                userInput.value = '';
                autoResizeInput();
            }
        };

        document.getElementById('sendBtn')?.addEventListener('click', sendTurn);
        userInput?.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendTurn();
            }
        });
    }

    function handleServerPacket(packet) {
        if (packet.event === 'STATUS') {
            const isBusy = packet.status === 'BUSY';
            ChatStatusController.setOrchestraBusy(isBusy);
            const clock = document.getElementById('worldClock');
            if (clock) clock.textContent = `Ход #${packet.worldVersion} • ${isBusy ? 'Оркестр работает...' : 'Ожидание игрока'}`;
        } else if (packet.event === 'AGENT_STATE' && packet.payload) {
            const list = typeof packet.payload === 'string' ? JSON.parse(packet.payload) : packet.payload;
            ChatStatusController.updateRoster(list);
            syncOverlayBounds();
        } else if (packet.event === 'SNAPSHOT' && packet.payload) {
            const list = typeof packet.payload === 'string' ? JSON.parse(packet.payload) : packet.payload;
            ChatHistory.loadSnapshot(list);
        } else if (packet.event === 'STATE_UPDATE' && packet.payload) {
            const res = typeof packet.payload === 'string' ? JSON.parse(packet.payload) : packet.payload;
            ChatHistory.append('narrator', res.narrator, res.tags || [], res.codeBlocks || []);
        } else if (packet.event === 'ERROR' && packet.payload) {
            ChatHistory.append('system-note', `⚠️ Сбой оркестра: ${packet.payload}`);
        }
    }

    await Promise.all([
        mountHtml('#leftPanel', '/pages/left/character-sheet/character.html'),
        mountHtml('#chatMount', '/pages/central/chat/chat.html'),
        mountHtml('#rightPanel', '/pages/right/dice-tray/dice-tray.html'),
        mountHtml('#sideDockWrap', '/pages/shifter/search/dock.html')
    ]);

    bindNavigationAndPanels();
    bindChatInput();

    const netDot = document.getElementById('netStatusDot');
    const pipelineState = document.getElementById('pipelineState');
    const updateNetUi = (state, text) => {
        if (pipelineState) pipelineState.textContent = `${state} • ${text}`;
        if (netDot) netDot.className = 'net-dot ' + (state === 'CONNECTED' ? 'online' : 'offline');
    };
    DataStore.on('net:status', ({ state, text }) => updateNetUi(state, text));

    await ThemeLoader.initSavedTheme();
    DiceTrayWidget.init();
    ChatHistory.init();
    ChatStatusController.init();
    await CoreNetwork.connect({ onStatus: updateNetUi, onPacket: handleServerPacket });
    ThemeLoader.applyFontScale(DataStore.state.netConfig.fontScalePercent);

    const openSettingsParam = new URLSearchParams(window.location.search).get('openSettings');
    if (openSettingsParam) {
        window.history.replaceState({}, document.title, window.location.pathname);
        await openOverlay('settings');
        if (openSettingsParam === 'style') {
            const styleSec = document.getElementById('accStyle');
            if (styleSec && !styleSec.classList.contains('open')) {
                styleSec.classList.add('open');
                const arrow = styleSec.querySelector('.acc-arrow');
                if (arrow) arrow.textContent = '▾';
            }
        }
    }
});

```

---
## File: `data/client/app/desktop/index.html`
```html
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Leonardo C0dex — GURPS AI Orchestrator</title>
  <link id="themeStylesheet" rel="stylesheet" href="/_shared/themes/tl03-medieval/palette.css">
  <link rel="stylesheet" href="/_shared/styles/base.css">
  <link rel="stylesheet" href="/pages/left/character-sheet/character.css">
  <link rel="stylesheet" href="/pages/right/dice-tray/dice-tray.css">
  <link rel="stylesheet" href="/pages/central/chat/chat.css">
  <link rel="stylesheet" href="/pages/shifter/search/dock.css">
  <link rel="stylesheet" href="/app/desktop/desktop.css">
  <link rel="stylesheet" href="/pages/central/settings/settings.css">
  <link rel="stylesheet" href="/widgets/settings/agents/agents.css">
  <link rel="stylesheet" href="/widgets/settings/agents/modes/modes.css">
  <link rel="stylesheet" href="/widgets/settings/agents/modals/modals.css">
  <link rel="icon" href="/_shared/assets/app-icon.ico">
</head>
<body>

<header>
  <div class="brand">
    <div class="hanko-seal" id="hankoSeal" title="Выход">師</div>
    <div>
      <div class="brand-title" id="appTitle">LEONARDO C0DEX</div>
      <div class="brand-sub" id="worldClock">Ожидание синхронизации...</div>
    </div>
  </div>

  <nav class="center-crown" aria-label="Режимы полотна">
    <button class="crown-btn" data-overlay="campaigns" title="Кампании и сохранения">🗂</button>
    <button class="crown-btn" data-overlay="codex" title="Кодекс и архив мира">📚</button>
    <button class="crown-btn crown-center" data-overlay="settings" title="Настройки оркестратора и агентов">⚙️</button>
    <button class="crown-btn" data-overlay="tactics" title="Тактическая карта боя">⚔️</button>
    <button class="crown-btn" data-overlay="worldmap" title="Карта региона и мира">🌍</button>
  </nav>

  <div class="brand-spacer"></div>
</header>

<div class="workspace-wrap" id="workspaceWrap">
  <main>
    <aside class="side-col" id="leftPanel"></aside>

    <section class="center-col" id="centerCol">
      <div id="chatMount" style="display:contents;"></div>

      <div class="canvas-overlay" id="canvasOverlay">
        <div class="overlay-header">
          <span id="overlayTitle">Режим</span>
          <span class="overlay-hint">Нажмите активную иконку или Esc для возврата в чат</span>
        </div>
        <div class="overlay-content" id="overlayContent"></div>
      </div>

      <div class="agent-drawer" id="agentDrawer"></div>
    </section>

    <aside class="side-col right-col" id="rightPanel"></aside>
  </main>

  <div class="side-dock-wrap" id="sideDockWrap"></div>
</div>

<script src="/_shared/core/network/crypto.js"></script>
<script src="/_shared/core/storage/file-bridge.js"></script>
</script>
<script src="/_shared/core/storage/data-store.js"></script>
<script src="/_shared/core/systems/theme-loader.js"></script>
<script src="/_shared/core/network/network.js"></script>
<script src="/_shared/core/systems/buttons.js"></script>

<script src="/pages/right/dice-tray/dice-tray.js"></script>
<script src="/widgets/settings/graphics/graphics.js"></script>
<script src="/widgets/settings/host/host.js"></script>

</script>
<script src="/widgets/settings/agents/modals/modal-prompt.js"></script>
<script src="/widgets/settings/agents/modals/modal-api.js"></script>
<script src="/widgets/settings/agents/modes/mode-hidden.js"></script>
<script src="/widgets/settings/agents/modes/mode-browser.js"></script>
<script src="/widgets/settings/agents/modes/mode-api.js"></script>
<script src="/widgets/settings/agents/modes/mode-local.js"></script>
<script src="/widgets/settings/agents/agents-store.js"></script>
<script src="/widgets/settings/agents/agents-row.js"></script>
<script src="/widgets/settings/agents/agents.js"></script>
<script src="/pages/central/chat/chat-history.js"></script>
<script src="/pages/central/chat/chat-status.js"></script>

<script src="/app/desktop/desktop.js"></script>
</body>
</html>
```

---
## File: `data/client/app/mobile/index.html`
```html
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
  <title>Leonardo C0dex — Mobile</title>
  <link id="themeStylesheet" rel="stylesheet" href="/_shared/themes/tl03-medieval/palette.css">
  <link rel="stylesheet" href="/_shared/styles/base.css">
  <link rel="stylesheet" href="/pages/left/character-sheet/character.css">
  <link rel="stylesheet" href="/pages/right/dice-tray/dice-tray.css">
  <link rel="stylesheet" href="/pages/central/settings/settings.css">
  <link rel="stylesheet" href="/pages/central/chat/chat.css">
  <link rel="stylesheet" href="/pages/shifter/search/dock.css">
  <link rel="stylesheet" href="/app/mobile/mobile.css">
  <link rel="icon" href="/_shared/assets/app-icon.ico">
</head>
<body>

<header>
  <div class="brand">
    <div class="hanko-seal" id="hankoSeal" title="Печать Наставника">師</div>
    <div>
      <div class="brand-title" id="appTitle">LEONARDO C0DEX</div>
      <div class="brand-sub" id="statusLine">● DISCONNECTED • Ожидание</div>
    </div>
  </div>
  <div class="hdr-actions">
    <div class="mini-vitals" style="color:var(--col-raph);">HP —</div>
    <div class="mini-vitals" style="color:var(--col-leo);">FP —</div>
    <button class="icon-btn" id="btnMobileSettings" title="Настройки и выход в ПК-версию">⚙️</button>
  </div>
</header>

<main>
  <section class="slot-view" id="primarySlot"></section>

  <aside class="landscape-side" id="landscapeSide">
    <div class="landscape-tabs">
      <button class="l-tab-btn active" data-ltab="char">🛡️ Лист</button>
      <button class="l-tab-btn" data-ltab="map">🗺️ Карта</button>
      <button class="l-tab-btn" data-ltab="agents">🧠 Лог</button>
    </div>
    <div class="landscape-body" id="landscapeBody"></div>
  </aside>

  <div class="mobile-overlay" id="mobileSettingsOverlay">
    <div class="overlay-header">
      <span>⚙️ Настройки клиента</span>
      <button type="button" class="pill-btn" id="btnCloseMobileSettings">✕ Закрыть</button>
    </div>
    <div class="overlay-content" id="mobileSettingsContent"></div>
  </div>
</main>

<nav class="bottom-tabs" id="bottomTabs">
  <button class="tab-btn active" data-tab="chat"><span>📜</span><span>Хроника</span></button>
  <button class="tab-btn" data-tab="char"><span>🛡️</span><span>Лист / 3d6</span></button>
  <button class="tab-btn" data-tab="map"><span>🗺️</span><span>Карта</span></button>
  <button class="tab-btn" data-tab="agents"><span>🧠</span><span>Лог</span></button>
</nav>

<script src="/_shared/core/network/crypto.js"></script>
<script src="/_shared/core/storage/file-bridge.js"></script>
<script src="/_shared/core/storage/entity-id.js"></script>
<script src="/_shared/core/storage/data-store.js"></script>
<script src="/_shared/core/systems/theme-loader.js"></script>
<script src="/_shared/core/network/network.js"></script>
<script src="/_shared/core/systems/buttons.js"></script>

<script src="/pages/right/dice-tray/dice-tray.js"></script>
<script src="/widgets/settings/graphics/graphics.js"></script>
<script src="/widgets/settings/host/host.js"></script>

<script src="/app/mobile/mobile.js"></script>
</body>
</html>

```

---
## File: `data/client/app/mobile/mobile.css`
```css
/* ================= МОБИЛЬНЫЙ КАРКАС (PORTRAIT & LANDSCAPE) ================= */
* { -webkit-tap-highlight-color: transparent; }
body { height: 100dvh; }

header {
    height: 46px;
    background: var(--bg-panel);
    border-bottom: var(--border-heavy);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 10px;
    flex-shrink: 0;
    z-index: 20;
}

.brand { display: flex; align-items: center; gap: 8px; }

.hanko-seal {
    width: 28px;
    height: 28px;
    border: 2px solid var(--col-sensei);
    color: var(--col-sensei);
    font-family: var(--font-serif);
    font-weight: bold;
    font-size: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 3px;
    cursor: pointer;
}

.brand-title { font-family: var(--font-serif); font-weight: bold; font-size: 13.5px; }
.brand-sub { font-size: 10px; color: var(--ink-muted); font-family: var(--font-mono); }

.hdr-actions { display: flex; gap: 6px; align-items: center; }

.mini-vitals {
    font-family: var(--font-mono);
    font-size: 11px;
    font-weight: bold;
    padding: 4px 7px;
    border-radius: 4px;
    background: var(--bg-panel-alt);
    border: 1px solid var(--border-ink);
}

.icon-btn {
    height: 32px;
    padding: 0 9px;
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    font-size: 14px;
    color: var(--ink-main);
    cursor: pointer;
}

.icon-btn.active { background: var(--col-leo); color: #fff; }

/* ГЛАВНАЯ ОБЛАСТЬ (Портрет: 1 слот | Альбом: 2 слота) */
main { flex: 1; display: grid; grid-template-columns: 1fr; overflow: hidden; position: relative; }
.slot-view { display: flex; flex-direction: column; height: 100%; overflow: hidden; background: var(--bg-panel); }
.landscape-side { display: none; }

@media (orientation: landscape) {
    main { grid-template-columns: 1.35fr 1fr; gap: 6px; padding: 6px; }
    .slot-view { border: var(--border-heavy); border-radius: var(--radius-panel); }
    .landscape-side {
        display: flex;
        flex-direction: column;
        background: var(--bg-panel);
        border: var(--border-heavy);
        border-radius: var(--radius-panel);
        overflow: hidden;
    }
    nav.bottom-tabs { display: none; }
}

.landscape-tabs {
    display: flex;
    background: var(--bg-panel-alt);
    border-bottom: var(--border-heavy);
    flex-shrink: 0;
}

.l-tab-btn {
    flex: 1;
    padding: 7px 4px;
    background: transparent;
    border: none;
    border-right: 1px solid var(--border-ink);
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-muted);
    cursor: pointer;
}

.l-tab-btn:last-child { border-right: none; }
.l-tab-btn.active { background: var(--bg-panel); color: var(--ink-main); box-shadow: inset 0 -2px 0 var(--col-leo); }
.landscape-body { flex: 1; display: flex; flex-direction: column; overflow-y: auto; }

.panel-scroll { flex: 1; overflow-y: auto; padding: 12px; display: flex; flex-direction: column; gap: 12px; }

/* ПОЛНОЭКРАННЫЙ ОВЕРЛЕЙ НАСТРОЕК */
.mobile-overlay {
    position: absolute;
    inset: 0;
    background: var(--bg-panel);
    z-index: 30;
    display: none;
    flex-direction: column;
}

.mobile-overlay.visible { display: flex; }

.overlay-header {
    padding: 8px 12px;
    background: var(--bg-panel-alt);
    border-bottom: var(--border-heavy);
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 13px;
    font-weight: bold;
}

.overlay-content { flex: 1; padding: 12px; overflow-y: auto; }

/* НИЖНЯЯ НАВИГАЦИЯ (ПОРТРЕТ) */
nav.bottom-tabs {
    height: 52px;
    background: var(--bg-panel);
    border-top: var(--border-heavy);
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    flex-shrink: 0;
}

.tab-btn {
    background: none;
    border: none;
    border-right: 1px solid rgba(92, 70, 50, 0.2);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 2px;
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-muted);
    cursor: pointer;
}

.tab-btn:last-child { border-right: none; }
.tab-btn.active { background: var(--bg-panel-alt); color: var(--ink-main); box-shadow: inset 0 3px 0 var(--col-leo); }

```

---
## File: `data/client/app/mobile/mobile.js`
```js
/**
 * Тонкая оболочка Mobile: адаптивная раскладка общих страниц (pages/) и виджетов.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const primarySlot = document.getElementById('primarySlot');
    const landscapeBody = document.getElementById('landscapeBody');
    const landscapeMql = window.matchMedia('(orientation: landscape) and (min-width: 640px)');

    const PAGE_URLS = {
        chat:   '/pages/central/chat/chat.html',
        char:   '/pages/left/character-sheet/character.html',
        map:    '/pages/central/worldmap/worldmap.html',
        agents: '/pages/central/codex/codex.html'
    };

    let activePortraitTab = 'chat';
    let activeLandscapeTab = 'char';

    async function loadFragment(container, tabKey) {
        if (!container) return;
        const url = PAGE_URLS[tabKey];
        if (!url) return;
        try {
            const resp = await fetch(url, { cache: 'no-store' });
            container.innerHTML = resp.ok ? await resp.text() : '<div class="empty-placeholder">Не удалось загрузить экран</div>';
        } catch (_) {
            container.innerHTML = '<div class="empty-placeholder">Ошибка сети</div>';
        }

        if (tabKey === 'chat') {
            const input = container.querySelector('#userInput');
            const send = () => { if (input && CoreActions.sendPlayerTurn(input.value)) input.value = ''; };
            container.querySelector('#sendBtn')?.addEventListener('click', send);
            input?.addEventListener('keydown', (e) => { if (e.key === 'Enter') send(); });
        } else if (tabKey === 'char') {
            container.querySelectorAll('.panel-tabs .tab-btn').forEach(btn => {
                btn.addEventListener('click', () => {
                    container.querySelectorAll('.panel-tabs .tab-btn').forEach(b => b.classList.remove('active'));
                    container.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));
                    btn.classList.add('active');
                    container.querySelector('#' + btn.dataset.tab)?.classList.add('active');
                });
            });
        }
    }

    async function syncViewportLayout() {
        if (landscapeMql.matches) {
            await loadFragment(primarySlot, 'chat');
            await loadFragment(landscapeBody, activeLandscapeTab);
        } else {
            await loadFragment(primarySlot, activePortraitTab);
        }
    }

    document.querySelectorAll('#bottomTabs .tab-btn').forEach(btn => {
        btn.addEventListener('click', async () => {
            document.querySelectorAll('#bottomTabs .tab-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            activePortraitTab = btn.dataset.tab;
            if (!landscapeMql.matches) await loadFragment(primarySlot, activePortraitTab);
        });
    });

    document.querySelectorAll('.landscape-tabs .l-tab-btn').forEach(btn => {
        btn.addEventListener('click', async () => {
            document.querySelectorAll('.landscape-tabs .l-tab-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            activeLandscapeTab = btn.dataset.ltab;
            if (landscapeMql.matches) await loadFragment(landscapeBody, activeLandscapeTab);
        });
    });

    landscapeMql.addEventListener('change', syncViewportLayout);

    // Оверлей настроек клиента
    const settingsOverlay = document.getElementById('mobileSettingsOverlay');
    const settingsContent = document.getElementById('mobileSettingsContent');
    let settingsCleanups = [];

    function closeMobileSettings() {
        settingsCleanups.forEach(fn => { try { fn(); } catch (_) {} });
        settingsCleanups = [];
        settingsOverlay.classList.remove('visible');
    }

    document.getElementById('btnMobileSettings')?.addEventListener('click', async () => {
        settingsOverlay.classList.add('visible');
        settingsContent.innerHTML = '<div class="empty-placeholder">Загрузка настроек...</div>';
        try {
            const resp = await fetch('/pages/central/settings/settings-mobile.html', { cache: 'no-store' });
            if (!resp.ok) throw new Error('HTTP ' + resp.status);
            settingsContent.innerHTML = await resp.text();
            if (typeof SettingsStyleWidget !== 'undefined') settingsCleanups.push(await SettingsStyleWidget.mount(settingsContent));
            if (typeof SettingsNetWidget !== 'undefined') settingsCleanups.push(await SettingsNetWidget.mount(settingsContent));
        } catch (err) {
            settingsContent.innerHTML = `<div class="empty-placeholder">Ошибка (${err.message})</div>`;
        }
    });
    document.getElementById('btnCloseMobileSettings')?.addEventListener('click', closeMobileSettings);

    const statusLine = document.getElementById('statusLine');
    DataStore.on('net:status', ({ state, text }) => {
        if (statusLine) statusLine.textContent = `● ${state} • ${text}`;
    });

    await ThemeLoader.initSavedTheme();
    await syncViewportLayout();
    await CoreNetwork.connect();

    const openSettingsParam = new URLSearchParams(window.location.search).get('openSettings');
    if (openSettingsParam) {
        window.history.replaceState({}, document.title, window.location.pathname);
        document.getElementById('btnMobileSettings')?.click();
        if (openSettingsParam === 'style') {
            setTimeout(() => {
                const styleSec = document.getElementById('accStyle');
                if (styleSec && !styleSec.classList.contains('open')) {
                    styleSec.classList.add('open');
                    const arrow = styleSec.querySelector('.acc-arrow');
                    if (arrow) arrow.textContent = '▾';
                }
            }, 50);
        }
    }
});

```

---
## File: `data/client/pages/central/campaigns/campaigns.html`
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Title</title>
</head>
<body>
    <div class="empty-placeholder">Управление кампаниями и сохранениями</div>
</body>
</html>
```

---
## File: `data/client/pages/central/chat/chat-history.js`
```js
/**
 * Управление окном последних N сообщений чата (из Ui.maxChatDomMessages),
 * ленивой подгрузкой истории и очисткой кэша DOM.
 */
const ChatHistory = (() => {
    const PAGE_STEP = 10;
    const history = [];
    let renderedStartIdx = 0;

    const tagTooltip = document.createElement('div');
    tagTooltip.className = 'msg-tag-tooltip';
    document.body.appendChild(tagTooltip);
    let pinnedTagEl = null;

    function getLimit() {
        return Number(DataStore.state.netConfig?.maxChatDomMessages) || 20;
    }

    function positionTooltip(chip) {
        const rect = chip.getBoundingClientRect();
        tagTooltip.style.left = Math.max(8, Math.min(rect.left, window.innerWidth - 436)) + 'px';
        const topAbove = rect.top - tagTooltip.offsetHeight - 6;
        tagTooltip.style.top = (topAbove >= 8 ? topAbove : Math.min(rect.bottom + 6, window.innerHeight - tagTooltip.offsetHeight - 8)) + 'px';
    }

    function unpinTooltip() {
        if (pinnedTagEl) {
            pinnedTagEl.classList.remove('pinned');
            pinnedTagEl = null;
        }
        tagTooltip.classList.remove('pinned');
        tagTooltip.style.display = 'none';
    }

    function highlightSyntax(escapedCode) {
        const tokens = [];
        const hold = (cls, match) => {
            tokens.push(`<span class="hl-${cls}">${match}</span>`);
            return `@@HL${tokens.length - 1}@@`;
        };
        let s = escapedCode
            .replace(/(\/\/[^\n]*|\/\*[\s\S]*?\*\/|#[^\n]*)/g, m => hold('com', m))
            .replace(/(&quot;(?:\\.|[^&])*?&quot;|&#39;(?:\\.|[^&])*?&#39;|`(?:\\.|[^`])*?`)/g, m => hold('str', m))
            .replace(/(&lt;\/?[a-zA-Z0-9-]+(?:\s[^&]*?)?&gt;)/g, m => hold('tag', m))
            .replace(/\b(const|let|var|function|return|if|else|for|while|switch|case|break|continue|new|try|catch|finally|throw|async|await|import|export|from|class|extends|public|private|protected|static|final|void|int|long|float|double|boolean|String|record|null|true|false|undefined|this|super)\b/g, m => hold('kw', m))
            .replace(/\b(\d+(?:\.\d+)?[fLdD]?)\b/g, m => hold('num', m));

        tokens.forEach((tok, i) => { s = s.replace(`@@HL${i}@@`, tok); });
        return s;
    }

    function formatMarkdownSafe(rawText, codeBlocks = []) {
        const div = document.createElement('div');
        div.textContent = rawText;
        let html = div.innerHTML
            .split('\n')
            .map(line => {
                const t = line.trim();
                if (t === '---' || t === '***') return '<hr class="msg-hr">';
                if (t.startsWith('### ') || t.startsWith('#### ')) return `<h4>${t.replace(/^#{3,4}\s+/, '')}</h4>`;
                if (t.startsWith('## ') || t.startsWith('# ')) return `<h3>${t.replace(/^#{1,2}\s+/, '')}</h3>`;
                if (t.startsWith('&gt; ')) return `<blockquote>${t.slice(5)}</blockquote>`;
                return line;
            })
            .join('\n')
            .replace(/\n*<hr class="msg-hr">\n*/g, '<hr class="msg-hr">')
            .replace(/\n*<blockquote>([\s\S]*?)<\/blockquote>\n*/g, '<blockquote>$1</blockquote>')
            .replace(/`([^`\n]+)`/g, '<code>$1</code>')
            .replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>')
            .replace(/\*([^*\n]+)\*/g, '<em>$1</em>')
            .replace(/\[([^\]]+)\]\((https?:\/\/[^\s)]+)\)/g, '<a class="chat-link" href="$2" target="_blank" rel="noopener noreferrer" title="$2">$1</a>')
            .replace(/(^|[\s(>])(https?:\/\/[^\s<)]+)/g, (_, pfx, url) => {
                const shortHost = url.replace(/^https?:\/\/(www\.)?/, '').split(/[/?#]/)[0];
                return `${pfx}<a class="chat-link" href="${url}" target="_blank" rel="noopener noreferrer" title="${url}">${shortHost}</a>`;
            })
            .replace(/\n{3,}/g, '\n\n');

        if (Array.isArray(codeBlocks)) {
            codeBlocks.forEach((cb, i) => {
                const tmp = document.createElement('div');
                tmp.textContent = cb.code || '';
                const badge = cb.lang ? `<div class="code-lang-badge">${cb.lang.toUpperCase()}</div>` : '';
                const blockHtml = `<div class="code-block-wrap">${badge}<pre><code>${highlightSyntax(tmp.innerHTML)}</code></pre></div>`;
                html = html.replace(new RegExp(`\\n?\\u001F${i}\\u001F\\n?`), blockHtml);
            });
        }

        html = html.replace(/<\/pre><\/div>\n+([^\n<]{1,90})\n*/g, '</pre><div class="code-footnote">$1</div></div>');
        return html;
    }

    let narratorProfile = { name: 'Рассказчик', avatar: '', color: '' };

    function setNarratorProfile(profile) {
        if (!profile) return;
        narratorProfile = {
            name: profile.name || 'Рассказчик',
            avatar: profile.avatar || '',
            color: profile.color || ''
        };
        document.querySelectorAll('#chatStream .msg.narrator').forEach(msgEl => {
            msgEl.style.borderLeftColor = narratorProfile.color || '';
            const oldCard = msgEl.querySelector('.msg-agent-card');
            if (oldCard) oldCard.replaceWith(buildAgentCard(narratorProfile));
        });
    }

    function buildAgentCard(meta) {
        const card = document.createElement('div');
        card.className = 'msg-agent-card';

        const frame = document.createElement('div');
        frame.className = 'msg-agent-avatar';

        const fallbackIcon = document.createElement('span');
        fallbackIcon.textContent = '📜';
        frame.appendChild(fallbackIcon);

        const img = document.createElement('img');
        img.style.cssText = 'width:100%;height:100%;object-fit:cover;display:none;';
        img.onload = () => { img.style.display = 'block'; fallbackIcon.style.display = 'none'; };
        img.onerror = () => { img.style.display = 'none'; fallbackIcon.style.display = 'inline'; };

        const rawAv = (meta.avatar || '').trim();
        if (rawAv) {
            img.src = (rawAv.startsWith('data:') || rawAv.startsWith('http'))
                ? rawAv : `/api/agent-avatar?customPath=${encodeURIComponent(rawAv)}`;
        } else {
            const themeId = DataStore.state.activeThemeId || 'tl03-medieval';
            img.src = `/api/agent-avatar?theme=${encodeURIComponent(themeId)}&role=narrator&slot=primary`;
        }
        frame.appendChild(img);

        const nameEl = document.createElement('div');
        nameEl.className = 'msg-agent-name';
        nameEl.textContent = meta.name || 'Рассказчик';
        if (meta.color) nameEl.style.color = meta.color;

        card.appendChild(frame);
        card.appendChild(nameEl);
        return card;
    }

    function buildMsgNode(item) {
        const div = document.createElement('div');
        div.className = `msg ${item.cls}`;

        if (item.cls === 'narrator') {
            if (narratorProfile.color) div.style.borderLeftColor = narratorProfile.color;
            div.appendChild(buildAgentCard(narratorProfile));
        }

        if (item.text || (Array.isArray(item.codeBlocks) && item.codeBlocks.length > 0)) {
            const bodyEl = document.createElement('div');
            bodyEl.innerHTML = formatMarkdownSafe(item.text || '', item.codeBlocks || []);
            div.appendChild(bodyEl);
        }

        if (Array.isArray(item.tags) && item.tags.length > 0) {
            const bar = document.createElement('div');
            bar.className = 'msg-tags-bar';
            item.tags.forEach(t => {
                const chip = document.createElement('span');
                chip.className = 'msg-json-tag';
                chip.textContent = t.label || 'JSON';

                chip.addEventListener('mouseenter', () => {
                    if (pinnedTagEl) return;
                    tagTooltip.textContent = t.detail || '';
                    tagTooltip.style.display = 'block';
                    positionTooltip(chip);
                });
                chip.addEventListener('mouseleave', () => {
                    if (!pinnedTagEl) tagTooltip.style.display = 'none';
                });
                chip.addEventListener('click', (e) => {
                    e.stopPropagation();
                    if (pinnedTagEl === chip) { unpinTooltip(); return; }
                    unpinTooltip();
                    pinnedTagEl = chip;
                    chip.classList.add('pinned');
                    tagTooltip.classList.add('pinned');
                    tagTooltip.textContent = t.detail || '';
                    tagTooltip.style.display = 'block';
                    positionTooltip(chip);
                });
                bar.appendChild(chip);
            });
            div.appendChild(bar);
        }
        return div;
    }

    function syncControls() {
        const btnMore = document.getElementById('btnLoadMoreChat');
        const btnClear = document.getElementById('btnClearChatCache');
        const limit = getLimit();
        const total = history.length;
        const renderedCount = total - renderedStartIdx;

        if (btnMore) btnMore.style.display = (total > limit && renderedStartIdx > 0) ? 'inline-block' : 'none';
        if (btnClear) btnClear.style.display = (total > limit && renderedCount > limit) ? 'inline-block' : 'none';
    }

    function trimToWindowAndScrollBottom() {
        const stream = document.getElementById('chatStream');
        if (!stream) return;
        const limit = getLimit();
        renderedStartIdx = Math.max(0, history.length - limit);

        stream.innerHTML = '';
        for (let i = renderedStartIdx; i < history.length; i++) {
            stream.appendChild(buildMsgNode(history[i]));
        }
        stream.scrollTop = stream.scrollHeight;
        syncControls();
    }

    function loadMore() {
        const stream = document.getElementById('chatStream');
        if (!stream || renderedStartIdx <= 0) return;

        const prevHeight = stream.scrollHeight;
        const nextStart = Math.max(0, renderedStartIdx - PAGE_STEP);
        const frag = document.createDocumentFragment();
        for (let i = nextStart; i < renderedStartIdx; i++) {
            frag.appendChild(buildMsgNode(history[i]));
        }
        stream.insertBefore(frag, stream.firstChild);
        renderedStartIdx = nextStart;
        stream.scrollTop = stream.scrollHeight - prevHeight;
        syncControls();
    }

    function append(cls, text, tags = [], codeBlocks = []) {
        if (!text && (!tags || tags.length === 0) && (!codeBlocks || codeBlocks.length === 0)) return;
        const stream = document.getElementById('chatStream');
        const limit = getLimit();
        const item = { cls, text, tags, codeBlocks };
        history.push(item);

        if (!stream) return;
        stream.appendChild(buildMsgNode(item));

        if ((history.length - renderedStartIdx) === limit + 1 && stream.firstChild) {
            stream.removeChild(stream.firstChild);
            renderedStartIdx++;
        }

        stream.scrollTop = stream.scrollHeight;
        syncControls();
    }

    function loadSnapshot(items) {
        if (!Array.isArray(items)) return;
        history.length = 0;
        items.forEach(it => {
            if (it && (it.text || (Array.isArray(it.tags) && it.tags.length > 0) || (Array.isArray(it.codeBlocks) && it.codeBlocks.length > 0))) {
                history.push({ cls: it.cls || 'narrator', text: it.text || '', tags: it.tags || [], codeBlocks: it.codeBlocks || [] });
            }
        });
        trimToWindowAndScrollBottom();
    }

    function init() {
        document.getElementById('btnLoadMoreChat')?.addEventListener('click', loadMore);
        document.getElementById('btnClearChatCache')?.addEventListener('click', trimToWindowAndScrollBottom);
        document.addEventListener('click', (e) => {
            if (pinnedTagEl && !tagTooltip.contains(e.target) && e.target !== pinnedTagEl) unpinTooltip();
        });
    }

    return { init, append, loadSnapshot, setNarratorProfile, unpinTooltip, hasPinnedTooltip: () => Boolean(pinnedTagEl) };
})();

```

---
## File: `data/client/pages/central/chat/chat-status.js`
```js
/**
 * Управление каруселью режимов, 4-цветными плашками агентов и полосой присутствия Рассказчика
 */
const ChatStatusController = (() => {
    const MODES = [
        {
            id: 'FREE_ROAM',
            label: 'Свободный',
            desc: 'Свободный режим: произвольные действия и диалоги без жёсткой привязки ко времени'
        },
        {
            id: 'SCENE_FRAME',
            label: 'Кадр',
            desc: 'Кадр (Сцена): действие в рамках текущей сцены и окружения с проверками навыков'
        },
        {
            id: 'COMBAT_ROUND',
            label: 'Раунд',
            desc: 'Боевой раунд (1 секунда GURPS): строгое пошаговое действие, атака, защита или манёвр'
        },
        {
            id: 'WORLD_PULSE',
            label: 'Импульс',
            desc: 'Импульс мира: продвинуть время и события окружения без действия игрока (поле ввода блокируется)'
        }
    ];
    function updateSprite(hasError = false) {
        const sprite = document.getElementById('presenceAnimSprite');
        if (!sprite) return;
        const themeId = DataStore.state.activeThemeId || 'tl03-medieval';
        const themeObj = (DataStore.state.themes || []).find(t => t.id === themeId);
        const asset = hasError ? (themeObj?.errorSprite || '💀') : (themeObj?.sprite || '🛒');

        sprite.classList.toggle('is-halted', hasError);
        if (asset.startsWith('/') || asset.startsWith('http')) {
            sprite.innerHTML = `<img src="${asset}" style="height:16px;width:auto;vertical-align:middle;" alt="">`;
        } else {
            sprite.textContent = asset;
        }
    }

    let modeIndex = 0;
    let roster = [];
    const workStartedAt = new Map();
    let isOrchestraBusy = false;

    function getSelectedMode() {
        return MODES[modeIndex];
    }

    function syncModeUi() {
        const modeBtn = document.getElementById('btnInteractionMode');
        const userInput = document.getElementById('userInput');
        const cur = MODES[modeIndex];
        if (modeBtn) {
            modeBtn.textContent = cur.label;
            modeBtn.dataset.mode = cur.id;
            modeBtn.title = cur.desc;
        }
        if (userInput) {
            const isPulse = cur.id === 'WORLD_PULSE';
            userInput.disabled = isPulse;
            userInput.placeholder = isPulse
                ? 'Режим «Импульс»: нажмите «Ход», чтобы продвинуть события мира...'
                : 'Опишите действие персонажа...';
        }
    }

    function setOrchestraBusy(busy) {
        isOrchestraBusy = Boolean(busy);
        const sendBtn = document.getElementById('sendBtn');
        if (sendBtn) sendBtn.disabled = isOrchestraBusy;
    }

    function renderRoster() {
        const box = document.getElementById('agentStatusBadges');
        const presenceBar = document.getElementById('narratorPresenceBar');
        const presenceLbl = document.getElementById('presenceStatusLabel');
        if (!box) return;

        const now = Date.now();
        box.innerHTML = '';

        roster.forEach(ag => {
            const chip = document.createElement('span');
            chip.className = 'agent-status-chip';

            let cls = 'st-idle';
            let tip = `Ходит после ${ag.afterName || 'Игрока'}`;

            if (ag.state === 'WORKING') {
                if (!workStartedAt.has(ag.role)) workStartedAt.set(ag.role, now);
                const sec = Math.floor((now - workStartedAt.get(ag.role)) / 1000);
                const slowThreshold = Math.max(1, Number(ag.slowAfterSec) || 90);
                if (sec >= slowThreshold) {
                    cls = 'st-slow';
                    tip = `Не отвечает уже ${sec} секунд`;
                } else {
                    cls = 'st-working';
                    tip = `Пишет ответ уже ${sec} секунд`;
                }
            } else {
                workStartedAt.delete(ag.role);
                if (ag.state === 'ERROR' || ag.state === 'DISCONNECTED') {
                    cls = 'st-error';
                    tip = `Ошибка: ${ag.detail || 'обрыв связи, конец лимита или не подключен'}`;
                }
            }

            chip.classList.add(cls);
            chip.title = tip;
            chip.innerHTML = `<span class="chip-dot"></span><span>${ag.name}</span>`;
            box.appendChild(chip);
        });

        const narrator = roster.find(a => a.role === 'narrator');
        if (narrator) ChatHistory.setNarratorProfile(narrator);

        const isAutonomous = Boolean(narrator?.autonomous);
        const isErrState = (st) => st === 'ERROR' || st === 'DISCONNECTED';
        const narratorBroken = !narrator || isErrState(narrator.state);
        const subAgentBroken = !isAutonomous && roster.some(a => a.role !== 'narrator' && isErrState(a.state));
        const anyCriticalError = narratorBroken || subAgentBroken;

        if (presenceBar && presenceLbl) {
            updateSprite(anyCriticalError);
            if (anyCriticalError) {
                presenceBar.style.display = 'flex';
                presenceLbl.className = 'presence-status-label st-offline';
                presenceLbl.textContent = narratorBroken ? 'Не подключен' : 'Сбой субагента';
            } else if (narrator.state === 'WAITING') {
                presenceBar.style.display = 'flex';
                presenceLbl.className = 'presence-status-label st-waiting';
                presenceLbl.textContent = 'В ожидании остальных';
            } else if (narrator.state === 'WORKING' || isOrchestraBusy) {
                presenceBar.style.display = 'flex';
                presenceLbl.className = 'presence-status-label st-writing';
                presenceLbl.textContent = 'Пишет...';
            } else {
                presenceBar.style.display = 'none';
            }
        }
    }

    function updateRoster(newRoster) {
        if (Array.isArray(newRoster)) roster = newRoster;
        renderRoster();
    }

    function init() {
        syncModeUi();
        document.getElementById('btnInteractionMode')?.addEventListener('click', () => {
            modeIndex = (modeIndex + 1) % MODES.length;
            syncModeUi();
        });

        DataStore.on('theme:changed', updateSprite);
        setInterval(() => {
            if (workStartedAt.size > 0) renderRoster();
        }, 1000);
    }

    return { init, getSelectedMode, setOrchestraBusy, updateRoster };
})();

```

---
## File: `data/client/pages/central/chat/chat.css`
```css
/* ================= ОБЩИЕ СТИЛИ ЧАТА И ВВОДА (DESKTOP & MOBILE) ================= */
.chat-area,
.chat-stream {
    flex: 1;
    padding: 16px 20px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    gap: 12px;
    user-select: text;
}

.msg {
    line-height: 1.58;
    font-family: var(--font-serif);
    font-size: 0.94rem;
    padding: 10px 14px;
    border-radius: var(--radius-panel);
    white-space: pre-wrap;
    word-wrap: break-word;
}

.msg code {
    font-family: var(--font-mono);
    font-size: 0.78rem;
    background: var(--bg-panel-alt);
    padding: 1px 4px;
    border-radius: 3px;
    border: 1px solid rgba(0, 0, 0, 0.12);
}

.msg h3,
.msg h4 {
    font-family: var(--font-serif);
    color: var(--ink-main);
    margin: 8px 0 4px 0;
    line-height: 1.3;
    border-bottom: 1px dashed rgba(92, 70, 50, 0.25);
    padding-bottom: 2px;
}

.msg blockquote {
    margin: 6px 0;
    padding: 6px 12px;
    background: var(--bg-panel-alt);
    border-left: 3px solid var(--col-sensei);
    border-radius: 0 3px 3px 0;
    font-style: italic;
    color: var(--ink-muted);
}

.msg h3 { font-size: 1.05rem; }
.msg h4 { font-size: 0.94rem; }

.msg p {
    margin: 0 0 8px 0;
}

.msg p:last-child {
    margin-bottom: 0;
}

.msg.narrator {
    background: transparent;
    border-left: 3px solid var(--col-leo);
}

.msg.player {
    background: var(--bg-panel-alt);
    border: 1px solid var(--border-ink);
    align-self: flex-end;
    max-width: 85%;
    font-family: var(--font-ui);
    font-size: 0.88rem;
}

.msg.system-note {
    font-family: var(--font-mono);
    font-size: 11.5px;
    background: var(--bg-drawer);
    border: 1px dashed var(--col-raph);
    color: var(--col-raph);
}

/* СТРОКА JSON-ТЕГОВ ПОД СООБЩЕНИЕМ (В ОДНУ ЛИНИЮ, НЕАКЦЕНТИРОВАННАЯ) */
.msg-tags-bar {
    display: flex;
    flex-wrap: nowrap;
    align-items: center;
    gap: 5px;
    margin-top: 7px;
    padding-top: 5px;
    border-top: 1px dashed rgba(92, 70, 50, 0.25);
    overflow-x: auto;
    scrollbar-width: none;
    white-space: nowrap;
}

.msg-tags-bar::-webkit-scrollbar {
    display: none;
}

.msg-json-tag {
    position: relative;
    display: inline-flex;
    align-items: center;
    padding: 1px 6px;
    font-family: var(--font-mono);
    font-size: 10px;
    line-height: 1.35;
    color: var(--ink-muted);
    background: rgba(0, 0, 0, 0.03);
    border: 1px solid rgba(92, 70, 50, 0.28);
    border-radius: 3px;
    cursor: pointer;
    flex-shrink: 0;
    user-select: none;
    transition: color 0.15s, border-color 0.15s, background 0.15s;
}

.msg-json-tag:hover,
.msg-json-tag.pinned {
    color: var(--ink-main);
    border-color: var(--border-ink);
    background: var(--bg-panel-alt);
}

.msg-tag-tooltip {
    display: none;
    position: fixed;
    max-width: 420px;
    max-height: 280px;
    overflow-y: auto;
    padding: 8px 11px;
    background: var(--bg-panel);
    color: var(--ink-main);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    box-shadow: var(--shadow-panel);
    font-family: var(--font-mono);
    font-size: 11px;
    line-height: 1.45;
    white-space: pre-wrap;
    word-break: break-word;
    z-index: 200;
    pointer-events: none;
    user-select: text;
}

.msg-tag-tooltip.pinned {
    pointer-events: auto;
    border-color: var(--col-leo);
}

.input-area,
.input-bar {
    min-height: 50px;
    padding: 7px 10px;
    background: var(--bg-panel);
    border-top: 1px solid var(--border-ink);
    display: flex;
    gap: 8px;
    align-items: center;
}

/* ОБЁРТКА ЛЕНТЫ ЧАТА И КНОПКИ ИСТОРИИ / КЭША */
.chat-stream-wrap {
    position: relative;
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    min-height: 0;
}

.chat-history-btn {
    align-self: center;
    padding: 4px 12px;
    font-family: var(--font-mono);
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-main);
    background: var(--bg-panel-alt);
    border: 1px solid var(--border-ink);
    border-radius: 3px;
    cursor: pointer;
    z-index: 10;
    box-shadow: var(--shadow-panel);
    transition: background 0.15s;
}

.chat-history-btn:hover {
    background: var(--bg-panel);
    border-color: var(--col-leo);
}

.top-load-btn {
    margin: 6px 0 0 0;
    flex-shrink: 0;
}

.bottom-clear-btn {
    position: absolute;
    bottom: 10px;
    right: 16px;
    border-color: var(--col-leo);
}

/* МНОГОСТРОЧНЫЙ ВВОД И КОМПАКТНЫЕ БЛОКИ КОДА */
textarea.text-input {
    resize: none;
    overflow-y: auto;
    min-height: 34px;
    max-height: 120px;
    line-height: 1.35;
    padding-top: 7px;
    padding-bottom: 7px;
    font-family: inherit;
}

.msg pre {
    margin: 4px 0;
    padding: 8px 10px;
    max-height: 340px;
    overflow: auto;
    background: rgba(25, 20, 15, 0.85);
    color: #e6dfd5;
    border: 1px solid var(--border-ink);
    border-radius: 4px;
    font-family: var(--font-mono);
    font-size: 11.5px;
    line-height: 1.35;
    white-space: pre;
}

.msg pre code {
    background: transparent;
    padding: 0;
    border: none;
    color: inherit;
    font-size: inherit;
}

.msg .code-footnote {
    margin: 2px 0 6px 2px;
    font-size: 11px;
    font-style: italic;
    color: var(--ink-muted);
    line-height: 1.25;
}

/* БЕЙДЖ ЯЗЫКА, ПОДСВЕТКА КОДА И РАЗДЕЛИТЕЛЬ */
.code-block-wrap {
    position: relative;
    margin: 4px 0;
    overflow: hidden;
}
.code-block-wrap pre {
    margin: 0;
    padding-top: 22px;
}
.code-lang-badge {
    position: absolute;
    top: 0;
    right: 0;
    padding: 2px 8px;
    font-family: var(--font-mono);
    font-size: 9.5px;
    font-weight: 700;
    letter-spacing: 0.5px;
    color: #b8aea0;
    background: rgba(45, 38, 30, 0.95);
    border-bottom-left-radius: 4px;
    border-top-right-radius: 3px;
    border-left: 1px solid var(--border-ink);
    border-bottom: 1px solid var(--border-ink);
    pointer-events: none;
    z-index: 2;
}
.hl-kw  { color: #e09f5a; font-weight: 600; }
.hl-str { color: #9ec87a; }
.hl-com { color: #7e776d; font-style: italic; }
.hl-num { color: #7bb6d9; }
.hl-tag { color: #d97b7b; }

.msg-hr {
    border: none;
    border-top: 1px dashed var(--border-ink);
    margin: 8px 0;
    opacity: 0.65;
}

/* ================= КАРУСЕЛЬ РЕЖИМОВ И БЛОКИРОВКА «ХОД» ================= */
.mode-carousel-btn {
    width: 108px;
    height: 36px;
    flex-shrink: 0;
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    font-family: var(--font-ui);
    font-size: 12px;
    font-weight: 700;
    color: var(--ink-main);
    cursor: pointer;
    text-align: center;
    transition: background 0.15s, border-color 0.15s;
}
.mode-carousel-btn:hover { background: var(--bg-panel); border-color: var(--col-leo); }
.mode-carousel-btn[data-mode="COMBAT_ROUND"] { border-color: var(--col-raph); color: var(--col-raph); }
.mode-carousel-btn[data-mode="WORLD_PULSE"]  { border-color: var(--col-mike); }
.send-btn:disabled { opacity: 0.45; cursor: not-allowed; pointer-events: none; }

/* ================= 4-ЦВЕТНЫЕ ПЛАШКИ АГЕНТОВ В НИЖНЕЙ ПОЛОСЕ ================= */
.agent-badges-list { display: flex; gap: 6px; align-items: center; }
.agent-status-chip {
    display: inline-flex; align-items: center; gap: 5px;
    padding: 2px 8px; border-radius: 3px; font-size: 11px; font-weight: 600;
    border: 1px solid var(--border-ink); background: var(--bg-panel);
    cursor: help; transition: background 0.2s, border-color 0.2s;
}
.agent-status-chip .chip-dot { width: 7px; height: 7px; border-radius: 50%; flex-shrink: 0; }
.agent-status-chip.st-idle         { border-color: #2e8b57; background: rgba(46, 139, 87, 0.12); }
.agent-status-chip.st-idle .chip-dot { background: #2e8b57; }
.agent-status-chip.st-working      { border-color: #d4a017; background: rgba(212, 160, 23, 0.18); }
.agent-status-chip.st-working .chip-dot { background: #d4a017; animation: pulseDot 1s infinite; }
.agent-status-chip.st-slow         { border-color: #e67e22; background: rgba(230, 126, 34, 0.22); }
.agent-status-chip.st-slow .chip-dot { background: #e67e22; }
.agent-status-chip.st-error        { border-color: #c0392b; background: rgba(192, 57, 43, 0.18); color: #a93226; }
.agent-status-chip.st-error .chip-dot { background: #c0392b; }
@keyframes pulseDot { 0%, 100% { opacity: 1; } 50% { opacity: 0.3; } }

/* ================= СТРОКА ПРИСУТСТВИЯ РАССКАЗЧИКА ВНИЗУ ЧАТА ================= */
.narrator-presence-bar {
    display: flex; align-items: center; justify-content: space-between; gap: 12px;
    padding: 4px 16px; min-height: 26px;
    background: var(--bg-panel-alt); border-top: 1px dashed rgba(92, 70, 50, 0.3);
    font-size: 11.5px; font-family: var(--font-mono); flex-shrink: 0;
}
.presence-anim-track {
    flex: 1; height: 18px; position: relative; overflow: hidden;
    border-bottom: 1px dotted rgba(92, 70, 50, 0.35);
}
.presence-anim-sprite {
    position: absolute; bottom: 1px; left: 0; font-size: 13px;
    animation: driveAcross 6s linear infinite;
}
@keyframes driveAcross { 0% { left: -24px; } 100% { left: 100%; } }
.presence-status-label { font-weight: 700; white-space: nowrap; flex-shrink: 0; }
.presence-status-label.st-writing { color: var(--ink-main); }
.presence-status-label.st-waiting { color: #b7860b; }
.presence-status-label.st-offline { color: #c0392b; }

/* ================= ВИЗИТКА АГЕНТА (АВАТАР + ИМЯ С ОБТЕКАНИЕМ) ================= */
.msg-agent-card {
    float: left; width: 64px; margin: 0 12px 4px 0;
    display: flex; flex-direction: column; align-items: center; gap: 3px;
    user-select: none;
}
.msg-agent-avatar {
    width: 44px; height: 44px; border-radius: 4px;
    border: 1.5px solid var(--border-ink); background: var(--bg-panel-alt);
    object-fit: cover; display: flex; align-items: center; justify-content: center;
    font-size: 20px; overflow: hidden;
}
.msg-agent-name {
    font-family: var(--font-ui); font-size: 10.5px; font-weight: 700;
    text-align: center; max-width: 64px; overflow: hidden;
    text-overflow: ellipsis; white-space: nowrap;
}
.msg.narrator::after { content: ""; display: table; clear: both; }

textarea.text-input:disabled {
    opacity: 0.55;
    cursor: not-allowed;
    background: var(--bg-drawer);
}

.chat-link {
    color: var(--col-leo);
    font-weight: 600;
    text-decoration: underline dotted;
    cursor: pointer;
}
.chat-link:hover {
    text-decoration: underline solid;
    filter: brightness(1.15);
}

.presence-anim-sprite.is-halted {
    animation-play-state: paused !important;
    left: 48% !important;
    filter: drop-shadow(0 0 3px rgba(192, 57, 43, 0.7));
}

```

---
## File: `data/client/pages/central/chat/chat.html`
```html
<div class="chat-stream-wrap">
  <button type="button" class="chat-history-btn top-load-btn" id="btnLoadMoreChat" style="display:none;">▲ Прогрузить больше</button>
  <div class="chat-area" id="chatStream"></div>
  <button type="button" class="chat-history-btn bottom-clear-btn" id="btnClearChatCache" style="display:none;">▼ Вернуться вниз и стереть кэш</button>

  <div class="narrator-presence-bar" id="narratorPresenceBar" style="display:none;">
    <div class="presence-anim-track" id="presenceAnimTrack">
      <span class="presence-anim-sprite" id="presenceAnimSprite">🛒</span>
    </div>
    <div class="presence-status-label" id="presenceStatusLabel">Пишет...</div>
  </div>
</div>

<div class="status-band" id="statusBand">
  <div class="band-counters">
    <span id="drawerArrow">▲ Лог агентов</span>
    <div class="agent-badges-list" id="agentStatusBadges"></div>
  </div>
  <div class="net-status-wrap">
    <span class="net-dot offline" id="netStatusDot"></span>
    <span id="pipelineState">DISCONNECTED • Ожидание сети</span>
  </div>
</div>

<div class="input-area">
  <button type="button" class="mode-carousel-btn" id="btnInteractionMode" data-mode="FREE_ROAM" title="Нажмите для смены режима интеракции (применится при нажатии «Ход»)">Свободный</button>
  <textarea class="text-input" id="userInput" rows="1" placeholder="Опишите действие персонажа..."></textarea>
  <button type="button" class="send-btn" id="sendBtn">Ход</button>
</div>

```

---
## File: `data/client/pages/central/codex/codex.html`
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Title</title>
</head>
<body>
    <div class="empty-placeholder">База знаний мира: NPC, локации, хроника сессий</div>
</body>
</html>
```

---
## File: `data/client/pages/central/settings/settings-desktop.html`
```html
<div class="settings-layout">

    <div class="acc-section" id="accStyle">
        <button class="acc-header" type="button">
            <span><span class="acc-arrow">▸</span> Графика</span>
            <span class="acc-summary" id="accStyleSummary">Leonardo C0dex (TL3)</span>
        </button>
        <div class="acc-body">
            <div class="style-controls-row">
                <select class="mini-input style-filter-select" id="cfgStyleCategory" title="Категория стиля">
                    <option value="all">Все стили</option>
                    <option value="tl">Технологические (TL)</option>
                    <option value="special">Особые</option>
                    <option value="custom">Пользовательские</option>
                </select>

                <div class="custom-style-dropdown" id="customStyleDropdown">
                    <button type="button" class="mini-input style-dropdown-trigger" id="styleDropdownTrigger">
                        <img class="style-icon-img" id="activeStyleIcon" src="" alt="" style="display:none;">
                        <span class="style-dropdown-label" id="activeStyleLabel">Выбор стиля...</span>
                        <span>▾</span>
                    </button>
                    <div class="style-dropdown-menu" id="styleDropdownMenu"></div>
                </div>

                <button type="button" class="send-btn style-confirm-btn" id="btnConfirmStyle" disabled>✔ Подтвердить</button>
            </div>

            <div class="graphics-ergo-row">
                <div class="gfx-col-centered">
                    <span class="gfx-lbl-center">Шрифт</span>
                    <div class="font-carousel-horiz" title="Масштаб всех шрифтов интерфейса (80% – 150%)">
                        <button type="button" id="btnFontDown">−</button>
                        <span id="lblFontScale">100%</span>
                        <button type="button" id="btnFontUp">+</button>
                    </div>
                </div>

                <div class="gfx-col-centered">
                    <label class="gfx-lbl-center" for="inpChatDomLimit"># сообщений</label>
                    <input type="text" inputmode="numeric" class="mini-input gfx-num-input" id="inpChatDomLimit" value="20" maxlength="4">
                </div>

                <div class="gfx-toggles-col">
                    <label class="toggle-row" title="Всегда разворачивать окно на максимальный размер экрана">
                        <input type="checkbox" class="toggle-input" id="cfgFullscreenToggle" checked>
                        <span class="toggle-pill"></span>
                        <span>Полноэкранный режим</span>
                    </label>

                    <label class="toggle-row" title="Переключиться на интерфейс для мобильных устройств">
                        <input type="checkbox" class="toggle-input" id="cfgMobileModeToggle">
                        <span class="toggle-pill"></span>
                        <span>Мобильная версия интерфейса</span>
                    </label>
                </div>
            </div>
        </div>
    </div>

    <div class="acc-section" id="accNetwork">
        <button class="acc-header" type="button">
            <span><span class="acc-arrow">▸</span> Сеть</span>
            <span class="acc-summary" id="accNetSummary">Статус: Клиент • AES-256: ВКЛ</span>
        </button>
        <div class="acc-body">
            <div class="net-split-cols">

                <div class="net-col-box">
                    <div class="field-group">
                        <label>Токен</label>
                        <input type="text" class="mini-input" id="cfgClientToken" placeholder="Вставьте токен доступа...">
                    </div>

                    <div class="dual-input">
                        <div class="field-group" style="flex:2;">
                            <label>IP сервера</label>
                            <input type="text" class="mini-input" id="cfgServerIp" placeholder="127.0.0.1">
                        </div>
                        <div class="field-group" style="flex:1;">
                            <label>Порт сервера</label>
                            <input type="text" class="mini-input" id="cfgServerPort" placeholder="8080">
                        </div>
                    </div>

                    <label class="toggle-row" title="Включить/отключить шифрование трафика">
                        <input type="checkbox" class="toggle-input" id="cfgEncryptionToggle" checked>
                        <span class="toggle-pill enc-pill"></span>
                        <span>Шифрование трафика (AES-256-GCM)</span>
                    </label>

                    <label class="toggle-row" title="Инструменты разработчика (F12) при следующем запуске окна">
                        <input type="checkbox" class="toggle-input" id="cfgDevModeToggle">
                        <span class="toggle-pill"></span>
                        <span>Режим разработчика для окна <small style="color:var(--ink-muted);">(после перезапуска)</small></span>
                    </label>

                    <button type="button" class="send-btn net-save-btn" id="btnSaveNetwork" disabled>✔ Сохранить изменения</button>
                </div>

                <div class="net-col-box">
                    <div class="triple-input">
                        <div class="field-group">
                            <label>Внутренний IP</label>
                            <input type="text" class="mini-input copyable-field" id="infoClientLocalIp" value="—" readonly title="Нажмите, чтобы скопировать">
                        </div>
                        <div class="field-group">
                            <label>Внешний IP</label>
                            <input type="text" class="mini-input copyable-field" id="infoClientExtIp" value="—" readonly title="Нажмите, чтобы скопировать">
                        </div>
                        <div class="field-group">
                            <label>Порт (config.json)</label>
                            <input type="text" class="mini-input copyable-field" id="infoConfigPort" value="—" readonly title="Нажмите, чтобы скопировать">
                        </div>
                    </div>

                    <div class="field-group" style="flex:1;">
                        <div class="tokens-header-row">
                            <label>Токены сервера</label>
                            <button type="button" class="pill-btn btn-gen-token" id="btnGenerateToken" style="display:none;">+ Сгенерировать новый ключ</button>
                        </div>
                        <div class="token-registry-box four-rows" id="cfgServerTokensList">
                            <div class="empty-placeholder">Нет данных с сервера</div>
                        </div>
                    </div>
                </div>

            </div>
            <div class="net-telemetry-bar" id="netTelemetryBar">
                <div class="telemetry-cell" data-tip="WebSocket-пакеты: принято от клиентов / отправлено клиентам за текущую сессию">
                    <span class="tele-label">WS:</span>
                    <span class="tele-val" id="teleWsTraffic">↓ 0 / ↑ 0</span>
                </div>

                <div class="telemetry-cell" id="teleCellBlocked" data-tip="Блокированные: отклонено попыток входа с неверным или отозванным токеном">
                    <span class="tele-label">Блок:</span>
                    <span class="tele-val" id="teleBlocked">0</span>
                </div>

                <div class="telemetry-cell" id="teleCellSpam" data-tip="Спам: сообщения от своих клиентов, отброшенные из-за превышения лимита в секунду">
                    <span class="tele-label">Спам:</span>
                    <span class="tele-val" id="teleSpam">0</span>
                </div>

                <div class="telemetry-cell" id="teleCellBad" data-tip="Битые: пакеты с ошибкой расшифровки AES, превышением длины или кривой структурой JSON">
                    <span class="tele-label">Битых:</span>
                    <span class="tele-val" id="teleBad">0</span>
                </div>

                <div class="telemetry-cell" data-tip="HTTP API: среднее и максимальное время ответа сервера на запросы интерфейса">
                    <span class="tele-label">API:</span>
                    <span class="tele-val" id="teleHttpLatency">0 мс</span>
                </div>

                <div class="telemetry-cell" data-tip="ИИ-агенты: выполнено игровых циклов, среднее время ответа и срабатываний Дублёров">
                    <span class="tele-label">ИИ:</span>
                    <span class="tele-val" id="teleAiStats">0 ход.</span>
                </div>

                <button type="button" class="pill-btn tele-reset-btn" id="btnResetMetrics" data-tip="Обнулить счётчики телеметрии за текущую сессию">↺ Сброс</button>
            </div>
        </div>
    </div>

    <div class="acc-section open" id="accAgents">
        <button class="acc-header" type="button">
            <span><span class="acc-arrow">▾</span> ИИ-АГЕНТЫ</span>
            <span class="acc-summary" id="accAgentsSummary">Настройки агентов и их дублёров</span>
        </button>
        <div class="acc-body" id="agentsSettingsMount">
            <div class="empty-placeholder">Пульт управления ИИ-агентами готов к наполнению</div>
        </div>
    </div>

</div>

```

---
## File: `data/client/pages/central/settings/settings-mobile.html`
```html
<div class="settings-layout">

    <div class="acc-section open" id="accStyle">
        <button class="acc-header" type="button">
            <span><span class="acc-arrow">▾</span> Визуальный стиль</span>
            <span class="acc-summary" id="accStyleSummary">Кодекс Леонардо (TL3)</span>
        </button>
        <div class="acc-body">
            <div class="style-controls-row" style="flex-wrap:wrap;">
                <select class="mini-input style-filter-select" id="cfgStyleCategory" style="width:100%;">
                    <option value="all">Все стили</option>
                    <option value="tl">Технологические (TL)</option>
                    <option value="special">Особые</option>
                    <option value="custom">Пользовательские</option>
                </select>

                <div class="custom-style-dropdown" id="customStyleDropdown" style="min-width:160px;">
                    <button type="button" class="mini-input style-dropdown-trigger" id="styleDropdownTrigger">
                        <img class="style-icon-img" id="activeStyleIcon" src="" alt="" style="display:none;">
                        <span class="style-dropdown-label" id="activeStyleLabel">Выбор стиля...</span>
                        <span>▾</span>
                    </button>
                    <div class="style-dropdown-menu" id="styleDropdownMenu"></div>
                </div>

                <button type="button" class="send-btn style-confirm-btn" id="btnConfirmStyle" disabled>✔ Применить</button>
            </div>

            <label class="toggle-row">
                <input type="checkbox" class="toggle-input" id="cfgMobileModeToggle" checked>
                <span class="toggle-pill"></span>
                <span>Мобильная версия интерфейса</span>
            </label>
        </div>
    </div>

    <div class="acc-section open" id="accNetwork">
        <button class="acc-header" type="button">
            <span><span class="acc-arrow">▾</span> Подключение к серверу</span>
            <span class="acc-summary" id="accNetSummary">Статус: Клиент • AES-256: ВКЛ</span>
        </button>
        <div class="acc-body">
            <div class="net-col-box">
                <div class="field-group">
                    <label>Токен доступа</label>
                    <input type="text" class="mini-input" id="cfgClientToken" placeholder="Вставьте ключ от хоста...">
                </div>

                <div class="dual-input">
                    <div class="field-group" style="flex:2;">
                        <label>IP сервера</label>
                        <input type="text" class="mini-input" id="cfgServerIp" placeholder="192.168.1.X">
                    </div>
                    <div class="field-group" style="flex:1;">
                        <label>Порт</label>
                        <input type="text" class="mini-input" id="cfgServerPort" placeholder="8080">
                    </div>
                </div>

                <label class="toggle-row">
                    <input type="checkbox" class="toggle-input" id="cfgEncryptionToggle" checked>
                    <span class="toggle-pill enc-pill"></span>
                    <span>Шифрование трафика (AES-256-GCM)</span>
                </label>

                <button type="button" class="send-btn net-save-btn" id="btnSaveNetwork" disabled>✔ Сохранить и подключиться</button>
            </div>
        </div>
    </div>

</div>

```

---
## File: `data/client/pages/central/settings/settings.css`
```css
/* ================= ОБЩИЕ СТИЛИ НАСТРОЕК (DESKTOP & MOBILE) ================= */
.settings-layout {
    display: flex;
    flex-direction: column;
    gap: 8px;
    overflow-y: auto;
}

.acc-section {
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    overflow: hidden;
    flex-shrink: 0;
}

.acc-section.open {
    overflow: visible;
}

.acc-header {
    width: 100%;
    padding: 9px 12px;
    background: transparent;
    border: none;
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-family: var(--font-serif);
    font-size: 12px;
    font-weight: bold;
    text-transform: uppercase;
    letter-spacing: 0.6px;
    color: var(--ink-main);
    cursor: pointer;
    transition: background 0.15s;
}

.acc-header:hover {
    background: rgba(0, 0, 0, 0.04);
}

.acc-section.open .acc-header {
    border-bottom: 1px solid var(--border-ink);
    background: var(--bg-panel);
}

.acc-summary {
    font-family: var(--font-mono);
    font-size: 11px;
    font-weight: normal;
    text-transform: none;
    letter-spacing: 0;
    color: var(--ink-muted);
}

.acc-body {
    display: none;
    padding: 12px;
    flex-direction: column;
    gap: 10px;
}

.acc-section.open .acc-body {
    display: flex;
}

/* ================= ВИЗУАЛЬНЫЙ СТИЛЬ И МОБИЛЬНЫЙ РЕЖИМ ================= */
.style-controls-row {
    display: flex;
    gap: 8px;
    align-items: center;
}

.style-filter-select {
    width: 210px;
    flex-shrink: 0;
}

.custom-style-dropdown {
    position: relative;
    flex: 1;
}

.style-dropdown-trigger {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    text-align: left;
    background: var(--bg-panel);
}

.style-dropdown-label {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.style-icon-img {
    width: 16px;
    height: 16px;
    object-fit: contain;
    border-radius: 2px;
    flex-shrink: 0;
}

.style-dropdown-menu {
    display: none;
    position: absolute;
    top: calc(100% + 4px);
    left: 0;
    right: 0;
    max-height: 190px;
    overflow-y: auto;
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    box-shadow: var(--shadow-panel);
    z-index: 50;
    flex-direction: column;
}

.custom-style-dropdown.open .style-dropdown-menu {
    display: flex;
}

.style-dropdown-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 7px 10px;
    background: transparent;
    border: none;
    border-bottom: 1px solid rgba(0, 0, 0, 0.08);
    font-family: var(--font-ui);
    font-size: 12px;
    color: var(--ink-main);
    cursor: pointer;
    text-align: left;
}

.style-dropdown-item:last-child {
    border-bottom: none;
}

.style-dropdown-item:hover {
    background: var(--bg-panel-alt);
}

.style-dropdown-item.active {
    background: var(--col-leo);
    color: #fff;
    font-weight: bold;
}

.style-confirm-btn {
    height: 30px;
    padding: 0 12px;
    flex-shrink: 0;
}

.style-confirm-btn:disabled {
    opacity: 0.45;
    cursor: default;
}

/* ================= СЕТЬ (ДВЕ КОЛОНКИ) ================= */
.net-split-cols {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
}

.net-col-box {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.field-group {
    display: flex;
    flex-direction: column;
    gap: 3px;
}

.field-group label {
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-muted);
}

.dual-input {
    display: flex;
    gap: 8px;
}

.triple-input {
    display: grid;
    grid-template-columns: 1fr 1fr 0.85fr;
    gap: 6px;
}

.mini-input.dirty-field {
    border: 1.5px solid #c0392b !important;
    box-shadow: 0 0 4px rgba(192, 57, 43, 0.35);
}

/* ТУМБЛЕРЫ */
.toggle-row {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    color: var(--ink-main);
    cursor: pointer;
    padding: 2px 0;
}

.toggle-input {
    display: none;
}

.toggle-pill {
    width: 34px;
    height: 18px;
    background: #8a8175;
    border: 1px solid var(--border-ink);
    border-radius: 10px;
    position: relative;
    flex-shrink: 0;
    transition: background 0.2s;
}

.toggle-pill::after {
    content: '';
    position: absolute;
    top: 2px;
    left: 2px;
    width: 12px;
    height: 12px;
    background: #fff;
    border-radius: 50%;
    transition: transform 0.2s;
}

.toggle-input:checked + .toggle-pill {
    background: var(--col-leo);
}

.toggle-input:checked + .toggle-pill::after {
    transform: translateX(16px);
}

.toggle-pill.enc-pill {
    background: #c0392b;
}

.toggle-input:checked + .toggle-pill.enc-pill {
    background: #2e8b57;
}

.net-save-btn {
    height: 30px;
    margin-top: auto;
}

.net-save-btn:disabled {
    opacity: 0.45;
    cursor: default;
}

/* КОПИРУЕМЫЕ ПОЛЯ СПРАВА */
.copyable-field {
    cursor: pointer;
    font-family: var(--font-mono);
    font-size: 11px;
    text-align: center;
    transition: background 0.15s, border-color 0.15s;
}

.copyable-field:hover {
    border-color: var(--col-leo);
}

.copyable-field.copied {
    background: #2e8b57;
    color: #fff;
}

/* СПИСОК ТОКЕНОВ СЕРВЕРА (ФИКСИРОВАННАЯ ВЫСОТА + СКРОЛЛ) */
.tokens-header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.btn-gen-token {
    padding: 2px 8px;
    font-size: 10.5px;
}

.token-registry-box.four-rows {
    background: var(--bg-panel);
    border: 1px solid var(--border-ink);
    border-radius: 3px;
    padding: 4px 6px;
    height: 148px;
    min-height: 148px;
    max-height: 148px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    justify-content: flex-start;
    gap: 4px;
    font-family: var(--font-mono);
    font-size: 11px;
}

.token-registry-box .empty-placeholder {
    border: none;
    padding: 0;
    margin: auto 0;
}

.server-token-row {
    display: flex;
    align-items: center;
    gap: 7px;
    padding: 3px 6px;
    background: var(--bg-panel-alt);
    border: 1px solid rgba(0, 0, 0, 0.12);
    border-radius: 3px;
    min-height: 24px;
    flex-shrink: 0;
}

.token-ip-tag {
    color: #2e8b57;
    font-weight: bold;
    flex-shrink: 0;
}

.token-key-text {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.token-actions-group {
    display: flex;
    gap: 4px;
    flex-shrink: 0;
}

.token-copy-btn {
    background: transparent;
    border: 1px solid var(--border-ink);
    border-radius: 3px;
    padding: 1px 5px;
    font-size: 11px;
    cursor: pointer;
    color: var(--ink-main);
}

.token-copy-btn:hover {
    background: var(--col-leo);
    color: #fff;
}

.btn-ban-token:hover {
    background: #c0392b;
    color: #fff;
    border-color: #c0392b;
}

.token-host-badge {
    font-size: 10.5px;
    color: var(--ink-muted);
    padding: 1px 6px;
    border: 1px dashed var(--border-ink);
    border-radius: 3px;
    flex-shrink: 0;
    user-select: none;
}

/* ================= ГОРИЗОНТАЛЬНАЯ ПАНЕЛЬ ТЕЛЕМЕТРИИ СЕТИ ================= */
.net-telemetry-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
    margin-top: 2px;
    padding-top: 8px;
    border-top: 1px dashed rgba(0, 0, 0, 0.22);
    background: transparent;
    font-family: var(--font-mono);
    font-size: 11px;
}

.telemetry-cell {
    position: relative;
    display: inline-flex;
    align-items: center;
    gap: 5px;
    padding: 2px 4px;
    background: transparent;
    border: none;
    cursor: help;
    user-select: none;
}

.telemetry-cell:hover .tele-label {
    color: var(--ink-main);
    text-decoration: underline dotted;
}

.tele-label {
    color: var(--ink-muted);
}

.tele-val {
    font-weight: bold;
    color: var(--ink-main);
}

.telemetry-cell.has-warn .tele-val {
    color: #c0392b;
    text-decoration: underline;
}

.tele-reset-btn {
    padding: 2px 8px;
    font-size: 10.5px;
    background: transparent;
}

.telemetry-cell.has-warn {
    border-color: #c0392b;
    background: rgba(192, 57, 43, 0.1);
}

/* Мгновенная всплывающая подсказка по наведению */
[data-tip] {
    position: relative;
}

[data-tip]:hover::after {
    content: attr(data-tip);
    position: absolute;
    bottom: calc(100% + 6px);
    left: 50%;
    transform: translateX(-50%);
    width: max-content;
    max-width: 220px;
    white-space: normal;
    line-height: 1.3;
    padding: 5px 8px;
    background: var(--bg-panel);
    color: var(--ink-main);
    border: var(--border-heavy);
    border-radius: 3px;
    box-shadow: var(--shadow-panel);
    font-family: var(--font-ui);
    font-size: 11px;
    font-weight: normal;
    z-index: 120;
    pointer-events: none;
}

.net-telemetry-bar > [data-tip]:first-child:hover::after {
    left: 0;
    transform: none;
}

.net-telemetry-bar > [data-tip]:last-child:hover::after {
    left: auto;
    right: 0;
    transform: none;
}

/* ================= ГРАФИКА: ГОРИЗОНТАЛЬНАЯ КАРУСЕЛЬ И ЭРГОНОМИКА ================= */
.graphics-ergo-row {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-wrap: wrap;
}
.gfx-col-centered {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
}
.gfx-lbl-center {
    font-size: 0.7rem;
    font-weight: 600;
    color: var(--ink-muted);
    text-align: center;
}
.font-carousel-horiz {
    height: 30px;
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    display: inline-flex;
    align-items: center;
    overflow: hidden;
    user-select: none;
}
.font-carousel-horiz button {
    width: 28px;
    height: 100%;
    border: none;
    background: var(--bg-panel-alt);
    color: var(--ink-main);
    font-size: 0.85rem;
    font-weight: 700;
    cursor: pointer;
}
.font-carousel-horiz button:hover {
    background: var(--col-leo);
    color: #fff;
}
.font-carousel-horiz span {
    min-width: 48px;
    text-align: center;
    font-family: var(--font-mono);
    font-size: 0.75rem;
    font-weight: 700;
}
.gfx-num-input {
    width: 86px;
    height: 30px;
    font-family: var(--font-mono);
    text-align: center;
    font-weight: 700;
}
.gfx-toggles-col {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

/* ================= ГРАФИКА: ГОРИЗОНТАЛЬНАЯ КАРУСЕЛЬ И ЭРГОНОМИКА ================= */
.graphics-ergo-row {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-wrap: wrap;
}
.gfx-col-centered {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
}
.gfx-lbl-center {
    font-size: 0.7rem;
    font-weight: 600;
    color: var(--ink-muted);
    text-align: center;
}
.font-carousel-horiz {
    height: 30px;
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    display: inline-flex;
    align-items: center;
    overflow: hidden;
    user-select: none;
}
.font-carousel-horiz button {
    width: 28px;
    height: 100%;
    border: none;
    background: var(--bg-panel-alt);
    color: var(--ink-main);
    font-size: 0.85rem;
    font-weight: 700;
    cursor: pointer;
}
.font-carousel-horiz button:hover {
    background: var(--col-leo);
    color: #fff;
}
.font-carousel-horiz span {
    min-width: 48px;
    text-align: center;
    font-family: var(--font-mono);
    font-size: 0.75rem;
    font-weight: 700;
}
.gfx-num-input {
    width: 86px;
    height: 30px;
    font-family: var(--font-mono);
    text-align: center;
    font-weight: 700;
}
.gfx-toggles-col {
    display: flex;
    flex-direction: column;
    gap: 6px;
}
```

---
## File: `data/client/pages/central/tactics/tactics.html`
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Title</title>
</head>
<body>
    <div class="empty-placeholder">Тактическая гекс-сетка боя</div>
</body>
</html>
```

---
## File: `data/client/pages/central/worldmap/worldmap.html`
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Title</title>
</head>
<body>
<div class="empty-placeholder">Карта региона и маршрутов</div>
</body>
</html>
```

---
## File: `data/client/pages/left/character-sheet/character.css`
```css
/* ================= ОБЩИЙ ВИДЖЕТ: ЛИСТ ПЕРСОНАЖА GURPS (DESKTOP & MOBILE) ================= */
.paperdoll-box {
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    height: 165px;
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 8px;
}

.stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 6px;
}

.stat-cell {
    background: var(--bg-panel-alt);
    border: 1px solid var(--border-ink);
    border-radius: 3px;
    padding: 6px 4px;
    text-align: center;
}

.stat-lbl {
    font-size: 10px;
    color: var(--ink-muted);
    font-weight: bold;
}

.stat-val {
    font-size: 15px;
    font-weight: bold;
    font-family: var(--font-serif);
}

.bars-box {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 5px;
}

```

---
## File: `data/client/pages/left/character-sheet/character.html`
```html
<div class="panel-tabs" data-panel="left">
  <button class="tab-btn active" data-tab="left-status">Статус</button>
  <button class="tab-btn" data-tab="left-skills">Навыки</button>
  <button class="tab-btn" data-tab="left-gear">Снаряжение</button>
</div>
<div class="panel-body">
  <div class="tab-pane active" id="left-status">
    <div class="sec-title"><span>Анатомия и Атрибуты</span><span>GURPS</span></div>
    <div class="paperdoll-box" id="paperdollContainer"><div class="empty-placeholder">Нет активного персонажа</div></div>
    <div class="stats-grid" id="statsGrid">
      <div class="stat-cell"><div class="stat-lbl">ST</div><div class="stat-val">—</div></div>
      <div class="stat-cell"><div class="stat-lbl">DX</div><div class="stat-val">—</div></div>
      <div class="stat-cell"><div class="stat-lbl">IQ</div><div class="stat-val">—</div></div>
      <div class="stat-cell"><div class="stat-lbl">HT</div><div class="stat-val">—</div></div>
    </div>
    <div class="bars-box" id="barsContainer"></div>
    <div class="sec-title"><span>Активные Модификаторы</span></div>
    <div class="tag-list" id="modifiersList"></div>
  </div>
  <div class="tab-pane" id="left-skills">
    <div class="sec-title"><span>Умения и Черты</span></div>
    <div class="list-stack" id="skillsList"><div class="empty-placeholder">Список навыков пуст</div></div>
  </div>
  <div class="tab-pane" id="left-gear">
    <div class="sec-title"><span>Инвентарь и Защита (DR)</span></div>
    <div class="list-stack" id="gearList"><div class="empty-placeholder">Снаряжение не загружено</div></div>
  </div>
</div>

```

---
## File: `data/client/pages/right/dice-tray/dice-tray.css`
```css
/* ================= ОБЩИЙ ВИДЖЕТ: ЛОТОК ДАЙСОВ (DESKTOP & MOBILE) ================= */
.dice-tray-body {
    flex: 1;
    padding: 12px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    gap: 10px;
    background: var(--bg-panel);
}

.tray-section {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.tray-section.flex-grow {
    flex: 1;
    min-height: 80px;
}

.tray-sub {
    font-size: 11px;
    font-weight: 600;
    color: var(--ink-muted);
}

.roll-controls {
    display: flex;
    gap: 6px;
}

.formula-input {
    width: 72px;
    text-align: center;
    font-family: var(--font-mono);
    font-weight: bold;
}

.tray-drawer-tab {
    height: 36px;
    background: var(--bg-panel-alt);
    border: none;
    border-top: var(--border-heavy);
    padding: 0 12px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 12px;
    font-weight: bold;
    color: var(--ink-main);
    cursor: pointer;
    flex-shrink: 0;
    transition: background 0.15s;
}

.tray-drawer-tab:hover {
    filter: brightness(0.96);
}

.tray-drawer-tab.active,
.tray-drawer-tab.open {
    background: var(--col-don);
    color: #fff;
}

.tray-drawer-tab.pending {
    border-top: 3px solid var(--col-raph);
}

.tray-alert-dot {
    padding: 1px 7px;
    border-radius: 10px;
    background: var(--bg-panel);
    border: 1px solid var(--border-ink);
    font-family: var(--font-mono);
    font-size: 11px;
    color: var(--ink-main);
}

.tray-drawer-tab.pending .tray-alert-dot {
    background: var(--col-raph);
    color: #fff;
    border-color: var(--col-raph);
}

.tray-chip {
    height: 100%;
    padding: 0 10px;
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    font-family: var(--font-mono);
    font-size: 12px;
    font-weight: bold;
    color: var(--ink-main);
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 4px;
}

.tray-chip.has-items {
    border-color: var(--col-don);
    color: var(--col-don);
}

```

---
## File: `data/client/pages/right/dice-tray/dice-tray.html`
```html
<div class="panel-tabs" id="rightTopTabs" data-panel="right">
  <button class="tab-btn active" data-tab="right-scene">Сцена</button>
  <button class="tab-btn" data-tab="right-chronicle">Хроника</button>
  <button class="tab-btn" data-tab="right-inspector">Сектор</button>
</div>
<div class="panel-body" id="rightMainBody">
  <div class="tab-pane active" id="right-scene">
    <div class="sec-title"><span>Участники и Лимбика</span></div>
    <div class="list-stack" id="sceneNpcList"><div class="empty-placeholder">В сцене никого нет</div></div>
  </div>
  <div class="tab-pane" id="right-chronicle">
    <div class="sec-title"><span>Квесты и Сводка</span></div>
    <div class="list-stack" id="chronicleSummary"><div class="empty-placeholder">Записей пока нет</div></div>
  </div>
  <div class="tab-pane" id="right-inspector">
    <div class="sec-title"><span>Параметры Сектора</span></div>
    <div class="list-stack" id="sectorInspector"><div class="empty-placeholder">Нет данных о локации</div></div>
  </div>
</div>

<div class="dice-tray-body" id="diceTrayBody" style="display:none;">
  <div class="sec-title"><span>Лоток дайсов (Полу-ГМ)</span><span id="trayPendingLabel">Ожидает: 0</span></div>
  <div class="tray-section">
    <div class="tray-sub">Запросы агентов:</div>
    <div class="list-stack" id="trayRequestsList"><div class="empty-placeholder">Запросов нет</div></div>
  </div>
  <div class="tray-section">
    <div class="tray-sub">Свободный бросок:</div>
    <input type="text" class="mini-input" id="customRollGoal" placeholder="Обязательная цель броска...">
    <div class="roll-controls">
      <input type="text" class="mini-input formula-input" id="customRollFormula" value="3d6" title="Формула">
      <button class="pill-btn" id="btnAddRoll">🎲 Бросить</button>
    </div>
  </div>
  <div class="tray-section flex-grow">
    <div class="tray-sub">Накоплено перед ходом:</div>
    <div class="list-stack" id="trayAccumulatedList"></div>
  </div>
  <button class="send-btn full-width" id="btnCommitRolls">✔ Передать броски в ход</button>
</div>

<button class="tray-drawer-tab" id="btnToggleDiceTray">
  <span>🎲 Лоток дайсов</span>
  <span class="tray-alert-dot" id="trayAlertBadge">0</span>
</button>

```

---
## File: `data/client/pages/right/dice-tray/dice-tray.js`
```js
/**
 * Общий виджет «Лоток дайсов (Полу-ГМ)» для Desktop и Mobile.
 */
const DiceTrayWidget = (() => {
    let isTrayOpen = false;

    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    function toggle(forceState) {
        isTrayOpen = typeof forceState === 'boolean' ? forceState : !isTrayOpen;
        const mainBody = document.getElementById('rightMainBody');
        const trayBody = document.getElementById('diceTrayBody');
        const tabBtn = document.getElementById('btnToggleDiceTray');

        if (mainBody) mainBody.style.display = isTrayOpen ? 'none' : 'flex';
        if (trayBody) trayBody.style.display = isTrayOpen ? 'flex' : 'none';
        if (tabBtn) tabBtn.classList.toggle('active', isTrayOpen);
    }

    function render(rolls) {
        const list = document.getElementById('trayAccumulatedList');
        const count = rolls.length;
        const chipCount = document.getElementById('trayChipCount');
        const alertBadge = document.getElementById('trayAlertBadge');
        if (chipCount) chipCount.textContent = String(count);
        if (alertBadge) alertBadge.textContent = String(count);

        if (!list) return;
        list.innerHTML = '';
        if (count === 0) {
            list.innerHTML = '<div class="empty-placeholder">Лоток пуст</div>';
            return;
        }

        rolls.forEach((item, index) => {
            const row = document.createElement('div');
            row.className = 'roll-item';
            row.innerHTML = `
                <div>
                    <div class="roll-goal">${esc(item.goal)}</div>
                    <div class="roll-res">${esc(item.formula)}: <b>${item.total}</b> [${item.dice.join(' + ')}]</div>
                </div>
                <button class="roll-del-btn" title="Удалить бросок">✕</button>
            `;
            row.querySelector('.roll-del-btn').addEventListener('click', () => DataStore.removeRoll(index));
            list.appendChild(row);
        });
    }

    function init() {
        document.getElementById('btnToggleDiceTray')?.addEventListener('click', () => toggle());
        document.getElementById('inputTrayChip')?.addEventListener('click', () => toggle(true));

        document.getElementById('btnAddRoll')?.addEventListener('click', () => {
            const goalInput = document.getElementById('customRollGoal');
            const formulaInput = document.getElementById('customRollFormula');
            const res = CoreActions.rollCustomDice(goalInput.value, formulaInput.value);
            if (!res) {
                goalInput.focus();
                goalInput.style.borderColor = 'var(--col-raph)';
                return;
            }
            goalInput.style.borderColor = '';
            goalInput.value = '';
        });

        document.getElementById('btnCommitRolls')?.addEventListener('click', () => {
            if (CoreActions.commitAccumulatedRolls()) {
                toggle(false);
            }
        });

        DataStore.on('rolls:changed', render);
        render(DataStore.state.accumulatedRolls);
    }

    return { init, toggle, isOpen: () => isTrayOpen };
})();

```

---
## File: `data/client/pages/shifter/search/dock.css`
```css
/* ================= БОКОВОЙ БЫСТРЫЙ ПУЛЬТ (SHIFTER) ================= */
.side-dock-wrap {
    display: flex;
    height: 100%;
    padding: 10px 10px 10px 0;
    flex-shrink: 0;
}

.dock-handle {
    width: 24px;
    height: 100%;
    background: var(--bg-panel-alt);
    border: var(--border-heavy);
    border-radius: var(--radius-panel) 0 0 var(--radius-panel);
    color: var(--ink-muted);
    font-size: 11px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
}

.side-dock-panel {
    width: 0;
    overflow: hidden;
    background: var(--bg-panel);
    border-top: var(--border-heavy);
    border-bottom: var(--border-heavy);
    border-right: 0 solid transparent;
    border-radius: 0 var(--radius-panel) var(--radius-panel) 0;
    transition: width 0.22s ease, padding 0.22s ease;
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.side-dock-wrap.open .side-dock-panel {
    width: 240px;
    padding: 12px;
    border-right: var(--border-heavy);
}

```

---
## File: `data/client/pages/shifter/search/dock.html`
```html
<button class="dock-handle" id="btnToggleDock" title="Системная панель">◀</button>
<aside class="side-dock-panel" id="sideDockPanel">
  <div class="sec-title"><span>Быстрый пульт</span></div>
  <div class="list-stack" id="dockContent">
    <button class="pill-btn" id="btnThemeSwitch">🎭 Сменить тему</button>
    <div class="empty-placeholder">Слот системных инструментов</div>
  </div>
</aside>

```

---
## File: `data/client/widgets/settings/agents/agents-row.js`
```js
/**
 * Отрисовка одной строки роли агента (аватары, заголовки и диспетчер 4 режимов).
 */
const AgentsRow = (() => {
    function resolveAvatarUrl(roleId, slot, customAvatar) {
        const trimmed = (customAvatar || '').trim();
        if (trimmed) {
            if (trimmed.startsWith('data:') || trimmed.startsWith('http://') || trimmed.startsWith('https://')) return trimmed;
            return `/api/agent-avatar?customPath=${encodeURIComponent(trimmed)}`;
        }
        const themeId = DataStore.state.activeThemeId || 'tl03-medieval';
        return `/api/agent-avatar?theme=${encodeURIComponent(themeId)}&role=${encodeURIComponent(roleId)}&slot=${encodeURIComponent(slot)}&t=${Date.now()}`;
    }

    function applyAvatar(slotEl, roleMeta, slot, chData) {
        const frameEl = slotEl.querySelector('.agent-avatar-frame');
        const imgEl = slotEl.querySelector('.agent-avatar-img');
        const iconEl = slotEl.querySelector('.agent-avatar-icon');
        const nameEl = slotEl.querySelector('.agent-persona-name');

        nameEl.textContent = (chData.name || '').trim() || 'По умолчанию';
        nameEl.style.color = chData.accentColor || '';
        iconEl.textContent = slot === 'fallback' ? '🛡️' : roleMeta.icon;

        imgEl.onload = () => { imgEl.style.display = 'block'; iconEl.style.display = 'none'; };
        imgEl.onerror = () => { imgEl.style.display = 'none'; iconEl.style.display = 'inline'; };
        imgEl.src = resolveAvatarUrl(roleMeta.id, slot, chData.customAvatar);
    }

    function updateHeader(rowEl, roleMeta, roleState) {
        const displayName = (roleState.primary.name || '').trim() || (roleState.fallback.name || '').trim();
        rowEl.querySelector('.agent-role-title').textContent = displayName ? `${roleMeta.title} // ${displayName}` : roleMeta.title;
        const bannerEl = rowEl.querySelector('.agent-role-banner');
        if (bannerEl) {
            const accent = (roleState.primary.accentColor || '').trim() || (roleState.fallback.accentColor || '').trim();
            bannerEl.style.borderLeftColor = accent || '';
        }
    }

    function renderMode(paneEl, roleMeta, chData, onDirty) {
        const box = paneEl.querySelector('.mode-container');
        const proto = chData.protocol || 'HIDDEN_TAB';
        paneEl.querySelector('.protocol-select').value = proto;

        if (proto === 'HIDDEN_TAB') {
            renderAgentHiddenTab(box, chData, onDirty, (svc) => {
                fetch('/api/hidden-tab/auth', { method: 'POST', headers: AgentsStore.authHeaders({ 'Content-Type': 'application/json' }), body: JSON.stringify({ role: roleMeta.id, url: svc.url }) }).catch(() => {});
            });
        } else if (proto === 'BROWSER_TAB') {
            const refresh = async () => { await AgentsStore.fetchBrowsers(); renderMode(paneEl, roleMeta, chData, onDirty); };
            const launch = async (browserId) => {
                try {
                    await fetch('/api/browser-launch', {
                        method: 'POST',
                        headers: AgentsStore.authHeaders({ 'Content-Type': 'application/json' }),
                        body: JSON.stringify({ browserId })
                    });
                    const attempts = DataStore.state.netConfig.browserLaunchAttempts || 6;
                    const intervalMs = DataStore.state.netConfig.browserLaunchIntervalMs || 1200;
                    for (let attempt = 0; attempt < attempts; attempt++) {
                        await new Promise(r => setTimeout(r, intervalMs));
                        const cache = await AgentsStore.fetchBrowsers();
                        renderMode(paneEl, roleMeta, chData, onDirty);
                        const ready = (cache.browsers || []).some(b => b.id === browserId && b.cdpReady);
                        if (ready) break;
                    }
                } catch (_) {}
            };
            renderAgentBrowserTab(box, chData, AgentsStore.getBrowsers(), onDirty, refresh, launch);
        } else if (proto === 'API') {
            renderAgentApi(box, roleMeta, chData, onDirty);
        } else {
            renderAgentLocal(box, chData, onDirty);
        }
    }

    function build(tpl, roleMeta, roleState, onDirty) {
        const frag = tpl.content.cloneNode(true);
        const rowEl = frag.querySelector('.agent-role-row');
        rowEl.dataset.role = roleMeta.id;
        rowEl.querySelector('.agent-role-badge').textContent = roleMeta.badge;
        updateHeader(rowEl, roleMeta, roleState);

        const isNarrator = roleMeta.id === 'narrator';
        const modeLabel = rowEl.querySelector('.banner-parallel-toggle');
        const modeChk = rowEl.querySelector('.inp-parallel');

        if (isNarrator) {
            modeLabel.title = 'Автономный режим: Рассказчик отвечает сразу, не запуская и не ожидая других агентов';
            modeLabel.querySelector('span:last-child').textContent = 'Автономно';
            modeChk.checked = Boolean(roleState.autonomous);
            modeChk.addEventListener('change', () => { roleState.autonomous = modeChk.checked; onDirty(); });
        } else {
            modeChk.checked = Boolean(roleState.allowParallel);
            modeChk.addEventListener('change', () => { roleState.allowParallel = modeChk.checked; onDirty(); });
        }

        ['primary', 'fallback'].forEach(slot => {
            const chData = roleState[slot];
            const slotEl = rowEl.querySelector(`.agent-avatar-slot[data-channel="${slot}"]`);
            const paneEl = rowEl.querySelector(`.agent-channel-pane[data-channel="${slot}"]`);

            applyAvatar(slotEl, roleMeta, slot, chData);
            renderMode(paneEl, roleMeta, chData, onDirty);

            const timeoutInp = paneEl.querySelector('.inp-timeout-sec');
            if (timeoutInp) {
                timeoutInp.value = String(Math.max(1, Number(chData.timeoutSec) || 90));
                timeoutInp.addEventListener('input', () => {
                    timeoutInp.value = timeoutInp.value.replace(/\D+/g, '');
                    chData.timeoutSec = Math.max(1, Number(timeoutInp.value) || 1);
                    onDirty();
                });
                timeoutInp.addEventListener('change', () => {
                    const valid = Math.max(1, Number(timeoutInp.value) || 90);
                    timeoutInp.value = String(valid);
                    chData.timeoutSec = valid;
                    onDirty();
                });
            }

            const resetBox = paneEl.querySelector('.reset-chat-inline');
            const resetInp = paneEl.querySelector('.inp-reset-count');
            const cdBox = paneEl.querySelector('.cooldown-inline');
            const cdRange = paneEl.querySelector('.inp-cooldown');
            const cdLbl = paneEl.querySelector('.lbl-cooldown');

            if (isNarrator) {
                if (cdBox) cdBox.style.display = 'none';
                if (resetBox) resetBox.style.display = 'flex';
                const syncReset = () => {
                    const clean = String(resetInp.value || '').replace(/\D+/g, '');
                    const num = clean === '' ? 0 : Number(clean);
                    resetInp.value = String(num);
                    chData.maxMessagesBeforeReset = num;
                    resetInp.classList.toggle('is-zero', num === 0);
                };
                resetInp.value = String(Number(chData.maxMessagesBeforeReset ?? 0));
                syncReset();
                resetInp.addEventListener('input', () => { syncReset(); onDirty(); });
            } else {
                if (resetBox) resetBox.style.display = 'none';
                if (cdBox) cdBox.style.display = 'flex';
                const syncCd = () => {
                    const val = Number(cdRange.value);
                    chData.cooldownSec = val;
                    const jitter = Math.ceil(val * 0.1);
                    cdLbl.textContent = `${val}с (±${jitter})`;
                };
                cdRange.value = Number(chData.cooldownSec ?? 5);
                syncCd();
                cdRange.addEventListener('input', () => { syncCd(); onDirty(); });
            }

            const hasAnyPrompt = () => Boolean((chData.systemPrompt || '').trim() || (chData.turnPrompt || '').trim() || (chData.pulsePrompt || '').trim());
            const promptBtn = paneEl.querySelector('.btn-edit-prompt');
            promptBtn.classList.toggle('has-prompt', hasAnyPrompt());
            promptBtn.addEventListener('click', () => openAgentPromptModal(roleMeta, slot, chData, (upd) => {
                Object.assign(chData, upd);
                promptBtn.classList.toggle('has-prompt', hasAnyPrompt());
                onDirty();
            }));

            slotEl.addEventListener('click', () => openAgentIdentityModal(roleMeta, slot, chData, (n, a, c) => {
                chData.name = n; chData.customAvatar = a; chData.accentColor = c; updateHeader(rowEl, roleMeta, roleState); applyAvatar(slotEl, roleMeta, slot, chData); onDirty();
            }));

            paneEl.querySelector('.protocol-select').addEventListener('change', async (e) => {
                chData.protocol = e.target.value;
                if (chData.protocol === 'BROWSER_TAB') await AgentsStore.fetchBrowsers();
                renderMode(paneEl, roleMeta, chData, onDirty);
                onDirty();
            });

            if (slot === 'fallback') {
                const enToggle = paneEl.querySelector('.inp-enabled');
                enToggle.checked = Boolean(chData.enabled);
                paneEl.classList.toggle('disabled-pane', !enToggle.checked);
                enToggle.addEventListener('change', () => { chData.enabled = enToggle.checked; paneEl.classList.toggle('disabled-pane', !enToggle.checked); onDirty(); });
            }
        });

        return frag;
    }

    return { build, applyAvatar };
})();

```

---
## File: `data/client/widgets/settings/agents/agents-store.js`
```js
/**
 * Состояние, дефолты и сетевые запросы конфигурации ИИ-агентов.
 */
const AgentsStore = (() => {
    const ROLES = [
        { id: 'narrator', title: 'Рассказчик', badge: 'Мастер повествования и описания мира', icon: '📖' },
        { id: 'mechanic', title: 'Механик',    badge: 'Правила GURPS, расчёты и проверки',   icon: '⚙️' },
        { id: 'director', title: 'Режиссёр',   badge: 'Темп сцены, мотивация и лимбика NPC', icon: '🎬' },
        { id: 'critic',   title: 'Критик',     badge: 'Контроль логики и проверка противоречий', icon: '⚖️' }
    ];

    let browserCache = { cdpAvailable: false, browsers: [], endpoints: [], tabs: [] };

    function authHeaders(extra = {}) {
        const token = CoreNetwork.getToken() || DataStore.state.netConfig.token || '';
        return { ...extra, 'X-Auth-Token': token };
    }

    function defaultChannel(enabled) {
        return {
            enabled, name: '', accentColor: '', customAvatar: '',
            protocol: 'HIDDEN_TAB', hiddenService: 'gemini', hiddenUrl: 'https://google.com', hiddenStatus: 'NONE',
            endpoint: '', model: '', targetUrlPattern: '',
            apiEndpoint: 'https://openrouter.ai', apiModel: '', apiKey: '', temperature: 0.7, maxTokens: 2048, customHeaders: '',
            localEndpoint: 'http://127.0.0.1:11434', localModel: '',
            turnPrompt: '', pulsePrompt: '',
            timeoutSec: 90, cooldownSec: 5, maxMessagesBeforeReset: 0, systemPrompt: '', injectPromptOnFirstMsg: true
        };
    }

    function createDefaultState() {
        const res = {};
        ROLES.forEach(r => {
            res[r.id] = {
                autonomous: false,
                allowParallel: r.id !== 'narrator',
                primary: defaultChannel(true),
                fallback: defaultChannel(false)
            };
        });
        return res;
    }

    async function loadAgents() {
        const data = createDefaultState();
        const isActiveHost = DataStore.state.isServerHost && DataStore.state.netStatus.state === 'CONNECTED';
        if (!isActiveHost) return data;
        try {
            const r = await fetch('/api/agents', { cache: 'no-store', headers: authHeaders() });
            if (r.ok) {
                const loaded = await r.json();
                ROLES.forEach(role => {
                    if (!loaded[role.id]) return;
                    if (typeof loaded[role.id].autonomous === 'boolean') data[role.id].autonomous = loaded[role.id].autonomous;
                    if (typeof loaded[role.id].allowParallel === 'boolean') data[role.id].allowParallel = loaded[role.id].allowParallel;
                    if (loaded[role.id].primary) Object.assign(data[role.id].primary, loaded[role.id].primary);
                    if (loaded[role.id].fallback) Object.assign(data[role.id].fallback, loaded[role.id].fallback);
                });
            }
        } catch (_) {}
        return data;
    }

    async function saveAgents(agentsData) {
        const r = await fetch('/api/save-agents', {
            method: 'POST',
            headers: authHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify(agentsData)
        });
        if (!r.ok) throw new Error('Save failed');
    }

    async function fetchBrowsers() {
        const isActiveHost = DataStore.state.isServerHost && DataStore.state.netStatus.state === 'CONNECTED';
        if (!isActiveHost) return browserCache;
        try {
            const r = await fetch('/api/browser-discovery', { cache: 'no-store', headers: authHeaders() });
            if (r.ok) browserCache = await r.json();
        } catch (_) {}
        return browserCache;
    }

    return { ROLES, getBrowsers: () => browserCache, loadAgents, saveAgents, fetchBrowsers, authHeaders };
})();

```

---
## File: `data/client/widgets/settings/agents/agents.css`
```css
/* ================= КАРКАС КОМАНДЫ ИИ-АГЕНТОВ ================= */
.agents-rows-stack {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.agent-role-row {
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    overflow: hidden;
    display: flex;
    flex-direction: column;
}

.agent-role-banner {
    background: var(--bg-panel-alt);
    border-bottom: 1px solid var(--border-ink);
    padding: 5px 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 8px;
    font-family: var(--font-serif);
    font-size: 12px;
    font-weight: bold;
    letter-spacing: 0.4px;
}

.agent-banner-left {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;
}

.agent-role-badge {
    font-family: var(--font-ui);
    font-size: 11px;
    font-weight: normal;
    color: var(--ink-muted);
}

.banner-parallel-toggle {
    padding: 0;
    font-family: var(--font-ui);
    font-size: 10.5px;
    font-weight: normal;
    color: var(--ink-muted);
}

.agent-role-row[data-role="narrator"] .agent-role-banner { border-left: 4px solid var(--col-leo); }
.agent-role-row[data-role="mechanic"] .agent-role-banner { border-left: 4px solid var(--col-don); }
.agent-role-row[data-role="director"] .agent-role-banner { border-left: 4px solid var(--col-mike); }
.agent-role-row[data-role="critic"]   .agent-role-banner { border-left: 4px solid var(--col-raph); }

.agent-row-grid {
    display: grid;
    grid-template-columns: 96px 1fr 1fr 96px;
    align-items: stretch;
}

.agent-avatar-slot {
    background: var(--bg-panel-alt);
    padding: 8px 6px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    cursor: pointer;
    position: relative;
    transition: background 0.15s;
}

.agent-avatar-slot.left-slot  { border-right: 1px solid var(--border-ink); }
.agent-avatar-slot.right-slot { border-left: 1px solid var(--border-ink); }
.agent-avatar-slot:hover      { background: var(--bg-panel); }

.agent-avatar-frame {
    width: 52px;
    height: 52px;
    border: 2px solid var(--border-ink);
    border-radius: 4px;
    background: var(--bg-panel);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    position: relative;
    overflow: hidden;
}

.agent-avatar-img { width: 100%; height: 100%; object-fit: cover; }

.agent-edit-hint {
    position: absolute;
    inset: 0;
    background: rgba(20, 16, 12, 0.72);
    color: #fff;
    font-size: 11px;
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.15s;
}

.agent-avatar-slot:hover .agent-edit-hint { opacity: 1; }

.agent-persona-name {
    font-size: 11px;
    font-weight: bold;
    text-align: center;
    color: var(--ink-main);
    max-width: 84px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.agent-slot-tag {
    font-size: 9.5px;
    font-family: var(--font-mono);
    color: var(--ink-muted);
    text-transform: uppercase;
}

/* ПРИГЛУШЕНИЕ СУБАГЕНТОВ В АВТОНОМНОМ РЕЖИМЕ РАССКАЗЧИКА */
.agent-role-row.autonomous-locked {
    opacity: 0.42;
    pointer-events: none;
    filter: grayscale(0.5);
    transition: opacity 0.2s, filter 0.2s;
}

```

---
## File: `data/client/widgets/settings/agents/agents.html`
```html
<div style="display:flex;justify-content:center;margin-bottom:10px;">
    <button type="button" class="send-btn net-save-btn" id="btnSaveAgents" disabled>✔ Сохранить конфигурацию агентов</button>
</div>

<div class="agents-rows-stack" id="agentsRowsMount"></div>

<template id="tpl-agent-role-row">
    <div class="agent-role-row" data-role="">
        <div class="agent-role-banner">
            <div class="agent-banner-left">
                <span class="agent-role-title">Роль</span>
                <span class="agent-role-badge">Описание роли</span>
            </div>
            <label class="toggle-row banner-parallel-toggle" title="Разрешить параллельный запуск этого агента">
                <input type="checkbox" class="toggle-input inp-parallel">
                <span class="toggle-pill"></span>
                <span>Параллельно</span>
            </label>
        </div>

        <div class="agent-row-grid">
            <div class="agent-avatar-slot left-slot" data-channel="primary" title="Нажмите, чтобы изменить имя, аватар и цвет">
                <div class="agent-avatar-frame">
                    <img class="agent-avatar-img" src="" alt="" style="display:none;">
                    <span class="agent-avatar-icon">🎭</span>
                    <span class="agent-edit-hint">✎ Изм.</span>
                </div>
                <div class="agent-persona-name">По умолчанию</div>
                <div class="agent-slot-tag">Основной</div>
            </div>

            <div class="agent-channel-pane primary-pane" data-channel="primary">
                <div class="channel-top-bar">
                    <span class="channel-title">Основной канал</span>
                    <select class="mini-input protocol-select">
                        <option value="HIDDEN_TAB">Скрытая вкладка</option>
                        <option value="BROWSER_TAB">Внешний браузер</option>
                        <option value="API">API</option>
                        <option value="LOCAL_APP">Локальная модель</option>
                    </select>
                </div>

                <div class="mode-container"></div>

                <div class="channel-footer-row">
                    <div class="footer-left-slot">
                        <div class="timeout-inline">
                            <span>Ожидание:</span>
                            <input type="text" inputmode="numeric" class="mini-input inp-timeout-sec" value="90" maxlength="3" title="Допустимое время ожидания ответа от агента">
                            <span>сек.</span>
                        </div>
                        <span class="footer-sep">|</span>
                        <div class="reset-chat-inline" title="Создавать новый чистый чат каждые N сообщений (0 = не сбрасывать)">
                            <span>Новый чат каждые:</span>
                            <input type="text" inputmode="numeric" class="mini-input inp-reset-count" value="0" maxlength="3">
                            <span>сек.</span>
                        </div>
                        <div class="cooldown-inline" title="Задержка после получения ответа">
                            <span>⏱</span>
                            <input type="range" class="inp-cooldown" min="0" max="60" value="5">
                            <span class="lbl-cooldown">5с (±1)</span>
                        </div>
                    </div>
                    <button type="button" class="pill-btn btn-edit-prompt">📜 Промпты</button>
                </div>
            </div>

            <div class="agent-channel-pane fallback-pane" data-channel="fallback">
                <div class="channel-top-bar">
                    <label class="toggle-row" style="padding:0;">
                        <input type="checkbox" class="toggle-input inp-enabled">
                        <span class="toggle-pill"></span>
                        <span class="channel-title">Дублёр (Сбой)</span>
                    </label>
                    <select class="mini-input protocol-select">
                        <option value="HIDDEN_TAB">Скрытая вкладка</option>
                        <option value="BROWSER_TAB">Внешний браузер</option>
                        <option value="API">API</option>
                        <option value="LOCAL_APP">Локальная модель</option>
                    </select>
                </div>

                <div class="mode-container"></div>

                <div class="channel-footer-row">
                    <div class="footer-left-slot">
                        <div class="timeout-inline">
                            <span>Ожидание:</span>
                            <input type="text" inputmode="numeric" class="mini-input inp-timeout-sec" value="90" maxlength="3" title="Допустимое время ожидания ответа от агента">
                            <span>сек.</span>
                        </div>
                        <span class="footer-sep">|</span>
                        <div class="reset-chat-inline" title="Создавать новый чистый чат каждые N сообщений (0 = не сбрасывать)">
                            <span>Новый чат каждые:</span>
                            <input type="text" inputmode="numeric" class="mini-input inp-reset-count" value="0" maxlength="3">
                            <span>сек.</span>
                        </div>
                        <div class="cooldown-inline" title="Задержка после получения ответа">
                            <span>⏱</span>
                            <input type="range" class="inp-cooldown" min="0" max="60" value="5">
                            <span class="lbl-cooldown">5с (±1)</span>
                        </div>
                    </div>
                    <button type="button" class="pill-btn btn-edit-prompt">📜 Промпты</button>
                </div>
            </div>

            <div class="agent-avatar-slot right-slot" data-channel="fallback" title="Нажмите, чтобы изменить имя, аватар и цвет">
                <div class="agent-avatar-frame">
                    <img class="agent-avatar-img" src="" alt="" style="display:none;">
                    <span class="agent-avatar-icon">🛡️</span>
                    <span class="agent-edit-hint">✎ Изм.</span>
                </div>
                <div class="agent-persona-name">По умолчанию</div>
                <div class="agent-slot-tag">Дублёр</div>
            </div>
        </div>
    </div>
</template>

```

---
## File: `data/client/widgets/settings/agents/agents.js`
```js
/**
 * Точка входа виджета ИИ-агентов (SettingsAgentsWidget).
 */
const SettingsAgentsWidget = (() => {
    async function mount(rootEl = document) {
        const mountBox = rootEl.querySelector('#agentsSettingsMount');
        if (!mountBox) return () => {};

        const resp = await fetch('/widgets/settings/agents/agents.html', { cache: 'no-store' });
        if (!resp.ok) return () => {};
        mountBox.innerHTML = await resp.text();

        const stack = mountBox.querySelector('#agentsRowsMount');
        const tpl = mountBox.querySelector('#tpl-agent-role-row');
        const saveBtn = mountBox.querySelector('#btnSaveAgents');
        const markDirty = () => { if (saveBtn) saveBtn.disabled = false; };

        const agentsData = await AgentsStore.loadAgents();
        const needsBrowsers = AgentsStore.ROLES.some(r =>
            agentsData[r.id].primary.protocol === 'BROWSER_TAB' || agentsData[r.id].fallback.protocol === 'BROWSER_TAB'
        );
        if (needsBrowsers) await AgentsStore.fetchBrowsers();

        const syncAutonomousLock = () => {
            const isAuto = Boolean(agentsData.narrator?.autonomous);
            stack.querySelectorAll('.agent-role-row').forEach(row => {
                if (row.dataset.role !== 'narrator') {
                    row.classList.toggle('autonomous-locked', isAuto);
                }
            });
        };

        stack.innerHTML = '';
        AgentsStore.ROLES.forEach(roleMeta => {
            stack.appendChild(AgentsRow.build(tpl, roleMeta, agentsData[roleMeta.id], () => {
                markDirty();
                if (roleMeta.id === 'narrator') syncAutonomousLock();
            }));
        });
        syncAutonomousLock();

        saveBtn?.addEventListener('click', async () => {
            saveBtn.disabled = true;
            const orig = saveBtn.textContent;
            try {
                await AgentsStore.saveAgents(agentsData);
                CoreNetwork.send('SYNC_REQUEST', '', EntityId.WORLD_MAIN);
                saveBtn.textContent = '✔ Сохранено';
                setTimeout(() => { saveBtn.textContent = orig; }, 1200);
            } catch (_) {
                saveBtn.disabled = false;
                saveBtn.textContent = 'Ошибка сохранения';
                setTimeout(() => { saveBtn.textContent = orig; }, 1500);
            }
        });

        const unsubTheme = DataStore.on('theme:changed', () => {
            AgentsStore.ROLES.forEach(r => {
                const rowEl = stack.querySelector(`.agent-role-row[data-role="${r.id}"]`);
                if (!rowEl) return;
                ['primary', 'fallback'].forEach(slot => {
                    const sEl = rowEl.querySelector(`.agent-avatar-slot[data-channel="${slot}"]`);
                    if (sEl) AgentsRow.applyAvatar(sEl, r, slot, agentsData[r.id][slot]);
                });
            });
        });

        return () => {
            unsubTheme();
            ['agentIdentityModal', 'agentPromptModal', 'agentApiCustomModal'].forEach(id => document.getElementById(id)?.remove());
        };
    }

    return { mount };
})();

```

---
## File: `data/client/widgets/settings/agents/modals/modal-api.js`
```js
/**
 * Модальное окно кастомных параметров облачного API (температура, токены, заголовки).
 */
function openAgentApiModal(roleMeta, chData, onApply) {
    document.getElementById('agentApiCustomModal')?.remove();
    const esc = (s) => String(s || '').replace(/</g, '&lt;').replace(/>/g, '&gt;');

    const backdrop = document.createElement('div');
    backdrop.id = 'agentApiCustomModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box">
            <div class="agent-modal-head">
                <span>⚙️ Параметры API — ${roleMeta.title}</span>
                <button type="button" class="pill-btn" id="btnCloseApiModal">✕</button>
            </div>
            <div class="agent-modal-body">
                <div class="channel-fields-row">
                    <div class="field-group">
                        <label>Температура (0.0 – 2.0)</label>
                        <input type="number" step="0.1" min="0" max="2" class="mini-input" id="inpApiTemp" value="${chData.temperature ?? 0.7}">
                    </div>
                    <div class="field-group">
                        <label>Макс. токенов ответа</label>
                        <input type="number" step="128" min="0" max="32000" class="mini-input" id="inpApiMaxTokens" value="${chData.maxTokens ?? 2048}">
                    </div>
                </div>
                <div class="field-group">
                    <label>Доп. HTTP-заголовки (JSON)</label>
                    <textarea class="mini-input" id="inpApiHeaders" rows="3" style="font-family:var(--font-mono);font-size:11px;" placeholder='{"HTTP-Referer": "https://codex.local"}'>${esc(chData.customHeaders)}</textarea>
                </div>
                <div style="display:flex;justify-content:flex-end;gap:8px;">
                    <button type="button" class="pill-btn" id="btnCancelApiModal">Отмена</button>
                    <button type="button" class="send-btn" id="btnSaveApiModal" style="height:30px;padding:0 14px;">Применить</button>
                </div>
            </div>
        </div>
    `;
    document.body.appendChild(backdrop);

    const close = () => backdrop.remove();
    backdrop.querySelector('#btnCloseApiModal').addEventListener('click', close);
    backdrop.querySelector('#btnCancelApiModal').addEventListener('click', close);
    backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
    backdrop.querySelector('#btnSaveApiModal').addEventListener('click', () => {
        onApply({
            temperature: Number(backdrop.querySelector('#inpApiTemp').value) || 0.7,
            maxTokens: Number(backdrop.querySelector('#inpApiMaxTokens').value) || 2048,
            customHeaders: backdrop.querySelector('#inpApiHeaders').value.trim()
        });
        close();
    });
}

```

---
## File: `data/client/widgets/settings/agents/modals/modal-identity.js`
```js
/**
 * Модальное окно профиля агента: имя, аватар (с ресайзом) и цвет акцента.
 */
function openAgentIdentityModal(roleMeta, slot, chData, onApply) {
    document.getElementById('agentIdentityModal')?.remove();
    const isFallback = slot === 'fallback';
    const initialColor = /^#[0-9a-fA-F]{6}$/.test(chData.accentColor || '') ? chData.accentColor : '#6b705c';
    const ltRegex = new RegExp(String.fromCharCode(60), 'g');
    const esc = (s) => String(s || '').replace(/"/g, '&quot;').replace(ltRegex, '&lt;');

    const backdrop = document.createElement('div');
    backdrop.id = 'agentIdentityModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box">
            <div class="agent-modal-head">
                <span>${roleMeta.title} (${isFallback ? 'Дублёр' : 'Основной'})</span>
                <button type="button" class="pill-btn" id="btnCloseAgentModal">✕</button>
            </div>
            <div class="agent-modal-body">
                <div class="field-group">
                    <label>Имя агента (отображается через // в заголовке)</label>
                    <input type="text" class="mini-input" id="inpAgentName" value="${esc(chData.name)}" placeholder="По умолчанию">
                </div>
                <div class="field-group">
                    <label>Путь к аватару или файл с диска</label>
                    <div style="display:flex;gap:6px;">
                        <input type="text" class="mini-input" id="inpAgentAvatarPath" value="${esc(chData.customAvatar)}" placeholder="Из темы или путь...">
                        <button type="button" class="pill-btn" id="btnPickAvatarFile">📂 Файл</button>
                        <input type="file" id="inpAgentAvatarFile" accept="image/*" style="display:none;">
                    </div>
                </div>
                <div class="field-group">
                    <label>Цвет акцента</label>
                    <div style="display:flex;align-items:center;gap:8px;">
                        <input type="color" id="inpAgentColor" value="${initialColor}" style="width:42px;height:28px;border:none;background:none;cursor:pointer;">
                        <label class="toggle-row" style="padding:0;font-size:11px;">
                            <input type="checkbox" class="toggle-input" id="chkUseCustomColor" ${chData.accentColor ? 'checked' : ''}>
                            <span class="toggle-pill"></span><span>Свой цвет</span>
                        </label>
                    </div>
                </div>
                <div style="display:flex;justify-content:space-between;margin-top:6px;">
                    <button type="button" class="pill-btn" id="btnResetAgentId" style="color:var(--col-raph);">🗑 Сбросить</button>
                    <button type="button" class="send-btn" id="btnApplyAgentId" style="height:30px;padding:0 14px;">Применить</button>
                </div>
            </div>
        </div>
    `;
    document.body.appendChild(backdrop);

    const inpName = backdrop.querySelector('#inpAgentName');
    const inpAvatar = backdrop.querySelector('#inpAgentAvatarPath');
    const inpFile = backdrop.querySelector('#inpAgentAvatarFile');
    const inpColor = backdrop.querySelector('#inpAgentColor');
    const chkColor = backdrop.querySelector('#chkUseCustomColor');
    const close = () => backdrop.remove();

    backdrop.querySelector('#btnCloseAgentModal').addEventListener('click', close);
    backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
    inpColor.addEventListener('input', () => { chkColor.checked = true; });
    backdrop.querySelector('#btnPickAvatarFile').addEventListener('click', () => inpFile.click());

    inpFile.addEventListener('change', () => {
        const file = inpFile.files?.[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
            const img = new Image();
            img.onload = () => {
                const canvas = Object.assign(document.createElement('canvas'), { width: 128, height: 128 });
                const scale = Math.max(128 / img.width, 128 / img.height);
                canvas.getContext('2d').drawImage(img, (128 - img.width * scale) / 2, (128 - img.height * scale) / 2, img.width * scale, img.height * scale);
                inpAvatar.value = canvas.toDataURL('image/webp', 0.85);
            };
            img.src = String(reader.result || '');
        };
        reader.readAsDataURL(file);
        inpFile.value = '';
    });

    backdrop.querySelector('#btnResetAgentId').addEventListener('click', () => { inpName.value = ''; inpAvatar.value = ''; chkColor.checked = false; });
    backdrop.querySelector('#btnApplyAgentId').addEventListener('click', () => {
        onApply(inpName.value.trim(), inpAvatar.value.trim(), chkColor.checked ? inpColor.value : '');
        close();
    });
}

```

---
## File: `data/client/widgets/settings/agents/modals/modal-prompt.js`
```js
/**
 * Модальное окно редактирования промптов агента.
 */
function openAgentPromptModal(roleMeta, slot, chData, onApply) {
    document.getElementById('agentPromptModal')?.remove();
    const isFallback = slot === 'fallback';
    const isNarrator = roleMeta.id === 'narrator';
    const esc = (s) => String(s || '').replace(/</g, '&lt;').replace(/>/g, '&gt;');

    const bodyHtml = isNarrator
        ? `
            <div class="field-group">
                <label>Приветственный промпт (при старте нового чата)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptWelcome" style="min-height:95px;" placeholder="Стартовая установка мира, стиль повествования и формат ответов...">${esc(chData.systemPrompt)}</textarea>
            </div>
            <div class="field-group">
                <label>Сопроводительный промпт (к каждому обычному ходу)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptTurn" style="min-height:85px;" placeholder="Напоминание правил, формата тегов или контекста сцены на каждый ход...">${esc(chData.turnPrompt)}</textarea>
            </div>
            <div class="field-group">
                <label>Промпт «Импульс» (при активации режима Импульс)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptPulse" style="min-height:85px;" placeholder="Инструкция для самостоятельного продвижения событий мира без действия игрока...">${esc(chData.pulsePrompt)}</textarea>
            </div>
            <label class="toggle-row" style="padding:0;font-size:11px;">
                <input type="checkbox" class="toggle-input" id="chkInjectFirst" ${chData.injectPromptOnFirstMsg !== false ? 'checked' : ''}>
                <span class="toggle-pill"></span>
                <span>Вклеивать приветственный промпт в 1-е сообщение</span>
            </label>
        `
        : `
            <div class="field-group">
                <label>Приветственный промпт (при старте нового чата)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptWelcome" style="min-height:110px;" placeholder="Системная установка роли при старте нового чата...">${esc(chData.systemPrompt)}</textarea>
            </div>
            <div class="field-group">
                <label>Сопроводительный промпт (к каждому обычному ходу)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptTurn" style="min-height:100px;" placeholder="Инструкция анализа на каждый ход агента...">${esc(chData.turnPrompt)}</textarea>
            </div>
            <label class="toggle-row" style="padding:0;font-size:11px;">
                <input type="checkbox" class="toggle-input" id="chkInjectFirst" ${chData.injectPromptOnFirstMsg !== false ? 'checked' : ''}>
                <span class="toggle-pill"></span>
                <span>Вклеивать приветственный промпт в 1-е сообщение</span>
            </label>
        `;

    const backdrop = document.createElement('div');
    backdrop.id = 'agentPromptModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box prompt-modal-box">
            <div class="agent-modal-head">
                <span>📜 Промпты — ${roleMeta.title} (${isFallback ? 'Дублёр' : 'Основной'})</span>
                <button type="button" class="pill-btn" id="btnClosePromptModal">✕</button>
            </div>
            <div class="agent-modal-body">
                ${bodyHtml}
                <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:4px;">
                    <button type="button" class="pill-btn" id="btnCancelPrompt">Отмена</button>
                    <button type="button" class="send-btn" id="btnSavePrompt" style="height:30px;padding:0 14px;">Сохранить</button>
                </div>
            </div>
        </div>
    `;
    document.body.appendChild(backdrop);

    const close = () => backdrop.remove();
    backdrop.querySelector('#btnClosePromptModal').addEventListener('click', close);
    backdrop.querySelector('#btnCancelPrompt').addEventListener('click', close);
    backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
    backdrop.querySelector('#btnSavePrompt').addEventListener('click', () => {
        const welcome = backdrop.querySelector('#inpPromptWelcome')?.value.trim() || '';
        const turn = backdrop.querySelector('#inpPromptTurn')?.value.trim() || '';
        const pulse = backdrop.querySelector('#inpPromptPulse')?.value.trim() || '';
        const inject = backdrop.querySelector('#chkInjectFirst')?.checked !== false;
        onApply({ systemPrompt: welcome, turnPrompt: turn, pulsePrompt: pulse, injectPromptOnFirstMsg: inject });
        close();
    });
}

```

---
## File: `data/client/widgets/settings/agents/modals/modals.css`
```css
/* ================= МОДАЛЬНЫЕ ОКНА АГЕНТОВ ================= */
.agent-modal-backdrop {
    position: fixed;
    inset: 0;
    background: rgba(18, 14, 10, 0.65);
    z-index: 120;
    display: flex;
    align-items: center;
    justify-content: center;
}

.agent-modal-box {
    width: 420px;
    max-width: 92vw;
    background: var(--bg-panel);
    border: var(--border-heavy);
    border-radius: var(--radius-panel);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.45);
    overflow: hidden;
}

.agent-modal-box.prompt-modal-box { width: 540px; }

.agent-modal-head {
    padding: 8px 12px;
    background: var(--bg-panel-alt);
    border-bottom: var(--border-heavy);
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: bold;
    font-size: 13px;
}

.agent-modal-body {
    padding: 12px;
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.agent-prompt-textarea {
    width: 100%;
    min-height: 180px;
    resize: vertical;
    font-family: var(--font-mono);
    font-size: 11.5px;
    line-height: 1.4;
    padding: 8px;
    box-sizing: border-box;
}

```

---
## File: `data/client/widgets/settings/agents/modes/mode-api.js`
```js
/**
 * Режим 3: Облачный HTTP API (адрес, модель, ключ + модалка кастомных параметров).
 */
function renderAgentApi(container, roleMeta, chData, onDirty) {
    const esc = (s) => String(s || '').replace(/"/g, '&quot;');

    container.innerHTML = `
        <div class="channel-fields-row">
            <input type="text" class="mini-input inp-endpoint" value="${esc(chData.apiEndpoint || 'https://openrouter.ai')}" placeholder="https://openrouter.ai">
            <input type="text" class="mini-input inp-model" value="${esc(chData.apiModel)}" placeholder="Модель (deepseek-chat)">
        </div>
        <div class="mode-inline-row">
            <input type="password" class="mini-input inp-apikey" value="${esc(chData.apiKey)}" placeholder="API-ключ (Bearer)">
            <button type="button" class="pill-btn btn-api-custom" title="Кастомные параметры API">⚙️</button>
        </div>
    `;

    container.querySelector('.inp-endpoint').addEventListener('input', (e) => { chData.apiEndpoint = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-model').addEventListener('input', (e) => { chData.apiModel = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-apikey').addEventListener('input', (e) => { chData.apiKey = e.target.value.trim(); onDirty(); });
    container.querySelector('.btn-api-custom').addEventListener('click', () => {
        openAgentApiModal(roleMeta, chData, (custom) => { Object.assign(chData, custom); onDirty(); });
    });
}

```

---
## File: `data/client/widgets/settings/agents/modes/mode-browser.js`
```js
/**
 * Режим 2: Внешний браузер (выбор браузера, кнопка запуска, вкладки с тегами драйверов и статус).
 */
function renderAgentBrowserTab(container, chData, browserCache, onDirty, onRefresh, onLaunch) {
    const browsers = browserCache.browsers || [];
    const endpoints = browserCache.endpoints || [];
    const tabs = browserCache.tabs || [];

    container.innerHTML = `
        <div class="mode-triple-row">
            <select class="mini-input sel-browser" title="Выбор установленного/запущенного браузера"></select>
            <button type="button" class="pill-btn btn-refresh-browsers" title="Обновить список браузеров и вкладок">🔄</button>
            <button type="button" class="pill-btn btn-launch-browser" title="Запустить выбранный браузер в особом режиме отладки">🚀</button>
        </div>
        <div class="mode-inline-row">
            <select class="mini-input sel-tab" title="Открытые вкладки с поддержкой драйверов ИИ" disabled></select>
            <span class="proto-status-badge" title="Статус обнаружения драйвера и вкладки">❌</span>
        </div>
    `;

    const selBrowser = container.querySelector('.sel-browser');
    const selTab = container.querySelector('.sel-tab');
    const badge = container.querySelector('.proto-status-badge');

    if (browsers.length === 0 && endpoints.length === 0) {
        selBrowser.innerHTML = `<option value="">Браузеры не обнаружены (нажмите 🔄)</option>`;
    } else {
        browsers.forEach(b => {
            const opt = document.createElement('option');
            opt.value = b.id || '';
            opt.dataset.endpoint = b.cdpPort ? `http://127.0.0.1:${b.cdpPort}` : '';
            opt.dataset.cdpReady = b.cdpReady ? '1' : '0';
            opt.dataset.totalTabs = String(b.totalTabs ?? 0);
            opt.textContent = b.cdpReady ? `${b.name} (порт ${b.cdpPort})` : `${b.name} (не запущен в CDP)`;
            selBrowser.appendChild(opt);
        });
        if (browsers.length === 0) {
            endpoints.forEach(ep => {
                const opt = document.createElement('option');
                opt.value = ep.endpoint;
                opt.dataset.endpoint = ep.endpoint;
                opt.dataset.cdpReady = '1';
                opt.dataset.totalTabs = String(ep.totalTabs ?? 0);
                opt.textContent = `${ep.browser} (порт ${ep.port})`;
                selBrowser.appendChild(opt);
            });
        }
    }

    if (chData.browserId) {
        const byId = Array.from(selBrowser.options).find(o => o.value === chData.browserId);
        if (byId) selBrowser.value = chData.browserId;
    } else if (chData.endpoint) {
        const byEp = Array.from(selBrowser.options).find(o => o.dataset.endpoint === chData.endpoint);
        if (byEp) selBrowser.value = byEp.value;
    }

    const selectedOpt = selBrowser.selectedOptions[0];
    if (selectedOpt) {
        chData.browserId = selectedOpt.value;
        chData.endpoint = selectedOpt.dataset.endpoint || '';
    }

    const activeEp = chData.endpoint;
    const epObj = endpoints.find(e => e.endpoint === activeEp);
    const isCdpReady = Boolean(activeEp) && (selectedOpt?.dataset.cdpReady === '1' || Boolean(epObj));
    const totalPages = epObj ? (epObj.totalTabs ?? 0) : Number(selectedOpt?.dataset.totalTabs ?? 0);
    const filteredTabs = activeEp ? tabs.filter(t => t.endpoint === activeEp) : [];

    if (isCdpReady && filteredTabs.length > 0) {
        selTab.disabled = false;
        filteredTabs.forEach(t => {
            const opt = document.createElement('option');
            opt.value = t.title;
            opt.dataset.url = t.url;
            const tagPrefix = t.driverTag ? `[${t.driverTag}] ` : '';
            const shortTitle = t.title.length > 36 ? t.title.slice(0, 36) + '…' : t.title;
            opt.textContent = `${tagPrefix}${shortTitle}`;
            selTab.appendChild(opt);
        });
        const saved = filteredTabs.find(t =>
            (chData.model && t.title.includes(chData.model)) ||
            (chData.targetUrlPattern && t.url.includes(chData.targetUrlPattern))
        );
        if (saved) {
            selTab.value = saved.title;
        } else {
            chData.model = filteredTabs[0].title;
            chData.targetUrlPattern = filteredTabs[0].url.split('?')[0];
            onDirty();
        }
        badge.textContent = '✅';
        badge.title = 'Драйвер активен, вкладка ИИ обнаружена';
    } else if (isCdpReady) {
        selTab.disabled = true;
        selTab.innerHTML = `<option value="">Подходящие сервисы не найдены. Вкладок: ${totalPages}</option>`;
        badge.textContent = '🟠';
        badge.title = 'Браузер запущен в особом режиме, но вкладки с известными драйверами ИИ не открыты';
    } else {
        selTab.disabled = true;
        selTab.innerHTML = `<option value="">Запустите браузер кнопкой 🚀</option>`;
        badge.textContent = '❌';
        badge.title = 'Выбранный браузер не запущен с портом отладки';
    }

    selBrowser.addEventListener('change', (e) => {
        const opt = e.target.selectedOptions[0];
        chData.browserId = e.target.value;
        chData.endpoint = opt?.dataset.endpoint || '';
        renderAgentBrowserTab(container, chData, browserCache, onDirty, onRefresh, onLaunch);
        onDirty();
    });
    selTab.addEventListener('change', (e) => {
        const rawUrl = e.target.selectedOptions[0]?.dataset.url || '';
        chData.model = e.target.value;
        chData.targetUrlPattern = rawUrl.split('?')[0];
        onDirty();
    });
    container.querySelector('.btn-refresh-browsers').addEventListener('click', () => onRefresh());
    container.querySelector('.btn-launch-browser').addEventListener('click', () => {
        if (onLaunch) onLaunch(chData.browserId || '', chData);
    });
}

```

---
## File: `data/client/widgets/settings/agents/modes/mode-hidden.js`
```js
/**
 * Режим 1: Скрытая вкладка (встроенный WebView2).
 */
function renderAgentHiddenTab(container, chData, onDirty, onOpenAuth) {
    const SERVICES = [
        { id: 'gemini',   name: 'Google Gemini Web', url: 'https://google.com' },
        { id: 'chatgpt',  name: 'ChatGPT Web',       url: 'https://chatgpt.com' },
        { id: 'deepseek', name: 'DeepSeek Web',      url: 'https://deepseek.com' },
        { id: 'claude',   name: 'Claude Web',        url: 'https://claude.ai' },
        { id: 'qwen',     name: 'Qwen Chat Web',     url: 'https://qwen.ai' }
    ];

    const selectedSvc = chData.hiddenService || 'gemini';
    const status = chData.hiddenStatus || 'NONE';
    const badgeIcon = status === 'READY' ? '✅' : (status === 'DOM_ONLY' ? '🟠' : '❌');
    const badgeTip = status === 'READY'
        ? 'DOM-элементы найдены и аккаунт авторизован'
        : (status === 'DOM_ONLY' ? 'Страница загружена, но требуется авторизация' : 'Вкладка не инициализирована или не найдены DOM-элементы');

    const opts = SERVICES.map(s => `<option value="${s.id}" ${s.id === selectedSvc ? 'selected' : ''}>${s.name}</option>`).join('');

    container.innerHTML = `
        <div class="mode-triple-row">
            <select class="mini-input sel-hidden-service" title="Выбор веб-сервиса">${opts}</select>
            <button type="button" class="pill-btn btn-hidden-auth" title="Открыть окно авторизации сервиса">🔑 Вход</button>
            <span class="proto-status-badge" title="${badgeTip}">${badgeIcon}</span>
        </div>
    `;

    container.querySelector('.sel-hidden-service').addEventListener('change', (e) => {
        chData.hiddenService = e.target.value;
        const svc = SERVICES.find(s => s.id === chData.hiddenService);
        if (svc) chData.hiddenUrl = svc.url;
        onDirty();
    });

    container.querySelector('.btn-hidden-auth').addEventListener('click', () => {
        const svc = SERVICES.find(s => s.id === (chData.hiddenService || 'gemini')) || SERVICES[0];
        if (onOpenAuth) onOpenAuth(svc, chData);
    });
}

```

---
## File: `data/client/widgets/settings/agents/modes/mode-local.js`
```js
/**
 * Режим 4: Локальная нейросеть (Ollama / LM Studio / koboldcpp).
 */
function renderAgentLocal(container, chData, onDirty) {
    const esc = (s) => String(s || '').replace(/"/g, '&quot;');

    container.innerHTML = `
        <div class="channel-fields-row">
            <input type="text" class="mini-input inp-local-ep" value="${esc(chData.localEndpoint || 'http://127.0.0.1:11434')}" placeholder="http://127.0.0.1:11434">
            <input type="text" class="mini-input inp-local-model" value="${esc(chData.localModel)}" placeholder="Локальная модель (qwen2.5:14b)">
        </div>
    `;

    container.querySelector('.inp-local-ep').addEventListener('input', (e) => { chData.localEndpoint = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-local-model').addEventListener('input', (e) => { chData.localModel = e.target.value.trim(); onDirty(); });
}

```

---
## File: `data/client/widgets/settings/agents/modes/modes.css`
```css
/* ================= ПАНЕЛИ КАНАЛОВ И 4 РЕЖИМА ПОДКЛЮЧЕНИЯ ================= */
.agent-channel-pane {
    padding: 9px 10px;
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.agent-channel-pane.primary-pane { border-right: 1px dashed var(--border-ink); }

.agent-channel-pane.disabled-pane > *:not(.channel-top-bar) {
    opacity: 0.42;
    pointer-events: none;
}

.channel-top-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 6px;
}

.channel-title {
    font-size: 11px;
    font-weight: bold;
    color: var(--ink-muted);
    text-transform: uppercase;
}

.protocol-select {
    width: 148px;
    padding: 3px 6px;
}

.mode-container {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.mode-inline-row {
    display: grid;
    grid-template-columns: 1fr auto;
    align-items: center;
    gap: 5px;
}

.mode-triple-row {
    display: grid;
    grid-template-columns: 1fr auto auto;
    align-items: center;
    gap: 5px;
}

.channel-fields-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 6px;
}

.proto-status-badge {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 26px;
    height: 26px;
    padding: 0 5px;
    border: 1px solid var(--border-ink);
    border-radius: 4px;
    background: var(--bg-panel-alt);
    font-size: 12px;
    cursor: help;
    user-select: none;
}

.timeout-inline {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 10.5px;
    color: var(--ink-muted);
    white-space: nowrap;
}

.timeout-inline .inp-timeout-sec {
    width: 42px;
    padding: 2px 4px;
    text-align: center;
    font-family: var(--font-mono);
    font-weight: 700;
}

.reset-chat-inline {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 10.5px;
    color: var(--ink-muted);
}

.reset-chat-inline .inp-reset-count {
    width: 52px;
    padding: 2px 5px;
    text-align: center;
    font-family: var(--font-mono);
}

.channel-footer-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    margin-top: auto;
}

.cooldown-inline {
    display: flex;
    align-items: center;
    gap: 5px;
    font-size: 10.5px;
    color: var(--ink-muted);
    font-family: var(--font-mono);
}

.cooldown-inline input[type="range"] { width: 68px; cursor: pointer; }

.btn-edit-prompt.has-prompt {
    border-color: var(--col-leo);
    font-weight: bold;
}
.footer-left-slot {
    flex: 1;
    display: flex;
    align-items: center;
    min-width: 0;
    gap: 6px;
    flex-wrap: wrap;
}

.footer-sep {
    color: var(--border-ink);
    opacity: 0.45;
    font-weight: bold;
    user-select: none;
}

.inp-reset-count.is-zero {
    background: var(--bg-drawer);
    color: var(--ink-muted);
    border-style: dashed;
}

```

---
## File: `data/client/widgets/settings/graphics/graphics.js`
```js
/**
 * Виджет секции «Графика» (фиксация всех параметров только по кнопке «Подтвердить»).
 */
const SettingsStyleWidget = (() => {
    const ACC_STORAGE_KEY = 'codex_settings_acc';

    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    function restoreAccordionState(rootEl) {
        let saved = null;
        try { saved = JSON.parse(sessionStorage.getItem(ACC_STORAGE_KEY) || 'null'); } catch (_) {}
        rootEl.querySelectorAll('.acc-section').forEach(section => {
            if (saved && section.id && typeof saved[section.id] === 'boolean') {
                section.classList.toggle('open', saved[section.id]);
            }
            const arrow = section.querySelector('.acc-arrow');
            if (arrow) arrow.textContent = section.classList.contains('open') ? '▾' : '▸';
        });
    }

    function saveAccordionState(rootEl) {
        const state = {};
        rootEl.querySelectorAll('.acc-section[id]').forEach(sec => { state[sec.id] = sec.classList.contains('open'); });
        try { sessionStorage.setItem(ACC_STORAGE_KEY, JSON.stringify(state)); } catch (_) {}
    }

    async function mount(rootEl = document) {
        restoreAccordionState(rootEl);

        rootEl.querySelectorAll('.acc-header').forEach(header => {
            header.addEventListener('click', () => {
                const section = header.closest('.acc-section');
                if (!section) return;
                const isOpen = section.classList.toggle('open');
                const arrow = header.querySelector('.acc-arrow');
                if (arrow) arrow.textContent = isOpen ? '▾' : '▸';
                saveAccordionState(rootEl);
            });
        });

        const themes = DataStore.state.themes.length > 0 ? DataStore.state.themes : await ThemeLoader.fetchThemes();
        const catSelect = rootEl.querySelector('#cfgStyleCategory');
        const dropdown = rootEl.querySelector('#customStyleDropdown');
        const trigger = rootEl.querySelector('#styleDropdownTrigger');
        const menu = rootEl.querySelector('#styleDropdownMenu');
        const activeIcon = rootEl.querySelector('#activeStyleIcon');
        const activeLabel = rootEl.querySelector('#activeStyleLabel');
        const styleSummary = rootEl.querySelector('#accStyleSummary');
        const confirmBtn = rootEl.querySelector('#btnConfirmStyle');

        const lblFont = rootEl.querySelector('#lblFontScale');
        const inpLimit = rootEl.querySelector('#inpChatDomLimit');
        const fsToggle = rootEl.querySelector('#cfgFullscreenToggle');
        const mobileToggle = rootEl.querySelector('#cfgMobileModeToggle');

        let committedTheme = themes.find(t => t.id === DataStore.state.activeThemeId) || themes[0];
        let previewTheme = committedTheme;
        let committedScale = Number(DataStore.state.netConfig?.fontScalePercent) || 100;
        let draftScale = committedScale;
        let committedLimit = Math.max(10, Number(DataStore.state.netConfig?.maxChatDomMessages) || 20);
        let committedFs = DataStore.state.netConfig?.enableFullscreen !== false;
        const isMobileNow = window.location.pathname.includes('/mobile/');

        if (lblFont) lblFont.textContent = `${draftScale}%`;
        if (inpLimit) inpLimit.value = String(committedLimit);
        if (fsToggle) fsToggle.checked = committedFs;
        if (mobileToggle) mobileToggle.checked = isMobileNow;

        function checkDirty() {
            if (!confirmBtn) return;
            const curLimit = Math.max(10, Number(inpLimit?.value) || 20);
            const dirty = (previewTheme?.id !== committedTheme?.id)
                || (draftScale !== committedScale)
                || (curLimit !== committedLimit)
                || (Boolean(fsToggle?.checked) !== committedFs)
                || (Boolean(mobileToggle?.checked) !== isMobileNow);
            confirmBtn.disabled = !dirty;
        }

        rootEl.querySelector('#btnFontDown')?.addEventListener('click', () => {
            draftScale = Math.max(80, draftScale - 5);
            if (lblFont) lblFont.textContent = `${draftScale}%`;
            ThemeLoader.applyFontScale(draftScale);
            checkDirty();
        });
        rootEl.querySelector('#btnFontUp')?.addEventListener('click', () => {
            draftScale = Math.min(150, draftScale + 5);
            if (lblFont) lblFont.textContent = `${draftScale}%`;
            ThemeLoader.applyFontScale(draftScale);
            checkDirty();
        });

        inpLimit?.addEventListener('input', () => {
            inpLimit.value = inpLimit.value.replace(/\D+/g, '');
            checkDirty();
        });
        fsToggle?.addEventListener('change', checkDirty);
        mobileToggle?.addEventListener('change', checkDirty);

        function updateTrigger(theme) {
            if (!theme) {
                if (activeIcon) activeIcon.style.display = 'none';
                if (activeLabel) activeLabel.textContent = 'Нет стилей в категории';
                return;
            }
            if (activeIcon) {
                activeIcon.src = theme.icon || '';
                activeIcon.style.display = theme.icon ? 'inline-block' : 'none';
            }
            if (activeLabel) activeLabel.textContent = theme.name;
        }

        function renderItems() {
            if (!menu) return;
            const cat = catSelect ? catSelect.value : 'all';
            menu.innerHTML = '';
            const filtered = themes.filter(t => cat === 'all' || t.category === cat);
            if (filtered.length === 0) {
                updateTrigger(null);
                menu.innerHTML = '<div class="empty-placeholder" style="border:none;padding:10px;">В этой категории пока нет стилей</div>';
                return;
            }
            updateTrigger(filtered.some(t => t.id === previewTheme?.id) ? previewTheme : filtered[0]);
            filtered.forEach(theme => {
                const item = document.createElement('button');
                item.type = 'button';
                item.className = 'style-dropdown-item' + (theme.id === previewTheme?.id ? ' active' : '');
                const iconHtml = theme.icon ? `<img class="style-icon-img" src="${esc(theme.icon)}" onerror="this.style.display='none'" alt="">` : '';
                item.innerHTML = `${iconHtml}<span>${esc(theme.name)}</span>`;
                item.addEventListener('click', () => {
                    previewTheme = theme;
                    ThemeLoader.applyThemeToDom(theme.id);
                    updateTrigger(theme);
                    dropdown?.classList.remove('open');
                    renderItems();
                    checkDirty();
                });
                menu.appendChild(item);
            });
        }

        confirmBtn?.addEventListener('click', async () => {
            confirmBtn.disabled = true;
            const finalLimit = Math.max(10, Number(inpLimit?.value) || 20);
            if (inpLimit) inpLimit.value = String(finalLimit);
            const finalFs = Boolean(fsToggle?.checked);

            if (previewTheme) {
                committedTheme = previewTheme;
                ThemeLoader.commitTheme(committedTheme.id);
                if (styleSummary) styleSummary.textContent = committedTheme.name;
            }
            committedScale = draftScale;
            ThemeLoader.applyFontScale(committedScale);

            if (finalFs !== committedFs) {
                committedFs = finalFs;
                if (typeof window.nativeSetFullscreen === 'function') window.nativeSetFullscreen(String(committedFs));
            }
            committedLimit = finalLimit;

            const nextCfg = {
                ...DataStore.state.netConfig,
                maxChatDomMessages: committedLimit,
                fontScalePercent: committedScale,
                enableFullscreen: committedFs
            };
            DataStore.setNetConfig(nextCfg);

            try {
                await fetch('/api/save-graphics', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        defaultTheme: committedTheme?.id || DataStore.state.activeThemeId,
                        maxChatDomMessages: committedLimit,
                        fontScalePercent: committedScale,
                        enableFullscreen: committedFs
                    })
                });
            } catch (_) {}

            if (mobileToggle && mobileToggle.checked !== isMobileNow) {
                ThemeLoader.switchViewportMode(mobileToggle.checked);
            }
        });

        if (styleSummary && committedTheme) styleSummary.textContent = committedTheme.name;
        renderItems();

        trigger?.addEventListener('click', (e) => { e.stopPropagation(); dropdown?.classList.toggle('open'); });
        catSelect?.addEventListener('change', renderItems);
        const onDocClick = (e) => { if (dropdown && !dropdown.contains(e.target)) dropdown.classList.remove('open'); };
        document.addEventListener('click', onDocClick);

        return () => {
            document.removeEventListener('click', onDocClick);
            if (previewTheme && committedTheme && previewTheme.id !== committedTheme.id) {
                ThemeLoader.applyThemeToDom(committedTheme.id);
            }
            if (draftScale !== committedScale) {
                ThemeLoader.applyFontScale(committedScale);
            }
        };
    }

    return { mount };
})();

```

---
## File: `data/client/widgets/settings/host/host.js`
```js
/**
 * Виджет секции «Сеть» и реестра токенов сервера (Desktop & Mobile).
 * Возвращает коллбэк отписки от событий DataStore при закрытии оверлея.
 */
const SettingsNetWidget = (() => {
    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    async function mount(rootEl = document) {
        const netSummary = rootEl.querySelector('#accNetSummary');
        const tokenInput = rootEl.querySelector('#cfgClientToken');
        const srvIpInput = rootEl.querySelector('#cfgServerIp');
        const srvPortInput = rootEl.querySelector('#cfgServerPort');
        const encToggle = rootEl.querySelector('#cfgEncryptionToggle');
        const devToggle = rootEl.querySelector('#cfgDevModeToggle');
        const saveNetBtn = rootEl.querySelector('#btnSaveNetwork');
        const genBtn = rootEl.querySelector('#btnGenerateToken');

        const infoLocalIp = rootEl.querySelector('#infoClientLocalIp');
        const infoExtIp = rootEl.querySelector('#infoClientExtIp');
        const infoCfgPort = rootEl.querySelector('#infoConfigPort');

        const isLocalHost = DataStore.state.isServerHost;
        const isActiveHost = () => isLocalHost && DataStore.state.netStatus.state === 'CONNECTED';

        let savedNet = await FileBridge.loadClientSettings();
        DataStore.setNetConfig(savedNet);

        function updateNetSummary() {
            if (!netSummary) return;
            const roleLabel = isActiveHost() ? 'Сервер' : 'Клиент';
            const encText = encToggle?.checked ? 'AES-256: ВКЛ' : 'AES-256: ВЫКЛ';
            netSummary.textContent = `Статус: ${roleLabel} • ${encText}`;
        }

        function applyFields() {
            if (tokenInput) tokenInput.value = savedNet.token;
            if (srvIpInput) srvIpInput.value = savedNet.serverIp;
            if (srvPortInput) srvPortInput.value = savedNet.serverPort;
            if (encToggle) encToggle.checked = Boolean(savedNet.encryption);
            if (devToggle) devToggle.checked = Boolean(savedNet.devMode);
            if (genBtn) genBtn.style.display = isActiveHost() ? 'inline-block' : 'none';
            updateNetSummary();
        }

        function checkDirty() {
            const tokenDirty = tokenInput && tokenInput.value.trim() !== savedNet.token;
            const ipDirty = srvIpInput && srvIpInput.value.trim() !== savedNet.serverIp;
            const portDirty = srvPortInput && srvPortInput.value.trim() !== savedNet.serverPort;
            const encDirty = encToggle && encToggle.checked !== Boolean(savedNet.encryption);
            const devDirty = devToggle && devToggle.checked !== Boolean(savedNet.devMode);

            tokenInput?.classList.toggle('dirty-field', Boolean(tokenDirty));
            srvIpInput?.classList.toggle('dirty-field', Boolean(ipDirty));
            srvPortInput?.classList.toggle('dirty-field', Boolean(portDirty));

            if (saveNetBtn) {
                saveNetBtn.disabled = !Boolean(tokenDirty || ipDirty || portDirty || encDirty || devDirty);
            }
            updateNetSummary();
        }

        applyFields();
        [tokenInput, srvIpInput, srvPortInput].forEach(el => el?.addEventListener('input', checkDirty));
        [encToggle, devToggle].forEach(el => el?.addEventListener('change', checkDirty));

        function renderTokens(tokensArray) {
            const box = rootEl.querySelector('#cfgServerTokensList');
            if (!box) return;
            if (!isActiveHost() || !Array.isArray(tokensArray) || tokensArray.length === 0) {
                box.innerHTML = '<div class="empty-placeholder">Доступно только авторизованному хосту</div>';
                return;
            }
            box.innerHTML = '';
            const activeToken = CoreNetwork.getToken() || savedNet.token;

            const sorted = [...tokensArray].sort((a, b) => {
                const aSelf = a.token === activeToken;
                const bSelf = b.token === activeToken;
                if (aSelf !== bSelf) return aSelf ? -1 : 1;
                if (Boolean(a.online) !== Boolean(b.online)) return a.online ? -1 : 1;
                return a.token.localeCompare(b.token);
            });

            sorted.forEach(item => {
                const row = document.createElement('div');
                row.className = 'server-token-row';
                const statusClass = item.online ? 'online' : 'offline';
                const ipBadge = (item.online && item.ip) ? `<span class="token-ip-tag">[${esc(item.ip)}]</span>` : '';
                const isSelf = item.token === activeToken;

                const actionsHtml = isSelf
                    ? `<span class="token-host-badge" title="Текущий ключ этого устройства (защищён от бана и передачи)">🔒 Хост</span>`
                    : `<div class="token-actions-group">
                           <button type="button" class="token-copy-btn btn-ban-token" title="Забанить токен и отключить клиент">🔨</button>
                           <button type="button" class="token-copy-btn btn-copy-raw" title="Скопировать только ключ">🔑</button>
                           <button type="button" class="token-copy-btn btn-copy-invite" title="Скопировать сообщение для мессенджера">📋</button>
                       </div>`;

                row.innerHTML = `
                    <span class="net-dot ${statusClass}" title="${item.online ? 'Online' : 'Offline'}"></span>
                    ${ipBadge}
                    <span class="token-key-text">${esc(item.token)}</span>
                    ${actionsHtml}
                `;

                if (!isSelf) {
                    row.querySelector('.btn-ban-token').addEventListener('click', async (e) => {
                        e.target.disabled = true;
                        await CoreActions.revokeToken(item.token);
                        e.target.disabled = false;
                    });
                    row.querySelector('.btn-copy-raw').addEventListener('click', async (e) => {
                        if (await FileBridge.copyText(item.token)) {
                            e.target.textContent = '✔';
                            setTimeout(() => { e.target.textContent = '🔑'; }, 900);
                        }
                    });
                    row.querySelector('.btn-copy-invite').addEventListener('click', async (e) => {
                        const invite = CoreActions.buildInviteMessage(item.token, encToggle?.checked);
                        if (await FileBridge.copyText(invite)) {
                            e.target.textContent = '✔';
                            setTimeout(() => { e.target.textContent = '📋'; }, 900);
                        }
                    });
                }
                box.appendChild(row);
            });
        }

        function renderMetrics(m) {
            const bar = rootEl.querySelector('#netTelemetryBar');
            if (!bar) return;
            if (!isActiveHost() || !m) {
                bar.style.display = 'none';
                return;
            }
            bar.style.display = 'flex';

            const setText = (sel, txt) => {
                const el = rootEl.querySelector(sel);
                if (el) el.textContent = txt;
            };
            const setWarn = (sel, count) => {
                const el = rootEl.querySelector(sel);
                if (el) el.classList.toggle('has-warn', Number(count) > 0);
            };

            setText('#teleWsTraffic', `↓ ${m.wsIn ?? 0} / ↑ ${m.wsOut ?? 0}`);
            setText('#teleBlocked', m.blocked ?? 0);
            setText('#teleSpam', m.rateLimited ?? 0);
            setText('#teleBad', m.badPackets ?? 0);
            setText('#teleHttpLatency', `~${m.httpAvgMs ?? 0} мс (макс ${m.httpMaxMs ?? 0})`);

            const aiSec = m.aiAvgMs > 0 ? ` • ${(m.aiAvgMs / 1000).toFixed(1)}с` : '';
            const fbTxt = m.aiFallbacks > 0 ? ` • дубл:${m.aiFallbacks}` : '';
            setText('#teleAiStats', `${m.aiTurns ?? 0} ход.${aiSec}${fbTxt}`);

            setWarn('#teleCellBlocked', m.blocked);
            setWarn('#teleCellSpam', m.rateLimited);
            setWarn('#teleCellBad', m.badPackets);
        }

        const unsubInfo = DataStore.on('net:serverInfo', (info) => {
            if (infoLocalIp) infoLocalIp.value = info.localIp;
            if (infoExtIp) infoExtIp.value = info.extIp;
            if (infoCfgPort) infoCfgPort.value = isActiveHost() ? info.port : '—';
            renderTokens(info.tokens);
            renderMetrics(info.metrics);
        });

        const unsubStatus = DataStore.on('net:status', async () => {
            if (genBtn) genBtn.style.display = isActiveHost() ? 'inline-block' : 'none';
            updateNetSummary();
            await CoreActions.refreshServerNetInfo();
        });

        if (genBtn) {
            genBtn.addEventListener('click', async (e) => {
                e.preventDefault();
                e.stopPropagation();
                genBtn.disabled = true;
                const orig = genBtn.textContent;
                try {
                    await CoreActions.issueNewToken();
                } catch (_) {
                    genBtn.textContent = 'Ошибка';
                    setTimeout(() => { genBtn.textContent = orig; }, 2000);
                } finally {
                    genBtn.disabled = false;
                }
            });
        }

        saveNetBtn?.addEventListener('click', async () => {
            const nextNet = {
                token: tokenInput ? tokenInput.value.trim() : savedNet.token,
                serverIp: srvIpInput ? srvIpInput.value.trim() : savedNet.serverIp,
                serverPort: srvPortInput ? srvPortInput.value.trim() : savedNet.serverPort,
                encryption: encToggle ? encToggle.checked : true,
                devMode: devToggle ? devToggle.checked : false
            };
            savedNet = await CoreActions.saveNetworkSettings(nextNet);
            checkDirty();

            const origText = saveNetBtn.textContent;
            saveNetBtn.textContent = '✔ Сохранено';
            setTimeout(() => { saveNetBtn.textContent = origText; }, 1200);
        });

        rootEl.querySelector('#btnResetMetrics')?.addEventListener('click', async () => {
            await fetch('/api/metrics/reset', {
                method: 'POST',
                headers: { 'X-Auth-Token': CoreNetwork.getToken() || savedNet.token }
            });
            await CoreActions.refreshServerNetInfo();
        });

        rootEl.querySelectorAll('.copyable-field').forEach(field => {
            field.addEventListener('click', async () => {
                const val = field.value;
                if (!val || val === '—' || val === 'Скопировано!') return;
                if (await FileBridge.copyText(val)) {
                    field.classList.add('copied');
                    const prev = field.value;
                    field.value = 'Скопировано!';
                    setTimeout(() => { field.classList.remove('copied'); field.value = prev; }, 900);
                }
            });
        });

        await CoreActions.refreshServerNetInfo();
        if (isActiveHost()) {
            savedNet.encryption = DataStore.state.netConfig.encryption;
            savedNet.devMode = DataStore.state.netConfig.devMode;
            applyFields();
        }

        return () => {
            unsubInfo();
            unsubStatus();
        };
    }

    return { mount };
})();
```

