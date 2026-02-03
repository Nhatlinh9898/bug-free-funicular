package com.ecommerce.utils;

import com.ecommerce.model.Order;
import com.ecommerce.model.Wallet;
import com.ecommerce.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
public class PaymentUtil {
    
    @Autowired
    private WalletService walletService;
    
    private static final Map<String, String> CURRENCY_SYMBOLS = new HashMap<>();
    private static final Map<String, Integer> CURRENCY_DECIMALS = new HashMap<>();
    
    static {
        // Common currency symbols
        CURRENCY_SYMBOLS.put("USD", "$");
        CURRENCY_SYMBOLS.put("EUR", "€");
        CURRENCY_SYMBOLS.put("GBP", "£");
        CURRENCY_SYMBOLS.put("JPY", "¥");
        CURRENCY_SYMBOLS.put("VND", "₫");
        
        // Currency decimal places
        CURRENCY_DECIMALS.put("USD", 2);
        CURRENCY_DECIMALS.put("EUR", 2);
        CURRENCY_DECIMALS.put("GBP", 2);
        CURRENCY_DECIMALS.put("JPY", 0);
        CURRENCY_DECIMALS.put("VND", 0);
    }
    
    private PaymentUtil() {}
    
    // Format amount with currency symbol
    public static String formatAmount(BigDecimal amount, String currency) {
        if (amount == null || currency == null) return "0";
        
        int decimalPlaces = CURRENCY_DECIMALS.getOrDefault(currency, 2);
        String symbol = CURRENCY_SYMBOLS.getOrDefault(currency, "");
        
        return NumberUtils.round(amount.doubleValue(), decimalPlaces) + " " + symbol;
    }
    
    // Calculate tax amount
    public static BigDecimal calculateTax(BigDecimal amount, double taxRate) {
        if (amount == null) return BigDecimal.ZERO;
        return amount.multiply(new BigDecimal(taxRate)).divide(new BigDecimal(100));
    }
    
    // Calculate total amount with tax
    public static BigDecimal calculateTotalWithTax(BigDecimal amount, double taxRate) {
        if (amount == null) return BigDecimal.ZERO;
        BigDecimal tax = calculateTax(amount, taxRate);
        return amount.add(tax);
    }
    
    // Calculate discount amount
    public static BigDecimal calculateDiscount(BigDecimal originalAmount, double discountRate) {
        if (originalAmount == null) return BigDecimal.ZERO;
        return originalAmount.multiply(new BigDecimal(discountRate)).divide(new BigDecimal(100));
    }
    
    // Calculate final amount after discount
    public static BigDecimal calculateFinalAmount(BigDecimal originalAmount, double discountRate) {
        if (originalAmount == null) return BigDecimal.ZERO;
        BigDecimal discount = calculateDiscount(originalAmount, discountRate);
        return originalAmount.subtract(discount);
    }
    
    // Generate payment reference number
    public static String generatePaymentReference() {
        return "PAY-" + NumberUtils.generateRandomAlphanumeric(12);
    }
    
    // Generate transaction ID
    public static String generateTransactionId() {
        return "TX-" + NumberUtils.generateRandomAlphanumeric(16);
    }
    
