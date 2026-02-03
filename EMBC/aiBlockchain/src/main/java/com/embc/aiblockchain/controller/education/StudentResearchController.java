package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentResearchDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentResearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-researches")
public class StudentResearchController {
    @Autowired
    private StudentResearchService studentResearchService;

    @PostMapping
    public ResponseEntity<StudentResearchDTO> createStudentResearch(@RequestBody StudentResearchDTO researchDTO) {
        StudentResearchDTO createdResearch = studentResearchService.createStudentResearch(researchDTO);
        return new ResponseEntity<>(createdResearch, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResearchDTO> getStudentResearchById(@PathVariable Long id) {
        StudentResearchDTO research = studentResearchService.getStudentResearchById(id);
        return ResponseEntity.ok(research);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentResearchDTO>> getStudentResearchesByStudentId(@PathVariable Long studentId) {
        List<StudentResearchDTO> researches = studentResearchService.getStudentResearchesByStudentId(studentId);
        return ResponseEntity.ok(researches);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResearchDTO> updateStudentResearch(
            @PathVariable Long id,
            @RequestBody StudentResearchDTO researchDTO) {
        StudentResearchDTO updatedResearch = studentResearchService.updateStudentResearch(id, researchDTO);
        return ResponseEntity.ok(updatedResearch);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentResearch(@PathVariable Long id) {
        studentResearchService.deleteStudentResearch(id);
        return ResponseEntity.noContent().build();
    }
}
