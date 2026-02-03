package com.embc.aiblockchain.service.work;

import com.embc.aiblockchain.dto.work.WorkReportDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface WorkReportService {
    Page<WorkReportDTO> getAllReports(Pageable pageable, Long userId, String search, String status, String type);
    WorkReportDTO getReportById(Long id, Long userId);
    WorkReportDTO createReport(WorkReportDTO reportDTO, Long userId);
    WorkReportDTO updateReport(Long id, WorkReportDTO reportDTO, Long userId);
    void deleteReport(Long id, Long userId);
    WorkReportDTO updateStatus(Long id, String status, Long userId);
    WorkReportDTO addComment(Long reportId, String comment, Long userId);
    WorkReportDTO addAttachment(Long reportId, MultipartFile file, Long userId);
    void deleteAttachment(Long reportId, Long attachmentId, Long userId);
    List<WorkReportDTO.ReportAttachmentDTO> getReportAttachments(Long reportId);
    WorkReportDTO.ReportAttachmentDTO downloadAttachment(Long reportId, Long attachmentId);
}
