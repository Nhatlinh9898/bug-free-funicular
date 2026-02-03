package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceTagDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-tags")
public class AcademicResourceTagController {
    @Autowired
    private AcademicResourceTagService academicResourceTagService;

    @PostMapping
    public ResponseEntity<AcademicResourceTagDTO> createAcademicResourceTag(@RequestBody AcademicResourceTagDTO tagDTO) {
        AcademicResourceTagDTO createdTag = academicResourceTagService.createAcademicResourceTag(tagDTO);
        return new ResponseEntity<>(createdTag, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceTagDTO> getAcademicResourceTagById(@PathVariable Long id) {
        AcademicResourceTagDTO tag = academicResourceTagService.getAcademicResourceTagById(id);
        return ResponseEntity.ok(tag);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceTagDTO>> getAcademicResourceTagsByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceTagDTO> tags = academicResourceTagService.getAcademicResourceTagsByResourceId(resourceId);
        return ResponseEntity.ok(tags);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceTagDTO> updateAcademicResourceTag(
            @PathVariable Long id,
            @RequestBody AcademicResourceTagDTO tagDTO) {
        AcademicResourceTagDTO updatedTag = academicResourceTagService.updateAcademicResourceTag(id, tagDTO);
        return ResponseEntity.ok(updatedTag);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceTag(@PathVariable Long id) {
        academicResourceTagService.deleteAcademicResourceTag(id);
        return ResponseEntity.noContent().build();
    }
}
