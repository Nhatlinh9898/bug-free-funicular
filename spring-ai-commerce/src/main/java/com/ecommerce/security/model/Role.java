package com.ecommerce.security.model;

import javax.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    @ManyToMany(mappedBy = "roles")
    private Set<User> users;

    public enum RoleName {
        ROLE_ADMIN,
        ROLE_ANALYST,
        ROLE_MONITOR,
        ROLE_USER
    }
}
