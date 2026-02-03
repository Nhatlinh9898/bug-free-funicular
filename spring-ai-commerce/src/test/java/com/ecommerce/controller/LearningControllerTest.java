package com.ecommerce.controller;

import com.ecommerce.service.LearningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class LearningControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private LearningService learningService;
    
    @InjectMocks
    private LearningController learningController;
    
    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(learningController).build();
    }
    
    @Test
    public void testCreateCourse() throws Exception {
        mockMvc.perform(post("/api/learning/courses")
                .contentType("application/json")
                .content("{\"title\":\"Test Course\",\"category\":\"Programming\"}")
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetCourse() throws Exception {
        String courseId = "123";
        
        mockMvc.perform(get("/api/learning/courses/" + courseId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testUploadCourseMaterial() throws Exception {
        String courseId = "123";
        MockMultipartFile material = new MockMultipartFile("material", "test.pdf", "application/pdf", new byte[0]);
        
        mockMvc.perform(multipart("/api/learning/courses/upload-material")
                .file(material)
                .param("courseId", courseId)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testEnrollCourse() throws Exception {
        String courseId = "123";
        String userId = "456";
        
        mockMvc.perform(post("/api/learning/courses/enroll")
                .param("courseId", courseId)
                .param("userId", userId)
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetUserCourses() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/learning/courses/user/" + userId))
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetCourseRecommendations() throws Exception {
        String userId = "123";
        int count = 5;
        
        mockMvc.perform(post("/api/learning/courses/recommendations")
                .param("userId", userId)
                .param("count", String.valueOf(count))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testUpdateCourseProgress() throws Exception {
        String courseId = "123";
        String userId = "456";
        int progress = 50;
        
        mockMvc.perform(post("/api/learning/courses/progress")
                .param("courseId", courseId)
                .param("userId", userId)
                .param("progress", String.valueOf(progress))
            )
            .andExpect(status().isOk());
    }
    
    @Test
    public void testGetLearningAnalytics() throws Exception {
        String userId = "123";
        
        mockMvc.perform(get("/api/learning/analytics/" + userId))
            .andExpect(status().isOk());
    }
}
