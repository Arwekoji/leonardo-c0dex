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
    `;

    container.querySelector('.inp-local-ep').addEventListener('input', (e) => { chData.localEndpoint = e.target.value.trim(); onDirty(); });
    container.querySelector('.inp-local-model').addEventListener('input', (e) => { chData.localModel = e.target.value.trim(); onDirty(); });
}
