package com.embc.aiblockchain.service.payroll.impl;

import com.embc.aiblockchain.dto.payroll.*;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.PayrollMapper;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.payroll.*;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.payroll.*;
import com.embc.aiblockchain.service.notification.EmailService;
import com.embc.aiblockchain.service.payroll.PayrollService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.Rectangle;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private final PayrollPeriodRepository payrollPeriodRepository;
    private final PayrollDetailRepository payrollDetailRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final EmployeeTimekeepingRepository timekeepingRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;
    private final PayrollMapper payrollMapper;
    private final EmailService emailService;

    // Constants for calculations
    private static final int STANDARD_WORKING_DAYS = 22;
    private static final BigDecimal SOCIAL_INSURANCE_RATE = new BigDecimal("0.08");
    private static final BigDecimal HEALTH_INSURANCE_RATE = new BigDecimal("0.015");
    private static final BigDecimal UNEMPLOYMENT_INSURANCE_RATE = new BigDecimal("0.01");
    private static final BigDecimal PERSONAL_DEDUCTION = new BigDecimal("11000000");
    private static final BigDecimal DEPENDENT_DEDUCTION = new BigDecimal("4400000");

    // Payroll Period Methods
    @Override
    @Transactional
    public PayrollPeriodDTO createPayrollPeriod(PayrollPeriodDTO payrollPeriodDTO, Long createdBy) {
        // Validate dates
        if (payrollPeriodDTO.getStartDate().isAfter(payrollPeriodDTO.getEndDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        // Check for overlapping periods
        if (payrollPeriodRepository.existsOverlappingPeriod(
            payrollPeriodDTO.getStartDate(), 
            payrollPeriodDTO.getEndDate(),
            null
        )) {
            throw new IllegalStateException("Payroll period overlaps with an existing period");
        }

        PayrollPeriod period = payrollMapper.toPayrollPeriod(payrollPeriodDTO);
        period.setStatus(PayrollPeriod.PayrollStatus.DRAFT);
        period.setCreatedBy(userRepository.getOne(createdBy));
        
        PayrollPeriod saved = payrollPeriodRepository.save(period);
        log.info("Payroll period created: {} by user {}", saved.getId(), createdBy);
        
        return payrollMapper.toPayrollPeriodDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollPeriodDTO getPayrollPeriodById(Long id) {
        return payrollPeriodRepository.findById(id)
            .map(payrollMapper::toPayrollPeriodDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll period not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PayrollPeriodDTO> getPayrollPeriods(
        String status,
        LocalDate startDate,
        LocalDate endDate,
        Pageable pageable
    ) {
        return payrollPeriodRepository.findWithFilters(
            status,
            startDate,
            endDate,
            pageable
        ).map(payrollMapper::toPayrollPeriodDTO);
    }

    @Override
    @Transactional
    public PayrollPeriodDTO processPayrollPeriod(Long id, Long processedBy) {
        PayrollPeriod period = payrollPeriodRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll period not found with id: " + id));
        
        // Only draft periods can be processed
        if (period.getStatus() != PayrollPeriod.PayrollStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT payroll periods can be processed");
        }
        
        // Get all active employees
        List<User> activeEmployees = userRepository.findByActiveTrue();
        
        // Process payroll for each employee
        for (User employee : activeEmployees) {
            calculatePayrollDetail(period, employee, processedBy);
        }
        
        // Update period status
        period.setStatus(PayrollPeriod.PayrollStatus.PROCESSED);
        period.setProcessedBy(userRepository.getOne(processedBy));
        period.setProcessedAt(LocalDate.now());
        
        PayrollPeriod processed = payrollPeriodRepository.save(period);
        log.info("Payroll period {} processed by user {}", id, processedBy);
        
        return payrollMapper.toPayrollPeriodDTO(processed);
    }

    @Override
    @Transactional
    public PayrollPeriodDTO closePayrollPeriod(Long id, Long closedBy) {
        PayrollPeriod period = payrollPeriodRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll period not found with id: " + id));
        
        // Only processed periods can be closed
        if (period.getStatus() != PayrollPeriod.PayrollStatus.PROCESSED) {
            throw new IllegalStateException("Only PROCESSED payroll periods can be closed");
        }
        
        // Check if all payroll details are approved
        List<PayrollDetail> unapprovedDetails = payrollDetailRepository.findByPayrollPeriodIdAndStatus(
            id, 
            PayrollDetail.PayrollStatus.PENDING
        );
        
        if (!unapprovedDetails.isEmpty()) {
            throw new IllegalStateException("Cannot close payroll period with unapproved payroll details");
        }
        
        // Update period status
        period.setStatus(PayrollPeriod.PayrollStatus.CLOSED);
        period.setClosedBy(userRepository.getOne(closedBy));
        period.setClosedAt(LocalDate.now());
        
        PayrollPeriod closed = payrollPeriodRepository.save(period);
        log.info("Payroll period {} closed by user {}", id, closedBy);
        
        // Send notifications to employees
        sendPayrollNotifications(closed);
        
        return payrollMapper.toPayrollPeriodDTO(closed);
    }

    // Payroll Detail Methods
    @Override
    @Transactional
    public PayrollDetailDTO calculatePayrollDetail(Long periodId, Long employeeId, Long calculatedBy) {
        PayrollPeriod period = payrollPeriodRepository.findById(periodId)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll period not found with id: " + periodId));
            
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        return payrollMapper.toPayrollDetailDTO(calculatePayrollDetail(period, employee, calculatedBy));
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollDetailDTO getPayrollDetailById(Long id) {
        return payrollDetailRepository.findById(id)
            .map(payrollMapper::toPayrollDetailDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll detail not found with id: " + id));
    }

    @Override
    @Transactional
    public PayrollDetailDTO approvePayrollDetail(Long id, Long approvedBy) {
        PayrollDetail detail = payrollDetailRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll detail not found with id: " + id));
            
        // Only HR/Admin can approve payroll details
        boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(
            approvedBy, 
            List.of("ROLE_HR", "ROLE_ADMIN")
        );
        
        if (!isHrOrAdmin) {
            throw new SecurityException("Not authorized to approve payroll details");
        }
        
        // Only pending details can be approved
        if (detail.getStatus() != PayrollDetail.PayrollStatus.PENDING) {
            throw new IllegalStateException("Only PENDING payroll details can be approved");
        }
        
        detail.setStatus(PayrollDetail.PayrollStatus.APPROVED);
        detail.setApprovedBy(userRepository.getOne(approvedBy));
        detail.setApprovedAt(LocalDate.now());
        
        PayrollDetail approved = payrollDetailRepository.save(detail);
        log.info("Payroll detail {} approved by user {}", id, approvedBy);
        
        return payrollMapper.toPayrollDetailDTO(approved);
    }

    @Override
    @Transactional
    public PayrollDetailDTO processPayment(Long id, String paymentMethod, LocalDate paymentDate, Long processedBy) {
        PayrollDetail detail = payrollDetailRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll detail not found with id: " + id));
            
        // Only approved details can be processed for payment
        if (detail.getStatus() != PayrollDetail.PayrollStatus.APPROVED) {
            throw new IllegalStateException("Only APPROVED payroll details can be processed for payment");
        }
        
        // Update payment details
        detail.setPaymentMethod(paymentMethod);
        detail.setPaymentDate(paymentDate);
        detail.setStatus(PayrollDetail.PayrollStatus.PAID);
        detail.setProcessedBy(userRepository.getOne(processedBy));
        detail.setProcessedAt(LocalDate.now());
        
        PayrollDetail paid = payrollDetailRepository.save(detail);
        log.info("Payment processed for payroll detail {} by user {}", id, processedBy);
        
        // Send payment notification to employee
        sendPaymentNotification(paid);
        
        return payrollMapper.toPayrollDetailDTO(paid);
    }

    // Helper Methods
    private PayrollDetail calculatePayrollDetail(PayrollPeriod period, User employee, Long calculatedBy) {
        // Check if payroll detail already exists
        Optional<PayrollDetail> existingDetail = payrollDetailRepository.findByPayrollPeriodAndEmployee(
            period, 
            employee
        );
        
        PayrollDetail detail = existingDetail.orElse(new PayrollDetail());
        
        // Get salary structure effective for this period
        SalaryStructure salaryStructure = salaryStructureRepository.findCurrentForEmployee(
            employee.getId(), 
            period.getEndDate()
        ).orElseThrow(() -> new IllegalStateException(
            "No active salary structure found for employee: " + employee.getId()
        ));
        
        // Calculate working days and leave days
        int workingDays = calculateWorkingDays(employee, period);
        int leaveDays = calculateLeaveDays(employee, period);
        
        // Calculate basic salary
        BigDecimal dailyRate = salaryStructure.getBasicSalary()
            .divide(new BigDecimal(STANDARD_WORKING_DAYS), 2, RoundingMode.HALF_UP);
            
        BigDecimal basicSalary = dailyRate.multiply(new BigDecimal(workingDays));
        
        // Calculate gross salary
        BigDecimal grossSalary = basicSalary
            .add(salaryStructure.getHousingAllowance())
            .add(salaryStructure.getTransportationAllowance())
            .add(salaryStructure.getMealAllowance())
            .add(salaryStructure.getOtherAllowance());
            
        // Calculate social insurance (8% of basic salary, capped at 20x base salary)
        BigDecimal socialInsurance = basicSalary.multiply(SOCIAL_INSURANCE_RATE)
            .min(salaryStructure.getBasicSalary().multiply(new BigDecimal(20)));
            
        // Calculate health insurance (1.5% of basic salary)
        BigDecimal healthInsurance = basicSalary.multiply(HEALTH_INSURANCE_RATE);
        
        // Calculate unemployment insurance (1% of basic salary, capped at 20x base salary)
        BigDecimal unemploymentInsurance = basicSalary.multiply(UNEMPLOYMENT_INSURANCE_RATE)
            .min(salaryStructure.getBasicSalary().multiply(new BigDecimal(20)));
            
        // Calculate personal income tax
        BigDecimal taxableIncome = grossSalary
            .subtract(socialInsurance)
            .subtract(healthInsurance)
            .subtract(unemploymentInsurance)
            .subtract(PERSONAL_DEDUCTION)
            .subtract(DEPENDENT_DEDUCTION.multiply(new BigDecimal(employee.getDependentsCount())));
            
        BigDecimal personalIncomeTax = calculatePersonalIncomeTax(taxableIncome);
        
        // Calculate net salary
        BigDecimal netSalary = grossSalary
            .subtract(socialInsurance)
            .subtract(healthInsurance)
            .subtract(unemploymentInsurance)
            .subtract(personalIncomeTax);
            
        // Update payroll detail
        detail.setEmployee(employee);
        detail.setPayrollPeriod(period);
        detail.setBasicSalary(basicSalary);
        detail.setGrossSalary(grossSalary);
        detail.setSocialInsurance(socialInsurance);
        detail.setHealthInsurance(healthInsurance);
        detail.setUnemploymentInsurance(unemploymentInsurance);
        detail.setPersonalIncomeTax(personalIncomeTax);
        detail.setNetSalary(netSalary);
        detail.setWorkingDays(workingDays);
        detail.setLeaveDays(leaveDays);
        detail.setStatus(PayrollDetail.PayrollStatus.PENDING);
        
        if (!existingDetail.isPresent()) {
            detail.setCreatedBy(userRepository.getOne(calculatedBy));
        } else {
            detail.setUpdatedBy(userRepository.getOne(calculatedBy));
        }
        
        return payrollDetailRepository.save(detail);
    }
    
    private int calculateWorkingDays(User employee, PayrollPeriod period) {
        // Implementation depends on your business logic
        // This is a simplified version - you might need to consider:
        // - Company holidays
        // - Employee's work schedule
        // - Public holidays
        // - Weekends
        return 22; // Default to standard working days
    }
    
    private int calculateLeaveDays(User employee, PayrollPeriod period) {
        // Get all approved leave requests for this employee in the period
        List<LeaveRequest> leaves = leaveRequestRepository.findByEmployeeAndStatusAndDateRange(
            employee.getId(),
            LeaveRequest.LeaveStatus.APPROVED,
            period.getStartDate(),
            period.getEndDate()
        );
        
        // Calculate total leave days (excluding weekends)
        int leaveDays = 0;
        
        for (LeaveRequest leave : leaves) {
            // Implementation depends on your business logic
            // This is a simplified version
            leaveDays += leave.getTotalDays();
        }
        
        return leaveDays;
    }
    
    private BigDecimal calculatePersonalIncomeTax(BigDecimal taxableIncome) {
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Progressive tax calculation based on Vietnamese tax brackets
        // This is a simplified version - you should implement the actual tax brackets
        if (taxableIncome.compareTo(new BigDecimal("5000000")) <= 0) {
            return BigDecimal.ZERO;
        } else if (taxableIncome.compareTo(new BigDecimal("10000000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.05")).subtract(new BigDecimal("250000"));
        } else if (taxableIncome.compareTo(new BigDecimal("18000000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.10")).subtract(new BigDecimal("750000"));
        } else if (taxableIncome.compareTo(new BigDecimal("32000000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.15")).subtract(new BigDecimal("1650000"));
        } else if (taxableIncome.compareTo(new BigDecimal("52000000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.20")).subtract(new BigDecimal("3250000"));
        } else if (taxableIncome.compareTo(new BigDecimal("80000000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.25")).subtract(new BigDecimal("5850000"));
        } else {
            return taxableIncome.multiply(new BigDecimal("0.30")).subtract(new BigDecimal("9850000"));
        }
    }
    
    private void sendPayrollNotifications(PayrollPeriod period) {
        // Get all payroll details for this period
        List<PayrollDetail> details = payrollDetailRepository.findByPayrollPeriod(period);
        
        // Send notification to each employee
        for (PayrollDetail detail : details) {
            sendPayslipNotification(detail);
        }
    }
    
    private void sendPayslipNotification(PayrollDetail detail) {
        // Implementation depends on your email service
        // This is a simplified version
        try {
            emailService.sendPayslipEmail(
                detail.getEmployee().getEmail(),
                detail.getEmployee().getFullName(),
                detail.getPayrollPeriod().getName(),
                generatePayslip(detail.getId())
            );
            log.info("Payslip notification sent to {}", detail.getEmployee().getEmail());
        } catch (Exception e) {
            log.error("Failed to send payslip notification to {}", detail.getEmployee().getEmail(), e);
        }
    }
    
    private void sendPaymentNotification(PayrollDetail detail) {
        // Implementation depends on your email service
        // This is a simplified version
        try {
            emailService.sendPaymentConfirmation(
                detail.getEmployee().getEmail(),
                detail.getEmployee().getFullName(),
                detail.getPayrollPeriod().getName(),
                detail.getNetSalary(),
                detail.getPaymentMethod(),
                detail.getPaymentDate()
            );
            log.info("Payment notification sent to {}", detail.getEmployee().getEmail());
        } catch (Exception e) {
            log.error("Failed to send payment notification to {}", detail.getEmployee().getEmail(), e);
        }
    }
    
    /**
     * Generates a PDF payslip for the given payroll detail ID
     * @param payrollDetailId The ID of the payroll detail
     * @return Byte array containing the PDF content
     */
    private byte[] generatePayslip(Long payrollDetailId) {
        // Get the payroll detail with all required relationships
        PayrollDetail detail = payrollDetailRepository.findByIdWithRelations(payrollDetailId)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll detail not found with id: " + payrollDetailId));
            
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             Document document = new Document(PageSize.A4)) {
            
            // Initialize PDF writer
            PdfWriter.getInstance(document, outputStream);
            document.open();
            
            // Add company logo and header
            addPayslipHeader(document, detail);
            
            // Add employee information
            addEmployeeInfo(document, detail);
            
            // Add payment details
            addPaymentDetails(document, detail);
            
            // Add earnings and deductions
            addEarningsAndDeductions(document, detail);
            
            // Add summary
            addSummary(document, detail);
            
            // Add footer
            addPayslipFooter(document);
            
            document.close();
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Failed to generate payslip for payroll detail {}", payrollDetailId, e);
            throw new RuntimeException("Failed to generate payslip", e);
        }
    }
    
    /**
     * Adds the payslip header with company logo and information
     */
    private void addPayslipHeader(Document document, PayrollDetail detail) throws DocumentException {
        // Add company name and title
        Font companyFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
        Paragraph company = new Paragraph("Your Company Name", companyFont);
        company.setAlignment(Element.ALIGN_CENTER);
        company.setSpacingAfter(5);
        document.add(company);
        
        // Add payslip title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
        Paragraph title = new Paragraph("PAYSLIP", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10);
        document.add(title);
        
        // Add payslip period
        Font periodFont = new Font(Font.FontFamily.HELVETICA, 10);
        String period = "Period: " + detail.getPayrollPeriod().getStartDate() + " to " + detail.getPayrollPeriod().getEndDate();
        Paragraph periodPara = new Paragraph(period, periodFont);
        periodPara.setAlignment(Element.ALIGN_CENTER);
        periodPara.setSpacingAfter(20);
        document.add(periodPara);
    }
    
    /**
     * Adds employee information section
     */
    private void addEmployeeInfo(Document document, PayrollDetail detail) throws DocumentException {
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10);
        
        // Create a table with 4 columns
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);
        
        // Add headers
        addTableHeaderCell(table, "Employee ID", headerFont);
        addTableHeaderCell(table, "Employee Name", headerFont);
        addTableHeaderCell(table, "Department", headerFont);
        addTableHeaderCell(table, "Position", headerFont);
        
        // Add employee data
        addTableCell(table, detail.getEmployee().getEmployeeId(), valueFont);
        addTableCell(table, detail.getEmployee().getFullName(), valueFont);
        addTableCell(table, detail.getEmployee().getDepartment() != null ? 
            detail.getEmployee().getDepartment().getName() : "-", valueFont);
        addTableCell(table, detail.getEmployee().getPosition() != null ? 
            detail.getEmployee().getPosition() : "-", valueFont);
        
        document.add(table);
    }
    
    /**
     * Adds payment details section
     */
    private void addPaymentDetails(Document document, PayrollDetail detail) throws DocumentException {
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10);
        
        // Create a table with 2 columns
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);
        
        // Add payment details
        addTableHeaderCell(table, "Payment Information", headerFont, 2);
        
        addTableCell(table, "Payment Date:", headerFont);
        addTableCell(table, detail.getPaymentDate() != null ? 
            detail.getPaymentDate().toString() : "-", valueFont);
            
        addTableCell(table, "Payment Method:", headerFont);
        addTableCell(table, detail.getPaymentMethod() != null ? 
            detail.getPaymentMethod() : "-", valueFont);
            
        addTableCell(table, "Bank Account:", headerFont);
        addTableCell(table, detail.getEmployee().getBankAccountNumber() != null ? 
            detail.getEmployee().getBankAccountNumber() : "-", valueFont);
        
        document.add(table);
    }
    
    /**
     * Adds earnings and deductions section
     */
    private void addEarningsAndDeductions(Document document, PayrollDetail detail) throws DocumentException {
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10);
        
        // Create a table with 2 columns for earnings and deductions
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);
        
        // Set column widths
        float[] columnWidths = {50f, 50f};
        table.setWidths(columnWidths);
        
        // Add earnings section
        PdfPCell earningsCell = new PdfPCell(new Phrase("EARNINGS", headerFont));
        earningsCell.setBackgroundColor(new BaseColor(220, 220, 220));
        earningsCell.setBorder(Rectangle.NO_BORDER);
        table.addCell(earningsCell);
        
        PdfPCell deductionsCell = new PdfPCell(new Phrase("DEDUCTIONS", headerFont));
        deductionsCell.setBackgroundColor(new BaseColor(220, 220, 220));
        deductionsCell.setBorder(Rectangle.NO_BORDER);
        table.addCell(deductionsCell);
        
        // Add earnings items
        addEarningItem(table, "Basic Salary", detail.getBasicSalary(), valueFont);
        addDeductionItem(table, "Social Insurance", detail.getSocialInsurance(), valueFont);
        
        addEarningItem(table, "Overtime Pay", detail.getOvertimePay(), valueFont);
        addDeductionItem(table, "Health Insurance", detail.getHealthInsurance(), valueFont);
        
        addEarningItem(table, "Allowances", detail.getAllowance(), valueFont);
        addDeductionItem(table, "Unemployment Insurance", detail.getUnemploymentInsurance(), valueFont);
        
        addEarningItem(table, "Bonus", detail.getBonus(), valueFont);
        addDeductionItem(table, "Personal Income Tax", detail.getTaxAmount(), valueFont);
        
        addEarningItem(table, "Other Benefits", detail.getOtherBenefits(), valueFont);
        addDeductionItem(table, "Late Deduction", detail.getLateDeduction(), valueFont);
        
        addDeductionItem(table, "Other Deductions", detail.getOtherDeductions(), valueFont);
        
        document.add(table);
    }
    
    /**
     * Adds a summary section with net pay
     */
    private void addSummary(Document document, PayrollDetail detail) throws DocumentException {
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10);
        
        // Create a table with 2 columns
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(20);
        
        // Add summary header
        addTableHeaderCell(table, "SUMMARY", headerFont, 2);
        
        // Add total earnings
        BigDecimal totalEarnings = detail.getBasicSalary()
            .add(detail.getOvertimePay())
            .add(detail.getAllowance())
            .add(detail.getBonus())
            .add(detail.getOtherBenefits());
            
        addSummaryRow(table, "Total Earnings:", totalEarnings, headerFont, valueFont);
        
        // Add total deductions
        BigDecimal totalDeductions = detail.getSocialInsurance()
            .add(detail.getHealthInsurance())
            .add(detail.getUnemploymentInsurance())
            .add(detail.getTaxAmount())
            .add(detail.getLateDeduction())
            .add(detail.getOtherDeductions());
            
        addSummaryRow(table, "Total Deductions:", totalDeductions, headerFont, valueFont);
        
        // Add net pay
        addSummaryRow(table, "NET PAY:", detail.getNetSalary(), 
            new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD), 
            new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD));
        
        document.add(table);
    }
    
    /**
     * Adds the payslip footer
     */
    private void addPayslipFooter(Document document) throws DocumentException {
        Font footerFont = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC);
        
        Paragraph footer = new Paragraph("This is a computer-generated document. No signature is required.", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);
    }
    
    // Helper methods for PDF generation
    private void addTableHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new BaseColor(220, 220, 220));
        cell.setPadding(5);
        table.addCell(cell);
    }
    
    private void addTableHeaderCell(PdfPTable table, String text, Font font, int colspan) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new BaseColor(220, 220, 220));
        cell.setColspan(colspan);
        cell.setPadding(5);
        table.addCell(cell);
    }
    
    private void addTableCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        table.addCell(cell);
    }
    
    private void addEarningItem(PdfPTable table, String label, BigDecimal amount, Font font) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        
        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        table.addCell(labelCell);
        
        // Add an empty cell to balance the row in the deductions column
        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);
        table.addCell(emptyCell);
    }
    
    private void addDeductionItem(PdfPTable table, String label, BigDecimal amount, Font font) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        
        // Add an empty cell to balance the row in the earnings column
        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);
        table.addCell(emptyCell);
        
        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        table.addCell(labelCell);
    }
    
    private void addSummaryRow(PdfPTable table, String label, BigDecimal amount, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(
            String.format("%,.2f VND", amount != null ? amount : BigDecimal.ZERO), 
            valueFont
        ));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
    
    /**
     * Sends a payment confirmation email to the employee
     * @param detail The payroll detail containing payment information
     */
    private void sendPaymentNotification(PayrollDetail detail) {
        if (detail == null || detail.getEmployee() == null) {
            log.warn("Cannot send payment notification: payroll detail or employee is null");
            return;
        }
        
        try {
            // Format the payment details
            String periodName = detail.getPayrollPeriod() != null ? 
                detail.getPayrollPeriod().getName() : "Unknown Period";
            String paymentMethod = detail.getPaymentMethod() != null ? 
                detail.getPaymentMethod() : "Not Specified";
            String paymentDate = detail.getPaymentDate() != null ? 
                detail.getPaymentDate().toString() : "N/A";
            
            // Format the amount with currency
            String amount = detail.getNetSalary() != null ? 
                String.format("%,.2f VND", detail.getNetSalary()) : "0.00 VND";
            
            // Prepare the email content
            String subject = "Payment Confirmation: " + periodName;
            
            StringBuilder content = new StringBuilder();
            content.append("<html><body>");
            content.append("<h2>Payment Confirmation</h2>");
            content.append("<p>Dear ").append(detail.getEmployee().getFullName()).append(",</p>");
            content.append("<p>We are pleased to inform you that your salary payment has been processed successfully.</p>");
            content.append("<p><strong>Payment Details:</strong></p>");
            content.append("<ul>");
            content.append("<li><strong>Period:</strong> ").append(periodName).append("</li>");
            content.append("<li><strong>Amount:</strong> ").append(amount).append("</li>");
            content.append("<li><strong>Payment Method:</strong> ").append(paymentMethod).append("</li>");
            content.append("<li><strong>Payment Date:</strong> ").append(paymentDate).append("</li>");
            content.append("</ul>");
            content.append("<p>Your payslip is attached for your records.</p>");
            content.append("<p>If you have any questions about this payment, please contact the HR department.</p>");
            content.append("<p>Thank you for your hard work and dedication!</p>");
            content.append("<p>Best regards,<br>HR Department</p>");
            content.append("</body></html>");
            
            // Generate the payslip PDF
            byte[] payslipPdf = generatePayslip(detail.getId());
            
            // Send the email with the payslip attachment
            emailService.sendEmailWithAttachment(
                detail.getEmployee().getEmail(),
                subject,
                content.toString(),
                true, // isHtml
                "payslip_" + detail.getId() + ".pdf",
                payslipPdf,
                "application/pdf"
            );
            
            log.info("Payment notification sent to {} for payroll detail {}", 
                detail.getEmployee().getEmail(), detail.getId());
                
        } catch (Exception e) {
            log.error("Failed to send payment notification for payroll detail {}", detail.getId(), e);
            throw new RuntimeException("Failed to send payment notification", e);
        }
    }
    
    // Salary Structure Methods
    @Override
    @Transactional
    public SalaryStructureDTO createSalaryStructure(SalaryStructureDTO salaryStructureDTO, Long createdBy) {
        User employee = userRepository.findById(salaryStructureDTO.getEmployeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + salaryStructureDTO.getEmployeeId()));
        
        // Check for overlapping salary structures
        if (salaryStructureRepository.existsOverlapping(
            employee.getId(),
            salaryStructureDTO.getEffectiveFrom(),
            salaryStructureDTO.getEffectiveTo()
        )) {
            throw new IllegalStateException("Salary structure overlaps with an existing one for this employee");
        }
        
        SalaryStructure salaryStructure = payrollMapper.toSalaryStructure(salaryStructureDTO);
        salaryStructure.setEmployee(employee);
        salaryStructure.setCreatedBy(userRepository.getOne(createdBy));
        
        SalaryStructure saved = salaryStructureRepository.save(salaryStructure);
        log.info("Salary structure created for employee {} by user {}", employee.getId(), createdBy);
        
        return payrollMapper.toSalaryStructureDTO(saved);
    }

    @Override
    @Transactional
    public SalaryStructureDTO updateSalaryStructure(Long id, SalaryStructureDTO salaryStructureDTO, Long updatedBy) {
        SalaryStructure salaryStructure = salaryStructureRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Salary structure not found with id: " + id));
            
        // Cannot update if there are processed payrolls using this structure
        if (payrollDetailRepository.existsBySalaryStructureAndStatusNot(
            salaryStructure, 
            PayrollDetail.PayrollStatus.DRAFT
        )) {
{{ ... }}
        log.info("Salary structure {} updated by user {}", id, updatedBy);
        
        return payrollMapper.toSalaryStructureDTO(updated);
    }

    /**
     * Chấm công thủ công cho một nhân viên
     * @param employeeId ID của nhân viên
     * @param workDate Ngày làm việc
     * @param checkInTime Thời gian check-in
     * @param checkOutTime Thời gian check-out
     * @param status Trạng thái chấm công
     * @param notes Ghi chú (tùy chọn)
     * @param createdBy Người tạo
     * @return DTO của bản ghi chấm công
     */
    @Transactional
    public TimekeepingDTO manualClockIn(
        Long employeeId,
        LocalDate workDate,
        LocalDateTime checkInTime,
        LocalDateTime checkOutTime,
        TimekeepingStatus status,
        String notes,
        Long createdBy
    ) {
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        // Kiểm tra xem đã có bản ghi chấm công cho ngày này chưa
        if (timekeepingRepository.existsByEmployeeIdAndWorkDate(employeeId, workDate)) {
            throw new IllegalStateException("Timekeeping record already exists for this date");
        }
        
        // Tính tổng giờ làm việc
        double totalHours = 0;
        if (checkOutTime != null && checkInTime != null) {
            totalHours = Math.round((checkOutTime.toLocalTime().toSecondOfDay() - 
                                  checkInTime.toLocalTime().toSecondOfDay()) / 3600.0 * 100.0) / 100.0;
        }
        
        EmployeeTimekeeping timekeeping = new EmployeeTimekeeping();
        timekeeping.setEmployee(employee);
        timekeeping.setWorkDate(workDate);
        timekeeping.setCheckInTime(checkInTime);
        timekeeping.setCheckOutTime(checkOutTime);
        timekeeping.setTotalHours(totalHours);
        timekeeping.setStatus(status);
        timekeeping.setNotes(notes);
        timekeeping.setCreatedBy(userRepository.getOne(createdBy));
        
        EmployeeTimekeeping saved = timekeepingRepository.save(timekeeping);
        log.info("Manual timekeeping created for employee {} on date {}", employeeId, workDate);
        
        return payrollMapper.toTimekeepingDTO(saved);
    }
    
    /**
     * Chấm công tự động khi nhân viên đăng nhập hệ thống
     * @param employeeId ID của nhân viên
     * @param checkInTime Thời gian check-in
     * @param createdBy Người tạo
     * @return DTO của bản ghi chấm công
     */
    @Transactional
    public TimekeepingDTO autoClockIn(
        Long employeeId,
        LocalDateTime checkInTime,
        Long createdBy
    ) {
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        LocalDate workDate = checkInTime.toLocalDate();
        
        // Kiểm tra xem đã có bản ghi check-in cho ngày này chưa
        if (timekeepingRepository.existsByEmployeeIdAndWorkDateAndCheckInTimeNotNull(employeeId, workDate)) {
            throw new IllegalStateException("Employee has already clocked in today");
        }
        
        EmployeeTimekeeping timekeeping = new EmployeeTimekeeping();
        timekeeping.setEmployee(employee);
        timekeeping.setWorkDate(workDate);
        timekeeping.setCheckInTime(checkInTime);
        timekeeping.setStatus(determineTimekeepingStatus(checkInTime));
        timekeeping.setCreatedBy(userRepository.getOne(createdBy));
        
        EmployeeTimekeeping saved = timekeepingRepository.save(timekeeping);
        log.info("Auto timekeeping created for employee {} on date {}", employeeId, workDate);
        
        return payrollMapper.toTimekeepingDTO(saved);
    }
    
    /**
     * Chấm công tự động khi nhân viên đăng xuất hệ thống
     * @param employeeId ID của nhân viên
     * @param checkOutTime Thời gian check-out
     * @param createdBy Người tạo
     * @return DTO của bản ghi chấm công
     */
    @Transactional
    public TimekeepingDTO autoClockOut(
        Long employeeId,
        LocalDateTime checkOutTime,
        Long createdBy
    ) {
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        LocalDate workDate = checkOutTime.toLocalDate();
        
        // Tìm bản ghi check-in tương ứng
        EmployeeTimekeeping timekeeping = timekeepingRepository.findByEmployeeIdAndWorkDateAndCheckInTimeNotNull(
            employeeId,
            workDate
        ).orElseThrow(() -> new IllegalStateException("No check-in record found for today"));
        
        // Cập nhật thời gian check-out và tính tổng giờ làm việc
        timekeeping.setCheckOutTime(checkOutTime);
        timekeeping.setTotalHours(calculateWorkingHours(
            timekeeping.getCheckInTime(),
            checkOutTime
        ));
        timekeeping.setUpdatedBy(userRepository.getOne(createdBy));
        
        EmployeeTimekeeping saved = timekeepingRepository.save(timekeeping);
        log.info("Auto timekeeping updated for employee {} on date {}", employeeId, workDate);
        
        return payrollMapper.toTimekeepingDTO(saved);
    }
    
    /**
     * Xác định trạng thái chấm công dựa vào thời gian check-in
     * @param checkInTime Thời gian check-in
     * @return Trạng thái chấm công
     */
    private TimekeepingStatus determineTimekeepingStatus(LocalDateTime checkInTime) {
        // Giờ làm việc chuẩn: 8:00 - 17:00
        int standardStartTime = 8;
        int standardEndTime = 17;
        
        int checkInHour = checkInTime.getHour();
        
        if (checkInHour < standardStartTime) {
            return TimekeepingStatus.ON_TIME;
        } else if (checkInHour >= standardStartTime && checkInHour < standardStartTime + 2) {
            return TimekeepingStatus.LATE;
        } else {
            return TimekeepingStatus.ABSENT;
        }
    }
    
    /**
     * Tính tổng giờ làm việc từ thời gian check-in và check-out
     * @param checkInTime Thời gian check-in
     * @param checkOutTime Thời gian check-out
     * @return Tổng số giờ làm việc
     */
    private double calculateWorkingHours(LocalDateTime checkInTime, LocalDateTime checkOutTime) {
        long seconds = Math.abs(checkOutTime.toLocalTime().toSecondOfDay() - 
                              checkInTime.toLocalTime().toSecondOfDay());
        return Math.round(seconds / 3600.0 * 100.0) / 100.0;
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryStructureDTO getSalaryStructureById(Long id) {
        return salaryStructureRepository.findById(id)
            .map(payrollMapper::toSalaryStructureDTO)
{{ ... }}
            .orElseThrow(() -> new ResourceNotFoundException("Salary structure not found with id: " + id));
    }

    @Override
    @Transactional
    public PayrollDetailDTO processPayment(Long id, String paymentMethod, LocalDate paymentDate, Long processedBy) {
        // Get the payroll detail
        PayrollDetail detail = payrollDetailRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll detail not found with id: " + id));
            
        // Validate payment method
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }
        
        // Validate payment date
        if (paymentDate == null) {
            paymentDate = LocalDate.now();
        }
        
        // Check if payroll is approved
        if (detail.getStatus() != PayrollDetail.PayrollStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED payroll details can be processed for payment");
        }
        
        // Only HR/Admin can process payments
        boolean isHrOrAdmin = userRepository.existsByIdAndRoles_NameIn(
            processedBy, 
            List.of("ROLE_HR", "ROLE_ADMIN")
        );
        
        if (!isHrOrAdmin) {
            throw new SecurityException("Not authorized to process payments");
        }
        
        // Update payment details
        detail.setPaymentMethod(paymentMethod);
        detail.setPaymentDate(paymentDate);
        detail.setStatus(PayrollDetail.PayrollStatus.PAID);
        detail.setUpdatedBy(userRepository.getOne(processedBy));
        
        // Save the updated detail
        PayrollDetail saved = payrollDetailRepository.save(detail);
        log.info("Payment processed for payroll detail {} by user {}", id, processedBy);
        
        // Send payment notification
        try {
            sendPaymentNotification(saved);
        } catch (Exception e) {
            log.error("Failed to send payment notification for payroll detail {}", id, e);
        }
        
        return payrollMapper.toPayrollDetailDTO(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SalaryStructureDTO> getEmployeeSalaryStructures(Long employeeId) {
        return salaryStructureRepository.findByEmployeeIdOrderByEffectiveFromDesc(employeeId).stream()
            .map(payrollMapper::toSalaryStructureDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryStructureDTO getCurrentSalaryStructure(Long employeeId) {
        return salaryStructureRepository.findCurrentForEmployee(employeeId, LocalDate.now())
            .map(payrollMapper::toSalaryStructureDTO)
            .orElseThrow(() -> new ResourceNotFoundException("No active salary structure found for employee: " + employeeId));
    }

    // Payroll Calculation Methods
    @Override
    @Transactional(readOnly = true)
    public PayrollCalculationDTO calculatePayroll(Long employeeId, LocalDate startDate, LocalDate endDate) {
        // Get employee
        User employee = userRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        // Get salary structure effective for the period
        SalaryStructure salaryStructure = salaryStructureRepository.findForEmployeeInPeriod(
            employeeId, 
            startDate, 
            endDate
        ).orElseThrow(() -> new IllegalStateException(
            "No salary structure found for employee " + employeeId + " in the specified period"
        ));
        
        // Calculate working days and leave days
        int workingDays = calculateWorkingDays(employee, startDate, endDate);
        int leaveDays = calculateLeaveDays(employee, startDate, endDate);
        
        // Calculate basic salary
        BigDecimal dailyRate = salaryStructure.getBasicSalary()
            .divide(new BigDecimal(STANDARD_WORKING_DAYS), 2, RoundingMode.HALF_UP);
            
        BigDecimal basicSalary = dailyRate.multiply(new BigDecimal(workingDays));
        
        // Calculate allowances
        BigDecimal totalAllowances = salaryStructure.getHousingAllowance()
            .add(salaryStructure.getTransportationAllowance())
            .add(salaryStructure.getMealAllowance())
            .add(salaryStructure.getOtherAllowance());
            
        // Calculate gross salary
        BigDecimal grossSalary = basicSalary.add(totalAllowances);
        
        // Calculate social insurance (8% of basic salary, capped at 20x base salary)
        BigDecimal socialInsurance = basicSalary.multiply(SOCIAL_INSURANCE_RATE)
            .min(salaryStructure.getBasicSalary().multiply(new BigDecimal(20)));
            
        // Calculate health insurance (1.5% of basic salary)
        BigDecimal healthInsurance = basicSalary.multiply(HEALTH_INSURANCE_RATE);
        
        // Calculate unemployment insurance (1% of basic salary, capped at 20x base salary)
        BigDecimal unemploymentInsurance = basicSalary.multiply(UNEMPLOYMENT_INSURANCE_RATE)
            .min(salaryStructure.getBasicSalary().multiply(new BigDecimal(20)));
            
        // Calculate personal income tax
        BigDecimal taxableIncome = grossSalary
            .subtract(socialInsurance)
            .subtract(healthInsurance)
            .subtract(unemploymentInsurance)
            .subtract(PERSONAL_DEDUCTION)
            .subtract(DEPENDENT_DEDUCTION.multiply(new BigDecimal(employee.getDependentsCount())));
            
        BigDecimal personalIncomeTax = calculatePersonalIncomeTax(taxableIncome);
        
        // Calculate net salary
        BigDecimal netSalary = grossSalary
            .subtract(socialInsurance)
            .subtract(healthInsurance)
            .subtract(unemploymentInsurance)
            .subtract(personalIncomeTax);
        
        // Create and return DTO
        PayrollCalculationDTO calculation = new PayrollCalculationDTO();
        calculation.setEmployeeId(employeeId);
        calculation.setEmployeeName(employee.getFullName());
        calculation.setStartDate(startDate);
        calculation.setEndDate(endDate);
        calculation.setWorkingDays(workingDays);
        calculation.setLeaveDays(leaveDays);
        calculation.setBasicSalary(basicSalary);
        calculation.setAllowances(totalAllowances);
        calculation.setGrossSalary(grossSalary);
        calculation.setSocialInsurance(socialInsurance);
        calculation.setHealthInsurance(healthInsurance);
        calculation.setUnemploymentInsurance(unemploymentInsurance);
        calculation.setPersonalIncomeTax(personalIncomeTax);
        calculation.setNetSalary(netSalary);
        
        return calculation;
    }
    
    // Scheduled Tasks
    @Scheduled(cron = "0 0 0 25 * ?") // Run at midnight on the 25th of each month
    @Transactional
    public void processMonthlyPayroll() {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.withDayOfMonth(1);
        LocalDate endDate = today.withDayOfMonth(today.lengthOfMonth());
        
        // Check if payroll period already exists
        if (payrollPeriodRepository.existsOverlapping(startDate, endDate, null)) {
            log.info("Payroll period for {} to {} already exists, skipping...", startDate, endDate);
            return;
        }
        
        // Create payroll period
        PayrollPeriodDTO periodDTO = new PayrollPeriodDTO();
        periodDTO.setName("Lương tháng " + today.getMonthValue() + "/" + today.getYear());
        periodDTO.setStartDate(startDate);
        periodDTO.setEndDate(endDate);
        periodDTO.setDescription("Tính lương tháng " + today.getMonthValue() + "/" + today.getYear());
        
        // Create and process payroll period
        PayrollPeriodDTO created = createPayrollPeriod(periodDTO, 1L); // Using system user ID 1
        processPayrollPeriod(created.getId(), 1L);
        
        log.info("Scheduled monthly payroll processed for period: {} to {}", startDate, endDate);
    }
    
    // Helper method to calculate working days between two dates
    private int calculateWorkingDays(User employee, LocalDate startDate, LocalDate endDate) {
        // Implementation depends on your business logic
        // This is a simplified version
        int workingDays = 0;
        LocalDate date = startDate;
        
        while (!date.isAfter(endDate)) {
            // Check if it's a working day (Monday to Friday)
            if (date.getDayOfWeek().getValue() <= 5) { // 1 = Monday, 7 = Sunday
                workingDays++;
            }
            date = date.plusDays(1);
        }
        
        return workingDays;
    }
    
    // Helper method to calculate leave days between two dates
    private int calculateLeaveDays(User employee, LocalDate startDate, LocalDate endDate) {
        // Get all approved leave requests for this employee in the period
        List<LeaveRequest> leaves = leaveRequestRepository.findByEmployeeAndStatusAndDateRange(
            employee.getId(),
            LeaveRequest.LeaveStatus.APPROVED,
            startDate,
            endDate
        );
        
        // Calculate total leave days (excluding weekends)
        int leaveDays = 0;
        
        for (LeaveRequest leave : leaves) {
            LocalDate leaveStart = leave.getStartDate().isBefore(startDate) ? startDate : leave.getStartDate();
            LocalDate leaveEnd = leave.getEndDate().isAfter(endDate) ? endDate : leave.getEndDate();
            
            LocalDate date = leaveStart;
            while (!date.isAfter(leaveEnd)) {
                // Only count weekdays
                if (date.getDayOfWeek().getValue() <= 5) {
                    leaveDays++;
                }
                date = date.plusDays(1);
            }
        }
        
        return leaveDays;
    }
}
