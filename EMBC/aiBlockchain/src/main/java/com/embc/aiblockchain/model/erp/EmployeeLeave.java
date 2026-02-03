package com.embc.aiblockchain.model.erp;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * Đại diện cho đơn xin nghỉ phép của nhân viên
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "employee_leaves")
public class EmployeeLeave {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @EqualsAndHashCode.Exclude
    private Employee employee;
    
    @Column(name = "leave_code", nullable = false)
    private String leaveCode;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false)
    private LeaveType leaveType;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "number_of_days", nullable = false)
    private Double numberOfDays;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "leave_status", nullable = false)
    private LeaveStatus status = LeaveStatus.PENDING;
    
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;
    
    @Column(name = "reject_reason", columnDefinition = "TEXT")
    private String rejectReason;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    @EqualsAndHashCode.Exclude
    private Employee approvedBy;
    
    @Column(name = "approved_at")
    private java.time.LocalDateTime approvedAt;
    
    @Column(name = "is_paid_leave", nullable = false)
    private boolean paidLeave = true;
    
    @Column(name = "contact_number")
    private String contactNumber;
    
    @Column(name = "emergency_contact")
    private String emergencyContact;
    
    @Column(name = "hand_over_work_to")
    private String handOverWorkTo;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
    
    // Enums
    public enum LeaveType {
        ANNUAL_LEAVE,           // Nghỉ phép năm
        SICK_LEAVE,             // Nghỉ ốm
        MATERNITY_LEAVE,        // Nghỉ thai sản
        PATERNITY_LEAVE,        // Nghỉ thai sản cho chồng
        MARRIAGE_LEAVE,         // Nghỉ kết hôn
        BEREAVEMENT_LEAVE,      // Nghỉ việc riêng (tang gia)
        UNPAID_LEAVE,           // Nghỉ không lương
        STUDY_LEAVE,            // Nghỉ học tập, bồi dưỡng
        COMPASSIONATE_LEAVE,    // Nghỉ việc riêng (gia đình có việc riêng)
        OTHER                   // Lý do khác
    }
    
    public enum LeaveStatus {
        PENDING,        // Đang chờ duyệt
        APPROVED,       // Đã duyệt
        REJECTED,       // Từ chối
        CANCELLED       // Đã hủy
    }
}
