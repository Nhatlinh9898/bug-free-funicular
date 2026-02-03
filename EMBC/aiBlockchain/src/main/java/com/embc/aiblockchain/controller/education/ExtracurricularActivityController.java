package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.ExtracurricularActivityDTO;
import com.embc.aiblockchain.dto.education.ExtracurricularActivityRegistrationDTO;
import com.embc.aiblockchain.service.education.ExtracurricularActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/education/activities")
@RequiredArgsConstructor
public class ExtracurricularActivityController {

    private final ExtracurricularActivityService activityService;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<ExtracurricularActivityDTO> createActivity(
            @RequestPart("activity") ExtracurricularActivityDTO activityDTO,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        return ResponseEntity.ok(activityService.createActivity(activityDTO, imageFile));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExtracurricularActivityDTO> getActivityById(@PathVariable Long id) {
        return ResponseEntity.ok(activityService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getAllActivities(Pageable pageable) {
        return ResponseEntity.ok(activityService.findAll(pageable));
    }

    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<ExtracurricularActivityDTO> updateActivity(
            @PathVariable Long id,
            @RequestPart("activity") ExtracurricularActivityDTO activityDTO,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        return ResponseEntity.ok(activityService.updateActivity(id, activityDTO, imageFile));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getActivitiesByStatus(
            @PathVariable String status,
            Pageable pageable) {
        return ResponseEntity.ok(activityService.findByStatus(status, pageable));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getActivitiesByCategory(
            @PathVariable String category,
            Pageable pageable) {
        return ResponseEntity.ok(activityService.findByCategory(category, pageable));
    }

    @GetMapping("/date-range")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getActivitiesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        return ResponseEntity.ok(activityService.findByDateRange(startDate, endDate, pageable));
    }

    @GetMapping("/supervisor/{supervisorId}")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getActivitiesBySupervisor(
            @PathVariable Long supervisorId,
            Pageable pageable) {
        return ResponseEntity.ok(activityService.findBySupervisor(supervisorId, pageable));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getUpcomingActivities(Pageable pageable) {
        return ResponseEntity.ok(activityService.findUpcomingActivities(pageable));
    }

    @GetMapping("/ongoing")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getOngoingActivities(Pageable pageable) {
        return ResponseEntity.ok(activityService.findOngoingActivities(pageable));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Page<ExtracurricularActivityDTO>> getActivitiesByStudentParticipation(
            @PathVariable Long studentId,
            Pageable pageable) {
        return ResponseEntity.ok(activityService.findActivitiesByStudentParticipation(studentId, pageable));
    }

    @PostMapping("/{activityId}/register/{studentId}")
    public ResponseEntity<ExtracurricularActivityRegistrationDTO> registerStudent(
            @PathVariable Long activityId,
            @PathVariable Long studentId,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(activityService.registerStudent(activityId, studentId, notes));
    }

    @DeleteMapping("/{activityId}/unregister/{studentId}")
    public ResponseEntity<Void> unregisterStudent(
            @PathVariable Long activityId,
            @PathVariable Long studentId) {
        activityService.unregisterStudent(activityId, studentId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/registrations/{registrationId}/status")
    public ResponseEntity<Void> updateRegistrationStatus(
            @PathVariable Long registrationId,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        activityService.updateRegistrationStatus(registrationId, status, notes);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{activityId}/registrations")
    public ResponseEntity<List<ExtracurricularActivityRegistrationDTO>> getActivityRegistrations(
            @PathVariable Long activityId) {
        return ResponseEntity.ok(activityService.getActivityRegistrations(activityId));
    }

    @GetMapping("/student/{studentId}/registrations")
    public ResponseEntity<List<ExtracurricularActivityRegistrationDTO>> getStudentRegistrations(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(activityService.getStudentRegistrations(studentId));
    }

    @PostMapping("/registrations/{registrationId}/attendance")
    public ResponseEntity<Void> recordAttendance(
            @PathVariable Long registrationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam boolean attended,
            @RequestParam(required = false) String notes) {
        activityService.addAttendance(registrationId, date, attended, notes);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/registrations/{registrationId}/attendance")
    public ResponseEntity<Map<LocalDate, Boolean>> getAttendance(
            @PathVariable Long registrationId) {
        return ResponseEntity.ok(activityService.getAttendance(registrationId));
    }

    @GetMapping("/registrations/{registrationId}/attendance-rate")
    public ResponseEntity<Double> getAttendanceRate(@PathVariable Long registrationId) {
        return ResponseEntity.ok(activityService.calculateAttendanceRate(registrationId));
    }

    @GetMapping("/{activityId}/statistics")
    public ResponseEntity<Map<String, Object>> getActivityStatistics(@PathVariable Long activityId) {
        return ResponseEntity.ok(activityService.getActivityStatistics(activityId));
    }

    @GetMapping("/{activityId}/export-participants")
    public ResponseEntity<byte[]> exportActivityParticipants(@PathVariable Long activityId) {
        byte[] fileContent = activityService.exportActivityParticipants(activityId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=activity_" + activityId + "_participants.xlsx")
                .body(fileContent);
    }

    @PostMapping("/send-reminders")
    public ResponseEntity<Void> sendActivityReminders() {
        activityService.sendActivityReminders();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/update-statuses")
    public ResponseEntity<Void> updateActivityStatuses() {
        activityService.updateActivityStatuses();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{activityId}/notify-participants")
    public ResponseEntity<Void> notifyActivityParticipants(
            @PathVariable Long activityId,
            @RequestParam String subject,
            @RequestParam String message) {
        activityService.notifyActivityParticipants(activityId, subject, message);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllActivityCategories() {
        return ResponseEntity.ok(activityService.getAllActivityCategories());
    }

    @GetMapping("/supervisors")
    public ResponseEntity<List<Map<String, Object>>> getAllActivitySupervisors() {
        return ResponseEntity.ok(activityService.getAllActivitySupervisors());
    }

    @GetMapping("/calendar")
    public ResponseEntity<Map<LocalDate, List<ExtracurricularActivityDTO>>> getActivitiesCalendar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(activityService.getActivitiesCalendar(startDate, endDate));
    }
}
