package ra.demoecomser_jwt.video_ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ra.demoecomser_jwt.service.VideoAIService;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VideoAITest {
    
    @Autowired
    private VideoAIService videoAIService;
    
    @BeforeEach
    void setUp() {
        // Reset service state
        videoAIService.getLastResults().clear();
    }
    
    @Test
    void testVideoAnalysis() {
        Map<String, Object> results = videoAIService.analyzeVideo(getSampleVideo());
        assertNotNull(results);
        assertTrue(results.containsKey("scenes"));
        assertTrue(results.containsKey("objects_detected"));
        assertTrue(results.containsKey("duration"));
    }
    
    @Test
    void testVideoSegmentation() {
        Map<String, Object> results = videoAIService.segmentVideo(getSampleVideo());
        assertNotNull(results);
        assertTrue(results.containsKey("segments"));
        assertTrue(results.containsKey("timestamps"));
        assertTrue(results.containsKey("durations"));
    }
    
    @Test
    void testVideoClassification() {
        Map<String, Object> results = videoAIService.classifyVideo(getSampleVideo());
        assertNotNull(results);
        assertTrue(results.containsKey("category"));
        assertTrue(results.containsKey("confidence"));
        assertTrue(results.containsKey("tags"));
    }
    
    @Test
    void testVideoGeneration() {
        String prompt = "Create a video about AI technology";
        Map<String, Object> results = videoAIService.generateVideo(prompt, "professional", 60);
        assertNotNull(results);
        assertTrue(results.containsKey("video_url"));
        assertTrue(results.containsKey("style"));
        assertTrue(results.containsKey("duration"));
    }
    
    @Test
    void testVideoEditing() {
        Map<String, Object> results = videoAIService.editVideo(getSampleVideo(), "speed_control", "2.0");
        assertNotNull(results);
        assertTrue(results.containsKey("edited_video_url"));
        assertTrue(results.containsKey("edit_type"));
        assertTrue(results.containsKey("parameters"));
    }
    
    @Test
    void testVideoSummarization() {
        Map<String, Object> results = videoAIService.summarizeVideo(getSampleVideo());
        assertNotNull(results);
        assertTrue(results.containsKey("summary_video_url"));
        assertTrue(results.containsKey("compression_ratio"));
        assertTrue(results.containsKey("key_scenes"));
    }
    
    @Test
    void testConcurrentProcessing() {
        // Test concurrent requests
        Thread thread1 = new Thread(() -> videoAIService.analyzeVideo(getSampleVideo()));
        Thread thread2 = new Thread(() -> videoAIService.classifyVideo(getSampleVideo()));
        
        thread1.start();
        thread2.start();
        
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            fail("Test interrupted");
        }
    }
    
    private MultipartFile getSampleVideo() {
        // Implementation for getting sample video
        return null; // Placeholder
    }
}
