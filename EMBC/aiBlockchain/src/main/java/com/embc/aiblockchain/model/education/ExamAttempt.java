package com.embc.aiblockchain.model.education;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "exam_attempts")
public class ExamAttempt extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private LocalDateTime autoSubmitTime;
    private Double totalScore;
    private Double maxScore;
    private String status; // IN_PROGRESS, SUBMITTED, AUTO_SUBMITTED, GRADED
    
    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<QuestionResponse> responses = new HashSet<>();
    
    private String ipAddress;
    private String userAgent;
    private String deviceInfo;
    private boolean isProctored;
    private String proctoringData;
}
