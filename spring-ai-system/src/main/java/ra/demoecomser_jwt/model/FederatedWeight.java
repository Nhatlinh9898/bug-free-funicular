package ra.demoecomser_jwt.model;

import lombok.Data;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import java.time.LocalDateTime;

@Data
@Entity
public class FederatedWeight {
    @Id
    private String clientId;
    
    @Lob
    private byte[] modelWeights;
    
    private int roundNumber;
    private LocalDateTime lastUpdated;
    private String modelVersion;
    private double accuracy;
    private double loss;
    private int sampleCount;
    private String hardwareSpec;
}
