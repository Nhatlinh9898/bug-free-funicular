package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Payment;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentDTO extends BaseDTO {
    private Long id;
    
    @NotNull(message = "Fee ID is required")
    private Long feeId;
    private String feeName;
    private FeeDTO.FeeType feeType;
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    private String studentName;
    private String studentCode;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    @NotNull(message = "Payment date is required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentDate = LocalDateTime.now();
    
    @NotNull(message = "Payment method is required")
    private Payment.PaymentMethod paymentMethod;
    
    private String transactionId;
    private String receiptNumber;
    
    @NotBlank(message = "Payer name is required")
    private String payerName;
    
    @Email(message = "Invalid email format")
    private String payerEmail;
    
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Invalid phone number format")
    private String payerPhone;
    
    private String notes;
    
    @NotNull(message = "Status is required")
    private Payment.PaymentStatus status = Payment.PaymentStatus.PENDING;
    
    private Long receivedById;
    private String receivedByName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedAt;
    private String verifiedBy;
    
    // For response only
    private String formattedPaymentDate;
    private String formattedAmount;
    private String statusLabel;
    private String paymentMethodLabel;
    
    // For filtering
    private LocalDateTime paymentDateFrom;
    private LocalDateTime paymentDateTo;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Boolean verifiedOnly = false;
    private Boolean unverifiedOnly = false;
    
    // For batch operations
    private List<Long> paymentIds;
}
