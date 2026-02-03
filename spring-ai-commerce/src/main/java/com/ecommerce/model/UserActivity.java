package com.ecommerce.model;

import javax.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "user_activities")
public class UserActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String resourceType;

    @Column(nullable = false)
    private String resourceId;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(nullable = false)
    private OffsetDateTime timestamp;

    @Column(nullable = false)
    private String ipAddress;

    @Column(columnDefinition = "TEXT")
    private String userAgent;

    @Column(nullable = false)
    private String sessionId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String deviceType;

    @Column(nullable = false)
    private String browser;

    @Column(nullable = false)
    private String os;

    @Column(nullable = false)
    private String screenResolution;

    @Column(nullable = false)
    private String language;

    @Column(nullable = false)
    private String timezone;

    @Column(nullable = false)
    private String network;

    @Column(nullable = false)
    private String isp;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String project;

    @Column(nullable = false)
    private String environment;

    @Column(nullable = false)
    private String application;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false)
    private String build;

    @Column(nullable = false)
    private String duration;

    @Column(nullable = false)
    private String frequency;

    @Column(nullable = false)
    private String pattern;

    @Column(nullable = false)
    private String anomalyScore;

    @Column(nullable = false)
    private String threatLevel;

    @Column(nullable = false)
    private String complianceStatus;

    @Column(nullable = false)
    private String auditTrail;

    @Column(nullable = false)
    private String correlationId;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private String requestId;

    @Column(nullable = false)
    private String responseTime;

    @Column(nullable = false)
    private String cpuUsage;

    @Column(nullable = false)
    private String memoryUsage;

    @Column(nullable = false)
    private String diskUsage;

    @Column(nullable = false)
    private String networkUsage;

    @Column(nullable = false)
    private String batteryLevel;

    @Column(nullable = false)
    private String gpsStatus;

    @Column(nullable = false)
    private String gpsAccuracy;

    @Column(nullable = false)
    private String gpsSpeed;

    @Column(nullable = false)
    private String gpsHeading;

    @Column(nullable = false)
    private String gpsAltitude;

    @Column(nullable = false)
    private String gpsTimestamp;

    @Column(nullable = false)
    private String gpsProvider;

    @Column(nullable = false)
    private String gpsSatellites;

    @Column(nullable = false)
    private String gpsSignal;

    @Column(nullable = false)
    private String gpsError;

    @Column(nullable = false)
    private String gpsPermission;
}