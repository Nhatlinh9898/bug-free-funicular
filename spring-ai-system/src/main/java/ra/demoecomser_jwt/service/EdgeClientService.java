package ra.demoecomser_jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.demoecomser_jwt.model.ClientNode;
import ra.demoecomser_jwt.repository.ClientRepository;
import java.util.List;

@Service
public class EdgeClientService {
    
    @Autowired
    private ClientRepository clientRepository;

    public ClientNode registerClient(String clientId, String ipAddress) {
        ClientNode client = new ClientNode();
        client.setClientId(clientId);
        client.setIpAddress(ipAddress);
        client.setStatus("ACTIVE");
        return clientRepository.save(client);
    }

    public void updateClientStatus(String clientId, String status) {
        ClientNode client = clientRepository.findByClientId(clientId);
        if (client != null) {
            client.setStatus(status);
            clientRepository.save(client);
        }
    }

    public List<ClientNode> getAllActiveClients() {
        return clientRepository.findByStatus("ACTIVE");
    }

    public ClientNode getClientById(String clientId) {
        return clientRepository.findByClientId(clientId);
    }

    public void removeClient(String clientId) {
        ClientNode client = clientRepository.findByClientId(clientId);
        if (client != null) {
            clientRepository.delete(client);
        }
    }
}
