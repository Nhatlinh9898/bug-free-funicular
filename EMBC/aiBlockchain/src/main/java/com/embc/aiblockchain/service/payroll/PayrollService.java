package com.embc.aiblockchain.service.payroll;

import com.embc.aiblockchain.dto.payroll.PayrollDetailDTO;
import com.embc.aiblockchain.dto.payroll.PayrollPeriodDTO;
import com.embc.aiblockchain.dto.payroll.SalaryStructureDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PayrollService {
    
    // Payroll Period Methods
    PayrollPeriodDTO createPayrollPeriod(PayrollPeriodDTO payrollPeriodDTO, Long createdBy);
    
    PayrollPeriodDTO updatePayrollPeriod(Long id, PayrollPeriodDTO payrollPeriodDTO, Long updatedBy);
    
    PayrollPeriodDTO getPayrollPeriodById(Long id);
    
    Page<PayrollPeriodDTO> getPayrollPeriods(
        String status,
        LocalDate startDate,
        LocalDate endDate,
        Pageable pageable
    );
    
    void deletePayrollPeriod(Long id);
    
    PayrollPeriodDTO processPayrollPeriod(Long id, Long processedBy);
    
    PayrollPeriodDTO closePayrollPeriod(Long id, Long closedBy);
    
    // Payroll Detail Methods
    PayrollDetailDTO calculatePayrollDetail(Long periodId, Long employeeId, Long calculatedBy);
    
    PayrollDetailDTO getPayrollDetailById(Long id);
    
    Page<PayrollDetailDTO> getPayrollDetails(
        Long periodId,
        Long employeeId,
        String status,
        Pageable pageable
    );
    
    PayrollDetailDTO approvePayrollDetail(Long id, Long approvedBy);
    
    PayrollDetailDTO processPayment(Long id, String paymentMethod, LocalDate paymentDate, Long processedBy);
    
    byte[] generatePayslip(Long id);
    
    byte[] generatePayrollReport(Long periodId);
    
    // Salary Structure Methods
    SalaryStructureDTO createSalaryStructure(SalaryStructureDTO salaryStructureDTO, Long createdBy);
    
    SalaryStructureDTO updateSalaryStructure(Long id, SalaryStructureDTO salaryStructureDTO, Long updatedBy);
    
    SalaryStructureDTO getSalaryStructureById(Long id);
    
    List<SalaryStructureDTO> getEmployeeSalaryStructures(Long employeeId);
    
    SalaryStructureDTO getCurrentSalaryStructure(Long employeeId);
    
    // Payroll Calculation Methods
    BigDecimal calculateGrossSalary(Long employeeId, LocalDate startDate, LocalDate endDate);
    
    BigDecimal calculateDeductions(Long employeeId, LocalDate startDate, LocalDate endDate);
    
    BigDecimal calculateNetSalary(Long employeeId, LocalDate startDate, LocalDate endDate);
    
    // Notification Methods
    void sendPayslipNotification(Long payrollDetailId);
    
    void sendPayrollProcessedNotification(Long periodId);
}
