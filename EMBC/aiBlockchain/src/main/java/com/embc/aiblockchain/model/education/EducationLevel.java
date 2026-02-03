package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "education_levels")
@Getter
@Setter
public class EducationLevel extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "min_age")
    private Integer minAge;
    
    @Column(name = "max_age")
    private Integer maxAge;
    
    @OneToMany(mappedBy = "educationLevel", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AcademicProgram> programs = new HashSet<>();
    
    @OneToMany(mappedBy = "educationLevel", cascade = CascadeType.ALL)
    private Set<Class> classes = new HashSet<>();
}
