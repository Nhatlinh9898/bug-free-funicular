package com.ecommerce.event;

import org.springframework.context.ApplicationEvent;

public class AIInsuranceEvent extends ApplicationEvent {
    private String type;
    private String userId;
    private String insuranceId;
    private String insuranceType;
    private double coverage;
    private String description;
    private double amount;

    public AIInsuranceEvent(Object source, String type) {
        super(source);
        this.type = type;
    }

    public AIInsuranceEvent(Object source, String type, String userId, String insuranceType, double coverage) {
        super(source);
        this.type = type;
        this.userId = userId;
        this.insuranceType = insuranceType;
        this.coverage = coverage;
    }

    public AIInsuranceEvent(Object source, String type, String insuranceId) {
        super(source);
        this.type = type;
        this.insuranceId = insuranceId;
    }

    public AIInsuranceEvent(Object source, String type, String insuranceId, String description, double amount) {
        super(source);
        this.type = type;
        this.insuranceId = insuranceId;
        this.description = description;
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public String getUserId() {
        return userId;
    }

    public String getInsuranceId() {
        return insuranceId;
    }

    public String getInsuranceType() {
        return insuranceType;
    }

    public double getCoverage() {
        return coverage;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }
}
