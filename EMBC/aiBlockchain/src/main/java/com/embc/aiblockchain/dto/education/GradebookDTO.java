package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Gradebook;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GradebookDTO extends BaseDTO {
    private Long id;
    
    @NotNull(message = "Class ID is required")
    private Long classId;
    private String className;
    
    @NotNull(message = "Course ID is required")
    private Long courseId;
    private String courseName;
    private String courseCode;
    
    @NotNull(message = "Semester ID is required")
    private Long semesterId;
    private String semesterName;
    
    @NotNull(message = "Teacher ID is required")
    private Long teacherId;
    private String teacherName;
    
    private boolean isFinalized;
    private String finalizedBy;
    private String finalizedAt;
    
    private List<GradebookEntryDTO> entries;
    private List<StudentGradeSummaryDTO> studentSummaries;
    private Map<String, GradeStatisticsDTO> statistics;
    
    // For grade input
    private List<GradeInputDTO> gradeInputs;
    
    // For response only
    private Integer totalStudents;
    private Integer assignmentsCount;
    private String academicYear;
    
    @Data
    public static class GradeInputDTO {
        private Long studentId;
        private Long assignmentId;
        private Double score;
        private String grade;
        private String feedback;
    }
    
    @Data
    public static class StudentGradeSummaryDTO {
        private Long studentId;
        private String studentName;
        private String studentCode;
        private Double averageScore;
        private String finalGrade;
        private Integer rank;
        private Integer attendanceRate;
    }
    
    @Data
    public static class GradeStatisticsDTO {
        private Double average;
        private Double median;
        private Double highest;
        private Double lowest;
        private Integer totalStudents;
        private Integer passedCount;
        private Double passRate;
        private Map<String, Integer> gradeDistribution;
    }
}
