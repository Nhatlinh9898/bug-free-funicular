package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicNotificationDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-notifications")
public class AcademicNotificationController {
    @Autowired
    private AcademicNotificationService academicNotificationService;

    @PostMapping
    public ResponseEntity<AcademicNotificationDTO> createAcademicNotification(@RequestBody AcademicNotificationDTO notificationDTO) {
        AcademicNotificationDTO createdNotification = academicNotificationService.createAcademicNotification(notificationDTO);
        return new ResponseEntity<>(createdNotification, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicNotificationDTO> getAcademicNotificationById(@PathVariable Long id) {
        AcademicNotificationDTO notification = academicNotificationService.getAcademicNotificationById(id);
        return ResponseEntity.ok(notification);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicNotificationDTO>> getAcademicNotificationsByStudentId(@PathVariable Long studentId) {
        List<AcademicNotificationDTO> notifications = academicNotificationService.getAcademicNotificationsByStudentId(studentId);
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicNotificationDTO> updateAcademicNotification(
            @PathVariable Long id,
            @RequestBody AcademicNotificationDTO notificationDTO) {
        AcademicNotificationDTO updatedNotification = academicNotificationService.updateAcademicNotification(id, notificationDTO);
        return ResponseEntity.ok(updatedNotification);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicNotification(@PathVariable Long id) {
        academicNotificationService.deleteAcademicNotification(id);
        return ResponseEntity.noContent().build();
    }
}
