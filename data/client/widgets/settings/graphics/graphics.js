/**
 * Виджет аккордеона и секции «Визуальный стиль» (Desktop & Mobile).
 * Возвращает коллбэк отката неподтверждённой темы при закрытии окна настроек.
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
        try {
            saved = JSON.parse(sessionStorage.getItem(ACC_STORAGE_KEY) || 'null');
        } catch (_) {}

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
        rootEl.querySelectorAll('.acc-section[id]').forEach(sec => {
            state[sec.id] = sec.classList.contains('open');
        });
        try {
            sessionStorage.setItem(ACC_STORAGE_KEY, JSON.stringify(state));
        } catch (_) {}
    }

    async function mount(rootEl = document) {
        // 1. Аккордеон с восстановлением и сохранением состояния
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

        // 2. Тумблер «Мобильная версия»
        const mobileToggle = rootEl.querySelector('#cfgMobileModeToggle');
        if (mobileToggle) {
            mobileToggle.checked = window.location.pathname.includes('/mobile/');
            mobileToggle.addEventListener('change', () => {
                ThemeLoader.switchViewportMode(mobileToggle.checked);
            });
        }

        // 3. Выбор и предпросмотр темы
        const themes = DataStore.state.themes.length > 0
            ? DataStore.state.themes
            : await ThemeLoader.fetchThemes();

        const catSelect = rootEl.querySelector('#cfgStyleCategory');
        const dropdown = rootEl.querySelector('#customStyleDropdown');
        const trigger = rootEl.querySelector('#styleDropdownTrigger');
        const menu = rootEl.querySelector('#styleDropdownMenu');
        const activeIcon = rootEl.querySelector('#activeStyleIcon');
        const activeLabel = rootEl.querySelector('#activeStyleLabel');
        const styleSummary = rootEl.querySelector('#accStyleSummary');
        const confirmBtn = rootEl.querySelector('#btnConfirmStyle');

        let committedTheme = themes.find(t => t.id === DataStore.state.activeThemeId) || themes[0];
        let previewTheme = committedTheme;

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
                const iconHtml = theme.icon
                    ? `<img class="style-icon-img" src="${esc(theme.icon)}" onerror="this.style.display='none'" alt="">`
                    : '';
                item.innerHTML = `${iconHtml}<span>${esc(theme.name)}</span>`;
                item.addEventListener('click', () => {
                    previewTheme = theme;
                    ThemeLoader.applyThemeToDom(theme.id);
                    updateTrigger(theme);
                    if (confirmBtn) confirmBtn.disabled = (previewTheme.id === committedTheme.id);
                    dropdown?.classList.remove('open');
                    renderItems();
                });
                menu.appendChild(item);
            });
        }

        confirmBtn?.addEventListener('click', () => {
            if (!previewTheme) return;
            committedTheme = previewTheme;
            ThemeLoader.commitTheme(committedTheme.id);
            if (styleSummary) styleSummary.textContent = committedTheme.name;
            confirmBtn.disabled = true;
        });

        if (styleSummary && committedTheme) styleSummary.textContent = committedTheme.name;
        renderItems();

        trigger?.addEventListener('click', (e) => {
            e.stopPropagation();
            dropdown?.classList.toggle('open');
        });
        catSelect?.addEventListener('change', renderItems);

        const onDocClick = (e) => {
            if (dropdown && !dropdown.contains(e.target)) dropdown.classList.remove('open');
        };
        document.addEventListener('click', onDocClick);

        return () => {
            document.removeEventListener('click', onDocClick);
            if (previewTheme && committedTheme && previewTheme.id !== committedTheme.id) {
                ThemeLoader.applyThemeToDom(committedTheme.id);
            }
        };
    }

    return { mount };
})();
