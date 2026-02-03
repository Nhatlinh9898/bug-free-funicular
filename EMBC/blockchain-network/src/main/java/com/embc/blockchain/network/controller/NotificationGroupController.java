package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.service.NotificationGroupService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/notification/groups")
public class NotificationGroupController {
    
    private final NotificationGroupService groupService;
    
    public NotificationGroupController(NotificationGroupService groupService) {
        this.groupService = groupService;
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NotificationGroupService.NotificationGroup>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroups());
    }
    
    @GetMapping("/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationGroupService.NotificationGroup> getGroup(@PathVariable String groupId) {
        NotificationGroupService.NotificationGroup group = groupService.getGroup(groupId);
        if (group == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(group);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationGroupService.NotificationGroup> createGroup(
            @RequestBody NotificationGroupService.NotificationGroup group) {
        return ResponseEntity.ok(groupService.createGroup(group));
    }
    
    @PutMapping("/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateGroup(
            @PathVariable String groupId,
            @RequestBody NotificationGroupService.NotificationGroup updatedGroup) {
        groupService.updateGroup(groupId, updatedGroup);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteGroup(@PathVariable String groupId) {
        groupService.deleteGroup(groupId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{groupId}/members/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> addMemberToGroup(
            @PathVariable String groupId,
            @PathVariable String username) {
        groupService.addMemberToGroup(groupId, username);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{groupId}/members/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeMemberFromGroup(
            @PathVariable String groupId,
            @PathVariable String username) {
        groupService.removeMemberFromGroup(groupId, username);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<NotificationGroupService.NotificationGroup>> getUserGroups(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        return ResponseEntity.ok(groupService.getUserGroups(username));
    }
    
    @GetMapping("/user/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NotificationGroupService.NotificationGroup>> getUserGroups(
            @PathVariable String username) {
        return ResponseEntity.ok(groupService.getUserGroups(username));
    }
    
    @GetMapping("/preferences/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getGroupPreferences(@PathVariable String groupId) {
        return ResponseEntity.ok(groupService.getGroupPreferences(groupId));
    }
    
    @PostMapping("/preferences/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> setGroupPreferences(
            @PathVariable String groupId,
            @RequestBody Map<String, Object> preferences) {
        groupService.setGroupPreferences(groupId, preferences);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/inheritance/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> setInheritance(
            @PathVariable String groupId,
            @RequestParam boolean inherit) {
        groupService.setInheritance(groupId, inherit);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/validate/name")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> validateGroupName(@RequestParam String name) {
        return ResponseEntity.ok(
            groupService.getAllGroups().stream()
                .noneMatch(g -> g.getName().equalsIgnoreCase(name))
        );
    }
    
    @GetMapping("/validate/member")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> validateGroupMember(
            @RequestParam String username,
            @RequestParam String groupId) {
        return ResponseEntity.ok(
            groupService.isUserInGroup(username, groupId)
        );
    }
    
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAvailableTypes() {
        return ResponseEntity.ok(Arrays.asList(
            "SECURITY",
            "SYSTEM",
            "PERFORMANCE",
            "AUDIT",
            "COMPLIANCE"
        ));
    }
    
    @GetMapping("/channels")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAvailableChannels() {
        return ResponseEntity.ok(Arrays.asList(
            "EMAIL",
            "SLACK",
            "WEBHOOK",
            "CUSTOM"
        ));
    }
    
    @GetMapping("/times")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAvailableTimes() {
        return ResponseEntity.ok(Arrays.asList(
            "08:00-17:00",
            "24/7",
            "18:00-06:00"
        ));
    }
    
    @GetMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAvailableCategories() {
        return ResponseEntity.ok(Arrays.asList(
            "SECURITY",
            "SYSTEM",
            "PERFORMANCE",
            "AUDIT",
            "COMPLIANCE"
        ));
    }
}
