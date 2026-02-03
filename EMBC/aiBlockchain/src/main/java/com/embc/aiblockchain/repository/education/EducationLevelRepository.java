package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.EducationLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EducationLevelRepository extends JpaRepository<EducationLevel, Long> {
    Optional<EducationLevel> findByCode(String code);
    boolean existsByCode(String code);
    boolean existsByName(String name);
}
