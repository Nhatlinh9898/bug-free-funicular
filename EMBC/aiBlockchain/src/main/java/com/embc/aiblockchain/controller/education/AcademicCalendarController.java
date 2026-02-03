package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicCalendarDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-calendars")
public class AcademicCalendarController {
    @Autowired
    private AcademicCalendarService academicCalendarService;

    @PostMapping
    public ResponseEntity<AcademicCalendarDTO> createAcademicCalendar(@RequestBody AcademicCalendarDTO calendarDTO) {
        AcademicCalendarDTO createdCalendar = academicCalendarService.createAcademicCalendar(calendarDTO);
        return new ResponseEntity<>(createdCalendar, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicCalendarDTO> getAcademicCalendarById(@PathVariable Long id) {
        AcademicCalendarDTO calendar = academicCalendarService.getAcademicCalendarById(id);
        return ResponseEntity.ok(calendar);
    }

    @GetMapping("/year/{academicYear}")
    public ResponseEntity<List<AcademicCalendarDTO>> getAcademicCalendarsByYear(@PathVariable String academicYear) {
        List<AcademicCalendarDTO> calendars = academicCalendarService.getAcademicCalendarsByYear(academicYear);
        return ResponseEntity.ok(calendars);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicCalendarDTO> updateAcademicCalendar(
            @PathVariable Long id,
            @RequestBody AcademicCalendarDTO calendarDTO) {
        AcademicCalendarDTO updatedCalendar = academicCalendarService.updateAcademicCalendar(id, calendarDTO);
        return ResponseEntity.ok(updatedCalendar);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicCalendar(@PathVariable Long id) {
        academicCalendarService.deleteAcademicCalendar(id);
        return ResponseEntity.noContent().build();
    }
}
