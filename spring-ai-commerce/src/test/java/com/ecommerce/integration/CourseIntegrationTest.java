package com.ecommerce.integration;

import com.ecommerce.EcommerceApplication;
import com.ecommerce.model.Course;
import com.ecommerce.repository.CourseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = EcommerceApplication.class)
class CourseIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CourseRepository courseRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateCourse() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        course.setDescription("Test course description");
        course.setCategory("Programming");
        course.setSubject("Java");
        course.setPrice(100.0);
        course.setFree(false);
        course.setActive(true);
        course.setDuration(10);
        course.setDifficultyLevel(2);

        // Convert to JSON
        ObjectMapper mapper = new ObjectMapper();
        String courseJson = mapper.writeValueAsString(course);

        // Test create course
        MvcResult result = mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(courseJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("title").value("Test Course"))
                .andExpect(jsonPath("category").value("Programming"))
                .andReturn();

        // Verify course was created
        String courseId = mapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
        Course createdCourse = courseRepository.findById(courseId).orElse(null);
        assertNotNull(createdCourse);
        assertEquals("Test Course", createdCourse.getTitle());
    }

    @Test
    void testGetCourseById() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        Course savedCourse = courseRepository.save(course);

        // Test get course
        mockMvc.perform(get("/api/courses/" + savedCourse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("id").value(savedCourse.getId()))
                .andExpect(jsonPath("title").value("Test Course"));
    }

    @Test
    void testUpdateCourse() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        Course savedCourse = courseRepository.save(course);

        // Update course
        Course updatedCourse = new Course();
        updatedCourse.setTitle("Updated Course");
        updatedCourse.setDescription("Updated description");
        
        ObjectMapper mapper = new ObjectMapper();
        String updateJson = mapper.writeValueAsString(updatedCourse);

        mockMvc.perform(put("/api/courses/" + savedCourse.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk());

        // Verify update
        Course retrievedCourse = courseRepository.findById(savedCourse.getId()).orElse(null);
        assertNotNull(retrievedCourse);
        assertEquals("Updated Course", retrievedCourse.getTitle());
        assertEquals("Updated description", retrievedCourse.getDescription());
    }

    @Test
    void testDeleteCourse() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        Course savedCourse = courseRepository.save(course);

        // Delete course
        mockMvc.perform(delete("/api/courses/" + savedCourse.getId()))
                .andExpect(status().isOk());

        // Verify deletion
        Course deletedCourse = courseRepository.findById(savedCourse.getId()).orElse(null);
        assertNull(deletedCourse);
    }

    @Test
    void testGetAllCourses() throws Exception {
        // Create multiple test courses
        Course course1 = new Course();
        course1.setTitle("Course 1");
        
        Course course2 = new Course();
        course2.setTitle("Course 2");
        
        courseRepository.saveAll(List.of(course1, course2));

        // Test get all courses
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(2)))
                .andExpect(jsonPath("$[0].title", is("Course 1")))
                .andExpect(jsonPath("$[1].title", is("Course 2")));
    }

    @Test
    void testEnrollInCourse() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        Course savedCourse = courseRepository.save(course);

        // Enroll user
        String enrollJson = "{\"userId\": \"test-user\"}");
        mockMvc.perform(post("/api/courses/" + savedCourse.getId() + "/enroll")
                .contentType(MediaType.APPLICATION_JSON)
                .content(enrollJson))
                .andExpect(status().isOk());

        // Verify enrollment
        Course enrolledCourse = courseRepository.findById(savedCourse.getId()).orElse(null);
        assertNotNull(enrolledCourse);
        assertTrue(enrolledCourse.getEnrolledUsers().containsKey("test-user"));
    }

    @Test
    void testCourseProgress() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        Course savedCourse = courseRepository.save(course);

        // Update progress
        String progressJson = "{\"userId\": \"test-user\", \"progress\": 50}");
        mockMvc.perform(post("/api/courses/" + savedCourse.getId() + "/progress")
                .contentType(MediaType.APPLICATION_JSON)
                .content(progressJson))
                .andExpect(status().isOk());

        // Verify progress
        Course progressCourse = courseRepository.findById(savedCourse.getId()).orElse(null);
        assertNotNull(progressCourse);
        assertEquals(50, progressCourse.getUserProgress().get("test-user"));
    }

    @Test
    void testCourseRating() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        Course savedCourse = courseRepository.save(course);

        // Rate course
        String ratingJson = "{\"userId\": \"test-user\", \"rating\": 4.5}");
        mockMvc.perform(post("/api/courses/" + savedCourse.getId() + "/rate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ratingJson))
                .andExpect(status().isOk());

        // Verify rating
        Course ratedCourse = courseRepository.findById(savedCourse.getId()).orElse(null);
        assertNotNull(ratedCourse);
        assertEquals(4.5, ratedCourse.getRatings().get("test-user"));
    }

    @Test
    void testCourseAnalytics() throws Exception {
        // Create test courses with different metrics
        Course course1 = new Course();
        course1.setTitle("Course 1");
        course1.setEnrolledUsers(Map.of("user1", 1, "user2", 1));
        
        Course course2 = new Course();
        course2.setTitle("Course 2");
        course2.setEnrolledUsers(Map.of("user3", 1));
        
        courseRepository.saveAll(List.of(course1, course2));

        // Test analytics
        MvcResult result = mockMvc.perform(get("/api/courses/analytics"))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, Object> analytics = mapper.readValue(result.getResponse().getContentAsString(), Map.class);
        assertEquals(2, analytics.get("totalCourses"));
        assertEquals(3, analytics.get("totalStudents"));
        assertEquals(1.5, analytics.get("averageStudentsPerCourse"));
    }

    @Test
    void testCourseRecommendations() throws Exception {
        // Create test course
        Course course = new Course();
        course.setTitle("Test Course");
        course.setCategory("Programming");
        Course savedCourse = courseRepository.save(course);

        // Test recommendations
        MvcResult result = mockMvc.perform(get("/api/courses/recommendations"))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, Object> recommendations = mapper.readValue(result.getResponse().getContentAsString(), Map.class);
        assertTrue(recommendations.containsKey("recommendedCourses"));
    }

    @Test
    void testCourseModules() throws Exception {
        // Create test course with modules
        Course course = new Course();
        course.setTitle("Test Course");
        course.setModules(List.of("Module 1", "Module 2"));
        Course savedCourse = courseRepository.save(course);

        // Test modules
        mockMvc.perform(get("/api/courses/" + savedCourse.getId() + "/modules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(2)))
                .andExpect(jsonPath("$[0]", is("Module 1")));
    }

    @Test
    void testCourseMaterials() throws Exception {
        // Create test course with materials
        Course course = new Course();
        course.setTitle("Test Course");
        Map<String, String> materials = new HashMap<>();
        materials.put("lecture1", "https://example.com/lecture1.pdf");
        course.setMaterials(materials);
        Course savedCourse = courseRepository.save(course);

        // Test materials
        mockMvc.perform(get("/api/courses/" + savedCourse.getId() + "/materials"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("lecture1").value("https://example.com/lecture1.pdf"));
    }
}
