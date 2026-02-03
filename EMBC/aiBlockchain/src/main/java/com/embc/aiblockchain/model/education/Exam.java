package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "exams")
@Getter
@Setter
public class Exam extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "exam_date")
    private LocalDateTime examDate;
    
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;
    
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL)
    private Set<ExamResult> results = new HashSet<>();
}
