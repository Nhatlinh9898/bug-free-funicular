package com.embc.aiblockchain.util;

import com.embc.aiblockchain.model.Order;

import java.math.BigDecimal;
import java.util.Random;

public class OrderUtils {

    private static final String ORDER_NUMBER_PREFIX = "ORD";
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Random RANDOM = new Random();
    
    private OrderUtils() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Generate a unique order number
     */
    public static String generateOrderNumber() {
        return String.format("%s-%s-%s", 
            ORDER_NUMBER_PREFIX,
            System.currentTimeMillis(),
            generateRandomString(6));
    }
    
    /**
     * Calculate order total
     */
    public static BigDecimal calculateOrderTotal(Order order) {
        BigDecimal subtotal = order.getItems().stream()
            .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return subtotal
            .add(order.getTaxAmount() != null ? order.getTaxAmount() : BigDecimal.ZERO)
            .add(order.getShippingCost() != null ? order.getShippingCost() : BigDecimal.ZERO)
            .subtract(order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO)
            .max(BigDecimal.ZERO);
    }
    
    /**
     * Generate a random string of fixed length
     */
    private static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
    
    /**
     * Format currency amount
     */
    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "$0.00";
        }
        return String.format("$%,.2f", amount);
    }
    
    /**
     * Calculate estimated delivery date (business days)
     */
    public static java.sql.Date calculateEstimatedDeliveryDate(int businessDays) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int addedDays = 0;
        while (addedDays < businessDays) {
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1);
            int dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK);
            if (dayOfWeek != java.util.Calendar.SATURDAY && dayOfWeek != java.util.Calendar.SUNDAY) {
                addedDays++;
            }
        }
        return new java.sql.Date(calendar.getTimeInMillis());
    }
}
