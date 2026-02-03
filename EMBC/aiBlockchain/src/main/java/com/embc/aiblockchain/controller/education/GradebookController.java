package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.GradebookDTO;
import com.embc.aiblockchain.dto.education.GradebookEntryDTO;
import com.embc.aiblockchain.service.education.GradebookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/education/gradebooks")
@RequiredArgsConstructor
public class GradebookController {

    private final GradebookService gradebookService;

    @GetMapping
    public ResponseEntity<Page<GradebookDTO>> getAllGradebooks(Pageable pageable) {
        return ResponseEntity.ok(gradebookService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GradebookDTO> getGradebookById(@PathVariable Long id) {
        return ResponseEntity.ok(gradebookService.findById(id));
    }

    @PostMapping
    public ResponseEntity<GradebookDTO> createGradebook(@RequestBody GradebookDTO gradebookDTO) {
        return ResponseEntity.ok(gradebookService.createGradebook(gradebookDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GradebookDTO> updateGradebook(
            @PathVariable Long id, 
            @RequestBody GradebookDTO gradebookDTO) {
        return ResponseEntity.ok(gradebookService.updateGradebook(id, gradebookDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGradebook(@PathVariable Long id) {
        gradebookService.deleteGradebook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<Page<GradebookDTO>> getGradebooksByCourse(
            @PathVariable Long courseId, 
            Pageable pageable) {
        return ResponseEntity.ok(gradebookService.findByCourseId(courseId, pageable));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Page<GradebookDTO>> getGradebooksByStudent(
            @PathVariable Long studentId, 
            Pageable pageable) {
        return ResponseEntity.ok(gradebookService.findByStudentId(studentId, pageable));
    }

    @PostMapping("/{gradebookId}/entries")
    public ResponseEntity<GradebookEntryDTO> addGradebookEntry(
            @PathVariable Long gradebookId, 
            @RequestBody GradebookEntryDTO entryDTO) {
        return ResponseEntity.ok(gradebookService.addGradebookEntry(gradebookId, entryDTO));
    }

    @PutMapping("/entries/{entryId}")
    public ResponseEntity<GradebookEntryDTO> updateGradebookEntry(
            @PathVariable Long entryId, 
            @RequestBody GradebookEntryDTO entryDTO) {
        return ResponseEntity.ok(gradebookService.updateGradebookEntry(entryId, entryDTO));
    }

    @DeleteMapping("/entries/{entryId}")
    public ResponseEntity<Void> deleteGradebookEntry(@PathVariable Long entryId) {
        gradebookService.deleteGradebookEntry(entryId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{gradebookId}/finalize")
    public ResponseEntity<GradebookDTO> finalizeGradebook(@PathVariable Long gradebookId) {
        return ResponseEntity.ok(gradebookService.finalizeGradebook(gradebookId));
    }

    @PostMapping("/{gradebookId}/unfinalize")
    public ResponseEntity<GradebookDTO> unfinalizeGradebook(@PathVariable Long gradebookId) {
        return ResponseEntity.ok(gradebookService.unfinalizeGradebook(gradebookId));
    }

    @GetMapping("/{gradebookId}/statistics")
    public ResponseEntity<Map<String, Object>> getGradebookStatistics(@PathVariable Long gradebookId) {
        return ResponseEntity.ok(gradebookService.calculateStatistics(gradebookId));
    }

    @GetMapping("/{gradebookId}/export")
    public ResponseEntity<byte[]> exportGradebook(@PathVariable Long gradebookId) {
        byte[] fileContent = gradebookService.exportGradebook(gradebookId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=gradebook_" + gradebookId + ".xlsx")
                .body(fileContent);
    }

    @PostMapping("/import/entries/{gradebookId}")
    public ResponseEntity<Void> importGradebookEntries(
            @PathVariable Long gradebookId,
            @RequestParam("file") MultipartFile file) {
        gradebookService.importGradebookEntries(gradebookId, file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{gradebookId}/student/{studentId}")
    public ResponseEntity<List<GradebookEntryDTO>> getStudentGrades(
            @PathVariable Long gradebookId,
            @PathVariable Long studentId) {
        return ResponseEntity.ok(gradebookService.getStudentGrades(gradebookId, studentId));
    }

    @PostMapping("/{gradebookId}/categories")
    public ResponseEntity<GradebookDTO> addCategory(
            @PathVariable Long gradebookId,
            @RequestParam String categoryName,
            @RequestParam double weight) {
        return ResponseEntity.ok(gradebookService.addCategory(gradebookId, categoryName, weight));
    }

    @DeleteMapping("/{gradebookId}/categories/{categoryName}")
    public ResponseEntity<GradebookDTO> removeCategory(
            @PathVariable Long gradebookId,
            @PathVariable String categoryName) {
        return ResponseEntity.ok(gradebookService.removeCategory(gradebookId, categoryName));
    }

    @GetMapping("/{gradebookId}/calculate-grades")
    public ResponseEntity<Map<Long, String>> calculateFinalGrades(@PathVariable Long gradebookId) {
        return ResponseEntity.ok(gradebookService.calculateFinalGrades(gradebookId));
    }

    @PostMapping("/{gradebookId}/post-grades")
    public ResponseEntity<Void> postGrades(@PathVariable Long gradebookId) {
        gradebookService.postGrades(gradebookId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{gradebookId}/grade-distribution")
    public ResponseEntity<Map<String, Integer>> getGradeDistribution(@PathVariable Long gradebookId) {
        return ResponseEntity.ok(gradebookService.getGradeDistribution(gradebookId));
    }
}
