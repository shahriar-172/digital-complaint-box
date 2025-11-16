// Admin Dashboard functionality
let currentComplaintId = null;
let manageModal = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = getUser();

    // Display admin name
    if (user) {
        document.getElementById('admin-name').textContent = user.fullName;
    }

    // Check if user is admin
    if (!isAdmin()) {
        window.location.href = 'dashboard.html';
        return;
    }

    // Initialize modal
    manageModal = new bootstrap.Modal(document.getElementById('manageModal'));

    // Load dashboard data
    await loadDashboard();
});

async function loadDashboard() {
    try {
        // Fetch dashboard stats
        const statsData = await apiRequest('/admin/dashboard');
        updateDashboardStats(statsData.data);

        // Fetch all complaints
        const complaintsData = await apiRequest('/admin/complaints');
        displayComplaints(complaintsData.data);
    } catch (error) {
        console.error('Error loading dashboard:', error);
        showAlert('alert-container', error.message, 'danger');
    }
}

function updateDashboardStats(stats) {
    document.getElementById('total-complaints').textContent = stats.totalComplaints || 0;
    document.getElementById('pending-complaints').textContent = stats.pendingComplaints || 0;
    document.getElementById('progress-complaints').textContent = stats.inProgressComplaints || 0;
    document.getElementById('resolved-complaints').textContent = stats.resolvedComplaints || 0;
}

function displayComplaints(complaints) {
    const tbody = document.getElementById('complaints-tbody');

    if (complaints.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center py-4">
                    <i class="fas fa-inbox fa-2x text-muted mb-2"></i>
                    <p class="text-muted mb-0">No complaints found</p>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = complaints.map(complaint => `
        <tr>
            <td>#${complaint.id}</td>
            <td>${complaint.title}</td>
            <td>${complaint.user.fullName}</td>
            <td>${formatCategory(complaint.category)}</td>
            <td>${getStatusBadge(complaint.status)}</td>
            <td>
                <select class="form-select form-select-sm" 
                        onchange="updatePriority(${complaint.id}, this.value)">
                    <option value="LOW" ${complaint.priority === 'LOW' ? 'selected' : ''}>Low</option>
                    <option value="MEDIUM" ${complaint.priority === 'MEDIUM' ? 'selected' : ''}>Medium</option>
                    <option value="HIGH" ${complaint.priority === 'HIGH' ? 'selected' : ''}>High</option>
                    <option value="URGENT" ${complaint.priority === 'URGENT' ? 'selected' : ''}>Urgent</option>
                </select>
            </td>
            <td>${formatDate(complaint.createdAt)}</td>
            <td>
                <button class="btn btn-sm btn-primary" onclick="openManageModal(${complaint.id})">
                    <i class="fas fa-cog"></i> Manage
                </button>
            </td>
        </tr>
    `).join('');
}

async function openManageModal(complaintId) {
    currentComplaintId = complaintId;

    try {
        const data = await apiRequest(`/complaints/${complaintId}`);
        const complaint = data.data;

        document.getElementById('complaint-details').innerHTML = `
            <p><strong>Title:</strong> ${complaint.title}</p>
            <p><strong>Description:</strong> ${complaint.description}</p>
            <p><strong>User:</strong> ${complaint.user.fullName}</p>
            <p><strong>Category:</strong> ${formatCategory(complaint.category)}</p>
            <p><strong>Location:</strong> ${complaint.location || 'N/A'}</p>
            <p><strong>Status:</strong> ${getStatusBadge(complaint.status)}</p>
        `;

        document.getElementById('admin-response').value = complaint.adminResponse || '';

        manageModal.show();
    } catch (error) {
        alert('Error loading complaint details: ' + error.message);
    }
}

async function updateStatus(status) {
    const adminResponse = document.getElementById('admin-response').value;

    try {
        await apiRequest(
            `/admin/complaints/${currentComplaintId}/status?status=${status}&adminResponse=${encodeURIComponent(adminResponse)}`,
            { method: 'PUT' }
        );

        manageModal.hide();
        await loadDashboard();

        // Show success message
        const alertDiv = document.createElement('div');
        alertDiv.className = 'alert alert-success alert-dismissible fade show position-fixed top-0 start-50 translate-middle-x mt-3';
        alertDiv.style.zIndex = '9999';
        alertDiv.innerHTML = `
            <i class="fas fa-check-circle me-2"></i>
            Complaint status updated successfully!
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        document.body.appendChild(alertDiv);

        setTimeout(() => alertDiv.remove(), 3000);
    } catch (error) {
        alert('Error updating status: ' + error.message);
    }
}

async function updatePriority(complaintId, priority) {
    try {
        await apiRequest(
            `/admin/complaints/${complaintId}/priority?priority=${priority}`,
            { method: 'PUT' }
        );

        // Show success message
        const alertDiv = document.createElement('div');
        alertDiv.className = 'alert alert-success alert-dismissible fade show position-fixed top-0 start-50 translate-middle-x mt-3';
        alertDiv.style.zIndex = '9999';
        alertDiv.innerHTML = `
            <i class="fas fa-check-circle me-2"></i>
            Priority updated successfully!
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        document.body.appendChild(alertDiv);

        setTimeout(() => alertDiv.remove(), 3000);
    } catch (error) {
        alert('Error updating priority: ' + error.message);
    }
}