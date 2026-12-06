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
