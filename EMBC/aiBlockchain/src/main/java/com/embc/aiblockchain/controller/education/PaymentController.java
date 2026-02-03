package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.PaymentDTO;
import com.embc.aiblockchain.dto.education.PaymentReceiptDTO;
import com.embc.aiblockchain.service.education.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/education/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentDTO> processPayment(@RequestBody PaymentDTO paymentDTO) {
        return ResponseEntity.ok(paymentService.processPayment(paymentDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<PaymentDTO>> getAllPayments(Pageable pageable) {
        return ResponseEntity.ok(paymentService.findAll(pageable));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PaymentDTO> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(paymentService.updatePaymentStatus(id, status, notes));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<Void> refundPayment(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal amount,
            @RequestParam String reason) {
        paymentService.refundPayment(id, amount != null ? amount : paymentService.findById(id).getAmount(), reason);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Page<PaymentDTO>> getPaymentsByStudent(
            @PathVariable Long studentId,
            Pageable pageable) {
        return ResponseEntity.ok(paymentService.findByStudentId(studentId, pageable));
    }

    @GetMapping("/fee/{feeId}")
    public ResponseEntity<Page<PaymentDTO>> getPaymentsByFee(
            @PathVariable Long feeId,
            Pageable pageable) {
        return ResponseEntity.ok(paymentService.findByFeeId(feeId, pageable));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<PaymentDTO>> getPaymentsByStatus(
            @PathVariable String status,
            Pageable pageable) {
        return ResponseEntity.ok(paymentService.findByStatus(status, pageable));
    }

    @GetMapping("/date-range")
    public ResponseEntity<Page<PaymentDTO>> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        return ResponseEntity.ok(paymentService.findByDateRange(startDate, endDate, pageable));
    }

    @GetMapping("/method/{method}")
    public ResponseEntity<Page<PaymentDTO>> getPaymentsByMethod(
            @PathVariable String method,
            Pageable pageable) {
        return ResponseEntity.ok(paymentService.findByPaymentMethod(method, pageable));
    }

    @GetMapping("/student/{studentId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(paymentService.getTotalPaymentsByStudent(studentId));
    }

    @GetMapping("/fee/{feeId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsByFee(@PathVariable Long feeId) {
        return ResponseEntity.ok(paymentService.getTotalPaymentsByFee(feeId));
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<PaymentReceiptDTO> generateReceipt(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.generateReceipt(id));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getPaymentStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        return ResponseEntity.ok(paymentService.getPaymentStatistics(start, end));
    }

    @PostMapping("/process-scheduled")
    public ResponseEntity<Void> processScheduledPayments() {
        paymentService.processScheduledPayments();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reconcile")
    public ResponseEntity<Void> reconcilePayments() {
        paymentService.reconcilePayments();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unreconciled")
    public ResponseEntity<?> getUnreconciledPayments() {
        return ResponseEntity.ok(paymentService.findUnreconciledPayments());
    }

    @PostMapping("/export-to-accounting")
    public ResponseEntity<Void> exportPaymentsToAccountingSystem() {
        paymentService.exportPaymentsToAccountingSystem();
        return ResponseEntity.ok().build();
    }
}
