package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long>, JpaSpecificationExecutor<Exam> {
    Optional<Exam> findByCode(String code);
    boolean existsByCode(String code);
    List<Exam> findByCourseId(Long courseId);
    List<Exam> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    List<Exam> findByCourseIdAndStartTimeBetween(Long courseId, LocalDateTime start, LocalDateTime end);
}
