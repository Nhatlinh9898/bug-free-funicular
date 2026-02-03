package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-resources")
public class AcademicResourceController {
    @Autowired
    private AcademicResourceService academicResourceService;

    @PostMapping
    public ResponseEntity<AcademicResourceDTO> createAcademicResource(@RequestBody AcademicResourceDTO resourceDTO) {
        AcademicResourceDTO createdResource = academicResourceService.createAcademicResource(resourceDTO);
        return new ResponseEntity<>(createdResource, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceDTO> getAcademicResourceById(@PathVariable Long id) {
        AcademicResourceDTO resource = academicResourceService.getAcademicResourceById(id);
        return ResponseEntity.ok(resource);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceDTO>> getAcademicResourcesByType(@PathVariable String resourceType) {
        List<AcademicResourceDTO> resources = academicResourceService.getAcademicResourcesByType(resourceType);
        return ResponseEntity.ok(resources);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceDTO> updateAcademicResource(
            @PathVariable Long id,
            @RequestBody AcademicResourceDTO resourceDTO) {
        AcademicResourceDTO updatedResource = academicResourceService.updateAcademicResource(id, resourceDTO);
        return ResponseEntity.ok(updatedResource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResource(@PathVariable Long id) {
        academicResourceService.deleteAcademicResource(id);
        return ResponseEntity.noContent().build();
    }
}
