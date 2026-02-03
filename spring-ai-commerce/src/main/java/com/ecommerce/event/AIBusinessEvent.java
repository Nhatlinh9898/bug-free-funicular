package com.ecommerce.event;

import org.springframework.context.ApplicationEvent;

public class AIBusinessEvent extends ApplicationEvent {
    private String type;
    private String businessId;
    private String name;
    private String country;
    private String industry;
    private String targetCountry;

    public AIBusinessEvent(Object source, String type) {
        super(source);
        this.type = type;
    }

    public AIBusinessEvent(Object source, String type, String businessId) {
        super(source);
        this.type = type;
        this.businessId = businessId;
    }

    public AIBusinessEvent(Object source, String type, String name, String country, String industry) {
        super(source);
        this.type = type;
        this.name = name;
        this.country = country;
        this.industry = industry;
    }

    public AIBusinessEvent(Object source, String type, String businessId, String targetCountry) {
        super(source);
        this.type = type;
        this.businessId = businessId;
        this.targetCountry = targetCountry;
    }

    public String getType() {
        return type;
    }

    public String getBusinessId() {
        return businessId;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getIndustry() {
        return industry;
    }

    public String getTargetCountry() {
        return targetCountry;
    }
}
