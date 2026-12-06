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
