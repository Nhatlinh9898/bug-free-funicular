package com.ecommerce.event;

import org.springframework.context.ApplicationEvent;

public class AIMarketEvent extends ApplicationEvent {
    private String type;
    private String productId;
    private int days;
    private int count;

    public AIMarketEvent(Object source, String type) {
        super(source);
        this.type = type;
    }

    public AIMarketEvent(Object source, String type, String productId, int days) {
        super(source);
        this.type = type;
        this.productId = productId;
        this.days = days;
    }

    public AIMarketEvent(Object source, String type, String productId, int count) {
        super(source);
        this.type = type;
        this.productId = productId;
        this.count = count;
    }

    public String getType() {
        return type;
    }

    public String getProductId() {
        return productId;
    }

    public int getDays() {
        return days;
    }

    public int getCount() {
        return count;
    }
}
