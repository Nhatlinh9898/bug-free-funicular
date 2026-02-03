package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.CourseScheduleDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.CourseScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/course-schedules")
public class CourseScheduleController {
    @Autowired
    private CourseScheduleService courseScheduleService;

    @PostMapping
    public ResponseEntity<CourseScheduleDTO> createCourseSchedule(@RequestBody CourseScheduleDTO scheduleDTO) {
        CourseScheduleDTO createdSchedule = courseScheduleService.createCourseSchedule(scheduleDTO);
        return new ResponseEntity<>(createdSchedule, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseScheduleDTO> getCourseScheduleById(@PathVariable Long id) {
        CourseScheduleDTO schedule = courseScheduleService.getCourseScheduleById(id);
        return ResponseEntity.ok(schedule);
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseScheduleDTO>> getCourseSchedulesByCourseId(@PathVariable Long courseId) {
        List<CourseScheduleDTO> schedules = courseScheduleService.getCourseSchedulesByCourseId(courseId);
        return ResponseEntity.ok(schedules);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseScheduleDTO> updateCourseSchedule(
            @PathVariable Long id,
            @RequestBody CourseScheduleDTO scheduleDTO) {
        CourseScheduleDTO updatedSchedule = courseScheduleService.updateCourseSchedule(id, scheduleDTO);
        return ResponseEntity.ok(updatedSchedule);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourseSchedule(@PathVariable Long id) {
        courseScheduleService.deleteCourseSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
