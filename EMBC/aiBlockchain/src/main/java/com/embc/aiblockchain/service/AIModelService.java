package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigInteger;
import java.util.List;

public interface AIModelService {
    AIModelDTO createModel(AIModelDTO modelDTO, User owner);
    AIModelDTO updateModel(Long modelId, AIModelDTO modelDTO, User owner);
    void deleteModel(Long modelId, User owner);
    AIModelDTO getModelById(Long id);
    Page<AIModelDTO> listPublicModels(Pageable pageable);
    Page<AIModelDTO> listUserModels(User owner, Pageable pageable);
    Page<AIModelDTO> searchModels(String query, Pageable pageable);
    String uploadModelFile(MultipartFile file, User owner);
    String deploySmartContract(Long modelId, User owner) throws Exception;
    boolean purchaseModel(Long modelId, User buyer) throws Exception;
    AIModelDTO rateModel(Long modelId, Integer rating, String comment, User user);
    Page<AIModelDTO> getPurchasedModels(User user, Pageable pageable);
    AIModelDTO getModelForUser(Long modelId, User user);
    Page<AIModelDTO> getModelsByOwner(Long ownerId, Pageable pageable);
}
