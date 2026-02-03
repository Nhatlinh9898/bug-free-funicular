package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long>, JpaSpecificationExecutor<Payment> {
    List<Payment> findByStudentId(Long studentId);
    List<Payment> findByFeeId(Long feeId);
    List<Payment> findByPaymentDateBetween(LocalDateTime start, LocalDateTime end);
    List<Payment> findByStatus(Payment.PaymentStatus status);
    boolean existsByTransactionId(String transactionId);
    boolean existsByReceiptNumber(String receiptNumber);
}
