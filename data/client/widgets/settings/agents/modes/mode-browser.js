/**
 * Режим 2: Внешний браузер (выбор браузера, кнопка запуска, вкладки с тегами драйверов и статус).
 */
function renderAgentBrowserTab(container, chData, browserCache, onDirty, onRefresh, onLaunch) {
    const browsers = browserCache.browsers || [];
    const endpoints = browserCache.endpoints || [];
    const tabs = browserCache.tabs || [];

    container.innerHTML = `
        <div class="mode-triple-row">
            <select class="mini-input sel-browser" title="Выбор установленного/запущенного браузера"></select>
            <button type="button" class="pill-btn btn-refresh-browsers" title="Обновить список браузеров и вкладок">🔄</button>
            <button type="button" class="pill-btn btn-launch-browser" title="Запустить выбранный браузер в особом режиме отладки">🚀</button>
        </div>
        <div class="mode-inline-row">
            <select class="mini-input sel-tab" title="Открытые вкладки с поддержкой драйверов ИИ" disabled></select>
            <span class="proto-status-badge" title="Статус обнаружения драйвера и вкладки">❌</span>
        </div>
        <div class="reset-chat-inline" title="Создавать новый чистый чат каждые N сообщений (0 = не сбрасывать)">
            <span>Новый чат каждые:</span>
            <input type="number" class="mini-input inp-reset-count" min="0" max="100" value="${Number(chData.maxMessagesBeforeReset ?? 0)}">
            <span>сообщ.</span>
        </div>
    `;

    const selBrowser = container.querySelector('.sel-browser');
    const selTab = container.querySelector('.sel-tab');
    const badge = container.querySelector('.proto-status-badge');

    if (browsers.length === 0 && endpoints.length === 0) {
        selBrowser.innerHTML = `<option value="">Браузеры не обнаружены (нажмите 🔄)</option>`;
    } else {
        browsers.forEach(b => {
            const opt = document.createElement('option');
            opt.value = b.id || '';
            opt.dataset.endpoint = b.cdpPort ? `http://127.0.0.1:${b.cdpPort}` : '';
            opt.dataset.cdpReady = b.cdpReady ? '1' : '0';
            opt.dataset.totalTabs = String(b.totalTabs ?? 0);
            opt.textContent = b.cdpReady ? `${b.name} (порт ${b.cdpPort})` : `${b.name} (не запущен в CDP)`;
            selBrowser.appendChild(opt);
        });
        if (browsers.length === 0) {
            endpoints.forEach(ep => {
                const opt = document.createElement('option');
                opt.value = ep.endpoint;
                opt.dataset.endpoint = ep.endpoint;
                opt.dataset.cdpReady = '1';
                opt.dataset.totalTabs = String(ep.totalTabs ?? 0);
                opt.textContent = `${ep.browser} (порт ${ep.port})`;
                selBrowser.appendChild(opt);
            });
        }
    }

    if (chData.browserId) {
        const byId = Array.from(selBrowser.options).find(o => o.value === chData.browserId);
        if (byId) selBrowser.value = chData.browserId;
    } else if (chData.endpoint) {
        const byEp = Array.from(selBrowser.options).find(o => o.dataset.endpoint === chData.endpoint);
        if (byEp) selBrowser.value = byEp.value;
    }

    const selectedOpt = selBrowser.selectedOptions[0];
    if (selectedOpt) {
        chData.browserId = selectedOpt.value;
        chData.endpoint = selectedOpt.dataset.endpoint || '';
    }

    const activeEp = chData.endpoint;
    const epObj = endpoints.find(e => e.endpoint === activeEp);
    const isCdpReady = Boolean(activeEp) && (selectedOpt?.dataset.cdpReady === '1' || Boolean(epObj));
    const totalPages = epObj ? (epObj.totalTabs ?? 0) : Number(selectedOpt?.dataset.totalTabs ?? 0);
    const filteredTabs = activeEp ? tabs.filter(t => t.endpoint === activeEp) : [];

    if (isCdpReady && filteredTabs.length > 0) {
        selTab.disabled = false;
        filteredTabs.forEach(t => {
            const opt = document.createElement('option');
            opt.value = t.title;
            opt.dataset.url = t.url;
            const tagPrefix = t.driverTag ? `[${t.driverTag}] ` : '';
            const shortTitle = t.title.length > 36 ? t.title.slice(0, 36) + '…' : t.title;
            opt.textContent = `${tagPrefix}${shortTitle}`;
            selTab.appendChild(opt);
        });
        const saved = filteredTabs.find(t =>
            (chData.model && t.title.includes(chData.model)) ||
            (chData.targetUrlPattern && t.url.includes(chData.targetUrlPattern))
        );
        if (saved) {
            selTab.value = saved.title;
        } else {
            chData.model = filteredTabs[0].title;
            chData.targetUrlPattern = filteredTabs[0].url.split('?')[0];
            onDirty();
        }
        badge.textContent = '✅';
        badge.title = 'Драйвер активен, вкладка ИИ обнаружена';
    } else if (isCdpReady) {
        selTab.disabled = true;
        selTab.innerHTML = `<option value="">Подходящие сервисы не найдены. Вкладок: ${totalPages}</option>`;
        badge.textContent = '🟠';
        badge.title = 'Браузер запущен в особом режиме, но вкладки с известными драйверами ИИ не открыты';
    } else {
        selTab.disabled = true;
        selTab.innerHTML = `<option value="">Запустите браузер кнопкой 🚀</option>`;
        badge.textContent = '❌';
        badge.title = 'Выбранный браузер не запущен с портом отладки';
    }

    selBrowser.addEventListener('change', (e) => {
        const opt = e.target.selectedOptions[0];
        chData.browserId = e.target.value;
        chData.endpoint = opt?.dataset.endpoint || '';
        renderAgentBrowserTab(container, chData, browserCache, onDirty, onRefresh, onLaunch);
        onDirty();
    });
    selTab.addEventListener('change', (e) => {
        const rawUrl = e.target.selectedOptions[0]?.dataset.url || '';
        chData.model = e.target.value;
        chData.targetUrlPattern = rawUrl.split('?')[0];
        onDirty();
    });
    container.querySelector('.btn-refresh-browsers').addEventListener('click', () => onRefresh());
    container.querySelector('.btn-launch-browser').addEventListener('click', () => {
        if (onLaunch) onLaunch(chData.browserId || '', chData);
    });
    container.querySelector('.inp-reset-count').addEventListener('input', (e) => {
        chData.maxMessagesBeforeReset = Math.max(0, Number(e.target.value) || 0);
        onDirty();
    });
}
