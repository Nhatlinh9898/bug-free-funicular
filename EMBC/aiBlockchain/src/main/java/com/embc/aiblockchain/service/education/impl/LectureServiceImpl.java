package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.LectureDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.LectureMapper;
import com.embc.aiblockchain.model.education.Lecture;
import com.embc.aiblockchain.repository.education.LectureRepository;
import com.embc.aiblockchain.service.education.LectureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LectureServiceImpl implements LectureService {

    private final LectureRepository lectureRepository;
    private final LectureMapper lectureMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<LectureDTO> findAll(Pageable pageable) {
        log.debug("Fetching all lectures with pagination: {}", pageable);
        return lectureRepository.findAll(pageable)
                .map(lectureMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public LectureDTO findById(Long id) {
        log.debug("Fetching lecture with id: {}", id);
        return lectureRepository.findById(id)
                .map(lectureMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", id));
    }

    @Override
    @Transactional
    public LectureDTO create(LectureDTO lectureDTO) {
        log.debug("Creating new lecture: {}", lectureDTO);
        Lecture lecture = lectureMapper.toEntity(lectureDTO);
        Lecture savedLecture = lectureRepository.save(lecture);
        log.info("Created lecture with id: {}", savedLecture.getId());
        return lectureMapper.toDto(savedLecture);
    }

    @Override
    @Transactional
    public LectureDTO update(Long id, LectureDTO lectureDTO) {
        log.debug("Updating lecture with id {}: {}", id, lectureDTO);
        Lecture existingLecture = lectureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", id));
        
        lectureMapper.updateFromDto(lectureDTO, existingLecture);
        Lecture updatedLecture = lectureRepository.save(existingLecture);
        log.info("Updated lecture with id: {}", id);
        return lectureMapper.toDto(updatedLecture);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug("Deleting lecture with id: {}", id);
        if (!lectureRepository.existsById(id)) {
            throw new ResourceNotFoundException("Lecture", "id", id);
        }
        lectureRepository.deleteById(id);
        log.info("Deleted lecture with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LectureDTO> findByCourseId(Long courseId, Pageable pageable) {
        log.debug("Fetching lectures by course id: {}, page: {}", courseId, pageable);
        return lectureRepository.findByCourseId(courseId, pageable)
                .map(lectureMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LectureDTO> findByTeacherId(Long teacherId, Pageable pageable) {
        log.debug("Fetching lectures by teacher id: {}, page: {}", teacherId, pageable);
        return lectureRepository.findByTeacherId(teacherId, pageable)
                .map(lectureMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LectureDTO> findUpcoming(Pageable pageable) {
        log.debug("Fetching upcoming lectures, page: {}", pageable);
        return lectureRepository.findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime.now(), pageable)
                .map(lectureMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LectureDTO> findCompleted(Pageable pageable) {
        log.debug("Fetching completed lectures, page: {}", pageable);
        return lectureRepository.findByEndTimeBeforeOrderByEndTimeDesc(LocalDateTime.now(), pageable)
                .map(lectureMapper::toDto);
    }

    @Override
    @Transactional
    public void recordAttendance(Long lectureId, Long studentId, boolean present) {
        log.debug("Recording attendance for lecture: {}, student: {}, present: {}", lectureId, studentId, present);
        // Implementation depends on your attendance tracking mechanism
        // This would typically involve an attendance repository or service
    }

    @Override
    @Transactional
    public void recordBatchAttendance(Long lectureId, List<Long> studentIds, boolean present) {
        log.debug("Recording batch attendance for lecture: {}, students: {}, present: {}", 
                 lectureId, studentIds.size(), present);
        // Batch attendance implementation
    }

    @Override
    @Transactional
    public void startLecture(Long lectureId) {
        log.debug("Starting lecture with id: {}", lectureId);
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));
        
        lecture.setStatus("IN_PROGRESS");
        lecture.setActualStartTime(LocalDateTime.now());
        lectureRepository.save(lecture);
        log.info("Started lecture with id: {}", lectureId);
    }

    @Override
    @Transactional
    public void endLecture(Long lectureId) {
        log.debug("Ending lecture with id: {}", lectureId);
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));
        
        lecture.setStatus("COMPLETED");
        lecture.setActualEndTime(LocalDateTime.now());
        lectureRepository.save(lecture);
        log.info("Ended lecture with id: {}", lectureId);
    }

    @Override
    @Transactional
    public void cancelLecture(Long lectureId, String reason) {
        log.debug("Cancelling lecture with id: {}, reason: {}", lectureId, reason);
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));
        
        lecture.setStatus("CANCELLED");
        lecture.setCancellationReason(reason);
        lectureRepository.save(lecture);
        log.info("Cancelled lecture with id: {}", lectureId);
    }

    @Override
    @Transactional
    public void rescheduleLecture(Long lectureId, LocalDateTime newDateTime) {
        log.debug("Rescheduling lecture with id: {}, new time: {}", lectureId, newDateTime);
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));
        
        // Calculate duration to maintain the same length
        long durationMinutes = java.time.Duration.between(lecture.getStartTime(), lecture.getEndTime()).toMinutes();
        LocalDateTime newEndTime = newDateTime.plusMinutes(durationMinutes);
        
        lecture.setStartTime(newDateTime);
        lecture.setEndTime(newEndTime);
        lecture.setStatus("RESCHEDULED");
        lectureRepository.save(lecture);
        log.info("Rescheduled lecture with id: {} to {}", lectureId, newDateTime);
    }
}
