package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.LectureDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface LectureService extends BaseService<LectureDTO, Long> {
    Page<LectureDTO> findByCourseId(Long courseId, Pageable pageable);
    Page<LectureDTO> findByTeacherId(Long teacherId, Pageable pageable);
    List<LectureDTO> findByDateRange(LocalDateTime start, LocalDateTime end);
    Page<LectureDTO> findUpcoming(Pageable pageable);
    Page<LectureDTO> findCompleted(Pageable pageable);
    void recordAttendance(Long lectureId, Long studentId, boolean present);
    void recordBatchAttendance(Long lectureId, List<Long> studentIds, boolean present);
    void startLecture(Long lectureId);
    void endLecture(Long lectureId);
    void cancelLecture(Long lectureId, String reason);
    void rescheduleLecture(Long lectureId, LocalDateTime newDateTime);
}
