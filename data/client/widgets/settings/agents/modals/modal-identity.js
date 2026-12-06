/**
 * Модальное окно профиля агента: имя, аватар (с ресайзом) и цвет акцента.
 */
function openAgentIdentityModal(roleMeta, slot, chData, onApply) {
    document.getElementById('agentIdentityModal')?.remove();
    const isFallback = slot === 'fallback';
    const initialColor = /^#[0-9a-fA-F]{6}$/.test(chData.accentColor || '') ? chData.accentColor : '#6b705c';
    const ltRegex = new RegExp(String.fromCharCode(60), 'g');
    const esc = (s) => String(s || '').replace(/"/g, '&quot;').replace(ltRegex, '&lt;');

    const backdrop = document.createElement('div');
    backdrop.id = 'agentIdentityModal';
    backdrop.className = 'agent-modal-backdrop';
    backdrop.innerHTML = `
        <div class="agent-modal-box">
            <div class="agent-modal-head">
                <span>${roleMeta.title} (${isFallback ? 'Дублёр' : 'Основной'})</span>
                <button type="button" class="pill-btn" id="btnCloseAgentModal">✕</button>
            </div>
            <div class="agent-modal-body">
                <div class="field-group">
                    <label>Имя агента (отображается через // в заголовке)</label>
                    <input type="text" class="mini-input" id="inpAgentName" value="${esc(chData.name)}" placeholder="По умолчанию">
                </div>
                <div class="field-group">
                    <label>Путь к аватару или файл с диска</label>
                    <div style="display:flex;gap:6px;">
                        <input type="text" class="mini-input" id="inpAgentAvatarPath" value="${esc(chData.customAvatar)}" placeholder="Из темы или путь...">
                        <button type="button" class="pill-btn" id="btnPickAvatarFile">📂 Файл</button>
                        <input type="file" id="inpAgentAvatarFile" accept="image/*" style="display:none;">
                    </div>
                </div>
                <div class="field-group">
                    <label>Цвет акцента</label>
                    <div style="display:flex;align-items:center;gap:8px;">
                        <input type="color" id="inpAgentColor" value="${initialColor}" style="width:42px;height:28px;border:none;background:none;cursor:pointer;">
                        <label class="toggle-row" style="padding:0;font-size:11px;">
                            <input type="checkbox" class="toggle-input" id="chkUseCustomColor" ${chData.accentColor ? 'checked' : ''}>
                            <span class="toggle-pill"></span><span>Свой цвет</span>
                        </label>
                    </div>
                </div>
                <div style="display:flex;justify-content:space-between;margin-top:6px;">
                    <button type="button" class="pill-btn" id="btnResetAgentId" style="color:var(--col-raph);">🗑 Сбросить</button>
                    <button type="button" class="send-btn" id="btnApplyAgentId" style="height:30px;padding:0 14px;">Применить</button>
                </div>
            </div>
        </div>
    `;
    document.body.appendChild(backdrop);

    const inpName = backdrop.querySelector('#inpAgentName');
    const inpAvatar = backdrop.querySelector('#inpAgentAvatarPath');
    const inpFile = backdrop.querySelector('#inpAgentAvatarFile');
    const inpColor = backdrop.querySelector('#inpAgentColor');
    const chkColor = backdrop.querySelector('#chkUseCustomColor');
    const close = () => backdrop.remove();

    backdrop.querySelector('#btnCloseAgentModal').addEventListener('click', close);
    backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
    inpColor.addEventListener('input', () => { chkColor.checked = true; });
    backdrop.querySelector('#btnPickAvatarFile').addEventListener('click', () => inpFile.click());

    inpFile.addEventListener('change', () => {
        const file = inpFile.files?.[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
            const img = new Image();
            img.onload = () => {
                const canvas = Object.assign(document.createElement('canvas'), { width: 128, height: 128 });
                const scale = Math.max(128 / img.width, 128 / img.height);
                canvas.getContext('2d').drawImage(img, (128 - img.width * scale) / 2, (128 - img.height * scale) / 2, img.width * scale, img.height * scale);
                inpAvatar.value = canvas.toDataURL('image/webp', 0.85);
            };
            img.src = String(reader.result || '');
        };
        reader.readAsDataURL(file);
        inpFile.value = '';
    });

    backdrop.querySelector('#btnResetAgentId').addEventListener('click', () => { inpName.value = ''; inpAvatar.value = ''; chkColor.checked = false; });
    backdrop.querySelector('#btnApplyAgentId').addEventListener('click', () => {
        onApply(inpName.value.trim(), inpAvatar.value.trim(), chkColor.checked ? inpColor.value : '');
        close();
    });
}
