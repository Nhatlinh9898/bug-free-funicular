package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teachers")
@Getter
@Setter
public class Teacher extends Person {
    @Column(name = "teacher_code", unique = true, nullable = false)
    private String teacherCode;
    
    @Column(name = "hire_date")
    private LocalDate hireDate;
    
    private String qualification;
    
    private String specialization;
    
    @OneToMany(mappedBy = "homeroomTeacher")
    private Set<Class> homeroomClasses = new HashSet<>();
    
    @ManyToMany
    @JoinTable(
        name = "teacher_courses",
        joinColumns = @JoinColumn(name = "teacher_id"),
        inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> courses = new HashSet<>();
    
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL)
    private Set<Exam> exams = new HashSet<>();
    
    @ManyToMany(mappedBy = "advisors")
    private Set<Club> clubsAdvised = new HashSet<>();
}
