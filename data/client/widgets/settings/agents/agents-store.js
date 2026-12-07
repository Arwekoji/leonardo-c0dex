/**
 * Состояние, дефолты и сетевые запросы конфигурации ИИ-агентов.
 */
const AgentsStore = (() => {
    const ROLES = [
        { id: 'narrator', title: 'Рассказчик', badge: 'Мастер повествования и описания мира', icon: '📖' },
        { id: 'mechanic', title: 'Механик',    badge: 'Правила GURPS, расчёты и проверки',   icon: '⚙️' },
        { id: 'director', title: 'Режиссёр',   badge: 'Темп сцены, мотивация и лимбика NPC', icon: '🎬' },
        { id: 'critic',   title: 'Критик',     badge: 'Контроль логики и проверка противоречий', icon: '⚖️' }
    ];

    let browserCache = { cdpAvailable: false, browsers: [], endpoints: [], tabs: [] };

    function authHeaders(extra = {}) {
        const token = CoreNetwork.getToken() || DataStore.state.netConfig.token || '';
        return { ...extra, 'X-Auth-Token': token };
    }

    function defaultChannel(enabled) {
        return {
            enabled, name: '', accentColor: '', customAvatar: '',
            protocol: 'HIDDEN_TAB', hiddenService: 'gemini', hiddenUrl: 'https://google.com', hiddenStatus: 'NONE',
            endpoint: '', model: '', targetUrlPattern: '',
            apiEndpoint: 'https://openrouter.ai', apiModel: '', apiKey: '', temperature: 0.7, maxTokens: 2048, customHeaders: '',
            localEndpoint: 'http://127.0.0.1:11434', localModel: '',
            turnPrompt: '', pulsePrompt: '',
            timeoutSec: 90, cooldownSec: 5, maxMessagesBeforeReset: 0, systemPrompt: '', injectPromptOnFirstMsg: true
        };
    }

    function createDefaultState() {
        const res = {};
        ROLES.forEach(r => {
            res[r.id] = {
                autonomous: false,
                allowParallel: r.id !== 'narrator',
                primary: defaultChannel(true),
                fallback: defaultChannel(false)
            };
        });
        return res;
    }

    async function loadAgents() {
        const data = createDefaultState();
        const isActiveHost = DataStore.state.isServerHost && DataStore.state.netStatus.state === 'CONNECTED';
        if (!isActiveHost) return data;
        try {
            const r = await fetch('/api/agents', { cache: 'no-store', headers: authHeaders() });
            if (r.ok) {
                const loaded = await r.json();
                ROLES.forEach(role => {
                    if (!loaded[role.id]) return;
                    if (typeof loaded[role.id].autonomous === 'boolean') data[role.id].autonomous = loaded[role.id].autonomous;
                    if (typeof loaded[role.id].allowParallel === 'boolean') data[role.id].allowParallel = loaded[role.id].allowParallel;
                    if (loaded[role.id].primary) Object.assign(data[role.id].primary, loaded[role.id].primary);
                    if (loaded[role.id].fallback) Object.assign(data[role.id].fallback, loaded[role.id].fallback);
                });
            }
        } catch (_) {}
        return data;
    }

    async function saveAgents(agentsData) {
        const r = await fetch('/api/save-agents', {
            method: 'POST',
            headers: authHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify(agentsData)
        });
        if (!r.ok) throw new Error('Save failed');
    }

    async function fetchBrowsers() {
        const isActiveHost = DataStore.state.isServerHost && DataStore.state.netStatus.state === 'CONNECTED';
        if (!isActiveHost) return browserCache;
        try {
            const r = await fetch('/api/browser-discovery', { cache: 'no-store', headers: authHeaders() });
            if (r.ok) browserCache = await r.json();
        } catch (_) {}
        return browserCache;
    }

    return { ROLES, getBrowsers: () => browserCache, loadAgents, saveAgents, fetchBrowsers, authHeaders };
})();
