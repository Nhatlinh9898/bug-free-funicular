package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Gradebook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradebookRepository extends JpaRepository<Gradebook, Long>, JpaSpecificationExecutor<Gradebook> {
    Optional<Gradebook> findByClassInfoIdAndCourseIdAndSemesterId(Long classId, Long courseId, Long semesterId);
    List<Gradebook> findByClassInfoId(Long classId);
    List<Gradebook> findByCourseId(Long courseId);
    List<Gradebook> findBySemesterId(Long semesterId);
    List<Gradebook> findByTeacherId(Long teacherId);
    boolean existsByClassInfoIdAndCourseIdAndSemesterId(Long classId, Long courseId, Long semesterId);
}
