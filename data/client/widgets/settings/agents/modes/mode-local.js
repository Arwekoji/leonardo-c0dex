/**
 * Режим 4: Локальная нейросеть (Ollama / LM Studio / koboldcpp).
 */
function renderAgentLocal(container, chData, onDirty) {
    const esc = (s) => String(s || '').replace(/"/g, '&quot;');

    container.innerHTML = `
        <div class="channel-fields-row">
            <input type="text" class="mini-input inp-local-ep" value="${esc(chData.localEndpoint || 'http://127.0.0.1:11434')}" placeholder="http://127.0.0.1:11434">
            <input type="text" class="mini-input inp-local-model" value="${esc(chData.localModel)}" placeholder="Локальная модель (qwen2.5:14b)">
        </div>
        <div class="reset-chat-inline" title="Сбрасывать контекст каждые N сообщений (0 = не сбрасывать)">
            <span>Новый чат каждые:</span>
            <input type="number" class="mini-input inp-reset-count" min="0" max="100" value="${Number(chData.maxMessagesBeforeReset ?? 0)}">
            <span>сообщ.</span>
        </div>
    `;

    container.querySelector('.inp-local-ep').addEventListener('input', (e) => { chData.localEndpoint = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-local-model').addEventListener('input', (e) => { chData.localModel = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-reset-count').addEventListener('input', (e) => {
        chData.maxMessagesBeforeReset = Math.max(0, Number(e.target.value) || 0);
        onDirty();
    });
}
