package ra.demoecomser_jwt.speech_ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ra.demoecomser_jwt.service.SpeechAIService;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SpeechAITest {
    
    @Autowired
    private SpeechAIService speechAIService;
    
    @BeforeEach
    void setUp() {
        // Reset service state
        speechAIService.getLastResults().clear();
    }
    
    @Test
    void testTranscription() {
        Map<String, Object> results = speechAIService.transcribeAudio(getSampleAudio());
        assertNotNull(results);
        assertTrue(results.containsKey("transcription"));
        assertTrue(results.containsKey("confidence"));
        assertTrue(results.containsKey("duration"));
    }
    
    @Test
    void testTranslation() {
        Map<String, Object> results = speechAIService.translateSpeech(getSampleAudio(), "en", "vi");
        assertNotNull(results);
        assertTrue(results.containsKey("source_text"));
        assertTrue(results.containsKey("translated_text"));
        assertTrue(results.containsKey("confidence"));
    }
    
    @Test
    void testSpeechSynthesis() {
        String text = "Hello, how are you today?";
        Map<String, Object> results = speechAIService.synthesizeSpeech(text, "en-US");
        assertNotNull(results);
        assertTrue(results.containsKey("audio_url"));
        assertTrue(results.containsKey("text"));
        assertTrue(results.containsKey("duration"));
    }
    
    @Test
    void testSpeechAnalysis() {
        Map<String, Object> results = speechAIService.analyzeSpeech(getSampleAudio());
        assertNotNull(results);
        assertTrue(results.containsKey("emotion"));
        assertTrue(results.containsKey("confidence"));
        assertTrue(results.containsKey("keywords"));
    }
    
    @Test
    void testSpeechGeneration() {
        String prompt = "Create a motivational speech about success";
        Map<String, Object> results = speechAIService.generateSpeech(prompt, "motivational");
        assertNotNull(results);
        assertTrue(results.containsKey("audio_url"));
        assertTrue(results.containsKey("style"));
        assertTrue(results.containsKey("duration"));
    }
    
    @Test
    void testConcurrentProcessing() {
        // Test concurrent requests
        Thread thread1 = new Thread(() -> speechAIService.transcribeAudio(getSampleAudio()));
        Thread thread2 = new Thread(() -> speechAIService.synthesizeSpeech("Hello", "en-US"));
        
        thread1.start();
        thread2.start();
        
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            fail("Test interrupted");
        }
    }
    
    private MultipartFile getSampleAudio() {
        // Implementation for getting sample audio
        return null; // Placeholder
    }
}
