package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.EducationLevelDTO;
import com.embc.aiblockchain.service.education.EducationLevelService;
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
@RequestMapping("/api/education/levels")
@RequiredArgsConstructor
@Tag(name = "Education Level", description = "APIs for managing education levels")
public class EducationLevelController {

    private final EducationLevelService educationLevelService;

    @PostMapping
    @Operation(summary = "Create a new education level")
    public ResponseEntity<EducationLevelDTO> create(@Valid @RequestBody EducationLevelDTO dto) {
        log.info("Creating education level: {}", dto);
        EducationLevelDTO created = educationLevelService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing education level")
    public ResponseEntity<EducationLevelDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody EducationLevelDTO dto) {
        log.info("Updating education level with id: {}", id);
        EducationLevelDTO updated = educationLevelService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get education level by ID")
    public ResponseEntity<EducationLevelDTO> getById(@PathVariable Long id) {
        log.debug("Getting education level by id: {}", id);
        return ResponseEntity.ok(educationLevelService.getById(id));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get education level by code")
    public ResponseEntity<EducationLevelDTO> getByCode(@PathVariable String code) {
        log.debug("Getting education level by code: {}", code);
        return ResponseEntity.ok(educationLevelService.findByCode(code));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an education level")
    public void delete(@PathVariable Long id) {
        log.info("Deleting education level with id: {}", id);
        educationLevelService.delete(id);
    }

    @GetMapping
    @Operation(summary = "Get all education levels with pagination")
    public ResponseEntity<Page<EducationLevelDTO>> getAll(Pageable pageable) {
        log.debug("Getting all education levels with pagination");
        return ResponseEntity.ok(educationLevelService.findAll(pageable));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all education levels without pagination")
    public ResponseEntity<List<EducationLevelDTO>> getAll() {
        log.debug("Getting all education levels without pagination");
        return ResponseEntity.ok(educationLevelService.findAll());
    }
}
