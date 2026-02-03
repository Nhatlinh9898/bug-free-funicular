package com.embc.aiblockchain.controller.work;

import com.embc.aiblockchain.dto.work.WorkReportDTO;
import com.embc.aiblockchain.model.work.WorkReportStatus;
import com.embc.aiblockchain.model.work.WorkReportType;
import com.embc.aiblockchain.service.work.WorkReportService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkReportController.class)
@WithMockUser(username = "testuser", roles = {"USER"})
public class WorkReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WorkReportService workReportService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getAllReports_ShouldReturnPageOfReports() throws Exception {
        // Arrange
        WorkReportDTO reportDTO = new WorkReportDTO();
        reportDTO.setId(1L);
        reportDTO.setTitle("Test Report");
        reportDTO.setType(WorkReportType.DAILY.name());
        reportDTO.setStatus(WorkReportStatus.DRAFT.name());
        
        Page<WorkReportDTO> page = new PageImpl<>(Collections.singletonList(reportDTO));
        when(workReportService.getAllReports(any(Pageable.class), anyLong(), any(), any(), anyBoolean()))
            .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/work/reports")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Test Report"));
    }

    @Test
    void getReportById_WhenReportExists_ShouldReturnReport() throws Exception {
        // Arrange
        WorkReportDTO reportDTO = new WorkReportDTO();
        reportDTO.setId(1L);
        reportDTO.setTitle("Test Report");
        
        when(workReportService.getReportById(1L, 1L)).thenReturn(reportDTO);

        // Act & Assert
        mockMvc.perform(get("/api/work/reports/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Report"));
    }

    @Test
    void createReport_ShouldReturnCreatedReport() throws Exception {
        // Arrange
        WorkReportDTO requestDTO = new WorkReportDTO();
        requestDTO.setTitle("New Report");
        requestDTO.setContent("Content");
        requestDTO.setType(WorkReportType.DAILY.name());
        
        WorkReportDTO responseDTO = new WorkReportDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("New Report");
        responseDTO.setContent("Content");
        responseDTO.setType(WorkReportType.DAILY.name());
        
        when(workReportService.createReport(any(WorkReportDTO.class), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/work/reports")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Report"));
    }

    @Test
    void updateReport_WhenReportExists_ShouldReturnUpdatedReport() throws Exception {
        // Arrange
        WorkReportDTO requestDTO = new WorkReportDTO();
        requestDTO.setTitle("Updated Report");
        requestDTO.setContent("Updated Content");
        requestDTO.setStatus(WorkReportStatus.SUBMITTED.name());
        
        WorkReportDTO responseDTO = new WorkReportDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Updated Report");
        responseDTO.setContent("Updated Content");
        responseDTO.setStatus(WorkReportStatus.SUBMITTED.name());
        
        when(workReportService.updateReport(eq(1L), any(WorkReportDTO.class), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/work/reports/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Report"))
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
    }

    @Test
    void deleteReport_WhenReportExists_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(workReportService).deleteReport(1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/work/reports/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void addComment_ShouldReturnUpdatedReport() throws Exception {
        // Arrange
        WorkReportDTO responseDTO = new WorkReportDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Test Report");
        
        when(workReportService.addComment(eq(1L), eq("Test comment"), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/work/reports/1/comments")
                .with(csrf())
                .param("comment", "Test comment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Report"));
    }

    @Test
    void updateStatus_ShouldReturnUpdatedReport() throws Exception {
        // Arrange
        WorkReportDTO responseDTO = new WorkReportDTO();
        responseDTO.setId(1L);
        responseDTO.setStatus(WorkReportStatus.APPROVED.name());
        
        when(workReportService.updateReportStatus(eq(1L), eq(WorkReportStatus.APPROVED.name()), eq(1L)))
            .thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/work/reports/1/status/APPROVED")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void addAttachment_ShouldReturnUpdatedReport() throws Exception {
        // Arrange
        WorkReportDTO responseDTO = new WorkReportDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Report with Attachment");
        
        when(workReportService.addAttachment(eq(1L), any(), eq(1L))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(multipart("/api/work/reports/1/attachments")
                .file("file", "test.txt".getBytes())
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Report with Attachment"));
    }

    @Test
    void deleteAttachment_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(workReportService).deleteAttachment(1L, 1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/work/reports/1/attachments/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
