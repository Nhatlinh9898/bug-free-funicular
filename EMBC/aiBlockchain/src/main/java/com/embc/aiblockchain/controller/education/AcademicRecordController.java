package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicRecordDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-records")
public class AcademicRecordController {
    @Autowired
    private AcademicRecordService academicRecordService;

    @PostMapping
    public ResponseEntity<AcademicRecordDTO> createAcademicRecord(@RequestBody AcademicRecordDTO recordDTO) {
        AcademicRecordDTO createdRecord = academicRecordService.createAcademicRecord(recordDTO);
        return new ResponseEntity<>(createdRecord, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicRecordDTO> getAcademicRecordById(@PathVariable Long id) {
        AcademicRecordDTO record = academicRecordService.getAcademicRecordById(id);
        return ResponseEntity.ok(record);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicRecordDTO>> getAcademicRecordsByStudentId(@PathVariable Long studentId) {
        List<AcademicRecordDTO> records = academicRecordService.getAcademicRecordsByStudentId(studentId);
        return ResponseEntity.ok(records);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicRecordDTO> updateAcademicRecord(
            @PathVariable Long id,
            @RequestBody AcademicRecordDTO recordDTO) {
        AcademicRecordDTO updatedRecord = academicRecordService.updateAcademicRecord(id, recordDTO);
        return ResponseEntity.ok(updatedRecord);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicRecord(@PathVariable Long id) {
        academicRecordService.deleteAcademicRecord(id);
        return ResponseEntity.noContent().build();
    }
}
