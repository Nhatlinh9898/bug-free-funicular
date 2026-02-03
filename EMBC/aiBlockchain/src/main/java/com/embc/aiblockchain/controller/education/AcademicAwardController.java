package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicAwardDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicAwardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-awards")
public class AcademicAwardController {
    @Autowired
    private AcademicAwardService academicAwardService;

    @PostMapping
    public ResponseEntity<AcademicAwardDTO> createAcademicAward(@RequestBody AcademicAwardDTO awardDTO) {
        AcademicAwardDTO createdAward = academicAwardService.createAcademicAward(awardDTO);
        return new ResponseEntity<>(createdAward, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicAwardDTO> getAcademicAwardById(@PathVariable Long id) {
        AcademicAwardDTO award = academicAwardService.getAcademicAwardById(id);
        return ResponseEntity.ok(award);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicAwardDTO>> getAcademicAwardsByStudentId(@PathVariable Long studentId) {
        List<AcademicAwardDTO> awards = academicAwardService.getAcademicAwardsByStudentId(studentId);
        return ResponseEntity.ok(awards);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicAwardDTO> updateAcademicAward(
            @PathVariable Long id,
            @RequestBody AcademicAwardDTO awardDTO) {
        AcademicAwardDTO updatedAward = academicAwardService.updateAcademicAward(id, awardDTO);
        return ResponseEntity.ok(updatedAward);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicAward(@PathVariable Long id) {
        academicAwardService.deleteAcademicAward(id);
        return ResponseEntity.noContent().build();
    }
}
