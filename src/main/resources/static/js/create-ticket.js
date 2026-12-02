document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('createTicketForm');
    const submitBtn = document.getElementById('submitTicketBtn');
    const resetBtn = document.getElementById('resetFormBtn');
    const resultCard = document.getElementById('createdTicketCard');

    const fields = ['customerName', 'customerEmail', 'subject', 'description'];

    function clearFieldErrors() {
        fields.forEach(field => {
            const input = document.getElementById(field);
            input.classList.remove('is-invalid');
        });
    }

    function applyServerFieldErrors(fieldErrors) {
        if (!fieldErrors) return;
        Object.entries(fieldErrors).forEach(([field, message]) => {
            const input = document.getElementById(field);
            const errorEl = document.getElementById(`${field}Error`);
            if (input && errorEl) {
                input.classList.add('is-invalid');
                errorEl.textContent = message;
            }
        });
    }

    function validateClientSide() {
        clearFieldErrors();
        let valid = true;

        const name = document.getElementById('customerName').value.trim();
        const email = document.getElementById('customerEmail').value.trim();
        const subject = document.getElementById('subject').value.trim();
        const description = document.getElementById('description').value.trim();

        if (name.length < 2) {
            document.getElementById('customerName').classList.add('is-invalid');
            valid = false;
        }
        if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            document.getElementById('customerEmail').classList.add('is-invalid');
            valid = false;
        }
        if (subject.length < 3) {
            document.getElementById('subject').classList.add('is-invalid');
            valid = false;
        }
        if (description.length < 5) {
            document.getElementById('description').classList.add('is-invalid');
            valid = false;
        }

        return valid;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (!validateClientSide()) {
            showToast('Please correct the highlighted fields', 'error');
            return;
        }

        const payload = {
            customerName: document.getElementById('customerName').value.trim(),
            customerEmail: document.getElementById('customerEmail').value.trim(),
            subject: document.getElementById('subject').value.trim(),
            description: document.getElementById('description').value.trim()
        };

        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Submitting...';

        try {
            const created = await TicketApi.create(payload);
            showToast(`Ticket ${created.ticketId} created and assigned to ${created.department}!`);

            document.getElementById('resTicketId').textContent = created.ticketId;
            document.getElementById('resCategory').innerHTML = getCategoryBadge(created.category);
            document.getElementById('resDepartment').textContent = created.department;
            document.getElementById('resPriority').innerHTML = getPriorityBadge(created.priority);
            document.getElementById('resStatus').innerHTML = getStatusBadge(created.status);
            document.getElementById('resCreatedAt').textContent = formatDateTime(created.createdAt);
            document.getElementById('viewCreatedTicketLink').href = `/ticket-details.html?id=${created.id}`;
            resultCard.classList.remove('d-none');

            form.reset();
            clearFieldErrors();
        } catch (error) {
            applyServerFieldErrors(error.fieldErrors);
            showToast(error.message || 'Failed to submit ticket', 'error');
        } finally {
            submitBtn.disabled = false;
            submitBtn.innerHTML = '<i class="bi bi-send me-1"></i> Submit Ticket';
        }
    });

    resetBtn.addEventListener('click', () => {
        clearFieldErrors();
    });
});
