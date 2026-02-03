package com.embc.blockchain.network.service;

import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class NotificationGroupService {
    
    private final Map<String, NotificationGroup> groups = new ConcurrentHashMap<>();
    private final UserDetailsService userDetailsService;
    
    public NotificationGroupService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
        initializeDefaultGroups();
    }
    
    public static class NotificationGroup {
        private final String id;
        private final String name;
        private final String description;
        private final Set<String> members;
        private final Map<String, Boolean> notificationTypes;
        private final Map<String, Boolean> notificationChannels;
        private final Map<String, String> notificationTimes;
        private final Map<String, Integer> notificationFrequencies;
        private final Map<String, List<String>> notificationCategories;
        private final boolean inheritPreferences;
        
        public NotificationGroup(
            String id,
            String name,
            String description,
            Set<String> members,
            Map<String, Boolean> notificationTypes,
            Map<String, Boolean> notificationChannels,
            Map<String, String> notificationTimes,
            Map<String, Integer> notificationFrequencies,
            Map<String, List<String>> notificationCategories,
            boolean inheritPreferences) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.members = members;
            this.notificationTypes = notificationTypes;
            this.notificationChannels = notificationChannels;
            this.notificationTimes = notificationTimes;
            this.notificationFrequencies = notificationFrequencies;
            this.notificationCategories = notificationCategories;
            this.inheritPreferences = inheritPreferences;
        }
        
        // Getters
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public Set<String> getMembers() { return new HashSet<>(members); }
        public Map<String, Boolean> getNotificationTypes() { return new HashMap<>(notificationTypes); }
        public Map<String, Boolean> getNotificationChannels() { return new HashMap<>(notificationChannels); }
        public Map<String, String> getNotificationTimes() { return new HashMap<>(notificationTimes); }
        public Map<String, Integer> getNotificationFrequencies() { return new HashMap<>(notificationFrequencies); }
        public Map<String, List<String>> getNotificationCategories() { return new HashMap<>(notificationCategories); }
        public boolean isInheritPreferences() { return inheritPreferences; }
        
        // Setters
        public void addMember(String username) {
            members.add(username);
        }
        
        public void removeMember(String username) {
            members.remove(username);
        }
        
        public void setNotificationType(String type, boolean enabled) {
            notificationTypes.put(type, enabled);
        }
        
        public void setNotificationChannel(String channel, boolean enabled) {
            notificationChannels.put(channel, enabled);
        }
        
        public void setNotificationTime(String type, String time) {
            notificationTimes.put(type, time);
        }
        
        public void setNotificationFrequency(String type, int frequency) {
            notificationFrequencies.put(type, frequency);
        }
        
        public void setNotificationCategories(String type, List<String> categories) {
            notificationCategories.put(type, categories);
        }
    }
    
    private void initializeDefaultGroups() {
        // Security team group
        String securityGroupId = UUID.randomUUID().toString();
        NotificationGroup securityGroup = new NotificationGroup(
            securityGroupId,
            "Security Team",
            "Group for security-related notifications",
            new HashSet<>(Arrays.asList("admin", "security1", "security2")),
            Map.of(
                "EMAIL", true,
                "SLACK", true,
                "WEBHOOK", true
            ),
            Map.of(
                "EMAIL", true,
                "SLACK", true,
                "WEBHOOK", true
            ),
            Map.of(
                "SECURITY", "24/7",
                "SYSTEM", "08:00-17:00"
            ),
            Map.of(
                "SECURITY", 60, // 1 minute
                "SYSTEM", 300 // 5 minutes
            ),
            Map.of(
                "SECURITY", Arrays.asList("SECURITY", "AUDIT"),
                "SYSTEM", Arrays.asList("SYSTEM", "PERFORMANCE")
            ),
            true
        );
        groups.put(securityGroupId, securityGroup);
        
        // Operations team group
        String opsGroupId = UUID.randomUUID().toString();
        NotificationGroup opsGroup = new NotificationGroup(
            opsGroupId,
            "Operations Team",
            "Group for operations-related notifications",
            new HashSet<>(Arrays.asList("ops1", "ops2", "ops3")),
            Map.of(
                "EMAIL", true,
                "SLACK", true,
                "WEBHOOK", false
            ),
            Map.of(
                "EMAIL", true,
                "SLACK", true,
                "WEBHOOK", false
            ),
            Map.of(
                "SYSTEM", "08:00-17:00",
                "PERFORMANCE", "08:00-17:00"
            ),
            Map.of(
                "SYSTEM", 300, // 5 minutes
                "PERFORMANCE", 600 // 10 minutes
            ),
            Map.of(
                "SYSTEM", Arrays.asList("SYSTEM", "AUDIT"),
                "PERFORMANCE", Arrays.asList("PERFORMANCE", "SYSTEM")
            ),
            true
        );
        groups.put(opsGroupId, opsGroup);
    }
    
    public NotificationGroup createGroup(NotificationGroup group) {
        String id = UUID.randomUUID().toString();
        NotificationGroup newGroup = new NotificationGroup(
            id,
            group.getName(),
            group.getDescription(),
            group.getMembers(),
            group.getNotificationTypes(),
            group.getNotificationChannels(),
            group.getNotificationTimes(),
            group.getNotificationFrequencies(),
            group.getNotificationCategories(),
            group.isInheritPreferences()
        );
        groups.put(id, newGroup);
        return newGroup;
    }
    
    public NotificationGroup getGroup(String groupId) {
        return groups.get(groupId);
    }
    
    public List<NotificationGroup> getAllGroups() {
        return new ArrayList<>(groups.values());
    }
    
    public void updateGroup(String groupId, NotificationGroup updatedGroup) {
        NotificationGroup existingGroup = groups.get(groupId);
        if (existingGroup != null) {
            existingGroup.setNotificationType(updatedGroup.getNotificationTypes());
            existingGroup.setNotificationChannel(updatedGroup.getNotificationChannels());
            existingGroup.setNotificationTime(updatedGroup.getNotificationTimes());
            existingGroup.setNotificationFrequency(updatedGroup.getNotificationFrequencies());
            existingGroup.setNotificationCategories(updatedGroup.getNotificationCategories());
        }
    }
    
    public void deleteGroup(String groupId) {
        groups.remove(groupId);
    }
    
    public void addMemberToGroup(String groupId, String username) {
        NotificationGroup group = groups.get(groupId);
        if (group != null) {
            group.addMember(username);
        }
    }
    
    public void removeMemberFromGroup(String groupId, String username) {
        NotificationGroup group = groups.get(groupId);
        if (group != null) {
            group.removeMember(username);
        }
    }
    
    public List<NotificationGroup> getUserGroups(String username) {
        return groups.values().stream()
            .filter(group -> group.getMembers().contains(username))
            .collect(Collectors.toList());
    }
    
    public boolean isUserInGroup(String username, String groupId) {
        NotificationGroup group = groups.get(groupId);
        return group != null && group.getMembers().contains(username);
    }
    
    public Map<String, Object> getGroupPreferences(String groupId) {
        NotificationGroup group = groups.get(groupId);
        if (group == null) {
            return Collections.emptyMap();
        }
        
        return Map.of(
            "types", group.getNotificationTypes(),
            "channels", group.getNotificationChannels(),
            "times", group.getNotificationTimes(),
            "frequencies", group.getNotificationFrequencies(),
            "categories", group.getNotificationCategories(),
            "inheritPreferences", group.isInheritPreferences()
        );
    }
    
    public void setGroupPreferences(
            String groupId,
            Map<String, Object> preferences) {
        
        NotificationGroup group = groups.get(groupId);
        if (group == null) {
            return;
        }
        
        // Update types
        if (preferences.containsKey("types")) {
            Map<String, Boolean> types = (Map<String, Boolean>) preferences.get("types");
            types.forEach(group::setNotificationType);
        }
        
        // Update channels
        if (preferences.containsKey("channels")) {
            Map<String, Boolean> channels = (Map<String, Boolean>) preferences.get("channels");
            channels.forEach(group::setNotificationChannel);
        }
        
        // Update times
        if (preferences.containsKey("times")) {
            Map<String, String> times = (Map<String, String>) preferences.get("times");
            times.forEach(group::setNotificationTime);
        }
        
        // Update frequencies
        if (preferences.containsKey("frequencies")) {
            Map<String, Integer> frequencies = (Map<String, Integer>) preferences.get("frequencies");
            frequencies.forEach(group::setNotificationFrequency);
        }
        
        // Update categories
        if (preferences.containsKey("categories")) {
            Map<String, List<String>> categories = (Map<String, List<String>>) preferences.get("categories");
            categories.forEach(group::setNotificationCategories);
        }
    }
    
    public void setInheritance(String groupId, boolean inherit) {
        NotificationGroup group = groups.get(groupId);
        if (group != null) {
            group.setInheritPreferences(inherit);
        }
    }
}
