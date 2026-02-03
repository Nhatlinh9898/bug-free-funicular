package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Lecture;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LectureDTO extends BaseDTO {
    private Long id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    private String content;
    
    @NotNull(message = "Course ID is required")
    private Long courseId;
    private String courseName;
    private String courseCode;
    
    @NotNull(message = "Teacher ID is required")
    private Long teacherId;
    private String teacherName;
    
    @NotNull(message = "Schedule time is required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime scheduleTime;
    
    private Integer durationMinutes;
    private String meetingLink;
    private String status;
    
    private Set<LectureMaterialDTO> materials;
    private Set<LectureVideoDTO> videos;
    private Set<LectureAttendanceDTO> attendances;
    
    // For creation/update
    private Set<Long> materialIds;
    private Set<Long> videoIds;
    
    // For response only
    private Integer attendanceCount;
    private Integer totalStudents;
    private Boolean isRecorded = false;
    private String recordingUrl;
}
