const apiBase = '/api/devices';
let devices = [];
let loading = false;

const typeMeta = {
    'sim-light': { label: '独立模拟器', icon: '💡' },
    light: { label: '灯光', icon: '💡' },
    socket: { label: '插座', icon: '🔌' },
    ac: { label: '空调', icon: '❄️' },
    curtain: { label: '窗帘', icon: '🪟' },
    other: { label: '其他', icon: '📦' }
};

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('register-form');
    const grid = document.getElementById('device-grid');
    const modal = document.getElementById('history-modal');

    form.addEventListener('submit', registerDevice);
    document.getElementById('refresh-btn').addEventListener('click', () => loadDevices(true));
    document.getElementById('history-close').addEventListener('click', closeHistory);
    modal.addEventListener('click', event => {
        if (event.target === modal) {
            closeHistory();
        }
    });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape') {
            closeHistory();
        }
    });

    grid.addEventListener('click', event => {
        const button = event.target.closest('button[data-action]');
        if (!button) {
            return;
        }
        const device = devices.find(item => item.deviceId === button.dataset.id);
        if (!device) {
            return;
        }
        if (button.dataset.action === 'toggle') {
            togglePower(device);
        } else if (button.dataset.action === 'status') {
            reportStatus(device, !device.online);
        } else if (button.dataset.action === 'history') {
            openHistory(device);
        }
    });

    loadDevices(false);
    setInterval(() => loadDevices(false), 5000);
});

async function apiRequest(url, options = {}) {
    try {
        const response = await fetch(url, options);
        const text = await response.text();
        let data = {};
        if (text) {
            try {
                data = JSON.parse(text);
            } catch (error) {
                data = { code: 'ERROR', message: text.slice(0, 200) };
            }
        }
        return data;
    } catch (error) {
        return { code: 'NETWORK_ERROR', message: '请求失败：' + error.message };
    }
}

async function loadDevices(showFeedback) {
    if (loading) {
        return;
    }
    loading = true;
    try {
        const data = await apiRequest(apiBase);
        if (data.code !== 'OK') {
            if (showFeedback) {
                showToast(data.message || '加载设备失败', 'error');
            }
            return;
        }
        devices = data.devices || [];
        renderStats();
        renderDevices();
        if (showFeedback) {
            showToast('数据已刷新', 'success');
        }
    } finally {
        loading = false;
    }
}

function renderStats() {
    document.getElementById('stat-total').textContent = String(devices.length);
    document.getElementById('stat-online').textContent = String(devices.filter(item => item.online).length);
    document.getElementById('stat-on').textContent = String(devices.filter(item => item.powerOn).length);
}

function renderDevices() {
    const grid = document.getElementById('device-grid');
    if (devices.length === 0) {
        grid.innerHTML = '<div class="empty-state">暂无设备，请先注册一台设备。</div>';
        return;
    }
    grid.innerHTML = devices.map(device => {
        const meta = typeMeta[device.type] || typeMeta.other;
        const powerLabel = device.powerOn ? '关闭' : '开启';
        const statusLabel = device.online ? '上报离线' : '上报在线';
        return `
            <article class="device-card">
                <div class="device-top">
                    <div class="device-icon">${meta.icon}</div>
                    <div class="device-title">
                        <h3>${escapeHtml(device.name)}</h3>
                        <span class="device-id">${escapeHtml(device.deviceId)}</span>
                    </div>
                </div>
                <div class="badge-row">
                    <span class="badge ${device.online ? 'badge-online' : 'badge-offline'}">${device.online ? '在线' : '离线'}</span>
                    <span class="badge ${device.powerOn ? 'badge-power-on' : 'badge-power-off'}">${device.powerOn ? '已开启' : '已关闭'}</span>
                    <span class="badge badge-power-off">${meta.label}</span>
                </div>
                <div class="device-meta">
                    <span>位置<strong>${escapeHtml(device.location || '未填写')}</strong></span>
                    <span>最后上报<strong>${formatTime(device.lastSeen)}</strong></span>
                </div>
                <div class="device-actions">
                    <button class="btn btn-primary" type="button" data-action="toggle" data-id="${escapeHtml(device.deviceId)}" ${device.online ? '' : 'disabled'}>${powerLabel}</button>
                    <button class="btn btn-secondary" type="button" ${device.type === 'sim-light' ? 'hidden' : ''} data-action="status" data-id="${escapeHtml(device.deviceId)}">${statusLabel}</button>
                    <button class="btn btn-ghost" type="button" data-action="history" data-id="${escapeHtml(device.deviceId)}">命令历史</button>
                </div>
            </article>
        `;
    }).join('');
}

