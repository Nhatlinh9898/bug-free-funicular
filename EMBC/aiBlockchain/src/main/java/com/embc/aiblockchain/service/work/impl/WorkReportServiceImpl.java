package com.embc.aiblockchain.service.work.impl;

import com.embc.aiblockchain.dto.work.WorkReportDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.work.WorkReport;
import com.embc.aiblockchain.model.work.WorkReportAttachment;
import com.embc.aiblockchain.model.work.WorkReportComment;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.work.WorkReportRepository;
import com.embc.aiblockchain.service.work.WorkReportService;
import com.embc.aiblockchain.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkReportServiceImpl implements WorkReportService {

    private final WorkReportRepository workReportRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public Page<WorkReportDTO> getAllReports(Pageable pageable, Long userId, String search, String status, String type) {
        Specification<WorkReport> spec = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            
            // Filter by current user's reports or assigned reports
            predicates.add(cb.or(
                cb.equal(root.get("createdBy").get("id"), userId),
                cb.equal(root.get("assignedTo").get("id"), userId)
            ));
            
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), WorkReport.ReportStatus.valueOf(status)));
            }
            
            if (type != null && !type.isEmpty()) {
                predicates.add(cb.equal(root.get("type"), WorkReport.ReportType.valueOf(type)));
            }
            
            if (search != null && !search.isEmpty()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), searchPattern),
                    cb.like(cb.lower(root.get("content")), searchPattern)
                ));
            }
            
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        
        return workReportRepository.findAll(spec, pageable)
            .map(report -> modelMapper.map(report, WorkReportDTO.class));
    }

    @Override
    @Transactional(readOnly = true)
    public WorkReportDTO getReportById(Long id, Long userId) {
        WorkReport report = workReportRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + id));
        
        // Check if user has access to this report
        if (!report.getCreatedBy().getId().equals(userId) && 
            (report.getAssignedTo() == null || !report.getAssignedTo().getId().equals(userId))) {
            throw new AccessDeniedException("You don't have permission to access this report");
        }
        
        return modelMapper.map(report, WorkReportDTO.class);
    }

    @Override
    @Transactional
    public WorkReportDTO createReport(WorkReportDTO reportDTO, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        WorkReport report = modelMapper.map(reportDTO, WorkReport.class);
        report.setCreatedBy(user);
        report.setStatus(WorkReport.ReportStatus.DRAFT);
        
        if (reportDTO.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(reportDTO.getAssignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found with id: " + reportDTO.getAssignedToId()));
            report.setAssignedTo(assignedTo);
        }
        
        WorkReport savedReport = workReportRepository.save(report);
        return modelMapper.map(savedReport, WorkReportDTO.class);
    }

    @Override
    @Transactional
    public WorkReportDTO updateReport(Long id, WorkReportDTO reportDTO, Long userId) {
        WorkReport existingReport = workReportRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + id));
        
        // Check if user is the creator of the report
        if (!existingReport.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can update this report");
        }
        
        modelMapper.map(reportDTO, existingReport);
        
        if (reportDTO.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(reportDTO.getAssignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found with id: " + reportDTO.getAssignedToId()));
            existingReport.setAssignedTo(assignedTo);
        } else {
            existingReport.setAssignedTo(null);
        }
        
        WorkReport updatedReport = workReportRepository.save(existingReport);
        return modelMapper.map(updatedReport, WorkReportDTO.class);
    }

    @Override
    @Transactional
    public void deleteReport(Long id, Long userId) {
        WorkReport report = workReportRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + id));
        
        // Check if user is the creator of the report
        if (!report.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can delete this report");
        }
        
        // Delete attached files
        report.getAttachments().forEach(attachment -> {
            try {
                fileStorageService.deleteFile(attachment.getFilePath());
            } catch (IOException e) {
                // Log the error but continue with deletion
            }
        });
        
        workReportRepository.delete(report);
    }

    @Override
    @Transactional
    public WorkReportDTO updateStatus(Long id, String status, Long userId) {
        WorkReport report = workReportRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + id));
        
        // Check if user has permission to update status
        boolean isCreator = report.getCreatedBy().getId().equals(userId);
        boolean isAssigned = report.getAssignedTo() != null && report.getAssignedTo().getId().equals(userId);
        
        if (!isCreator && !isAssigned) {
            throw new AccessDeniedException("You don't have permission to update this report's status");
        }
        
        report.setStatus(WorkReport.ReportStatus.valueOf(status));
        report = workReportRepository.save(report);
        
        return modelMapper.map(report, WorkReportDTO.class);
    }

    @Override
    @Transactional
    public WorkReportDTO addComment(Long reportId, String comment, Long userId) {
        WorkReport report = workReportRepository.findById(reportId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + reportId));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        WorkReportComment newComment = new WorkReportComment();
        newComment.setContent(comment);
        newComment.setUser(user);
        newComment.setReport(report);
        
        report.getComments().add(newComment);
        report = workReportRepository.save(report);
        
        return modelMapper.map(report, WorkReportDTO.class);
    }

    @Override
    @Transactional
    public WorkReportDTO addAttachment(Long reportId, MultipartFile file, Long userId) throws IOException {
        WorkReport report = workReportRepository.findById(reportId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + reportId));
        
        // Check if user has permission to add attachments
        boolean isCreator = report.getCreatedBy().getId().equals(userId);
        boolean isAssigned = report.getAssignedTo() != null && report.getAssignedTo().getId().equals(userId);
        
        if (!isCreator && !isAssigned) {
            throw new AccessDeniedException("You don't have permission to add attachments to this report");
        }
        
        // Save file to storage
        String filePath = fileStorageService.storeFile(file, "reports/" + reportId);
        
        // Create and save attachment record
        WorkReportAttachment attachment = new WorkReportAttachment();
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFilePath(filePath);
        attachment.setFileSize(file.getSize());
        attachment.setReport(report);
        
        report.getAttachments().add(attachment);
        report = workReportRepository.save(report);
        
        return modelMapper.map(report, WorkReportDTO.class);
    }

    @Override
    @Transactional
    public void deleteAttachment(Long reportId, Long attachmentId, Long userId) throws IOException {
        WorkReport report = workReportRepository.findById(reportId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + reportId));
        
        // Check if user has permission to delete attachments
        if (!report.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can delete attachments from this report");
        }
        
        // Find the attachment
        WorkReportAttachment attachment = report.getAttachments().stream()
            .filter(a -> a.getId().equals(attachmentId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));
        
        // Delete file from storage
        fileStorageService.deleteFile(attachment.getFilePath());
        
        // Remove attachment from report
        report.getAttachments().remove(attachment);
        workReportRepository.save(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkReportDTO.ReportAttachmentDTO> getReportAttachments(Long reportId) {
        WorkReport report = workReportRepository.findById(reportId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + reportId));
        
        return report.getAttachments().stream()
            .map(attachment -> modelMapper.map(attachment, WorkReportDTO.ReportAttachmentDTO.class))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public WorkReportDTO.ReportAttachmentDTO downloadAttachment(Long reportId, Long attachmentId) {
        WorkReport report = workReportRepository.findById(reportId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkReport not found with id: " + reportId));
        
        // Check if attachment belongs to this report
        WorkReportAttachment attachment = report.getAttachments().stream()
            .filter(a -> a.getId().equals(attachmentId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));
        
        return modelMapper.map(attachment, WorkReportDTO.ReportAttachmentDTO.class);
    }
}
