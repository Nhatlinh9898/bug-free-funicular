package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usages")
public class AcademicResourceUsageController {
    @Autowired
    private AcademicResourceUsageService academicResourceUsageService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageDTO> createAcademicResourceUsage(@RequestBody AcademicResourceUsageDTO usageDTO) {
        AcademicResourceUsageDTO createdUsage = academicResourceUsageService.createAcademicResourceUsage(usageDTO);
        return new ResponseEntity<>(createdUsage, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageDTO> getAcademicResourceUsageById(@PathVariable Long id) {
        AcademicResourceUsageDTO usage = academicResourceUsageService.getAcademicResourceUsageById(id);
        return ResponseEntity.ok(usage);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageDTO>> getAcademicResourceUsagesByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageDTO> usages = academicResourceUsageService.getAcademicResourceUsagesByResourceType(resourceType);
        return ResponseEntity.ok(usages);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageDTO> updateAcademicResourceUsage(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageDTO usageDTO) {
        AcademicResourceUsageDTO updatedUsage = academicResourceUsageService.updateAcademicResourceUsage(id, usageDTO);
        return ResponseEntity.ok(updatedUsage);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsage(@PathVariable Long id) {
        academicResourceUsageService.deleteAcademicResourceUsage(id);
        return ResponseEntity.noContent().build();
    }
}
