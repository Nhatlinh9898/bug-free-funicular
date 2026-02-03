package com.embc.aiblockchain.service.payroll.impl;

import com.embc.aiblockchain.dto.payroll.TimekeepingDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.PayrollMapper;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.payroll.EmployeeTimekeeping;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.payroll.EmployeeTimekeepingRepository;
import com.embc.aiblockchain.service.payroll.TimekeepingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimekeepingServiceImpl implements TimekeepingService {

    private final EmployeeTimekeepingRepository timekeepingRepository;
    private final UserRepository userRepository;
    private final PayrollMapper payrollMapper;
    
    private static final LocalTime MORNING_CHECKIN_START = LocalTime.of(7, 30);
    private static final LocalTime MORNING_CHECKIN_END = LocalTime.of(9, 0);
    private static final LocalTime AFTERNOON_CHECKOUT_START = LocalTime.of(16, 30);
    private static final LocalTime AFTERNOON_CHECKOUT_END = LocalTime.of(18, 0);
    private static final int LATE_MINUTES_THRESHOLD = 15;
    private static final int EARLY_LEAVE_MINUTES_THRESHOLD = 30;

    @Override
    @Transactional
    public TimekeepingDTO checkIn(Long employeeId) {
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        
        // Check if already checked in today
        timekeepingRepository.findByEmployeeIdAndWorkDate(employeeId, today)
            .ifPresent(timekeeping -> {
                throw new IllegalStateException("Already checked in today");
            });
        
        EmployeeTimekeeping timekeeping = new EmployeeTimekeeping();
        timekeeping.setEmployee(employee);
        timekeeping.setCheckInTime(now);
        timekeeping.setWorkDate(today);
        
        // Set status based on check-in time
        LocalTime checkInTime = now.toLocalTime();
        if (checkInTime.isAfter(MORNING_CHECKIN_END.plusMinutes(LATE_MINUTES_THRESHOLD))) {
            timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.LATE);
        } else {
            timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.ON_TIME);
        }
        
        EmployeeTimekeeping saved = timekeepingRepository.save(timekeeping);
        log.info("Employee {} checked in at {}", employeeId, now);
        
        return payrollMapper.toTimekeepingDTO(saved);
    }

    @Override
    @Transactional
    public TimekeepingDTO checkOut(Long employeeId) {
        LocalDate today = LocalDate.now();
        EmployeeTimekeeping timekeeping = timekeepingRepository
            .findByEmployeeIdAndWorkDate(employeeId, today)
            .orElseThrow(() -> new ResourceNotFoundException("No check-in record found for today"));
            
        if (timekeeping.getCheckOutTime() != null) {
            throw new IllegalStateException("Already checked out today");
        }
        
        LocalDateTime now = LocalDateTime.now();
        timekeeping.setCheckOutTime(now);
        
        // Calculate total working hours
        if (timekeeping.getCheckInTime() != null) {
            long minutes = ChronoUnit.MINUTES.between(timekeeping.getCheckInTime(), now);
            double hours = Math.round((minutes / 60.0) * 100.0) / 100.0; // Round to 2 decimal places
            timekeeping.setTotalHours(hours);
            
            // Update status for early leave
            LocalTime checkOutTime = now.toLocalTime();
            if (checkOutTime.isBefore(AFTERNOON_CHECKOUT_START.minusMinutes(EARLY_LEAVE_MINUTES_THRESHOLD))) {
                timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.EARLY_LEAVE);
            }
        }
        
        EmployeeTimekeeping saved = timekeepingRepository.save(timekeeping);
        log.info("Employee {} checked out at {}", employeeId, now);
        
        return payrollMapper.toTimekeepingDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TimekeepingDTO getTimekeepingById(Long id, Long employeeId) {
        EmployeeTimekeeping timekeeping = timekeepingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Timekeeping record not found with id: " + id));
        
        // Ensure the employee can only access their own records unless admin
        if (!timekeeping.getEmployee().getId().equals(employeeId)) {
            boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(employeeId, 
                List.of("ROLE_HR", "ROLE_ADMIN"));
                
            if (!isHrOrAdmin) {
                throw new SecurityException("Not authorized to access this timekeeping record");
            }
        }
        
        return payrollMapper.toTimekeepingDTO(timekeeping);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimekeepingDTO> getEmployeeTimekeeping(
        Long employeeId, 
        LocalDate startDate, 
        LocalDate endDate, 
        String status,
        Pageable pageable
    ) {
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        return timekeepingRepository.findWithFilters(employeeId, startDate, endDate, status, pageable)
            .map(payrollMapper::toTimekeepingDTO);
    }

    @Override
    @Transactional
    public TimekeepingDTO updateTimekeeping(Long id, TimekeepingDTO timekeepingDTO, Long updatedBy) {
        EmployeeTimekeeping timekeeping = timekeepingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Timekeeping record not found with id: " + id));
        
        // Only allow updates by HR/Admin or the employee themselves
        if (!timekeeping.getEmployee().getId().equals(updatedBy)) {
            // Check if user has HR/Admin role here
            boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(updatedBy, 
                List.of("ROLE_HR", "ROLE_ADMIN"));
                
            if (!isHrOrAdmin) {
                throw new SecurityException("Not authorized to update this timekeeping record");
            }
        }
        
        // Update check-in time if provided
        if (timekeepingDTO.getCheckInTime() != null) {
            timekeeping.setCheckInTime(timekeepingDTO.getCheckInTime());
        }
        
        // Update check-out time if provided
        if (timekeepingDTO.getCheckOutTime() != null) {
            timekeeping.setCheckOutTime(timekeepingDTO.getCheckOutTime());
            
            // Recalculate total hours
            if (timekeeping.getCheckInTime() != null) {
                long minutes = ChronoUnit.MINUTES.between(
                    timekeeping.getCheckInTime(), 
                    timekeeping.getCheckOutTime()
                );
                double hours = Math.round((minutes / 60.0) * 100.0) / 100.0;
                timekeeping.setTotalHours(hours);
            }
        }
        
        // Update status if provided
        if (timekeepingDTO.getStatus() != null) {
            timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.valueOf(timekeepingDTO.getStatus()));
        }
        
        // Update notes if provided
        if (timekeepingDTO.getNotes() != null) {
            timekeeping.setNotes(timekeepingDTO.getNotes());
        }
        
        EmployeeTimekeeping updated = timekeepingRepository.save(timekeeping);
        log.info("Timekeeping record {} updated by user {}", id, updatedBy);
        
        return payrollMapper.toTimekeepingDTO(updated);
    }

    @Override
    @Transactional
    public void deleteTimekeeping(Long id, Long employeeId) {
        EmployeeTimekeeping timekeeping = timekeepingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Timekeeping record not found with id: " + id));
        
        // Only allow deletion by HR/Admin or the employee themselves
        if (!timekeeping.getEmployee().getId().equals(employeeId)) {
            // Check if user has HR/Admin role here
            boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(employeeId, 
                List.of("ROLE_HR", "ROLE_ADMIN"));
                
            if (!isHrOrAdmin) {
                throw new SecurityException("Not authorized to delete this timekeeping record");
            }
        }
        
        timekeepingRepository.delete(timekeeping);
        log.info("Timekeeping record {} deleted by user {}", id, employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public TimekeepingDTO getTodayTimekeeping(Long employeeId) {
        LocalDate today = LocalDate.now();
        return timekeepingRepository.findByEmployeeIdAndWorkDate(employeeId, today)
            .map(payrollMapper::toTimekeepingDTO)
            .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimekeepingDTO> getDepartmentTimekeeping(
        Long departmentId,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        Pageable pageable
    ) {
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        // Get all employee IDs in the department
        List<Long> employeeIds = userRepository.findByDepartmentId(departmentId).stream()
            .map(User::getId)
            .collect(Collectors.toList());
            
        if (employeeIds.isEmpty()) {
            return Page.empty();
        }
        
        return timekeepingRepository.findByEmployeeIdInAndWorkDateBetweenAndStatus(
            employeeIds,
            startDate,
            endDate,
            status != null ? EmployeeTimekeeping.TimekeepingStatus.valueOf(status) : null,
            pageable
        ).map(payrollMapper::toTimekeepingDTO);
    }

    @Override
    @Transactional
    public TimekeepingDTO manualCheckInOut(TimekeepingDTO timekeepingDTO, Long createdBy) {
        // Verify the user has permission to create manual records
        boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(createdBy, 
            List.of("ROLE_HR", "ROLE_ADMIN"));
            
        if (!isHrOrAdmin) {
            throw new SecurityException("Not authorized to create manual timekeeping records");
        }
        
        User employee = userRepository.findById(timekeepingDTO.getEmployeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + timekeepingDTO.getEmployeeId()));
        
        LocalDate workDate = timekeepingDTO.getWorkDate() != null 
            ? timekeepingDTO.getWorkDate() 
            : LocalDate.now();
            
        // Check if record already exists for this date
        timekeepingRepository.findByEmployeeIdAndWorkDate(employee.getId(), workDate)
            .ifPresent(t -> {
                throw new IllegalStateException("Timekeeping record already exists for this date");
            });
        
        EmployeeTimekeeping timekeeping = new EmployeeTimekeeping();
        timekeeping.setEmployee(employee);
        timekeeping.setWorkDate(workDate);
        timekeeping.setCheckInTime(timekeepingDTO.getCheckInTime());
        timekeeping.setCheckOutTime(timekeepingDTO.getCheckOutTime());
        
        // Calculate total hours if both check-in and check-out are provided
        if (timekeeping.getCheckInTime() != null && timekeeping.getCheckOutTime() != null) {
            long minutes = ChronoUnit.MINUTES.between(
                timekeeping.getCheckInTime(), 
                timekeeping.getCheckOutTime()
            );
            double hours = Math.round((minutes / 60.0) * 100.0) / 100.0;
            timekeeping.setTotalHours(hours);
            
            // Set status based on times
            LocalTime checkInTime = timekeeping.getCheckInTime().toLocalTime();
            LocalTime checkOutTime = timekeeping.getCheckOutTime().toLocalTime();
            
            if (checkInTime.isAfter(MORNING_CHECKIN_END.plusMinutes(LATE_MINUTES_THRESHOLD))) {
                timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.LATE);
            } else if (checkOutTime.isBefore(AFTERNOON_CHECKOUT_START.minusMinutes(EARLY_LEAVE_MINUTES_THRESHOLD))) {
                timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.EARLY_LEAVE);
            } else {
                timekeeping.setStatus(EmployeeTimekeeping.TimekeepingStatus.ON_TIME);
            }
        } else {
            // If only check-in is provided, set status based on check-in time
            if (timekeeping.getCheckInTime() != null) {
                LocalTime checkInTime = timekeeping.getCheckInTime().toLocalTime();
                timekeeping.setStatus(checkInTime.isAfter(MORNING_CHECKIN_END.plusMinutes(LATE_MINUTES_THRESHOLD)) 
                    ? EmployeeTimekeeping.TimekeepingStatus.LATE 
                    : EmployeeTimekeeping.TimekeepingStatus.ON_TIME);
            }
        }
        
        timekeeping.setNotes("Manually created by user " + createdBy);
        
        EmployeeTimekeeping saved = timekeepingRepository.save(timekeeping);
        log.info("Manual timekeeping record created for employee {} by user {}", 
            timekeepingDTO.getEmployeeId(), createdBy);
            
        return payrollMapper.toTimekeepingDTO(saved);
    }

    @Override
    @Transactional
    public void importTimekeepingData(java.io.InputStream inputStream, Long createdBy) {
        // Verify the user has permission to import data
        boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(createdBy, 
            List.of("ROLE_HR", "ROLE_ADMIN"));
            
        if (!isHrOrAdmin) {
            throw new SecurityException("Not authorized to import timekeeping data");
        }
        
        // TODO: Implement CSV/Excel import logic
        // This would typically involve:
        // 1. Parsing the input stream (CSV/Excel)
        // 2. Validating the data
        // 3. Creating/updating timekeeping records
        // 4. Handling errors and providing feedback
        
        throw new UnsupportedOperationException("Timekeeping import not yet implemented");
    }

    @Override
    public byte[] exportTimekeepingReport(
        Long employeeId,
        Long departmentId,
        LocalDate startDate,
        LocalDate endDate,
        String status
    ) {
        // TODO: Implement report generation (PDF/Excel)
        // This would typically involve:
        // 1. Querying the data based on filters
        // 2. Formatting the data for the report
        // 3. Generating the report (e.g., using Apache POI for Excel or iText for PDF)
        // 4. Returning the report as a byte array
        
        throw new UnsupportedOperationException("Timekeeping report generation not yet implemented");
    }
}
