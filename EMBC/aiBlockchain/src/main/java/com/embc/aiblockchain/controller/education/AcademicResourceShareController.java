package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceShareDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceShareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-shares")
public class AcademicResourceShareController {
    @Autowired
    private AcademicResourceShareService academicResourceShareService;

    @PostMapping
    public ResponseEntity<AcademicResourceShareDTO> createAcademicResourceShare(@RequestBody AcademicResourceShareDTO shareDTO) {
        AcademicResourceShareDTO createdShare = academicResourceShareService.createAcademicResourceShare(shareDTO);
        return new ResponseEntity<>(createdShare, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceShareDTO> getAcademicResourceShareById(@PathVariable Long id) {
        AcademicResourceShareDTO share = academicResourceShareService.getAcademicResourceShareById(id);
        return ResponseEntity.ok(share);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceShareDTO>> getAcademicResourceSharesByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceShareDTO> shares = academicResourceShareService.getAcademicResourceSharesByResourceId(resourceId);
        return ResponseEntity.ok(shares);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceShareDTO> updateAcademicResourceShare(
            @PathVariable Long id,
            @RequestBody AcademicResourceShareDTO shareDTO) {
        AcademicResourceShareDTO updatedShare = academicResourceShareService.updateAcademicResourceShare(id, shareDTO);
        return ResponseEntity.ok(updatedShare);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceShare(@PathVariable Long id) {
        academicResourceShareService.deleteAcademicResourceShare(id);
        return ResponseEntity.noContent().build();
    }
}
