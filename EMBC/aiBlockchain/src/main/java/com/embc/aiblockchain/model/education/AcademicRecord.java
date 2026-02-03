package com.embc.aiblockchain.model.education;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "academic_records")
public class AcademicRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(nullable = false)
    private String program;

    @Column(nullable = false)
    private String degree;

    @Column(nullable = false)
    private Double gpa;

    @Column(nullable = false)
    private Integer totalCredits;

    @Column(nullable = false)
    private Integer completedCredits;

    @Column(nullable = false)
    private AcademicStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
