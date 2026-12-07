package org.maven.network.agents.bridges.browser;

import tools.jackson.databind.ObjectMapper;

/**
 * Структурированный сериализатор DOM -> { text, blocks } без строковых костылей
 */
final class DomScripts {
    private DomScripts() {}

    static String buildSerializerFn(DriverRegistry.DriverSpec drv, ObjectMapper mapper) throws Exception {
        String excludeJson = mapper.writeValueAsString(drv.excludeSelectors());
        String userSelJson = mapper.writeValueAsString(drv.userContainerSelector());
        return """
                const extractEmbeddedQuery = (node) => {
                  const h = node.querySelector('[data-ignore-copy]');
                  if (!h) return '';
                  const raw = (h.textContent || '').trim();
                  const firstQ = raw.indexOf('"');
                  const lastQ = raw.lastIndexOf('"');
                  return (firstQ >= 0 && lastQ > firstQ) ? raw.slice(firstQ + 1, lastQ).trim() : '';
                };

                const serializeNode = (node, stripUserBlocks = false) => {
                  const liveEls = Array.from(node.querySelectorAll('*'));
                  const hiddenFlags = liveEls.map(el => {
                    if (el.tagName === 'BR' || el.tagName === 'WBR') return false;
                    const st = window.getComputedStyle(el);
                    return st.display === 'none' || st.visibility === 'hidden' || el.getAttribute('aria-hidden') === 'true';
                  });

                  const clone = node.cloneNode(true);
                  const cloneEls = Array.from(clone.querySelectorAll('*'));
                  for (let i = cloneEls.length - 1; i >= 0; i--) {
                    if (hiddenFlags[i]) cloneEls[i].remove();
                  }

                  const trash = [
                    '[data-ignore-copy]', 'button', 'svg', '[role="button"]', '[role="status"]',
                    '[role="alert"]', '[role="dialog"]', '[aria-live]', 'style', 'script',
                    'nav', 'header', 'footer', 'form', 'textarea', '[contenteditable="true"]',
                    'img', 'video', '[hidden]', ...%s
                  ];
                  if (stripUserBlocks && %s) trash.push(%s);
                  trash.forEach(q => {
                    if (!q) return;
                    try { clone.querySelectorAll(q).forEach(n => n.remove()); } catch (_) {}
                  });

                  const blocks = [];
                  let lastLang = '';
                  const walk = (el, depth = 0) => {
                    if (el.nodeType === 3) return el.textContent.replace(/\\s+/g, ' ');
                    if (el.nodeType !== 1) return '';
                    const tag = el.tagName;

                    if (tag === 'PRE') {
                      const codeEl = el.querySelector('code') || el;
                      const raw = (codeEl.innerText || codeEl.textContent || '')
                        .replace(/\\r\\n/g, '\\n').replace(/\\n{2,}/g, '\\n').replace(/^\\n+|\\n+$/g, '');
                      const lang = lastLang || (codeEl.className.match(/language-([a-zA-Z0-9#+-]+)/) || [])[1] || '';
                      lastLang = '';
                      if (!raw) return '';
                      const idx = blocks.length;
                      blocks.push({ lang, code: raw });
                      return '\\n\\u001F' + idx + '\\u001F\\n';
                    }

                    const kids = () => Array.from(el.childNodes).map(c => walk(c, depth)).join('');

                    if (tag === 'BR') return '\\n';
                    if (tag === 'HR') return '\\n---\\n';
                    if (tag === 'STRONG' || tag === 'B') { const t = kids().trim(); return t ? ' **' + t + '** ' : ''; }
                    if (tag === 'EM' || tag === 'I') { const t = kids().trim(); return t ? ' *' + t + '* ' : ''; }
                    if (tag === 'CODE') { const t = kids().trim(); return t ? ' `' + t + '` ' : ''; }
                    if (tag === 'A') {
                      const href = (el.getAttribute('href') || '').trim();
                      const label = kids().replace(/\\s+/g, ' ').trim();
                      if (!href || href.startsWith('javascript:')) return label;
                      const cleanTitle = label && !label.startsWith('http') ? label : href.replace(/^https?:\\/\\/(www\\.)?/, '').split(/[/?#]/)[0];
                      return ' [' + cleanTitle + '](' + href + ') ';
                    }
                    if (/^H[1-4]$/.test(tag)) {
                      const t = kids().trim();
                      return t ? '\\n\\n' + '#'.repeat(Number(tag[1])) + ' ' + t + '\\n\\n' : '';
                    }
                    if (tag === 'BLOCKQUOTE') {
                      const t = kids().trim();
                      return t ? '\\n' + t.split('\\n').map(l => '> ' + l.trim()).join('\\n') + '\\n' : '';
                    }
                    if (tag === 'UL' || tag === 'OL') {
                      return '\\n' + Array.from(el.children).map(c => walk(c, depth + 1)).join('') + '\\n';
                    }
                    if (tag === 'LI') {
                      const t = kids().trim();
                      return t ? '\\n' + '  '.repeat(Math.max(0, depth - 1)) + '• ' + t + '\\n' : '';
                    }
                    if (tag === 'TR') {
                      const cells = Array.from(el.children).map(td => walk(td, depth).trim()).filter(Boolean);
                      return cells.length ? '| ' + cells.join(' | ') + ' |\\n' : '';
                    }
                    if (tag === 'P') { const t = kids().trim(); return t ? '\\n\\n' + t + '\\n\\n' : ''; }
                    if (tag === 'DIV' || tag === 'SECTION' || tag === 'ARTICLE') {
                      const rawTxt = (el.textContent || '').trim();
                      const nextEl = el.nextElementSibling;
                      const nextIsPre = nextEl && (nextEl.tagName === 'PRE' || nextEl.querySelector('pre'));
                      if (nextIsPre && /^[a-zA-Z0-9#+-]{1,15}$/.test(rawTxt)) { lastLang = rawTxt.toLowerCase(); return ''; }
                      const t = kids();
                      return t.trim() ? t + '\\n' : '';
                    }
                    return kids();
                  };

                  const text = walk(clone).replace(/[ \\t]+\\n/g, '\\n').replace(/\\n{3,}/g, '\\n\\n').trim();
                  return { text, blocks };
                };
                """.formatted(excludeJson, userSelJson, userSelJson);
    }

