package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics")
public class AcademicResourceAnalyticsController {
    @Autowired
    private AcademicResourceAnalyticsService academicResourceAnalyticsService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsDTO> createAcademicResourceAnalytics(@RequestBody AcademicResourceAnalyticsDTO analyticsDTO) {
        AcademicResourceAnalyticsDTO createdAnalytics = academicResourceAnalyticsService.createAcademicResourceAnalytics(analyticsDTO);
        return new ResponseEntity<>(createdAnalytics, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsDTO> getAcademicResourceAnalyticsById(@PathVariable Long id) {
        AcademicResourceAnalyticsDTO analytics = academicResourceAnalyticsService.getAcademicResourceAnalyticsById(id);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsDTO>> getAcademicResourceAnalyticsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsDTO> analytics = academicResourceAnalyticsService.getAcademicResourceAnalyticsByResourceType(resourceType);
        return ResponseEntity.ok(analytics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsDTO> updateAcademicResourceAnalytics(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsDTO analyticsDTO) {
        AcademicResourceAnalyticsDTO updatedAnalytics = academicResourceAnalyticsService.updateAcademicResourceAnalytics(id, analyticsDTO);
        return ResponseEntity.ok(updatedAnalytics);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalytics(@PathVariable Long id) {
        academicResourceAnalyticsService.deleteAcademicResourceAnalytics(id);
        return ResponseEntity.noContent().build();
    }
}
