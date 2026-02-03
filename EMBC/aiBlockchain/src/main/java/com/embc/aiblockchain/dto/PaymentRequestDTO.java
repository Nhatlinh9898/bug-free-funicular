package com.embc.aiblockchain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * DTO for payment request data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Payment request details")
public class PaymentRequestDTO {
    
    @NotBlank(message = "Payment method is required")
    @ApiModelProperty(required = true, example = "credit_card", 
                     value = "Payment method (e.g., credit_card, paypal, etc.)")
    private String paymentMethod;
    
    @NotBlank(message = "Payment token is required")
    @ApiModelProperty(required = true, 
                     value = "Payment token or nonce from the payment processor")
    private String paymentToken;
    
    @ApiModelProperty("Amount to charge (if different from order total)")
    private BigDecimal amount;
    
    @ApiModelProperty("Currency code (default: USD)")
    private String currency;
    
    @ApiModelProperty("Save payment method for future use")
    private boolean savePaymentMethod;
    
    @ApiModelProperty("Billing address ID (if different from order billing address)")
    private Long billingAddressId;
    
    @ApiModelProperty("Additional payment metadata")
    private Object metadata;
    
    @ApiModelProperty("IP address of the customer")
    private String customerIp;
    
    @ApiModelProperty("ID of the saved payment method to use")
    private String savedPaymentMethodId;
}
