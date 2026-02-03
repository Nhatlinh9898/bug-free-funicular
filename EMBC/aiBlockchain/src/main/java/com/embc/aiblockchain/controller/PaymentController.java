package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ApiResponse;
import com.embc.aiblockchain.dto.PaymentRequestDTO;
import com.embc.aiblockchain.dto.PaymentResponseDTO;
import com.embc.aiblockchain.exception.PaymentProcessingException;
import com.embc.aiblockchain.service.OrderService;
import com.embc.aiblockchain.service.PaymentService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * REST controller for handling payment processing.
 */
@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Api(tags = "Payment Processing")
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderService orderService;

    /**
     * Process payment for an order.
     *
     * @param orderId the ID of the order to process payment for
     * @param paymentRequest payment details
     * @return payment response
     */
    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('USER')")
    @ApiOperation(value = "Process payment for an order", 
                 notes = "Processes a payment for the specified order")
    @ApiResponses({
        @ApiResponse(code = 200, message = "Payment processed successfully"),
        @ApiResponse(code = 400, message = "Invalid payment request"),
        @ApiResponse(code = 401, message = "Unauthorized"),
        @ApiResponse(code = 403, message = "Access denied"),
        @ApiResponse(code = 404, message = "Order not found")
    })
    public ResponseEntity<ApiResponse<PaymentResponseDTO>> processPayment(
            @ApiParam(value = "Order ID", required = true) @PathVariable Long orderId,
            @Valid @RequestBody PaymentRequestDTO paymentRequest) {
        
        log.info("Processing payment for order ID: {}", orderId);
        
        // In a real app, you would verify the order exists and belongs to the current user
        // and that it's in a state that can be paid for
        
        PaymentResponseDTO paymentResponse = paymentService.processPayment(
            orderService.getOrderById(orderId), 
            paymentRequest
        );
        
        if (paymentResponse.isSuccess()) {
            // Update order status to PAID or similar
            orderService.updateOrderPaymentStatus(orderId, "PAID", paymentResponse.getTransactionId());
            
            // Send order confirmation email, etc.
            // emailService.sendOrderConfirmationEmail(...);
        }
        
        return ResponseEntity.ok(ApiResponse.success(paymentResponse));
    }
    
    /**
     * Process a refund for an order.
     *
     * @param orderId the ID of the order to refund
     * @param amount the amount to refund (optional, full refund if not specified)
     * @param reason the reason for the refund
     * @return refund response
     */
    @PostMapping("/orders/{orderId}/refund")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @ApiOperation(value = "Process a refund for an order", 
                 notes = "Processes a refund for the specified order")
    @ApiResponses({
        @ApiResponse(code = 200, message = "Refund processed successfully"),
        @ApiResponse(code = 400, message = "Invalid refund request"),
        @ApiResponse(code = 401, message = "Unauthorized"),
        @ApiResponse(code = 403, message = "Access denied"),
        @ApiResponse(code = 404, message = "Order not found")
    })
    public ResponseEntity<ApiResponse<PaymentResponseDTO>> processRefund(
            @ApiParam(value = "Order ID", required = true) @PathVariable Long orderId,
            @ApiParam(value = "Amount to refund (optional, full refund if not specified)") 
            @RequestParam(required = false) Double amount,
            @ApiParam(value = "Reason for the refund", required = true) 
            @RequestParam String reason) {
        
        log.info("Processing refund for order ID: {}", orderId);
        
        // In a real app, you would verify the order exists and has been paid,
        // and that the refund amount is valid
        
        PaymentResponseDTO refundResponse = paymentService.processRefund(
            orderService.getOrderById(orderId),
            amount != null ? BigDecimal.valueOf(amount) : null,
            reason
        );
        
        if (refundResponse.isSuccess()) {
            // Update order status to REFUNDED or similar
            orderService.updateOrderStatus(orderId, "REFUNDED", "Refund processed: " + reason);
        }
        
        return ResponseEntity.ok(ApiResponse.success(refundResponse));
    }
    
    /**
     * Verify a payment transaction.
     *
     * @param transactionId the transaction ID to verify
     * @return verification result
     */
    @GetMapping("/verify/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @ApiOperation(value = "Verify a payment transaction", 
                 notes = "Verifies the status of a payment transaction")
    @ApiResponses({
        @ApiResponse(code = 200, message = "Verification successful"),
        @ApiResponse(code = 400, message = "Invalid transaction ID"),
        @ApiResponse(code = 401, message = "Unauthorized"),
        @ApiResponse(code = 403, message = "Access denied"),
        @ApiResponse(code = 404, message = "Transaction not found")
    })
    public ResponseEntity<ApiResponse<Boolean>> verifyPayment(
            @ApiParam(value = "Transaction ID", required = true) 
            @PathVariable String transactionId) {
        
        log.info("Verifying payment with transaction ID: {}", transactionId);
        
        boolean isValid = paymentService.verifyPayment(transactionId);
        return ResponseEntity.ok(ApiResponse.success(isValid));
    }
}
