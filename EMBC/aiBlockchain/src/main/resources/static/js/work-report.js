// Work Report Management
class WorkReportManager {
    constructor() {
        this.initializeEventListeners();
        this.loadReports();
    }

    initializeEventListeners() {
        // New Report Button
        document.getElementById('newReportBtn')?.addEventListener('click', () => this.showReportModal());
        
        // Save Report Form
        document.getElementById('reportForm')?.addEventListener('submit', (e) => {
            e.preventDefault();
            this.saveReport();
        });

        // File Upload
        const fileInput = document.getElementById('reportAttachments');
        if (fileInput) {
            fileInput.addEventListener('change', (e) => this.handleFileSelect(e));
        }
    }

    async loadReports(page = 0, size = 10) {
        try {
            const response = await fetch(`/api/work/reports?page=${page}&size=${size}`, {
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to load reports');
            }
            
            const data = await response.json();
            this.renderReports(data.content);
            this.renderPagination(data);
        } catch (error) {
            console.error('Error loading reports:', error);
            this.showAlert('Error loading reports. Please try again.', 'danger');
        }
    }

    renderReports(reports) {
        const tbody = document.querySelector('#reportsTable tbody');
        if (!tbody) return;

        tbody.innerHTML = reports.map(report => `
            <tr>
                <td>${report.id}</td>
                <td>${this.escapeHtml(report.title)}</td>
                <td><span class="badge bg-${this.getStatusBadgeClass(report.status)}">${report.status}</span></td>
                <td>${report.type}</td>
                <td>${new Date(report.createdAt).toLocaleDateString()}</td>
                <td>${report.assignedTo || 'Unassigned'}</td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="workReportManager.viewReport(${report.id})">
                        <i class="bi bi-eye"></i> View
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="workReportManager.editReport(${report.id})">
                        <i class="bi bi-pencil"></i> Edit
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="workReportManager.deleteReport(${report.id})">
                        <i class="bi bi-trash"></i> Delete
                    </button>
                </td>
            </tr>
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
                <a class="page-link" href="#" onclick="workReportManager.loadReports(${number - 1})">Previous</a>
            </li>`;
        
        // Page numbers
        for (let i = 0; i < totalPages; i++) {
            paginationHtml += `
                <li class="page-item ${i === number ? 'active' : ''}">
                    <a class="page-link" href="#" onclick="workReportManager.loadReports(${i})">${i + 1}</a>
                </li>`;
        }
        
        // Next button
        paginationHtml += `
            <li class="page-item ${number >= totalPages - 1 ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="workReportManager.loadReports(${number + 1})">Next</a>
            </li>`;
        
        paginationHtml += '</ul>';
        pagination.innerHTML = paginationHtml;
    }

    showReportModal(report = null) {
        const modal = new bootstrap.Modal(document.getElementById('reportModal'));
        const form = document.getElementById('reportForm');
        
        if (report) {
            // Edit mode
            form.dataset.id = report.id;
            document.getElementById('reportTitle').value = report.title || '';
            document.getElementById('reportType').value = report.type || '';
            document.getElementById('reportContent').value = report.content || '';
            document.getElementById('reportDueDate').value = report.dueDate ? new Date(report.dueDate).toISOString().slice(0, 16) : '';
            document.getElementById('reportStatus').value = report.status || 'DRAFT';
            
            // Show delete button for existing reports
            document.getElementById('deleteReportBtn').style.display = 'inline-block';
        } else {
            // New report
            form.reset();
            form.removeAttribute('data-id');
            document.getElementById('reportStatus').value = 'DRAFT';
            document.getElementById('deleteReportBtn').style.display = 'none';
        }
        
        modal.show();
    }

    async saveReport() {
        const form = document.getElementById('reportForm');
        const formData = new FormData(form);
        const reportId = form.dataset.id;
        
        try {
            const url = reportId 
                ? `/api/work/reports/${reportId}` 
                : '/api/work/reports';
            
            const method = reportId ? 'PUT' : 'POST';
            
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
                    dueDate: formData.get('dueDate') || null,
                    assignedToId: formData.get('assignedTo') ? parseInt(formData.get('assignedTo')) : null
                }),
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to save report');
            }
            
            // Handle file uploads if any
            const files = document.getElementById('reportAttachments').files;
            if (files.length > 0) {
                await this.uploadFiles(reportId || (await response.json()).id, files);
            }
            
            this.showAlert('Report saved successfully!', 'success');
            bootstrap.Modal.getInstance(document.getElementById('reportModal')).hide();
            this.loadReports();
        } catch (error) {
            console.error('Error saving report:', error);
            this.showAlert('Error saving report. Please try again.', 'danger');
        }
    }

    async uploadFiles(reportId, files) {
        const formData = new FormData();
        
        for (let i = 0; i < files.length; i++) {
            formData.append('file', files[i]);
        }
        
        try {
            const response = await fetch(`/api/work/reports/${reportId}/attachments`, {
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

    async viewReport(id) {
        try {
            const response = await fetch(`/api/work/reports/${id}`, {
                headers: {
                    'Accept': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to load report');
            }
            
            const report = await response.json();
            this.showReportDetailModal(report);
        } catch (error) {
            console.error('Error viewing report:', error);
            this.showAlert('Error loading report details.', 'danger');
        }
    }

    showReportDetailModal(report) {
        const modal = new bootstrap.Modal(document.getElementById('reportDetailModal'));
        
        // Populate report details
        document.getElementById('reportDetailTitle').textContent = report.title;
        document.getElementById('reportDetailType').textContent = report.type;
        document.getElementById('reportDetailStatus').innerHTML = 
            `<span class="badge bg-${this.getStatusBadgeClass(report.status)}">${report.status}</span>`;
        document.getElementById('reportDetailContent').innerHTML = this.escapeHtml(report.content || 'No content');
        document.getElementById('reportDetailCreatedAt').textContent = 
            new Date(report.createdAt).toLocaleString();
        
        // Populate attachments
        const attachmentsList = document.getElementById('reportAttachmentsList');
        if (report.attachments && report.attachments.length > 0) {
            attachmentsList.innerHTML = report.attachments.map(attachment => `
                <div class="attachment-item">
                    <i class="bi bi-paperclip"></i>
                    <a href="/api/work/reports/${report.id}/attachments/${attachment.id}" 
                       target="_blank" class="ms-2">
                        ${this.escapeHtml(attachment.fileName)}
                    </a>
                    <span class="text-muted ms-2">(${this.formatFileSize(attachment.fileSize)})</span>
                </div>
            `).join('');
        } else {
            attachmentsList.innerHTML = '<p>No attachments</p>';
        }
        
        // Populate comments
        const commentsList = document.getElementById('reportCommentsList');
        if (report.comments && report.comments.length > 0) {
            commentsList.innerHTML = report.comments.map(comment => `
                <div class="comment mb-3">
                    <div class="d-flex justify-content-between">
                        <strong>${this.escapeHtml(comment.userFullName || 'Anonymous')}</strong>
                        <small class="text-muted">${new Date(comment.createdAt).toLocaleString()}</small>
                    </div>
                    <div class="comment-content">${this.escapeHtml(comment.content)}</div>
                </div>
            `).join('');
        } else {
            commentsList.innerHTML = '<p>No comments yet</p>';
        }
        
        // Set up comment form
        const commentForm = document.getElementById('commentForm');
        commentForm.onsubmit = (e) => {
            e.preventDefault();
            this.addComment(report.id);
        };
        
        modal.show();
    }

    async addComment(reportId) {
        const commentInput = document.getElementById('commentContent');
        const comment = commentInput.value.trim();
        
        if (!comment) return;
        
        try {
            const response = await fetch(`/api/work/reports/${reportId}/comments?comment=${encodeURIComponent(comment)}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to add comment');
            }
            
            // Refresh comments
            this.viewReport(reportId);
            commentInput.value = '';
        } catch (error) {
            console.error('Error adding comment:', error);
            this.showAlert('Error adding comment. Please try again.', 'danger');
        }
    }

    async deleteReport(id) {
        if (!confirm('Are you sure you want to delete this report?')) {
            return;
        }
        
        try {
            const response = await fetch(`/api/work/reports/${id}`, {
                method: 'DELETE',
                credentials: 'same-origin'
            });
            
            if (!response.ok) {
                throw new Error('Failed to delete report');
            }
            
            this.showAlert('Report deleted successfully!', 'success');
            bootstrap.Modal.getInstance(document.getElementById('reportModal')).hide();
            this.loadReports();
        } catch (error) {
            console.error('Error deleting report:', error);
            this.showAlert('Error deleting report. Please try again.', 'danger');
        }
    }

    handleFileSelect(event) {
        const files = event.target.files;
        const fileList = document.getElementById('fileList');
        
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
            'DRAFT': 'secondary',
            'SUBMITTED': 'info',
            'IN_REVIEW': 'primary',
            'APPROVED': 'success',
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
    window.workReportManager = new WorkReportManager();
});
