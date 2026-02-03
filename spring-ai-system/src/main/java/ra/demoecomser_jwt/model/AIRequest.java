package ra.demoecomser_jwt.model;

import lombok.Data;
import java.util.Map;

@Data
public class AIRequest {
    private String clientId;
    private String taskType;
    private Map<String, Object> parameters;
    private String modelVersion;
    private String priority;
}
