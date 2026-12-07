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
