package ra.demoecomser_jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.demoecomser_jwt.model.ClientNode;
import ra.demoecomser_jwt.repository.ClientRepository;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GridComputingService {
    
    @Autowired
    private ClientRepository clientRepository;
    
    private final Map<String, List<String>> taskQueue = new HashMap<>();
    private final Map<String, String> taskAssignments = new HashMap<>();
    private final Map<String, Long> taskStartTimes = new HashMap<>();
    
    public void addTaskToQueue(String taskType, String taskId) {
        taskQueue.computeIfAbsent(taskType, k -> new ArrayList<>())
                .add(taskId);
    }
    
    public String assignTaskToClient(String clientId) {
        // Get active client
        ClientNode client = clientRepository.findByClientId(clientId);
        if (client == null || !"ACTIVE".equals(client.getStatus())) {
            return null;
        }
        
        // Find suitable task based on client capabilities
        for (Map.Entry<String, List<String>> entry : taskQueue.entrySet()) {
            String taskType = entry.getKey();
            List<String> tasks = entry.getValue();
            
            if (!tasks.isEmpty()) {
                // Check if client can handle this task type
                if (isClientCapable(client, taskType)) {
                    String taskId = tasks.remove(0);
                    taskAssignments.put(taskId, clientId);
                    taskStartTimes.put(taskId, System.currentTimeMillis());
                    return taskId;
                }
            }
        }
        return null;
    }
    
    private boolean isClientCapable(ClientNode client, String taskType) {
        // Implementation depends on task requirements
        // For example:
        switch (taskType) {
            case "TEXT_GENERATION":
                return client.getAvailableMemory() >= 8192 && client.getProcessingPower() >= 4;
            case "IMAGE_PROCESSING":
                return client.getAvailableMemory() >= 16384 && client.getProcessingPower() >= 8;
            default:
                return true;
        }
    }
    
    public void completeTask(String taskId, String result) {
        if (taskAssignments.containsKey(taskId)) {
            String clientId = taskAssignments.get(taskId);
            long startTime = taskStartTimes.get(taskId);
            
            // Update client stats
            ClientNode client = clientRepository.findByClientId(clientId);
            if (client != null) {
                client.setAvailableMemory(client.getAvailableMemory() + calculateMemoryUsage(taskId));
                clientRepository.save(client);
            }
            
            // Remove from tracking
            taskAssignments.remove(taskId);
            taskStartTimes.remove(taskId);
            
            // Log task completion
            System.out.println("Task " + taskId + " completed by client " + clientId + 
                " in " + (System.currentTimeMillis() - startTime) + "ms");
        }
    }
    
    private int calculateMemoryUsage(String taskId) {
        // Implementation depends on task type
        return 1024; // Placeholder
    }
    
    public Map<String, Integer> getTaskQueueSizes() {
        return taskQueue.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> entry.getValue().size()
                ));
    }
    
    public Map<String, String> getCurrentTaskAssignments() {
        return new HashMap<>(taskAssignments);
    }
}
