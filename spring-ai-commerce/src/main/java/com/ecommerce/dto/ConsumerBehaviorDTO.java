package com.ecommerce.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ConsumerBehaviorDTO {
    private String userId;
    private Map<String, Object> profile;
    private List<String> preferences;
    private List<String> behaviors;
    private String segment;
    private double churnRisk;
    private double customerValue;
    private List<Map<String, Object>> recommendations;
    private Map<String, Object> analytics;
    private List<String> personalizedContent;
    private Map<String, Object> metadata;
}
