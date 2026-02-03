package com.ecommerce.logistics.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class LogisticsException extends RuntimeException {
    private final String code;
    private final String message;
    private final String details;
    private final String solution;

    public LogisticsException(String code, String message, String details, String solution) {
        super(message);
        this.code = code;
        this.message = message;
        this.details = details;
        this.solution = solution;
    }

    public LogisticsException(String code, String message, String details, String solution, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
        this.details = details;
        this.solution = solution;
    }

    public String getCode() {
        return code;
    }

    public String getDetails() {
        return details;
    }

    public String getSolution() {
        return solution;
    }

    public static class Builder {
        private String code;
        private String message;
        private String details;
        private String solution;

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder details(String details) {
            this.details = details;
            return this;
        }

        public Builder solution(String solution) {
            this.solution = solution;
            return this;
        }

        public LogisticsException build() {
            return new LogisticsException(code, message, details, solution);
        }

        public LogisticsException build(Throwable cause) {
            return new LogisticsException(code, message, details, solution, cause);
        }
    }

    public static class Types {
        public static final String DELIVERY_FAILURE = "DELIVERY_FAILURE";
        public static final String ROUTE_OPTIMIZATION_ERROR = "ROUTE_OPTIMIZATION_ERROR";
        public static final String DEMAND_FORECAST_ERROR = "DEMAND_FORECAST_ERROR";
        public static final String RESOURCE_UNAVAILABLE = "RESOURCE_UNAVAILABLE";
        public static final String CONFIGURATION_ERROR = "CONFIGURATION_ERROR";
        public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
        public static final String SYSTEM_ERROR = "SYSTEM_ERROR";
    }
}
