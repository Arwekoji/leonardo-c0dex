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
