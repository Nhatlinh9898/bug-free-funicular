package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.EmployeeLeave;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "Employee leave request creation/update")
public class EmployeeLeaveRequest {
    
    @NotNull(message = "Employee ID is required")
    @Schema(description = "ID of the employee requesting leave", example = "1")
    private Long employeeId;
    
    @NotBlank(message = "Leave type is required")
    @Schema(description = "Type of leave", example = "ANNUAL_LEAVE")
    private String leaveType;
    
    @NotNull(message = "Start date is required")
    @Schema(description = "Start date of the leave", example = "2023-06-01")
    private LocalDate startDate;
    
    @Schema(description = "Start time of the leave, if applicable", example = "09:00")
    private LocalTime startTime;
    
    @NotNull(message = "End date is required")
    @Schema(description = "End date of the leave", example = "2023-06-03")
    private LocalDate endDate;
    
    @Schema(description = "End time of the leave, if applicable", example = "17:00")
    private LocalTime endTime;
    
    @Schema(description = "Whether this is a full day leave (if false, it's a half-day leave)", example = "true")
    private boolean fullDay = true;
    
    @Schema(description = "For half-day leaves, specify if it's the first or second half of the day", 
            example = "FIRST_HALF", allowableValues = {"FIRST_HALF", "SECOND_HALF"})
    private String halfDayType;
    
    @Schema(description = "Number of days of leave (including fractions for half-days)", example = "2.5")
    private Double daysRequested;
    
    @NotBlank(message = "Reason is required")
    @Size(max = 1000, message = "Reason must not exceed 1000 characters")
    @Schema(description = "Reason for the leave")
    private String reason;
    
    @Schema(description = "Contact information during leave")
    private String contactInfo;
    
    @Schema(description = "ID of the person to hand over responsibilities to, if any")
    private Long handoverToEmployeeId;
    
    @Schema(description = "Handover notes")
    private String handoverNotes;
    
    @Schema(description = "Whether this is an emergency leave", example = "false")
    private boolean emergency = false;
    
    @Schema(description = "Whether to notify manager about this leave request", example = "true")
    private boolean notifyManager = true;
    
    @Schema(description = "Whether to notify HR about this leave request", example = "true")
    private boolean notifyHr = true;
    
    @Schema(description = "Whether to notify team members about this leave request", example = "true")
    private boolean notifyTeam = true;
    
    @Schema(description = "Document URL, if any (e.g., medical certificate)")
    private String documentUrl;
    
    @Schema(description = "Additional notes or comments")
    private String notes;
    
    // For approval workflow
    @Schema(description = "ID of the approver, if known")
    private Long approverId;
    
    @Schema(description = "Approval status (default: PENDING)", example = "PENDING", 
            allowableValues = {"PENDING", "APPROVED", "REJECTED", "CANCELLED"})
    private String status = "PENDING";
    
    @Schema(description = "Approval/rejection comments")
    private String approvalComments;
    
    @Schema(description = "Date when the leave was approved/rejected")
    private LocalDate approvalDate;
    
    @Schema(description = "Whether to automatically deduct from leave balance", example = "true")
    private boolean deductFromBalance = true;
    
    @Schema(description = "Whether this is a paid leave", example = "true")
    private boolean paidLeave = true;
    
    @Schema(description = "Custom leave type name, if 'OTHER' is selected")
    private String customLeaveType;
    
    @Schema(description = "Project or client name, if applicable")
    private String projectOrClient;
    
    @Schema(description = "Whether to create a calendar event for this leave", example = "true")
    private boolean createCalendarEvent = true;
}
