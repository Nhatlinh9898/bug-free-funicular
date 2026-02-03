package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class AttendanceDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AttendanceStatusDTO status;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseTitle;
    private Long sessionId;
    private String sessionTitle;
    private LocalDateTime sessionDate;
    private String sessionType;
    private String status;
    private String semester;
    private String academicYear;
}

@Data
public class AttendanceStatusDTO {
    private String status;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private Integer durationMinutes;
    private String reasonForAbsence;
    private String reasonForLate;
    private String instructorNotes;
    private String studentNotes;
    private String statusUpdatedBy;
    private LocalDateTime statusUpdatedDate;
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
    private String sessionCode;
    private String sessionLocation;
    private String sessionFormat;
}
