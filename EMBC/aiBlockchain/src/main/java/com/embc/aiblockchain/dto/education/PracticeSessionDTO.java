package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class PracticeSessionDTO {
    private Long id;
    private String title;
    private String description;
    private String subject;
    private String difficulty; // EASY, MEDIUM, HARD
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer timeLimitMinutes;
    private Set<Long> participantIds;
    private Set<String> tags;
    private String sessionType; // INDIVIDUAL, GROUP
    private String status; // DRAFT, SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<Long> questionIds;
    private Integer maxParticipants;
    private String visibility; // PUBLIC, PRIVATE, INVITE_ONLY
    private String instructions;
    private Boolean isTimed;
    private Boolean allowReview;
    private Boolean showAnswers;
    private Boolean allowDiscussion;
    private String language;
    private String coverImageUrl;
    private String requirements;
    private String targetAudience;
    private String learningObjectives;
    private String resources;
    private String scheduleInfo;
    private String timeZone;
    private Boolean notificationsEnabled;
    private String sharingSettings;
    private String accessCode;
    private String feedbackType; // NONE, IMMEDIATE, DELAYED, MANUAL
    private String scoringMethod; // STANDARD, ADAPTIVE, MASTERY
    private Integer passingScore;
    private Integer maxAttempts;
    private String resultDisplay; // SCORE_ONLY, DETAILED, ANSWER_KEYS
    private String certificateTemplate;
    private Boolean isCertified;
    private Set<String> categories;
    private String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    private String sessionMode; // PRACTICE, TEST, EXAM, QUIZ
    private String deliveryMethod; // SELF_PACED, INSTRUCTOR_LED
    private String prerequisites;
    private String completionCriteria;
    private String reviewSettings;
    private String accessibilityOptions;
    private String integrationSettings;
    private String metadata;
}
