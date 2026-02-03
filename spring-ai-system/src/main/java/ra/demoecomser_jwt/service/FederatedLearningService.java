package ra.demoecomser_jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ra.demoecomser_jwt.model.ClientNode;
import ra.demoecomser_jwt.model.FederatedWeight;
import ra.demoecomser_jwt.repository.ClientRepository;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FederatedLearningService {
    
    @Autowired
    private ClientRepository clientRepository;

    @Value("${federated.learning.rounds}")
    private int rounds;

    @Value("${federated.learning.batch.size}")
    private int batchSize;

    @Value("${federated.learning.learning.rate}")
    private double learningRate;

    private Map<String, byte[]> globalWeights = new HashMap<>();
    private int currentRound = 0;
    private Set<String> participatingClients = new HashSet<>();

    public void startFederatedLearning() {
        currentRound = 0;
        participatingClients.clear();
        initializeGlobalWeights();
    }

    private void initializeGlobalWeights() {
        // Initialize global weights (implementation depends on the model)
        // This would typically use the actual Gemma model
    }

    public byte[] getGlobalWeights() {
        return globalWeights.getOrDefault("global", new byte[0]);
    }

    public void registerClientForRound(String clientId) {
        if (currentRound < rounds) {
            participatingClients.add(clientId);
            ClientNode client = clientRepository.findByClientId(clientId);
            if (client != null) {
                client.setStatus("PARTICIPATING");
                clientRepository.save(client);
            }
        }
    }

    public void updateWeights(String clientId, byte[] weights, double accuracy, double loss, int sampleCount) {
        if (participatingClients.contains(clientId)) {
            FederatedWeight weight = new FederatedWeight();
            weight.setClientId(clientId);
            weight.setModelWeights(weights);
            weight.setRoundNumber(currentRound);
            weight.setAccuracy(accuracy);
            weight.setLoss(loss);
            weight.setSampleCount(sampleCount);
            
            // Update client status
            ClientNode client = clientRepository.findByClientId(clientId);
            if (client != null) {
                client.setStatus("UPDATED");
                clientRepository.save(client);
            }
            
            // Aggregate weights if all clients have updated
            if (participatingClients.size() == clientRepository.findByStatus("PARTICIPATING").size()) {
                aggregateWeights();
                currentRound++;
                if (currentRound < rounds) {
                    initializeNewRound();
                }
            }
        }
    }

    private void aggregateWeights() {
        // Get all weights from this round
        List<FederatedWeight> weights = clientRepository.findByRoundNumber(currentRound);
        
        // Aggregate using weighted average based on sample count
        Map<String, byte[]> aggregatedWeights = weights.stream()
            .collect(Collectors.groupingBy(
                FederatedWeight::getClientId,
                Collectors.reducing(
                    new byte[0],
                    (w1, w2) -> {
                        // Implementation for weight aggregation
                        return new byte[0]; // Placeholder
                    }
                )
            ));
        
        // Update global weights
        globalWeights.put("global", aggregatedWeights.getOrDefault("global", new byte[0]));
    }

    private void initializeNewRound() {
        // Reset client statuses
        List<ClientNode> clients = clientRepository.findByStatus("PARTICIPATING");
        for (ClientNode client : clients) {
            client.setStatus("ACTIVE");
            clientRepository.save(client);
        }
        
        participatingClients.clear();
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public int getTotalRounds() {
        return rounds;
    }
}
