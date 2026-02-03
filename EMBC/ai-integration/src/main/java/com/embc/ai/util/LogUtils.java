package com.embc.ai.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

/**
 * Utility class for logging.
 */
public class LogUtils {
    
    private LogUtils() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Creates a debug log message if debug logging is enabled.
     * 
     * @param logger The logger to use
     * @param message The message to log (supplier to avoid string concatenation if not needed)
     */
    public static void debug(Logger logger, Supplier<String> message) {
        if (logger.isDebugEnabled()) {
            logger.debug(message.get());
        }
    }
    
    /**
     * Creates an info log message if info logging is enabled.
     * 
     * @param logger The logger to use
     * @param message The message to log (supplier to avoid string concatenation if not needed)
     */
    public static void info(Logger logger, Supplier<String> message) {
        if (logger.isInfoEnabled()) {
            logger.info(message.get());
        }
    }
    
    /**
     * Logs the start of a method.
     * 
     * @param logger The logger to use
     * @param methodName The name of the method being started
     * @param params The parameters passed to the method
     */
    public static void logMethodStart(Logger logger, String methodName, Object... params) {
        if (logger.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder("Starting ").append(methodName).append("(");
            
            for (int i = 0; i < params.length; i += 2) {
                if (i > 0) {
                    sb.append(", ");
                }
                
                String paramName = (String) params[i];
                Object paramValue = params[i + 1];
                
                sb.append(paramName).append("=");
                
                if (paramValue != null && paramValue.getClass().isArray()) {
                    sb.append("[");
                    Object[] array = (Object[]) paramValue;
                    for (int j = 0; j < array.length; j++) {
                        if (j > 0) {
                            sb.append(", ");
                        }
                        sb.append(array[j]);
                    }
                    sb.append("]");
                } else {
                    sb.append(paramValue);
                }
            }
            
            sb.append(")");
            logger.debug(sb.toString());
        }
    }
    
    /**
     * Logs the completion of a method.
     * 
     * @param logger The logger to use
     * @param methodName The name of the method that completed
     * @param durationMs The duration of the method in milliseconds
     */
    public static void logMethodCompletion(Logger logger, String methodName, long durationMs) {
        if (logger.isDebugEnabled()) {
            logger.debug("Completed {} in {} ms", methodName, durationMs);
        } else if (durationMs > 1000) {
            // Log slow methods at info level
            logger.info("{} completed in {} ms", methodName, durationMs);
        }
    }
    
    /**
     * Logs an error with additional context.
     * 
     * @param logger The logger to use
     * @param message The error message
     * @param throwable The exception that occurred
     * @param context Additional context to include in the log
     */
    public static void logError(Logger logger, String message, Throwable throwable, Object... context) {
        if (logger.isErrorEnabled()) {
            StringBuilder sb = new StringBuilder(message);
            
            if (context != null && context.length > 0) {
                sb.append(" [");
                for (int i = 0; i < context.length; i += 2) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    
                    String key = (String) context[i];
                    Object value = i + 1 < context.length ? context[i + 1] : "";
                    
                    sb.append(key).append("=").append(value);
                }
                sb.append("]");
            }
            
            if (throwable != null) {
                logger.error(sb.toString(), throwable);
            } else {
                logger.error(sb.toString());
            }
        }
    }
}
