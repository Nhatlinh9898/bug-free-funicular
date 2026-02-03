package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "academic_programs")
@Getter
@Setter
public class AcademicProgram extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "education_level_id", nullable = false)
    private EducationLevel educationLevel;
    
    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL)
    private Set<Major> majors = new HashSet<>();
    
    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL)
    private Set<Course> courses = new HashSet<>();
}
