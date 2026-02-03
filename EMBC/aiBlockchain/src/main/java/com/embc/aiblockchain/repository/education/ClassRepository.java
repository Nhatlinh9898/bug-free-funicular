package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<Class, Long>, JpaSpecificationExecutor<Class> {
    List<Class> findByEducationLevelId(Long educationLevelId);
    List<Class> findByHomeroomTeacherId(Long teacherId);
    boolean existsByCode(String code);
}
