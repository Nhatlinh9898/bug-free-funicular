package com.embc.aiblockchain.service.payroll;

import com.embc.aiblockchain.dto.payroll.TimekeepingDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TimekeepingService {
    
    TimekeepingDTO checkIn(Long employeeId);
    
    TimekeepingDTO checkOut(Long employeeId);
    
    TimekeepingDTO getTimekeepingById(Long id, Long employeeId);
    
    Page<TimekeepingDTO> getEmployeeTimekeeping(
        Long employeeId, 
        LocalDate startDate, 
        LocalDate endDate, 
        String status,
        Pageable pageable
    );
    
    TimekeepingDTO updateTimekeeping(Long id, TimekeepingDTO timekeepingDTO, Long updatedBy);
    
    void deleteTimekeeping(Long id, Long employeeId);
    
    TimekeepingDTO getTodayTimekeeping(Long employeeId);
    
    Page<TimekeepingDTO> getDepartmentTimekeeping(
        Long departmentId,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        Pageable pageable
    );
    
    TimekeepingDTO manualCheckInOut(TimekeepingDTO timekeepingDTO, Long createdBy);
    
    void importTimekeepingData(java.io.InputStream inputStream, Long createdBy);
    
    byte[] exportTimekeepingReport(
        Long employeeId,
        Long departmentId,
        LocalDate startDate,
        LocalDate endDate,
        String status
    );
}
