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
