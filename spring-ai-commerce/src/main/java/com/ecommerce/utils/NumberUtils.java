package com.ecommerce.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

public class NumberUtils {
    
    private NumberUtils() {}
    
    // Generate random number between min and max
    public static int randomInt(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min + 1) + min;
    }
    
    // Generate random double between min and max
    public static double randomDouble(double min, double max) {
        Random random = new Random();
        return min + (max - min) * random.nextDouble();
    }
    
    // Round number to specified decimal places
    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        
        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
    
    // Format number with commas
    public static String formatWithCommas(long number) {
        return String.format("%,d", number);
    }
    
    // Format number with commas and decimal places
    public static String formatWithCommas(double number, int decimalPlaces) {
        String pattern = "%,." + decimalPlaces + "f";
        return String.format(pattern, number);
    }
    
    // Parse string to integer safely
    public static Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Parse string to double safely
    public static Double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Calculate percentage
    public static double calculatePercentage(double value, double percentage) {
        return value * (percentage / 100);
    }
    
    // Calculate discount
    public static double calculateDiscount(double originalPrice, double discountPercentage) {
        return calculatePercentage(originalPrice, discountPercentage);
    }
    
    // Calculate final price after discount
    public static double calculateFinalPrice(double originalPrice, double discountPercentage) {
        return originalPrice - calculateDiscount(originalPrice, discountPercentage);
    }
    
    // Generate random number with specified length
    public static String generateRandomNumber(int length) {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    // Generate random alphanumeric string
    public static String generateRandomAlphanumeric(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    // Calculate average of numbers
    public static double calculateAverage(double... numbers) {
        if (numbers.length == 0) return 0;
        double sum = 0;
        for (double num : numbers) {
            sum += num;
        }
        return sum / numbers.length;
    }
    
    // Calculate sum of numbers
    public static double calculateSum(double... numbers) {
        double sum = 0;
        for (double num : numbers) {
            sum += num;
        }
        return sum;
    }
    
    // Calculate product of numbers
    public static double calculateProduct(double... numbers) {
        double product = 1;
        for (double num : numbers) {
            product *= num;
        }
        return product;
    }
    
    // Calculate factorial
    public static long factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Factorial not defined for negative numbers");
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
    
    // Check if number is prime
    public static boolean isPrime(int number) {
        if (number <= 1) return false;
        if (number == 2) return true;
        if (number % 2 == 0) return false;
        
        int sqrt = (int) Math.sqrt(number);
        for (int i = 3; i <= sqrt; i += 2) {
            if (number % i == 0) return false;
        }
        return true;
    }
}