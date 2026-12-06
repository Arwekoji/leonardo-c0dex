/**
 * Модальное окно кастомных параметров облачного API (температура, токены, заголовки).
 */
function openAgentApiModal(roleMeta, chData, onApply) {
    document.getElementById('agentApiCustomModal')?.remove();
    const esc = (s) => String(s || '').replace(/</g, '&lt;').replace(/>/g, '&gt;');

    const backdrop = document.createElement('div');
    backdrop.id = 'agentApiCustomModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box">
            <div class="agent-modal-head">
                <span>⚙️ Параметры API — ${roleMeta.title}</span>
                <button type="button" class="pill-btn" id="btnCloseApiModal">✕</button>
            </div>
            <div class="agent-modal-body">
                <div class="channel-fields-row">
                    <div class="field-group">
                        <label>Температура (0.0 – 2.0)</label>
                        <input type="number" step="0.1" min="0" max="2" class="mini-input" id="inpApiTemp" value="${chData.temperature ?? 0.7}">
                    </div>
                    <div class="field-group">
                        <label>Макс. токенов ответа</label>
                        <input type="number" step="128" min="0" max="32000" class="mini-input" id="inpApiMaxTokens" value="${chData.maxTokens ?? 2048}">
                    </div>
                </div>
                <div class="field-group">
                    <label>Доп. HTTP-заголовки (JSON)</label>
                    <textarea class="mini-input" id="inpApiHeaders" rows="3" style="font-family:var(--font-mono);font-size:11px;" placeholder='{"HTTP-Referer": "https://codex.local"}'>${esc(chData.customHeaders)}</textarea>
                </div>
                <div style="display:flex;justify-content:flex-end;gap:8px;">
                    <button type="button" class="pill-btn" id="btnCancelApiModal">Отмена</button>
                    <button type="button" class="send-btn" id="btnSaveApiModal" style="height:30px;padding:0 14px;">Применить</button>
                </div>
            </div>
        </div>
    `;
    document.body.appendChild(backdrop);

    const close = () => backdrop.remove();
    backdrop.querySelector('#btnCloseApiModal').addEventListener('click', close);
    backdrop.querySelector('#btnCancelApiModal').addEventListener('click', close);
    backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
    backdrop.querySelector('#btnSaveApiModal').addEventListener('click', () => {
        onApply({
            temperature: Number(backdrop.querySelector('#inpApiTemp').value) || 0.7,
            maxTokens: Number(backdrop.querySelector('#inpApiMaxTokens').value) || 2048,
            customHeaders: backdrop.querySelector('#inpApiHeaders').value.trim()
        });
        close();
    });
}
