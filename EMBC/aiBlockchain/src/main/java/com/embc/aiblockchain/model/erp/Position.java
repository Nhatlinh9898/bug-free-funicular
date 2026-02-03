package com.embc.aiblockchain.model.erp;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Đại diện cho một vị trí công việc trong phòng ban
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "positions")
public class Position {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String code;
    
    @Column(nullable = false)
    private String title;
    
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    @EqualsAndHashCode.Exclude
    private Department department;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporting_to_position_id")
    @EqualsAndHashCode.Exclude
    private Position reportsTo;
    
    @OneToMany(mappedBy = "reportsTo")
    @EqualsAndHashCode.Exclude
    private List<Position> subordinates = new ArrayList<>();
    
    @OneToMany(mappedBy = "position")
    @EqualsAndHashCode.Exclude
    private List<Employee> employees = new ArrayList<>();
    
    @Column(name = "min_salary")
    private BigDecimal minSalary;
    
    @Column(name = "max_salary")
    private BigDecimal maxSalary;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "position_level")
    private PositionLevel level;
    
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
    public void addSubordinate(Position position) {
        subordinates.add(position);
        position.setReportsTo(this);
    }
    
    public void removeSubordinate(Position position) {
        subordinates.remove(position);
        position.setReportsTo(null);
    }
    
    /**
     * Các cấp bậc vị trí trong công ty
     */
    public enum PositionLevel {
        INTERN,         // Thực tập sinh
        STAFF,          // Nhân viên
        TEAM_LEAD,      // Trưởng nhóm
        SUPERVISOR,     // Giám sát
        MANAGER,        // Quản lý
        SENIOR_MANAGER, // Quản lý cấp cao
        DIRECTOR,       // Giám đốc
        VICE_PRESIDENT, // Phó tổng giám đốc
        PRESIDENT,      // Tổng giám đốc
        EXECUTIVE       // Điều hành cấp cao
    }
}
