package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.CourseMaterialDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.CourseMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/course-materials")
public class CourseMaterialController {
    @Autowired
    private CourseMaterialService courseMaterialService;

    @PostMapping
    public ResponseEntity<CourseMaterialDTO> createCourseMaterial(@RequestBody CourseMaterialDTO materialDTO) {
        CourseMaterialDTO createdMaterial = courseMaterialService.createCourseMaterial(materialDTO);
        return new ResponseEntity<>(createdMaterial, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseMaterialDTO> getCourseMaterialById(@PathVariable Long id) {
        CourseMaterialDTO material = courseMaterialService.getCourseMaterialById(id);
        return ResponseEntity.ok(material);
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseMaterialDTO>> getCourseMaterialsByCourseId(@PathVariable Long courseId) {
        List<CourseMaterialDTO> materials = courseMaterialService.getCourseMaterialsByCourseId(courseId);
        return ResponseEntity.ok(materials);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseMaterialDTO> updateCourseMaterial(
            @PathVariable Long id,
            @RequestBody CourseMaterialDTO materialDTO) {
        CourseMaterialDTO updatedMaterial = courseMaterialService.updateCourseMaterial(id, materialDTO);
        return ResponseEntity.ok(updatedMaterial);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourseMaterial(@PathVariable Long id) {
        courseMaterialService.deleteCourseMaterial(id);
        return ResponseEntity.noContent().build();
    }
}
