package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.PaymentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface PaymentService extends BaseService<PaymentDTO, Long> {
    Page<PaymentDTO> findByStudentId(Long studentId, Pageable pageable);
    Page<PaymentDTO> findByFeeId(Long feeId, Pageable pageable);
    Page<PaymentDTO> findByStatus(String status, Pageable pageable);
    Page<PaymentDTO> findByPaymentMethod(String paymentMethod, Pageable pageable);
    Page<PaymentDTO> findByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    Page<PaymentDTO> findPaymentsByPayer(String payerName, Pageable pageable);
    Page<PaymentDTO> findPaymentsByReference(String reference, Pageable pageable);
    BigDecimal getTotalPaymentsByStudentId(Long studentId);
    BigDecimal getTotalPaymentsByFeeId(Long feeId);
    Map<String, Object> getPaymentSummary(Long paymentId);
    Map<String, Object> getStudentPaymentSummary(Long studentId);
    Map<String, Object> getPaymentStatistics();
    PaymentDTO processPayment(PaymentDTO paymentDTO);
    PaymentDTO processOnlinePayment(PaymentDTO paymentDTO);
    PaymentDTO processOfflinePayment(PaymentDTO paymentDTO);
    PaymentDTO verifyPayment(Long paymentId, String verifiedBy);
    PaymentDTO rejectPayment(Long paymentId, String reason, String rejectedBy);
    PaymentDTO refundPayment(Long paymentId, BigDecimal amount, String reason);
    PaymentDTO reversePayment(Long paymentId, String reason);
    PaymentDTO splitPayment(Long paymentId, List<Long> feeIds);
    PaymentDTO applyPaymentToFees(Long paymentId, Map<Long, BigDecimal> feeAmounts);
    PaymentDTO generateReceipt(Long paymentId);
    PaymentDTO sendReceipt(Long paymentId, String email);
    byte[] exportReceiptToPdf(Long paymentId);
    byte[] exportPaymentsToExcel(LocalDateTime startDate, LocalDateTime endDate);
    byte[] exportPaymentReportToPdf(LocalDateTime startDate, LocalDateTime endDate);
    List<PaymentDTO> findUnverifiedPayments();
    List<PaymentDTO> findFailedPayments();
    List<PaymentDTO> findRefundedPayments();
    Map<String, Object> getDailyCollectionReport(LocalDate date);
    Map<String, Object> getMonthlyCollectionReport(int year, int month);
    Map<String, Object> getYearlyCollectionReport(int year);
    Map<String, Object> getPaymentMethodStatistics(LocalDate startDate, LocalDate endDate);
    void processRecurringPayments();
    void processPendingPayments();
    void sendPaymentReminders();
    void sendPaymentConfirmations();
    void generatePaymentReports();
}
