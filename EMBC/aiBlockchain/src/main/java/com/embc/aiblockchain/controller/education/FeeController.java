package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.FeeDTO;
import com.embc.aiblockchain.dto.education.FeePaymentDTO;
import com.embc.aiblockchain.service.education.FeeService;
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
@RequestMapping("/api/education/fees")
@RequiredArgsConstructor
public class FeeController {

    private final FeeService feeService;

    @PostMapping
    public ResponseEntity<FeeDTO> createFee(@RequestBody FeeDTO feeDTO) {
        return ResponseEntity.ok(feeService.createFee(feeDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeeDTO> getFeeById(@PathVariable Long id) {
        return ResponseEntity.ok(feeService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<FeeDTO>> getAllFees(Pageable pageable) {
        return ResponseEntity.ok(feeService.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeeDTO> updateFee(
            @PathVariable Long id,
            @RequestBody FeeDTO feeDTO) {
        return ResponseEntity.ok(feeService.updateFee(id, feeDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFee(@PathVariable Long id) {
        feeService.deleteFee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Page<FeeDTO>> getFeesByStudent(
            @PathVariable Long studentId,
            @RequestParam(required = false) Boolean activeOnly,
            Pageable pageable) {
        return ResponseEntity.ok(feeService.findByStudentId(studentId, activeOnly, pageable));
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<Page<FeeDTO>> getFeesByClass(
            @PathVariable Long classId,
            @RequestParam(required = false) Boolean activeOnly,
            Pageable pageable) {
        return ResponseEntity.ok(feeService.findByClassId(classId, activeOnly, pageable));
    }

    @GetMapping("/type/{feeType}")
    public ResponseEntity<Page<FeeDTO>> getFeesByType(
            @PathVariable String feeType,
            @RequestParam(required = false) Boolean activeOnly,
            Pageable pageable) {
        return ResponseEntity.ok(feeService.findByFeeType(feeType, activeOnly, pageable));
    }

    @GetMapping("/due-date")
    public ResponseEntity<Page<FeeDTO>> getFeesByDueDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Boolean activeOnly,
            Pageable pageable) {
        return ResponseEntity.ok(feeService.findByDueDateBetween(startDate, endDate, activeOnly, pageable));
    }

    @PostMapping("/{feeId}/installment-plan")
    public ResponseEntity<FeeDTO> createInstallmentPlan(
            @PathVariable Long feeId,
            @RequestParam int numberOfInstallments,
            @RequestParam(required = false) String frequency) {
        return ResponseEntity.ok(feeService.createInstallmentPlan(feeId, numberOfInstallments, frequency));
    }

    @PostMapping("/{feeId}/payments")
    public ResponseEntity<FeeDTO> recordPayment(
            @PathVariable Long feeId,
            @RequestBody FeePaymentDTO paymentDTO) {
        return ResponseEntity.ok(feeService.recordPayment(paymentDTO));
    }

    @PutMapping("/payments/{paymentId}")
    public ResponseEntity<FeeDTO> updatePayment(
            @PathVariable Long paymentId,
            @RequestBody FeePaymentDTO paymentDTO) {
        return ResponseEntity.ok(feeService.updatePayment(paymentId, paymentDTO));
    }

    @DeleteMapping("/payments/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long paymentId) {
        feeService.deletePayment(paymentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{feeId}/waive")
    public ResponseEntity<FeeDTO> waiveFee(
            @PathVariable Long feeId,
            @RequestParam(required = false) BigDecimal amount,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(feeService.waiveFee(feeId, amount, reason));
    }

    @PostMapping("/{feeId}/refund")
    public ResponseEntity<FeeDTO> processRefund(
            @PathVariable Long feeId,
            @RequestParam BigDecimal amount,
            @RequestParam String reason) {
        return ResponseEntity.ok(feeService.recordRefund(feeId, amount, reason));
    }

    @GetMapping("/{feeId}/balance")
    public ResponseEntity<BigDecimal> getOutstandingBalance(@PathVariable Long feeId) {
        return ResponseEntity.ok(feeService.calculateOutstandingBalance(feeId));
    }

    @GetMapping("/{feeId}/summary")
    public ResponseEntity<Map<String, Object>> getFeeSummary(@PathVariable Long feeId) {
        return ResponseEntity.ok(feeService.getFeeSummary(feeId));
    }

    @PostMapping("/batch")
    public ResponseEntity<Integer> createFeesInBulk(@RequestBody FeeDTO feeTemplate) {
        return ResponseEntity.ok(feeService.createFeesInBulk(feeTemplate));
    }

    @PostMapping("/{feeId}/apply-late-fee")
    public ResponseEntity<FeeDTO> applyLateFee(
            @PathVariable Long feeId,
            @RequestParam(required = false) BigDecimal amount,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(feeService.applyLateFee(feeId, amount, reason));
    }

    @PostMapping("/send-reminders")
    public ResponseEntity<Integer> sendPaymentReminders() {
        return ResponseEntity.ok(feeService.sendPaymentReminders());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getFeeStatistics(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String feeType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(feeService.getFeeStatistics(classId, feeType, startDate, endDate));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFeesToExcel(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String feeType,
            @RequestParam(required = false) Boolean activeOnly) {
        byte[] excelBytes = feeService.exportFeesToExcel(classId, feeType, activeOnly);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=fees_export.xlsx")
                .body(excelBytes);
    }
}
