package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "enrollments")
@Getter
@Setter
public class Enrollment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;
    
    @Column(name = "completion_date")
    private LocalDate completionDate;
    
    private String status; // ENROLLED, IN_PROGRESS, COMPLETED, DROPPED, FAILED
    
    private Double grade;
    
    @Column(name = "letter_grade")
    private String letterGrade;
    
    private String comments;
}
