package ra.demoecomser_jwt.model;

import lombok.Data;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "client_nodes")
public class ClientNode {
    @Id
    private String clientId;
    private String ipAddress;
    private String status;
    private LocalDateTime lastUpdated;
    private String modelVersion;
    private String hardwareSpec;
    private int availableMemory;
    private int processingPower;
}
