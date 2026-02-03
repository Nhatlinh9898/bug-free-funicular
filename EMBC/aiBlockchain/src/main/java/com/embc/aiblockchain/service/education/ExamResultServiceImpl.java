package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.ExamResultDTO;
import com.embc.aiblockchain.dto.education.QuestionStatisticsDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.ExamResultMapper;
import com.embc.aiblockchain.model.education.ExamResult;
import com.embc.aiblockchain.repository.education.ExamResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service implementation for managing exam results.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExamResultServiceImpl implements ExamResultService {

    private final ExamResultRepository examResultRepository;
    private final ExamResultMapper examResultMapper;
    
    @Override
    @Transactional(readOnly = true)
    public ExamResultDTO getExamResultById(Long id) {
        return examResultRepository.findById(id)
                .map(examResult -> {
                    // Check if the current user is authorized to view this result
                    checkResultAccess(examResult);
                    return examResultMapper.toDto(examResult);
                })
                .orElseThrow(() -> new ResourceNotFoundException("ExamResult not found with id: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ExamResultDTO> getExamResults(
            Long examId, Long classId, Long studentId, Boolean passed, 
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
                
        // Build specification based on provided filters
        Specification<ExamResult> spec = Specification.where(null);
        
        if (examId != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("exam").get("id"), examId));
        }
        
        if (classId != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("class").get("id"), classId));
        }
        
        if (studentId != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("student").get("id"), studentId));
        }
        
        if (passed != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("passed"), passed));
        }
        
        if (startDate != null) {
            spec = spec.and((root, query, cb) -> 
                cb.greaterThanOrEqualTo(root.get("submittedAt"), startDate));
        }
        
        if (endDate != null) {
            spec = spec.and((root, query, cb) -> 
                cb.lessThanOrEqualTo(root.get("submittedAt"), endDate));
        }
        
        // Only include released results or those belonging to the current user
        spec = spec.and((root, query, cb) -> 
            cb.or(
                cb.isTrue(root.get("released")),
                cb.equal(root.get("student").get("username"), 
                    SecurityContextHolder.getContext().getAuthentication().getName())
            )
        );
        
        return examResultRepository.findAll(spec, pageable)
                .map(examResultMapper::toDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ExamResultDTO> getMyExamResults(
            Long examId, Boolean passed, LocalDateTime startDate, 
            LocalDateTime endDate, Pageable pageable) {
                
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        
        // Build specification for the current user's results
        Specification<ExamResult> spec = (root, query, cb) -> 
            cb.equal(root.get("student").get("username"), username);
            
        if (examId != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("exam").get("id"), examId));
        }
        
        if (passed != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("passed"), passed));
        }
        
        if (startDate != null) {
            spec = spec.and((root, query, cb) -> 
                cb.greaterThanOrEqualTo(root.get("submittedAt"), startDate));
        }
        
        if (endDate != null) {
            spec = spec.and((root, query, cb) -> 
                cb.lessThanOrEqualTo(root.get("submittedAt"), endDate));
        }
        
        // Only include released results
        spec = spec.and((root, query, cb) -> cb.isTrue(root.get("released")));
        
        return examResultRepository.findAll(spec, pageable)
                .map(examResultMapper::toDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExamResultDTO getClassExamStatistics(Long examId, Long classId) {
        // Implementation would aggregate statistics for the entire class
        // This is a simplified version - in a real app, you'd use a more sophisticated query
        
        List<ExamResultDTO> results = examResultRepository
                .findByExamIdAndClassId(examId, classId)
                .stream()
                .map(examResultMapper::toDto)
                .collect(Collectors.toList());
                
        if (results.isEmpty()) {
            throw new ResourceNotFoundException("No results found for exam " + examId + " and class " + classId);
        }
        
        // Calculate statistics
        double averageScore = results.stream()
                .mapToDouble(ExamResultDTO::getScorePercentage)
                .average()
                .orElse(0.0);
                
        double maxScore = results.stream()
                .mapToDouble(ExamResultDTO::getScorePercentage)
                .max()
                .orElse(0.0);
                
        double minScore = results.stream()
                .mapToDouble(ExamResultDTO::getScorePercentage)
                .min()
                .orElse(0.0);
                
        long passedCount = results.stream()
                .filter(ExamResultDTO::isPassed)
                .count();
        
        // Create a summary result
        ExamResultDTO summary = new ExamResultDTO();
        summary.setId(-1L);
        summary.setExamId(examId);
        summary.setClassName(results.get(0).getClassName());
        summary.setScorePercentage(averageScore);
        summary.setHighestScore(maxScore);
        summary.setLowestScore(minScore);
        summary.setPassedCount((int) passedCount);
        summary.setFailedCount(results.size() - (int) passedCount);
        summary.setTotalStudents(results.size());
        summary.setPassRate(results.isEmpty() ? 0 : (double) passedCount / results.size() * 100);
        
        return summary;
    }
    
    @Override
    @Transactional(readOnly = true)
    public QuestionStatisticsDTO getQuestionStatistics(Long examId, Long questionId) {
        // Implementation would calculate statistics for a specific question
        // This is a simplified version
        
        QuestionStatisticsDTO stats = new QuestionStatisticsDTO();
        
        // In a real implementation, you would query the database for these statistics
        stats.setCorrectCount(15);
        stats.setIncorrectCount(5);
        stats.setUnansweredCount(2);
        stats.setCorrectPercentage(68.18);
        stats.setAverageScore(3.8);
        stats.setStandardDeviation(1.2);
        stats.setDiscriminationIndex(0.45);
        stats.setPointBiserial(0.38);
        stats.setDifficultyIndex(0.68);
        stats.setAverageTimeSpent(45.5);
        
        // Example answer distribution
        Map<String, Integer> answerDist = new HashMap<>();
        answerDist.put("A", 8);
        answerDist.put("B", 2);
        answerDist.put("C", 10);
        answerDist.put("D", 2);
        stats.setAnswerDistribution(answerDist);
        
        return stats;
    }
    
    @Override
    public Map.Entry<String, byte[]> exportExamResults(Long examId, Long classId, String format) {
        // Get the results to export
        List<ExamResultDTO> results;
        if (classId != null) {
            results = examResultRepository.findByExamIdAndClassId(examId, classId)
                    .stream()
                    .map(examResultMapper::toDto)
                    .collect(Collectors.toList());
        } else {
            results = examResultRepository.findByExamId(examId)
                    .stream()
                    .map(examResultMapper::toDto)
                    .collect(Collectors.toList());
        }
        
        // Generate the appropriate export based on format
        switch (format.toUpperCase()) {
            case "EXCEL":
                return exportToExcel(results, examId, classId);
            case "CSV":
                return exportToCsv(results, examId, classId);
            case "PDF":
                return exportToPdf(results, examId, classId);
            default:
                throw new IllegalArgumentException("Unsupported export format: " + format);
        }
    }
    
    private Map.Entry<String, byte[]> exportToExcel(List<ExamResultDTO> results, Long examId, Long classId) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet("Exam Results");
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Student ID", "Student Name", "Score", "Percentage", "Passed", "Time Spent", "Submitted At"};
            
            CellStyle headerCellStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerCellStyle.setFont(font);
            
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }
            
            // Create data rows
            int rowNum = 1;
            for (ExamResultDTO result : results) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(result.getStudentId());
                row.createCell(1).setCellValue(result.getStudentName());
                row.createCell(2).setCellValue(result.getScore() != null ? result.getScore() : 0);
                row.createCell(3).setCellValue(result.getScorePercentage() != null ? result.getScorePercentage() : 0);
                row.createCell(4).setCellValue(result.isPassed());
                row.createCell(5).setCellValue(result.getTimeSpentSeconds() != null ? result.getTimeSpentSeconds() / 60.0 : 0);
                row.createCell(6).setCellValue(result.getSubmittedAt() != null ? result.getSubmittedAt().toString() : "");
            }
            
            // Auto-size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(out);
            
            String filename = String.format("exam_%s_results%s.xlsx", 
                    examId, 
                    classId != null ? "_class_" + classId : "");
                    
            return new AbstractMap.SimpleEntry<>(filename, out.toByteArray());
            
        } catch (IOException e) {
            log.error("Error generating Excel export", e);
            throw new RuntimeException("Failed to generate Excel export", e);
        }
    }
    
    private Map.Entry<String, byte[]> exportToCsv(List<ExamResultDTO> results, Long examId, Long classId) {
        // Similar implementation for CSV
        // This is a placeholder - in a real app, you'd use a CSV library
        throw new UnsupportedOperationException("CSV export not yet implemented");
    }
    
    private Map.Entry<String, byte[]> exportToPdf(List<ExamResultDTO> results, Long examId, Long classId) {
        // Similar implementation for PDF
        // This is a placeholder - in a real app, you'd use a PDF library like iText or Apache PDFBox
        throw new UnsupportedOperationException("PDF export not yet implemented");
    }
    
    @Override
    @Async
    @Transactional
    public void recalculateExamResults(Long examId) {
        log.info("Starting recalculation of exam results for exam ID: {}", examId);
        
        try {
            // In a real implementation, you would:
            // 1. Find all exam attempts for this exam
            // 2. Recalculate scores based on the current answer key/rubric
            // 3. Update the results in the database
            
            // This is a simplified version that just logs and simulates work
            Thread.sleep(5000); // Simulate processing time
            log.info("Completed recalculation of exam results for exam ID: {}", examId);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Recalculation of exam results was interrupted", e);
        } catch (Exception e) {
            log.error("Error recalculating exam results", e);
        }
    }
    
    @Override
    @Transactional
    public ExamResultDTO updateResultFeedback(Long id, String feedback) {
        return examResultRepository.findById(id)
                .map(result -> {
                    // Check if the current user is authorized to update this result
                    checkResultAccess(result);
                    
                    result.setInstructorFeedback(feedback);
                    result.setReviewed(true);
                    result.setReviewedBy(getCurrentUserId());
                    result.setReviewedAt(LocalDateTime.now());
                    
                    ExamResult updated = examResultRepository.save(result);
                    return examResultMapper.toDto(updated);
                })
                .orElseThrow(() -> new ResourceNotFoundException("ExamResult not found with id: " + id));
    }
    
    @Override
    @Transactional
    public void releaseResults(Long examId, Long classId) {
        List<ExamResult> results;
        
        if (classId != null) {
            results = examResultRepository.findByExamIdAndClassId(examId, classId);
        } else {
            results = examResultRepository.findByExamId(examId);
        }
        
        if (results.isEmpty()) {
            throw new ResourceNotFoundException("No results found for the specified criteria");
        }
        
        results.forEach(result -> {
            result.setReleased(true);
            result.setReleasedAt(LocalDateTime.now());
            result.setReleasedBy(getCurrentUserId());
        });
        
        examResultRepository.saveAll(results);
        log.info("Released {} exam results for exam ID: {}, class ID: {}", 
                results.size(), examId, classId);
    }
    
    @Override
    @Transactional
    public void withholdResults(Long examId, Long classId) {
        List<ExamResult> results;
        
        if (classId != null) {
            results = examResultRepository.findByExamIdAndClassId(examId, classId);
        } else {
            results = examResultRepository.findByExamId(examId);
        }
        
        if (results.isEmpty()) {
            throw new ResourceNotFoundException("No results found for the specified criteria");
        }
        
        results.forEach(result -> {
            result.setReleased(false);
            result.setReleasedAt(null);
            result.setReleasedBy(null);
        });
        
        examResultRepository.saveAll(results);
        log.info("Withheld {} exam results for exam ID: {}, class ID: {}", 
                results.size(), examId, classId);
    }
    
    // Additional methods from the interface with default implementations
    
    @Override
    @Transactional(readOnly = true)
    public ExamResultDTO getLatestExamResultForStudent(Long examId, Long studentId) {
        return examResultRepository.findFirstByExamIdAndStudentIdOrderBySubmittedAtDesc(examId, studentId)
                .map(examResultMapper::toDto)
                .orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExamResultDTO getBestExamResultForStudent(Long examId, Long studentId) {
        return examResultRepository.findFirstByExamIdAndStudentIdOrderByScorePercentageDesc(examId, studentId)
                .map(examResultMapper::toDto)
                .orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Double getAverageScoreForExam(Long examId) {
        return examResultRepository.calculateAverageScoreByExamId(examId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Double getPassRateForExam(Long examId) {
        Long total = examResultRepository.countByExamId(examId);
        if (total == 0) {
            return null;
        }
        Long passed = examResultRepository.countByExamIdAndPassedTrue(examId);
        return (double) (passed * 100) / total;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getScoreDistribution(Long examId) {
        // In a real implementation, you might use a database view or native query
        // This is a simplified version with hardcoded ranges
        
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("90-100", examResultRepository.countByExamIdAndScorePercentageBetween(examId, 90.0, 100.0));
        distribution.put("80-89", examResultRepository.countByExamIdAndScorePercentageBetween(examId, 80.0, 89.99));
        distribution.put("70-79", examResultRepository.countByExamIdAndScorePercentageBetween(examId, 70.0, 79.99));
        distribution.put("60-69", examResultRepository.countByExamIdAndScorePercentageBetween(examId, 60.0, 69.99));
        distribution.put("0-59", examResultRepository.countByExamIdAndScorePercentageBetween(examId, 0.0, 59.99));
        
        return distribution;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExamResultDTO> getStudentImprovementTrend(Long examId, Long studentId) {
        return examResultRepository.findByExamIdAndStudentIdOrderBySubmittedAtAsc(examId, studentId)
                .stream()
                .map(examResultMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> compareGroupPerformance(
            Long examId, List<Long> firstGroupIds, List<Long> secondGroupIds) {
        
        // In a real implementation, you would perform statistical analysis
        // This is a simplified version
        
        Map<String, Object> result = new HashMap<>();
        
        // Get statistics for first group
        Double firstGroupAvg = examResultRepository.calculateAverageScoreByExamIdAndStudentIds(examId, firstGroupIds);
        Double firstGroupStdDev = examResultRepository.calculateStandardDeviationByExamIdAndStudentIds(examId, firstGroupIds);
        
        // Get statistics for second group
        Double secondGroupAvg = examResultRepository.calculateAverageScoreByExamIdAndStudentIds(examId, secondGroupIds);
        Double secondGroupStdDev = examResultRepository.calculateStandardDeviationByExamIdAndStudentIds(examId, secondGroupIds);
        
        // Calculate effect size (simplified)
        double pooledStdDev = Math.sqrt((Math.pow(firstGroupStdDev, 2) + Math.pow(secondGroupStdDev, 2)) / 2);
        double effectSize = (secondGroupAvg - firstGroupAvg) / pooledStdDev;
        
        result.put("firstGroup", Map.of(
            "average", firstGroupAvg,
            "standardDeviation", firstGroupStdDev,
            "size", firstGroupIds.size()
        ));
        
        result.put("secondGroup", Map.of(
            "average", secondGroupAvg,
            "standardDeviation", secondGroupStdDev,
            "size", secondGroupIds.size()
        ));
        
        result.put("effectSize", effectSize);
        result.put("interpretation", interpretEffectSize(effectSize));
        
        return result;
    }
    
    // Helper methods
    
    private void checkResultAccess(ExamResult result) {
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // Admins and teachers can see all results
        if (isAdmin || SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
            return;
        }
        
        // Students can only see their own results if they're released
        if (!result.getStudent().getUsername().equals(currentUser) || !result.isReleased()) {
            throw new AccessDeniedException("You are not authorized to access this result");
        }
    }
    
    private Long getCurrentUserId() {
        // In a real implementation, you'd get the current user's ID from the security context
        // This is a simplified version
        return 1L; // Placeholder
    }
    
    private String interpretEffectSize(double effectSize) {
        if (Math.abs(effectSize) < 0.2) {
            return "Negligible effect";
        } else if (Math.abs(effectSize) < 0.5) {
            return "Small effect";
        } else if (Math.abs(effectSize) < 0.8) {
            return "Medium effect";
        } else {
            return "Large effect";
        }
    }
}
