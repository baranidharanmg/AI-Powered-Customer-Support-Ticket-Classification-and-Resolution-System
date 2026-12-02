let pendingDeleteId = null;
let deleteModal = null;

async function fetchAndRenderTickets() {
    const keyword = document.getElementById('searchInput').value.trim();
    const category = document.getElementById('filterCategory').value;
    const priority = document.getElementById('filterPriority').value;
    const status = document.getElementById('filterStatus').value;

    try {
        const hasFilters = keyword || category || priority || status;
        const tickets = hasFilters
            ? await TicketApi.search({ keyword, category, priority, status })
            : await TicketApi.getAll();

        renderTicketsTable(tickets);
    } catch (error) {
        showToast(error.message || 'Failed to load tickets', 'error');
    }
}

function renderTicketsTable(tickets) {
    const tbody = document.getElementById('ticketsTableBody');
    const countLabel = document.getElementById('ticketCountLabel');
    countLabel.textContent = `${tickets.length} ticket${tickets.length === 1 ? '' : 's'} found`;

    if (!tickets.length) {
        tbody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center py-4 text-muted">
                    No matching tickets found.
                    <a href="/create-ticket.html" class="ms-1 fw-semibold">Create a new ticket</a>.
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = tickets.map(ticket => `
        <tr>
            <td>
                <a class="ticket-id-link" href="/ticket-details.html?id=${ticket.id}">
                    ${escapeHtml(ticket.ticketId)}
                </a>
            </td>
            <td>
                <div class="fw-semibold">${escapeHtml(ticket.customerName)}</div>
                <small class="text-muted">${escapeHtml(ticket.customerEmail)}</small>
            </td>
            <td>${escapeHtml(ticket.subject)}</td>
            <td>${getCategoryBadge(ticket.category)}</td>
            <td>${escapeHtml(ticket.department)}</td>
            <td>${getPriorityBadge(ticket.priority)}</td>
            <td>
                <select class="form-select form-select-sm status-select" data-id="${ticket.id}" style="min-width: 130px;">
                    <option value="Open" ${ticket.status === 'Open' ? 'selected' : ''}>Open</option>
                    <option value="In Progress" ${ticket.status === 'In Progress' ? 'selected' : ''}>In Progress</option>
                    <option value="Resolved" ${ticket.status === 'Resolved' ? 'selected' : ''}>Resolved</option>
                </select>
            </td>
            <td>${formatDateTime(ticket.createdAt)}</td>
            <td>
                <div class="d-flex gap-1">
                    <a href="/ticket-details.html?id=${ticket.id}" class="btn btn-sm btn-outline-primary" title="View Details">
                        <i class="bi bi-eye"></i>
                    </a>
                    <button type="button" class="btn btn-sm btn-outline-danger delete-btn"
                            data-id="${ticket.id}" data-code="${escapeHtml(ticket.ticketId)}" title="Delete">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');

    tbody.querySelectorAll('.status-select').forEach(select => {
        select.addEventListener('change', async (e) => {
            const id = e.target.getAttribute('data-id');
            const newStatus = e.target.value;
            try {
                await TicketApi.updateStatus(id, newStatus);
                showToast(`Ticket status updated to "${newStatus}"`);
            } catch (error) {
                showToast(error.message || 'Failed to update status', 'error');
                fetchAndRenderTickets();
            }
        });
    });

    tbody.querySelectorAll('.delete-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            pendingDeleteId = btn.getAttribute('data-id');
            document.getElementById('deleteTicketCode').textContent = btn.getAttribute('data-code');
            deleteModal.show();
        });
    });
}

document.addEventListener('DOMContentLoaded', () => {
    deleteModal = new bootstrap.Modal(document.getElementById('deleteConfirmModal'));

    fetchAndRenderTickets();

    document.getElementById('applyFiltersBtn').addEventListener('click', fetchAndRenderTickets);
    document.getElementById('filterCategory').addEventListener('change', fetchAndRenderTickets);
    document.getElementById('filterPriority').addEventListener('change', fetchAndRenderTickets);
    document.getElementById('filterStatus').addEventListener('change', fetchAndRenderTickets);

    document.getElementById('searchInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            fetchAndRenderTickets();
        }
    });

    document.getElementById('resetFiltersBtn').addEventListener('click', () => {
        document.getElementById('searchInput').value = '';
        document.getElementById('filterCategory').value = '';
        document.getElementById('filterPriority').value = '';
        document.getElementById('filterStatus').value = '';
        fetchAndRenderTickets();
    });

    document.getElementById('confirmDeleteBtn').addEventListener('click', async () => {
        if (!pendingDeleteId) return;
        try {
            await TicketApi.remove(pendingDeleteId);
            deleteModal.hide();
            showToast('Ticket deleted successfully');
            pendingDeleteId = null;
            fetchAndRenderTickets();
        } catch (error) {
            showToast(error.message || 'Failed to delete ticket', 'error');
        }
    });
});
