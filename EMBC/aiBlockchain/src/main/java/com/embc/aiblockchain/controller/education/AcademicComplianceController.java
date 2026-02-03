package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicComplianceDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicComplianceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-compliances")
public class AcademicComplianceController {
    @Autowired
    private AcademicComplianceService academicComplianceService;

    @PostMapping
    public ResponseEntity<AcademicComplianceDTO> createAcademicCompliance(@RequestBody AcademicComplianceDTO complianceDTO) {
        AcademicComplianceDTO createdCompliance = academicComplianceService.createAcademicCompliance(complianceDTO);
        return new ResponseEntity<>(createdCompliance, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicComplianceDTO> getAcademicComplianceById(@PathVariable Long id) {
        AcademicComplianceDTO compliance = academicComplianceService.getAcademicComplianceById(id);
        return ResponseEntity.ok(compliance);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicComplianceDTO>> getAcademicCompliancesByStudentId(@PathVariable Long studentId) {
        List<AcademicComplianceDTO> compliances = academicComplianceService.getAcademicCompliancesByStudentId(studentId);
        return ResponseEntity.ok(compliances);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicComplianceDTO> updateAcademicCompliance(
            @PathVariable Long id,
            @RequestBody AcademicComplianceDTO complianceDTO) {
        AcademicComplianceDTO updatedCompliance = academicComplianceService.updateAcademicCompliance(id, complianceDTO);
        return ResponseEntity.ok(updatedCompliance);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicCompliance(@PathVariable Long id) {
        academicComplianceService.deleteAcademicCompliance(id);
        return ResponseEntity.noContent().build();
    }
}
