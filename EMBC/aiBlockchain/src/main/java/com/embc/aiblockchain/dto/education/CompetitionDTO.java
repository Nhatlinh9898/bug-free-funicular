package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class CompetitionDTO {
    private Long id;
    private String title;
    private String description;
    private String subject;
    private String competitionType; // QUIZ, CODING, DEBATE, ESSAY, PROJECT
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxParticipants;
    private Integer minParticipants;
    private String status; // DRAFT, UPCOMING, REGISTRATION_OPEN, IN_PROGRESS, COMPLETED, CANCELLED
    private String rules;
    private String prizes;
    private String eligibilityCriteria;
    private String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    private Set<String> tags;
    private String coverImageUrl;
    private String organizer;
    private String contactEmail;
    private String website;
    private String timeZone;
    private String visibility; // PUBLIC, PRIVATE, INVITE_ONLY
    private String accessCode;
    private String entryFeeType; // FREE, PAID
    private Double entryFeeAmount;
    private String currency;
    private String paymentMethods;
    private String refundPolicy;
    private String judgingCriteria;
    private String scoringSystem;
    private String prizesDetails;
    private String termsAndConditions;
    private String privacyPolicy;
    private String codeOfConduct;
    private String resources;
    private String faq;
    private String socialMediaLinks;
    private String hashtag;
    private Boolean isTeamCompetition;
    private Integer maxTeamSize;
    private Integer minTeamSize;
    private String teamFormationRules;
    private String submissionGuidelines;
    private String submissionFormat;
    private String submissionDeadline;
    private String lateSubmissionPolicy;
    private String judgingProcess;
    private String judges;
    private String schedule;
    private String technicalRequirements;
    private String participationCertificate;
    private String winnerAnnouncementDate;
    private String prizeDistribution;
    private String feedbackProcess;
    private String copyrightPolicy;
    private String intellectualPropertyRights;
    private String dataUsagePolicy;
    private String cancellationPolicy;
    private String disclaimer;
    private String contactInformation;
    private String supportEmail;
    private String supportPhone;
    private String supportHours;
    private String timeLimit;
    private String tieBreakerRules;
    private String language;
    private String targetAudience;
    private String learningObjectives;
    private String prerequisites;
    private String skillLevelRequired;
    private String equipmentRequired;
    private String internetRequirement;
    private String softwareRequirements;
    private String hardwareRequirements;
    private String accessibilityOptions;
    private String recordingPolicy;
    private String photoRelease;
    private String codeOfEthics;
    private String antiCheatingPolicy;
    private String appealsProcess;
    private String resultsPublication;
    private String winnerObligations;
    private String taxImplications;
    private String additionalTerms;
    private String metadata;
}
