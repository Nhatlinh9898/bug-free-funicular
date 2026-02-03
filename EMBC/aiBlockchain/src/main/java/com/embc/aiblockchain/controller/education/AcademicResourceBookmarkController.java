package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceBookmarkDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceBookmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-bookmarks")
public class AcademicResourceBookmarkController {
    @Autowired
    private AcademicResourceBookmarkService academicResourceBookmarkService;

    @PostMapping
    public ResponseEntity<AcademicResourceBookmarkDTO> createAcademicResourceBookmark(@RequestBody AcademicResourceBookmarkDTO bookmarkDTO) {
        AcademicResourceBookmarkDTO createdBookmark = academicResourceBookmarkService.createAcademicResourceBookmark(bookmarkDTO);
        return new ResponseEntity<>(createdBookmark, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceBookmarkDTO> getAcademicResourceBookmarkById(@PathVariable Long id) {
        AcademicResourceBookmarkDTO bookmark = academicResourceBookmarkService.getAcademicResourceBookmarkById(id);
        return ResponseEntity.ok(bookmark);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicResourceBookmarkDTO>> getAcademicResourceBookmarksByStudentId(@PathVariable Long studentId) {
        List<AcademicResourceBookmarkDTO> bookmarks = academicResourceBookmarkService.getAcademicResourceBookmarksByStudentId(studentId);
        return ResponseEntity.ok(bookmarks);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceBookmarkDTO> updateAcademicResourceBookmark(
            @PathVariable Long id,
            @RequestBody AcademicResourceBookmarkDTO bookmarkDTO) {
        AcademicResourceBookmarkDTO updatedBookmark = academicResourceBookmarkService.updateAcademicResourceBookmark(id, bookmarkDTO);
        return ResponseEntity.ok(updatedBookmark);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceBookmark(@PathVariable Long id) {
        academicResourceBookmarkService.deleteAcademicResourceBookmark(id);
        return ResponseEntity.noContent().build();
    }
}
