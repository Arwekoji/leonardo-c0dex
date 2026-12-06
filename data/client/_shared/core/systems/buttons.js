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
