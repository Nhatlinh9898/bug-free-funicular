package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.EmployeeLeave;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Employee leave response")
public class EmployeeLeaveResponse {
    
    @Schema(description = "Leave request ID", example = "1")
    private Long id;
    
    @Schema(description = "Leave request number", example = "LV-2023-001")
    private String leaveNumber;
    
    @Schema(description = "Employee ID")
    private Long employeeId;
    
    @Schema(description = "Employee name")
    private String employeeName;
    
    @Schema(description = "Employee code")
    private String employeeCode;
    
    @Schema(description = "Department ID")
    private Long departmentId;
    
    @Schema(description = "Department name")
    private String departmentName;
    
    @Schema(description = "Position ID")
    private Long positionId;
    
    @Schema(description = "Position title")
    private String positionTitle;
    
    @Schema(description = "Manager ID")
    private Long managerId;
    
    @Schema(description = "Manager name")
    private String managerName;
    
    // Leave details
    @Schema(description = "Type of leave")
    private String leaveType;
    
    @Schema(description = "Display name of the leave type")
    private String leaveTypeDisplayName;
    
    @Schema(description = "Start date of the leave")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @Schema(description = "Start time of the leave, if applicable")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;
    
    @Schema(description = "End date of the leave")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @Schema(description = "End time of the leave, if applicable")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;
    
    @Schema(description = "Whether this is a full day leave")
    private boolean fullDay;
    
    @Schema(description = "For half-day leaves, specifies which half")
    private String halfDayType;
    
    @Schema(description = "Number of days of leave (including fractions for half-days)")
    private Double daysRequested;
    
    @Schema(description = "Reason for the leave")
    private String reason;
    
    @Schema(description = "Contact information during leave")
    private String contactInfo;
    
    @Schema(description = "ID of the person to hand over responsibilities to, if any")
    private Long handoverToEmployeeId;
    
    @Schema(description = "Name of the person to hand over to")
    private String handoverToEmployeeName;
    
    @Schema(description = "Handover notes")
    private String handoverNotes;
    
    @Schema(description = "Whether this is an emergency leave")
    private boolean emergency;
    
    // Document and attachments
    @Schema(description = "Document URL, if any (e.g., medical certificate)")
    private String documentUrl;
    
    @Schema(description = "Document name, if any")
    private String documentName;
    
    @Schema(description = "Document size in bytes, if any")
    private Long documentSize;
    
    // Approval workflow
    @Schema(description = "Approval status")
    private String status;
    
    @Schema(description = "Display name of the status")
    private String statusDisplayName;
    
    @Schema(description = "ID of the approver")
    private Long approverId;
    
    @Schema(description = "Name of the approver")
    private String approverName;
    
    @Schema(description = "Approval/rejection comments")
    private String approvalComments;
    
    @Schema(description = "Date when the leave was approved/rejected")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate approvalDate;
    
    @Schema(description = "Time when the leave was approved/rejected")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime approvalTime;
    
    @Schema(description = "Whether to deduct from leave balance")
    private boolean deductFromBalance;
    
    @Schema(description = "Whether this is a paid leave")
    private boolean paidLeave;
    
    // Leave balance information
    @Schema(description = "Leave balance before this request")
    private Double balanceBefore;
    
    @Schema(description = "Leave balance after this request")
    private Double balanceAfter;
    
    @Schema(description = "Leave year this request belongs to")
    private Integer leaveYear;
    
    // Additional information
    @Schema(description = "Custom leave type name, if 'OTHER' was selected")
    private String customLeaveType;
    
    @Schema(description = "Project or client name, if applicable")
    private String projectOrClient;
    
    @Schema(description = "Whether a calendar event was created for this leave")
    private boolean calendarEventCreated;
    
    @Schema(description = "Calendar event ID, if created")
    private String calendarEventId;
    
    @Schema(description = "Additional notes or comments")
    private String notes;
    
    // Audit fields
    @Schema(description = "Date and time when the leave request was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the leave request was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Name of the user who created this leave request")
    private String createdBy;
    
    @Schema(description = "Name of the user who last updated this leave request")
    private String updatedBy;
    
    // Calculated fields
    @Schema(description = "Whether this leave request is in the past")
    private boolean pastLeave;
    
    @Schema(description = "Whether this leave request is currently active")
    private boolean currentLeave;
    
    @Schema(description = "Whether this leave request is in the future")
    private boolean futureLeave;
    
    @Schema(description = "Whether this leave request is pending approval")
    private boolean pendingApproval;
    
    @Schema(description = "Whether this leave request is approved")
    private boolean approved;
    
    @Schema(description = "Whether this leave request is rejected")
    private boolean rejected;
    
    @Schema(description = "Whether this leave request is cancelled")
    private boolean cancelled;
    
    @Schema(description = "Formatted date range (e.g., 'Jun 1 - Jun 3, 2023')")
    private String formattedDateRange;
    
    @Schema(description = "Formatted duration (e.g., '2.5 days' or 'Half day')")
    private String formattedDuration;
    
    @Schema(description = "Formatted status with color code for UI")
    private String statusBadgeClass;
    
    @Schema(description = "Formatted leave type with icon for UI")
    private String leaveTypeBadgeClass;
}
