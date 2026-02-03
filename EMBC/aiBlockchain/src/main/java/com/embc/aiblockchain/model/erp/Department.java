package com.embc.aiblockchain.model.erp;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Đại diện cho một phòng ban trong tổ chức
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "departments")
public class Department {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_department_id")
    @EqualsAndHashCode.Exclude
    private Department parentDepartment;
    
    @OneToMany(mappedBy = "parentDepartment", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    private List<Department> childDepartments = new ArrayList<>();
    
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    private List<Position> positions = new ArrayList<>();
    
    @OneToMany(mappedBy = "department")
    @EqualsAndHashCode.Exclude
    private List<Employee> employees = new ArrayList<>();
    
    @Column(name = "is_active", nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
    
    // Helper methods
    public void addChildDepartment(Department department) {
        childDepartments.add(department);
        department.setParentDepartment(this);
    }
    
    public void removeChildDepartment(Department department) {
        childDepartments.remove(department);
        department.setParentDepartment(null);
    }
    
    public void addPosition(Position position) {
        positions.add(position);
        position.setDepartment(this);
    }
    
    public void removePosition(Position position) {
        positions.remove(position);
        position.setDepartment(null);
    }
}
