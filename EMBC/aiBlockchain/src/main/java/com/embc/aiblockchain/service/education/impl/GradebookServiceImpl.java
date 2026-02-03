package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.GradebookDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.GradebookMapper;
import com.embc.aiblockchain.model.education.Gradebook;
import com.embc.aiblockchain.model.education.GradebookEntry;
import com.embc.aiblockchain.repository.education.GradebookEntryRepository;
import com.embc.aiblockchain.repository.education.GradebookRepository;
import com.embc.aiblockchain.service.education.GradebookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GradebookServiceImpl implements GradebookService {

    private final GradebookRepository gradebookRepository;
    private final GradebookEntryRepository gradebookEntryRepository;
    private final GradebookMapper gradebookMapper;

    @Override
    @Transactional(readOnly = true)
    public GradebookDTO getGradebook(Long id) {
        log.debug("Fetching gradebook with id: {}", id);
        return gradebookRepository.findById(id)
                .map(gradebookMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public GradebookDTO getGradebookByClassAndCourseAndSemester(Long classId, Long courseId, Long semesterId) {
        log.debug("Fetching gradebook for class: {}, course: {}, semester: {}", classId, courseId, semesterId);
        return gradebookRepository.findByClassInfoIdAndCourseIdAndSemesterId(classId, courseId, semesterId)
                .map(gradebookMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "criteria", 
                        String.format("classId=%d, courseId=%d, semesterId=%d", classId, courseId, semesterId)));
    }

    @Override
    @Transactional
    public GradebookDTO createGradebook(GradebookDTO gradebookDTO) {
        log.debug("Creating new gradebook: {}", gradebookDTO);
        Gradebook gradebook = gradebookMapper.toEntity(gradebookDTO);
        gradebook.setIsFinalized(false);
        Gradebook savedGradebook = gradebookRepository.save(gradebook);
        log.info("Created gradebook with id: {}", savedGradebook.getId());
        return gradebookMapper.toDto(savedGradebook);
    }

    @Override
    @Transactional
    public GradebookDTO updateGradebook(Long id, GradebookDTO gradebookDTO) {
        log.debug("Updating gradebook with id {}: {}", id, gradebookDTO);
        Gradebook existingGradebook = gradebookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", id));
        
        if (existingGradebook.getIsFinalized()) {
            throw new IllegalStateException("Cannot update a finalized gradebook");
        }
        
        gradebookMapper.updateFromDto(gradebookDTO, existingGradebook);
        Gradebook updatedGradebook = gradebookRepository.save(existingGradebook);
        log.info("Updated gradebook with id: {}", id);
        return gradebookMapper.toDto(updatedGradebook);
    }

    @Override
    @Transactional
    public void deleteGradebook(Long id) {
        log.debug("Deleting gradebook with id: {}", id);
        Gradebook gradebook = gradebookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", id));
        
        if (gradebook.getIsFinalized()) {
            throw new IllegalStateException("Cannot delete a finalized gradebook");
        }
        
        gradebookEntryRepository.deleteByGradebookId(id);
        gradebookRepository.delete(gradebook);
        log.info("Deleted gradebook with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GradebookDTO> findAll(Pageable pageable) {
        log.debug("Fetching all gradebooks with pagination: {}", pageable);
        return gradebookRepository.findAll(pageable)
                .map(gradebookMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GradebookDTO> findByClassId(Long classId, Pageable pageable) {
        log.debug("Fetching gradebooks for class id: {}, page: {}", classId, pageable);
        return gradebookRepository.findByClassInfoId(classId, pageable)
                .map(gradebookMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GradebookDTO> findByCourseId(Long courseId, Pageable pageable) {
        log.debug("Fetching gradebooks for course id: {}, page: {}", courseId, pageable);
        return gradebookRepository.findByCourseId(courseId, pageable)
                .map(gradebookMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GradebookDTO> findByTeacherId(Long teacherId, Pageable pageable) {
        log.debug("Fetching gradebooks for teacher id: {}, page: {}", teacherId, pageable);
        return gradebookRepository.findByTeacherId(teacherId, pageable)
                .map(gradebookMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GradebookDTO> findBySemesterId(Long semesterId, Pageable pageable) {
        log.debug("Fetching gradebooks for semester id: {}, page: {}", semesterId, pageable);
        return gradebookRepository.findBySemesterId(semesterId, pageable)
                .map(gradebookMapper::toDto);
    }

    @Override
    @Transactional
    public GradebookDTO addGradeEntry(Long gradebookId, GradebookDTO.GradeInputDTO gradeInput) {
        log.debug("Adding grade entry to gradebook: {}", gradebookId);
        Gradebook gradebook = gradebookRepository.findById(gradebookId)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", gradebookId));
        
        if (gradebook.getIsFinalized()) {
            throw new IllegalStateException("Cannot add grade entry to a finalized gradebook");
        }
        
        GradebookEntry entry = new GradebookEntry();
        entry.setGradebook(gradebook);
        entry.setStudentId(gradeInput.getStudentId());
        entry.setAssignmentId(gradeInput.getAssignmentId());
        entry.setScore(gradeInput.getScore());
        entry.setGrade(gradeInput.getGrade());
        entry.setFeedback(gradeInput.getFeedback());
        
        GradebookEntry savedEntry = gradebookEntryRepository.save(entry);
        log.info("Added grade entry with id: {} to gradebook: {}", savedEntry.getId(), gradebookId);
        
        return calculateAndUpdateGradebookStats(gradebook);
    }

    @Override
    @Transactional
    public List<GradebookDTO.GradeInputDTO> batchAddGradeEntries(Long gradebookId, List<GradebookDTO.GradeInputDTO> gradeInputs) {
        log.debug("Batch adding {} grade entries to gradebook: {}", gradeInputs.size(), gradebookId);
        Gradebook gradebook = gradebookRepository.findById(gradebookId)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", gradebookId));
        
        if (gradebook.getIsFinalized()) {
            throw new IllegalStateException("Cannot add grade entries to a finalized gradebook");
        }
        
        List<GradebookEntry> entries = gradeInputs.stream()
                .map(input -> {
                    GradebookEntry entry = new GradebookEntry();
                    entry.setGradebook(gradebook);
                    entry.setStudentId(input.getStudentId());
                    entry.setAssignmentId(input.getAssignmentId());
                    entry.setScore(input.getScore());
                    entry.setGrade(input.getGrade());
                    entry.setFeedback(input.getFeedback());
                    return entry;
                })
                .collect(Collectors.toList());
        
        List<GradebookEntry> savedEntries = gradebookEntryRepository.saveAll(entries);
        log.info("Batch added {} grade entries to gradebook: {}", savedEntries.size(), gradebookId);
        
        // Recalculate gradebook statistics
        calculateAndUpdateGradebookStats(gradebook);
        
        return savedEntries.stream()
                .map(entry -> {
                    GradebookDTO.GradeInputDTO dto = new GradebookDTO.GradeInputDTO();
                    dto.setId(entry.getId());
                    dto.setStudentId(entry.getStudentId());
                    dto.setAssignmentId(entry.getAssignmentId());
                    dto.setScore(entry.getScore());
                    dto.setGrade(entry.getGrade());
                    dto.setFeedback(entry.getFeedback());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GradebookDTO updateGradeEntry(Long gradebookId, Long entryId, GradebookDTO.GradeInputDTO gradeInput) {
        log.debug("Updating grade entry: {} in gradebook: {}", entryId, gradebookId);
        GradebookEntry entry = gradebookEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("GradebookEntry", "id", entryId));
        
        if (!entry.getGradebook().getId().equals(gradebookId)) {
            throw new IllegalArgumentException("Grade entry does not belong to the specified gradebook");
        }
        
        if (entry.getGradebook().getIsFinalized()) {
            throw new IllegalStateException("Cannot update grade entry in a finalized gradebook");
        }
        
        entry.setScore(gradeInput.getScore());
        entry.setGrade(gradeInput.getGrade());
        entry.setFeedback(gradeInput.getFeedback());
        
        GradebookEntry updatedEntry = gradebookEntryRepository.save(entry);
        log.info("Updated grade entry: {} in gradebook: {}", updatedEntry.getId(), gradebookId);
        
        return calculateAndUpdateGradebookStats(entry.getGradebook());
    }

    @Override
    @Transactional
    public void deleteGradeEntry(Long gradebookId, Long entryId) {
        log.debug("Deleting grade entry: {} from gradebook: {}", entryId, gradebookId);
        GradebookEntry entry = gradebookEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("GradebookEntry", "id", entryId));
        
        if (!entry.getGradebook().getId().equals(gradebookId)) {
            throw new IllegalArgumentException("Grade entry does not belong to the specified gradebook");
        }
        
        if (entry.getGradebook().getIsFinalized()) {
            throw new IllegalStateException("Cannot delete grade entry from a finalized gradebook");
        }
        
        gradebookEntryRepository.delete(entry);
        log.info("Deleted grade entry: {} from gradebook: {}", entryId, gradebookId);
        
        // Recalculate gradebook statistics
        calculateAndUpdateGradebookStats(entry.getGradebook());
    }

    @Override
    @Transactional
    public GradebookDTO finalizeGradebook(Long id, String finalizedBy) {
        log.debug("Finalizing gradebook with id: {}, finalized by: {}", id, finalizedBy);
        Gradebook gradebook = gradebookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", id));
        
        if (gradebook.getIsFinalized()) {
            throw new IllegalStateException("Gradebook is already finalized");
        }
        
        // Recalculate all grades before finalizing
        calculateAndUpdateGradebookStats(gradebook);
        
        gradebook.setIsFinalized(true);
        gradebook.setFinalizedBy(finalizedBy);
        gradebook.setFinalizedAt(LocalDateTime.now());
        
        Gradebook savedGradebook = gradebookRepository.save(gradebook);
        log.info("Finalized gradebook with id: {}", id);
        
        return gradebookMapper.toDto(savedGradebook);
    }

    @Override
    @Transactional
    public GradebookDTO unFinalizeGradebook(Long id) {
        log.debug("Un-finalizing gradebook with id: {}", id);
        Gradebook gradebook = gradebookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", id));
        
        if (!gradebook.getIsFinalized()) {
            throw new IllegalStateException("Gradebook is not finalized");
        }
        
        gradebook.setIsFinalized(false);
        gradebook.setFinalizedBy(null);
        gradebook.setFinalizedAt(null);
        
        Gradebook savedGradebook = gradebookRepository.save(gradebook);
        log.info("Un-finalized gradebook with id: {}", id);
        
        return gradebookMapper.toDto(savedGradebook);
    }

    @Override
    @Transactional
    public GradebookDTO calculateFinalGrades(Long id) {
        log.debug("Calculating final grades for gradebook: {}", id);
        Gradebook gradebook = gradebookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gradebook", "id", id));
        
        if (gradebook.getIsFinalized()) {
            throw new IllegalStateException("Cannot calculate final grades for a finalized gradebook");
        }
        
        return calculateAndUpdateGradebookStats(gradebook);
    }

    private GradebookDTO calculateAndUpdateGradebookStats(Gradebook gradebook) {
        // Get all entries for this gradebook
        List<GradebookEntry> entries = gradebookEntryRepository.findByGradebookId(gradebook.getId());
        
        // Group entries by student
        Map<Long, List<GradebookEntry>> entriesByStudent = entries.stream()
                .collect(Collectors.groupingBy(GradebookEntry::getStudentId));
        
        // Calculate statistics for each student
        List<GradebookDTO.StudentGradeSummaryDTO> studentSummaries = new ArrayList<>();
        
        entriesByStudent.forEach((studentId, studentEntries) -> {
            double totalScore = studentEntries.stream()
                    .mapToDouble(entry -> entry.getScore() != null ? entry.getScore() : 0)
                    .sum();
            
            double averageScore = studentEntries.isEmpty() ? 0 : totalScore / studentEntries.size();
            
            // Calculate grade based on average score (customize grading scale as needed)
            String finalGrade = calculateLetterGrade(averageScore);
            
            GradebookDTO.StudentGradeSummaryDTO summary = new GradebookDTO.StudentGradeSummaryDTO();
            summary.setStudentId(studentId);
            summary.setAverageScore(round(averageScore, 2));
            summary.setFinalGrade(finalGrade);
            // Set other summary fields as needed
            
            studentSummaries.add(summary);
        });
        
        // Sort students by average score (descending)
        studentSummaries.sort(Comparator.comparing(GradebookDTO.StudentGradeSummaryDTO::getAverageScore).reversed());
        
        // Set ranks
        for (int i = 0; i < studentSummaries.size(); i++) {
            studentSummaries.get(i).setRank(i + 1);
        }
        
        // Calculate overall statistics
        GradebookDTO.GradeStatisticsDTO statistics = new GradebookDTO.GradeStatisticsDTO();
        
        if (!studentSummaries.isEmpty()) {
            List<Double> scores = studentSummaries.stream()
                    .map(GradebookDTO.StudentGradeSummaryDTO::getAverageScore)
                    .collect(Collectors.toList());
            
            statistics.setAverage(round(scores.stream().mapToDouble(Double::doubleValue).average().orElse(0), 2));
            statistics.setHighest(round(Collections.max(scores), 2));
            statistics.setLowest(round(Collections.min(scores), 2));
            statistics.setTotalStudents(scores.size());
            
            // Calculate median
            scores.sort(Double::compare);
            int middle = scores.size() / 2;
            if (scores.size() % 2 == 0) {
                statistics.setMedian(round((scores.get(middle - 1) + scores.get(middle)) / 2.0, 2));
            } else {
                statistics.setMedian(round(scores.get(middle), 2));
            }
            
            // Calculate pass rate (assuming passing is 60 or above)
            long passed = scores.stream().filter(score -> score >= 60).count();
            statistics.setPassedCount((int) passed);
            statistics.setPassRate(round((double) passed / scores.size() * 100, 2));
            
            // Calculate grade distribution
            Map<String, Integer> gradeDistribution = new HashMap<>();
            gradeDistribution.put("A", (int) scores.stream().filter(score -> score >= 90).count());
            gradeDistribution.put("B", (int) scores.stream().filter(score -> score >= 80 && score < 90).count());
            gradeDistribution.put("C", (int) scores.stream().filter(score -> score >= 70 && score < 80).count());
            gradeDistribution.put("D", (int) scores.stream().filter(score -> score >= 60 && score < 70).count());
            gradeDistribution.put("F", (int) scores.stream().filter(score -> score < 60).count());
            statistics.setGradeDistribution(gradeDistribution);
        }
        
        // Update gradebook with calculated statistics
        gradebook.setAverageScore(statistics.getAverage());
        gradebook.setHighestScore(statistics.getHighest());
        gradebook.setLowestScore(statistics.getLowest());
        gradebook.setPassRate(statistics.getPassRate());
        
        Gradebook updatedGradebook = gradebookRepository.save(gradebook);
        
        // Prepare DTO with all calculated data
        GradebookDTO dto = gradebookMapper.toDto(updatedGradebook);
        dto.setStudentSummaries(studentSummaries);
        dto.setStatistics(statistics);
        
        return dto;
    }
    
    private String calculateLetterGrade(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }
    
    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    @Override
    public GradebookDTO generateReportCard(Long id, Long studentId) {
        // Implementation for generating a report card for a specific student
        return null;
    }

    @Override
    public byte[] exportGradebookToExcel(Long id) {
        // Implementation for exporting gradebook to Excel
        return new byte[0];
    }

    @Override
    public byte[] exportGradebookToPdf(Long id) {
        // Implementation for exporting gradebook to PDF
        return new byte[0];
    }

    @Override
    public GradebookDTO.StudentGradeSummaryDTO getStudentGradeSummary(Long gradebookId, Long studentId) {
        // Implementation for getting a student's grade summary
        return null;
    }

    @Override
    public List<GradebookDTO.StudentGradeSummaryDTO> getClassRankings(Long gradebookId) {
        // Implementation for getting class rankings
        return null;
    }

    @Override
    public GradebookDTO.GradeStatisticsDTO getGradeStatistics(Long gradebookId) {
        // Implementation for getting grade statistics
        return null;
    }
}
