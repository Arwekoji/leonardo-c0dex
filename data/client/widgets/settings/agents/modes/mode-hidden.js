/**
 * Режим 1: Скрытая вкладка (встроенный WebView2).
 * Выбор ИИ-сервиса, кнопка окна входа и индикатор статуса (❌ / 🟠 / ✅).
 */
function renderAgentHiddenTab(container, chData, onDirty, onOpenAuth) {
    const SERVICES = [
        { id: 'gemini',   name: 'Google Gemini Web', url: 'https://google.com' },
        { id: 'chatgpt',  name: 'ChatGPT Web',       url: 'https://chatgpt.com' },
        { id: 'deepseek', name: 'DeepSeek Web',      url: 'https://deepseek.com' },
        { id: 'claude',   name: 'Claude Web',        url: 'https://claude.ai' },
        { id: 'qwen',     name: 'Qwen Chat Web',     url: 'https://qwen.ai' }
    ];

    const selectedSvc = chData.hiddenService || 'gemini';
    const status = chData.hiddenStatus || 'NONE'; // NONE | DOM_ONLY | READY
    const badgeIcon = status === 'READY' ? '✅' : (status === 'DOM_ONLY' ? '🟠' : '❌');
    const badgeTip = status === 'READY'
        ? 'DOM-элементы найдены и аккаунт авторизован'
        : (status === 'DOM_ONLY' ? 'Страница загружена, но требуется авторизация' : 'Вкладка не инициализирована или не найдены DOM-элементы');

    const opts = SERVICES.map(s => `<option value="${s.id}" ${s.id === selectedSvc ? 'selected' : ''}>${s.name}</option>`).join('');

    container.innerHTML = `
        <div class="mode-triple-row">
            <select class="mini-input sel-hidden-service" title="Выбор веб-сервиса">${opts}</select>
            <button type="button" class="pill-btn btn-hidden-auth" title="Открыть окно авторизации сервиса">🔑 Вход</button>
            <span class="proto-status-badge" title="${badgeTip}">${badgeIcon}</span>
        </div>
        <div class="reset-chat-inline" title="Создавать новый чистый чат каждые N сообщений (0 = не сбрасывать)">
            <span>Новый чат каждые:</span>
            <input type="number" class="mini-input inp-reset-count" min="0" max="100" value="${Number(chData.maxMessagesBeforeReset ?? 0)}">
            <span>сообщ.</span>
        </div>
    `;

    container.querySelector('.sel-hidden-service').addEventListener('change', (e) => {
        chData.hiddenService = e.target.value;
        const svc = SERVICES.find(s => s.id === chData.hiddenService);
        if (svc) chData.hiddenUrl = svc.url;
        onDirty();
    });

    container.querySelector('.btn-hidden-auth').addEventListener('click', () => {
        const svc = SERVICES.find(s => s.id === (chData.hiddenService || 'gemini')) || SERVICES[0];
        if (onOpenAuth) onOpenAuth(svc, chData);
    });

    container.querySelector('.inp-reset-count').addEventListener('input', (e) => {
        chData.maxMessagesBeforeReset = Math.max(0, Number(e.target.value) || 0);
        onDirty();
    });
}
