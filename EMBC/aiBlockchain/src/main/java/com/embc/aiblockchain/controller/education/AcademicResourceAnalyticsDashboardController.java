package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsDashboardDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-dashboards")
public class AcademicResourceAnalyticsDashboardController {
    @Autowired
    private AcademicResourceAnalyticsDashboardService academicResourceAnalyticsDashboardService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsDashboardDTO> createAcademicResourceAnalyticsDashboard(@RequestBody AcademicResourceAnalyticsDashboardDTO dashboardDTO) {
        AcademicResourceAnalyticsDashboardDTO createdDashboard = academicResourceAnalyticsDashboardService.createAcademicResourceAnalyticsDashboard(dashboardDTO);
        return new ResponseEntity<>(createdDashboard, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsDashboardDTO> getAcademicResourceAnalyticsDashboardById(@PathVariable Long id) {
        AcademicResourceAnalyticsDashboardDTO dashboard = academicResourceAnalyticsDashboardService.getAcademicResourceAnalyticsDashboardById(id);
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsDashboardDTO>> getAcademicResourceAnalyticsDashboardsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsDashboardDTO> dashboards = academicResourceAnalyticsDashboardService.getAcademicResourceAnalyticsDashboardsByResourceType(resourceType);
        return ResponseEntity.ok(dashboards);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsDashboardDTO> updateAcademicResourceAnalyticsDashboard(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsDashboardDTO dashboardDTO) {
        AcademicResourceAnalyticsDashboardDTO updatedDashboard = academicResourceAnalyticsDashboardService.updateAcademicResourceAnalyticsDashboard(id, dashboardDTO);
        return ResponseEntity.ok(updatedDashboard);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsDashboard(@PathVariable Long id) {
        academicResourceAnalyticsDashboardService.deleteAcademicResourceAnalyticsDashboard(id);
        return ResponseEntity.noContent().build();
    }
}
