// Image preview
document.getElementById('image')?.addEventListener('change', (e) => {
    const file = e.target.files[0];
    const preview = document.getElementById('image-preview');

    if (file) {
        const reader = new FileReader();
        reader.onload = (e) => {
            preview.innerHTML = `
                <img src="${e.target.result}" class="img-fluid rounded shadow" 
                     style="max-height: 300px; object-fit: cover;">
            `;
        };
        reader.readAsDataURL(file);
    } else {
        preview.innerHTML = '';
    }
});

// Form submission
document.getElementById('complaint-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();

    const btn = document.getElementById('submit-btn');
    const alertContainer = document.getElementById('alert-container');

    // Show loading state
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Submitting...';
    btn.disabled = true;
    alertContainer.innerHTML = '';

    // Create FormData
    const formData = new FormData();
    formData.append('title', document.getElementById('title').value);
    formData.append('description', document.getElementById('description').value);
    formData.append('category', document.getElementById('category').value);
    formData.append('priority', document.getElementById('priority').value);
    formData.append('location', document.getElementById('location').value);
    formData.append('area', document.getElementById('area').value);
    formData.append('ward', document.getElementById('ward').value);

    const imageFile = document.getElementById('image').files[0];
    if (imageFile) {
        formData.append('image', imageFile);
    }

    try {
        const token = getToken();
        const response = await fetch(`${API_URL}/complaints`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            },
            body: formData
        });

        const data = await response.json();

        if (data.success) {
            showAlert(alertContainer, 'Complaint submitted successfully! Redirecting...', 'success');

            setTimeout(() => {
                window.location.href = 'dashboard.html';
            }, 2000);
        } else {
            throw new Error(data.message || 'Failed to submit complaint');
        }
    } catch (error) {
        showAlert(alertContainer, error.message, 'danger');

        btn.innerHTML = '<i class="fas fa-paper-plane me-2"></i>Submit Complaint';
        btn.disabled = false;
    }
});