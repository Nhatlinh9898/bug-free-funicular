package com.embc.aiblockchain.repository.work;

import com.embc.aiblockchain.model.work.WorkReport;
import com.embc.aiblockchain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WorkReportRepository extends JpaRepository<WorkReport, Long>, JpaSpecificationExecutor<WorkReport> {
    Page<WorkReport> findByCreatedBy(User user, Pageable pageable);
    Page<WorkReport> findByAssignedTo(User user, Pageable pageable);
    List<WorkReport> findByDueDateBetween(LocalDateTime start, LocalDateTime end);
    Long countByCreatedByAndStatus(User user, WorkReport.ReportStatus status);
}
