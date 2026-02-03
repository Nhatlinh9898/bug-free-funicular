package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.ExtracurricularActivity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtracurricularActivityDTO extends BaseDTO {
    private Long id;
    
    @NotBlank(message = "Activity name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Activity type is required")
    private ExtracurricularActivity.ActivityType activityType;
    
    private ExtracurricularActivity.ActivityStatus status = ExtracurricularActivity.ActivityStatus.DRAFT;
    
    @NotNull(message = "Start date/time is required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime startDateTime;
    
    @NotNull(message = "End date/time is required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime endDateTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime registrationDeadline;
    
    private String location;
    private String address;
    private Double latitude;
    private Double longitude;
    
    private Integer maxParticipants;
    private Integer minParticipants = 1;
    private Integer currentParticipants = 0;
    
    @DecimalMin(value = "0.00", message = "Registration fee must be 0 or greater")
    private BigDecimal registrationFee = BigDecimal.ZERO;
    
    private Long clubId;
    private String clubName;
    
    private Long academicYearId;
    private String academicYearName;
    
    private Long semesterId;
    private String semesterName;
    
    private Set<Long> organizerIds;
    private Set<TeacherDTO> organizers;
    
    private Set<ActivityScheduleDTO> schedules;
    private Set<ActivityDocumentDTO> documents;
    private Set<ActivityExpenseDTO> expenses;
    private Set<ActivityRegistrationDTO> registrations;
    
    private String requirements;
    private String achievements;
    
    private boolean requiresApproval = false;
    private boolean requiresParentalConsent = false;
    private boolean isPublished = false;
    
    private String createdBy;
    private String createdByName;
    private String approvedBy;
    private String approvedByName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approvedAt;
    
    // For file uploads
    private transient MultipartFile[] files;
    private transient String[] fileDescriptions;
    
    // For response only
    private Boolean isRegistered = false;
    private Boolean isOrganizer = false;
    private RegistrationStatus userRegistrationStatus;
    private Boolean canRegister = true;
    private String registrationMessage;
    
    // For filtering
    private LocalDateTime startDateFrom;
    private LocalDateTime startDateTo;
    private Boolean myActivitiesOnly = false;
    private Boolean organizedByMe = false;
    private Boolean registeredByMe = false;
    private Boolean requiresMyApproval = false;
    
    public enum RegistrationStatus {
        NOT_REGISTERED, PENDING_APPROVAL, APPROVED, REJECTED, CANCELLED, COMPLETED
    }
}
