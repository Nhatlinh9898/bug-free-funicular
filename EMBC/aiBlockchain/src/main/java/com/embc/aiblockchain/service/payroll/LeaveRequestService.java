package com.embc.aiblockchain.service.payroll;

import com.embc.aiblockchain.dto.payroll.LeaveRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface LeaveRequestService {
    
    LeaveRequestDTO createLeaveRequest(LeaveRequestDTO leaveRequestDTO, Long employeeId);
    
    LeaveRequestDTO updateLeaveRequest(Long id, LeaveRequestDTO leaveRequestDTO, Long updatedBy);
    
    LeaveRequestDTO getLeaveRequestById(Long id, Long employeeId);
    
    Page<LeaveRequestDTO> getEmployeeLeaveRequests(
        Long employeeId, 
        LocalDate startDate, 
        LocalDate endDate, 
        String status,
        String leaveType,
        Pageable pageable
    );
    
    Page<LeaveRequestDTO> getDepartmentLeaveRequests(
        Long departmentId,
        String status,
        Pageable pageable
    );
    
    LeaveRequestDTO approveLeaveRequest(Long id, String comment, Long approvedBy);
    
    LeaveRequestDTO rejectLeaveRequest(Long id, String comment, Long rejectedBy);
    
    void cancelLeaveRequest(Long id, Long employeeId);
    
    int getRemainingLeaveDays(Long employeeId, String leaveType, int year);
    
    byte[] exportLeaveReport(
        Long employeeId,
        Long departmentId,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        String leaveType
    );
}
