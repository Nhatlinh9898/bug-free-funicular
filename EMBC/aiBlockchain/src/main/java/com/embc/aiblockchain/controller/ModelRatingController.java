package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ApiResponse;
import com.embc.aiblockchain.dto.ModelRatingDTO;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.service.ModelRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * REST controller for managing model ratings.
 */
@RestController
@RequestMapping("/api/ratings")
public class ModelRatingController {

    private final ModelRatingService modelRatingService;

    @Autowired
    public ModelRatingController(ModelRatingService modelRatingService) {
        this.modelRatingService = modelRatingService;
    }

    /**
     * POST /api/ratings : Create a new rating for a model
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createRating(
            @Valid @RequestBody ModelRatingDTO ratingDTO,
            @CurrentUser User currentUser) {
        
        ModelRatingDTO createdRating = modelRatingService.createRating(ratingDTO, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Rating created successfully", createdRating));
    }

    /**
     * PUT /api/ratings/{id} : Update an existing rating
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updateRating(
            @PathVariable Long id,
            @Valid @RequestBody ModelRatingDTO ratingDTO,
            @CurrentUser User currentUser) {
        
        ModelRatingDTO updatedRating = modelRatingService.updateRating(id, ratingDTO, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Rating updated successfully", updatedRating));
    }

    /**
     * DELETE /api/ratings/{id} : Delete a rating
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteRating(
            @PathVariable Long id,
            @CurrentUser User currentUser) {
        
        modelRatingService.deleteRating(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Rating deleted successfully"));
    }

    /**
     * GET /api/ratings/model/{modelId} : Get all ratings for a model
     */
    @GetMapping("/model/{modelId}")
    public ResponseEntity<?> getRatingsByModel(
            @PathVariable Long modelId,
            Pageable pageable) {
        
        Page<ModelRatingDTO> ratings = modelRatingService.getRatingsByModel(modelId, pageable);
        return ResponseEntity.ok(ApiResponse.success(ratings));
    }

    /**
     * GET /api/ratings/user/{userId} : Get all ratings by a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getRatingsByUser(
            @PathVariable Long userId,
            Pageable pageable) {
        
        Page<ModelRatingDTO> ratings = modelRatingService.getRatingsByUser(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(ratings));
    }

    /**
     * GET /api/ratings/average/model/{modelId} : Get average rating for a model
     */
    @GetMapping("/average/model/{modelId}")
    public ResponseEntity<?> getAverageRatingByModel(@PathVariable Long modelId) {
        Double averageRating = modelRatingService.getAverageRatingByModel(modelId);
        return ResponseEntity.ok(ApiResponse.success("Average rating retrieved successfully", averageRating));
    }
}
