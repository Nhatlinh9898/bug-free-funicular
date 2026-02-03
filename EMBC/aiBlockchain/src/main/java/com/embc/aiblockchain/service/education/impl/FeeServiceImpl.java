package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.FeeDTO;
import com.embc.aiblockchain.dto.education.FeePaymentDTO;
import com.embc.aiblockchain.dto.education.InstallmentPlanDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.exception.ValidationException;
import com.embc.aiblockchain.mapper.FeeMapper;
import com.embc.aiblockchain.model.education.Fee;
import com.embc.aiblockchain.model.education.FeePayment;
import com.embc.aiblockchain.model.education.InstallmentPlan;
import com.embc.aiblockchain.model.enums.FeeStatus;
import com.embc.aiblockchain.model.enums.PaymentStatus;
import com.embc.aiblockchain.repository.education.FeePaymentRepository;
import com.embc.aiblockchain.repository.education.FeeRepository;
import com.embc.aiblockchain.repository.education.InstallmentPlanRepository;
import com.embc.aiblockchain.service.education.FeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeeServiceImpl implements FeeService {

    private final FeeRepository feeRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final InstallmentPlanRepository installmentPlanRepository;
    private final FeeMapper feeMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<FeeDTO> findAll(Pageable pageable) {
        log.debug("Fetching all fees with pagination: {}", pageable);
        return feeRepository.findAll(pageable)
                .map(feeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FeeDTO findById(Long id) {
        log.debug("Fetching fee with id: {}", id);
        return feeRepository.findById(id)
                .map(feeMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Fee", "id", id));
    }

    @Override
    @Transactional
    public FeeDTO createFee(FeeDTO feeDTO) {
        log.debug("Creating new fee: {}", feeDTO);
        
        // Validate fee data
        validateFee(feeDTO);
        
        // Convert DTO to entity
        Fee fee = feeMapper.toEntity(feeDTO);
        
        // Set default values
        if (fee.getStatus() == null) {
            fee.setStatus(FeeStatus.UNPAID);
        }
        
        if (fee.getDueDate() == null) {
            fee.setDueDate(LocalDate.now().plusDays(30)); // Default due in 30 days
        }
        
        // Save fee
        Fee savedFee = feeRepository.save(fee);
        log.info("Created fee with id: {}", savedFee.getId());
        
        // If this is an installment plan fee, create the installments
        if (savedFee.getIsInstallment() && savedFee.getInstallmentCount() > 1) {
            createInstallmentPlan(savedFee);
        }
        
        return feeMapper.toDto(savedFee);
    }

    @Override
    @Transactional
    public FeeDTO updateFee(Long id, FeeDTO feeDTO) {
        log.debug("Updating fee with id {}: {}", id, feeDTO);
        
        Fee existingFee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee", "id", id));
        
        // Validate update
        if (existingFee.getStatus() == FeeStatus.PAID) {
            throw new ValidationException("Cannot update a fee that has already been paid");
        }
        
        // Update fields from DTO
        feeMapper.updateFromDto(feeDTO, existingFee);
        
        // Recalculate amount paid if needed
        if (feeDTO.getAmountPaid() != null) {
            updateFeePaymentStatus(existingFee);
        }
        
        // Save updated fee
        Fee updatedFee = feeRepository.save(existingFee);
        log.info("Updated fee with id: {}", id);
        
        return feeMapper.toDto(updatedFee);
    }

    @Override
    @Transactional
    public void deleteFee(Long id) {
        log.debug("Deleting fee with id: {}", id);
        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee", "id", id));
        
        if (fee.getStatus() == FeeStatus.PAID) {
            throw new ValidationException("Cannot delete a fee that has already been paid");
        }
        
        // Delete related payments and installments
        feePaymentRepository.deleteByFeeId(id);
        installmentPlanRepository.deleteByFeeId(id);
        
        feeRepository.delete(fee);
        log.info("Deleted fee with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FeeDTO> findByStudentId(Long studentId, Pageable pageable) {
        log.debug("Fetching fees for student id: {}, page: {}", studentId, pageable);
        return feeRepository.findByStudentId(studentId, pageable)
                .map(feeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FeeDTO> findByStatus(String status, Pageable pageable) {
        log.debug("Fetching fees with status: {}, page: {}", status, pageable);
        return feeRepository.findByStatus(FeeStatus.valueOf(status.toUpperCase()), pageable)
                .map(feeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FeeDTO> findByDueDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching fees due between {} and {}, page: {}", startDate, endDate, pageable);
        return feeRepository.findByDueDateBetween(startDate, endDate, pageable)
                .map(feeMapper::toDto);
    }

    @Override
    @Transactional
    public FeePaymentDTO recordPayment(FeePaymentDTO paymentDTO) {
        log.debug("Recording payment: {}", paymentDTO);
        
        // Validate payment
        validatePayment(paymentDTO);
        
        // Get the fee
        Fee fee = feeRepository.findById(paymentDTO.getFeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Fee", "id", paymentDTO.getFeeId()));
        
        // Create payment
        FeePayment payment = new FeePayment();
        payment.setFee(fee);
        payment.setAmount(paymentDTO.getAmount());
        payment.setPaymentDate(paymentDTO.getPaymentDate() != null ? paymentDTO.getPaymentDate() : LocalDate.now());
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setTransactionId(paymentDTO.getTransactionId());
        payment.setNotes(paymentDTO.getNotes());
        payment.setRecordedBy(paymentDTO.getRecordedBy());
        payment.setRecordedAt(LocalDateTime.now());
        
        // Save payment
        FeePayment savedPayment = feePaymentRepository.save(payment);
        log.info("Recorded payment with id: {} for fee: {}", savedPayment.getId(), fee.getId());
        
        // Update fee payment status
        updateFeePaymentStatus(fee);
        
        // If this is part of an installment plan, update the installment
        if (fee.getIsInstallment()) {
            updateInstallmentPayment(fee, payment);
        }
        
        return toPaymentDto(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeePaymentDTO> getPaymentHistory(Long feeId) {
        log.debug("Fetching payment history for fee id: {}", feeId);
        return feePaymentRepository.findByFeeIdOrderByPaymentDateDesc(feeId).stream()
                .map(this::toPaymentDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FeePaymentDTO updatePayment(Long paymentId, FeePaymentDTO paymentDTO) {
        log.debug("Updating payment with id: {}", paymentId);
        
        FeePayment payment = feePaymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("FeePayment", "id", paymentId));
        
        // Update payment details
        if (paymentDTO.getAmount() != null) {
            payment.setAmount(paymentDTO.getAmount());
        }
        if (paymentDTO.getPaymentDate() != null) {
            payment.setPaymentDate(paymentDTO.getPaymentDate());
        }
        if (paymentDTO.getPaymentMethod() != null) {
            payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        }
        if (paymentDTO.getTransactionId() != null) {
            payment.setTransactionId(paymentDTO.getTransactionId());
        }
        if (paymentDTO.getNotes() != null) {
            payment.setNotes(paymentDTO.getNotes());
        }
        
        // Save updated payment
        FeePayment updatedPayment = feePaymentRepository.save(payment);
        
        // Update fee payment status
        updateFeePaymentStatus(payment.getFee());
        
        log.info("Updated payment with id: {}", paymentId);
        return toPaymentDto(updatedPayment);
    }

    @Override
    @Transactional
    public void deletePayment(Long paymentId) {
        log.debug("Deleting payment with id: {}", paymentId);
        FeePayment payment = feePaymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("FeePayment", "id", paymentId));
        
        Fee fee = payment.getFee();
        
        // Delete payment
        feePaymentRepository.delete(payment);
        
        // Update fee payment status
        updateFeePaymentStatus(fee);
        
        log.info("Deleted payment with id: {}", paymentId);
    }

    @Override
    @Transactional(readOnly = true)
    public InstallmentPlanDTO getInstallmentPlan(Long feeId) {
        log.debug("Fetching installment plan for fee id: {}", feeId);
        InstallmentPlan plan = installmentPlanRepository.findByFeeId(feeId)
                .orElseThrow(() -> new ResourceNotFoundException("InstallmentPlan", "feeId", feeId));
        
        return toInstallmentPlanDto(plan);
    }

    @Override
    @Transactional
    public InstallmentPlanDTO createInstallmentPlan(InstallmentPlanDTO planDTO) {
        log.debug("Creating installment plan: {}", planDTO);
        
        // Validate installment plan
        validateInstallmentPlan(planDTO);
        
        // Get the fee
        Fee fee = feeRepository.findById(planDTO.getFeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Fee", "id", planDTO.getFeeId()));
        
        // Create installment plan
        InstallmentPlan plan = new InstallmentPlan();
        plan.setFee(fee);
        plan.setNumberOfInstallments(planDTO.getNumberOfInstallments());
        plan.setFrequency(planDTO.getFrequency());
        plan.setStartDate(planDTO.getStartDate());
        plan.setInterestRate(planDTO.getInterestRate() != null ? planDTO.getInterestRate() : BigDecimal.ZERO);
        
        // Calculate installment amounts
        BigDecimal totalAmount = fee.getTotalAmount();
        BigDecimal installmentAmount = totalAmount.divide(
                BigDecimal.valueOf(planDTO.getNumberOfInstallments()),
                2, RoundingMode.HALF_UP);
        
        plan.setInstallmentAmount(installmentAmount);
        
        // Generate installments
        List<InstallmentPlan.Installment> installments = new ArrayList<>();
        LocalDate dueDate = planDTO.getStartDate();
        
        for (int i = 0; i < planDTO.getNumberOfInstallments(); i++) {
            InstallmentPlan.Installment installment = new InstallmentPlan.Installment();
            installment.setInstallmentNumber(i + 1);
            installment.setDueDate(dueDate);
            installment.setAmount(installmentAmount);
            installment.setStatus(PaymentStatus.PENDING);
            installments.add(installment);
            
            // Calculate next due date based on frequency
            switch (planDTO.getFrequency()) {
                case WEEKLY:
                    dueDate = dueDate.plusWeeks(1);
                    break;
                case BIWEEKLY:
                    dueDate = dueDate.plusWeeks(2);
                    break;
                case MONTHLY:
                default:
                    dueDate = dueDate.plusMonths(1);
                    break;
            }
        }
        
        plan.setInstallments(installments);
        plan.setEndDate(dueDate);
        
        // Save installment plan
        InstallmentPlan savedPlan = installmentPlanRepository.save(plan);
        
        // Update fee to mark as installment
        fee.setIsInstallment(true);
        fee.setInstallmentCount(planDTO.getNumberOfInstallments());
        feeRepository.save(fee);
        
        log.info("Created installment plan with id: {} for fee: {}", savedPlan.getId(), fee.getId());
        return toInstallmentPlanDto(savedPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getOutstandingBalance(Long studentId) {
        log.debug("Calculating outstanding balance for student id: {}", studentId);
        
        List<Fee> fees = feeRepository.findByStudentId(studentId);
        BigDecimal totalOutstanding = BigDecimal.ZERO;
        
        for (Fee fee : fees) {
            if (fee.getStatus() != FeeStatus.PAID) {
                totalOutstanding = totalOutstanding.add(
                        fee.getTotalAmount().subtract(fee.getAmountPaid() != null ? fee.getAmountPaid() : BigDecimal.ZERO));
            }
        }
        
        return totalOutstanding;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getFeeSummary(Long studentId) {
        log.debug("Generating fee summary for student id: {}", studentId);
        
        Map<String, Object> summary = new HashMap<>();
        List<Fee> fees = feeRepository.findByStudentId(studentId);
        
        BigDecimal totalFees = fees.stream()
                .map(Fee::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalPaid = fees.stream()
                .map(fee -> fee.getAmountPaid() != null ? fee.getAmountPaid() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalOutstanding = totalFees.subtract(totalPaid);
        
        long paidCount = fees.stream()
                .filter(fee -> fee.getStatus() == FeeStatus.PAID)
                .count();
        
        long overdueCount = fees.stream()
                .filter(fee -> fee.getStatus() == FeeStatus.OVERDUE)
                .count();
        
        summary.put("totalFees", totalFees);
        summary.put("totalPaid", totalPaid);
        summary.put("totalOutstanding", totalOutstanding);
        summary.put("totalFeesCount", fees.size());
        summary.put("paidFeesCount", paidCount);
        summary.put("unpaidFeesCount", fees.size() - paidCount);
        summary.put("overdueFeesCount", overdueCount);
        
        return summary;
    }

    @Override
    @Transactional
    public void generateFeeStatements() {
        log.debug("Generating fee statements");
        // Implementation would generate and send fee statements to students/parents
    }

    @Override
    @Transactional
    public void processLateFees() {
        log.debug("Processing late fees");
        
        LocalDate today = LocalDate.now();
        List<Fee> overdueFees = feeRepository.findByDueDateBeforeAndStatusNot(today, FeeStatus.PAID);
        
        for (Fee fee : overdueFees) {
            if (fee.getStatus() != FeeStatus.OVERDUE) {
                // Apply late fee if configured
                if (fee.getLateFeeAmount() != null && fee.getLateFeeAmount().compareTo(BigDecimal.ZERO) > 0) {
                    fee.setTotalAmount(fee.getTotalAmount().add(fee.getLateFeeAmount()));
                    fee.setNotes((fee.getNotes() != null ? fee.getNotes() + "\n" : "") +
                            "Late fee applied on " + LocalDate.now());
                }
                
                fee.setStatus(FeeStatus.OVERDUE);
                feeRepository.save(fee);
                
                log.info("Marked fee {} as OVERDUE", fee.getId());
            }
        }
    }

    @Override
    @Transactional
    public void sendPaymentReminders() {
        log.debug("Sending payment reminders");
        // Implementation would send reminders for upcoming or overdue payments
    }

    private void validateFee(FeeDTO feeDTO) {
        if (feeDTO.getStudentId() == null) {
            throw new ValidationException("Student ID is required");
        }
        
        if (feeDTO.getTotalAmount() == null || feeDTO.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Total amount must be greater than zero");
        }
        
        if (feeDTO.getFeeType() == null) {
            throw new ValidationException("Fee type is required");
        }
        
        if (feeDTO.getAcademicYearId() == null) {
            throw new ValidationException("Academic year is required");
        }
    }
    
    private void validatePayment(FeePaymentDTO paymentDTO) {
        if (paymentDTO.getFeeId() == null) {
            throw new ValidationException("Fee ID is required");
        }
        
        if (paymentDTO.getAmount() == null || paymentDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Payment amount must be greater than zero");
        }
        
        if (paymentDTO.getPaymentMethod() == null) {
            throw new ValidationException("Payment method is required");
        }
    }
    
    private void validateInstallmentPlan(InstallmentPlanDTO planDTO) {
        if (planDTO.getFeeId() == null) {
            throw new ValidationException("Fee ID is required");
        }
        
        if (planDTO.getNumberOfInstallments() == null || planDTO.getNumberOfInstallments() <= 1) {
            throw new ValidationException("Number of installments must be greater than 1");
        }
        
        if (planDTO.getStartDate() == null) {
            throw new ValidationException("Start date is required");
        }
        
        if (planDTO.getFrequency() == null) {
            throw new ValidationException("Payment frequency is required");
        }
    }
    
    private void updateFeePaymentStatus(Fee fee) {
        // Calculate total paid amount
        BigDecimal totalPaid = feePaymentRepository.sumAmountByFeeId(fee.getId())
                .orElse(BigDecimal.ZERO);
        
        fee.setAmountPaid(totalPaid);
        
        // Update status based on payment
        if (totalPaid.compareTo(BigDecimal.ZERO) == 0) {
            fee.setStatus(FeeStatus.UNPAID);
        } else if (totalPaid.compareTo(fee.getTotalAmount()) >= 0) {
            fee.setStatus(FeeStatus.PAID);
            fee.setPaidAt(LocalDateTime.now());
        } else {
            fee.setStatus(FeeStatus.PARTIALLY_PAID);
        }
        
        // Check if overdue
        if (fee.getStatus() != FeeStatus.PAID && LocalDate.now().isAfter(fee.getDueDate())) {
            fee.setStatus(FeeStatus.OVERDUE);
        }
        
        feeRepository.save(fee);
    }
    
    private void updateInstallmentPayment(Fee fee, FeePayment payment) {
        InstallmentPlan plan = installmentPlanRepository.findByFeeId(fee.getId())
                .orElseThrow(() -> new ResourceNotFoundException("InstallmentPlan", "feeId", fee.getId()));
        
        // Find the earliest unpaid installment
        Optional<InstallmentPlan.Installment> installmentOpt = plan.getInstallments().stream()
                .filter(i -> i.getStatus() == PaymentStatus.PENDING)
                .min(Comparator.comparing(InstallmentPlan.Installment::getDueDate));
        
        if (installmentOpt.isPresent()) {
            InstallmentPlan.Installment installment = installmentOpt.get();
            BigDecimal remainingAmount = payment.getAmount();
            
            // Apply payment to installments until fully allocated
            while (remainingAmount.compareTo(BigDecimal.ZERO) > 0 && installment != null) {
                BigDecimal amountToApply = remainingAmount.min(installment.getAmount()
                        .subtract(installment.getAmountPaid() != null ? installment.getAmountPaid() : BigDecimal.ZERO));
                
                // Update installment
                if (installment.getAmountPaid() == null) {
                    installment.setAmountPaid(BigDecimal.ZERO);
                }
                installment.setAmountPaid(installment.getAmountPaid().add(amountToApply));
                
                if (installment.getAmountPaid().compareTo(installment.getAmount()) >= 0) {
                    installment.setStatus(PaymentStatus.PAID);
                    installment.setPaidAt(LocalDateTime.now());
                } else {
                    installment.setStatus(PaymentStatus.PARTIALLY_PAID);
                }
                
                remainingAmount = remainingAmount.subtract(amountToApply);
                
                // Move to next installment if there's remaining amount
                if (remainingAmount.compareTo(BigDecimal.ZERO) > 0) {
                    installment = plan.getInstallments().stream()
                            .filter(i -> i.getStatus() == PaymentStatus.PENDING)
                            .min(Comparator.comparing(InstallmentPlan.Installment::getDueDate))
                            .orElse(null);
                }
            }
            
            // Save updated plan
            installmentPlanRepository.save(plan);
        }
    }
    
    private void createInstallmentPlan(Fee fee) {
        InstallmentPlan plan = new InstallmentPlan();
        plan.setFee(fee);
        plan.setNumberOfInstallments(fee.getInstallmentCount());
        plan.setFrequency(InstallmentPlan.PaymentFrequency.MONTHLY); // Default frequency
        plan.setStartDate(LocalDate.now().plusMonths(1)); // Start next month
        
        // Calculate installment amount
        BigDecimal installmentAmount = fee.getTotalAmount().divide(
                BigDecimal.valueOf(fee.getInstallmentCount()),
                2, RoundingMode.HALF_UP);
        
        plan.setInstallmentAmount(installmentAmount);
        
        // Generate installments
        List<InstallmentPlan.Installment> installments = new ArrayList<>();
        LocalDate dueDate = plan.getStartDate();
        
        for (int i = 0; i < fee.getInstallmentCount(); i++) {
            InstallmentPlan.Installment installment = new InstallmentPlan.Installment();
            installment.setInstallmentNumber(i + 1);
            installment.setDueDate(dueDate);
            installment.setAmount(installmentAmount);
            installment.setStatus(PaymentStatus.PENDING);
            installments.add(installment);
            
            // Next month
            dueDate = dueDate.plusMonths(1);
        }
        
        plan.setInstallments(installments);
        plan.setEndDate(dueDate.minusMonths(1));
        
        // Save installment plan
        installmentPlanRepository.save(plan);
        log.info("Created installment plan for fee: {}", fee.getId());
    }
    
    private FeePaymentDTO toPaymentDto(FeePayment payment) {
        if (payment == null) {
            return null;
        }
        
        FeePaymentDTO dto = new FeePaymentDTO();
        dto.setId(payment.getId());
        dto.setFeeId(payment.getFee().getId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setTransactionId(payment.getTransactionId());
        dto.setNotes(payment.getNotes());
        dto.setRecordedBy(payment.getRecordedBy());
        dto.setRecordedAt(payment.getRecordedAt());
        
        return dto;
    }
    
    private InstallmentPlanDTO toInstallmentPlanDto(InstallmentPlan plan) {
        if (plan == null) {
            return null;
        }
        
        InstallmentPlanDTO dto = new InstallmentPlanDTO();
        dto.setId(plan.getId());
        dto.setFeeId(plan.getFee().getId());
        dto.setNumberOfInstallments(plan.getNumberOfInstallments());
        dto.setFrequency(plan.getFrequency());
        dto.setInstallmentAmount(plan.getInstallmentAmount());
        dto.setInterestRate(plan.getInterestRate());
        dto.setStartDate(plan.getStartDate());
        dto.setEndDate(plan.getEndDate());
        
        // Map installments
        if (plan.getInstallments() != null) {
            List<InstallmentPlanDTO.InstallmentDTO> installmentDTOs = plan.getInstallments().stream()
                    .map(this::toInstallmentDto)
                    .collect(Collectors.toList());
            dto.setInstallments(installmentDTOs);
        }
        
        return dto;
    }
    
    private InstallmentPlanDTO.InstallmentDTO toInstallmentDto(InstallmentPlan.Installment installment) {
        if (installment == null) {
            return null;
        }
        
        InstallmentPlanDTO.InstallmentDTO dto = new InstallmentPlanDTO.InstallmentDTO();
        dto.setInstallmentNumber(installment.getInstallmentNumber());
        dto.setDueDate(installment.getDueDate());
        dto.setAmount(installment.getAmount());
        dto.setAmountPaid(installment.getAmountPaid());
        dto.setStatus(installment.getStatus());
        dto.setPaidAt(installment.getPaidAt());
        
        return dto;
    }
}
