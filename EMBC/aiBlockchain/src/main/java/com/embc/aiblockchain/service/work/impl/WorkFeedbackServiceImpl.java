package com.embc.aiblockchain.service.work.impl;

import com.embc.aiblockchain.dto.work.WorkFeedbackDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.work.WorkFeedback;
import com.embc.aiblockchain.model.work.FeedbackAttachment;
import com.embc.aiblockchain.model.work.FeedbackResponse;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.work.WorkFeedbackRepository;
import com.embc.aiblockchain.service.work.WorkFeedbackService;
import com.embc.aiblockchain.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkFeedbackServiceImpl implements WorkFeedbackService {

    private final WorkFeedbackRepository workFeedbackRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public Page<WorkFeedbackDTO> getAllFeedbacks(Pageable pageable, Long userId, String type, String status, boolean onlyMine) {
        Specification<WorkFeedback> spec = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            
            // Filter by feedback type if specified
            if (type != null && !type.isEmpty()) {
                predicates.add(cb.equal(root.get("type"), WorkFeedback.FeedbackType.valueOf(type)));
            }
            
            // Filter by status if specified
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), WorkFeedback.FeedbackStatus.valueOf(status)));
            }
            
            // Filter by user's feedback or feedback where user is a recipient
            if (onlyMine) {
                predicates.add(cb.or(
                    cb.equal(root.get("createdBy").get("id"), userId),
                    cb.isMember(userId, root.join("recipients").get("id"))
                ));
            }
            
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        
        return workFeedbackRepository.findAll(spec, pageable)
            .map(feedback -> {
                WorkFeedbackDTO dto = modelMapper.map(feedback, WorkFeedbackDTO.class);
                dto.setCreatedByMe(feedback.getCreatedBy().getId().equals(userId));
                return dto;
            });
    }

    @Override
    @Transactional(readOnly = true)
    public WorkFeedbackDTO getFeedbackById(Long id, Long userId) {
        WorkFeedback feedback = workFeedbackRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        // Check if user has access to this feedback
        boolean isCreator = feedback.getCreatedBy().getId().equals(userId);
        boolean isRecipient = feedback.getRecipients().stream()
            .anyMatch(user -> user.getId().equals(userId));
            
        if (!isCreator && !isRecipient && feedback.isAnonymous()) {
            throw new AccessDeniedException("You don't have permission to access this feedback");
        }
        
        WorkFeedbackDTO dto = modelMapper.map(feedback, WorkFeedbackDTO.class);
        dto.setCreatedByMe(isCreator);
        
        // Mark responses as created by current user
        if (dto.getResponses() != null) {
            dto.getResponses().forEach(response -> 
                response.setCreatedByMe(response.getUserId().equals(userId))
            );
        }
        
        return dto;
    }

    @Override
    @Transactional
    public WorkFeedbackDTO createFeedback(WorkFeedbackDTO feedbackDTO, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        WorkFeedback feedback = modelMapper.map(feedbackDTO, WorkFeedback.class);
        feedback.setCreatedBy(user);
        feedback.setStatus(WorkFeedback.FeedbackStatus.OPEN);
        
        // Set recipients
        if (feedbackDTO.getRecipientIds() != null && !feedbackDTO.getRecipientIds().isEmpty()) {
            Set<User> recipients = userRepository.findAllById(feedbackDTO.getRecipientIds()).stream()
                .collect(Collectors.toSet());
            feedback.setRecipients(recipients);
        }
        
        WorkFeedback savedFeedback = workFeedbackRepository.save(feedback);
        WorkFeedbackDTO savedDto = modelMapper.map(savedFeedback, WorkFeedbackDTO.class);
        savedDto.setCreatedByMe(true);
        
        return savedDto;
    }

    @Override
    @Transactional
    public WorkFeedbackDTO updateFeedback(Long id, WorkFeedbackDTO feedbackDTO, Long userId) {
        WorkFeedback existingFeedback = workFeedbackRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        // Check if user is the creator of the feedback
        if (!existingFeedback.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can update this feedback");
        }
        
        // Update fields
        existingFeedback.setTitle(feedbackDTO.getTitle());
        existingFeedback.setContent(feedbackDTO.getContent());
        existingFeedback.setType(feedbackDTO.getType());
        existingFeedback.setRating(feedbackDTO.getRating());
        existingFeedback.setAnonymous(feedbackDTO.isAnonymous());
        
        // Update recipients if provided
        if (feedbackDTO.getRecipientIds() != null) {
            Set<User> recipients = userRepository.findAllById(feedbackDTO.getRecipientIds()).stream()
                .collect(Collectors.toSet());
            existingFeedback.setRecipients(recipients);
        }
        
        WorkFeedback updatedFeedback = workFeedbackRepository.save(existingFeedback);
        WorkFeedbackDTO updatedDto = modelMapper.map(updatedFeedback, WorkFeedbackDTO.class);
        updatedDto.setCreatedByMe(true);
        
        return updatedDto;
    }

    @Override
    @Transactional
    public void deleteFeedback(Long id, Long userId) {
        WorkFeedback feedback = workFeedbackRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        // Check if user is the creator of the feedback
        if (!feedback.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can delete this feedback");
        }
        
        // Delete attached files
        feedback.getAttachments().forEach(attachment -> {
            try {
                fileStorageService.deleteFile(attachment.getFilePath());
            } catch (IOException e) {
                // Log the error but continue with deletion
            }
        });
        
        workFeedbackRepository.delete(feedback);
    }

    @Override
    @Transactional
    public WorkFeedbackDTO updateFeedbackStatus(Long id, String status, Long userId) {
        WorkFeedback feedback = workFeedbackRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        // Check if user is the creator or a recipient
        boolean isCreator = feedback.getCreatedBy().getId().equals(userId);
        boolean isRecipient = feedback.getRecipients().stream()
            .anyMatch(user -> user.getId().equals(userId));
            
        if (!isCreator && !isRecipient) {
            throw new AccessDeniedException("You don't have permission to update this feedback's status");
        }
        
        feedback.setStatus(WorkFeedback.FeedbackStatus.valueOf(status));
        feedback = workFeedbackRepository.save(feedback);
        
        WorkFeedbackDTO dto = modelMapper.map(feedback, WorkFeedbackDTO.class);
        dto.setCreatedByMe(isCreator);
        return dto;
    }

    @Override
    @Transactional
    public WorkFeedbackDTO addResponse(Long feedbackId, String content, Long userId) {
        WorkFeedback feedback = workFeedbackRepository.findById(feedbackId)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Check if user is the creator or a recipient
        boolean isCreator = feedback.getCreatedBy().getId().equals(userId);
        boolean isRecipient = feedback.getRecipients().stream()
            .anyMatch(u -> u.getId().equals(userId));
            
        if (!isCreator && !isRecipient) {
            throw new AccessDeniedException("You don't have permission to respond to this feedback");
        }
        
        FeedbackResponse response = new FeedbackResponse();
        response.setContent(content);
        response.setUser(user);
        response.setFeedback(feedback);
        
        feedback.getResponses().add(response);
        feedback = workFeedbackRepository.save(feedback);
        
        WorkFeedbackDTO dto = modelMapper.map(feedback, WorkFeedbackDTO.class);
        dto.setCreatedByMe(isCreator);
        
        // Mark responses as created by current user
        if (dto.getResponses() != null) {
            dto.getResponses().forEach(r -> 
                r.setCreatedByMe(r.getUserId().equals(userId))
            );
        }
        
        return dto;
    }

    @Override
    @Transactional
    public WorkFeedbackDTO addFeedbackAttachment(Long feedbackId, MultipartFile file, Long userId) throws IOException {
        WorkFeedback feedback = workFeedbackRepository.findById(feedbackId)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));
        
        // Check if user is the creator of the feedback
        if (!feedback.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can add attachments to this feedback");
        }
        
        // Save file to storage
        String filePath = fileStorageService.storeFile(file, "feedback/" + feedbackId);
        
        // Create and save attachment record
        FeedbackAttachment attachment = new FeedbackAttachment();
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFilePath(filePath);
        attachment.setFileSize(file.getSize());
        attachment.setFeedback(feedback);
        
        feedback.getAttachments().add(attachment);
        feedback = workFeedbackRepository.save(feedback);
        
        WorkFeedbackDTO dto = modelMapper.map(feedback, WorkFeedbackDTO.class);
        dto.setCreatedByMe(true);
        return dto;
    }

    @Override
    @Transactional
    public void deleteFeedbackAttachment(Long feedbackId, Long attachmentId, Long userId) throws IOException {
        WorkFeedback feedback = workFeedbackRepository.findById(feedbackId)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));
        
        // Check if user is the creator of the feedback
        if (!feedback.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException("Only the creator can delete attachments from this feedback");
        }
        
        // Find the attachment
        FeedbackAttachment attachment = feedback.getAttachments().stream()
            .filter(a -> a.getId().equals(attachmentId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));
        
        // Delete file from storage
        fileStorageService.deleteFile(attachment.getFilePath());
        
        // Remove attachment from feedback
        feedback.getAttachments().remove(attachment);
        workFeedbackRepository.save(feedback);
    }

    @Override
    @Transactional
    public void markResponseHelpful(Long feedbackId, Long responseId, boolean helpful, Long userId) {
        WorkFeedback feedback = workFeedbackRepository.findById(feedbackId)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));
        
        // Find the response
        FeedbackResponse response = feedback.getResponses().stream()
            .filter(r -> r.getId().equals(responseId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Response not found with id: " + responseId));
        
        // Check if user is the creator of the feedback or a recipient
        boolean isCreator = feedback.getCreatedBy().getId().equals(userId);
        boolean isRecipient = feedback.getRecipients().stream()
            .anyMatch(user -> user.getId().equals(userId));
            
        if (!isCreator && !isRecipient) {
            throw new AccessDeniedException("You don't have permission to rate this response");
        }
        
        // Update helpful status
        response.setHelpful(helpful);
        workFeedbackRepository.save(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRating() {
        return workFeedbackRepository.getAverageRating();
    }
}
