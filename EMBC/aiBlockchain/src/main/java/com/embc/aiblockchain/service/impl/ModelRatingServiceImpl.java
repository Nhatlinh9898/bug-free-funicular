package com.embc.aiblockchain.service.impl;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.exception.ResourceAlreadyExistsException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.ModelRating;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.repository.AIModelRepository;
import com.embc.aiblockchain.repository.ModelRatingRepository;
import com.embc.aiblockchain.service.ModelRatingService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ModelRatingServiceImpl implements ModelRatingService {

    private final ModelRatingRepository modelRatingRepository;
    private final AIModelRepository aiModelRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ModelRatingServiceImpl(ModelRatingRepository modelRatingRepository,
                                 AIModelRepository aiModelRepository,
                                 ModelMapper modelMapper) {
        this.modelRatingRepository = modelRatingRepository;
        this.aiModelRepository = aiModelRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public AIModelDTO rateModel(Long modelId, Integer rating, String comment, User user) {
        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        // Find the model
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));

        // Check if user has already rated this model
        Optional<ModelRating> existingRating = modelRatingRepository.findByModelAndUser(model, user);
        if (existingRating.isPresent()) {
            throw new ResourceAlreadyExistsException("You have already rated this model");
        }

        // Create and save the rating
        ModelRating modelRating = new ModelRating();
        modelRating.setModel(model);
        modelRating.setUser(user);
        modelRating.setRating(rating);
        modelRating.setComment(comment);

        modelRatingRepository.save(modelRating);

        // Update model's average rating
        updateModelAverageRating(model);

        return modelMapper.map(model, AIModelDTO.class);
    }

    @Override
    public double getAverageRating(Long modelId) {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        return modelRatingRepository.getAverageRatingByModel(model)
                .orElse(0.0);
    }

    @Override
    public int getRatingCount(Long modelId) {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        return modelRatingRepository.getRatingCountByModel(model)
                .orElse(0);
    }

    private void updateModelAverageRating(AIModel model) {
        Double averageRating = modelRatingRepository.getAverageRatingByModel(model)
                .orElse(0.0);
        Long ratingCount = modelRatingRepository.getRatingCountByModel(model)
                .orElse(0L);

        model.setAverageRating(averageRating);
        model.setRatingCount(ratingCount);
        aiModelRepository.save(model);
    }
}
