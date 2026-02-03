package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "majors")
@Getter
@Setter
public class Major extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private AcademicProgram program;
    
    @OneToMany(mappedBy = "major", cascade = CascadeType.ALL)
    private Set<Course> courses = new HashSet<>();
    
    @OneToMany(mappedBy = "major")
    private Set<Student> students = new HashSet<>();
}
