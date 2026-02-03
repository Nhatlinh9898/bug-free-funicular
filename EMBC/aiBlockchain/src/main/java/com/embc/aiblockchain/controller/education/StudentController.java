package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentDTO;
import com.embc.aiblockchain.service.education.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/education/students")
@RequiredArgsConstructor
@Tag(name = "Student", description = "APIs for managing students")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @Operation(summary = "Create a new student")
    public ResponseEntity<StudentDTO> create(@Valid @RequestBody StudentDTO dto) {
        log.info("Creating student: {}", dto);
        StudentDTO created = studentService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing student")
    public ResponseEntity<StudentDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody StudentDTO dto) {
        log.info("Updating student with id: {}", id);
        StudentDTO updated = studentService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID")
    public ResponseEntity<StudentDTO> getById(@PathVariable Long id) {
        log.debug("Getting student by id: {}", id);
        return ResponseEntity.ok(studentService.getById(id));
    }

    @GetMapping("/code/{studentCode}")
    @Operation(summary = "Get student by student code")
    public ResponseEntity<StudentDTO> getByStudentCode(@PathVariable String studentCode) {
        log.debug("Getting student by code: {}", studentCode);
        return ResponseEntity.ok(studentService.findByStudentCode(studentCode));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a student")
    public void delete(@PathVariable Long id) {
        log.info("Deleting student with id: {}", id);
        studentService.delete(id);
    }

    @GetMapping
    @Operation(summary = "Get all students with pagination and filtering")
    public ResponseEntity<Page<StudentDTO>> getAll(
            @Parameter(description = "Search keyword (student code, name, email, or identification number)")
            @RequestParam(required = false) String search,
            @Parameter(hidden = true) @PageableDefault Pageable pageable) {
        log.debug("Getting all students with search: {}", search);
        if (search != null && !search.trim().isEmpty()) {
            return ResponseEntity.ok(studentService.search(search, pageable));
        }
        return ResponseEntity.ok(studentService.findAll(pageable));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all students without pagination")
    public ResponseEntity<List<StudentDTO>> getAll() {
        log.debug("Getting all students without pagination");
        return ResponseEntity.ok(studentService.findAll());
    }

    @GetMapping("/class/{classId}")
    @Operation(summary = "Get students by class ID")
    public ResponseEntity<List<StudentDTO>> getByClassId(@PathVariable Long classId) {
        log.debug("Getting students by class id: {}", classId);
        // Implementation would be added to StudentService
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/major/{majorId}")
    @Operation(summary = "Get students by major ID")
    public ResponseEntity<List<StudentDTO>> getByMajorId(@PathVariable Long majorId) {
        log.debug("Getting students by major id: {}", majorId);
        // Implementation would be added to StudentService
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
