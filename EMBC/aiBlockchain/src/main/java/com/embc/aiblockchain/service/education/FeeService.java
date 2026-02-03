package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.FeeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FeeService extends BaseService<FeeDTO, Long> {
    Page<FeeDTO> findByStudentId(Long studentId, Pageable pageable);
    Page<FeeDTO> findByClassId(Long classId, Pageable pageable);
    Page<FeeDTO> findByFeeType(String feeType, Pageable pageable);
    Page<FeeDTO> findByStatus(String status, Pageable pageable);
    Page<FeeDTO> findByDueDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable);
    Page<FeeDTO> findOverdueFees(Pageable pageable);
    BigDecimal getTotalFeesByStudentId(Long studentId);
    BigDecimal getTotalPaidByStudentId(Long studentId);
    BigDecimal getTotalDueByStudentId(Long studentId);
    Map<String, Object> getFeeSummary(Long feeId);
    Map<String, Object> getStudentFeeSummary(Long studentId);
    Map<String, Object> getClassFeeSummary(Long classId);
    Map<String, Object> getFeeStatistics();
    List<FeeDTO> generateFeesForClass(Long classId, Long feeTemplateId);
    List<FeeDTO> generateFeesForStudent(Long studentId, Long feeTemplateId);
    FeeDTO waiveFee(Long feeId, BigDecimal amount, String reason);
    FeeDTO applyDiscount(Long feeId, BigDecimal amount, String discountCode);
    FeeDTO reverseDiscount(Long feeId);
    FeeDTO extendDueDate(Long feeId, LocalDate newDueDate);
    FeeDTO splitFee(Long feeId, int numberOfInstallments);
    FeeDTO mergeFees(List<Long> feeIds);
    FeeDTO transferFee(Long feeId, Long newStudentId);
    FeeDTO lockFee(Long feeId);
    FeeDTO unlockFee(Long feeId);
    FeeDTO markAsPaid(Long feeId, String paymentReference);
    FeeDTO markAsUnpaid(Long feeId);
    FeeDTO refundFee(Long feeId, BigDecimal amount, String reason);
    List<FeeDTO> findFeesForInvoice(Long invoiceId);
    List<FeeDTO> findFeesForReceipt(Long receiptId);
    FeeDTO recalculateFee(Long feeId);
    FeeDTO updateFeeAmount(Long feeId, BigDecimal newAmount);
    List<FeeDTO> findFeesByAcademicYear(Long academicYearId);
    List<FeeDTO> findFeesBySemester(Long semesterId);
    Map<String, Object> getFeeCollectionReport(LocalDate startDate, LocalDate endDate);
    byte[] exportFeesToExcel();
    byte[] exportFeeReportToPdf(Long feeId);
    void sendFeeReminders();
    void processRecurringFees();
    void generateFeeStatements();
}
