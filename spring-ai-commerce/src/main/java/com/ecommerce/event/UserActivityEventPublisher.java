package com.ecommerce.event;

import com.ecommerce.event.UserActivityEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class UserActivityEventPublisher {
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    public void publishUserActivityEvent(UserActivityEvent event) {
        eventPublisher.publishEvent(event);
    }
}
