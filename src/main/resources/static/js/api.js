const API_BASE = '/api/tickets';

function escapeHtml(value) {
    if (value === null || value === undefined) {
        return '';
    }
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatDateTime(isoString) {
    if (!isoString) {
        return '-';
    }
    const date = new Date(isoString);
    if (Number.isNaN(date.getTime())) {
        return isoString;
    }
    return date.toLocaleString(undefined, {
        year: 'numeric',
        month: 'short',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function getPriorityBadge(priority) {
    const normalized = (priority || 'Medium').toLowerCase();
    let cssClass = 'priority-medium';
    if (normalized === 'critical') cssClass = 'priority-critical';
    else if (normalized === 'high') cssClass = 'priority-high';
    else if (normalized === 'low') cssClass = 'priority-low';
    return `<span class="badge-pill ${cssClass}">${escapeHtml(priority)}</span>`;
}

function getStatusBadge(status) {
    const normalized = (status || 'Open').toLowerCase();
    let cssClass = 'status-open';
    if (normalized === 'in progress') cssClass = 'status-in-progress';
    else if (normalized === 'resolved') cssClass = 'status-resolved';
    return `<span class="badge-pill ${cssClass}">${escapeHtml(status)}</span>`;
}

function getCategoryBadge(category) {
    return `<span class="badge-pill category-badge">${escapeHtml(category)}</span>`;
}

function showToast(message, type = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container-custom';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast-alert ${type === 'error' ? 'toast-error' : 'toast-success'}`;
    toast.innerHTML = `
        <span>${escapeHtml(message)}</span>
        <button type="button" class="btn-close btn-close-white btn-sm" aria-label="Close"></button>
    `;
    toast.querySelector('button').addEventListener('click', () => toast.remove());
    container.appendChild(toast);

    setTimeout(() => {
        if (toast.parentNode) {
            toast.remove();
        }
    }, 4500);
}

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        },
        ...options
    });

    let data = null;
    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
        data = await response.json();
    }

    if (!response.ok) {
        const error = new Error((data && data.message) || `Request failed with status ${response.status}`);
        error.status = response.status;
        error.fieldErrors = data && data.fieldErrors ? data.fieldErrors : null;
        throw error;
    }

    return data;
}

const TicketApi = {
    create(payload) {
        return apiRequest(API_BASE, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
    },
    getAll(params = {}) {
        const query = new URLSearchParams();
        Object.entries(params).forEach(([key, value]) => {
            if (value !== undefined && value !== null && String(value).trim() !== '') {
                query.append(key, String(value).trim());
            }
        });
        const qs = query.toString();
        return apiRequest(qs ? `${API_BASE}?${qs}` : API_BASE);
    },
    search(params = {}) {
        const query = new URLSearchParams();
        Object.entries(params).forEach(([key, value]) => {
            if (value !== undefined && value !== null && String(value).trim() !== '') {
                query.append(key, String(value).trim());
            }
        });
        const qs = query.toString();
        return apiRequest(qs ? `${API_BASE}/search?${qs}` : `${API_BASE}/search`);
    },
    getById(id) {
        return apiRequest(`${API_BASE}/${encodeURIComponent(id)}`);
    },
    updateStatus(id, status) {
        return apiRequest(`${API_BASE}/${encodeURIComponent(id)}`, {
            method: 'PUT',
            body: JSON.stringify({ status })
        });
    },
    remove(id) {
        return apiRequest(`${API_BASE}/${encodeURIComponent(id)}`, {
            method: 'DELETE'
        });
    },
    getStats() {
        return apiRequest(`${API_BASE}/stats`);
    }
};

document.addEventListener('DOMContentLoaded', () => {
    const toggleBtn = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('open');
        });
    }
});
