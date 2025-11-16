// API Configuration
const API_URL = 'http://localhost:8080/api';

// Helper function to get token
function getToken() {
    return localStorage.getItem('token');
}

// Helper function to get user
function getUser() {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
}

// Helper function to check if user is logged in
function isLoggedIn() {
    return getToken() !== null;
}

// Helper function to check if user is admin
function isAdmin() {
    const user = getUser();
    return user && user.role === 'ADMIN';
}

// Logout function
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = 'index.html';
}

// Check authentication on page load
function checkAuth() {
    const publicPages = ['index.html', 'register.html', ''];
    const currentPage = window.location.pathname.split('/').pop();

    if (!isLoggedIn() && !publicPages.includes(currentPage)) {
        window.location.href = 'index.html';
    }

    if (isLoggedIn() && publicPages.includes(currentPage)) {
        if (isAdmin()) {
            window.location.href = 'admin-dashboard.html';
        } else {
            window.location.href = 'dashboard.html';
        }
    }
}

// API request helper
async function apiRequest(endpoint, options = {}) {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const config = {
        ...options,
        headers
    };

    try {
        const response = await fetch(`${API_URL}${endpoint}`, config);
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || 'Request failed');
        }

        return data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// Format date
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

// Format category
function formatCategory(category) {
    return category.replace(/_/g, ' ');
}

// Get status badge HTML
function getStatusBadge(status) {
    const statusMap = {
        'PENDING': 'badge-pending',
        'IN_PROGRESS': 'badge-progress',
        'RESOLVED': 'badge-resolved',
        'REJECTED': 'badge-rejected'
    };

    const label = status.replace(/_/g, ' ');
    return `<span class="badge ${statusMap[status]}">${label}</span>`;
}

// Get priority badge HTML
function getPriorityBadge(priority) {
    const priorityMap = {
        'LOW': 'badge-low',
        'MEDIUM': 'badge-medium',
        'HIGH': 'badge-high',
        'URGENT': 'badge-urgent'
    };

    return `<span class="badge ${priorityMap[priority]}">${priority}</span>`;
}

// Show alert
function showAlert(container, message, type = 'success') {
    const alertHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            <i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'} me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;

    if (typeof container === 'string') {
        document.getElementById(container).innerHTML = alertHTML;
    } else {
        container.innerHTML = alertHTML;
    }

    // Auto dismiss after 5 seconds
    setTimeout(() => {
        const alert = document.querySelector('.alert');
        if (alert) {
            alert.classList.remove('show');
            setTimeout(() => alert.remove(), 150);
        }
    }, 5000);
}

// Run auth check on page load
document.addEventListener('DOMContentLoaded', checkAuth);