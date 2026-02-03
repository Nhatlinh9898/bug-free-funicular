package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.ExtracurricularActivityDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ExtracurricularActivityService extends BaseService<ExtracurricularActivityDTO, Long> {
    Page<ExtracurricularActivityDTO> findUpcomingActivities(Pageable pageable);
    Page<ExtracurricularActivityDTO> findOngoingActivities(Pageable pageable);
    Page<ExtracurricularActivityDTO> findCompletedActivities(Pageable pageable);
    Page<ExtracurricularActivityDTO> findByType(String activityType, Pageable pageable);
    Page<ExtracurricularActivityDTO> findByClubId(Long clubId, Pageable pageable);
    Page<ExtracurricularActivityDTO> findByOrganizerId(Long organizerId, Pageable pageable);
    Page<ExtracurricularActivityDTO> findByParticipantId(Long participantId, Pageable pageable);
    Page<ExtracurricularActivityDTO> findByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    Page<ExtracurricularActivityDTO> searchActivities(String query, Pageable pageable);
    ExtracurricularActivityDTO registerParticipant(Long activityId, Long studentId);
    void unregisterParticipant(Long activityId, Long studentId);
    ExtracurricularActivityDTO approveRegistration(Long activityId, Long registrationId, String approverId);
    ExtracurricularActivityDTO rejectRegistration(Long activityId, Long registrationId, String reason, String rejectorId);
    ExtracurricularActivityDTO cancelActivity(Long activityId, String reason);
    ExtracurricularActivityDTO rescheduleActivity(Long activityId, LocalDateTime newStartTime, LocalDateTime newEndTime);
    ExtracurricularActivityDTO addSchedule(Long activityId, ExtracurricularActivityDTO.ActivityScheduleDTO scheduleDTO);
    ExtracurricularActivityDTO updateSchedule(Long activityId, Long scheduleId, ExtracurricularActivityDTO.ActivityScheduleDTO scheduleDTO);
    void removeSchedule(Long activityId, Long scheduleId);
    ExtracurricularActivityDTO uploadDocument(Long activityId, ExtracurricularActivityDTO.ActivityDocumentDTO documentDTO, MultipartFile file);
    void removeDocument(Long activityId, Long documentId);
    ExtracurricularActivityDTO addExpense(Long activityId, ExtracurricularActivityDTO.ActivityExpenseDTO expenseDTO);
    ExtracurricularActivityDTO updateExpense(Long activityId, Long expenseId, ExtracurricularActivityDTO.ActivityExpenseDTO expenseDTO);
    void removeExpense(Long activityId, Long expenseId);
    ExtracurricularActivityDTO approveExpense(Long activityId, Long expenseId, String approverId);
    ExtracurricularActivityDTO rejectExpense(Long activityId, Long expenseId, String reason, String rejectorId);
    ExtracurricularActivityDTO markAttendance(Long activityId, Long participantId, boolean present);
    ExtracurricularActivityDTO bulkMarkAttendance(Long activityId, Map<Long, Boolean> attendanceMap);
    ExtracurricularActivityDTO addAchievement(Long activityId, String achievement);
    ExtracurricularActivityDTO removeAchievement(Long activityId, String achievement);
    ExtracurricularActivityDTO addGalleryImage(Long activityId, MultipartFile image, String caption);
    void removeGalleryImage(Long activityId, Long imageId);
    ExtracurricularActivityDTO publishActivity(Long activityId);
    ExtracurricularActivityDTO unpublishActivity(Long activityId);
    ExtracurricularActivityDTO cloneActivity(Long activityId, LocalDateTime newStartTime, LocalDateTime newEndTime);
    ExtracurricularActivityDTO generateReport(Long activityId);
    byte[] exportActivityReport(Long activityId, String format);
    Map<String, Object> getActivityStatistics();
    Map<String, Object> getClubActivityStatistics(Long clubId);
    Map<String, Object> getStudentParticipationStatistics(Long studentId);
    List<ExtracurricularActivityDTO> findSimilarActivities(Long activityId, int limit);
    ExtracurricularActivityDTO sendReminder(Long activityId, String message);
    ExtracurricularActivityDTO sendFeedbackRequest(Long activityId, String message);
}
