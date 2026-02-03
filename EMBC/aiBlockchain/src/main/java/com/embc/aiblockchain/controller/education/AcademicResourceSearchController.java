package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceSearchDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-searches")
public class AcademicResourceSearchController {
    @Autowired
    private AcademicResourceSearchService academicResourceSearchService;

    @PostMapping
    public ResponseEntity<AcademicResourceSearchDTO> createAcademicResourceSearch(@RequestBody AcademicResourceSearchDTO searchDTO) {
        AcademicResourceSearchDTO createdSearch = academicResourceSearchService.createAcademicResourceSearch(searchDTO);
        return new ResponseEntity<>(createdSearch, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceSearchDTO> getAcademicResourceSearchById(@PathVariable Long id) {
        AcademicResourceSearchDTO search = academicResourceSearchService.getAcademicResourceSearchById(id);
        return ResponseEntity.ok(search);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicResourceSearchDTO>> getAcademicResourceSearchesByStudentId(@PathVariable Long studentId) {
        List<AcademicResourceSearchDTO> searches = academicResourceSearchService.getAcademicResourceSearchesByStudentId(studentId);
        return ResponseEntity.ok(searches);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceSearchDTO> updateAcademicResourceSearch(
            @PathVariable Long id,
            @RequestBody AcademicResourceSearchDTO searchDTO) {
        AcademicResourceSearchDTO updatedSearch = academicResourceSearchService.updateAcademicResourceSearch(id, searchDTO);
        return ResponseEntity.ok(updatedSearch);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceSearch(@PathVariable Long id) {
        academicResourceSearchService.deleteAcademicResourceSearch(id);
        return ResponseEntity.noContent().build();
    }
}
