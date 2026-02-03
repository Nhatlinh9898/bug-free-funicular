package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicResourceDownload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicResourceDownloadRepository extends JpaRepository<AcademicResourceDownload, Long> {
    Optional<AcademicResourceDownload> findByStudentIdAndResourceId(Long studentId, Long resourceId);
    List<AcademicResourceDownload> findByResourceId(Long resourceId);
    List<AcademicResourceDownload> findByStudentId(Long studentId);
    List<AcademicResourceDownload> findByDownloadDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicResourceDownload> findByStatus(String status);
}
