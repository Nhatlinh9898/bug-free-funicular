package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics")
public class AcademicResourceAnalyticsMetricsController {
    @Autowired
    private AcademicResourceAnalyticsMetricsService academicResourceAnalyticsMetricsService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsDTO> createAcademicResourceAnalyticsMetrics(@RequestBody AcademicResourceAnalyticsMetricsDTO metricsDTO) {
        AcademicResourceAnalyticsMetricsDTO createdMetrics = academicResourceAnalyticsMetricsService.createAcademicResourceAnalyticsMetrics(metricsDTO);
        return new ResponseEntity<>(createdMetrics, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsDTO> getAcademicResourceAnalyticsMetricsById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsDTO metrics = academicResourceAnalyticsMetricsService.getAcademicResourceAnalyticsMetricsById(id);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsDTO>> getAcademicResourceAnalyticsMetricsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsDTO> metrics = academicResourceAnalyticsMetricsService.getAcademicResourceAnalyticsMetricsByResourceType(resourceType);
        return ResponseEntity.ok(metrics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsDTO> updateAcademicResourceAnalyticsMetrics(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsDTO metricsDTO) {
        AcademicResourceAnalyticsMetricsDTO updatedMetrics = academicResourceAnalyticsMetricsService.updateAcademicResourceAnalyticsMetrics(id, metricsDTO);
        return ResponseEntity.ok(updatedMetrics);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetrics(@PathVariable Long id) {
        academicResourceAnalyticsMetricsService.deleteAcademicResourceAnalyticsMetrics(id);
        return ResponseEntity.noContent().build();
    }
}
