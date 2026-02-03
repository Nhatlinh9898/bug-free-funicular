package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ModelPurchaseService {
    boolean hasUserPurchasedModel(User user, AIModel model);
    void recordPurchase(AIModel model, User buyer, String transactionHash);
    Page<AIModelDTO> getUserPurchases(User user, Pageable pageable);
    boolean canAccessModel(User user, AIModel model);
}
