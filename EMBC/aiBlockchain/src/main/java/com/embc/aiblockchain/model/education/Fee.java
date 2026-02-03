package com.embc.aiblockchain.model.education;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "fees")
public class Fee extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(nullable = false)
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    private FeeType feeType;
    
    @Enumerated(EnumType.STRING)
    private FeeFrequency frequency;
    
    private LocalDate dueDate;
    private LocalDate startDate;
    private LocalDate endDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id")
    private AcademicYear academicYear;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private Class classInfo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;
    
    @OneToMany(mappedBy = "fee", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Payment> payments = new HashSet<>();
    
    private boolean isActive = true;
    private boolean isRequired = true;
    
    public enum FeeType {
        TUITION, REGISTRATION, EXAM, LIBRARY, 
        TRANSPORTATION, UNIFORM, EXTRACURRICULAR, OTHER
    }
    
    public enum FeeFrequency {
        ONE_TIME, MONTHLY, QUARTERLY, SEMESTER, ANNUAL
    }
}
