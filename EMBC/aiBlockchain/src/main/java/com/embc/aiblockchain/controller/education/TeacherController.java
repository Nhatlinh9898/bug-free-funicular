package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.TeacherDTO;
import com.embc.aiblockchain.service.education.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/education/teachers")
@RequiredArgsConstructor
@Tag(name = "Teacher", description = "APIs for managing teachers")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    @Operation(summary = "Create a new teacher")
    public ResponseEntity<TeacherDTO> create(@Valid @RequestBody TeacherDTO dto) {
        log.info("Creating teacher: {}", dto);
        TeacherDTO created = teacherService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing teacher")
    public ResponseEntity<TeacherDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody TeacherDTO dto) {
        log.info("Updating teacher with id: {}", id);
        TeacherDTO updated = teacherService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get teacher by ID")
    public ResponseEntity<TeacherDTO> getById(@PathVariable Long id) {
        log.debug("Getting teacher by id: {}", id);
        return ResponseEntity.ok(teacherService.getById(id));
    }

    @GetMapping("/code/{teacherCode}")
    @Operation(summary = "Get teacher by teacher code")
    public ResponseEntity<TeacherDTO> getByTeacherCode(@PathVariable String teacherCode) {
        log.debug("Getting teacher by code: {}", teacherCode);
        return ResponseEntity.ok(teacherService.findByTeacherCode(teacherCode));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a teacher")
    public void delete(@PathVariable Long id) {
        log.info("Deleting teacher with id: {}", id);
        teacherService.delete(id);
    }

    @GetMapping
    @Operation(summary = "Get all teachers with pagination and filtering")
    public ResponseEntity<Page<TeacherDTO>> getAll(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        
        if (search != null && !search.trim().isEmpty()) {
            log.debug("Searching teachers with keyword: {}", search);
            return ResponseEntity.ok(teacherService.search(search, pageable));
        }
        
        log.debug("Getting all teachers with pagination");
        return ResponseEntity.ok(teacherService.findAll(pageable));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all teachers without pagination")
    public ResponseEntity<List<TeacherDTO>> getAll() {
        log.debug("Getting all teachers without pagination");
        return ResponseEntity.ok(teacherService.findAll());
    }
}
