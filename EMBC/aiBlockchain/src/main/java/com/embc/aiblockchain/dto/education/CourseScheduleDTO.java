package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class CourseScheduleDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private ScheduleInfoDTO schedule;
    private InstructorInfoDTO instructor;
    private RoomInfoDTO room;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long courseId;
    private String courseTitle;
    private String courseCode;
    private String semester;
    private String academicYear;
    private String status;
    private String type;
    private Integer credits;
    private String department;
    private String program;
}

@Data
public class ScheduleInfoDTO {
    private List<SessionDTO> sessions;
    private Set<String> daysOfWeek;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private String frequency;
    private String pattern;
    private Integer maxCapacity;
    private Integer enrolledCount;
    private String status;
}

@Data
public class SessionDTO {
    private Long sessionId;
    private LocalDateTime sessionDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String type;
    private String format;
    private String status;
    private Integer durationMinutes;
    private Integer enrolledCount;
    private Integer maxCapacity;
}

@Data
public class InstructorInfoDTO {
    private Long instructorId;
    private String instructorName;
    private String instructorEmail;
    private String instructorDepartment;
    private String instructorTitle;
    private String instructorOffice;
    private String instructorOfficeHours;
    private String instructorContact;
}

@Data
public class RoomInfoDTO {
    private String roomId;
    private String roomName;
    private String building;
    private String floor;
    private Integer capacity;
    private String type;
    private String equipment;
    private String facilities;
    private String layout;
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
    private String scheduleCode;
    private String scheduleType;
    private String scheduleFormat;
}
