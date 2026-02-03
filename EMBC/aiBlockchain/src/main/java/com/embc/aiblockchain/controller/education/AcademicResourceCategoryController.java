package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceCategoryDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-categories")
public class AcademicResourceCategoryController {
    @Autowired
    private AcademicResourceCategoryService academicResourceCategoryService;

    @PostMapping
    public ResponseEntity<AcademicResourceCategoryDTO> createAcademicResourceCategory(@RequestBody AcademicResourceCategoryDTO categoryDTO) {
        AcademicResourceCategoryDTO createdCategory = academicResourceCategoryService.createAcademicResourceCategory(categoryDTO);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceCategoryDTO> getAcademicResourceCategoryById(@PathVariable Long id) {
        AcademicResourceCategoryDTO category = academicResourceCategoryService.getAcademicResourceCategoryById(id);
        return ResponseEntity.ok(category);
    }

    @GetMapping("/parent/{parentCategoryId}")
    public ResponseEntity<List<AcademicResourceCategoryDTO>> getAcademicResourceCategoriesByParentId(@PathVariable Long parentCategoryId) {
        List<AcademicResourceCategoryDTO> categories = academicResourceCategoryService.getAcademicResourceCategoriesByParentId(parentCategoryId);
        return ResponseEntity.ok(categories);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceCategoryDTO> updateAcademicResourceCategory(
            @PathVariable Long id,
            @RequestBody AcademicResourceCategoryDTO categoryDTO) {
        AcademicResourceCategoryDTO updatedCategory = academicResourceCategoryService.updateAcademicResourceCategory(id, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceCategory(@PathVariable Long id) {
        academicResourceCategoryService.deleteAcademicResourceCategory(id);
        return ResponseEntity.noContent().build();
    }
}
