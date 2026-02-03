package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class StudentFeedbackDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private CourseFeedbackDTO courseFeedback;
    private InstructorFeedbackDTO instructorFeedback;
    private ProgramFeedbackDTO programFeedback;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private String studentIdNumber;
    private String semester;
    private String academicYear;
    private String feedbackType;
    private String feedbackStatus;
    private LocalDateTime feedbackDate;
}

@Data
public class CourseFeedbackDTO {
    private Set<CourseFeedbackDetailDTO> courseFeedbacks;
    private Integer totalCourseFeedbacks;
    private Double averageScore;
    private String overallFeedback;
    private String strengths;
    private String areasForImprovement;
}

@Data
public class CourseFeedbackDetailDTO {
    private String courseId;
    private String courseTitle;
    private String instructor;
    private Double score;
    private String feedback;
    private String strengths;
    private String areasForImprovement;
    private String recommendations;
}

@Data
public class InstructorFeedbackDTO {
    private Set<InstructorFeedbackDetailDTO> instructorFeedbacks;
    private Integer totalInstructorFeedbacks;
    private Double averageScore;
    private String overallFeedback;
    private String strengths;
    private String areasForImprovement;
}

@Data
public class InstructorFeedbackDetailDTO {
    private String instructorId;
    private String instructorName;
    private String instructorTitle;
    private Double score;
    private String feedback;
    private String strengths;
    private String areasForImprovement;
    private String recommendations;
}

@Data
public class ProgramFeedbackDTO {
    private Set<ProgramFeedbackDetailDTO> programFeedbacks;
    private Integer totalProgramFeedbacks;
    private Double averageScore;
    private String overallFeedback;
    private String strengths;
    private String areasForImprovement;
}

@Data
public class ProgramFeedbackDetailDTO {
    private String programId;
    private String programName;
    private String programType;
    private Double score;
    private String feedback;
    private String strengths;
    private String areasForImprovement;
    private String recommendations;
}

@Data
public class MetadataDTO {
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private String externalId;
    private String externalSource;
    private String auditTrail;
    private String version;
    private String feedbackType;
    private String feedbackCategory;
    private String feedbackStatus;
}
