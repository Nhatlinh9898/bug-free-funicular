package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for Exam Results.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Comprehensive exam results including statistics and performance data")
public class ExamResultDTO extends BaseDTO {
    
    @Schema(
        description = "ID of the exam",
        example = "1",
        required = true
    )
    private Long examId;
    
    @Schema(
        description = "Name of the exam (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String examName;
    
    @Schema(
        description = "ID of the student (if individual result)",
        example = "42"
    )
    private Long studentId;
    
    @Schema(
        description = "Name of the student (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String studentName;
    
    @Schema(
        description = "Class/Section ID (if class result)",
        example = "101"
    )
    private Long classId;
    
    @Schema(
        description = "Class/Section name (read-only)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private String className;
    
    @Schema(
        description = "ID of the exam attempt (if individual result)",
        example = "5"
    )
    private Long attemptId;
    
    @Schema(
        description = "Date and time when the exam was taken",
        type = "string",
        format = "date-time"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime takenAt;
    
    @Schema(
        description = "Total points possible",
        example = "100.0"
    )
    private Double totalPointsPossible;
    
    @Schema(
        description = "Total points earned",
        example = "85.5"
    )
    private Double totalPointsEarned;
    
    @Schema(
        description = "Score as a percentage",
        example = "85.5",
        maximum = "100.0"
    )
    private Double scorePercentage;
    
    @Schema(
        description = "Whether the exam was passed",
        example = "true"
    )
    private Boolean passed;
    
    @Schema(
        description = "Passing score percentage",
        example = "60.0"
    )
    private Double passingScore;
    
    @Schema(
        description = "Time spent on the exam in seconds",
        example = "5400"
    )
    private Integer timeSpentSeconds;
    
    @Schema(
        description = "Time limit in seconds (if timed)",
        example = "7200"
    )
    private Integer timeLimitSeconds;
    
    @Schema(
        description = "Percentage of time used (0-100)",
        example = "75.0"
    )
    private Double timeUsagePercentage;
    
    @Schema(
        description = "Number of questions in the exam",
        example = "50"
    )
    private Integer totalQuestions;
    
    @Schema(
        description = "Number of questions answered correctly",
        example = "43"
    )
    private Integer correctAnswers;
    
    @Schema(
        description = "Number of questions answered incorrectly",
        example = "7"
    )
    private Integer incorrectAnswers;
    
    @Schema(
        description = "Number of questions not answered",
        example = "0"
    )
    private Integer unansweredQuestions;
    
    @Schema(
        description = "Percentage of questions answered correctly",
        example = "86.0"
    )
    private Double accuracyPercentage;
    
    @Schema(
        description = "Average score across all students (for class/group results)",
        example = "72.5"
    )
    private Double averageScore;
    
    @Schema(
        description = "Highest score in the class/group",
        example = "98.0"
    )
    private Double highestScore;
    
    @Schema(
        description = "Lowest score in the class/group",
        example = "45.0"
    )
    private Double lowestScore;
    
    @Schema(
        description = "Median score in the class/group",
        example = "74.0"
    )
    private Double medianScore;
    
    @Schema(
        description = "Standard deviation of scores (for class/group results)",
        example = "12.3"
    )
    private Double standardDeviation;
    
    @Schema(
        description = "Percentile rank (for individual results)",
        example = "85.5"
    )
    private Double percentileRank;
    
    @Schema(
        description = "Grade/Letter grade (if applicable)",
        example = "B+"
    )
    private String grade;
    
    @Schema(
        description = "GPA (if applicable)",
        example = "3.3"
    )
    private Double gpa;
    
    @Schema(
        description = "Rank in class (for individual results)",
        example = "5"
    )
    private Integer rank;
    
    @Schema(
        description = "Total number of students who took the exam (for class results)",
        example = "30"
    )
    private Integer totalStudents;
    
    @Schema(
        description = "Number of students who passed the exam",
        example = "24"
    )
    private Integer passedCount;
    
    @Schema(
        description = "Number of students who failed the exam",
        example = "6"
    )
    private Integer failedCount;
    
    @Schema(
        description = "Pass rate percentage",
        example = "80.0"
    )
    private Double passRate;
    
    @Schema(
        description = "Performance by question category"
    )
    private Map<String, CategoryPerformanceDTO> categoryPerformance;
    
    @Schema(
        description = "Performance by question difficulty level"
    )
    private Map<String, Double> difficultyPerformance;
    
    @ArraySchema(
        arraySchema = @Schema(description = "Detailed results for each question"),
        schema = @Schema(implementation = QuestionResultDTO.class)
    )
    private List<QuestionResultDTO> questionResults;
    
    @Schema(
        description = "Feedback or comments from the instructor"
    )
    private String instructorFeedback;
    
    @Schema(
        description = "Whether the results have been reviewed by an instructor",
        example = "false"
    )
    private boolean reviewed = false;
    
    @Schema(
        description = "Date and time when the results were generated",
        type = "string",
        format = "date-time"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime generatedAt = LocalDateTime.now();
    
    @Schema(
        description = "Additional metadata about the results"
    )
    private Map<String, Object> metadata;
}