    // Validate payment amount
    public static boolean isValidPaymentAmount(BigDecimal amount) {
        if (amount == null) return false;
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    // Validate currency code
    public static boolean isValidCurrency(String currency) {
        return CURRENCY_SYMBOLS.containsKey(currency);
    }
    
    // Get currency symbol
    public static String getCurrencySymbol(String currency) {
        return CURRENCY_SYMBOLS.getOrDefault(currency, "");
    }
    
    // Get currency decimal places
    public static int getCurrencyDecimalPlaces(String currency) {
        return CURRENCY_DECIMALS.getOrDefault(currency, 2);
    }
    
    // Calculate order total
    public static BigDecimal calculateOrderTotal(Order order) {
        if (order == null) return BigDecimal.ZERO;
        
        BigDecimal total = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (Order.Item item : order.getItems()) {
                if (item.getPrice() != null && item.getQuantity() != null) {
                    total = total.add(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                }
            }
        }
        
        // Add shipping cost
        if (order.getShippingCost() != null) {
            total = total.add(order.getShippingCost());
        }
        
        // Add tax
        if (order.getTaxRate() != null) {
            total = calculateTotalWithTax(total, order.getTaxRate());
        }
        
        // Apply discount
        if (order.getDiscountRate() != null) {
            total = calculateFinalAmount(total, order.getDiscountRate());
        }
        
        return total;
    }
    
    // Process wallet payment
    public boolean processWalletPayment(Order order, String userId) {
        if (order == null || userId == null) return false;
        
        BigDecimal totalAmount = calculateOrderTotal(order);
        Wallet wallet = walletService.findByUserId(userId);
        
        if (wallet == null || wallet.getBalance() == null || 
            wallet.getBalance().compareTo(totalAmount) < 0) {
            return false;
        }
        
        // Update wallet balance
        wallet.setBalance(wallet.getBalance().subtract(totalAmount));
        walletService.save(wallet);
        
        // Update order payment status
        order.setPaymentStatus("PAID");
        order.setPaymentMethod("WALLET");
        order.setTransactionId(generateTransactionId());
        
        return true;
    }
    
    // Process refund
    public boolean processRefund(Order order, String userId) {
        if (order == null || userId == null) return false;
        
        BigDecimal refundAmount = calculateOrderTotal(order);
        Wallet wallet = walletService.findByUserId(userId);
        
        if (wallet == null) return false;
        
        // Update wallet balance
        wallet.setBalance(wallet.getBalance().add(refundAmount));
        walletService.save(wallet);
        
        // Update order status
        order.setPaymentStatus("REFUNDED");
        order.setRefundTransactionId(generateTransactionId());
        
        return true;
    }
    
    // Generate payment receipt
    public Map<String, Object> generatePaymentReceipt(Order order) {
        if (order == null) return Collections.emptyMap();
        
        Map<String, Object> receipt = new HashMap<>();
        
        receipt.put("orderNumber", order.getId());
        receipt.put("transactionId", order.getTransactionId());
        receipt.put("paymentDate", order.getPaymentDate());
        receipt.put("totalAmount", formatAmount(order.getTotalAmount(), order.getCurrency()));
        receipt.put("paymentMethod", order.getPaymentMethod());
        receipt.put("paymentStatus", order.getPaymentStatus());
        
        List<Map<String, Object>> items = new ArrayList<>();
        if (order.getItems() != null) {
            for (Order.Item item : order.getItems()) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("name", item.getName());
                itemMap.put("quantity", item.getQuantity());
                itemMap.put("price", formatAmount(item.getPrice(), order.getCurrency()));
                items.add(itemMap);
            }
        }
        
        receipt.put("items", items);
        
        return receipt;
    }
    
    // Check payment status
    public String checkPaymentStatus(Order order) {
        if (order == null) return "UNPAID";
        
        long minutesSincePayment = 0;
        if (order.getPaymentDate() != null) {
            minutesSincePayment = Math.abs(System.currentTimeMillis() - order.getPaymentDate().getTime()) 
                / (1000 * 60);
        }
        
        if (order.getPaymentStatus() == null) {
            return "UNPAID";
        }
        
        if (order.getPaymentStatus().equals("PENDING") && minutesSincePayment > 30) {
            return "EXPIRED";
        }
        
        return order.getPaymentStatus();
    }
    
    // Generate payment link
    public String generatePaymentLink(Order order, String returnUrl) {
        if (order == null || returnUrl == null) return "";
        
        StringBuilder link = new StringBuilder("/payment/process?order_id=");
        link.append(order.getId());
        link.append("&amount=");
        link.append(order.getTotalAmount());
        link.append("&currency=");
        link.append(order.getCurrency());
        link.append("&return_url=");
        link.append(returnUrl);
        link.append("&signature=");
        link.append(generatePaymentSignature(order));
        
        return link.toString();
    }
    
    // Generate payment signature
    private String generatePaymentSignature(Order order) {
        if (order == null) return "";
        
        StringBuilder data = new StringBuilder();
        data.append(order.getId());
        data.append(order.getTotalAmount());
        data.append(order.getCurrency());
        data.append(order.getPaymentDate());
        
        return CryptoUtils.hashWithSalt(data.toString(), "payment_secret_key");
    }
    
    // Validate payment signature
    public boolean validatePaymentSignature(Order order, String signature) {
        if (order == null || signature == null) return false;
        return signature.equals(generatePaymentSignature(order));
    }
}
