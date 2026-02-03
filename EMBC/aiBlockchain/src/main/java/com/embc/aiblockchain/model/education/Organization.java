package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "organizations")
@Getter
@Setter
public class Organization extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "organization_type")
    private String organizationType; // SCHOOL, UNIVERSITY, TRAINING_CENTER, etc.
    
    private String address;
    
    private String phone;
    
    private String email;
    
    private String website;
    
    @OneToMany(mappedBy = "issuingOrganization")
    private Set<Certificate> issuedCertificates = new HashSet<>();
}
