package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.model.User;

public interface ModelRatingService {
    AIModelDTO rateModel(Long modelId, Integer rating, String comment, User user);
    double getAverageRating(Long modelId);
    int getRatingCount(Long modelId);
}
