package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceViewDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-views")
public class AcademicResourceViewController {
    @Autowired
    private AcademicResourceViewService academicResourceViewService;

    @PostMapping
    public ResponseEntity<AcademicResourceViewDTO> createAcademicResourceView(@RequestBody AcademicResourceViewDTO viewDTO) {
        AcademicResourceViewDTO createdView = academicResourceViewService.createAcademicResourceView(viewDTO);
        return new ResponseEntity<>(createdView, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceViewDTO> getAcademicResourceViewById(@PathVariable Long id) {
        AcademicResourceViewDTO view = academicResourceViewService.getAcademicResourceViewById(id);
        return ResponseEntity.ok(view);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceViewDTO>> getAcademicResourceViewsByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceViewDTO> views = academicResourceViewService.getAcademicResourceViewsByResourceId(resourceId);
        return ResponseEntity.ok(views);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceViewDTO> updateAcademicResourceView(
            @PathVariable Long id,
            @RequestBody AcademicResourceViewDTO viewDTO) {
        AcademicResourceViewDTO updatedView = academicResourceViewService.updateAcademicResourceView(id, viewDTO);
        return ResponseEntity.ok(updatedView);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceView(@PathVariable Long id) {
        academicResourceViewService.deleteAcademicResourceView(id);
        return ResponseEntity.noContent().build();
    }
}
