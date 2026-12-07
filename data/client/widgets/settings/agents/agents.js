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
