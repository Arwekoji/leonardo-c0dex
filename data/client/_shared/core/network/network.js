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
