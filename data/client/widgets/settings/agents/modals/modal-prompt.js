/**
 * Модальное окно редактирования промптов агента.
 */
function openAgentPromptModal(roleMeta, slot, chData, onApply) {
    document.getElementById('agentPromptModal')?.remove();
    const isFallback = slot === 'fallback';
    const isNarrator = roleMeta.id === 'narrator';
    const esc = (s) => String(s || '').replace(/</g, '&lt;').replace(/>/g, '&gt;');

    const bodyHtml = isNarrator
        ? `
            <div class="field-group">
                <label>Приветственный промпт (при старте нового чата)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptWelcome" style="min-height:95px;" placeholder="Стартовая установка мира, стиль повествования и формат ответов...">${esc(chData.systemPrompt)}</textarea>
            </div>
            <div class="field-group">
                <label>Сопроводительный промпт (к каждому обычному ходу)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptTurn" style="min-height:85px;" placeholder="Напоминание правил, формата тегов или контекста сцены на каждый ход...">${esc(chData.turnPrompt)}</textarea>
            </div>
            <div class="field-group">
                <label>Промпт «Импульс» (при активации режима Импульс)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptPulse" style="min-height:85px;" placeholder="Инструкция для самостоятельного продвижения событий мира без действия игрока...">${esc(chData.pulsePrompt)}</textarea>
            </div>
            <label class="toggle-row" style="padding:0;font-size:11px;">
                <input type="checkbox" class="toggle-input" id="chkInjectFirst" ${chData.injectPromptOnFirstMsg !== false ? 'checked' : ''}>
                <span class="toggle-pill"></span>
                <span>Вклеивать приветственный промпт в 1-е сообщение</span>
            </label>
        `
        : `
            <div class="field-group">
                <label>Приветственный промпт (при старте нового чата)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptWelcome" style="min-height:110px;" placeholder="Системная установка роли при старте нового чата...">${esc(chData.systemPrompt)}</textarea>
            </div>
            <div class="field-group">
                <label>Сопроводительный промпт (к каждому обычному ходу)</label>
                <textarea class="mini-input agent-prompt-textarea" id="inpPromptTurn" style="min-height:100px;" placeholder="Инструкция анализа на каждый ход агента...">${esc(chData.turnPrompt)}</textarea>
            </div>
            <label class="toggle-row" style="padding:0;font-size:11px;">
                <input type="checkbox" class="toggle-input" id="chkInjectFirst" ${chData.injectPromptOnFirstMsg !== false ? 'checked' : ''}>
                <span class="toggle-pill"></span>
                <span>Вклеивать приветственный промпт в 1-е сообщение</span>
            </label>
        `;

    const backdrop = document.createElement('div');
    backdrop.id = 'agentPromptModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box prompt-modal-box">
            <div class="agent-modal-head">
                <span>📜 Промпты — ${roleMeta.title} (${isFallback ? 'Дублёр' : 'Основной'})</span>
                <button type="button" class="pill-btn" id="btnClosePromptModal">✕</button>
            </div>
            <div class="agent-modal-body">
                ${bodyHtml}
                <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:4px;">
                    <button type="button" class="pill-btn" id="btnCancelPrompt">Отмена</button>
                    <button type="button" class="send-btn" id="btnSavePrompt" style="height:30px;padding:0 14px;">Сохранить</button>
                </div>
            </div>
        </div>
    `;
    document.body.appendChild(backdrop);

    const close = () => backdrop.remove();
    backdrop.querySelector('#btnClosePromptModal').addEventListener('click', close);
    backdrop.querySelector('#btnCancelPrompt').addEventListener('click', close);
    backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
    backdrop.querySelector('#btnSavePrompt').addEventListener('click', () => {
        const welcome = backdrop.querySelector('#inpPromptWelcome')?.value.trim() || '';
        const turn = backdrop.querySelector('#inpPromptTurn')?.value.trim() || '';
        const pulse = backdrop.querySelector('#inpPromptPulse')?.value.trim() || '';
        const inject = backdrop.querySelector('#chkInjectFirst')?.checked !== false;
        onApply({ systemPrompt: welcome, turnPrompt: turn, pulsePrompt: pulse, injectPromptOnFirstMsg: inject });
        close();
    });
}
