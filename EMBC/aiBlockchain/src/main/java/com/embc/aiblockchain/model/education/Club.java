package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "clubs")
@Getter
@Setter
public class Club extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "establishment_date")
    private LocalDate establishmentDate;
    
    @ManyToMany
    @JoinTable(
        name = "club_members",
        joinColumns = @JoinColumn(name = "club_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private Set<Student> members = new HashSet<>();
    
    @ManyToMany
    @JoinTable(
        name = "club_advisors",
        joinColumns = @JoinColumn(name = "club_id"),
        inverseJoinColumns = @JoinColumn(name = "teacher_id")
    )
    private Set<Teacher> advisors = new HashSet<>();
    
    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL)
    private Set<ExtracurricularActivity> activities = new HashSet<>();
}
