package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.GradebookDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GradebookService {
    GradebookDTO getGradebook(Long id);
    GradebookDTO getGradebookByClassAndCourseAndSemester(Long classId, Long courseId, Long semesterId);
    GradebookDTO createGradebook(GradebookDTO gradebookDTO);
    GradebookDTO updateGradebook(Long id, GradebookDTO gradebookDTO);
    void deleteGradebook(Long id);
    Page<GradebookDTO> findAll(Pageable pageable);
    Page<GradebookDTO> findByClassId(Long classId, Pageable pageable);
    Page<GradebookDTO> findByCourseId(Long courseId, Pageable pageable);
    Page<GradebookDTO> findByTeacherId(Long teacherId, Pageable pageable);
    Page<GradebookDTO> findBySemesterId(Long semesterId, Pageable pageable);
    GradebookDTO addGradeEntry(Long gradebookId, GradebookDTO.GradeInputDTO gradeInput);
    List<GradebookDTO.GradeInputDTO> batchAddGradeEntries(Long gradebookId, List<GradebookDTO.GradeInputDTO> gradeInputs);
    GradebookDTO updateGradeEntry(Long gradebookId, Long entryId, GradebookDTO.GradeInputDTO gradeInput);
    void deleteGradeEntry(Long gradebookId, Long entryId);
    GradebookDTO finalizeGradebook(Long id, String finalizedBy);
    GradebookDTO unFinalizeGradebook(Long id);
    GradebookDTO calculateFinalGrades(Long id);
    GradebookDTO generateReportCard(Long id, Long studentId);
    byte[] exportGradebookToExcel(Long id);
    byte[] exportGradebookToPdf(Long id);
    GradebookDTO.StudentGradeSummaryDTO getStudentGradeSummary(Long gradebookId, Long studentId);
    List<GradebookDTO.StudentGradeSummaryDTO> getClassRankings(Long gradebookId);
    GradebookDTO.GradeStatisticsDTO getGradeStatistics(Long gradebookId);
}
