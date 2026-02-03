package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.CourseDTO;
import com.embc.aiblockchain.service.education.CourseService;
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
@RequestMapping("/api/education/courses")
@RequiredArgsConstructor
@Tag(name = "Course", description = "APIs for managing courses")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @Operation(summary = "Create a new course")
    public ResponseEntity<CourseDTO> create(@Valid @RequestBody CourseDTO dto) {
        log.info("Creating course: {}", dto);
        CourseDTO created = courseService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing course")
    public ResponseEntity<CourseDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody CourseDTO dto) {
        log.info("Updating course with id: {}", id);
        CourseDTO updated = courseService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID")
    public ResponseEntity<CourseDTO> getById(@PathVariable Long id) {
        log.debug("Getting course by id: {}", id);
        return ResponseEntity.ok(courseService.getById(id));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get course by code")
    public ResponseEntity<CourseDTO> getByCode(@PathVariable String code) {
        log.debug("Getting course by code: {}", code);
        return ResponseEntity.ok(courseService.findByCode(code));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a course")
    public void delete(@PathVariable Long id) {
        log.info("Deleting course with id: {}", id);
        courseService.delete(id);
    }

    @GetMapping
    @Operation(summary = "Get all courses with pagination and filtering")
    public ResponseEntity<Page<CourseDTO>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long programId,
            @RequestParam(required = false) Long majorId,
            Pageable pageable) {
        
        if (programId != null) {
            log.debug("Getting courses by program id: {}", programId);
            return ResponseEntity.ok(courseService.findByProgramId(programId, pageable));
        }
        
        if (majorId != null) {
            log.debug("Getting courses by major id: {}", majorId);
            return ResponseEntity.ok(courseService.findByMajorId(majorId, pageable));
        }
        
        if (search != null && !search.trim().isEmpty()) {
            log.debug("Searching courses with keyword: {}", search);
            return ResponseEntity.ok(courseService.search(search, pageable));
        }
        
        log.debug("Getting all courses with pagination");
        return ResponseEntity.ok(courseService.findAll(pageable));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all courses without pagination")
    public ResponseEntity<List<CourseDTO>> getAll() {
        log.debug("Getting all courses without pagination");
        return ResponseEntity.ok(courseService.findAll());
    }
}
