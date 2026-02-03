package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.ExamResultDTO;
import com.embc.aiblockchain.dto.education.QuestionStatisticsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service interface for managing exam results.
 */
public interface ExamResultService {

    /**
     * Retrieves an exam result by its ID.
     *
     * @param id the ID of the exam result to retrieve
     * @return the exam result DTO
     */
    ExamResultDTO getExamResultById(Long id);

    /**
     * Retrieves paginated results for a specific exam with optional filtering.
     *
     * @param examId     the ID of the exam
     * @param classId    optional class ID filter
     * @param studentId  optional student ID filter
     * @param passed     optional pass/fail status filter
     * @param startDate  optional start date filter
     * @param endDate    optional end date filter
     * @param pageable   pagination information
     * @return page of exam result DTOs
     */
    Page<ExamResultDTO> getExamResults(
            Long examId, 
            Long classId, 
            Long studentId, 
            Boolean passed, 
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            Pageable pageable);

    /**
     * Retrieves paginated exam results for the authenticated student.
     *
     * @param examId     optional exam ID filter
     * @param passed     optional pass/fail status filter
     * @param startDate  optional start date filter
     * @param endDate    optional end date filter
     * @param pageable   pagination information
     * @return page of exam result DTOs
     */
    Page<ExamResultDTO> getMyExamResults(
            Long examId, 
            Boolean passed, 
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            Pageable pageable);

    /**
     * Retrieves aggregated statistics for a class on a specific exam.
     *
     * @param examId   the ID of the exam
     * @param classId  the ID of the class
     * @return exam result DTO with aggregated statistics
     */
    ExamResultDTO getClassExamStatistics(Long examId, Long classId);

    /**
     * Retrieves detailed statistics for a specific question across all attempts.
     *
     * @param examId     the ID of the exam
     * @param questionId the ID of the question
     * @return question statistics DTO
     */
    QuestionStatisticsDTO getQuestionStatistics(Long examId, Long questionId);

    /**
     * Exports exam results in the specified format.
     *
     * @param examId   the ID of the exam
     * @param classId  optional class ID filter
     * @param format   export format (PDF, EXCEL, CSV)
     * @return map containing the filename and file data as bytes
     */
    Map.Entry<String, byte[]> exportExamResults(Long examId, Long classId, String format);

    /**
     * Recalculates results for a specific exam.
     *
     * @param examId the ID of the exam to recalculate
     */
    void recalculateExamResults(Long examId);

    /**
     * Updates feedback for a specific exam result.
     *
     * @param id       the ID of the exam result
     * @param feedback the feedback text
     * @return updated exam result DTO
     */
    ExamResultDTO updateResultFeedback(Long id, String feedback);

    /**
     * Releases exam results to students (makes them visible to students).
     *
     * @param examId   the ID of the exam
     * @param classId  optional class ID filter
     */
    void releaseResults(Long examId, Long classId);

    /**
     * Withholds exam results from students (makes them hidden to students).
     *
     * @param examId   the ID of the exam
     * @param classId  optional class ID filter
     */
    void withholdResults(Long examId, Long classId);

    /**
     * Retrieves the latest exam result for a student.
     *
     * @param examId    the ID of the exam
     * @param studentId the ID of the student
     * @return the latest exam result DTO, or null if not found
     */
    ExamResultDTO getLatestExamResultForStudent(Long examId, Long studentId);

    /**
     * Retrieves the best exam result for a student.
     *
     * @param examId    the ID of the exam
     * @param studentId the ID of the student
     * @return the best exam result DTO, or null if not found
     */
    ExamResultDTO getBestExamResultForStudent(Long examId, Long studentId);

    /**
     * Retrieves the average score for an exam across all students.
     *
     * @param examId the ID of the exam
     * @return the average score, or null if no results found
     */
    Double getAverageScoreForExam(Long examId);

    /**
     * Retrieves the pass rate for an exam.
     *
     * @param examId the ID of the exam
     * @return the pass rate as a percentage (0-100), or null if no results found
     */
    Double getPassRateForExam(Long examId);

    /**
     * Retrieves the distribution of scores for an exam.
     *
     * @param examId the ID of the exam
     * @return map of score ranges to counts
     */
    Map<String, Integer> getScoreDistribution(Long examId);

    /**
     * Retrieves the improvement trend for a student across multiple attempts of the same exam.
     *
     * @param examId    the ID of the exam
     * @param studentId the ID of the student
     * @return list of exam result DTOs ordered by attempt date
     */
    List<ExamResultDTO> getStudentImprovementTrend(Long examId, Long studentId);

    /**
     * Compares performance between two groups of students on an exam.
     *
     * @param examId          the ID of the exam
     * @param firstGroupIds   list of student IDs in the first group
     * @param secondGroupIds  list of student IDs in the second group
     * @return map containing comparison metrics
     */
    Map<String, Object> compareGroupPerformance(
            Long examId, 
            List<Long> firstGroupIds, 
            List<Long> secondGroupIds);
}
