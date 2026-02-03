package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceRatingDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-ratings")
public class AcademicResourceRatingController {
    @Autowired
    private AcademicResourceRatingService academicResourceRatingService;

    @PostMapping
    public ResponseEntity<AcademicResourceRatingDTO> createAcademicResourceRating(@RequestBody AcademicResourceRatingDTO ratingDTO) {
        AcademicResourceRatingDTO createdRating = academicResourceRatingService.createAcademicResourceRating(ratingDTO);
        return new ResponseEntity<>(createdRating, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceRatingDTO> getAcademicResourceRatingById(@PathVariable Long id) {
        AcademicResourceRatingDTO rating = academicResourceRatingService.getAcademicResourceRatingById(id);
        return ResponseEntity.ok(rating);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceRatingDTO>> getAcademicResourceRatingsByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceRatingDTO> ratings = academicResourceRatingService.getAcademicResourceRatingsByResourceId(resourceId);
        return ResponseEntity.ok(ratings);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceRatingDTO> updateAcademicResourceRating(
            @PathVariable Long id,
            @RequestBody AcademicResourceRatingDTO ratingDTO) {
        AcademicResourceRatingDTO updatedRating = academicResourceRatingService.updateAcademicResourceRating(id, ratingDTO);
        return ResponseEntity.ok(updatedRating);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceRating(@PathVariable Long id) {
        academicResourceRatingService.deleteAcademicResourceRating(id);
        return ResponseEntity.noContent().build();
    }
}
