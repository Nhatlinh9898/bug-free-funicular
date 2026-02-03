package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicSupportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicSupportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-supports")
public class AcademicSupportController {
    @Autowired
    private AcademicSupportService academicSupportService;

    @PostMapping
    public ResponseEntity<AcademicSupportDTO> createAcademicSupport(@RequestBody AcademicSupportDTO supportDTO) {
        AcademicSupportDTO createdSupport = academicSupportService.createAcademicSupport(supportDTO);
        return new ResponseEntity<>(createdSupport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicSupportDTO> getAcademicSupportById(@PathVariable Long id) {
        AcademicSupportDTO support = academicSupportService.getAcademicSupportById(id);
        return ResponseEntity.ok(support);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicSupportDTO>> getAcademicSupportsByStudentId(@PathVariable Long studentId) {
        List<AcademicSupportDTO> supports = academicSupportService.getAcademicSupportsByStudentId(studentId);
        return ResponseEntity.ok(supports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicSupportDTO> updateAcademicSupport(
            @PathVariable Long id,
            @RequestBody AcademicSupportDTO supportDTO) {
        AcademicSupportDTO updatedSupport = academicSupportService.updateAcademicSupport(id, supportDTO);
        return ResponseEntity.ok(updatedSupport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicSupport(@PathVariable Long id) {
        academicSupportService.deleteAcademicSupport(id);
        return ResponseEntity.noContent().build();
    }
}
