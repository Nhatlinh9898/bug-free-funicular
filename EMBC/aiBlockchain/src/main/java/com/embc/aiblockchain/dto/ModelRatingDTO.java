package com.embc.aiblockchain.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ModelRatingDTO {
    private Long id;
    private Integer rating;
    private String comment;
    private Long modelId;
    private Long userId;
    private String username;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
