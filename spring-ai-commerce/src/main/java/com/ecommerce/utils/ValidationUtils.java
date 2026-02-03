package com.ecommerce.utils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.*;
import java.util.regex.Pattern;

public class ValidationUtils {
    
    private static final Validator validator;
    
    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    
    private ValidationUtils() {}
    
    // Validate object with bean validation
    public static <T> List<String> validate(T object) {
        Set<ConstraintViolation<T>> violations = validator.validate(object);
        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<T> violation : violations) {
            errors.add(violation.getMessage());
        }
        return errors;
    }
    
    // Validate email format
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        String emailRegex = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    // Validate phone number
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String phoneRegex = "^(\\+\\d{1,3}[-\\s]?)?\\d{10,15}$";
        Pattern pattern = Pattern.compile(phoneRegex);
        return pattern.matcher(phone).matches();
    }
    
    // Validate password strength
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        
        boolean hasUpperCase = !password.equals(password.toLowerCase());
        boolean hasLowerCase = !password.equals(password.toUpperCase());
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()\\-_=+\\|{}\\[\\]\\.\\?/\\\\].*");
        
        return hasUpperCase && hasLowerCase && hasDigit && hasSpecialChar;
    }
    
    // Validate URL format
    public static boolean isValidUrl(String url) {
        if (url == null) return false;
        String urlRegex = "^(http|https)://[a-zA-Z0-9\\-\.]+\\.[a-zA-Z]{2,3}(/\\S*)?$";
        Pattern pattern = Pattern.compile(urlRegex);
        return pattern.matcher(url).matches();
    }
    
    // Validate IP address
    public static boolean isValidIpAddress(String ip) {
        if (ip == null) return false;
        String ipRegex = "^(\\d{1,3}\\.){3}\\d{1,3}$";
        Pattern pattern = Pattern.compile(ipRegex);
        return pattern.matcher(ip).matches();
    }
    
    // Validate date format (YYYY-MM-DD)
    public static boolean isValidDate(String date) {
        if (date == null) return false;
        String dateRegex = "^(19|20)\\d\\d[- /.](0[1-9]|1[012])[- /.](0[1-9]|[12][0-9]|3[01])$";
        Pattern pattern = Pattern.compile(dateRegex);
        return pattern.matcher(date).matches();
    }
    
    // Validate credit card number
    public static boolean isValidCreditCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 13 || cardNumber.length() > 19) return false;
        
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) n = (n % 10) + 1;
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }
    
    // Validate CVV code
    public static boolean isValidCVV(String cvv) {
        if (cvv == null) return false;
        String cvvRegex = "^\\d{3,4}$";
        Pattern pattern = Pattern.compile(cvvRegex);
        return pattern.matcher(cvv).matches();
    }
    
    // Validate SSN (Social Security Number)
    public static boolean isValidSSN(String ssn) {
        if (ssn == null) return false;
        String ssnRegex = "^(?!000|666)[0-8][0-9]{2}-(?!00)[0-9]{2}-(?!0000)[0-9]{4}$";
        Pattern pattern = Pattern.compile(ssnRegex);
        return pattern.matcher(ssn).matches();
    }
    
    // Validate zip code
    public static boolean isValidZipCode(String zipCode) {
        if (zipCode == null) return false;
        String zipRegex = "^[0-9]{5}(-[0-9]{4})?$";
        Pattern pattern = Pattern.compile(zipRegex);
        return pattern.matcher(zipCode).matches();
    }
    
    // Validate URL parameters
    public static boolean isValidUrlParameter(String param) {
        if (param == null) return false;
        String paramRegex = "^[a-zA-Z0-9\-\_]+$";
        Pattern pattern = Pattern.compile(paramRegex);
        return pattern.matcher(param).matches();
    }
    
    // Validate username
    public static boolean isValidUsername(String username) {
        if (username == null) return false;
        String usernameRegex = "^[a-zA-Z0-9\_\-]{3,32}$";
        Pattern pattern = Pattern.compile(usernameRegex);
        return pattern.matcher(username).matches();
    }
    
    // Validate file extension
    public static boolean isValidFileExtension(String fileName, String[] allowedExtensions) {
        if (fileName == null || allowedExtensions == null) return false;
        String extension = FileUtils.getFileExtension(fileName);
        if (extension == null) return false;
        for (String allowed : allowedExtensions) {
            if (extension.equalsIgnoreCase(allowed)) return true;
        }
        return false;
    }
    
    // Validate file size
    public static boolean isValidFileSize(long size, long maxSize) {
        return size <= maxSize;
    }
    
    // Validate numeric string
    public static boolean isValidNumeric(String str) {
        if (str == null) return false;
        String numericRegex = "^[0-9]+$";
        Pattern pattern = Pattern.compile(numericRegex);
        return pattern.matcher(str).matches();
    }
    
    // Validate alphanumeric string
    public static boolean isValidAlphanumeric(String str) {
        if (str == null) return false;
        String alphanumericRegex = "^[a-zA-Z0-9]+$";
        Pattern pattern = Pattern.compile(alphanumericRegex);
        return pattern.matcher(str).matches();
    }
    
    // Validate string length
    public static boolean isValidLength(String str, int min, int max) {
        if (str == null) return false;
        return str.length() >= min && str.length() <= max;
    }
    
    // Validate required field
    public static boolean isRequired(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
