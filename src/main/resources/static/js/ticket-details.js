let currentTicketId = null;

function renderTicket(ticket) {
    document.getElementById('detailTicketId').textContent = ticket.ticketId;
    document.getElementById('detailSubject').textContent = ticket.subject;
    document.getElementById('detailDescription').textContent = ticket.description;
    document.getElementById('detailCustomerName').textContent = ticket.customerName;
    document.getElementById('detailCustomerEmail').textContent = ticket.customerEmail;
    document.getElementById('detailDepartment').textContent = ticket.department;
    document.getElementById('detailCreatedAt').textContent = formatDateTime(ticket.createdAt);

    document.getElementById('detailPriorityBadge').innerHTML = getPriorityBadge(ticket.priority);
    document.getElementById('detailStatusBadge').innerHTML = getStatusBadge(ticket.status);
    document.getElementById('detailCategoryBadge').innerHTML = getCategoryBadge(ticket.category);
    document.getElementById('statusSelect').value = ticket.status;
}

async function loadTicketDetails() {
    const params = new URLSearchParams(window.location.search);
    const id = params.get('id');

    const loadingState = document.getElementById('loadingState');
    const errorState = document.getElementById('errorState');
    const detailsContent = document.getElementById('detailsContent');

    if (!id) {
        loadingState.classList.add('d-none');
        errorState.classList.remove('d-none');
        document.getElementById('errorMessage').textContent = 'No ticket ID was specified in the URL.';
        return;
    }

    currentTicketId = id;

    try {
        const ticket = await TicketApi.getById(id);
        renderTicket(ticket);
        loadingState.classList.add('d-none');
        detailsContent.classList.remove('d-none');
    } catch (error) {
        loadingState.classList.add('d-none');
        errorState.classList.remove('d-none');
        document.getElementById('errorMessage').textContent = error.message || 'Ticket not found.';
    }
}

document.addEventListener('DOMContentLoaded', () => {
    loadTicketDetails();

    document.getElementById('updateStatusForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!currentTicketId) return;

        const newStatus = document.getElementById('statusSelect').value;
        const btn = document.getElementById('updateStatusBtn');
        btn.disabled = true;

        try {
            const updated = await TicketApi.updateStatus(currentTicketId, newStatus);
            renderTicket(updated);
            showToast(`Status updated to "${updated.status}"`);
        } catch (error) {
            showToast(error.message || 'Failed to update status', 'error');
        } finally {
            btn.disabled = false;
        }
    });

    document.getElementById('deleteTicketBtn').addEventListener('click', async () => {
        if (!currentTicketId) return;
        if (!window.confirm('Are you sure you want to delete this ticket permanently?')) {
            return;
        }
        try {
            await TicketApi.remove(currentTicketId);
            showToast('Ticket deleted successfully');
            setTimeout(() => {
                window.location.href = '/tickets.html';
            }, 600);
        } catch (error) {
            showToast(error.message || 'Failed to delete ticket', 'error');
        }
    });
});