async function registerDevice(event) {
    event.preventDefault();
    const deviceId = document.getElementById('input-device-id').value.trim();
    if (!deviceId) {
        showToast('请填写设备 ID', 'error');
        return;
    }
    const payload = {
        deviceId,
        name: document.getElementById('input-name').value.trim(),
        type: document.getElementById('input-type').value,
        location: document.getElementById('input-location').value.trim()
    };
    const data = await apiRequest(apiBase, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });
    if (data.code === 'OK') {
        showToast('设备注册成功', 'success');
        document.getElementById('register-form').reset();
        await loadDevices(false);
    } else {
        showToast(data.message || '设备注册失败', 'error');
    }
}

async function togglePower(device) {
    const data = await apiRequest(`${apiBase}/${encodeURIComponent(device.deviceId)}/command`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ powerOn: !device.powerOn })
    });
    if (data.code === 'OK' || data.code === 'PENDING') {
        showToast(data.message || '命令已执行', 'success');
    } else {
        showToast(data.message || data.code || '命令执行失败', 'error');
    }
    await loadDevices(false);
}

async function reportStatus(device, online) {
    const data = await apiRequest(`${apiBase}/${encodeURIComponent(device.deviceId)}/status`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ online, powerOn: online ? device.powerOn : false })
    });
    if (data.code === 'OK') {
        showToast(data.message || '状态已更新', 'success');
    } else {
        showToast(data.message || data.code || '状态上报失败', 'error');
    }
    await loadDevices(false);
}

async function openHistory(device) {
    const data = await apiRequest(`${apiBase}/${encodeURIComponent(device.deviceId)}/history?limit=10`);
    if (data.code !== 'OK') {
        showToast(data.message || '历史查询失败', 'error');
        return;
    }
    document.getElementById('history-title').textContent = `${device.name} · 命令历史`;
    const list = document.getElementById('history-list');
    const commands = data.commands || [];
    if (commands.length === 0) {
        list.innerHTML = '<div class="empty-state">暂无命令记录。</div>';
    } else {
        list.innerHTML = commands.map(command => {
            const ok = command.resultCode === 'OK';
            return `
                <div class="history-item">
                    <div>
                        <h4>#${command.id} · ${escapeHtml(actionLabel(command.action))}</h4>
                        <p>${escapeHtml(command.message || '')}</p>
                        <p>${formatTime(command.timestamp)}</p>
                    </div>
                    <span class="history-code ${ok ? 'ok' : 'fail'}">${escapeHtml(command.resultCode)}</span>
                </div>
            `;
        }).join('');
    }
    document.getElementById('history-modal').hidden = false;
}

function closeHistory() {
    document.getElementById('history-modal').hidden = true;
}

function actionLabel(action) {
    if (action === 'TURN_ON') {
        return '开启命令';
    }
    if (action === 'TURN_OFF') {
        return '关闭命令';
    }
    return action || '命令';
}

function escapeHtml(value) {
    return String(value == null ? '' : value).replace(/[&<>"']/g, char => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[char]));
}

function formatTime(value) {
    const number = Number(value);
    if (!value || number <= 0) {
        return '从未上报';
    }
    return new Date(number).toLocaleString('zh-CN', { hour12: false });
}

function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(6px)';
        setTimeout(() => toast.remove(), 180);
    }, 2800);
}
