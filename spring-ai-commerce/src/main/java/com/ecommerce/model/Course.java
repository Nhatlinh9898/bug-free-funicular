package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "courses")
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    
    private String title;
    private String description;
    private String category;
    private String subject;
    
    @ElementCollection
    private List<String> modules = new ArrayList<>();
    
    @ElementCollection
    private Map<String, String> materials = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> enrolledUsers = new HashMap<>();
    
    @ElementCollection
    private Map<String, Integer> userProgress = new HashMap<>();
    
    @ElementCollection
    private Map<String, Double> ratings = new HashMap<>();
    
    private double price;
    private boolean free;
    private boolean active;
    private boolean featured;
    
    private int duration;
    private int difficultyLevel;
    private int completionRate;
    
    @ElementCollection
    private List<String> prerequisites = new ArrayList<>();
    
    @ElementCollection
    private List<String> relatedCourses = new ArrayList<>();
    
    private Date createdAt;
    private Date updatedAt;
    
    // AI-powered analytics
    private double engagementScore;
    private double completionRate;
    private double satisfactionScore;
    private String difficultyRating;
    
    // Blockchain integration
    private String blockchainId;
    private String smartContractAddress;
    
    public void addModule(String moduleId) {
        modules.add(moduleId);
    }
    
    public void addMaterial(String type, String url) {
        materials.put(type, url);
    }
    
    public void enrollUser(String userId) {
        enrolledUsers.put(userId, 1);
    }
    
    public void updateProgress(String userId, int progress) {
        userProgress.put(userId, progress);
        updateCompletionRate();
    }
    
    public void addRating(String userId, double rating) {
        ratings.put(userId, rating);
        updateSatisfactionScore();
    }
    
    public void addPrerequisite(String courseId) {
        prerequisites.add(courseId);
    }
    
    public void addRelatedCourse(String courseId) {
        relatedCourses.add(courseId);
    }
    
    private void updateCompletionRate() {
        int totalUsers = enrolledUsers.size();
        int totalCompleted = (int) userProgress.values().stream()
                .filter(progress -> progress == 100)
                .count();
        completionRate = (totalUsers > 0) ? (totalCompleted * 100 / totalUsers) : 0;
    }
    
    private void updateSatisfactionScore() {
        double total = ratings.values().stream().mapToDouble(Double::doubleValue).sum();
        satisfactionScore = (ratings.size() > 0) ? (total / ratings.size()) : 0;
    }
}
