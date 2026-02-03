package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {
    Optional<Course> findByCode(String code);
    boolean existsByCode(String code);
    Page<Course> findByProgramId(Long programId, Pageable pageable);
    Page<Course> findByMajorId(Long majorId, Pageable pageable);
    List<Course> findByProgramId(Long programId);
    List<Course> findByMajorId(Long majorId);
}
