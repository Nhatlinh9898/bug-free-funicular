package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceDownloadDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceDownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-downloads")
public class AcademicResourceDownloadController {
    @Autowired
    private AcademicResourceDownloadService academicResourceDownloadService;

    @PostMapping
    public ResponseEntity<AcademicResourceDownloadDTO> createAcademicResourceDownload(@RequestBody AcademicResourceDownloadDTO downloadDTO) {
        AcademicResourceDownloadDTO createdDownload = academicResourceDownloadService.createAcademicResourceDownload(downloadDTO);
        return new ResponseEntity<>(createdDownload, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceDownloadDTO> getAcademicResourceDownloadById(@PathVariable Long id) {
        AcademicResourceDownloadDTO download = academicResourceDownloadService.getAcademicResourceDownloadById(id);
        return ResponseEntity.ok(download);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceDownloadDTO>> getAcademicResourceDownloadsByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceDownloadDTO> downloads = academicResourceDownloadService.getAcademicResourceDownloadsByResourceId(resourceId);
        return ResponseEntity.ok(downloads);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceDownloadDTO> updateAcademicResourceDownload(
            @PathVariable Long id,
            @RequestBody AcademicResourceDownloadDTO downloadDTO) {
        AcademicResourceDownloadDTO updatedDownload = academicResourceDownloadService.updateAcademicResourceDownload(id, downloadDTO);
        return ResponseEntity.ok(updatedDownload);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceDownload(@PathVariable Long id) {
        academicResourceDownloadService.deleteAcademicResourceDownload(id);
        return ResponseEntity.noContent().build();
    }
}
