package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.ExamDTO;
import com.embc.aiblockchain.dto.education.ExamQuestionDTO;
import com.embc.aiblockchain.dto.education.ExamResultDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface ExamService extends BaseService<ExamDTO, Long> {
    ExamDTO createWithQuestions(ExamDTO examDTO, List<ExamQuestionDTO> questions);
    ExamDTO updateWithQuestions(Long examId, ExamDTO examDTO, List<ExamQuestionDTO> questions);
    ExamDTO publishExam(Long examId);
    ExamDTO cancelExam(Long examId, String reason);
    ExamDTO startExam(Long examId, Long studentId);
    ExamDTO submitExam(Long examId, Long studentId, List<ExamQuestionDTO> answers);
    ExamResultDTO gradeExam(Long examId, Long studentId);
    Page<ExamDTO> findByCourseId(Long courseId, Pageable pageable);
    Page<ExamDTO> findByTeacherId(Long teacherId, Pageable pageable);
    Page<ExamDTO> findUpcomingExams(Pageable pageable);
    Page<ExamDTO> findCompletedExams(Pageable pageable);
    Page<ExamDTO> findExamsByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable);
    List<ExamQuestionDTO> getExamQuestions(Long examId);
    boolean isStudentEligible(Long examId, Long studentId);
    boolean hasStudentTakenExam(Long examId, Long studentId);
    int getRemainingAttempts(Long examId, Long studentId);
    List<ExamResultDTO> getExamResults(Long examId);
    ExamResultDTO getStudentResult(Long examId, Long studentId);
}
