package com.ecommerce.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {
    private String id;
    private String title;
    private String description;
    private String category;
    private String subject;
    
    // Content
    @ElementCollection
    private List<String> modules;
    @ElementCollection
    private Map<String, String> materials;
    
    // Analytics
    private double price;
    private boolean free;
    private boolean active;
    private boolean featured;
    
    // Metrics
    private int duration;
    private int difficultyLevel;
    private int completionRate;
    
    // AI Analytics
    private double engagementScore;
    private double completionRate;
    private double satisfactionScore;
    private String difficultyRating;
    
    // Relationships
    @ElementCollection
    private List<String> prerequisites;
    @ElementCollection
    private List<String> relatedCourses;
    
    // Enrollments
    @ElementCollection
    private Map<String, Integer> enrolledUsers;
    @ElementCollection
    private Map<String, Integer> userProgress;
    
    // Ratings
    @ElementCollection
    private Map<String, Double> ratings;
    
    // Blockchain Information
    private String blockchainId;
    private String smartContractAddress;
    
    // Analytics
    private int totalEnrollments;
    private double averageRating;
    private int ratingCount;
    private double completionTime;
    
    // Content Statistics
    @ElementCollection
    private Map<String, Integer> moduleDurations;
    @ElementCollection
    private Map<String, Integer> moduleProgress;
    
    // Access Control
    private boolean publicAccess;
    private boolean requiresSubscription;
    private Date accessExpiry;
}
