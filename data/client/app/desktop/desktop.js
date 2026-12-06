/**
 * Тонкая оболочка Desktop: загрузка зон (pages/) и склейка виджетов.
 */
document.addEventListener('DOMContentLoaded', async () => {
    async function mountHtml(selector, url) {
        const el = document.querySelector(selector);
        if (!el) return;
        const resp = await fetch(url, { cache: 'no-store' });
        if (resp.ok) el.innerHTML = await resp.text();
    }

    await Promise.all([
        mountHtml('#leftPanel', '/pages/left/character-sheet/character.html'),
        mountHtml('#chatMount', '/pages/central/chat/chat.html'),
        mountHtml('#rightPanel', '/pages/right/dice-tray/dice-tray.html'),
        mountHtml('#sideDockWrap', '/pages/shifter/search/dock.html')
    ]);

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

    function setAgentDrawerOpen(isOpen) {
        centerCol?.classList.toggle('drawer-open', isOpen);
        if (drawerArrow) drawerArrow.textContent = isOpen ? '▼ Лог агентов' : '▲ Лог агентов';
    }

    function closeOverlay(restoreDrawer = true) {
        overlayCleanupFns.forEach(fn => { try { fn(); } catch (_) {} });
        overlayCleanupFns = [];
        canvasOverlay.classList.remove('visible');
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
        } catch (err) {
            overlayContent.innerHTML = `<div class="empty-placeholder">Ошибка загрузки (${err.message})</div>`;
        }
    }

    crownBtns.forEach(btn => btn.addEventListener('click', () => openOverlay(btn.dataset.overlay)));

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

    document.querySelectorAll('.pacing-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.pacing-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            CoreActions.setPacing(btn.dataset.mode);
        });
    });
    document.getElementById('btnWorldPulse')?.addEventListener('click', () => CoreActions.sendWorldPulse());

    document.getElementById('statusBand')?.addEventListener('click', () => {
        if (activeOverlayKey) return;
        const open = centerCol?.classList.toggle('drawer-open');
        if (drawerArrow) drawerArrow.textContent = open ? '▼ Лог агентов' : '▲ Лог агентов';
    });

    const tagTooltip = document.createElement('div');
    tagTooltip.className = 'msg-tag-tooltip';
    document.body.appendChild(tagTooltip);
    let pinnedTagEl = null;

    function positionTooltip(chip) {
        const rect = chip.getBoundingClientRect();
        tagTooltip.style.left = Math.max(8, Math.min(rect.left, window.innerWidth - 436)) + 'px';
        const topAbove = rect.top - tagTooltip.offsetHeight - 6;
        tagTooltip.style.top = (topAbove >= 8 ? topAbove : Math.min(rect.bottom + 6, window.innerHeight - tagTooltip.offsetHeight - 8)) + 'px';
    }

    function unpinTagTooltip() {
        if (pinnedTagEl) {
            pinnedTagEl.classList.remove('pinned');
            pinnedTagEl = null;
        }
        tagTooltip.classList.remove('pinned');
        tagTooltip.style.display = 'none';
    }

    document.addEventListener('click', (e) => {
        if (pinnedTagEl && !tagTooltip.contains(e.target) && e.target !== pinnedTagEl) {
            unpinTagTooltip();
        }
    });

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            if (pinnedTagEl) unpinTagTooltip();
            else if (activeOverlayKey) closeOverlay(true);
        }
    });

    function formatMarkdownSafe(rawText) {
        const div = document.createElement('div');
        div.textContent = rawText;
        const escaped = div.innerHTML;

        return escaped
            .split('\n')
            .map(line => {
                const trimmed = line.trim();
                if (trimmed.startsWith('### ') || trimmed.startsWith('#### ')) {
                    return `<h4>${trimmed.replace(/^#{3,4}\s+/, '')}</h4>`;
                }
                if (trimmed.startsWith('## ') || trimmed.startsWith('# ')) {
                    return `<h3>${trimmed.replace(/^#{1,2}\s+/, '')}</h3>`;
                }
                return line;
            })
            .join('\n')
            .replace(/`([^`]+)`/g, '<code>$1</code>')
            .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
            .replace(/\*([^*]+)\*/g, '<em>$1</em>')
            .replace(/\n{3,}/g, '\n\n');
    }

    function appendChatMsg(cls, text, tags = []) {
        const stream = document.getElementById('chatStream');
        if (!stream || (!text && (!tags || tags.length === 0))) return;
        const div = document.createElement('div');
        div.className = `msg ${cls}`;

        if (text) {
            const bodyEl = document.createElement('div');
            bodyEl.innerHTML = formatMarkdownSafe(text);
            div.appendChild(bodyEl);
        }

        if (Array.isArray(tags) && tags.length > 0) {
            const bar = document.createElement('div');
            bar.className = 'msg-tags-bar';
            tags.forEach(t => {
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
                    if (pinnedTagEl === chip) {
                        unpinTagTooltip();
                        return;
                    }
                    unpinTagTooltip();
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

        stream.appendChild(div);
        stream.scrollTop = stream.scrollHeight;
    }

    const userInput = document.getElementById('userInput');
    const sendTurn = () => {
        const text = userInput.value.trim();
        if (CoreActions.sendPlayerTurn(text)) {
            appendChatMsg('player', text);
            userInput.value = '';
        }
    };
    document.getElementById('sendBtn')?.addEventListener('click', sendTurn);
    userInput?.addEventListener('keydown', (e) => { if (e.key === 'Enter') sendTurn(); });

    const netDot = document.getElementById('netStatusDot');
    const pipelineState = document.getElementById('pipelineState');
    function updateNetUi(state, text) {
        if (pipelineState) pipelineState.textContent = `${state} • ${text}`;
        if (netDot) netDot.className = 'net-dot ' + (state === 'CONNECTED' ? 'online' : 'offline');
    }
    DataStore.on('net:status', ({ state, text }) => updateNetUi(state, text));

    await ThemeLoader.initSavedTheme();
    DiceTrayWidget.init();
    await CoreNetwork.connect({
        onStatus: updateNetUi,
        onPacket: (packet) => {
            if (packet.event === 'STATUS') {
                const clock = document.getElementById('worldClock');
                if (clock) clock.textContent = `Ход #${packet.worldVersion} • ${packet.status === 'BUSY' ? 'Оркестр работает...' : 'Ожидание игрока'}`;
            } else if (packet.event === 'STATE_UPDATE' && packet.payload) {
                const res = typeof packet.payload === 'string' ? JSON.parse(packet.payload) : packet.payload;
                appendChatMsg('narrator', res.narrator, res.tags || []);
            } else if (packet.event === 'ERROR' && packet.payload) {
                appendChatMsg('system-note', `⚠️ Сбой оркестра: ${packet.payload}`);
            }
        }
    });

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

