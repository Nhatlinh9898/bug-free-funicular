package com.embc.aiblockchain.service.impl;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.exception.UnauthorizedException;
import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.repository.AIModelRepository;
import com.embc.aiblockchain.service.AIModelService;
import com.embc.aiblockchain.service.BlockchainService;
import com.embc.aiblockchain.service.ModelPurchaseService;
import com.embc.aiblockchain.service.ModelRatingService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class AIModelServiceImpl implements AIModelService {

    private final AIModelRepository aiModelRepository;
    private final BlockchainService blockchainService;
    private final ModelRatingService modelRatingService;
    private final ModelPurchaseService modelPurchaseService;
    private final ModelMapper modelMapper;
    private final Path rootLocation = Paths.get("model-uploads");

    @Autowired
    public AIModelServiceImpl(AIModelRepository aiModelRepository,
                            BlockchainService blockchainService,
                            ModelRatingService modelRatingService,
                            ModelPurchaseService modelPurchaseService,
                            ModelMapper modelMapper) {
        this.aiModelRepository = aiModelRepository;
        this.blockchainService = blockchainService;
        this.modelRatingService = modelRatingService;
        this.modelPurchaseService = modelPurchaseService;
        this.modelMapper = modelMapper;
        
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage");
        }
    }

    @Override
    @Transactional
    public AIModelDTO createModel(AIModelDTO modelDTO, User owner) {
        // Validate model data
        if (aiModelRepository.existsByModelHash(modelDTO.getModelHash())) {
            throw new RuntimeException("Model with this hash already exists");
        }

        // Map DTO to entity
        AIModel model = modelMapper.map(modelDTO, AIModel.class);
        model.setOwner(owner);
        model.setActive(true);
        model.setPublic(modelDTO.isPublic());
        
        // Save to database
        AIModel savedModel = aiModelRepository.save(model);
        
        // Map back to DTO
        return modelMapper.map(savedModel, AIModelDTO.class);
    }

    @Override
    @Transactional
    public AIModelDTO updateModel(Long modelId, AIModelDTO modelDTO, User owner) {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        
        // Check if user is the owner
        if (!model.getOwner().getId().equals(owner.getId())) {
            throw new UnauthorizedException("You are not authorized to update this model");
        }
        
        // Update model fields
        model.setName(modelDTO.getName());
        model.setDescription(modelDTO.getDescription());
        model.setPrice(modelDTO.getPrice());
        model.setPublic(modelDTO.isPublic());
        
        AIModel updatedModel = aiModelRepository.save(model);
        return modelMapper.map(updatedModel, AIModelDTO.class);
    }

    @Override
    @Transactional
    public void deleteModel(Long modelId, User owner) {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        
        // Check if user is the owner
        if (!model.getOwner().getId().equals(owner.getId())) {
            throw new UnauthorizedException("You are not authorized to delete this model");
        }
        
        // Soft delete
        model.setActive(false);
        aiModelRepository.save(model);
    }

    @Override
    public AIModelDTO getModelById(Long id) {
        AIModel model = aiModelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", id));
        return modelMapper.map(model, AIModelDTO.class);
    }

    @Override
    public Page<AIModelDTO> listPublicModels(Pageable pageable) {
        return aiModelRepository.findByIsPublicTrue(pageable)
                .map(model -> modelMapper.map(model, AIModelDTO.class));
    }

    @Override
    public Page<AIModelDTO> listUserModels(User owner, Pageable pageable) {
        return aiModelRepository.findByOwner(owner, pageable)
                .map(model -> modelMapper.map(model, AIModelDTO.class));
    }

    @Override
    public Page<AIModelDTO> searchModels(String query, Pageable pageable) {
        return aiModelRepository.search(query, pageable)
                .map(model -> modelMapper.map(model, AIModelDTO.class));
    }

    @Override
    public String uploadModelFile(MultipartFile file, User owner) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Failed to store empty file");
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;
            
            // Save file
            Files.copy(file.getInputStream(), this.rootLocation.resolve(filename));
            
            // Return the filename which can be used as a reference
            return filename;
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public String deploySmartContract(Long modelId, User owner) throws Exception {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        
        // Check if user is the owner
        if (!model.getOwner().getId().equals(owner.getId())) {
            throw new UnauthorizedException("You are not authorized to deploy this model");
        }
        
        // Deploy smart contract
        String contractAddress = blockchainService.deployModelContract(
                model.getName(),
                model.getModelHash(),
                model.getIpfsHash(),
                model.getPrice().toBigInteger(),
                owner.getWalletAddress()
        );
        
        // Update model with contract address
        model.setContractAddress(contractAddress);
        aiModelRepository.save(model);
        
        return contractAddress;
    }

    @Override
    @Transactional
    public boolean purchaseModel(Long modelId, User buyer) throws Exception {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        
        // Check if model is available for purchase
        if (!model.isActive() || !model.isPublic()) {
            throw new RuntimeException("Model is not available for purchase");
        }
        
        // Check if user has already purchased this model
        if (modelPurchaseService.hasUserPurchasedModel(buyer, model)) {
            throw new RuntimeException("You have already purchased this model");
        }
        
        // Process payment on blockchain
        String transactionHash = blockchainService.purchaseModel(
                model.getContractAddress(),
                buyer.getWalletAddress(),
                model.getPrice().toBigInteger()
        );
        
        // Record purchase
        modelPurchaseService.recordPurchase(model, buyer, transactionHash);
        
        return true;
    }

    @Override
    @Transactional
    public AIModelDTO rateModel(Long modelId, Integer rating, String comment, User user) {
        return modelRatingService.rateModel(modelId, rating, comment, user);
    }

    @Override
    public Page<AIModelDTO> getPurchasedModels(User user, Pageable pageable) {
        return modelPurchaseService.getUserPurchases(user, pageable)
                .map(purchase -> modelMapper.map(purchase.getModel(), AIModelDTO.class));
    }

    @Override
    public AIModelDTO getModelForUser(Long modelId, User user) {
        AIModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model", "id", modelId));
        
        // Check if model is public or user is the owner or has purchased it
        if (!model.isPublic() && 
            !model.getOwner().getId().equals(user.getId()) && 
            !modelPurchaseService.hasUserPurchasedModel(user, model)) {
            throw new UnauthorizedException("You don't have access to this model");
        }
        
        return modelMapper.map(model, AIModelDTO.class);
    }

    @Override
    public Page<AIModelDTO> getModelsByOwner(Long ownerId, Pageable pageable) {
        return aiModelRepository.findByOwnerId(ownerId, pageable)
                .map(model -> modelMapper.map(model, AIModelDTO.class));
    }
}
