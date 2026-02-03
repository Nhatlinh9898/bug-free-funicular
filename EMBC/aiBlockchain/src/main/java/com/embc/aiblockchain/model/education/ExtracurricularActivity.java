package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "extracurricular_activities")
@Getter
@Setter
public class ExtracurricularActivity extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false)
    private ActivityType activityType;
    
    @Enumerated(EnumType.STRING)
    private ActivityStatus status = ActivityStatus.UPCOMING;
    
    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;
    
    @Column(name = "end_date_time", nullable = false)
    private LocalDateTime endDateTime;
    
    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;
    
    private String location;
    private String address;
    private Double latitude;
    private Double longitude;
    
    @Column(name = "max_participants")
    private Integer maxParticipants;
    
    @Column(name = "min_participants")
    private Integer minParticipants = 1;
    
    @Column(name = "registration_fee", precision = 10, scale = 2)
    private BigDecimal registrationFee = BigDecimal.ZERO;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    private Club club;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id")
    private AcademicYear academicYear;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_id")
    private Semester semester;
    
    @ManyToMany
    @JoinTable(
        name = "activity_organizers",
        joinColumns = @JoinColumn(name = "activity_id"),
        inverseJoinColumns = @JoinColumn(name = "teacher_id")
    )
    private Set<Teacher> organizers = new HashSet<>();
    
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ActivitySchedule> schedules = new HashSet<>();
    
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ActivityDocument> documents = new HashSet<>();
    
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ActivityExpense> expenses = new HashSet<>();
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    @Column(columnDefinition = "TEXT")
    private String achievements;
    
    private boolean requiresApproval = false;
    private boolean requiresParentalConsent = false;
    private boolean isPublished = false;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "approved_by")
    private String approvedBy;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ActivityRegistration> registrations = new HashSet<>();
    
    public enum ActivityType {
        SPORTS, ARTS, MUSIC, DANCE, DRAMA, DEBATE, 
        SCIENCE, TECHNOLOGY, ROBOTICS, CHESS, QUIZ, 
        COMMUNITY_SERVICE, ENVIRONMENTAL, LEADERSHIP, 
        CULTURAL, LANGUAGE, OTHER
    }
    
    public enum ActivityStatus {
        DRAFT, PENDING_APPROVAL, UPCOMING, ONGOING, 
        COMPLETED, CANCELLED, POSTPONED
    }
}
