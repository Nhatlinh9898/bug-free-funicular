package com.embc.aiblockchain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for payment response data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Payment response details")
public class PaymentResponseDTO {
    
    @ApiModelProperty("Whether the payment was successful")
    private boolean success;
    
    @ApiModelProperty("Transaction ID from the payment processor")
    private String transactionId;
    
    @ApiModelProperty("Amount that was charged/refunded")
    private BigDecimal amount;
    
    @ApiModelProperty("Currency code (e.g., USD, EUR)")
    private String currency;
    
    @ApiModelProperty("Timestamp of the transaction")
    private LocalDateTime timestamp;
    
    @ApiModelProperty("Status message or error description")
    private String message;
    
    @ApiModelProperty("Payment method used")
    private String paymentMethod;
    
    @ApiModelProperty("Last 4 digits of the card (if applicable)")
    private String lastFourDigits;
    
    @ApiModelProperty("Card brand (if applicable)")
    private String cardBrand;
    
    @ApiModelProperty("Expiration month (if applicable)")
    private Integer expiryMonth;
    
    @ApiModelProperty("Expiration year (if applicable)")
    private Integer expiryYear;
    
    @ApiModelProperty("Whether the payment method was saved for future use")
    private boolean paymentMethodSaved;
    
    @ApiModelProperty("ID of the saved payment method (if saved)")
    private String savedPaymentMethodId;
    
    @ApiModelProperty("Additional metadata from the payment processor")
    private Object metadata;
    
    @ApiModelProperty("AVS (Address Verification Service) check result")
    private String avsCheck;
    
    @ApiModelProperty("CVV check result")
    private String cvvCheck;
    
    @ApiModelProperty("Whether this is a test transaction")
    private boolean testMode;
    
    @ApiModelProperty("Processor-specific response code")
    private String processorResponseCode;
    
    @ApiModelProperty("Processor-specific response message")
    private String processorResponseMessage;
    
    @ApiModelProperty("Risk evaluation from the payment processor")
    private String riskEvaluation;
}
