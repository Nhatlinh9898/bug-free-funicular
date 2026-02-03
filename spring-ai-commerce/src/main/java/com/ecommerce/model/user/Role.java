package com.ecommerce.model.user;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private RoleName name;
    
    private String description;
    
    public enum RoleName {
        ROLE_USER,
        ROLE_ADMIN,
        ROLE_BANK_MANAGER,
        ROLE_RESTAURANT_OWNER,
        ROLE_HOTEL_MANAGER,
        ROLE_MOVIE_THEATER_MANAGER
    }
}
