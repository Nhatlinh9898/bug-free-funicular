package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageAnalyticsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-analytics")
public class AcademicResourceUsageAnalyticsController {
    @Autowired
    private AcademicResourceUsageAnalyticsService academicResourceUsageAnalyticsService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageAnalyticsDTO> createAcademicResourceUsageAnalytics(@RequestBody AcademicResourceUsageAnalyticsDTO analyticsDTO) {
        AcademicResourceUsageAnalyticsDTO createdAnalytics = academicResourceUsageAnalyticsService.createAcademicResourceUsageAnalytics(analyticsDTO);
        return new ResponseEntity<>(createdAnalytics, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageAnalyticsDTO> getAcademicResourceUsageAnalyticsById(@PathVariable Long id) {
        AcademicResourceUsageAnalyticsDTO analytics = academicResourceUsageAnalyticsService.getAcademicResourceUsageAnalyticsById(id);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageAnalyticsDTO>> getAcademicResourceUsageAnalyticsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageAnalyticsDTO> analytics = academicResourceUsageAnalyticsService.getAcademicResourceUsageAnalyticsByResourceType(resourceType);
        return ResponseEntity.ok(analytics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageAnalyticsDTO> updateAcademicResourceUsageAnalytics(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageAnalyticsDTO analyticsDTO) {
        AcademicResourceUsageAnalyticsDTO updatedAnalytics = academicResourceUsageAnalyticsService.updateAcademicResourceUsageAnalytics(id, analyticsDTO);
        return ResponseEntity.ok(updatedAnalytics);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageAnalytics(@PathVariable Long id) {
        academicResourceUsageAnalyticsService.deleteAcademicResourceUsageAnalytics(id);
        return ResponseEntity.noContent().build();
    }
}
