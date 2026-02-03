package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.PaymentDTO;
import com.embc.aiblockchain.dto.education.PaymentReceiptDTO;
import com.embc.aiblockchain.exception.PaymentProcessingException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.PaymentMapper;
import com.embc.aiblockchain.model.education.Payment;
import com.embc.aiblockchain.model.enums.PaymentMethod;
import com.embc.aiblockchain.model.enums.PaymentStatus;
import com.embc.aiblockchain.repository.education.PaymentRepository;
import com.embc.aiblockchain.service.education.PaymentService;
import com.embc.aiblockchain.service.integration.PaymentGatewayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentGatewayService paymentGatewayService; // External payment gateway integration
    private final FeeServiceImpl feeService; // For updating fee status

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentDTO> findAll(Pageable pageable) {
        log.debug("Fetching all payments with pagination: {}", pageable);
        return paymentRepository.findAll(pageable)
                .map(paymentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDTO findById(Long id) {
        log.debug("Fetching payment with id: {}", id);
        return paymentRepository.findById(id)
                .map(paymentMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));
    }

    @Override
    @Transactional
    public PaymentDTO processPayment(PaymentDTO paymentDTO) {
        log.debug("Processing payment: {}", paymentDTO);
        
        // Validate payment
        validatePayment(paymentDTO);
        
        // Create payment entity
        Payment payment = paymentMapper.toEntity(paymentDTO);
        
        // Set default values
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDate.now());
        }
        
        if (payment.getTransactionTime() == null) {
            payment.setTransactionTime(LocalDateTime.now());
        }
        
        // Process payment based on payment method
        try {
            Payment processedPayment = processPaymentBasedOnMethod(payment);
            Payment savedPayment = paymentRepository.save(processedPayment);
            
            // Update related fee status if applicable
            if (savedPayment.getFeeId() != null) {
                feeService.recordPayment(convertToFeePaymentDTO(savedPayment));
            }
            
            log.info("Processed payment with id: {}", savedPayment.getId());
            return paymentMapper.toDto(savedPayment);
            
        } catch (Exception e) {
            log.error("Payment processing failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Payment processing failed: " + e.getMessage());
        }
    }
    
    private Payment processPaymentBasedOnMethod(Payment payment) {
        switch (payment.getPaymentMethod()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
            case PAYPAL:
            case STRIPE:
                // Process through payment gateway
                return processOnlinePayment(payment);
                
            case BANK_TRANSFER:
                // Mark as pending until confirmed by bank
                payment.setStatus(PaymentStatus.PENDING);
                payment.setTransactionId("BANK_" + UUID.randomUUID().toString());
                return payment;
                
            case CASH:
            case CHECK:
            case MONEY_ORDER:
                // Manual verification required
                payment.setStatus(PaymentStatus.PENDING_VERIFICATION);
                payment.setTransactionId("MANUAL_" + UUID.randomUUID().toString());
                return payment;
                
            case SCHOLARSHIP:
            case FINANCIAL_AID:
                // Special handling for financial aid/scholarship
                payment.setStatus(PaymentStatus.APPROVAL_REQUIRED);
                payment.setTransactionId("AID_" + UUID.randomUUID().toString());
                return payment;
                
            default:
                throw new PaymentProcessingException("Unsupported payment method: " + payment.getPaymentMethod());
        }
    }
    
    private Payment processOnlinePayment(Payment payment) {
        try {
            // Process payment through payment gateway
            PaymentGatewayService.PaymentResponse response = paymentGatewayService.processPayment(
                    payment.getAmount(),
                    payment.getPaymentMethod().name(),
                    payment.getPaymentDetails()
            );
            
            // Update payment with gateway response
            payment.setTransactionId(response.getTransactionId());
            payment.setGatewayResponse(response.getResponseCode());
            payment.setStatus(response.isSuccess() ? PaymentStatus.COMPLETED : PaymentStatus.FAILED);
            
            if (!response.isSuccess()) {
                payment.setFailureReason(response.getErrorMessage());
            }
            
            return payment;
            
        } catch (Exception e) {
            log.error("Online payment processing failed: {}", e.getMessage(), e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            return payment;
        }
    }

    @Override
    @Transactional
    public PaymentDTO updatePaymentStatus(Long paymentId, String status, String notes) {
        log.debug("Updating payment status for id: {} to {}", paymentId, status);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        
        // Validate status transition
        PaymentStatus newStatus = PaymentStatus.valueOf(status.toUpperCase());
        validateStatusTransition(payment.getStatus(), newStatus);
        
        // Update status
        payment.setStatus(newStatus);
        payment.setStatusUpdatedAt(LocalDateTime.now());
        
        // Add notes if provided
        if (notes != null && !notes.trim().isEmpty()) {
            String updatedNotes = payment.getNotes() != null ? 
                    payment.getNotes() + "\n" + notes : notes;
            payment.setNotes(updatedNotes);
        }
        
        // If payment is now completed, update related fee
        if (newStatus == PaymentStatus.COMPLETED && payment.getFeeId() != null) {
            feeService.recordPayment(convertToFeePaymentDTO(payment));
        }
        
        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Updated payment status for id: {} to {}", paymentId, status);
        
        return paymentMapper.toDto(updatedPayment);
    }

    @Override
    @Transactional
    public void refundPayment(Long paymentId, BigDecimal amount, String reason) {
        log.debug("Processing refund for payment id: {}, amount: {}, reason: {}", paymentId, amount, reason);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        
        // Validate refund
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentProcessingException("Only completed payments can be refunded");
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.compareTo(payment.getAmount()) > 0) {
            throw new PaymentProcessingException("Invalid refund amount");
        }
        
        // Process refund through payment gateway if it was an online payment
        if (isOnlinePayment(payment.getPaymentMethod())) {
            try {
                PaymentGatewayService.RefundResponse response = paymentGatewayService.processRefund(
                        payment.getTransactionId(),
                        amount,
                        reason
                );
                
                if (!response.isSuccess()) {
                    throw new PaymentProcessingException("Refund failed: " + response.getErrorMessage());
                }
                
                // Create refund record
                Payment refund = new Payment();
                refund.setStudentId(payment.getStudentId());
                refund.setFeeId(payment.getFeeId());
                refund.setAmount(amount.negate()); // Negative amount for refund
                refund.setPaymentMethod(payment.getPaymentMethod());
                refund.setPaymentDate(LocalDate.now());
                refund.setTransactionTime(LocalDateTime.now());
                refund.setTransactionId("REFUND_" + payment.getTransactionId());
                refund.setStatus(PaymentStatus.REFUNDED);
                refund.setNotes("Refund for payment " + paymentId + ". Reason: " + reason);
                refund.setParentPayment(payment);
                
                paymentRepository.save(refund);
                
                // Update original payment
                payment.setRefundedAmount(amount);
                payment.setStatus(amount.compareTo(payment.getAmount()) == 0 ? 
                        PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
                paymentRepository.save(payment);
                
                // Update fee if applicable
                if (payment.getFeeId() != null) {
                    feeService.recordRefund(payment.getFeeId(), amount, "Refund for payment " + paymentId);
                }
                
                log.info("Processed refund of {} for payment id: {}", amount, paymentId);
                
            } catch (Exception e) {
                log.error("Refund processing failed: {}", e.getMessage(), e);
                throw new PaymentProcessingException("Refund processing failed: " + e.getMessage());
            }
        } else {
            // Manual refund process
            Payment refund = new Payment();
            refund.setStudentId(payment.getStudentId());
            refund.setFeeId(payment.getFeeId());
            refund.setAmount(amount.negate());
            refund.setPaymentMethod(payment.getPaymentMethod());
            refund.setPaymentDate(LocalDate.now());
            refund.setTransactionTime(LocalDateTime.now());
            refund.setTransactionId("MANUAL_REFUND_" + UUID.randomUUID().toString());
            refund.setStatus(PaymentStatus.REFUNDED);
            refund.setNotes("Manual refund for payment " + paymentId + ". Reason: " + reason);
            refund.setParentPayment(payment);
            
            paymentRepository.save(refund);
            
            // Update original payment
            payment.setRefundedAmount(amount);
            payment.setStatus(amount.compareTo(payment.getAmount()) == 0 ? 
                    PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
            paymentRepository.save(payment);
            
            // Update fee if applicable
            if (payment.getFeeId() != null) {
                feeService.recordRefund(payment.getFeeId(), amount, "Manual refund for payment " + paymentId);
            }
            
            log.info("Processed manual refund of {} for payment id: {}", amount, paymentId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentDTO> findByStudentId(Long studentId, Pageable pageable) {
        log.debug("Fetching payments for student id: {}, page: {}", studentId, pageable);
        return paymentRepository.findByStudentIdOrderByPaymentDateDesc(studentId, pageable)
                .map(paymentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentDTO> findByFeeId(Long feeId, Pageable pageable) {
        log.debug("Fetching payments for fee id: {}, page: {}", feeId, pageable);
        return paymentRepository.findByFeeIdOrderByPaymentDateDesc(feeId, pageable)
                .map(paymentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentDTO> findByStatus(String status, Pageable pageable) {
        log.debug("Fetching payments with status: {}, page: {}", status, pageable);
        return paymentRepository.findByStatus(PaymentStatus.valueOf(status.toUpperCase()), pageable)
                .map(paymentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentDTO> findByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching payments between {} and {}, page: {}", startDate, endDate, pageable);
        return paymentRepository.findByPaymentDateBetweenOrderByPaymentDateDesc(startDate, endDate, pageable)
                .map(paymentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentDTO> findByPaymentMethod(String method, Pageable pageable) {
        log.debug("Fetching payments with method: {}, page: {}", method, pageable);
        return paymentRepository.findByPaymentMethod(PaymentMethod.valueOf(method.toUpperCase()), pageable)
                .map(paymentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPaymentsByStudent(Long studentId) {
        log.debug("Calculating total payments for student id: {}", studentId);
        return paymentRepository.sumAmountByStudentId(studentId)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPaymentsByFee(Long feeId) {
        log.debug("Calculating total payments for fee id: {}", feeId);
        return paymentRepository.sumAmountByFeeId(feeId)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentReceiptDTO generateReceipt(Long paymentId) {
        log.debug("Generating receipt for payment id: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        
        PaymentReceiptDTO receipt = new PaymentReceiptDTO();
        receipt.setReceiptNumber("RCPT-" + paymentId);
        receipt.setPaymentDate(payment.getPaymentDate());
        receipt.setStudentId(payment.getStudentId());
        receipt.setStudentName(getStudentName(payment.getStudentId())); // Implement this method
        receipt.setFeeId(payment.getFeeId());
        receipt.setFeeDescription(getFeeDescription(payment.getFeeId())); // Implement this method
        receipt.setAmount(payment.getAmount());
        receipt.setPaymentMethod(payment.getPaymentMethod().name());
        receipt.setTransactionId(payment.getTransactionId());
        receipt.setStatus(payment.getStatus().name());
        receipt.setNotes(payment.getNotes());
        
        // Add additional receipt details as needed
        
        return receipt;
    }
    
    // Helper methods
    private void validatePayment(PaymentDTO paymentDTO) {
        if (paymentDTO.getStudentId() == null) {
            throw new PaymentProcessingException("Student ID is required");
        }
        
        if (paymentDTO.getAmount() == null || paymentDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentProcessingException("Payment amount must be greater than zero");
        }
        
        if (paymentDTO.getPaymentMethod() == null) {
            throw new PaymentProcessingException("Payment method is required");
        }
        
        // Additional validation based on payment method
        if (isOnlinePayment(paymentDTO.getPaymentMethod()) && 
                (paymentDTO.getPaymentDetails() == null || paymentDTO.getPaymentDetails().trim().isEmpty())) {
            throw new PaymentProcessingException("Payment details are required for " + paymentDTO.getPaymentMethod());
        }
    }
    
    private boolean isOnlinePayment(PaymentMethod method) {
        return method == PaymentMethod.CREDIT_CARD || 
               method == PaymentMethod.DEBIT_CARD ||
               method == PaymentMethod.PAYPAL ||
               method == PaymentMethod.STRIPE;
    }
    
    private void validateStatusTransition(PaymentStatus currentStatus, PaymentStatus newStatus) {
        // Define valid status transitions
        Map<PaymentStatus, List<PaymentStatus>> validTransitions = new HashMap<>();
        
        validTransitions.put(PaymentStatus.PENDING, 
                Arrays.asList(PaymentStatus.COMPLETED, PaymentStatus.FAILED, PaymentStatus.CANCELLED));
        
        validTransitions.put(PaymentStatus.PENDING_VERIFICATION, 
                Arrays.asList(PaymentStatus.COMPLETED, PaymentStatus.REJECTED, PaymentStatus.CANCELLED));
        
        validTransitions.put(PaymentStatus.APPROVAL_REQUIRED, 
                Arrays.asList(PaymentStatus.APPROVED, PaymentStatus.REJECTED, PaymentStatus.CANCELLED));
        
        validTransitions.put(PaymentStatus.APPROVED, 
                Collections.singletonList(PaymentStatus.COMPLETED));
        
        validTransitions.put(PaymentStatus.COMPLETED, 
                Arrays.asList(PaymentStatus.REFUNDED, PaymentStatus.PARTIALLY_REFUNDED));
        
        // Check if transition is valid
        List<PaymentStatus> allowedTransitions = validTransitions.getOrDefault(currentStatus, Collections.emptyList());
        if (!allowedTransitions.contains(newStatus)) {
            throw new PaymentProcessingException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }
    
    private String getStudentName(Long studentId) {
        // Implement to retrieve student name from user service
        return "Student Name"; // Placeholder
    }
    
    private String getFeeDescription(Long feeId) {
        // Implement to retrieve fee description from fee service
        return "Fee Description"; // Placeholder
    }
    
    private com.embc.aiblockchain.dto.education.FeePaymentDTO convertToFeePaymentDTO(Payment payment) {
        com.embc.aiblockchain.dto.education.FeePaymentDTO dto = new com.embc.aiblockchain.dto.education.FeePaymentDTO();
        dto.setFeeId(payment.getFeeId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod().name());
        dto.setTransactionId(payment.getTransactionId());
        dto.setNotes(payment.getNotes());
        dto.setRecordedBy(payment.getRecordedBy());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentStatistics(LocalDate startDate, LocalDate endDate) {
        log.debug("Generating payment statistics between {} and {}", startDate, endDate);
        
        Map<String, Object> stats = new HashMap<>();
        
        // Total payments in period
        BigDecimal totalPayments = paymentRepository.sumAmountByPaymentDateBetween(startDate, endDate)
                .orElse(BigDecimal.ZERO);
        stats.put("totalPayments", totalPayments);
        
        // Count of payments
        long paymentCount = paymentRepository.countByPaymentDateBetween(startDate, endDate);
        stats.put("paymentCount", paymentCount);
        
        // Average payment amount
        BigDecimal averagePayment = paymentCount > 0 ? 
                totalPayments.divide(BigDecimal.valueOf(paymentCount), 2, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;
        stats.put("averagePayment", averagePayment);
        
        // Payment methods distribution
        Map<String, Long> methodDistribution = new HashMap<>();
        List<Object[]> methodCounts = paymentRepository.countByPaymentMethodAndPaymentDateBetween(startDate, endDate);
        for (Object[] row : methodCounts) {
            methodDistribution.put(
                    ((PaymentMethod) row[0]).name(),
                    (Long) row[1]
            );
        }
        stats.put("paymentMethodDistribution", methodDistribution);
        
        // Daily payment totals
        Map<LocalDate, BigDecimal> dailyTotals = new HashMap<>();
        List<Object[]> dailySums = paymentRepository.sumAmountGroupByPaymentDateBetween(startDate, endDate);
        for (Object[] row : dailySums) {
            dailyTotals.put(
                    (LocalDate) row[0],
                    (BigDecimal) row[1]
            );
        }
        stats.put("dailyPaymentTotals", dailyTotals);
        
        // Payment status distribution
        Map<String, Long> statusDistribution = new HashMap<>();
        List<Object[]> statusCounts = paymentRepository.countByStatusAndPaymentDateBetween(startDate, endDate);
        for (Object[] row : statusCounts) {
            statusDistribution.put(
                    ((PaymentStatus) row[0]).name(),
                    (Long) row[1]
            );
        }
        stats.put("paymentStatusDistribution", statusDistribution);
        
        // Top payers
        List<Map<String, Object>> topPayers = new ArrayList<>();
        List<Object[]> payerSums = paymentRepository.sumAmountByStudentIdAndPaymentDateBetween(startDate, endDate, 10);
        for (Object[] row : payerSums) {
            Map<String, Object> payer = new HashMap<>();
            payer.put("studentId", row[0]);
            payer.put("totalPaid", row[1]);
            payer.put("paymentCount", row[2]);
            topPayers.add(payer);
        }
        stats.put("topPayers", topPayers);
        
        // Payment success rate
        long successfulPayments = paymentRepository.countByStatusAndPaymentDateBetween(PaymentStatus.COMPLETED, startDate, endDate);
        double successRate = paymentCount > 0 ? (double) successfulPayments / paymentCount * 100 : 0;
        stats.put("successRate", Math.round(successRate * 100.0) / 100.0);
        
        // Refund statistics
        BigDecimal totalRefunds = paymentRepository.sumRefundedAmountByPaymentDateBetween(startDate, endDate)
                .orElse(BigDecimal.ZERO);
        stats.put("totalRefunds", totalRefunds);
        
        // Net revenue
        stats.put("netRevenue", totalPayments.subtract(totalRefunds));
        
        return stats;
    }

    @Override
    @Transactional
    public void processScheduledPayments() {
        log.debug("Processing scheduled payments");
        // Implementation would process recurring/scheduled payments
    }

    @Override
    @Transactional
    public void reconcilePayments() {
        log.debug("Reconciling payments");
        // Implementation would reconcile payments with payment gateway
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDTO> findUnreconciledPayments() {
        log.debug("Finding unreconciled payments");
        return paymentRepository.findByIsReconciledFalse().stream()
                .map(paymentMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void exportPaymentsToAccountingSystem() {
        log.debug("Exporting payments to accounting system");
        // Implementation would export payment data to accounting system
    }
}
