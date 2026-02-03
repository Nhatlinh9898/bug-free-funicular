package com.ecommerce.listener;

import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

public class AuditEntityListener {
    
    @PrePersist
    public void prePersist(Object entity) {
        if (entity instanceof Auditable) {
            ((Auditable) entity).setCreatedDate(OffsetDateTime.now());
            ((Auditable) entity).setCreatedBy(getCurrentUser());
            ((Auditable) entity).setLastModifiedDate(OffsetDateTime.now());
            ((Auditable) entity).setLastModifiedBy(getCurrentUser());
        }
    }
    
    @PreUpdate
    public void preUpdate(Object entity) {
        if (entity instanceof Auditable) {
            ((Auditable) entity).setLastModifiedDate(OffsetDateTime.now());
            ((Auditable) entity).setLastModifiedBy(getCurrentUser());
        }
    }
    
    private String getCurrentUser() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                return ((UserDetails) principal).getUsername();
            }
            return principal.toString();
        } catch (Exception e) {
            return "system";
        }
    }
}
