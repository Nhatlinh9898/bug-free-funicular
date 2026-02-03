package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics")
public class AcademicResourceUsageMetricsController {
    @Autowired
    private AcademicResourceUsageMetricsService academicResourceUsageMetricsService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsDTO> createAcademicResourceUsageMetrics(@RequestBody AcademicResourceUsageMetricsDTO metricsDTO) {
        AcademicResourceUsageMetricsDTO createdMetrics = academicResourceUsageMetricsService.createAcademicResourceUsageMetrics(metricsDTO);
        return new ResponseEntity<>(createdMetrics, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsDTO> getAcademicResourceUsageMetricsById(@PathVariable Long id) {
        AcademicResourceUsageMetricsDTO metrics = academicResourceUsageMetricsService.getAcademicResourceUsageMetricsById(id);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsDTO>> getAcademicResourceUsageMetricsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsDTO> metrics = academicResourceUsageMetricsService.getAcademicResourceUsageMetricsByResourceType(resourceType);
        return ResponseEntity.ok(metrics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsDTO> updateAcademicResourceUsageMetrics(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsDTO metricsDTO) {
        AcademicResourceUsageMetricsDTO updatedMetrics = academicResourceUsageMetricsService.updateAcademicResourceUsageMetrics(id, metricsDTO);
        return ResponseEntity.ok(updatedMetrics);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetrics(@PathVariable Long id) {
        academicResourceUsageMetricsService.deleteAcademicResourceUsageMetrics(id);
        return ResponseEntity.noContent().build();
    }
}
