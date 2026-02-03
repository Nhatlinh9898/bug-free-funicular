package com.ecommerce.verification.monitoring.analytics;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.Map;

@Data
@Builder
public class AnalyticsLog {
    private String type;
    private String subtype;
    private String employeeId;
    private String companyId;
    private String departmentId;
    private String action;
    private String status;
    private Instant timestamp;
    private Map<String, Object> details;
    private String userId;
    private String sessionId;
    private String ipAddress;
    private String userAgent;
    private String environment;
    private String region;
    private String country;
    private String application;
    private String version;
    private String correlationId;
    private String transactionId;
    private String requestId;
    private String serviceId;
    private String operationId;
    private String traceId;
    private String spanId;
    private String parentSpanId;
    private String flags;
    private String baggage;
    private String context;
    private String metadata;
    private String tags;
    private String labels;
    private String annotations;
    private String attributes;
    private String properties;
    private String extensions;
    private String customFields;
    private String additionalInfo;
}
