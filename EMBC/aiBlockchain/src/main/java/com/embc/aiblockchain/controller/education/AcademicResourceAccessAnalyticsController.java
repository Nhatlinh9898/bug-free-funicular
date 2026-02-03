package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessAnalyticsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-analytics")
public class AcademicResourceAccessAnalyticsController {
    @Autowired
    private AcademicResourceAccessAnalyticsService academicResourceAccessAnalyticsService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessAnalyticsDTO> createAcademicResourceAccessAnalytics(@RequestBody AcademicResourceAccessAnalyticsDTO analyticsDTO) {
        AcademicResourceAccessAnalyticsDTO createdAnalytics = academicResourceAccessAnalyticsService.createAcademicResourceAccessAnalytics(analyticsDTO);
        return new ResponseEntity<>(createdAnalytics, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessAnalyticsDTO> getAcademicResourceAccessAnalyticsById(@PathVariable Long id) {
        AcademicResourceAccessAnalyticsDTO analytics = academicResourceAccessAnalyticsService.getAcademicResourceAccessAnalyticsById(id);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessAnalyticsDTO>> getAcademicResourceAccessAnalyticsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessAnalyticsDTO> analytics = academicResourceAccessAnalyticsService.getAcademicResourceAccessAnalyticsByResourceType(resourceType);
        return ResponseEntity.ok(analytics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessAnalyticsDTO> updateAcademicResourceAccessAnalytics(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessAnalyticsDTO analyticsDTO) {
        AcademicResourceAccessAnalyticsDTO updatedAnalytics = academicResourceAccessAnalyticsService.updateAcademicResourceAccessAnalytics(id, analyticsDTO);
        return ResponseEntity.ok(updatedAnalytics);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessAnalytics(@PathVariable Long id) {
        academicResourceAccessAnalyticsService.deleteAcademicResourceAccessAnalytics(id);
        return ResponseEntity.noContent().build();
    }
}
