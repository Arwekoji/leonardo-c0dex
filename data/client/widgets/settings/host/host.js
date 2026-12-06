/**
 * Виджет секции «Сеть» и реестра токенов сервера (Desktop & Mobile).
 * Возвращает коллбэк отписки от событий DataStore при закрытии оверлея.
 */
const SettingsNetWidget = (() => {
    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    async function mount(rootEl = document) {
        const netSummary = rootEl.querySelector('#accNetSummary');
        const tokenInput = rootEl.querySelector('#cfgClientToken');
        const srvIpInput = rootEl.querySelector('#cfgServerIp');
        const srvPortInput = rootEl.querySelector('#cfgServerPort');
        const encToggle = rootEl.querySelector('#cfgEncryptionToggle');
        const devToggle = rootEl.querySelector('#cfgDevModeToggle');
        const saveNetBtn = rootEl.querySelector('#btnSaveNetwork');
        const genBtn = rootEl.querySelector('#btnGenerateToken');

        const infoLocalIp = rootEl.querySelector('#infoClientLocalIp');
        const infoExtIp = rootEl.querySelector('#infoClientExtIp');
        const infoCfgPort = rootEl.querySelector('#infoConfigPort');

        const isLocalHost = DataStore.state.isServerHost;
        const isActiveHost = () => isLocalHost && DataStore.state.netStatus.state === 'CONNECTED';

        let savedNet = await FileBridge.loadClientSettings();
        DataStore.setNetConfig(savedNet);

        function updateNetSummary() {
            if (!netSummary) return;
            const roleLabel = isActiveHost() ? 'Сервер' : 'Клиент';
            const encText = encToggle?.checked ? 'AES-256: ВКЛ' : 'AES-256: ВЫКЛ';
            netSummary.textContent = `Статус: ${roleLabel} • ${encText}`;
        }

        function applyFields() {
            if (tokenInput) tokenInput.value = savedNet.token;
            if (srvIpInput) srvIpInput.value = savedNet.serverIp;
            if (srvPortInput) srvPortInput.value = savedNet.serverPort;
            if (encToggle) encToggle.checked = Boolean(savedNet.encryption);
            if (devToggle) devToggle.checked = Boolean(savedNet.devMode);
            if (genBtn) genBtn.style.display = isActiveHost() ? 'inline-block' : 'none';
            updateNetSummary();
        }

        function checkDirty() {
            const tokenDirty = tokenInput && tokenInput.value.trim() !== savedNet.token;
            const ipDirty = srvIpInput && srvIpInput.value.trim() !== savedNet.serverIp;
            const portDirty = srvPortInput && srvPortInput.value.trim() !== savedNet.serverPort;
            const encDirty = encToggle && encToggle.checked !== Boolean(savedNet.encryption);
            const devDirty = devToggle && devToggle.checked !== Boolean(savedNet.devMode);

            tokenInput?.classList.toggle('dirty-field', Boolean(tokenDirty));
            srvIpInput?.classList.toggle('dirty-field', Boolean(ipDirty));
            srvPortInput?.classList.toggle('dirty-field', Boolean(portDirty));

            if (saveNetBtn) {
                saveNetBtn.disabled = !Boolean(tokenDirty || ipDirty || portDirty || encDirty || devDirty);
            }
            updateNetSummary();
        }

        applyFields();
        [tokenInput, srvIpInput, srvPortInput].forEach(el => el?.addEventListener('input', checkDirty));
        [encToggle, devToggle].forEach(el => el?.addEventListener('change', checkDirty));

        function renderTokens(tokensArray) {
            const box = rootEl.querySelector('#cfgServerTokensList');
            if (!box) return;
            if (!isActiveHost() || !Array.isArray(tokensArray) || tokensArray.length === 0) {
                box.innerHTML = '<div class="empty-placeholder">Доступно только авторизованному хосту</div>';
                return;
            }
            box.innerHTML = '';
            const activeToken = CoreNetwork.getToken() || savedNet.token;

            const sorted = [...tokensArray].sort((a, b) => {
                const aSelf = a.token === activeToken;
                const bSelf = b.token === activeToken;
                if (aSelf !== bSelf) return aSelf ? -1 : 1;
                if (Boolean(a.online) !== Boolean(b.online)) return a.online ? -1 : 1;
                return a.token.localeCompare(b.token);
            });

            sorted.forEach(item => {
                const row = document.createElement('div');
                row.className = 'server-token-row';
                const statusClass = item.online ? 'online' : 'offline';
                const ipBadge = (item.online && item.ip) ? `<span class="token-ip-tag">[${esc(item.ip)}]</span>` : '';
                const isSelf = item.token === activeToken;

                const actionsHtml = isSelf
                    ? `<span class="token-host-badge" title="Текущий ключ этого устройства (защищён от бана и передачи)">🔒 Хост</span>`
                    : `<div class="token-actions-group">
                           <button type="button" class="token-copy-btn btn-ban-token" title="Забанить токен и отключить клиент">🔨</button>
                           <button type="button" class="token-copy-btn btn-copy-raw" title="Скопировать только ключ">🔑</button>
                           <button type="button" class="token-copy-btn btn-copy-invite" title="Скопировать сообщение для мессенджера">📋</button>
                       </div>`;

                row.innerHTML = `
                    <span class="net-dot ${statusClass}" title="${item.online ? 'Online' : 'Offline'}"></span>
                    ${ipBadge}
                    <span class="token-key-text">${esc(item.token)}</span>
                    ${actionsHtml}
                `;

                if (!isSelf) {
                    row.querySelector('.btn-ban-token').addEventListener('click', async (e) => {
                        e.target.disabled = true;
                        await CoreActions.revokeToken(item.token);
                        e.target.disabled = false;
                    });
                    row.querySelector('.btn-copy-raw').addEventListener('click', async (e) => {
                        if (await FileBridge.copyText(item.token)) {
                            e.target.textContent = '✔';
                            setTimeout(() => { e.target.textContent = '🔑'; }, 900);
                        }
                    });
                    row.querySelector('.btn-copy-invite').addEventListener('click', async (e) => {
                        const invite = CoreActions.buildInviteMessage(item.token, encToggle?.checked);
                        if (await FileBridge.copyText(invite)) {
                            e.target.textContent = '✔';
                            setTimeout(() => { e.target.textContent = '📋'; }, 900);
                        }
                    });
                }
                box.appendChild(row);
            });
        }

        function renderMetrics(m) {
            const bar = rootEl.querySelector('#netTelemetryBar');
            if (!bar) return;
            if (!isActiveHost() || !m) {
                bar.style.display = 'none';
                return;
            }
            bar.style.display = 'flex';

            const setText = (sel, txt) => {
                const el = rootEl.querySelector(sel);
                if (el) el.textContent = txt;
            };
            const setWarn = (sel, count) => {
                const el = rootEl.querySelector(sel);
                if (el) el.classList.toggle('has-warn', Number(count) > 0);
            };

            setText('#teleWsTraffic', `↓ ${m.wsIn ?? 0} / ↑ ${m.wsOut ?? 0}`);
            setText('#teleBlocked', m.blocked ?? 0);
            setText('#teleSpam', m.rateLimited ?? 0);
            setText('#teleBad', m.badPackets ?? 0);
            setText('#teleHttpLatency', `~${m.httpAvgMs ?? 0} мс (макс ${m.httpMaxMs ?? 0})`);

            const aiSec = m.aiAvgMs > 0 ? ` • ${(m.aiAvgMs / 1000).toFixed(1)}с` : '';
            const fbTxt = m.aiFallbacks > 0 ? ` • дубл:${m.aiFallbacks}` : '';
            setText('#teleAiStats', `${m.aiTurns ?? 0} ход.${aiSec}${fbTxt}`);

            setWarn('#teleCellBlocked', m.blocked);
            setWarn('#teleCellSpam', m.rateLimited);
            setWarn('#teleCellBad', m.badPackets);
        }

        const unsubInfo = DataStore.on('net:serverInfo', (info) => {
            if (infoLocalIp) infoLocalIp.value = info.localIp;
            if (infoExtIp) infoExtIp.value = info.extIp;
            if (infoCfgPort) infoCfgPort.value = isActiveHost() ? info.port : '—';
            renderTokens(info.tokens);
            renderMetrics(info.metrics);
        });

        const unsubStatus = DataStore.on('net:status', async () => {
            if (genBtn) genBtn.style.display = isActiveHost() ? 'inline-block' : 'none';
            updateNetSummary();
            await CoreActions.refreshServerNetInfo();
        });

        if (genBtn) {
            genBtn.addEventListener('click', async (e) => {
                e.preventDefault();
                e.stopPropagation();
                genBtn.disabled = true;
                const orig = genBtn.textContent;
                try {
                    await CoreActions.issueNewToken();
                } catch (_) {
                    genBtn.textContent = 'Ошибка';
                    setTimeout(() => { genBtn.textContent = orig; }, 2000);
                } finally {
                    genBtn.disabled = false;
                }
            });
        }

        saveNetBtn?.addEventListener('click', async () => {
            const nextNet = {
                token: tokenInput ? tokenInput.value.trim() : savedNet.token,
                serverIp: srvIpInput ? srvIpInput.value.trim() : savedNet.serverIp,
                serverPort: srvPortInput ? srvPortInput.value.trim() : savedNet.serverPort,
                encryption: encToggle ? encToggle.checked : true,
                devMode: devToggle ? devToggle.checked : false
            };
            savedNet = await CoreActions.saveNetworkSettings(nextNet);
            checkDirty();

            const origText = saveNetBtn.textContent;
            saveNetBtn.textContent = '✔ Сохранено';
            setTimeout(() => { saveNetBtn.textContent = origText; }, 1200);
        });

        rootEl.querySelector('#btnResetMetrics')?.addEventListener('click', async () => {
            await fetch('/api/metrics/reset', {
                method: 'POST',
                headers: { 'X-Auth-Token': CoreNetwork.getToken() || savedNet.token }
            });
            await CoreActions.refreshServerNetInfo();
        });

        rootEl.querySelectorAll('.copyable-field').forEach(field => {
            field.addEventListener('click', async () => {
                const val = field.value;
                if (!val || val === '—' || val === 'Скопировано!') return;
                if (await FileBridge.copyText(val)) {
                    field.classList.add('copied');
                    const prev = field.value;
                    field.value = 'Скопировано!';
                    setTimeout(() => { field.classList.remove('copied'); field.value = prev; }, 900);
                }
            });
        });

        await CoreActions.refreshServerNetInfo();
        if (isActiveHost()) {
            savedNet.encryption = DataStore.state.netConfig.encryption;
            savedNet.devMode = DataStore.state.netConfig.devMode;
            applyFields();
        }

        return () => {
            unsubInfo();
            unsubStatus();
        };
    }

    return { mount };
})();