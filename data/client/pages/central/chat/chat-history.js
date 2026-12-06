/**
 * Управление окном последних N сообщений чата (из Ui.maxChatDomMessages),
 * ленивой подгрузкой истории и очисткой кэша DOM.
 */
const ChatHistory = (() => {
    const PAGE_STEP = 10;
    const history = [];
    let renderedStartIdx = 0;

    const tagTooltip = document.createElement('div');
    tagTooltip.className = 'msg-tag-tooltip';
    document.body.appendChild(tagTooltip);
    let pinnedTagEl = null;

    function getLimit() {
        return Number(DataStore.state.netConfig?.maxChatDomMessages) || 20;
    }

    function positionTooltip(chip) {
        const rect = chip.getBoundingClientRect();
        tagTooltip.style.left = Math.max(8, Math.min(rect.left, window.innerWidth - 436)) + 'px';
        const topAbove = rect.top - tagTooltip.offsetHeight - 6;
        tagTooltip.style.top = (topAbove >= 8 ? topAbove : Math.min(rect.bottom + 6, window.innerHeight - tagTooltip.offsetHeight - 8)) + 'px';
    }

    function unpinTooltip() {
        if (pinnedTagEl) {
            pinnedTagEl.classList.remove('pinned');
            pinnedTagEl = null;
        }
        tagTooltip.classList.remove('pinned');
        tagTooltip.style.display = 'none';
    }

    function formatMarkdownSafe(rawText) {
        const div = document.createElement('div');
        div.textContent = rawText;
        return div.innerHTML
            .split('\n')
            .map(line => {
                const t = line.trim();
                if (t.startsWith('### ') || t.startsWith('#### ')) return `<h4>${t.replace(/^#{3,4}\s+/, '')}</h4>`;
                if (t.startsWith('## ') || t.startsWith('# ')) return `<h3>${t.replace(/^#{1,2}\s+/, '')}</h3>`;
                return line;
            })
            .join('\n')
            .replace(/`([^`]+)`/g, '<code>$1</code>')
            .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
            .replace(/\*([^*]+)\*/g, '<em>$1</em>')
            .replace(/\n{3,}/g, '\n\n');
    }

    function buildMsgNode(item) {
        const div = document.createElement('div');
        div.className = `msg ${item.cls}`;

        if (item.text) {
            const bodyEl = document.createElement('div');
            bodyEl.innerHTML = formatMarkdownSafe(item.text);
            div.appendChild(bodyEl);
        }

        if (Array.isArray(item.tags) && item.tags.length > 0) {
            const bar = document.createElement('div');
            bar.className = 'msg-tags-bar';
            item.tags.forEach(t => {
                const chip = document.createElement('span');
                chip.className = 'msg-json-tag';
                chip.textContent = t.label || 'JSON';

                chip.addEventListener('mouseenter', () => {
                    if (pinnedTagEl) return;
                    tagTooltip.textContent = t.detail || '';
                    tagTooltip.style.display = 'block';
                    positionTooltip(chip);
                });
                chip.addEventListener('mouseleave', () => {
                    if (!pinnedTagEl) tagTooltip.style.display = 'none';
                });
                chip.addEventListener('click', (e) => {
                    e.stopPropagation();
                    if (pinnedTagEl === chip) { unpinTooltip(); return; }
                    unpinTooltip();
                    pinnedTagEl = chip;
                    chip.classList.add('pinned');
                    tagTooltip.classList.add('pinned');
                    tagTooltip.textContent = t.detail || '';
                    tagTooltip.style.display = 'block';
                    positionTooltip(chip);
                });
                bar.appendChild(chip);
            });
            div.appendChild(bar);
        }
        return div;
    }

    function syncControls() {
        const btnMore = document.getElementById('btnLoadMoreChat');
        const btnClear = document.getElementById('btnClearChatCache');
        const limit = getLimit();
        const total = history.length;
        const renderedCount = total - renderedStartIdx;

        if (btnMore) btnMore.style.display = (total > limit && renderedStartIdx > 0) ? 'inline-block' : 'none';
        if (btnClear) btnClear.style.display = (total > limit && renderedCount > limit) ? 'inline-block' : 'none';
    }

    function trimToWindowAndScrollBottom() {
        const stream = document.getElementById('chatStream');
        if (!stream) return;
        const limit = getLimit();
        renderedStartIdx = Math.max(0, history.length - limit);

        stream.innerHTML = '';
        for (let i = renderedStartIdx; i < history.length; i++) {
            stream.appendChild(buildMsgNode(history[i]));
        }
        stream.scrollTop = stream.scrollHeight;
        syncControls();
    }

    function loadMore() {
        const stream = document.getElementById('chatStream');
        if (!stream || renderedStartIdx <= 0) return;

        const prevHeight = stream.scrollHeight;
        const nextStart = Math.max(0, renderedStartIdx - PAGE_STEP);
        const frag = document.createDocumentFragment();
        for (let i = nextStart; i < renderedStartIdx; i++) {
            frag.appendChild(buildMsgNode(history[i]));
        }
        stream.insertBefore(frag, stream.firstChild);
        renderedStartIdx = nextStart;
        stream.scrollTop = stream.scrollHeight - prevHeight;
        syncControls();
    }

    function append(cls, text, tags = []) {
        if (!text && (!tags || tags.length === 0)) return;
        const stream = document.getElementById('chatStream');
        const limit = getLimit();
        const item = { cls, text, tags };
        history.push(item);

        if (!stream) return;
        stream.appendChild(buildMsgNode(item));

        // Если пользователь не открывал старый кэш — поддерживаем окно ровно из limit последних сообщений
        if ((history.length - renderedStartIdx) === limit + 1 && stream.firstChild) {
            stream.removeChild(stream.firstChild);
            renderedStartIdx++;
        }

        stream.scrollTop = stream.scrollHeight;
        syncControls();
    }

    function init() {
        document.getElementById('btnLoadMoreChat')?.addEventListener('click', loadMore);
        document.getElementById('btnClearChatCache')?.addEventListener('click', trimToWindowAndScrollBottom);
        document.addEventListener('click', (e) => {
            if (pinnedTagEl && !tagTooltip.contains(e.target) && e.target !== pinnedTagEl) unpinTooltip();
        });
    }

    return { init, append, unpinTooltip, hasPinnedTooltip: () => Boolean(pinnedTagEl) };
})();
