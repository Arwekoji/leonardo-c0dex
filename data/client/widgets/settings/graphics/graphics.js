/**
 * Виджет секции «Графика» (фиксация всех параметров только по кнопке «Подтвердить»).
 */
const SettingsStyleWidget = (() => {
    const ACC_STORAGE_KEY = 'codex_settings_acc';

    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    function restoreAccordionState(rootEl) {
        let saved = null;
        try { saved = JSON.parse(sessionStorage.getItem(ACC_STORAGE_KEY) || 'null'); } catch (_) {}
        rootEl.querySelectorAll('.acc-section').forEach(section => {
            if (saved && section.id && typeof saved[section.id] === 'boolean') {
                section.classList.toggle('open', saved[section.id]);
            }
            const arrow = section.querySelector('.acc-arrow');
            if (arrow) arrow.textContent = section.classList.contains('open') ? '▾' : '▸';
        });
    }

    function saveAccordionState(rootEl) {
        const state = {};
        rootEl.querySelectorAll('.acc-section[id]').forEach(sec => { state[sec.id] = sec.classList.contains('open'); });
        try { sessionStorage.setItem(ACC_STORAGE_KEY, JSON.stringify(state)); } catch (_) {}
    }

    async function mount(rootEl = document) {
        restoreAccordionState(rootEl);

        rootEl.querySelectorAll('.acc-header').forEach(header => {
            header.addEventListener('click', () => {
                const section = header.closest('.acc-section');
                if (!section) return;
                const isOpen = section.classList.toggle('open');
                const arrow = header.querySelector('.acc-arrow');
                if (arrow) arrow.textContent = isOpen ? '▾' : '▸';
                saveAccordionState(rootEl);
            });
        });

        const themes = DataStore.state.themes.length > 0 ? DataStore.state.themes : await ThemeLoader.fetchThemes();
        const catSelect = rootEl.querySelector('#cfgStyleCategory');
        const dropdown = rootEl.querySelector('#customStyleDropdown');
        const trigger = rootEl.querySelector('#styleDropdownTrigger');
        const menu = rootEl.querySelector('#styleDropdownMenu');
        const activeIcon = rootEl.querySelector('#activeStyleIcon');
        const activeLabel = rootEl.querySelector('#activeStyleLabel');
        const styleSummary = rootEl.querySelector('#accStyleSummary');
        const confirmBtn = rootEl.querySelector('#btnConfirmStyle');

        const lblFont = rootEl.querySelector('#lblFontScale');
        const inpLimit = rootEl.querySelector('#inpChatDomLimit');
        const fsToggle = rootEl.querySelector('#cfgFullscreenToggle');
        const mobileToggle = rootEl.querySelector('#cfgMobileModeToggle');

        let committedTheme = themes.find(t => t.id === DataStore.state.activeThemeId) || themes[0];
        let previewTheme = committedTheme;
        let committedScale = Number(DataStore.state.netConfig?.fontScalePercent) || 100;
        let draftScale = committedScale;
        let committedLimit = Math.max(10, Number(DataStore.state.netConfig?.maxChatDomMessages) || 20);
        let committedFs = DataStore.state.netConfig?.enableFullscreen !== false;
        const isMobileNow = window.location.pathname.includes('/mobile/');

        if (lblFont) lblFont.textContent = `${draftScale}%`;
        if (inpLimit) inpLimit.value = String(committedLimit);
        if (fsToggle) fsToggle.checked = committedFs;
        if (mobileToggle) mobileToggle.checked = isMobileNow;

        function checkDirty() {
            if (!confirmBtn) return;
            const curLimit = Math.max(10, Number(inpLimit?.value) || 20);
            const dirty = (previewTheme?.id !== committedTheme?.id)
                || (draftScale !== committedScale)
                || (curLimit !== committedLimit)
                || (Boolean(fsToggle?.checked) !== committedFs)
                || (Boolean(mobileToggle?.checked) !== isMobileNow);
            confirmBtn.disabled = !dirty;
        }

        rootEl.querySelector('#btnFontDown')?.addEventListener('click', () => {
            draftScale = Math.max(80, draftScale - 5);
            if (lblFont) lblFont.textContent = `${draftScale}%`;
            ThemeLoader.applyFontScale(draftScale);
            checkDirty();
        });
        rootEl.querySelector('#btnFontUp')?.addEventListener('click', () => {
            draftScale = Math.min(150, draftScale + 5);
            if (lblFont) lblFont.textContent = `${draftScale}%`;
            ThemeLoader.applyFontScale(draftScale);
            checkDirty();
        });

        inpLimit?.addEventListener('input', () => {
            inpLimit.value = inpLimit.value.replace(/\D+/g, '');
            checkDirty();
        });
        fsToggle?.addEventListener('change', checkDirty);
        mobileToggle?.addEventListener('change', checkDirty);

        function updateTrigger(theme) {
            if (!theme) {
                if (activeIcon) activeIcon.style.display = 'none';
                if (activeLabel) activeLabel.textContent = 'Нет стилей в категории';
                return;
            }
            if (activeIcon) {
                activeIcon.src = theme.icon || '';
                activeIcon.style.display = theme.icon ? 'inline-block' : 'none';
            }
            if (activeLabel) activeLabel.textContent = theme.name;
        }

        function renderItems() {
            if (!menu) return;
            const cat = catSelect ? catSelect.value : 'all';
            menu.innerHTML = '';
            const filtered = themes.filter(t => cat === 'all' || t.category === cat);
            if (filtered.length === 0) {
                updateTrigger(null);
                menu.innerHTML = '<div class="empty-placeholder" style="border:none;padding:10px;">В этой категории пока нет стилей</div>';
                return;
            }
            updateTrigger(filtered.some(t => t.id === previewTheme?.id) ? previewTheme : filtered[0]);
            filtered.forEach(theme => {
                const item = document.createElement('button');
                item.type = 'button';
                item.className = 'style-dropdown-item' + (theme.id === previewTheme?.id ? ' active' : '');
                const iconHtml = theme.icon ? `<img class="style-icon-img" src="${esc(theme.icon)}" onerror="this.style.display='none'" alt="">` : '';
                item.innerHTML = `${iconHtml}<span>${esc(theme.name)}</span>`;
                item.addEventListener('click', () => {
                    previewTheme = theme;
                    ThemeLoader.applyThemeToDom(theme.id);
                    updateTrigger(theme);
                    dropdown?.classList.remove('open');
                    renderItems();
                    checkDirty();
                });
                menu.appendChild(item);
            });
        }

        confirmBtn?.addEventListener('click', async () => {
            confirmBtn.disabled = true;
            const finalLimit = Math.max(10, Number(inpLimit?.value) || 20);
            if (inpLimit) inpLimit.value = String(finalLimit);
            const finalFs = Boolean(fsToggle?.checked);

            if (previewTheme) {
                committedTheme = previewTheme;
                ThemeLoader.commitTheme(committedTheme.id);
                if (styleSummary) styleSummary.textContent = committedTheme.name;
            }
            committedScale = draftScale;
            ThemeLoader.applyFontScale(committedScale);

            if (finalFs !== committedFs) {
                committedFs = finalFs;
                if (typeof window.nativeSetFullscreen === 'function') window.nativeSetFullscreen(String(committedFs));
            }
            committedLimit = finalLimit;

            const nextCfg = {
                ...DataStore.state.netConfig,
                maxChatDomMessages: committedLimit,
                fontScalePercent: committedScale,
                enableFullscreen: committedFs
            };
            DataStore.setNetConfig(nextCfg);

            try {
                await fetch('/api/save-graphics', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        defaultTheme: committedTheme?.id || DataStore.state.activeThemeId,
                        maxChatDomMessages: committedLimit,
                        fontScalePercent: committedScale,
                        enableFullscreen: committedFs
                    })
                });
            } catch (_) {}

            if (mobileToggle && mobileToggle.checked !== isMobileNow) {
                ThemeLoader.switchViewportMode(mobileToggle.checked);
            }
        });

        if (styleSummary && committedTheme) styleSummary.textContent = committedTheme.name;
        renderItems();

        trigger?.addEventListener('click', (e) => { e.stopPropagation(); dropdown?.classList.toggle('open'); });
        catSelect?.addEventListener('change', renderItems);
        const onDocClick = (e) => { if (dropdown && !dropdown.contains(e.target)) dropdown.classList.remove('open'); };
        document.addEventListener('click', onDocClick);

        return () => {
            document.removeEventListener('click', onDocClick);
            if (previewTheme && committedTheme && previewTheme.id !== committedTheme.id) {
                ThemeLoader.applyThemeToDom(committedTheme.id);
            }
            if (draftScale !== committedScale) {
                ThemeLoader.applyFontScale(committedScale);
            }
        };
    }

    return { mount };
})();
