const reportCharts = {};

function destroyChart(key) {
    if (reportCharts[key]) {
        reportCharts[key].destroy();
        delete reportCharts[key];
    }
}

async function loadReports() {
    try {
        const stats = await TicketApi.getStats();

        const total = stats.totalTickets || 0;
        const resolved = stats.resolvedTickets || 0;
        const unresolved = (stats.openTickets || 0) + (stats.inProgressTickets || 0);
        const rate = total > 0 ? Math.round((resolved / total) * 100) : 0;

        document.getElementById('repTotal').textContent = total;
        document.getElementById('repResolvedRatio').textContent = `${resolved} / ${unresolved}`;
        document.getElementById('repRate').textContent = `${rate}%`;

        renderCategoryBarChart(stats.categoryStats || {});
        renderPriorityDoughnutChart(stats.priorityStats || {});
        renderResolutionPieChart(resolved, unresolved);
        renderDepartmentBarChart(stats.departmentStats || {});
        renderDepartmentTable(stats.departmentStats || {}, total);
    } catch (error) {
        showToast(error.message || 'Failed to load analytics data', 'error');
    }
}

function renderCategoryBarChart(categoryStats) {
    destroyChart('category');
    const ctx = document.getElementById('repCategoryChart').getContext('2d');
    reportCharts.category = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: Object.keys(categoryStats),
            datasets: [{
                label: 'Tickets',
                data: Object.values(categoryStats),
                backgroundColor: ['#4f46e5', '#0ea5e9', '#10b981', '#f59e0b'],
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
        }
    });
}

function renderPriorityDoughnutChart(priorityStats) {
    destroyChart('priority');
    const ctx = document.getElementById('repPriorityChart').getContext('2d');
    reportCharts.priority = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: Object.keys(priorityStats),
            datasets: [{
                data: Object.values(priorityStats),
                backgroundColor: ['#dc2626', '#f97316', '#eab308', '#22c55e'],
                borderWidth: 2,
                borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } }
        }
    });
}

function renderResolutionPieChart(resolved, unresolved) {
    destroyChart('resolution');
    const ctx = document.getElementById('repResolutionChart').getContext('2d');
    reportCharts.resolution = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: ['Resolved', 'Unresolved (Open + In Progress)'],
            datasets: [{
                data: [resolved, unresolved],
                backgroundColor: ['#10b981', '#6366f1'],
                borderWidth: 2,
                borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } }
        }
    });
}

function renderDepartmentBarChart(departmentStats) {
    destroyChart('department');
    const ctx = document.getElementById('repDepartmentChart').getContext('2d');
    reportCharts.department = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: Object.keys(departmentStats),
            datasets: [{
                label: 'Assigned Tickets',
                data: Object.values(departmentStats),
                backgroundColor: '#3b82f6',
                borderRadius: 6
            }]
        },
        options: {
            indexAxis: 'y',
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { x: { beginAtZero: true, ticks: { precision: 0 } } }
        }
    });
}

function renderDepartmentTable(departmentStats, total) {
    const tbody = document.getElementById('departmentTableBody');
    const entries = Object.entries(departmentStats);
    tbody.innerHTML = entries.map(([dept, count]) => {
        const pct = total > 0 ? ((count / total) * 100).toFixed(1) : '0.0';
        return `
            <tr>
                <td class="fw-semibold">${escapeHtml(dept)}</td>
                <td>${count}</td>
                <td>
                    <div class="d-flex align-items-center gap-2">
                        <div class="progress flex-grow-1" style="height: 8px; max-width: 180px;">
                            <div class="progress-bar bg-primary" style="width: ${pct}%"></div>
                        </div>
                        <span class="small text-muted">${pct}%</span>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

document.addEventListener('DOMContentLoaded', () => {
    loadReports();
    document.getElementById('refreshReportsBtn').addEventListener('click', loadReports);
});
