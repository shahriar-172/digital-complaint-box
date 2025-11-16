// Dashboard functionality
document.addEventListener('DOMContentLoaded', async () => {
    const user = getUser();

    // Display username
    if (user) {
        document.getElementById('username-display').textContent = user.fullName;
    }

    // Fetch complaints
    await loadComplaints();
});

async function loadComplaints() {
    const container = document.getElementById('complaints-container');

    try {
        const data = await apiRequest('/complaints/my-complaints');
        const complaints = data.data;

        // Update statistics
        updateStats(complaints);

        // Display complaints
        if (complaints.length === 0) {
            container.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-file-alt fa-3x text-muted mb-3"></i>
                    <h5>No complaints yet</h5>
                    <p class="text-muted mb-3">Create your first complaint to get started</p>
                    <a href="create-complaint.html" class="btn btn-gradient">
                        <i class="fas fa-plus-circle me-2"></i>Create Complaint
                    </a>
                </div>
            `;
        } else {
            container.innerHTML = complaints.map(complaint => createComplaintCard(complaint)).join('');
        }
    } catch (error) {
        container.innerHTML = `
            <div class="alert alert-danger">
                <i class="fas fa-exclamation-circle me-2"></i>
                Failed to load complaints: ${error.message}
            </div>
        `;
    }
}

function updateStats(complaints) {
    document.getElementById('total-count').textContent = complaints.length;
    document.getElementById('pending-count').textContent =
        complaints.filter(c => c.status === 'PENDING').length;
    document.getElementById('progress-count').textContent =
        complaints.filter(c => c.status === 'IN_PROGRESS').length;
    document.getElementById('resolved-count').textContent =
        complaints.filter(c => c.status === 'RESOLVED').length;
}

function createComplaintCard(complaint) {
    const adminResponseHTML = complaint.adminResponse ? `
        <div class="admin-response">
            <strong>Admin Response:</strong>
            <p>${complaint.adminResponse}</p>
        </div>
    ` : '';

    return `
        <div class="complaint-card fade-in">
            <div class="complaint-header">
                <h5 class="complaint-title">${complaint.title}</h5>
                <div>
                    ${getStatusBadge(complaint.status)}
                    ${getPriorityBadge(complaint.priority)}
                </div>
            </div>
            <p class="complaint-description">${complaint.description}</p>
            <div class="complaint-meta">
                <span class="complaint-category">
                    <i class="fas fa-tag me-1"></i>
                    ${formatCategory(complaint.category)}
                </span>
                <span class="complaint-date">
                    <i class="far fa-calendar me-1"></i>
                    ${formatDate(complaint.createdAt)}
                </span>
            </div>
            ${adminResponseHTML}
        </div>
    `;
}