package ra.demoecomser_jwt.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ra.demoecomser_jwt.model.ClientNode;
import java.util.List;
import java.util.Random;

@Component
public class LoadBalancer {
    
    @Value("${loadbalancer.primary.node}")
    private String primaryNode;

    @Value("${loadbalancer.secondary.node}")
    private String secondaryNode;

    private Random random = new Random();

    public String selectNode(List<ClientNode> clients) {
        if (clients == null || clients.isEmpty()) {
            return primaryNode;
        }

        // Filter active clients
        List<ClientNode> activeClients = clients.stream()
                .filter(c -> "ACTIVE".equals(c.getStatus()))
                .toList();

        if (activeClients.isEmpty()) {
            return primaryNode;
        }

        // Select node based on hardware specs
        ClientNode selectedClient = activeClients.stream()
                .max((c1, c2) -> {
                    int memCompare = Integer.compare(c1.getAvailableMemory(), c2.getAvailableMemory());
                    if (memCompare != 0) return memCompare;
                    return Integer.compare(c1.getProcessingPower(), c2.getProcessingPower());
                })
                .orElse(null);

        if (selectedClient != null) {
            return "http://" + selectedClient.getIpAddress();
        }

        return primaryNode;
    }

    public String getPrimaryNode() {
        return primaryNode;
    }

    public String getSecondaryNode() {
        return secondaryNode;
    }
}
