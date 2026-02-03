package com.ecommerce.dto.websocket;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class WebSocketMessage {
    private String type;
    private Object data;
    private OffsetDateTime timestamp;
    private String topic;
    private String userId;
    private String sessionId;
}
