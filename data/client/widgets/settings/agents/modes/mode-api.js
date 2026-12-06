/**
 * Режим 3: Облачный HTTP API (адрес, модель, ключ + модалка кастомных параметров).
 */
function renderAgentApi(container, roleMeta, chData, onDirty) {
    const esc = (s) => String(s || '').replace(/"/g, '&quot;');

    container.innerHTML = `
        <div class="channel-fields-row">
            <input type="text" class="mini-input inp-endpoint" value="${esc(chData.apiEndpoint || 'https://openrouter.ai')}" placeholder="https://openrouter.ai">
            <input type="text" class="mini-input inp-model" value="${esc(chData.apiModel)}" placeholder="Модель (deepseek-chat)">
        </div>
        <div class="mode-inline-row">
            <input type="password" class="mini-input inp-apikey" value="${esc(chData.apiKey)}" placeholder="API-ключ (Bearer)">
            <button type="button" class="pill-btn btn-api-custom" title="Кастомные параметры API">⚙️</button>
        </div>
    `;

    container.querySelector('.inp-endpoint').addEventListener('input', (e) => { chData.apiEndpoint = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-model').addEventListener('input', (e) => { chData.apiModel = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-apikey').addEventListener('input', (e) => { chData.apiKey = e.target.value.trim(); onDirty(); });
    container.querySelector('.btn-api-custom').addEventListener('click', () => {
        openAgentApiModal(roleMeta, chData, (custom) => { Object.assign(chData, custom); onDirty(); });
    });
}
