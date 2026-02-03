package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-accesses")
public class AcademicResourceAccessController {
    @Autowired
    private AcademicResourceAccessService academicResourceAccessService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessDTO> createAcademicResourceAccess(@RequestBody AcademicResourceAccessDTO accessDTO) {
        AcademicResourceAccessDTO createdAccess = academicResourceAccessService.createAcademicResourceAccess(accessDTO);
        return new ResponseEntity<>(createdAccess, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessDTO> getAcademicResourceAccessById(@PathVariable Long id) {
        AcademicResourceAccessDTO access = academicResourceAccessService.getAcademicResourceAccessById(id);
        return ResponseEntity.ok(access);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicResourceAccessDTO>> getAcademicResourceAccessesByStudentId(@PathVariable Long studentId) {
        List<AcademicResourceAccessDTO> accesses = academicResourceAccessService.getAcademicResourceAccessesByStudentId(studentId);
        return ResponseEntity.ok(accesses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessDTO> updateAcademicResourceAccess(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessDTO accessDTO) {
        AcademicResourceAccessDTO updatedAccess = academicResourceAccessService.updateAcademicResourceAccess(id, accessDTO);
        return ResponseEntity.ok(updatedAccess);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccess(@PathVariable Long id) {
        academicResourceAccessService.deleteAcademicResourceAccess(id);
        return ResponseEntity.noContent().build();
    }
}
