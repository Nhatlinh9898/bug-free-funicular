package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics")
public class AcademicResourceAccessMetricsController {
    @Autowired
    private AcademicResourceAccessMetricsService academicResourceAccessMetricsService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsDTO> createAcademicResourceAccessMetrics(@RequestBody AcademicResourceAccessMetricsDTO metricsDTO) {
        AcademicResourceAccessMetricsDTO createdMetrics = academicResourceAccessMetricsService.createAcademicResourceAccessMetrics(metricsDTO);
        return new ResponseEntity<>(createdMetrics, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsDTO> getAcademicResourceAccessMetricsById(@PathVariable Long id) {
        AcademicResourceAccessMetricsDTO metrics = academicResourceAccessMetricsService.getAcademicResourceAccessMetricsById(id);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsDTO>> getAcademicResourceAccessMetricsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsDTO> metrics = academicResourceAccessMetricsService.getAcademicResourceAccessMetricsByResourceType(resourceType);
        return ResponseEntity.ok(metrics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsDTO> updateAcademicResourceAccessMetrics(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsDTO metricsDTO) {
        AcademicResourceAccessMetricsDTO updatedMetrics = academicResourceAccessMetricsService.updateAcademicResourceAccessMetrics(id, metricsDTO);
        return ResponseEntity.ok(updatedMetrics);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetrics(@PathVariable Long id) {
        academicResourceAccessMetricsService.deleteAcademicResourceAccessMetrics(id);
        return ResponseEntity.noContent().build();
    }
}
