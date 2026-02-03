package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Lecture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LectureRepository extends JpaRepository<Lecture, Long>, JpaSpecificationExecutor<Lecture> {
    List<Lecture> findByCourseId(Long courseId);
    List<Lecture> findByTeacherId(Long teacherId);
    List<Lecture> findByScheduleTimeBetween(LocalDateTime start, LocalDateTime end);
    List<Lecture> findByCourseIdAndScheduleTimeBetween(Long courseId, LocalDateTime start, LocalDateTime end);
}
