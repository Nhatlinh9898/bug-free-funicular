package com.embc.aiblockchain.controller.work;

import com.embc.aiblockchain.dto.work.WorkFeedbackDTO;
import com.embc.aiblockchain.model.work.WorkFeedbackStatus;
import com.embc.aiblockchain.model.work.WorkFeedbackType;
import com.embc.aiblockchain.service.work.WorkFeedbackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkFeedbackController.class)
@WithMockUser(username = "testuser", roles = {"USER"})
public class WorkFeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WorkFeedbackService workFeedbackService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getAllFeedbacks_ShouldReturnPageOfFeedbacks() throws Exception {
        // Arrange
        WorkFeedbackDTO feedbackDTO = new WorkFeedbackDTO();
        feedbackDTO.setId(1L);
        feedbackDTO.setTitle("Test Feedback");
        feedbackDTO.setType(WorkFeedbackType.SUGGESTION.name());
        feedbackDTO.setStatus(WorkFeedbackStatus.OPEN.name());
        
        Page<WorkFeedbackDTO> page = new PageImpl<>(Collections.singletonList(feedbackDTO));
        when(workFeedbackService.getAllFeedbacks(any(Pageable.class), anyLong(), any(), any(), anyBoolean()))
            .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/work/feedback")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Test Feedback"));
    }

    @Test
    void getFeedbackById_WhenFeedbackExists_ShouldReturnFeedback() throws Exception {
        // Arrange
        WorkFeedbackDTO feedbackDTO = new WorkFeedbackDTO();
        feedbackDTO.setId(1L);
        feedbackDTO.setTitle("Test Feedback");
        
        when(workFeedbackService.getFeedbackById(1L, 1L)).thenReturn(feedbackDTO);

        // Act & Assert
        mockMvc.perform(get("/api/work/feedback/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Feedback"));
    }

    @Test
    void createFeedback_ShouldReturnCreatedFeedback() throws Exception {
        // Arrange
        WorkFeedbackDTO requestDTO = new WorkFeedbackDTO();
        requestDTO.setTitle("New Feedback");
        requestDTO.setContent("Content");
        requestDTO.setType(WorkFeedbackType.SUGGESTION.name());
        requestDTO.setRecipientIds(Set.of(2L));
        
        WorkFeedbackDTO responseDTO = new WorkFeedbackDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("New Feedback");
        responseDTO.setContent("Content");
        responseDTO.setType(WorkFeedbackType.SUGGESTION.name());
        
        when(workFeedbackService.createFeedback(any(WorkFeedbackDTO.class), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/work/feedback")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Feedback"));
    }

    @Test
    void updateFeedback_WhenFeedbackExists_ShouldReturnUpdatedFeedback() throws Exception {
        // Arrange
        WorkFeedbackDTO requestDTO = new WorkFeedbackDTO();
        requestDTO.setTitle("Updated Feedback");
        requestDTO.setContent("Updated Content");
        requestDTO.setStatus(WorkFeedbackStatus.IN_PROGRESS.name());
        requestDTO.setRating(5);
        
        WorkFeedbackDTO responseDTO = new WorkFeedbackDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Updated Feedback");
        responseDTO.setContent("Updated Content");
        responseDTO.setStatus(WorkFeedbackStatus.IN_PROGRESS.name());
        responseDTO.setRating(5);
        
        when(workFeedbackService.updateFeedback(eq(1L), any(WorkFeedbackDTO.class), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/work/feedback/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Feedback"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.rating").value(5));
    }

    @Test
    void deleteFeedback_WhenFeedbackExists_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(workFeedbackService).deleteFeedback(1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/work/feedback/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void addResponse_ShouldReturnUpdatedFeedback() throws Exception {
        // Arrange
        WorkFeedbackDTO responseDTO = new WorkFeedbackDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Test Feedback");
        
        when(workFeedbackService.addResponse(eq(1L), eq("Test response"), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/work/feedback/1/responses")
                .with(csrf())
                .param("content", "Test response"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Feedback"));
    }

    @Test
    void markResponseHelpful_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(workFeedbackService).markResponseHelpful(1L, 1L, true, 1L);

        // Act & Assert
        mockMvc.perform(put("/api/work/feedback/1/responses/1/helpful")
                .with(csrf())
                .param("helpful", "true"))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateStatus_ShouldReturnUpdatedFeedback() throws Exception {
        // Arrange
        WorkFeedbackDTO responseDTO = new WorkFeedbackDTO();
        responseDTO.setId(1L);
        responseDTO.setStatus(WorkFeedbackStatus.RESOLVED.name());
        
        when(workFeedbackService.updateFeedbackStatus(eq(1L), eq(WorkFeedbackStatus.RESOLVED.name()), eq(1L)))
            .thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/work/feedback/1/status/RESOLVED")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    void addAttachment_ShouldReturnUpdatedFeedback() throws Exception {
        // Arrange
        WorkFeedbackDTO responseDTO = new WorkFeedbackDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Feedback with Attachment");
        
        when(workFeedbackService.addFeedbackAttachment(eq(1L), any(), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(multipart("/api/work/feedback/1/attachments")
                .file("file", "test.txt".getBytes())
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Feedback with Attachment"));
    }

    @Test
    void deleteAttachment_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(workFeedbackService).deleteFeedbackAttachment(1L, 1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/work/feedback/1/attachments/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAverageRating_ShouldReturnAverageRating() throws Exception {
        // Arrange
        when(workFeedbackService.getAverageRating()).thenReturn(4.5);

        // Act & Assert
        mockMvc.perform(get("/api/work/feedback/average-rating"))
                .andExpect(status().isOk())
                .andExpect(content().string("4.5"));
    }
}
