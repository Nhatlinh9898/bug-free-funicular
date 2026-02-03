package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {
    Optional<CourseSchedule> findByCourseId(Long courseId);
    List<CourseSchedule> findByInstructorId(Long instructorId);
    List<CourseSchedule> findByRoomId(Long roomId);
    List<CourseSchedule> findByScheduleDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<CourseSchedule> findByStatus(String status);
}
