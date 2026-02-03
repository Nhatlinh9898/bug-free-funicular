package ra.demoecomser_jwt.gemma;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GemmaTest {
    
    @Autowired
    private GemmaInference gemmaInference;
    
    @Autowired
    private GemmaModel gemmaModel;
    
    @BeforeEach
    void setUp() {
        gemmaModel.setDevice("cpu");
        gemmaModel.setParameters(2048, 0.7f, 0.9f, 50);
    }
    
    @Test
    void testGenerateText() {
        String prompt = "Explain what AI is in simple terms";
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("temperature", 0.7f);
        parameters.put("topP", 0.9f);
        
        String result = gemmaInference.generateText(prompt, parameters);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.length() > 50);
    }
    
    @Test
    void testModelParameters() {
        gemmaModel.setParameters(1024, 0.5f, 0.8f, 30);
        assertEquals(1024, gemmaModel.getMaxSequenceLength());
        assertEquals(0.5f, gemmaModel.getTemperature(), 0.01f);
        assertEquals(0.8f, gemmaModel.getTopP(), 0.01f);
        assertEquals(30, gemmaModel.getTopK());
    }
    
    @Test
    void testDeviceSwitch() {
        gemmaModel.setDevice("cpu");
        assertFalse(gemmaModel.isUseGPU());
        
        gemmaModel.setDevice("gpu");
        assertTrue(gemmaModel.isUseGPU());
    }
    
    @Test
    void testConcurrentProcessing() {
        String prompt = "What is machine learning?";
        Map<String, Object> params = new HashMap<>();
        params.put("temperature", 0.7f);
        
        // Test concurrent requests
        Thread thread1 = new Thread(() -> gemmaInference.generateText(prompt, params));
        Thread thread2 = new Thread(() -> gemmaInference.generateText(prompt, params));
        
        thread1.start();
        thread2.start();
        
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            fail("Test interrupted");
        }
    }
}
