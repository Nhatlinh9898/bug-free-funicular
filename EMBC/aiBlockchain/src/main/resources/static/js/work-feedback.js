// Work Feedback Management
class WorkFeedbackManager {
    constructor() {
        this.initializeEventListeners();
        this.loadFeedbacks();
    }

    initializeEventListeners() {
        // New Feedback Button
        document.getElementById('newFeedbackBtn')?.addEventListener('click', () => this.showFeedbackModal());
        
        // Save Feedback Form
        document.getElementById('feedbackForm')?.addEventListener('submit', (e) => {
            e.preventDefault();
            this.saveFeedback();
        });

        // File Upload
        const fileInput = document.getElementById('feedbackAttachments');
        if (fileInput) {
            fileInput.addEventListener('change', (e) => this.handleFileSelect(e));
        }

        // Rating Stars
        const ratingContainer = document.querySelector('.rating-stars');
        if (ratingContainer) {
            ratingContainer.addEventListener('click', (e) => {
                if (e.target.classList.contains('star')) {
                    const value = parseInt(e.target.getAttribute('data-value'));
                    this.setRating(value);
                }
            });
        }
    }

    async loadFeedbacks(page = 0, size = 10, filter = {}) {
        try {
            const queryParams = new URLSearchParams({
                page,
                size,
                ...filter
            }).toString();

            const response = await fetch(`/api/work/feedback?${queryParams}`, {
                headers: {
                    'Accept': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to load feedback');
            }
            
            const data = await response.json();
            this.renderFeedbacks(data.content);
            this.renderPagination(data);
        } catch (error) {
            console.error('Error loading feedback:', error);
            this.showAlert('Error loading feedback. Please try again.', 'danger');
        }
    }

    renderFeedbacks(feedbacks) {
        const container = document.getElementById('feedbacksContainer');
        if (!container) return;

        container.innerHTML = feedbacks.map(feedback => `
            <div class="card mb-4">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h5 class="mb-0">${this.escapeHtml(feedback.title)}</h5>
                    <div>
                        <span class="badge bg-${this.getStatusBadgeClass(feedback.status)} me-2">
                            ${feedback.status}
                        </span>
                        ${feedback.rating ? this.renderStars(feedback.rating, true) : ''}
                    </div>
                </div>
                <div class="card-body">
                    <p class="card-text">${this.escapeHtml(feedback.content)}</p>
                    
                    ${feedback.attachments && feedback.attachments.length > 0 ? `
                        <div class="mb-3">
                            <h6>Attachments:</h6>
                            <div class="d-flex flex-wrap gap-2">
                                ${feedback.attachments.map(attachment => `
                                    <a href="/api/work/feedback/${feedback.id}/attachments/${attachment.id}" 
                                       class="btn btn-sm btn-outline-secondary" target="_blank">
                                        <i class="bi bi-paperclip"></i> ${this.escapeHtml(attachment.fileName)}
                                    </a>
                                `).join('')}
                            </div>
                        </div>
                    ` : ''}
                    
                    <div class="d-flex justify-content-between align-items-center">
                        <small class="text-muted">
                            ${feedback.isAnonymous ? 'Anonymous' : this.escapeHtml(feedback.creatorName || 'Unknown')} • 
                            ${new Date(feedback.createdAt).toLocaleDateString()}
                        </small>
                        <button class="btn btn-sm btn-outline-primary" 
                                onclick="workFeedbackManager.viewFeedback(${feedback.id})">
                            View Details
                        </button>
                    </div>
                </div>
            </div>
        `).join('');
    }

    renderPagination(data) {
        const pagination = document.getElementById('pagination');
        if (!pagination) return;

        const { totalPages, number } = data;
        let paginationHtml = '<ul class="pagination">';
        
        // Previous button
        paginationHtml += `
            <li class="page-item ${number === 0 ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="workFeedbackManager.loadFeedbacks(${number - 1})">Previous</a>
            </li>`;
        
        // Page numbers
        for (let i = 0; i < totalPages; i++) {
            paginationHtml += `
                <li class="page-item ${i === number ? 'active' : ''}">
                    <a class="page-link" href="#" onclick="workFeedbackManager.loadFeedbacks(${i})">${i + 1}</a>
                </li>`;
        }
        
        // Next button
        paginationHtml += `
            <li class="page-item ${number >= totalPages - 1 ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="workFeedbackManager.loadFeedbacks(${number + 1})">Next</a>
            </li>`;
        
        paginationHtml += '</ul>';
        pagination.innerHTML = paginationHtml;
    }

    showFeedbackModal(feedback = null) {
        const modal = new bootstrap.Modal(document.getElementById('feedbackModal'));
        const form = document.getElementById('feedbackForm');
        
        if (feedback) {
            // Edit mode
            form.dataset.id = feedback.id;
            document.getElementById('feedbackTitle').value = feedback.title || '';
            document.getElementById('feedbackType').value = feedback.type || '';
            document.getElementById('feedbackContent').value = feedback.content || '';
            document.getElementById('feedbackStatus').value = feedback.status || 'OPEN';
            this.setRating(feedback.rating || 0);
            
            // Set recipients (assuming multi-select with Select2)
            if (feedback.recipients && feedback.recipients.length > 0) {
                const select = $('#feedbackRecipients');
                select.val(feedback.recipients.map(r => r.id));
                select.trigger('change');
            }
            
            // Show delete button for existing feedback
            document.getElementById('deleteFeedbackBtn').style.display = 'inline-block';
        } else {
            // New feedback
            form.reset();
            form.removeAttribute('data-id');
            document.getElementById('feedbackStatus').value = 'OPEN';
            this.setRating(0);
            document.getElementById('deleteFeedbackBtn').style.display = 'none';
            
            // Clear recipients
            $('#feedbackRecipients').val(null).trigger('change');
        }
        
        modal.show();
    }

    async saveFeedback() {
        const form = document.getElementById('feedbackForm');
        const formData = new FormData(form);
        const feedbackId = form.dataset.id;
        
        try {
            const url = feedbackId 
                ? `/api/work/feedback/${feedbackId}` 
                : '/api/work/feedback';
            
            const method = feedbackId ? 'PUT' : 'POST';
            
            // Get selected recipients
            const recipients = Array.from(document.getElementById('feedbackRecipients').selectedOptions)
                .map(option => option.value);
            
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    title: formData.get('title'),
                    content: formData.get('content'),
                    type: formData.get('type'),
                    status: formData.get('status'),
                    rating: parseInt(formData.get('rating') || '0'),
                    isAnonymous: formData.get('isAnonymous') === 'on',
                    recipientIds: recipients
                }),
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to save feedback');
            }
            
            // Handle file uploads if any
            const files = document.getElementById('feedbackAttachments').files;
            if (files.length > 0) {
                await this.uploadFiles(feedbackId || (await response.json()).id, files);
            }
            
            this.showAlert('Feedback saved successfully!', 'success');
            bootstrap.Modal.getInstance(document.getElementById('feedbackModal')).hide();
            this.loadFeedbacks();
        } catch (error) {
            console.error('Error saving feedback:', error);
            this.showAlert('Error saving feedback. Please try again.', 'danger');
        }
    }

    async uploadFiles(feedbackId, files) {
        const formData = new FormData();
        
        for (let i = 0; i < files.length; i++) {
            formData.append('file', files[i]);
        }
        
        try {
            const response = await fetch(`/api/work/feedback/${feedbackId}/attachments`, {
                method: 'POST',
                body: formData,
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('File upload failed');
            }
        } catch (error) {
            console.error('Error uploading files:', error);
            throw error;
        }
    }

    async viewFeedback(id) {
        try {
            const response = await fetch(`/api/work/feedback/${id}`, {
                headers: {
                    'Accept': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to load feedback');
            }
            
            const feedback = await response.json();
            this.showFeedbackDetailModal(feedback);
        } catch (error) {
            console.error('Error viewing feedback:', error);
            this.showAlert('Error loading feedback details.', 'danger');
        }
    }

    showFeedbackDetailModal(feedback) {
        const modal = new bootstrap.Modal(document.getElementById('feedbackDetailModal'));
        
        // Populate feedback details
        document.getElementById('feedbackDetailTitle').textContent = feedback.title;
        document.getElementById('feedbackDetailType').textContent = feedback.type;
        document.getElementById('feedbackDetailStatus').innerHTML = 
            `<span class="badge bg-${this.getStatusBadgeClass(feedback.status)}">${feedback.status}</span>`;
        document.getElementById('feedbackDetailContent').innerHTML = this.escapeHtml(feedback.content || 'No content');
        document.getElementById('feedbackDetailRating').innerHTML = this.renderStars(feedback.rating || 0, true);
        document.getElementById('feedbackDetailCreatedAt').textContent = 
            new Date(feedback.createdAt).toLocaleString();
        
        // Show creator info if not anonymous
        const creatorInfo = document.getElementById('feedbackDetailCreator');
        if (feedback.isAnonymous) {
            creatorInfo.textContent = 'Anonymous';
        } else {
            creatorInfo.textContent = feedback.creatorName || 'Unknown';
        }
        
        // Populate recipients
        const recipientsList = document.getElementById('feedbackRecipientsList');
        if (feedback.recipients && feedback.recipients.length > 0) {
            recipientsList.innerHTML = feedback.recipients
                .map(r => `<span class="badge bg-secondary me-1">${r.name}</span>`)
                .join('');
        } else {
            recipientsList.innerHTML = '<p>No specific recipients (public feedback)</p>';
        }
        
        // Populate attachments
        const attachmentsList = document.getElementById('feedbackAttachmentsList');
        if (feedback.attachments && feedback.attachments.length > 0) {
            attachmentsList.innerHTML = feedback.attachments.map(attachment => `
                <div class="attachment-item">
                    <i class="bi bi-paperclip"></i>
                    <a href="/api/work/feedback/${feedback.id}/attachments/${attachment.id}" 
                       target="_blank" class="ms-2">
                        ${this.escapeHtml(attachment.fileName)}
                    </a>
                    <span class="text-muted ms-2">(${this.formatFileSize(attachment.fileSize)})</span>
                </div>
            `).join('');
        } else {
            attachmentsList.innerHTML = '<p>No attachments</p>';
        }
        
        // Populate responses
        const responsesList = document.getElementById('feedbackResponsesList');
        if (feedback.responses && feedback.responses.length > 0) {
            responsesList.innerHTML = feedback.responses.map(response => `
                <div class="card mb-3">
                    <div class="card-body">
                        <div class="d-flex justify-content-between mb-2">
                            <div>
                                <strong>${this.escapeHtml(response.userFullName || 'Anonymous')}</strong>
                                ${response.isHelpful ? 
                                    '<span class="badge bg-success ms-2">Helpful</span>' : ''}
                            </div>
                            <small class="text-muted">
                                ${new Date(response.createdAt).toLocaleString()}
                            </small>
                        </div>
                        <p class="card-text">${this.escapeHtml(response.content)}</p>
                        <button class="btn btn-sm btn-outline-success" 
                                onclick="workFeedbackManager.markResponseHelpful(${feedback.id}, ${response.id}, true)">
                            <i class="bi bi-hand-thumbs-up"></i> Helpful
                        </button>
                        <button class="btn btn-sm btn-outline-danger ms-2" 
                                onclick="workFeedbackManager.markResponseHelpful(${feedback.id}, ${response.id}, false)">
                            <i class="bi bi-hand-thumbs-down"></i> Not Helpful
                        </button>
                    </div>
                </div>
            `).join('');
        } else {
            responsesList.innerHTML = '<p>No responses yet</p>';
        }
        
        // Set up response form
        const responseForm = document.getElementById('responseForm');
        responseForm.onsubmit = (e) => {
            e.preventDefault();
            this.addResponse(feedback.id);
        };
        
        modal.show();
    }

    async addResponse(feedbackId) {
        const responseInput = document.getElementById('responseContent');
        const content = responseInput.value.trim();
        
        if (!content) return;
        
        try {
            const response = await fetch(`/api/work/feedback/${feedbackId}/responses`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                body: JSON.stringify({ content }),
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to add response');
            }
            
            // Refresh feedback details
            this.viewFeedback(feedbackId);
            responseInput.value = '';
        } catch (error) {
            console.error('Error adding response:', error);
            this.showAlert('Error adding response. Please try again.', 'danger');
        }
    }

    async markResponseHelpful(feedbackId, responseId, helpful) {
        try {
            const response = await fetch(
                `/api/work/feedback/${feedbackId}/responses/${responseId}/helpful?helpful=${helpful}`, 
                {
                    method: 'PUT',
                    credentials: 'same-origin'
                }
            );
            
            if (!response.ok) {
                throw new Error('Failed to update response');
            }
            
            // Refresh feedback details
            this.viewFeedback(feedbackId);
        } catch (error) {
            console.error('Error updating response:', error);
            this.showAlert('Error updating response. Please try again.', 'danger');
        }
    }

    async deleteFeedback(id) {
        if (!confirm('Are you sure you want to delete this feedback?')) {
            return;
        }
        
        try {
            const response = await fetch(`/api/work/feedback/${id}`, {
                method: 'DELETE',
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to delete feedback');
            }
            
            this.showAlert('Feedback deleted successfully!', 'success');
            bootstrap.Modal.getInstance(document.getElementById('feedbackModal')).hide();
            this.loadFeedbacks();
        } catch (error) {
            console.error('Error deleting feedback:', error);
            this.showAlert('Error deleting feedback. Please try again.', 'danger');
        }
    }

    handleFileSelect(event) {
        const files = event.target.files;
        const fileList = document.getElementById('feedbackFileList');
        
        fileList.innerHTML = '';
        
        for (let i = 0; i < files.length; i++) {
            const file = files[i];
            const fileItem = document.createElement('div');
            fileItem.className = 'file-item';
            fileItem.innerHTML = `
                <i class="bi bi-file-earmark"></i>
                <span>${this.escapeHtml(file.name)}</span>
                <span class="text-muted">(${this.formatFileSize(file.size)})</span>
                <button type="button" class="btn-close" aria-label="Remove" 
                        onclick="this.parentElement.remove()"></button>
            `;
            fileList.appendChild(fileItem);
        }
    }

    setRating(rating) {
        const stars = document.querySelectorAll('.star');
        const ratingInput = document.getElementById('ratingInput');
        
        stars.forEach((star, index) => {
            if (index < rating) {
                star.classList.add('text-warning');
                star.classList.remove('text-muted');
            } else {
                star.classList.remove('text-warning');
                star.classList.add('text-muted');
            }
        });
        
        if (ratingInput) {
            ratingInput.value = rating;
        }
    }

    renderStars(rating, showEmpty = false) {
        let stars = '';
        
        for (let i = 1; i <= 5; i++) {
            if (i <= rating) {
                stars += '<i class="bi bi-star-fill text-warning"></i>';
            } else if (i - 0.5 <= rating) {
                stars += '<i class="bi bi-star-half text-warning"></i>';
            } else if (showEmpty) {
                stars += '<i class="bi bi-star text-muted"></i>';
            }
        }
        
        return stars;
    }

    // Helper methods
    escapeHtml(unsafe) {
        if (!unsafe) return '';
        return unsafe
            .toString()
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    formatFileSize(bytes) {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }

    getStatusBadgeClass(status) {
        const statusClasses = {
            'OPEN': 'primary',
            'IN_PROGRESS': 'info',
            'RESOLVED': 'success',
            'CLOSED': 'secondary',
            'REJECTED': 'danger'
        };
        return statusClasses[status] || 'secondary';
    }

    showAlert(message, type) {
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
        alertDiv.role = 'alert';
        alertDiv.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        `;
        
        const container = document.getElementById('alertsContainer') || document.body;
        container.prepend(alertDiv);
        
        // Auto-dismiss after 5 seconds
        setTimeout(() => {
            const bsAlert = new bootstrap.Alert(alertDiv);
            bsAlert.close();
        }, 5000);
    }
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.workFeedbackManager = new WorkFeedbackManager();
    
    // Initialize Select2 for recipients
    if ($('#feedbackRecipients').length) {
        $('#feedbackRecipients').select2({
            placeholder: 'Select recipients',
            allowClear: true,
            width: '100%'
        });
    }
});
