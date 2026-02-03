package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentPlacementDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentPlacementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-placements")
public class StudentPlacementController {
    @Autowired
    private StudentPlacementService studentPlacementService;

    @PostMapping
    public ResponseEntity<StudentPlacementDTO> createStudentPlacement(@RequestBody StudentPlacementDTO placementDTO) {
        StudentPlacementDTO createdPlacement = studentPlacementService.createStudentPlacement(placementDTO);
        return new ResponseEntity<>(createdPlacement, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentPlacementDTO> getStudentPlacementById(@PathVariable Long id) {
        StudentPlacementDTO placement = studentPlacementService.getStudentPlacementById(id);
        return ResponseEntity.ok(placement);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentPlacementDTO>> getStudentPlacementsByStudentId(@PathVariable Long studentId) {
        List<StudentPlacementDTO> placements = studentPlacementService.getStudentPlacementsByStudentId(studentId);
        return ResponseEntity.ok(placements);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentPlacementDTO> updateStudentPlacement(
            @PathVariable Long id,
            @RequestBody StudentPlacementDTO placementDTO) {
        StudentPlacementDTO updatedPlacement = studentPlacementService.updateStudentPlacement(id, placementDTO);
        return ResponseEntity.ok(updatedPlacement);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentPlacement(@PathVariable Long id) {
        studentPlacementService.deleteStudentPlacement(id);
        return ResponseEntity.noContent().build();
    }
}
