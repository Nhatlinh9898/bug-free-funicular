package com.embc.aiblockchain.service.payroll.impl;

import com.embc.aiblockchain.dto.payroll.LeaveRequestDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.PayrollMapper;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.payroll.LeaveRequest;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.payroll.LeaveRequestRepository;
import com.embc.aiblockchain.service.payroll.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;
    private final PayrollMapper payrollMapper;

    @Override
    @Transactional
    public LeaveRequestDTO createLeaveRequest(LeaveRequestDTO leaveRequestDTO, Long employeeId) {
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        // Validate leave dates
        validateLeaveDates(leaveRequestDTO.getStartDate(), leaveRequestDTO.getEndDate());
        
        // Check for overlapping leave requests
        checkForOverlappingLeaves(employeeId, leaveRequestDTO.getStartDate(), leaveRequestDTO.getEndDate());
        
        // Calculate number of leave days
        long leaveDays = ChronoUnit.DAYS.between(
            leaveRequestDTO.getStartDate(), 
            leaveRequestDTO.getEndDate()
        ) + 1; // +1 to include both start and end dates
        
        // Check if employee has enough leave balance
        int remainingDays = getRemainingLeaveDays(employeeId, leaveRequestDTO.getLeaveType(), LocalDate.now().getYear());
        if (leaveDays > remainingDays) {
            throw new IllegalStateException("Insufficient leave balance. Remaining: " + remainingDays);
        }
        
        LeaveRequest leaveRequest = payrollMapper.toLeaveRequest(leaveRequestDTO);
        leaveRequest.setEmployee(employee);
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.PENDING);
        leaveRequest.setNumberOfDays((int) leaveDays);
        
        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        log.info("Leave request created for employee {}: {}", employeeId, saved.getId());
        
        return payrollMapper.toLeaveRequestDTO(saved);
    }

    @Override
    @Transactional
    public LeaveRequestDTO updateLeaveRequest(Long id, LeaveRequestDTO leaveRequestDTO, Long updatedBy) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        
        // Only allow updates by the requester or HR/Admin
        if (!leaveRequest.getEmployee().getId().equals(updatedBy)) {
            boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(updatedBy, 
                List.of("ROLE_HR", "ROLE_ADMIN"));
                
            if (!isHrOrAdmin) {
                throw new SecurityException("Not authorized to update this leave request");
            }
        }
        
        // Cannot update approved/rejected/cancelled leaves
        if (leaveRequest.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new IllegalStateException("Cannot update a " + leaveRequest.getStatus() + " leave request");
        }
        
        // Validate leave dates
        validateLeaveDates(leaveRequestDTO.getStartDate(), leaveRequestDTO.getEndDate());
        
        // Check for overlapping leave requests (excluding current one)
        checkForOverlappingLeaves(leaveRequest.getEmployee().getId(), 
            leaveRequestDTO.getStartDate(), 
            leaveRequestDTO.getEndDate(), 
            id);
        
        // Update leave request
        leaveRequest.setLeaveType(LeaveRequest.LeaveType.valueOf(leaveRequestDTO.getLeaveType()));
        leaveRequest.setStartDate(leaveRequestDTO.getStartDate());
        leaveRequest.setEndDate(leaveRequestDTO.getEndDate());
        leaveRequest.setReason(leaveRequestDTO.getReason());
        
        // Recalculate number of leave days
        long leaveDays = ChronoUnit.DAYS.between(
            leaveRequestDTO.getStartDate(), 
            leaveRequestDTO.getEndDate()
        ) + 1;
        leaveRequest.setNumberOfDays((int) leaveDays);
        
        LeaveRequest updated = leaveRequestRepository.save(leaveRequest);
        log.info("Leave request {} updated by user {}", id, updatedBy);
        
        return payrollMapper.toLeaveRequestDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveRequestDTO getLeaveRequestById(Long id, Long employeeId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        
        // Only allow access by the requester, their manager, or HR/Admin
        if (!leaveRequest.getEmployee().getId().equals(employeeId)) {
            boolean isManager = userRepository.existsByIdAndManagedUsers_Id(employeeId, leaveRequest.getEmployee().getId());
            boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(employeeId, 
                List.of("ROLE_HR", "ROLE_ADMIN"));
                
            if (!isManager && !isHrOrAdmin) {
                throw new SecurityException("Not authorized to access this leave request");
            }
        }
        
        return payrollMapper.toLeaveRequestDTO(leaveRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveRequestDTO> getEmployeeLeaveRequests(
        Long employeeId, 
        LocalDate startDate, 
        LocalDate endDate, 
        String status,
        String leaveType,
        Pageable pageable
    ) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(6); // Default to last 6 months
        }
        
        if (endDate == null) {
            endDate = LocalDate.now().plusMonths(6); // Default to next 6 months
        }
        
        return leaveRequestRepository.findWithFilters(
            employeeId, 
            startDate, 
            endDate, 
            status,
            leaveType,
            pageable
        ).map(payrollMapper::toLeaveRequestDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveRequestDTO> getDepartmentLeaveRequests(
        Long departmentId,
        String status,
        Pageable pageable
    ) {
        return leaveRequestRepository.findPendingByDepartment(departmentId, pageable)
            .map(payrollMapper::toLeaveRequestDTO);
    }

    @Override
    @Transactional
    public LeaveRequestDTO approveLeaveRequest(Long id, String comment, Long approvedBy) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        
        // Only allow approval by manager or HR/Admin
        boolean isManager = userRepository.existsByIdAndManagedUsers_Id(approvedBy, leaveRequest.getEmployee().getId());
        boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(approvedBy, 
            List.of("ROLE_HR", "ROLE_ADMIN"));
            
        if (!isManager && !isHrOrAdmin) {
            throw new SecurityException("Not authorized to approve this leave request");
        }
        
        // Cannot approve a non-pending request
        if (leaveRequest.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new IllegalStateException("Cannot approve a " + leaveRequest.getStatus() + " leave request");
        }
        
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        leaveRequest.setApprovedBy(userRepository.getOne(approvedBy));
        leaveRequest.setApprovalComment(comment);
        leaveRequest.setApprovalDate(LocalDate.now());
        
        LeaveRequest approved = leaveRequestRepository.save(leaveRequest);
        log.info("Leave request {} approved by user {}", id, approvedBy);
        
        // TODO: Send notification to employee
        
        return payrollMapper.toLeaveRequestDTO(approved);
    }

    @Override
    @Transactional
    public LeaveRequestDTO rejectLeaveRequest(Long id, String comment, Long rejectedBy) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        
        // Only allow rejection by manager or HR/Admin
        boolean isManager = userRepository.existsByIdAndManagedUsers_Id(rejectedBy, leaveRequest.getEmployee().getId());
        boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(rejectedBy, 
            List.of("ROLE_HR", "ROLE_ADMIN"));
            
        if (!isManager && !isHrOrAdmin) {
            throw new SecurityException("Not authorized to reject this leave request");
        }
        
        // Cannot reject a non-pending request
        if (leaveRequest.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new IllegalStateException("Cannot reject a " + leaveRequest.getStatus() + " leave request");
        }
        
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        leaveRequest.setApprovedBy(userRepository.getOne(rejectedBy));
        leaveRequest.setApprovalComment(comment);
        leaveRequest.setApprovalDate(LocalDate.now());
        
        LeaveRequest rejected = leaveRequestRepository.save(leaveRequest);
        log.info("Leave request {} rejected by user {}", id, rejectedBy);
        
        // TODO: Send notification to employee
        
        return payrollMapper.toLeaveRequestDTO(rejected);
    }

    @Override
    @Transactional
    public void cancelLeaveRequest(Long id, Long employeeId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        
        // Only allow cancellation by the requester or HR/Admin
        if (!leaveRequest.getEmployee().getId().equals(employeeId)) {
            boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(employeeId, 
                List.of("ROLE_HR", "ROLE_ADMIN"));
                
            if (!isHrOrAdmin) {
                throw new SecurityException("Not authorized to cancel this leave request");
            }
        }
        
        // Cannot cancel a cancelled/rejected request
        if (leaveRequest.getStatus() == LeaveRequest.LeaveStatus.CANCELLED || 
            leaveRequest.getStatus() == LeaveRequest.LeaveStatus.REJECTED) {
            throw new IllegalStateException("Cannot cancel a " + leaveRequest.getStatus() + " leave request");
        }
        
        // Cannot cancel an already started leave
        if (leaveRequest.getStartDate().isBefore(LocalDate.now()) && 
            leaveRequest.getStatus() == LeaveRequest.LeaveStatus.APPROVED) {
            throw new IllegalStateException("Cannot cancel an already started leave request");
        }
        
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.CANCELLED);
        leaveRequestRepository.save(leaveRequest);
        log.info("Leave request {} cancelled by user {}", id, employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public int getRemainingLeaveDays(Long employeeId, String leaveType, int year) {
        // Get the employee's leave entitlement for the year
        int entitlement = getLeaveEntitlement(employeeId, leaveType, year);
        
        // Get the total approved leave days for the year
        int usedDays = leaveRequestRepository.countApprovedLeaveDaysByTypeAndYear(
            employeeId, 
            LeaveRequest.LeaveType.valueOf(leaveType), 
            year
        );
        
        return Math.max(0, entitlement - usedDays);
    }
    
    private int getLeaveEntitlement(Long employeeId, String leaveType, int year) {
        // TODO: Implement logic to get leave entitlement based on employee's role, seniority, etc.
        // This is a simplified implementation
        switch (LeaveRequest.LeaveType.valueOf(leaveType)) {
            case ANNUAL_LEAVE:
                return 12; // 12 days annual leave per year
            case SICK_LEAVE:
                return 10; // 10 days sick leave per year
            case MATERNITY_LEAVE:
                return 180; // 6 months maternity leave
            case PATERNITY_LEAVE:
                return 14; // 14 days paternity leave
            case UNPAID_LEAVE:
                return Integer.MAX_VALUE; // Unlimited, but requires approval
            default:
                return 0;
        }
    }
    
    private void validateLeaveDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        
        // Cannot request leave for past dates (except for sick leave which can be backdated)
        if (startDate.isBefore(LocalDate.now().minusMonths(1))) {
            throw new IllegalArgumentException("Cannot request leave for dates more than 1 month in the past");
        }
    }
    
    private void checkForOverlappingLeaves(Long employeeId, LocalDate startDate, LocalDate endDate) {
        checkForOverlappingLeaves(employeeId, startDate, endDate, null);
    }
    
    private void checkForOverlappingLeaves(Long employeeId, LocalDate startDate, LocalDate endDate, Long excludeId) {
        List<LeaveRequest> overlappingLeaves = leaveRequestRepository.findOverlappingLeaves(
            employeeId, 
            startDate, 
            endDate, 
            excludeId
        );
        
        if (!overlappingLeaves.isEmpty()) {
            throw new IllegalStateException("Leave request overlaps with existing leave(s)");
        }
    }

    @Override
    public byte[] exportLeaveReport(
        Long employeeId,
        Long departmentId,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        String leaveType
    ) {
        // TODO: Implement report generation (PDF/Excel)
        // This would typically involve:
        // 1. Querying the data based on filters
        // 2. Formatting the data for the report
        // 3. Generating the report (e.g., using Apache POI for Excel or iText for PDF)
        // 4. Returning the report as a byte array
        
        throw new UnsupportedOperationException("Leave report generation not yet implemented");
    }
}
