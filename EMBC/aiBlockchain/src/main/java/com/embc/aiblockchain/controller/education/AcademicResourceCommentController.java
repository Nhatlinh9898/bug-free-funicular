package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceCommentDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-comments")
public class AcademicResourceCommentController {
    @Autowired
    private AcademicResourceCommentService academicResourceCommentService;

    @PostMapping
    public ResponseEntity<AcademicResourceCommentDTO> createAcademicResourceComment(@RequestBody AcademicResourceCommentDTO commentDTO) {
        AcademicResourceCommentDTO createdComment = academicResourceCommentService.createAcademicResourceComment(commentDTO);
        return new ResponseEntity<>(createdComment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceCommentDTO> getAcademicResourceCommentById(@PathVariable Long id) {
        AcademicResourceCommentDTO comment = academicResourceCommentService.getAcademicResourceCommentById(id);
        return ResponseEntity.ok(comment);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceCommentDTO>> getAcademicResourceCommentsByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceCommentDTO> comments = academicResourceCommentService.getAcademicResourceCommentsByResourceId(resourceId);
        return ResponseEntity.ok(comments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceCommentDTO> updateAcademicResourceComment(
            @PathVariable Long id,
            @RequestBody AcademicResourceCommentDTO commentDTO) {
        AcademicResourceCommentDTO updatedComment = academicResourceCommentService.updateAcademicResourceComment(id, commentDTO);
        return ResponseEntity.ok(updatedComment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceComment(@PathVariable Long id) {
        academicResourceCommentService.deleteAcademicResourceComment(id);
        return ResponseEntity.noContent().build();
    }
}
