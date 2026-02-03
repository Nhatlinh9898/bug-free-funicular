package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Fee;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FeeDTO extends BaseDTO {
    private Long id;
    
    @NotBlank(message = "Fee name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    @NotNull(message = "Fee type is required")
    private Fee.FeeType feeType;
    
    @NotNull(message = "Frequency is required")
    private Fee.FeeFrequency frequency;
    
    @NotNull(message = "Due date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    private Long academicYearId;
    private String academicYearName;
    
    private Long classId;
    private String className;
    
    private Long studentId;
    private String studentName;
    private String studentCode;
    
    private boolean isActive = true;
    private boolean isRequired = true;
    
    // For response only
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private BigDecimal remainingAmount = BigDecimal.ZERO;
    private String paymentStatus; // PAID, PARTIAL, UNPAID, OVERDUE
    private boolean isOverdue = false;
    private Integer daysOverdue = 0;
    
    private List<PaymentDTO> payments;
    
    // For filtering
    private LocalDate dueDateFrom;
    private LocalDate dueDateTo;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Boolean activeOnly = true;
    private Boolean unpaidOnly = false;
    private Boolean overdueOnly = false;
    
    // For batch operations
    private List<Long> feeIds;
}
