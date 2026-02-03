package com.ecommerce.model.hotel;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "room_rates")
public class RoomRate extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;
    
    @Column(nullable = false)
    private LocalDate date;
    
    @Column(nullable = false)
    private BigDecimal rate;
    
    private boolean isWeekend = false;
    private boolean isHoliday = false;
    private boolean isSpecialRate = false;
    private String rateDescription;
    
    @Column(nullable = false)
    private Integer availableRooms;
}
