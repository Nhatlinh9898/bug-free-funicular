package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@MappedSuperclass
@Getter
@Setter
public abstract class Person extends BaseEntity {
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    private String gender;
    
    @Column(unique = true)
    private String email;
    
    private String phone;
    
    private String address;
    
    @Column(name = "identification_number", unique = true)
    private String identificationNumber;
    
    @Column(name = "identification_issue_date")
    private LocalDate identificationIssueDate;
    
    @Column(name = "identification_issue_place")
    private String identificationIssuePlace;
    
    @Lob
    private byte[] photo;
}
