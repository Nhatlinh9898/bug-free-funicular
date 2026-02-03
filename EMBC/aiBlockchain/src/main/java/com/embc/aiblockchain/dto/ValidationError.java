package com.embc.aiblockchain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents validation errors in the API response.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ValidationError {
    private String field;
    private String message;
    private Object rejectedValue;
    private List<ValidationError> errors;

    public ValidationError() {
        this.errors = new ArrayList<>();
    }

    public ValidationError(String field, String message, Object rejectedValue) {
        this();
        this.field = field;
        this.message = message;
        this.rejectedValue = rejectedValue;
    }

    public void addError(ValidationError error) {
        this.errors.add(error);
    }

    public void addError(String field, String message, Object rejectedValue) {
        this.errors.add(new ValidationError(field, message, rejectedValue));
    }

    public boolean hasErrors() {
        return !this.errors.isEmpty();
    }
}
