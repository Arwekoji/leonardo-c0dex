/**
 * Общий виджет «Лоток дайсов (Полу-ГМ)» для Desktop и Mobile.
 */
const DiceTrayWidget = (() => {
    let isTrayOpen = false;

    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    function toggle(forceState) {
        isTrayOpen = typeof forceState === 'boolean' ? forceState : !isTrayOpen;
        const mainBody = document.getElementById('rightMainBody');
        const trayBody = document.getElementById('diceTrayBody');
        const tabBtn = document.getElementById('btnToggleDiceTray');

        if (mainBody) mainBody.style.display = isTrayOpen ? 'none' : 'flex';
        if (trayBody) trayBody.style.display = isTrayOpen ? 'flex' : 'none';
        if (tabBtn) tabBtn.classList.toggle('active', isTrayOpen);
    }

    function render(rolls) {
        const list = document.getElementById('trayAccumulatedList');
        const count = rolls.length;
        const chipCount = document.getElementById('trayChipCount');
        const alertBadge = document.getElementById('trayAlertBadge');
        if (chipCount) chipCount.textContent = String(count);
        if (alertBadge) alertBadge.textContent = String(count);

        if (!list) return;
        list.innerHTML = '';
        if (count === 0) {
            list.innerHTML = '<div class="empty-placeholder">Лоток пуст</div>';
            return;
        }

        rolls.forEach((item, index) => {
            const row = document.createElement('div');
            row.className = 'roll-item';
            row.innerHTML = `
                <div>
                    <div class="roll-goal">${esc(item.goal)}</div>
                    <div class="roll-res">${esc(item.formula)}: <b>${item.total}</b> [${item.dice.join(' + ')}]</div>
                </div>
                <button class="roll-del-btn" title="Удалить бросок">✕</button>
            `;
            row.querySelector('.roll-del-btn').addEventListener('click', () => DataStore.removeRoll(index));
            list.appendChild(row);
        });
    }

    function init() {
        document.getElementById('btnToggleDiceTray')?.addEventListener('click', () => toggle());
        document.getElementById('inputTrayChip')?.addEventListener('click', () => toggle(true));

        document.getElementById('btnAddRoll')?.addEventListener('click', () => {
            const goalInput = document.getElementById('customRollGoal');
            const formulaInput = document.getElementById('customRollFormula');
            const res = CoreActions.rollCustomDice(goalInput.value, formulaInput.value);
            if (!res) {
                goalInput.focus();
                goalInput.style.borderColor = 'var(--col-raph)';
                return;
            }
            goalInput.style.borderColor = '';
            goalInput.value = '';
        });

        document.getElementById('btnCommitRolls')?.addEventListener('click', () => {
            if (CoreActions.commitAccumulatedRolls()) {
                toggle(false);
            }
        });

        DataStore.on('rolls:changed', render);
        render(DataStore.state.accumulatedRolls);
    }

    return { init, toggle, isOpen: () => isTrayOpen };
})();
