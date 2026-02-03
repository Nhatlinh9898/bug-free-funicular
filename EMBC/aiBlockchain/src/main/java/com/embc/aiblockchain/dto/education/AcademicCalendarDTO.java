package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class AcademicCalendarDTO {
    private Long id;
    private BasicInfoDTO basicInfo;
    private AcademicYearDTO academicYear;
    private TermDTO term;
    private EventDTO event;
    private MetadataDTO metadata;
}

@Data
public class BasicInfoDTO {
    private String calendarCode;
    private String calendarName;
    private String calendarType;
    private String academicYear;
    private String semester;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}

@Data
public class AcademicYearDTO {
    private String year;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Set<String> semesters;
    private Set<String> terms;
    private Set<String> sessions;
}

@Data
public class TermDTO {
    private String termCode;
    private String termName;
    private String termType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer durationWeeks;
    private Set<SessionDTO> sessions;
}

@Data
public class SessionDTO {
    private String sessionCode;
    private String sessionName;
    private String sessionType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer durationWeeks;
    private Set<String> events;
}

@Data
public class EventDTO {
    private String eventCode;
    private String eventName;
    private String eventType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String description;
    private String location;
    private String category;
    private String status;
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
    private String calendarType;
    private String calendarFormat;
    private String calendarStatus;
}
