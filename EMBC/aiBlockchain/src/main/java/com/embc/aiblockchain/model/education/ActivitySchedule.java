package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "activity_schedules")
public class ActivitySchedule extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private ExtracurricularActivity activity;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    private String location;
    
    @Column(name = "is_recurring")
    private boolean isRecurring = true;
    
    @Column(name = "recurrence_pattern")
    private String recurrencePattern; // e.g., "WEEKLY", "BIWEEKLY", "MONTHLY"
    
    @Column(name = "specific_dates")
    private String specificDates; // Comma-separated dates for non-recurring events
    
    @Column(columnDefinition = "TEXT")
    private String notes;
}
