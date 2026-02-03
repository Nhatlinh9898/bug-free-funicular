package com.embc.aiblockchain.service.work;

import com.embc.aiblockchain.dto.work.WorkFeedbackDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.work.WorkFeedback;
import com.embc.aiblockchain.model.work.WorkFeedbackStatus;
import com.embc.aiblockchain.model.work.WorkFeedbackType;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.work.WorkFeedbackRepository;
import com.embc.aiblockchain.service.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkFeedbackServiceTest {

    @Mock
    private WorkFeedbackRepository workFeedbackRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private WorkFeedbackServiceImpl workFeedbackService;

    private User testUser;
    private User recipientUser;
    private WorkFeedback testFeedback;
    private WorkFeedbackDTO testFeedbackDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");

        recipientUser = new User();
        recipientUser.setId(2L);
        recipientUser.setUsername("recipient");
        recipientUser.setEmail("recipient@example.com");
        recipientUser.setFullName("Recipient User");

        testFeedback = new WorkFeedback();
        testFeedback.setId(1L);
        testFeedback.setTitle("Test Feedback");
        testFeedback.setContent("Test Content");
        testFeedback.setType(WorkFeedbackType.SUGGESTION);
        testFeedback.setStatus(WorkFeedbackStatus.OPEN);
        testFeedback.setRating(4);
        testFeedback.setCreatedBy(testUser);
        testFeedback.setRecipients(Set.of(recipientUser));
        testFeedback.setAnonymous(false);
        testFeedback.setCreatedAt(LocalDateTime.now());

        testFeedbackDTO = new WorkFeedbackDTO();
        testFeedbackDTO.setId(1L);
        testFeedbackDTO.setTitle("Test Feedback");
        testFeedbackDTO.setContent("Test Content");
        testFeedbackDTO.setType(WorkFeedbackType.SUGGESTION.name());
        testFeedbackDTO.setStatus(WorkFeedbackStatus.OPEN.name());
        testFeedbackDTO.setRating(4);
        testFeedbackDTO.setCreatedBy(testUser.getId());
        testFeedbackDTO.setAnonymous(false);
        testFeedbackDTO.setRecipientIds(Set.of(recipientUser.getId()));
    }

    @Test
    void createFeedback_ShouldReturnCreatedFeedback() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userRepository.findAllById(any())).thenReturn(Collections.singletonList(recipientUser));
        when(modelMapper.map(any(WorkFeedbackDTO.class), eq(WorkFeedback.class))).thenReturn(testFeedback);
        when(workFeedbackRepository.save(any(WorkFeedback.class))).thenReturn(testFeedback);
        when(modelMapper.map(any(WorkFeedback.class), eq(WorkFeedbackDTO.class))).thenReturn(testFeedbackDTO);

        // Act
        WorkFeedbackDTO result = workFeedbackService.createFeedback(testFeedbackDTO, testUser.getId());

        // Assert
        assertNotNull(result);
        assertEquals(testFeedbackDTO.getTitle(), result.getTitle());
        verify(workFeedbackRepository, times(1)).save(any(WorkFeedback.class));
    }

    @Test
    void getFeedbackById_WhenFeedbackExists_ShouldReturnFeedback() {
        // Arrange
        when(workFeedbackRepository.findById(anyLong())).thenReturn(Optional.of(testFeedback));
        when(modelMapper.map(any(WorkFeedback.class), eq(WorkFeedbackDTO.class))).thenReturn(testFeedbackDTO);

        // Act
        WorkFeedbackDTO result = workFeedbackService.getFeedbackById(1L, testUser.getId());

        // Assert
        assertNotNull(result);
        assertEquals(testFeedbackDTO.getTitle(), result.getTitle());
    }

    @Test
    void getFeedbackById_WhenFeedbackNotFound_ShouldThrowException() {
        // Arrange
        when(workFeedbackRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            workFeedbackService.getFeedbackById(999L, testUser.getId());
        });
    }

    @Test
    void updateFeedback_WhenFeedbackExists_ShouldReturnUpdatedFeedback() {
        // Arrange
        WorkFeedbackDTO updatedDTO = new WorkFeedbackDTO();
        updatedDTO.setTitle("Updated Feedback");
        updatedDTO.setContent("Updated Content");
        updatedDTO.setStatus(WorkFeedbackStatus.IN_PROGRESS.name());
        updatedDTO.setRating(5);

        when(workFeedbackRepository.findById(anyLong())).thenReturn(Optional.of(testFeedback));
        when(userRepository.findAllById(any())).thenReturn(Collections.singletonList(recipientUser));
        when(workFeedbackRepository.save(any(WorkFeedback.class))).thenReturn(testFeedback);
        when(modelMapper.map(any(WorkFeedback.class), eq(WorkFeedbackDTO.class))).thenReturn(updatedDTO);

        // Act
        WorkFeedbackDTO result = workFeedbackService.updateFeedback(1L, updatedDTO, testUser.getId());

        // Assert
        assertNotNull(result);
        assertEquals(updatedDTO.getTitle(), result.getTitle());
        assertEquals(WorkFeedbackStatus.IN_PROGRESS.name(), result.getStatus());
        verify(workFeedbackRepository, times(1)).save(any(WorkFeedback.class));
    }

    @Test
    void deleteFeedback_WhenFeedbackExists_ShouldDeleteFeedback() {
        // Arrange
        when(workFeedbackRepository.findById(anyLong())).thenReturn(Optional.of(testFeedback));
        doNothing().when(workFeedbackRepository).delete(any(WorkFeedback.class));

        // Act
        workFeedbackService.deleteFeedback(1L, testUser.getId());

        // Assert
        verify(workFeedbackRepository, times(1)).delete(any(WorkFeedback.class));
    }

    @Test
    void getAllFeedbacks_ShouldReturnPageOfFeedbacks() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<WorkFeedback> feedbackPage = new PageImpl<>(Collections.singletonList(testFeedback), pageable, 1);
        
        when(workFeedbackRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(feedbackPage);
        when(modelMapper.map(any(WorkFeedback.class), eq(WorkFeedbackDTO.class))).thenReturn(testFeedbackDTO);

        // Act
        Page<WorkFeedbackDTO> result = workFeedbackService.getAllFeedbacks(
            pageable, 
            testUser.getId(), 
            "SUGGESTION", 
            "OPEN", 
            false
        );

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(workFeedbackRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void addResponse_ShouldAddResponseToFeedback() {
        // Arrange
        String responseContent = "This is a test response";
        
        when(workFeedbackRepository.findById(anyLong())).thenReturn(Optional.of(testFeedback));
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(workFeedbackRepository.save(any(WorkFeedback.class))).thenReturn(testFeedback);
        when(modelMapper.map(any(WorkFeedback.class), eq(WorkFeedbackDTO.class))).thenReturn(testFeedbackDTO);

        // Act
        WorkFeedbackDTO result = workFeedbackService.addResponse(1L, responseContent, testUser.getId());

        // Assert
        assertNotNull(result);
        verify(workFeedbackRepository, times(1)).save(any(WorkFeedback.class));
    }

    @Test
    void markResponseHelpful_ShouldUpdateResponseHelpfulStatus() {
        // Arrange
        Long responseId = 1L;
        boolean helpful = true;
        
        when(workFeedbackRepository.findById(anyLong())).thenReturn(Optional.of(testFeedback));
        when(workFeedbackRepository.save(any(WorkFeedback.class))).thenReturn(testFeedback);

        // Act
        workFeedbackService.markResponseHelpful(1L, responseId, helpful, testUser.getId());

        // Assert
        verify(workFeedbackRepository, times(1)).save(any(WorkFeedback.class));
    }

    @Test
    void getAverageRating_ShouldReturnAverageRating() {
        // Arrange
        when(workFeedbackRepository.calculateAverageRating()).thenReturn(4.5);

        // Act
        double result = workFeedbackService.getAverageRating();

        // Assert
        assertEquals(4.5, result);
        verify(workFeedbackRepository, times(1)).calculateAverageRating();
    }
}
