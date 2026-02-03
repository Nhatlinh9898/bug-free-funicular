package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.CourseScheduleDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.CourseScheduleMapper;
import com.embc.aiblockchain.model.education.CourseSchedule;
import com.embc.aiblockchain.repository.education.CourseScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseScheduleService {
    @Autowired
    private CourseScheduleRepository courseScheduleRepository;

    @Autowired
    private CourseScheduleMapper courseScheduleMapper;

    @Transactional
    public CourseScheduleDTO createCourseSchedule(CourseScheduleDTO scheduleDTO) {
        CourseSchedule schedule = courseScheduleMapper.toEntity(scheduleDTO);
        CourseSchedule savedSchedule = courseScheduleRepository.save(schedule);
        return courseScheduleMapper.toDto(savedSchedule);
    }

    @Transactional(readOnly = true)
    public CourseScheduleDTO getCourseScheduleById(Long id) {
        return courseScheduleRepository.findById(id)
                .map(courseScheduleMapper::toDto)
                .orElseThrow(() -> new EducationException("Course schedule not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<CourseScheduleDTO> getCourseSchedulesByCourseId(Long courseId) {
        return courseScheduleRepository.findByCourseId(courseId)
                .map(courseScheduleMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseScheduleDTO updateCourseSchedule(Long id, CourseScheduleDTO scheduleDTO) {
        CourseSchedule existingSchedule = courseScheduleRepository.findById(id)
                .orElseThrow(() -> new EducationException("Course schedule not found", HttpStatus.NOT_FOUND));

        CourseSchedule updatedSchedule = courseScheduleMapper.toEntity(scheduleDTO);
        updatedSchedule.setId(id);
        
        CourseSchedule savedSchedule = courseScheduleRepository.save(updatedSchedule);
        return courseScheduleMapper.toDto(savedSchedule);
    }

    @Transactional
    public void deleteCourseSchedule(Long id) {
        if (!courseScheduleRepository.existsById(id)) {
            throw new EducationException("Course schedule not found", HttpStatus.NOT_FOUND);
        }
        courseScheduleRepository.deleteById(id);
    }
}
