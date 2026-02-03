package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicCalendarRepository extends JpaRepository<AcademicCalendar, Long> {
    Optional<AcademicCalendar> findByAcademicYear(String academicYear);
    List<AcademicCalendar> findByTerm(String term);
    List<AcademicCalendar> findByEventType(String eventType);
    List<AcademicCalendar> findByStartDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicCalendar> findByStatus(String status);
}
