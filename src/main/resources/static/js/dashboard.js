let categoryChartInstance = null;
let priorityChartInstance = null;

async function loadDashboard() {
    try {
        const stats = await TicketApi.getStats();

        document.getElementById('statTotal').textContent = stats.totalTickets ?? 0;
        document.getElementById('statOpen').textContent = stats.openTickets ?? 0;
        document.getElementById('statInProgress').textContent = stats.inProgressTickets ?? 0;
        document.getElementById('statResolved').textContent = stats.resolvedTickets ?? 0;
        document.getElementById('statHighPriority').textContent = stats.highPriorityTickets ?? 0;

        renderCategoryChart(stats.categoryStats || {});
        renderPriorityChart(stats.priorityStats || {});
        renderRecentTickets(stats.recentTickets || []);
    } catch (error) {
        showToast(error.message || 'Failed to load dashboard statistics', 'error');
    }
}

function renderCategoryChart(categoryStats) {
    const labels = Object.keys(categoryStats);
    const values = Object.values(categoryStats);

    if (categoryChartInstance) {
        categoryChartInstance.destroy();
    }

    const ctx = document.getElementById('categoryChart').getContext('2d');
    categoryChartInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{
                data: values,
                backgroundColor: ['#4f46e5', '#0ea5e9', '#10b981', '#f59e0b'],
                borderWidth: 2,
                borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'bottom' }
            }
        }
    });
}

function renderPriorityChart(priorityStats) {
    const labels = Object.keys(priorityStats);
    const values = Object.values(priorityStats);

    if (priorityChartInstance) {
        priorityChartInstance.destroy();
    }

    const ctx = document.getElementById('priorityChart').getContext('2d');
    priorityChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels,
            datasets: [{
                label: 'Tickets',
                data: values,
                backgroundColor: ['#dc2626', '#f97316', '#eab308', '#22c55e'],
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { precision: 0 }
                }
            }
        }
    });
}

function renderRecentTickets(tickets) {
    const tbody = document.getElementById('recentTicketsBody');
    if (!tickets.length) {
        tbody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center py-4 text-muted">
                    No support tickets found yet.
                    <a href="/create-ticket.html" class="ms-1 fw-semibold">Create your first ticket</a>.
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = tickets.map(ticket => `
        <tr>
            <td><a class="ticket-id-link" href="/ticket-details.html?id=${ticket.id}">${escapeHtml(ticket.ticketId)}</a></td>
            <td>
                <div class="fw-semibold">${escapeHtml(ticket.customerName)}</div>
                <small class="text-muted">${escapeHtml(ticket.customerEmail)}</small>
            </td>
            <td>${escapeHtml(ticket.subject)}</td>
            <td>${getCategoryBadge(ticket.category)}</td>
            <td>${escapeHtml(ticket.department)}</td>
            <td>${getPriorityBadge(ticket.priority)}</td>
            <td>${getStatusBadge(ticket.status)}</td>
            <td>${formatDateTime(ticket.createdAt)}</td>
            <td>
                <a href="/ticket-details.html?id=${ticket.id}" class="btn btn-sm btn-outline-primary">
                    View
                </a>
            </td>
        </tr>
    `).join('');
}

document.addEventListener('DOMContentLoaded', () => {
    loadDashboard();
    document.getElementById('refreshDashboardBtn').addEventListener('click', loadDashboard);
});
