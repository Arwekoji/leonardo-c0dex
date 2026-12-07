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
