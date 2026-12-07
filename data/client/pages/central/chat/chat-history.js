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

    function highlightSyntax(escapedCode) {
        const tokens = [];
        const hold = (cls, match) => {
            tokens.push(`<span class="hl-${cls}">${match}</span>`);
            return `@@HL${tokens.length - 1}@@`;
        };
        let s = escapedCode
            .replace(/(\/\/[^\n]*|\/\*[\s\S]*?\*\/|#[^\n]*)/g, m => hold('com', m))
            .replace(/(&quot;(?:\\.|[^&])*?&quot;|&#39;(?:\\.|[^&])*?&#39;|`(?:\\.|[^`])*?`)/g, m => hold('str', m))
            .replace(/(&lt;\/?[a-zA-Z0-9-]+(?:\s[^&]*?)?&gt;)/g, m => hold('tag', m))
            .replace(/\b(const|let|var|function|return|if|else|for|while|switch|case|break|continue|new|try|catch|finally|throw|async|await|import|export|from|class|extends|public|private|protected|static|final|void|int|long|float|double|boolean|String|record|null|true|false|undefined|this|super)\b/g, m => hold('kw', m))
            .replace(/\b(\d+(?:\.\d+)?[fLdD]?)\b/g, m => hold('num', m));

        tokens.forEach((tok, i) => { s = s.replace(`@@HL${i}@@`, tok); });
        return s;
    }

    function formatMarkdownSafe(rawText, codeBlocks = []) {
        const div = document.createElement('div');
        div.textContent = rawText;
        let html = div.innerHTML
            .split('\n')
            .map(line => {
                const t = line.trim();
                if (t === '---' || t === '***') return '<hr class="msg-hr">';
                if (t.startsWith('### ') || t.startsWith('#### ')) return `<h4>${t.replace(/^#{3,4}\s+/, '')}</h4>`;
                if (t.startsWith('## ') || t.startsWith('# ')) return `<h3>${t.replace(/^#{1,2}\s+/, '')}</h3>`;
                if (t.startsWith('&gt; ')) return `<blockquote>${t.slice(5)}</blockquote>`;
                return line;
            })
            .join('\n')
            .replace(/\n*<hr class="msg-hr">\n*/g, '<hr class="msg-hr">')
            .replace(/\n*<blockquote>([\s\S]*?)<\/blockquote>\n*/g, '<blockquote>$1</blockquote>')
            .replace(/`([^`\n]+)`/g, '<code>$1</code>')
            .replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>')
            .replace(/\*([^*\n]+)\*/g, '<em>$1</em>')
            .replace(/\[([^\]]+)\]\((https?:\/\/[^\s)]+)\)/g, '<a class="chat-link" href="$2" target="_blank" rel="noopener noreferrer" title="$2">$1</a>')
            .replace(/(^|[\s(>])(https?:\/\/[^\s<)]+)/g, (_, pfx, url) => {
                const shortHost = url.replace(/^https?:\/\/(www\.)?/, '').split(/[/?#]/)[0];
                return `${pfx}<a class="chat-link" href="${url}" target="_blank" rel="noopener noreferrer" title="${url}">${shortHost}</a>`;
            })
            .replace(/\n{3,}/g, '\n\n');

        if (Array.isArray(codeBlocks)) {
            codeBlocks.forEach((cb, i) => {
                const tmp = document.createElement('div');
                tmp.textContent = cb.code || '';
                const badge = cb.lang ? `<div class="code-lang-badge">${cb.lang.toUpperCase()}</div>` : '';
                const blockHtml = `<div class="code-block-wrap">${badge}<pre><code>${highlightSyntax(tmp.innerHTML)}</code></pre></div>`;
                html = html.replace(new RegExp(`\\n?\\u001F${i}\\u001F\\n?`), blockHtml);
            });
        }

        html = html.replace(/<\/pre><\/div>\n+([^\n<]{1,90})\n*/g, '</pre><div class="code-footnote">$1</div></div>');
        return html;
    }

    let narratorProfile = { name: 'Рассказчик', avatar: '', color: '' };

    function setNarratorProfile(profile) {
        if (!profile) return;
        narratorProfile = {
            name: profile.name || 'Рассказчик',
            avatar: profile.avatar || '',
            color: profile.color || ''
        };
        document.querySelectorAll('#chatStream .msg.narrator').forEach(msgEl => {
            msgEl.style.borderLeftColor = narratorProfile.color || '';
            const oldCard = msgEl.querySelector('.msg-agent-card');
            if (oldCard) oldCard.replaceWith(buildAgentCard(narratorProfile));
        });
    }

    function buildAgentCard(meta) {
        const card = document.createElement('div');
        card.className = 'msg-agent-card';

        const frame = document.createElement('div');
        frame.className = 'msg-agent-avatar';

        const fallbackIcon = document.createElement('span');
        fallbackIcon.textContent = '📜';
        frame.appendChild(fallbackIcon);

        const img = document.createElement('img');
        img.style.cssText = 'width:100%;height:100%;object-fit:cover;display:none;';
        img.onload = () => { img.style.display = 'block'; fallbackIcon.style.display = 'none'; };
        img.onerror = () => { img.style.display = 'none'; fallbackIcon.style.display = 'inline'; };

        const rawAv = (meta.avatar || '').trim();
        if (rawAv) {
            img.src = (rawAv.startsWith('data:') || rawAv.startsWith('http'))
                ? rawAv : `/api/agent-avatar?customPath=${encodeURIComponent(rawAv)}`;
        } else {
            const themeId = DataStore.state.activeThemeId || 'tl03-medieval';
            img.src = `/api/agent-avatar?theme=${encodeURIComponent(themeId)}&role=narrator&slot=primary`;
        }
        frame.appendChild(img);

        const nameEl = document.createElement('div');
        nameEl.className = 'msg-agent-name';
        nameEl.textContent = meta.name || 'Рассказчик';
        if (meta.color) nameEl.style.color = meta.color;

        card.appendChild(frame);
        card.appendChild(nameEl);
        return card;
    }

    function buildMsgNode(item) {
        const div = document.createElement('div');
        div.className = `msg ${item.cls}`;

        if (item.cls === 'narrator') {
            if (narratorProfile.color) div.style.borderLeftColor = narratorProfile.color;
            div.appendChild(buildAgentCard(narratorProfile));
        }

        if (item.text || (Array.isArray(item.codeBlocks) && item.codeBlocks.length > 0)) {
            const bodyEl = document.createElement('div');
            bodyEl.innerHTML = formatMarkdownSafe(item.text || '', item.codeBlocks || []);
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

    function append(cls, text, tags = [], codeBlocks = []) {
        if (!text && (!tags || tags.length === 0) && (!codeBlocks || codeBlocks.length === 0)) return;
        const stream = document.getElementById('chatStream');
        const limit = getLimit();
        const item = { cls, text, tags, codeBlocks };
        history.push(item);

        if (!stream) return;
        stream.appendChild(buildMsgNode(item));

        if ((history.length - renderedStartIdx) === limit + 1 && stream.firstChild) {
            stream.removeChild(stream.firstChild);
            renderedStartIdx++;
        }

        stream.scrollTop = stream.scrollHeight;
        syncControls();
    }

    function loadSnapshot(items) {
        if (!Array.isArray(items)) return;
        history.length = 0;
        items.forEach(it => {
            if (it && (it.text || (Array.isArray(it.tags) && it.tags.length > 0) || (Array.isArray(it.codeBlocks) && it.codeBlocks.length > 0))) {
                history.push({ cls: it.cls || 'narrator', text: it.text || '', tags: it.tags || [], codeBlocks: it.codeBlocks || [] });
            }
        });
        trimToWindowAndScrollBottom();
    }

    function init() {
        document.getElementById('btnLoadMoreChat')?.addEventListener('click', loadMore);
        document.getElementById('btnClearChatCache')?.addEventListener('click', trimToWindowAndScrollBottom);
        document.addEventListener('click', (e) => {
            if (pinnedTagEl && !tagTooltip.contains(e.target) && e.target !== pinnedTagEl) unpinTooltip();
        });
    }

    return { init, append, loadSnapshot, setNarratorProfile, unpinTooltip, hasPinnedTooltip: () => Boolean(pinnedTagEl) };
})();
