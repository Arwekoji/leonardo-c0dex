/**
 * Управление каруселью режимов, 4-цветными плашками агентов и полосой присутствия Рассказчика
 */
const ChatStatusController = (() => {
    const MODES = [
        {
            id: 'FREE_ROAM',
            label: 'Свободный',
            desc: 'Свободный режим: произвольные действия и диалоги без жёсткой привязки ко времени'
        },
        {
            id: 'SCENE_FRAME',
            label: 'Кадр',
            desc: 'Кадр (Сцена): действие в рамках текущей сцены и окружения с проверками навыков'
        },
        {
            id: 'COMBAT_ROUND',
            label: 'Раунд',
            desc: 'Боевой раунд (1 секунда GURPS): строгое пошаговое действие, атака, защита или манёвр'
        },
        {
            id: 'WORLD_PULSE',
            label: 'Импульс',
            desc: 'Импульс мира: продвинуть время и события окружения без действия игрока (поле ввода блокируется)'
        }
    ];
    function updateSprite(hasError = false) {
        const sprite = document.getElementById('presenceAnimSprite');
        if (!sprite) return;
        const themeId = DataStore.state.activeThemeId || 'tl03-medieval';
        const themeObj = (DataStore.state.themes || []).find(t => t.id === themeId);
        const asset = hasError ? (themeObj?.errorSprite || '💀') : (themeObj?.sprite || '🛒');

        sprite.classList.toggle('is-halted', hasError);
        if (asset.startsWith('/') || asset.startsWith('http')) {
            sprite.innerHTML = `<img src="${asset}" style="height:16px;width:auto;vertical-align:middle;" alt="">`;
        } else {
            sprite.textContent = asset;
        }
    }

    let modeIndex = 0;
    let roster = [];
    const workStartedAt = new Map();
    let isOrchestraBusy = false;

    function getSelectedMode() {
        return MODES[modeIndex];
    }

    function syncModeUi() {
        const modeBtn = document.getElementById('btnInteractionMode');
        const userInput = document.getElementById('userInput');
        const cur = MODES[modeIndex];
        if (modeBtn) {
            modeBtn.textContent = cur.label;
            modeBtn.dataset.mode = cur.id;
            modeBtn.title = cur.desc;
        }
        if (userInput) {
            const isPulse = cur.id === 'WORLD_PULSE';
            userInput.disabled = isPulse;
            userInput.placeholder = isPulse
                ? 'Режим «Импульс»: нажмите «Ход», чтобы продвинуть события мира...'
                : 'Опишите действие персонажа...';
        }
    }

    function setOrchestraBusy(busy) {
        isOrchestraBusy = Boolean(busy);
        const sendBtn = document.getElementById('sendBtn');
        if (sendBtn) sendBtn.disabled = isOrchestraBusy;
    }

    function renderRoster() {
        const box = document.getElementById('agentStatusBadges');
        const presenceBar = document.getElementById('narratorPresenceBar');
        const presenceLbl = document.getElementById('presenceStatusLabel');
        if (!box) return;

        const now = Date.now();
        box.innerHTML = '';

        roster.forEach(ag => {
            const chip = document.createElement('span');
            chip.className = 'agent-status-chip';

            let cls = 'st-idle';
            let tip = `Ходит после ${ag.afterName || 'Игрока'}`;

            if (ag.state === 'WORKING') {
                if (!workStartedAt.has(ag.role)) workStartedAt.set(ag.role, now);
                const sec = Math.floor((now - workStartedAt.get(ag.role)) / 1000);
                const slowThreshold = Math.max(1, Number(ag.slowAfterSec) || 90);
                if (sec >= slowThreshold) {
                    cls = 'st-slow';
                    tip = `Не отвечает уже ${sec} секунд`;
                } else {
                    cls = 'st-working';
                    tip = `Пишет ответ уже ${sec} секунд`;
                }
            } else {
                workStartedAt.delete(ag.role);
                if (ag.state === 'ERROR' || ag.state === 'DISCONNECTED') {
                    cls = 'st-error';
                    tip = `Ошибка: ${ag.detail || 'обрыв связи, конец лимита или не подключен'}`;
                }
            }

            chip.classList.add(cls);
            chip.title = tip;
            chip.innerHTML = `<span class="chip-dot"></span><span>${ag.name}</span>`;
            box.appendChild(chip);
        });

        const narrator = roster.find(a => a.role === 'narrator');
        if (narrator) ChatHistory.setNarratorProfile(narrator);

        const isAutonomous = Boolean(narrator?.autonomous);
        const isErrState = (st) => st === 'ERROR' || st === 'DISCONNECTED';
        const narratorBroken = !narrator || isErrState(narrator.state);
        const subAgentBroken = !isAutonomous && roster.some(a => a.role !== 'narrator' && isErrState(a.state));
        const anyCriticalError = narratorBroken || subAgentBroken;

        if (presenceBar && presenceLbl) {
            updateSprite(anyCriticalError);
            if (anyCriticalError) {
                presenceBar.style.display = 'flex';
                presenceLbl.className = 'presence-status-label st-offline';
                presenceLbl.textContent = narratorBroken ? 'Не подключен' : 'Сбой субагента';
            } else if (narrator.state === 'WAITING') {
                presenceBar.style.display = 'flex';
                presenceLbl.className = 'presence-status-label st-waiting';
                presenceLbl.textContent = 'В ожидании остальных';
            } else if (narrator.state === 'WORKING' || isOrchestraBusy) {
                presenceBar.style.display = 'flex';
                presenceLbl.className = 'presence-status-label st-writing';
                presenceLbl.textContent = 'Пишет...';
            } else {
                presenceBar.style.display = 'none';
            }
        }
    }

    function updateRoster(newRoster) {
        if (Array.isArray(newRoster)) roster = newRoster;
        renderRoster();
    }

    function init() {
        syncModeUi();
        document.getElementById('btnInteractionMode')?.addEventListener('click', () => {
            modeIndex = (modeIndex + 1) % MODES.length;
            syncModeUi();
        });

        DataStore.on('theme:changed', updateSprite);
        setInterval(() => {
            if (workStartedAt.size > 0) renderRoster();
        }, 1000);
    }

    return { init, getSelectedMode, setOrchestraBusy, updateRoster };
})();
