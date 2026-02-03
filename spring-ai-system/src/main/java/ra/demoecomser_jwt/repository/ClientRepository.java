package ra.demoecomser_jwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.demoecomser_jwt.model.ClientNode;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<ClientNode, String> {
    ClientNode findByClientId(String clientId);
    List<ClientNode> findByStatus(String status);
    List<ClientNode> findByModelVersion(String modelVersion);
}
