package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.ExamDTO;
import com.embc.aiblockchain.dto.education.ExamQuestionDTO;
import com.embc.aiblockchain.dto.education.ExamResultDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.ExamMapper;
import com.embc.aiblockchain.model.education.Exam;
import com.embc.aiblockchain.model.education.ExamQuestion;
import com.embc.aiblockchain.repository.education.ExamQuestionRepository;
import com.embc.aiblockchain.repository.education.ExamRepository;
import com.embc.aiblockchain.service.education.ExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamMapper examMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ExamDTO> findAll(Pageable pageable) {
        log.debug("Fetching all exams with pagination: {}", pageable);
        return examRepository.findAll(pageable)
                .map(examMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamDTO findById(Long id) {
        log.debug("Fetching exam with id: {}", id);
        return examRepository.findById(id)
                .map(examMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", id));
    }

    @Override
    @Transactional
    public ExamDTO create(ExamDTO examDTO) {
        log.debug("Creating new exam: {}", examDTO);
        Exam exam = examMapper.toEntity(examDTO);
        Exam savedExam = examRepository.save(exam);
        log.info("Created exam with id: {}", savedExam.getId());
        return examMapper.toDto(savedExam);
    }

    @Override
    @Transactional
    public ExamDTO createWithQuestions(ExamDTO examDTO, List<ExamQuestionDTO> questions) {
        log.debug("Creating new exam with {} questions", questions != null ? questions.size() : 0);
        Exam exam = examMapper.toEntity(examDTO);
        Exam savedExam = examRepository.save(exam);
        
        if (questions != null && !questions.isEmpty()) {
            List<ExamQuestion> examQuestions = questions.stream()
                    .map(dto -> {
                        ExamQuestion question = new ExamQuestion();
                        question.setExam(savedExam);
                        question.setQuestionText(dto.getQuestionText());
                        question.setQuestionType(dto.getQuestionType());
                        question.setPoints(dto.getPoints());
                        question.setQuestionOrder(dto.getQuestionOrder());
                        question.setOptions(dto.getOptions());
                        question.setCorrectAnswers(dto.getCorrectAnswers());
                        return question;
                    })
                    .collect(Collectors.toList());
            
            examQuestionRepository.saveAll(examQuestions);
            savedExam.setQuestions(examQuestions);
        }
        
        log.info("Created exam with id: {} and {} questions", savedExam.getId(), 
                savedExam.getQuestions() != null ? savedExam.getQuestions().size() : 0);
        return examMapper.toDto(savedExam);
    }

    @Override
    @Transactional
    public ExamDTO update(Long id, ExamDTO examDTO) {
        log.debug("Updating exam with id {}: {}", id, examDTO);
        Exam existingExam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", id));
        
        examMapper.updateFromDto(examDTO, existingExam);
        Exam updatedExam = examRepository.save(existingExam);
        log.info("Updated exam with id: {}", id);
        return examMapper.toDto(updatedExam);
    }

    @Override
    @Transactional
    public ExamDTO updateWithQuestions(Long examId, ExamDTO examDTO, List<ExamQuestionDTO> questions) {
        log.debug("Updating exam with id {} and {} questions", examId, questions != null ? questions.size() : 0);
        Exam existingExam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", examId));
        
        // Update exam details
        examMapper.updateFromDto(examDTO, existingExam);
        
        // Delete existing questions
        examQuestionRepository.deleteByExamId(examId);
        
        // Add updated questions
        if (questions != null && !questions.isEmpty()) {
            List<ExamQuestion> examQuestions = questions.stream()
                    .map(dto -> {
                        ExamQuestion question = new ExamQuestion();
                        question.setExam(existingExam);
                        question.setQuestionText(dto.getQuestionText());
                        question.setQuestionType(dto.getQuestionType());
                        question.setPoints(dto.getPoints());
                        question.setQuestionOrder(dto.getQuestionOrder());
                        question.setOptions(dto.getOptions());
                        question.setCorrectAnswers(dto.getCorrectAnswers());
                        return question;
                    })
                    .collect(Collectors.toList());
            
            examQuestionRepository.saveAll(examQuestions);
            existingExam.setQuestions(examQuestions);
        }
        
        Exam updatedExam = examRepository.save(existingExam);
        log.info("Updated exam with id: {} and {} questions", examId, 
                updatedExam.getQuestions() != null ? updatedExam.getQuestions().size() : 0);
        return examMapper.toDto(updatedExam);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug("Deleting exam with id: {}", id);
        if (!examRepository.existsById(id)) {
            throw new ResourceNotFoundException("Exam", "id", id);
        }
        examRepository.deleteById(id);
        log.info("Deleted exam with id: {}", id);
    }

    @Override
    @Transactional
    public ExamDTO publishExam(Long examId) {
        log.debug("Publishing exam with id: {}", examId);
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", examId));
        
        exam.setStatus("PUBLISHED");
        exam.setPublishedAt(LocalDateTime.now());
        Exam updatedExam = examRepository.save(exam);
        log.info("Published exam with id: {}", examId);
        return examMapper.toDto(updatedExam);
    }

    @Override
    @Transactional
    public ExamDTO cancelExam(Long examId, String reason) {
        log.debug("Cancelling exam with id: {}, reason: {}", examId, reason);
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", examId));
        
        exam.setStatus("CANCELLED");
        exam.setCancellationReason(reason);
        Exam updatedExam = examRepository.save(exam);
        log.info("Cancelled exam with id: {}", examId);
        return examMapper.toDto(updatedExam);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamDTO> findByCourseId(Long courseId, Pageable pageable) {
        log.debug("Fetching exams by course id: {}, page: {}", courseId, pageable);
        return examRepository.findByCourseId(courseId, pageable)
                .map(examMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamDTO> findByTeacherId(Long teacherId, Pageable pageable) {
        log.debug("Fetching exams by teacher id: {}, page: {}", teacherId, pageable);
        return examRepository.findByCreatedBy(teacherId, pageable)
                .map(examMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamDTO> findUpcomingExams(Pageable pageable) {
        log.debug("Fetching upcoming exams, page: {}", pageable);
        return examRepository.findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime.now(), pageable)
                .map(examMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamDTO> findCompletedExams(Pageable pageable) {
        log.debug("Fetching completed exams, page: {}", pageable);
        return examRepository.findByEndTimeBeforeOrderByEndTimeDesc(LocalDateTime.now(), pageable)
                .map(examMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamQuestionDTO> getExamQuestions(Long examId) {
        log.debug("Fetching questions for exam id: {}", examId);
        return examQuestionRepository.findByExamIdOrderByQuestionOrderAsc(examId).stream()
                .map(question -> {
                    ExamQuestionDTO dto = new ExamQuestionDTO();
                    dto.setId(question.getId());
                    dto.setQuestionText(question.getQuestionText());
                    dto.setQuestionType(question.getQuestionType());
                    dto.setPoints(question.getPoints());
                    dto.setQuestionOrder(question.getQuestionOrder());
                    // Don't include correct answers when fetching questions for students
                    // dto.setCorrectAnswers(question.getCorrectAnswers());
                    dto.setOptions(question.getOptions());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ExamDTO startExam(Long examId, Long studentId) {
        log.debug("Student {} starting exam: {}", studentId, examId);
        // Implementation depends on your exam attempt tracking
        // This would typically involve creating an exam attempt record
        return null;
    }

    @Override
    @Transactional
    public ExamDTO submitExam(Long examId, Long studentId, List<ExamQuestionDTO> answers) {
        log.debug("Student {} submitting exam: {} with {} answers", studentId, examId, answers.size());
        // Implementation depends on your exam submission and grading logic
        // This would typically involve saving answers and calculating scores
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResultDTO gradeExam(Long examId, Long studentId) {
        log.debug("Grading exam {} for student {}", examId, studentId);
        // Implementation depends on your grading logic
        // This would typically involve retrieving answers and calculating scores
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isStudentEligible(Long examId, Long studentId) {
        log.debug("Checking if student {} is eligible for exam {}", studentId, examId);
        // Implementation depends on your eligibility criteria
        // This would typically check prerequisites, enrollment, etc.
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasStudentTakenExam(Long examId, Long studentId) {
        log.debug("Checking if student {} has taken exam {}", studentId, examId);
        // Implementation depends on your exam attempt tracking
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public int getRemainingAttempts(Long examId, Long studentId) {
        log.debug("Getting remaining attempts for student {} on exam {}", studentId, examId);
        // Implementation depends on your exam attempt tracking
        return 1;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResultDTO> getExamResults(Long examId) {
        log.debug("Getting results for exam: {}", examId);
        // Implementation depends on your result tracking
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResultDTO getStudentResult(Long examId, Long studentId) {
        log.debug("Getting result for student {} on exam {}", studentId, examId);
        // Implementation depends on your result tracking
        return null;
    }
}
