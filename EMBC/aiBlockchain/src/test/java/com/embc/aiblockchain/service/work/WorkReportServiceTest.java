package com.embc.aiblockchain.service.work;

import com.embc.aiblockchain.dto.work.WorkReportDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.work.WorkReport;
import com.embc.aiblockchain.model.work.WorkReportStatus;
import com.embc.aiblockchain.model.work.WorkReportType;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.work.WorkReportRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkReportServiceTest {

    @Mock
    private WorkReportRepository workReportRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private WorkReportServiceImpl workReportService;

    private User testUser;
    private WorkReport testReport;
    private WorkReportDTO testReportDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        testReport = new WorkReport();
        testReport.setId(1L);
        testReport.setTitle("Test Report");
        testReport.setContent("Test Content");
        testReport.setType(WorkReportType.DAILY);
        testReport.setStatus(WorkReportStatus.DRAFT);
        testReport.setCreatedBy(testUser);
        testReport.setCreatedAt(LocalDateTime.now());

        testReportDTO = new WorkReportDTO();
        testReportDTO.setId(1L);
        testReportDTO.setTitle("Test Report");
        testReportDTO.setContent("Test Content");
        testReportDTO.setType(WorkReportType.DAILY.name());
        testReportDTO.setStatus(WorkReportStatus.DRAFT.name());
        testReportDTO.setCreatedBy(testUser.getId());
    }

    @Test
    void createReport_ShouldReturnCreatedReport() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(modelMapper.map(any(WorkReportDTO.class), eq(WorkReport.class))).thenReturn(testReport);
        when(workReportRepository.save(any(WorkReport.class))).thenReturn(testReport);
        when(modelMapper.map(any(WorkReport.class), eq(WorkReportDTO.class))).thenReturn(testReportDTO);

        // Act
        WorkReportDTO result = workReportService.createReport(testReportDTO, testUser.getId());

        // Assert
        assertNotNull(result);
        assertEquals(testReportDTO.getTitle(), result.getTitle());
        verify(workReportRepository, times(1)).save(any(WorkReport.class));
    }

    @Test
    void getReportById_WhenReportExists_ShouldReturnReport() {
        // Arrange
        when(workReportRepository.findById(anyLong())).thenReturn(Optional.of(testReport));
        when(modelMapper.map(any(WorkReport.class), eq(WorkReportDTO.class))).thenReturn(testReportDTO);

        // Act
        WorkReportDTO result = workReportService.getReportById(1L, testUser.getId());

        // Assert
        assertNotNull(result);
        assertEquals(testReportDTO.getTitle(), result.getTitle());
    }

    @Test
    void getReportById_WhenReportNotFound_ShouldThrowException() {
        // Arrange
        when(workReportRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            workReportService.getReportById(999L, testUser.getId());
        });
    }

    @Test
    void updateReport_WhenReportExists_ShouldReturnUpdatedReport() {
        // Arrange
        WorkReportDTO updatedDTO = new WorkReportDTO();
        updatedDTO.setTitle("Updated Title");
        updatedDTO.setContent("Updated Content");
        updatedDTO.setStatus(WorkReportStatus.SUBMITTED.name());

        when(workReportRepository.findById(anyLong())).thenReturn(Optional.of(testReport));
        when(workReportRepository.save(any(WorkReport.class))).thenReturn(testReport);
        when(modelMapper.map(any(WorkReport.class), eq(WorkReportDTO.class))).thenReturn(updatedDTO);

        // Act
        WorkReportDTO result = workReportService.updateReport(1L, updatedDTO, testUser.getId());

        // Assert
        assertNotNull(result);
        assertEquals(updatedDTO.getTitle(), result.getTitle());
        assertEquals(WorkReportStatus.SUBMITTED.name(), result.getStatus());
        verify(workReportRepository, times(1)).save(any(WorkReport.class));
    }

    @Test
    void deleteReport_WhenReportExists_ShouldDeleteReport() {
        // Arrange
        when(workReportRepository.findById(anyLong())).thenReturn(Optional.of(testReport));
        doNothing().when(workReportRepository).delete(any(WorkReport.class));

        // Act
        workReportService.deleteReport(1L, testUser.getId());

        // Assert
        verify(workReportRepository, times(1)).delete(any(WorkReport.class));
    }

    @Test
    void getAllReports_ShouldReturnPageOfReports() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<WorkReport> reportPage = new PageImpl<>(Collections.singletonList(testReport), pageable, 1);
        
        when(workReportRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(reportPage);
        when(modelMapper.map(any(WorkReport.class), eq(WorkReportDTO.class))).thenReturn(testReportDTO);

        // Act
        Page<WorkReportDTO> result = workReportService.getAllReports(
            pageable, 
            testUser.getId(), 
            "DAILY", 
            "DRAFT", 
            false
        );

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(workReportRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }
}
