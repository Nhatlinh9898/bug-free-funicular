package com.ecommerce.event;

import org.springframework.context.ApplicationEvent;

public class AIConsumerEvent extends ApplicationEvent {
    private String type;
    private String userId;
    private String context;
    private int count;

    public AIConsumerEvent(Object source, String type) {
        super(source);
        this.type = type;
    }

    public AIConsumerEvent(Object source, String type, String userId) {
        super(source);
        this.type = type;
        this.userId = userId;
    }

    public AIConsumerEvent(Object source, String type, String userId, String context) {
        super(source);
        this.type = type;
        this.userId = userId;
        this.context = context;
    }

    public AIConsumerEvent(Object source, String type, String userId, int count) {
        super(source);
        this.type = type;
        this.userId = userId;
        this.count = count;
    }

    public String getType() {
        return type;
    }

    public String getUserId() {
        return userId;
    }

    public String getContext() {
        return context;
    }

    public int getCount() {
        return count;
    }
}