    static String buildExtractLastJs(DriverRegistry.DriverSpec drv, ObjectMapper mapper) throws Exception {
        String sel = mapper.writeValueAsString(drv.replyContainerSelector());
        return "(() => { const sel = " + sel + "; if (!sel) return ''; const list = document.querySelectorAll(sel); if (!list.length) return ''; "
                + buildSerializerFn(drv, mapper) + " return JSON.stringify(serializeNode(list[list.length - 1], true)); })()";
    }

    static String buildExtractHistoryJs(DriverRegistry.DriverSpec drv, ObjectMapper mapper) throws Exception {
        String userSel = mapper.writeValueAsString(drv.userContainerSelector());
        String aiSel = mapper.writeValueAsString(drv.replyContainerSelector());
        return """
                (() => {
                  const uSel = %s, aSel = %s;
                  if (!aSel) return '[]';
                  %s
                  const items = [];
                  if (uSel) document.querySelectorAll(uSel).forEach(el => items.push({ role: 'player', el }));
                  document.querySelectorAll(aSel).forEach(el => items.push({ role: 'narrator', el }));
                  items.sort((a, b) => (a.el.compareDocumentPosition(b.el) & Node.DOCUMENT_POSITION_FOLLOWING) ? -1 : 1);
                  const out = [];
                  for (const it of items) {
                    if (it.role === 'narrator') {
                      const embQ = extractEmbeddedQuery(it.el);
                      if (embQ) out.push({ role: 'player', text: embQ, blocks: [] });
                      const res = serializeNode(it.el, true);
                      if (res.text || res.blocks.length) out.push({ role: 'narrator', text: res.text, blocks: res.blocks });
                    } else {
                      const res = serializeNode(it.el, false);
                      if (res.text) out.push({ role: 'player', text: res.text, blocks: [] });
                    }
                  }
                  return JSON.stringify(out);
                })()
                """.formatted(userSel, aiSel, buildSerializerFn(drv, mapper));
    }
}
