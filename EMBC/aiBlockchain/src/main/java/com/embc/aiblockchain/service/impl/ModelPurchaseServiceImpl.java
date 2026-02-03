package com.embc.aiblockchain.service.impl;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.ModelPurchase;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.enums.LicenseType;
import com.embc.aiblockchain.repository.AIModelRepository;
import com.embc.aiblockchain.repository.ModelPurchaseRepository;
import com.embc.aiblockchain.service.ModelPurchaseService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ModelPurchaseServiceImpl implements ModelPurchaseService {

    private final ModelPurchaseRepository modelPurchaseRepository;
    private final AIModelRepository aiModelRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ModelPurchaseServiceImpl(ModelPurchaseRepository modelPurchaseRepository,
                                  AIModelRepository aiModelRepository,
                                  ModelMapper modelMapper) {
        this.modelPurchaseRepository = modelPurchaseRepository;
        this.aiModelRepository = aiModelRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public boolean hasUserPurchasedModel(User user, AIModel model) {
        return modelPurchaseRepository.existsByModelAndBuyer(model, user);
    }

    @Override
    @Transactional
    public void recordPurchase(AIModel model, User buyer, String transactionHash) {
        // Check if purchase already exists
        if (modelPurchaseRepository.existsByModelAndBuyer(model, buyer)) {
            throw new IllegalStateException("User has already purchased this model");
        }

        // Create and save the purchase record
        ModelPurchase purchase = new ModelPurchase();
        purchase.setModel(model);
        purchase.setBuyer(buyer);
        purchase.setPrice(model.getPrice());
        purchase.setTransactionHash(transactionHash);
        purchase.setPurchaseDate(LocalDateTime.now());
        purchase.setLicenseType(LicenseType.STANDARD); // Default license type
        purchase.setActive(true);

        modelPurchaseRepository.save(purchase);
    }

    @Override
    public Page<AIModelDTO> getUserPurchases(User user, Pageable pageable) {
        return modelPurchaseRepository.findByBuyer(user, pageable)
                .map(purchase -> modelMapper.map(purchase.getModel(), AIModelDTO.class));
    }

    @Override
    public boolean canAccessModel(User user, AIModel model) {
        // Check if model is public
        if (model.isPublic()) {
            return true;
        }
        
        // Check if user is the owner
        if (model.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        // Check if user has purchased the model
        return hasUserPurchasedModel(user, model);
    }
}
