/**
 * Модальное окно редактирования системного промпта агента.
 */
function openAgentPromptModal(roleMeta, slot, chData, onApply) {
    document.getElementById('agentPromptModal')?.remove();
    const isFallback = slot === 'fallback';
    const esc = (s) => String(s || '').replace(/</g, '&lt;').replace(/>/g, '&gt;');

    const backdrop = document.createElement('div');
    backdrop.id = 'agentPromptModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box prompt-modal-box">
            <div class="agent-modal-head">
                <span>📜 Системный промпт — ${roleMeta.title} (${isFallback ? 'Дублёр' : 'Основной'})</span>
                <button type="button" class="pill-btn" id="btnClosePromptModal">✕</button>
            </div>
            <div class="agent-modal-body">
                <textarea class="mini-input agent-prompt-textarea" id="inpAgentPrompt" placeholder="Системная инструкция...">${esc(chData.systemPrompt)}</textarea>
                <label class="toggle-row" style="padding:0;font-size:11px;">
                    <input type="checkbox" class="toggle-input" id="chkInjectFirst" ${chData.injectPromptOnFirstMsg !== false ? 'checked' : ''}>
                    <span class="toggle-pill"></span>
                    <span>Вклеивать в 1-е сообщение при старте нового чата</span>
                </label>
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
        onApply(backdrop.querySelector('#inpAgentPrompt').value.trim(), backdrop.querySelector('#chkInjectFirst').checked);
        close();
    });
}
