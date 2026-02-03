package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Service
public class AlertAutomationService {
    
    @Autowired
    private AlertAutomationRepository automationRepository;
    
    @Autowired
    private AlertAutomationStepRepository stepRepository;
    
    @Autowired
    private AlertWorkflowRepository workflowRepository;
    
    @Autowired
    private AlertNotificationIntegrationRepository integrationRepository;
    
    @Autowired
    private AlertTemplateService templateService;
    
    @Autowired
    private AlertHistoryService alertHistoryService;
    
    private Map<String, AlertAutomation> activeAutomations = new HashMap<>();
    private Map<String, AlertAutomationStep> activeSteps = new HashMap<>();
    
    public AlertAutomation createAutomation(AlertAutomation automation) {
        automation.setStatus("ACTIVE");
        automation.setExecutionCount(0);
        automation.setLastExecutionTime(OffsetDateTime.now());
        return automationRepository.save(automation);
    }
    
    public AlertAutomationStep createStep(AlertAutomationStep step) {
        step.setStatus("PENDING");
        step.setExecutionLog("[]");
        return stepRepository.save(step);
    }
    
    @Scheduled(fixedRate = 30000) // Every 30 seconds
    public void processAutomations() {
        List<AlertAutomation> activeAutomations = automationRepository.findByStatus("ACTIVE");
        
        for (AlertAutomation automation : activeAutomations) {
            processAutomation(automation);
        }
    }
    
    private void processAutomation(AlertAutomation automation) {
        try {
            // Get matching alerts
            List<AlertHistory> matchingAlerts = getMatchingAlerts(automation);
            
            for (AlertHistory alert : matchingAlerts) {
                // Create automation steps
                List<AlertAutomationStep> steps = createAutomationSteps(automation, alert);
                
                // Process steps
                for (AlertAutomationStep step : steps) {
                    processStep(step, alert);
                }
                
                // Update automation status
                updateAutomationStatus(automation, alert);
            }
            
        } catch (Exception e) {
            automation.setStatus("ERROR");
            automation.setDescription(automation.getDescription() + " (" + e.getMessage() + ")");
            automationRepository.save(automation);
        }
    }
    
    private List<AlertHistory> getMatchingAlerts(AlertAutomation automation) {
        try {
            // Parse trigger condition
            Map<String, Object> condition = parseCondition(automation.getTriggerCondition());
            
            // Get alerts that match the condition
            return alertHistoryService.findByCondition(condition);
            
        } catch (Exception e) {
            throw new RuntimeException("Error getting matching alerts: " + e.getMessage());
        }
    }
    
    private Map<String, Object> parseCondition(String conditionJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode conditionNode = mapper.readTree(conditionJson);
            
            Map<String, Object> condition = new HashMap<>();
            
            // Validate root condition structure
            if (!conditionNode.isObject()) {
                throw new IllegalArgumentException("Condition must be a JSON object");
            }
            
            // Parse basic conditions with validation
            if (conditionNode.has("category")) {
                String category = conditionNode.get("category").asText();
                if (!isValidCategory(category)) {
                    throw new IllegalArgumentException("Invalid category: " + category);
                }
                condition.put("category", category);
            }
            
            // Parse severity with range support
            if (conditionNode.has("severity")) {
                JsonNode severityNode = conditionNode.get("severity");
                if (severityNode.isTextual()) {
                    String severity = severityNode.asText();
                    if (!isValidSeverity(severity)) {
                        throw new IllegalArgumentException("Invalid severity: " + severity);
                    }
                    condition.put("severity", severity);
                } else if (severityNode.isArray()) {
                    List<String> severities = new ArrayList<>();
                    for (JsonNode s : severityNode) {
                        String severity = s.asText();
                        if (!isValidSeverity(severity)) {
                            throw new IllegalArgumentException("Invalid severity: " + severity);
                        }
                        severities.add(severity);
                    }
                    condition.put("severity", severities);
                }
            }
            
            // Parse priority with range support
            if (conditionNode.has("priority")) {
                JsonNode priorityNode = conditionNode.get("priority");
                if (priorityNode.isTextual()) {
                    String priority = priorityNode.asText();
                    if (!isValidPriority(priority)) {
                        throw new IllegalArgumentException("Invalid priority: " + priority);
                    }
                    condition.put("priority", priority);
                } else if (priorityNode.isArray()) {
                    List<String> priorities = new ArrayList<>();
                    for (JsonNode p : priorityNode) {
                        String priority = p.asText();
                        if (!isValidPriority(priority)) {
                            throw new IllegalArgumentException("Invalid priority: " + priority);
                        }
                        priorities.add(priority);
                    }
                    condition.put("priority", priorities);
                }
            }
            
            // Parse status with multiple support
            if (conditionNode.has("status")) {
                JsonNode statusNode = conditionNode.get("status");
                if (statusNode.isTextual()) {
                    String status = statusNode.asText();
                    if (!isValidStatus(status)) {
                        throw new IllegalArgumentException("Invalid status: " + status);
                    }
                    condition.put("status", status);
                } else if (statusNode.isArray()) {
                    List<String> statuses = new ArrayList<>();
                    for (JsonNode s : statusNode) {
                        String status = s.asText();
                        if (!isValidStatus(status)) {
                            throw new IllegalArgumentException("Invalid status: " + status);
                        }
                        statuses.add(status);
                    }
                    condition.put("status", statuses);
                }
            }
            
            // Parse department with multiple support
            if (conditionNode.has("department")) {
                JsonNode deptNode = conditionNode.get("department");
                if (deptNode.isTextual()) {
                    String department = deptNode.asText();
                    if (!isValidDepartment(department)) {
                        throw new IllegalArgumentException("Invalid department: " + department);
                    }
                    condition.put("department", department);
                } else if (deptNode.isArray()) {
                    List<String> departments = new ArrayList<>();
                    for (JsonNode d : deptNode) {
                        String department = d.asText();
                        if (!isValidDepartment(department)) {
                            throw new IllegalArgumentException("Invalid department: " + department);
                        }
                        departments.add(department);
                    }
                    condition.put("department", departments);
                }
            }
            
            // Parse workflow with multiple support
            if (conditionNode.has("workflow")) {
                JsonNode workflowNode = conditionNode.get("workflow");
                if (workflowNode.isTextual()) {
                    String workflow = workflowNode.asText();
                    if (!isValidWorkflow(workflow)) {
                        throw new IllegalArgumentException("Invalid workflow: " + workflow);
                    }
                    condition.put("workflow", workflow);
                } else if (workflowNode.isArray()) {
                    List<String> workflows = new ArrayList<>();
                    for (JsonNode w : workflowNode) {
                        String workflow = w.asText();
                        if (!isValidWorkflow(workflow)) {
                            throw new IllegalArgumentException("Invalid workflow: " + workflow);
                        }
                        workflows.add(workflow);
                    }
                    condition.put("workflow", workflows);
                }
            }
            
            // Parse time-based conditions with validation
            if (conditionNode.has("timeRange")) {
                JsonNode timeRange = conditionNode.get("timeRange");
                if (!timeRange.isObject()) {
                    throw new IllegalArgumentException("timeRange must be a JSON object");
                }
                
                Map<String, Object> timeConditions = new HashMap<>();
                
                // Parse start time
                if (timeRange.has("start")) {
                    String startTimeStr = timeRange.get("start").asText();
                    OffsetDateTime startTime = OffsetDateTime.parse(startTimeStr);
                    timeConditions.put("startTime", startTime);
                }
                
                // Parse end time
                if (timeRange.has("end")) {
                    String endTimeStr = timeRange.get("end").asText();
                    OffsetDateTime endTime = OffsetDateTime.parse(endTimeStr);
                    timeConditions.put("endTime", endTime);
                }
                
                // Parse relative time conditions
                if (timeRange.has("lastMinutes")) {
                    int lastMinutes = timeRange.get("lastMinutes").asInt();
                    if (lastMinutes < 0) {
                        throw new IllegalArgumentException("lastMinutes must be non-negative");
                    }
                    timeConditions.put("lastMinutes", lastMinutes);
                }
                
                if (timeRange.has("lastHours")) {
                    int lastHours = timeRange.get("lastHours").asInt();
                    if (lastHours < 0) {
                        throw new IllegalArgumentException("lastHours must be non-negative");
                    }
                    timeConditions.put("lastHours", lastHours);
                }
                
                if (timeRange.has("lastDays")) {
                    int lastDays = timeRange.get("lastDays").asInt();
                    if (lastDays < 0) {
                        throw new IllegalArgumentException("lastDays must be non-negative");
                    }
                    timeConditions.put("lastDays", lastDays);
                }
                
                // Validate time consistency
                OffsetDateTime now = OffsetDateTime.now();
                OffsetDateTime startTime = (OffsetDateTime) timeConditions.get("startTime");
                OffsetDateTime endTime = (OffsetDateTime) timeConditions.get("endTime");
                
                if (startTime != null && startTime.isAfter(now)) {
                    throw new IllegalArgumentException("Start time cannot be in the future");
                }
                
                if (endTime != null && endTime.isBefore(now)) {
                    throw new IllegalArgumentException("End time cannot be in the past");
                }
                
                if (startTime != null && endTime != null && startTime.isAfter(endTime)) {
                    throw new IllegalArgumentException("Start time cannot be after end time");
                }
                
                condition.put("timeRange", timeConditions);
            }
            
            // Parse custom conditions with validation
            if (conditionNode.has("customConditions")) {
                JsonNode custom = conditionNode.get("customConditions");
                if (!custom.isObject()) {
                    throw new IllegalArgumentException("customConditions must be a JSON object");
                }
                
                Map<String, Object> customConditions = new HashMap<>();
                Iterator<Map.Entry<String, JsonNode>> fields = custom.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> field = fields.next();
                    String key = "custom." + field.getKey();
                    
                    // Validate custom condition key
                    if (!isValidCustomKey(key)) {
                        throw new IllegalArgumentException("Invalid custom condition key: " + key);
                    }
                    
                    // Support multiple values for custom conditions
                    if (field.getValue().isArray()) {
                        List<String> values = new ArrayList<>();
                        for (JsonNode value : field.getValue()) {
                            values.add(value.asText());
                        }
                        customConditions.put(key, values);
                    } else {
                        customConditions.put(key, field.getValue().asText());
                    }
                }
                condition.put("customConditions", customConditions);
            }
            
            // Parse complex conditions with validation
            if (conditionNode.has("complexConditions")) {
                JsonNode complex = conditionNode.get("complexConditions");
                if (!complex.isArray()) {
                    throw new IllegalArgumentException("complexConditions must be an array");
                }
                
                List<Map<String, Object>> complexConditions = new ArrayList<>();
                for (JsonNode cond : complex) {
                    if (!cond.isObject()) {
                        throw new IllegalArgumentException("Complex condition must be an object");
                    }
                    
                    Map<String, Object> complexCond = new HashMap<>();
                    
                    // Required fields
                    if (!cond.has("field") || !cond.has("operator") || !cond.has("value")) {
                        throw new IllegalArgumentException("Complex condition must have field, operator, and value");
                    }
                    
                    String field = cond.get("field").asText();
                    String operator = cond.get("operator").asText();
                    String value = cond.get("value").asText();
                    
                    // Validate operator
                    if (!isValidOperator(operator)) {
                        throw new IllegalArgumentException("Invalid operator: " + operator);
                    }
                    
                    // Validate field
                    if (!isValidField(field)) {
                        throw new IllegalArgumentException("Invalid field: " + field);
                    }
                    
                    complexCond.put("field", field);
                    complexCond.put("operator", operator);
                    complexCond.put("value", value);
                    
                    // Optional condition type
                    if (cond.has("type")) {
                        String type = cond.get("type").asText();
                        if (!isValidConditionType(type)) {
                            throw new IllegalArgumentException("Invalid condition type: " + type);
                        }
                        complexCond.put("type", type);
                    }
                    
                    complexConditions.add(complexCond);
                }
                condition.put("complexConditions", complexConditions);
            }
            
            return condition;
            
        } catch (Exception e) {
            throw new RuntimeException("Error parsing condition JSON: " + e.getMessage(), e);
        }
    }
    
    private boolean isValidField(String field) {
        // Validate field name using regex
        String pattern = "^[a-zA-Z0-9._-]+$";
        if (field == null || field.trim().isEmpty()) {
            throw new IllegalArgumentException("Field name cannot be null or empty");
        }
        if (!field.matches(pattern)) {
            throw new IllegalArgumentException("Invalid field name format: " + field);
        }
        return true;
    }
    
    private boolean isValidConditionType(String type) {
        // Validate condition type
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Condition type cannot be null or empty");
        }
        String upperType = type.toUpperCase();
        if (!Arrays.asList("AND", "OR", "NOT", "GROUP", "SUBGROUP").contains(upperType)) {
            throw new IllegalArgumentException("Invalid condition type: " + type + ". Must be one of: AND, OR, NOT, GROUP, SUBGROUP");
        }
        return true;
    }
    
    private boolean isValidOperator(String operator) {
        // Validate operators with more options
        if (operator == null || operator.trim().isEmpty()) {
            throw new IllegalArgumentException("Operator cannot be null or empty");
        }
        String upperOperator = operator.toUpperCase();
        if (!Arrays.asList(
            "=", "!=", ">", ">=", "<", "<=",
            "LIKE", "IN", "NOT_IN",
            "BETWEEN", "NOT_BETWEEN",
            "EXISTS", "NOT_EXISTS",
            "IS_NULL", "IS_NOT_NULL",
            "STARTS_WITH", "ENDS_WITH",
            "CONTAINS", "NOT_CONTAINS"
        ).contains(upperOperator)) {
            throw new IllegalArgumentException("Invalid operator: " + operator + ". Must be one of: =, !=, >, >=, <, <=, LIKE, IN, NOT_IN, BETWEEN, NOT_BETWEEN, EXISTS, NOT_EXISTS, IS_NULL, IS_NOT_NULL, STARTS_WITH, ENDS_WITH, CONTAINS, NOT_CONTAINS");
        }
        return true;
    }
    
    private boolean isValidAggregation(String aggregation) {
        // Validate aggregation types
        if (aggregation == null || aggregation.trim().isEmpty()) {
            throw new IllegalArgumentException("Aggregation type cannot be null or empty");
        }
        String upperAggregation = aggregation.toUpperCase();
        if (!Arrays.asList(
            "COUNT", "SUM", "AVG",
            "MIN", "MAX", "DISTINCT",
            "GROUP_BY", "ORDER_BY"
        ).contains(upperAggregation)) {
            throw new IllegalArgumentException("Invalid aggregation type: " + aggregation + ". Must be one of: COUNT, SUM, AVG, MIN, MAX, DISTINCT, GROUP_BY, ORDER_BY");
        }
        return true;
    }
    
    private boolean isValidMetric(String metric) {
        // Validate metric types
        if (metric == null || metric.trim().isEmpty()) {
            throw new IllegalArgumentException("Metric type cannot be null or empty");
        }
        String upperMetric = metric.toUpperCase();
        if (!Arrays.asList(
            "ALERT_COUNT", "ALERT_RATE",
            "RESPONSE_TIME", "RESOLUTION_TIME",
            "ESCALATION_COUNT", "NOTIFICATION_COUNT",
            "SUCCESS_RATE", "FAILURE_RATE"
        ).contains(upperMetric)) {
            throw new IllegalArgumentException("Invalid metric type: " + metric + ". Must be one of: ALERT_COUNT, ALERT_RATE, RESPONSE_TIME, RESOLUTION_TIME, ESCALATION_COUNT, NOTIFICATION_COUNT, SUCCESS_RATE, FAILURE_RATE");
        }
        return true;
    }
    
    private boolean isValidThreshold(String threshold) {
        // Validate threshold format
        if (threshold == null || threshold.trim().isEmpty()) {
            throw new IllegalArgumentException("Threshold cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(threshold);
            if (value < 0) {
                throw new IllegalArgumentException("Threshold must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid threshold format: " + threshold + ". Must be a valid number");
        }
    }
    
    private boolean isValidPattern(String pattern) {
        // Validate regex pattern
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        try {
            Pattern.compile(pattern);
            return true;
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Invalid regex pattern: " + pattern + ". Error: " + e.getMessage());
        }
    }
    
    private boolean isValidGeoLocation(String location) {
        // Validate geo location format (latitude,longitude)
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Geo location cannot be null or empty");
        }
        try {
            String[] parts = location.split(",");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid geo location format: " + location + ". Must be in format: latitude,longitude");
            }
            double latitude = Double.parseDouble(parts[0]);
            double longitude = Double.parseDouble(parts[1]);
            if (latitude < -90 || latitude > 90) {
                throw new IllegalArgumentException("Invalid latitude: " + latitude + ". Must be between -90 and 90");
            }
            if (longitude < -180 || longitude > 180) {
                throw new IllegalArgumentException("Invalid longitude: " + longitude + ". Must be between -180 and 180");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid geo location format: " + location + ". Coordinates must be valid numbers");
        }
    }
    
    private boolean isValidIpRange(String ipRange) {
        // Validate IP range format (start-end)
        if (ipRange == null || ipRange.trim().isEmpty()) {
            throw new IllegalArgumentException("IP range cannot be null or empty");
        }
        try {
            String[] parts = ipRange.split("-");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid IP range format: " + ipRange + ". Must be in format: start-end");
            }
            InetAddress start = InetAddress.getByName(parts[0]);
            InetAddress end = InetAddress.getByName(parts[1]);
            if (!start.getHostAddress().equals(parts[0]) || !end.getHostAddress().equals(parts[1])) {
                throw new IllegalArgumentException("Invalid IP addresses in range: " + ipRange);
            }
            return true;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid IP range format: " + ipRange + ". Error: " + e.getMessage());
        }
    }
    
    private boolean isValidPortRange(String portRange) {
        // Validate port range format (start-end)
        if (portRange == null || portRange.trim().isEmpty()) {
            throw new IllegalArgumentException("Port range cannot be null or empty");
        }
        try {
            String[] parts = portRange.split("-");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid port range format: " + portRange + ". Must be in format: start-end");
            }
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            if (start < 0 || start > 65535) {
                throw new IllegalArgumentException("Invalid start port: " + start + ". Must be between 0 and 65535");
            }
            if (end < 0 || end > 65535) {
                throw new IllegalArgumentException("Invalid end port: " + end + ". Must be between 0 and 65535");
            }
            if (start > end) {
                throw new IllegalArgumentException("Start port must be less than or equal to end port in range: " + portRange);
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port range format: " + portRange + ". Ports must be valid numbers");
        }
    }
    
    private boolean isValidTimeWindow(String timeWindow) {
        // Validate time window format (e.g., "1h", "24h", "7d")
        if (timeWindow == null || timeWindow.trim().isEmpty()) {
            throw new IllegalArgumentException("Time window cannot be null or empty");
        }
        try {
            if (timeWindow.length() < 2) {
                throw new IllegalArgumentException("Invalid time window format: " + timeWindow);
            }
            String unit = timeWindow.substring(timeWindow.length() - 1).toLowerCase();
            int value = Integer.parseInt(timeWindow.substring(0, timeWindow.length() - 1));
            if (value <= 0) {
                throw new IllegalArgumentException("Time window value must be positive: " + timeWindow);
            }
            if (!Arrays.asList("s", "m", "h", "d", "w").contains(unit)) {
                throw new IllegalArgumentException("Invalid time unit in window: " + unit + ". Must be one of: s, m, h, d, w");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid time window format: " + timeWindow + ". Must be in format: number+unit (e.g., 1h, 24h, 7d)");
        }
    }
    
    private boolean isValidAlertType(String type) {
        // Validate alert types
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert type cannot be null or empty");
        }
        String upperType = type.toUpperCase();
        if (!Arrays.asList(
            "SECURITY", "COMPLIANCE",
            "PERFORMANCE", "AVAILABILITY",
            "ANOMALY", "THRESHOLD",
            "CUSTOM"
        ).contains(upperType)) {
            throw new IllegalArgumentException("Invalid alert type: " + type + ". Must be one of: SECURITY, COMPLIANCE, PERFORMANCE, AVAILABILITY, ANOMALY, THRESHOLD, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidActionType(String type) {
        // Validate action types
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Action type cannot be null or empty");
        }
        String upperType = type.toUpperCase();
        if (!Arrays.asList(
            "BLOCK", "ISOLATE",
            "MONITOR", "ANALYZE",
            "REPORT", "CUSTOM"
        ).contains(upperType)) {
            throw new IllegalArgumentException("Invalid action type: " + type + ". Must be one of: BLOCK, ISOLATE, MONITOR, ANALYZE, REPORT, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidNotificationChannel(String channel) {
        // Validate notification channels
        if (channel == null || channel.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification channel cannot be null or empty");
        }
        String upperChannel = channel.toUpperCase();
        if (!Arrays.asList(
            "EMAIL", "SMS",
            "SLACK", "WEBHOOK",
            "PUSH", "IN_APP"
        ).contains(upperChannel)) {
            throw new IllegalArgumentException("Invalid notification channel: " + channel + ". Must be one of: EMAIL, SMS, SLACK, WEBHOOK, PUSH, IN_APP");
        }
        return true;
    }
    
    private boolean isValidAlertSource(String source) {
        // Validate alert sources
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert source cannot be null or empty");
        }
        String upperSource = source.toUpperCase();
        if (!Arrays.asList(
            "SIEM", "IDS",
            "IPS", "FW",
            "WAF", "AV",
            "EDR", "MDR",
            "CUSTOM"
        ).contains(upperSource)) {
            throw new IllegalArgumentException("Invalid alert source: " + source + ". Must be one of: SIEM, IDS, IPS, FW, WAF, AV, EDR, MDR, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertTarget(String target) {
        // Validate alert targets
        if (target == null || target.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert target cannot be null or empty");
        }
        String upperTarget = target.toUpperCase();
        if (!Arrays.asList(
            "SYSTEM", "NETWORK",
            "USER", "APPLICATION",
            "DATABASE", "STORAGE",
            "CUSTOM"
        ).contains(upperTarget)) {
            throw new IllegalArgumentException("Invalid alert target: " + target + ". Must be one of: SYSTEM, NETWORK, USER, APPLICATION, DATABASE, STORAGE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertContext(String context) {
        // Validate alert contexts
        if (context == null || context.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert context cannot be null or empty");
        }
        String upperContext = context.toUpperCase();
        if (!Arrays.asList(
            "AUTHENTICATION", "AUTHORIZATION",
            "DATA_ACCESS", "DATA_MODIFICATION",
            "SYSTEM_ACCESS", "SYSTEM_OPERATION",
            "NETWORK_ACCESS", "NETWORK_OPERATION",
            "CUSTOM"
        ).contains(upperContext)) {
            throw new IllegalArgumentException("Invalid alert context: " + context + ". Must be one of: AUTHENTICATION, AUTHORIZATION, DATA_ACCESS, DATA_MODIFICATION, SYSTEM_ACCESS, SYSTEM_OPERATION, NETWORK_ACCESS, NETWORK_OPERATION, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertPriority(String priority) {
        // Validate alert priorities
        if (priority == null || priority.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert priority cannot be null or empty");
        }
        String upperPriority = priority.toUpperCase();
        if (!Arrays.asList(
            "CRITICAL", "HIGH",
            "MEDIUM", "LOW",
            "INFO", "CUSTOM"
        ).contains(upperPriority)) {
            throw new IllegalArgumentException("Invalid alert priority: " + priority + ". Must be one of: CRITICAL, HIGH, MEDIUM, LOW, INFO, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertSeverity(String severity) {
        // Validate alert severities
        if (severity == null || severity.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert severity cannot be null or empty");
        }
        String upperSeverity = severity.toUpperCase();
        if (!Arrays.asList(
            "CRITICAL", "HIGH",
            "MEDIUM", "LOW",
            "INFO", "WARNING",
            "ERROR", "CUSTOM"
        ).contains(upperSeverity)) {
            throw new IllegalArgumentException("Invalid alert severity: " + severity + ". Must be one of: CRITICAL, HIGH, MEDIUM, LOW, INFO, WARNING, ERROR, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertStatus(String status) {
        // Validate alert statuses
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert status cannot be null or empty");
        }
        String upperStatus = status.toUpperCase();
        if (!Arrays.asList(
            "NEW", "OPEN",
            "IN_PROGRESS", "RESOLVED",
            "CLOSED", "ESCALATED",
            "ACKNOWLEDGED", "CUSTOM"
        ).contains(upperStatus)) {
            throw new IllegalArgumentException("Invalid alert status: " + status + ". Must be one of: NEW, OPEN, IN_PROGRESS, RESOLVED, CLOSED, ESCALATED, ACKNOWLEDGED, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertCategory(String category) {
        // Validate alert categories
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert category cannot be null or empty");
        }
        String upperCategory = category.toUpperCase();
        if (!Arrays.asList(
            "SECURITY", "COMPLIANCE",
            "PERFORMANCE", "AVAILABILITY",
            "FUNCTIONAL", "SYSTEM",
            "NETWORK", "APPLICATION",
            "DATABASE", "STORAGE",
            "CUSTOM"
        ).contains(upperCategory)) {
            throw new IllegalArgumentException("Invalid alert category: " + category + ". Must be one of: SECURITY, COMPLIANCE, PERFORMANCE, AVAILABILITY, FUNCTIONAL, SYSTEM, NETWORK, APPLICATION, DATABASE, STORAGE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertSubcategory(String subcategory) {
        // Validate alert subcategories
        if (subcategory == null || subcategory.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert subcategory cannot be null or empty");
        }
        String upperSubcategory = subcategory.toUpperCase();
        if (!Arrays.asList(
            "AUTHENTICATION", "AUTHORIZATION",
            "DATA_ACCESS", "DATA_INTEGRITY",
            "SYSTEM_ACCESS", "SYSTEM_INTEGRITY",
            "NETWORK_ACCESS", "NETWORK_INTEGRITY",
            "APPLICATION_ACCESS", "APPLICATION_INTEGRITY",
            "DATABASE_ACCESS", "DATABASE_INTEGRITY",
            "STORAGE_ACCESS", "STORAGE_INTEGRITY",
            "CUSTOM"
        ).contains(upperSubcategory)) {
            throw new IllegalArgumentException("Invalid alert subcategory: " + subcategory + ". Must be one of: AUTHENTICATION, AUTHORIZATION, DATA_ACCESS, DATA_INTEGRITY, SYSTEM_ACCESS, SYSTEM_INTEGRITY, NETWORK_ACCESS, NETWORK_INTEGRITY, APPLICATION_ACCESS, APPLICATION_INTEGRITY, DATABASE_ACCESS, DATABASE_INTEGRITY, STORAGE_ACCESS, STORAGE_INTEGRITY, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertImpact(String impact) {
        // Validate alert impacts
        if (impact == null || impact.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert impact cannot be null or empty");
        }
        String upperImpact = impact.toUpperCase();
        if (!Arrays.asList(
            "HIGH", "MEDIUM",
            "LOW", "NONE",
            "CUSTOM"
        ).contains(upperImpact)) {
            throw new IllegalArgumentException("Invalid alert impact: " + impact + ". Must be one of: HIGH, MEDIUM, LOW, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertLikelihood(String likelihood) {
        // Validate alert likelihoods
        if (likelihood == null || likelihood.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert likelihood cannot be null or empty");
        }
        String upperLikelihood = likelihood.toUpperCase();
        if (!Arrays.asList(
            "HIGH", "MEDIUM",
            "LOW", "VERY_LOW",
            "CUSTOM"
        ).contains(upperLikelihood)) {
            throw new IllegalArgumentException("Invalid alert likelihood: " + likelihood + ". Must be one of: HIGH, MEDIUM, LOW, VERY_LOW, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertRiskLevel(String riskLevel) {
        // Validate alert risk levels
        if (riskLevel == null || riskLevel.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert risk level cannot be null or empty");
        }
        String upperRiskLevel = riskLevel.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "VERY_LOW", "NONE",
            "CUSTOM"
        ).contains(upperRiskLevel)) {
            throw new IllegalArgumentException("Invalid alert risk level: " + riskLevel + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, VERY_LOW, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertConfidenceLevel(String confidence) {
        // Validate alert confidence levels
        if (confidence == null || confidence.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert confidence level cannot be null or empty");
        }
        String upperConfidence = confidence.toUpperCase();
        if (!Arrays.asList(
            "HIGH", "MEDIUM",
            "LOW", "VERY_LOW",
            "UNKNOWN", "CUSTOM"
        ).contains(upperConfidence)) {
            throw new IllegalArgumentException("Invalid alert confidence level: " + confidence + ". Must be one of: HIGH, MEDIUM, LOW, VERY_LOW, UNKNOWN, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertUrgency(String urgency) {
        // Validate alert urgencies
        if (urgency == null || urgency.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert urgency cannot be null or empty");
        }
        String upperUrgency = urgency.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "VERY_LOW", "NONE",
            "CUSTOM"
        ).contains(upperUrgency)) {
            throw new IllegalArgumentException("Invalid alert urgency: " + urgency + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, VERY_LOW, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertFrequency(String frequency) {
        // Validate alert frequency
        if (frequency == null || frequency.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert frequency cannot be null or empty");
        }
        try {
            int occurrences = Integer.parseInt(frequency);
            if (occurrences < 0) {
                throw new IllegalArgumentException("Alert frequency must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert frequency: " + frequency + ". Must be a valid number of occurrences");
        }
    }
    
    private boolean isValidAlertInterval(String interval) {
        // Validate alert interval
        if (interval == null || interval.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert interval cannot be null or empty");
        }
        try {
            int minutes = Integer.parseInt(interval);
            if (minutes < 0) {
                throw new IllegalArgumentException("Alert interval must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert interval: " + interval + ". Must be a valid number of minutes");
        }
    }
    
    private boolean isValidAlertCorrelation(String correlation) {
        // Validate alert correlation
        if (correlation == null || correlation.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert correlation cannot be null or empty");
        }
        try {
            double score = Double.parseDouble(correlation);
            if (score < 0 || score > 1) {
                throw new IllegalArgumentException("Alert correlation must be between 0 and 1");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert correlation: " + correlation + ". Must be a valid number between 0 and 1");
        }
    }
    
    private boolean isValidAlertPattern(String pattern) {
        // Validate alert pattern
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert pattern cannot be null or empty");
        }
        try {
            Pattern.compile(pattern);
            return true;
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Invalid alert pattern: " + pattern + ". Error: " + e.getMessage());
        }
    }
    
    private boolean isValidAlertThreshold(String threshold) {
        // Validate alert threshold
        if (threshold == null || threshold.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert threshold cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(threshold);
            if (value < 0) {
                throw new IllegalArgumentException("Alert threshold must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert threshold: " + threshold + ". Must be a valid number");
        }
    }
    
    private boolean isValidAlertTrend(String trend) {
        // Validate alert trend
        if (trend == null || trend.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert trend cannot be null or empty");
        }
        String upperTrend = trend.toUpperCase();
        if (!Arrays.asList(
            "UPWARD", "DOWNWARD",
            "STABLE", "VOLATILE",
            "SPIKING", "DROPPING",
            "CUSTOM"
        ).contains(upperTrend)) {
            throw new IllegalArgumentException("Invalid alert trend: " + trend + ". Must be one of: UPWARD, DOWNWARD, STABLE, VOLATILE, SPIKING, DROPPING, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertAnomalyType(String type) {
        // Validate alert anomaly types
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert anomaly type cannot be null or empty");
        }
        String upperType = type.toUpperCase();
        if (!Arrays.asList(
            "OUTLIER", "SPIKE",
            "DROPOUT", "SEASONAL",
            "TREND", "PATTERN",
            "CUSTOM"
        ).contains(upperType)) {
            throw new IllegalArgumentException("Invalid alert anomaly type: " + type + ". Must be one of: OUTLIER, SPIKE, DROPOUT, SEASONAL, TREND, PATTERN, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertAnomalyScore(String score) {
        // Validate alert anomaly score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert anomaly score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert anomaly score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert anomaly score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertAnomalyWindow(String window) {
        // Validate alert anomaly window
        if (window == null || window.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert anomaly window cannot be null or empty");
        }
        try {
            int minutes = Integer.parseInt(window);
            if (minutes < 0) {
                throw new IllegalArgumentException("Alert anomaly window must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert anomaly window: " + window + ". Must be a valid number of minutes");
        }
    }
    
    private boolean isValidAlertAnomalyThreshold(String threshold) {
        // Validate alert anomaly threshold
        if (threshold == null || threshold.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert anomaly threshold cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(threshold);
            if (value < 0) {
                throw new IllegalArgumentException("Alert anomaly threshold must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert anomaly threshold: " + threshold + ". Must be a valid number");
        }
    }
    
    private boolean isValidAlertAnomalyPattern(String pattern) {
        // Validate alert anomaly pattern
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert anomaly pattern cannot be null or empty");
        }
        try {
            Pattern.compile(pattern);
            return true;
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Invalid alert anomaly pattern: " + pattern + ". Error: " + e.getMessage());
        }
    }
    
    private boolean isValidAlertAnomalyTrend(String trend) {
        // Validate alert anomaly trend
        if (trend == null || trend.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert anomaly trend cannot be null or empty");
        }
        String upperTrend = trend.toUpperCase();
        if (!Arrays.asList(
            "UPWARD", "DOWNWARD",
            "STABLE", "VOLATILE",
            "SPIKING", "DROPPING",
            "CUSTOM"
        ).contains(upperTrend)) {
            throw new IllegalArgumentException("Invalid alert anomaly trend: " + trend + ". Must be one of: UPWARD, DOWNWARD, STABLE, VOLATILE, SPIKING, DROPPING, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertSeverityLevel(String level) {
        // Validate alert severity levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert severity level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "CRITICAL",
            "HIGH", "MEDIUM",
            "LOW", "INFO",
            "WARNING", "ERROR",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert severity level: " + level + ". Must be one of: EXTREME, CRITICAL, HIGH, MEDIUM, LOW, INFO, WARNING, ERROR, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertPriorityLevel(String level) {
        // Validate alert priority levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert priority level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "CRITICAL",
            "HIGH", "MEDIUM",
            "LOW", "INFO",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert priority level: " + level + ". Must be one of: EXTREME, CRITICAL, HIGH, MEDIUM, LOW, INFO, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertImpactLevel(String level) {
        // Validate alert impact levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert impact level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "MINOR", "NONE",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert impact level: " + level + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, MINOR, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertLikelihoodLevel(String level) {
        // Validate alert likelihood levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert likelihood level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "VERY_LOW", "NONE",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert likelihood level: " + level + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, VERY_LOW, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertRiskLevel(String level) {
        // Validate alert risk levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert risk level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "VERY_LOW", "NONE",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert risk level: " + level + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, VERY_LOW, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertConfidenceLevel(String level) {
        // Validate alert confidence levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert confidence level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "VERY_LOW", "UNKNOWN",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert confidence level: " + level + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, VERY_LOW, UNKNOWN, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertUrgencyLevel(String level) {
        // Validate alert urgency levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert urgency level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "VERY_LOW", "NONE",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert urgency level: " + level + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, VERY_LOW, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertCriticalityLevel(String level) {
        // Validate alert criticality levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert criticality level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "CRITICAL",
            "HIGH", "MEDIUM",
            "LOW", "MINOR",
            "NONE", "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert criticality level: " + level + ". Must be one of: EXTREME, CRITICAL, HIGH, MEDIUM, LOW, MINOR, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertImportanceLevel(String level) {
        // Validate alert importance levels
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert importance level cannot be null or empty");
        }
        String upperLevel = level.toUpperCase();
        if (!Arrays.asList(
            "EXTREME", "HIGH",
            "MEDIUM", "LOW",
            "MINOR", "NONE",
            "CUSTOM"
        ).contains(upperLevel)) {
            throw new IllegalArgumentException("Invalid alert importance level: " + level + ". Must be one of: EXTREME, HIGH, MEDIUM, LOW, MINOR, NONE, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertSeverityScore(String score) {
        // Validate alert severity score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert severity score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert severity score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert severity score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertPriorityScore(String score) {
        // Validate alert priority score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert priority score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert priority score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert priority score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertImpactScore(String score) {
        // Validate alert impact score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert impact score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert impact score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert impact score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertLikelihoodScore(String score) {
        // Validate alert likelihood score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert likelihood score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert likelihood score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert likelihood score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertRiskScore(String score) {
        // Validate alert risk score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert risk score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert risk score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert risk score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertConfidenceScore(String score) {
        // Validate alert confidence score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert confidence score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert confidence score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert confidence score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertUrgencyScore(String score) {
        // Validate alert urgency score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert urgency score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert urgency score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert urgency score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertCriticalityScore(String score) {
        // Validate alert criticality score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert criticality score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert criticality score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert criticality score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertImportanceScore(String score) {
        // Validate alert importance score
        if (score == null || score.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert importance score cannot be null or empty");
        }
        try {
            double value = Double.parseDouble(score);
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("Alert importance score must be between 0 and 100");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert importance score: " + score + ". Must be a valid number between 0 and 100");
        }
    }
    
    private boolean isValidAlertFrequencyType(String type) {
        // Validate alert frequency type
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert frequency type cannot be null or empty");
        }
        String upperType = type.toUpperCase();
        if (!Arrays.asList(
            "HOURLY", "DAILY",
            "WEEKLY", "MONTHLY",
            "YEARLY", "CUSTOM"
        ).contains(upperType)) {
            throw new IllegalArgumentException("Invalid alert frequency type: " + type + ". Must be one of: HOURLY, DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertFrequencyValue(String value) {
        // Validate alert frequency value
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert frequency value cannot be null or empty");
        }
        try {
            int minutes = Integer.parseInt(value);
            if (minutes < 0) {
                throw new IllegalArgumentException("Alert frequency value must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert frequency value: " + value + ". Must be a valid number of minutes");
        }
    }
    
    private boolean isValidAlertRecurrenceType(String type) {
        // Validate alert recurrence type
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence type cannot be null or empty");
        }
        String upperType = type.toUpperCase();
        if (!Arrays.asList(
            "DAILY", "WEEKLY",
            "MONTHLY", "YEARLY",
            "CUSTOM"
        ).contains(upperType)) {
            throw new IllegalArgumentException("Invalid alert recurrence type: " + type + ". Must be one of: DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM");
        }
        return true;
    }
    
    private boolean isValidAlertRecurrenceValue(String value) {
        // Validate alert recurrence value
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence value cannot be null or empty");
        }
        try {
            int count = Integer.parseInt(value);
            if (count < 0) {
                throw new IllegalArgumentException("Alert recurrence value must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert recurrence value: " + value + ". Must be a valid number");
        }
    }
    
    private boolean isValidAlertRecurrenceDays(String days) {
        // Validate alert recurrence days
        if (days == null || days.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence days cannot be null or empty");
        }
        String[] dayList = days.split(",");
        for (String day : dayList) {
            String upperDay = day.trim().toUpperCase();
            if (!Arrays.asList(
                "MON", "TUE", "WED", "THU",
                "FRI", "SAT", "SUN"
            ).contains(upperDay)) {
                throw new IllegalArgumentException("Invalid day in recurrence: " + day + ". Must be one of: MON, TUE, WED, THU, FRI, SAT, SUN");
            }
        }
        return true;
    }
    
    private boolean isValidAlertRecurrenceMonths(String months) {
        // Validate alert recurrence months
        if (months == null || months.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence months cannot be null or empty");
        }
        String[] monthList = months.split(",");
        for (String month : monthList) {
            String upperMonth = month.trim().toUpperCase();
            if (!Arrays.asList(
                "JAN", "FEB", "MAR", "APR",
                "MAY", "JUN", "JUL", "AUG",
                "SEP", "OCT", "NOV", "DEC"
            ).contains(upperMonth)) {
                throw new IllegalArgumentException("Invalid month in recurrence: " + month + ". Must be one of: JAN, FEB, MAR, APR, MAY, JUN, JUL, AUG, SEP, OCT, NOV, DEC");
            }
        }
        return true;
    }
    
    private boolean isValidAlertRecurrenceWeeks(String weeks) {
        // Validate alert recurrence weeks
        if (weeks == null || weeks.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence weeks cannot be null or empty");
        }
        String[] weekList = weeks.split(",");
        for (String week : weekList) {
            String upperWeek = week.trim().toUpperCase();
            if (!Arrays.asList(
                "FIRST", "SECOND", "THIRD", "FOURTH",
                "LAST"
            ).contains(upperWeek)) {
                throw new IllegalArgumentException("Invalid week in recurrence: " + week + ". Must be one of: FIRST, SECOND, THIRD, FOURTH, LAST");
            }
        }
        return true;
    }
    
    private boolean isValidAlertRecurrencePattern(String pattern) {
        // Validate alert recurrence pattern
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence pattern cannot be null or empty");
        }
        try {
            Pattern.compile(pattern);
            return true;
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Invalid alert recurrence pattern: " + pattern + ". Error: " + e.getMessage());
        }
    }
    
    private boolean isValidAlertRecurrenceStartDate(String date) {
        // Validate alert recurrence start date
        if (date == null || date.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence start date cannot be null or empty");
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;
            LocalDate.parse(date, formatter);
            return true;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid alert recurrence start date: " + date + ". Must be in ISO format (YYYY-MM-DD)");
        }
    }
    
    private boolean isValidAlertRecurrenceEndDate(String date) {
        // Validate alert recurrence end date
        if (date == null || date.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence end date cannot be null or empty");
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;
            LocalDate.parse(date, formatter);
            return true;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid alert recurrence end date: " + date + ". Must be in ISO format (YYYY-MM-DD)");
        }
    }
    
    private boolean isValidAlertRecurrenceOccurrenceLimit(String limit) {
        // Validate alert recurrence occurrence limit
        if (limit == null || limit.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence occurrence limit cannot be null or empty");
        }
        try {
            int count = Integer.parseInt(limit);
            if (count < 0) {
                throw new IllegalArgumentException("Alert recurrence occurrence limit must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert recurrence occurrence limit: " + limit + ". Must be a valid number");
        }
    }
    
    private boolean isValidAlertRecurrenceTime(String time) {
        // Validate alert recurrence time
        if (time == null || time.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence time cannot be null or empty");
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_TIME;
            LocalTime.parse(time, formatter);
            return true;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid alert recurrence time: " + time + ". Must be in ISO format (HH:mm:ss)");
        }
    }
    
    private boolean isValidAlertRecurrenceTimeZone(String zone) {
        // Validate alert recurrence time zone
        if (zone == null || zone.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence time zone cannot be null or empty");
        }
        try {
            ZoneId.of(zone);
            return true;
        } catch (ZoneRulesException | DateTimeException e) {
            throw new IllegalArgumentException("Invalid alert recurrence time zone: " + zone + ". Must be a valid IANA time zone ID");
        }
    }
    
    private boolean isValidAlertRecurrenceDayOfWeek(String day) {
        // Validate alert recurrence day of week
        if (day == null || day.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence day of week cannot be null or empty");
        }
        String upperDay = day.toUpperCase();
        if (!Arrays.asList(
            "MONDAY", "TUESDAY",
            "WEDNESDAY", "THURSDAY",
            "FRIDAY", "SATURDAY",
            "SUNDAY"
        ).contains(upperDay)) {
            throw new IllegalArgumentException("Invalid alert recurrence day of week: " + day + ". Must be one of: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY");
        }
        return true;
    }
    
    private boolean isValidAlertRecurrenceDayOfMonth(String day) {
        // Validate alert recurrence day of month
        if (day == null || day.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence day of month cannot be null or empty");
        }
        try {
            int dayOfMonth = Integer.parseInt(day);
            if (dayOfMonth < 1 || dayOfMonth > 31) {
                throw new IllegalArgumentException("Alert recurrence day of month must be between 1 and 31");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert recurrence day of month: " + day + ". Must be a valid number between 1 and 31");
        }
    }
    
    private boolean isValidAlertRecurrenceWeekOfMonth(String week) {
        // Validate alert recurrence week of month
        if (week == null || week.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert recurrence week of month cannot be null or empty");
        }
        String upperWeek = week.toUpperCase();
        if (!Arrays.asList(
            "FIRST", "SECOND",
            "THIRD", "FOURTH",
            "LAST"
        ).contains(upperWeek)) {
            throw new IllegalArgumentException("Invalid alert recurrence week of month: " + week + ". Must be one of: FIRST, SECOND, THIRD, FOURTH, LAST");
        }
        return true;
    }
    
    private boolean isValidAlertResolutionTime(String time) {
        // Validate alert resolution time
        if (time == null || time.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert resolution time cannot be null or empty");
        }
        try {
            int minutes = Integer.parseInt(time);
            if (minutes < 0) {
                throw new IllegalArgumentException("Alert resolution time must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert resolution time: " + time + ". Must be a valid number of minutes");
        }
    }
    
    private boolean isValidAlertResponseTime(String time) {
        // Validate alert response time
        if (time == null || time.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert response time cannot be null or empty");
        }
        try {
            int minutes = Integer.parseInt(time);
            if (minutes < 0) {
                throw new IllegalArgumentException("Alert response time must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert response time: " + time + ". Must be a valid number of minutes");
        }
    }
    
    private boolean isValidAlertEscalationTime(String time) {
        // Validate alert escalation time
        if (time == null || time.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert escalation time cannot be null or empty");
        }
        try {
            int minutes = Integer.parseInt(time);
            if (minutes < 0) {
                throw new IllegalArgumentException("Alert escalation time must be a non-negative number");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid alert escalation time: " + time + ". Must be a valid number of minutes");
        }
    }
    
    private boolean isValidAggregation(String aggregation) {
        // Validate aggregation types
        return Arrays.asList(
            "COUNT", "SUM", "AVG",
            "MIN", "MAX", "DISTINCT",
            "GROUP_BY", "ORDER_BY"
        ).contains(aggregation.toUpperCase());
    }
    
    private boolean isValidMetric(String metric) {
        // Validate metric types
        return Arrays.asList(
            "ALERT_COUNT", "ALERT_RATE",
            "RESPONSE_TIME", "RESOLUTION_TIME",
            "ESCALATION_COUNT", "NOTIFICATION_COUNT",
            "SUCCESS_RATE", "FAILURE_RATE"
        ).contains(metric.toUpperCase());
    }
    
    private boolean isValidThreshold(String threshold) {
        // Validate threshold format
        try {
            Double.parseDouble(threshold);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isValidPattern(String pattern) {
        // Validate regex pattern
        try {
            Pattern.compile(pattern);
            return true;
        } catch (PatternSyntaxException e) {
            return false;
        }
    }
    
    private boolean isValidGeoLocation(String location) {
        // Validate geo location format
        try {
            String[] parts = location.split(",");
            if (parts.length != 2) {
                return false;
            }
            Double.parseDouble(parts[0]);
            Double.parseDouble(parts[1]);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isValidIpRange(String ipRange) {
        // Validate IP range format
        try {
            String[] parts = ipRange.split("-");
            if (parts.length != 2) {
                return false;
            }
            InetAddress.getByName(parts[0]);
            InetAddress.getByName(parts[1]);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isValidPortRange(String portRange) {
        // Validate port range format
        try {
            String[] parts = portRange.split("-");
            if (parts.length != 2) {
                return false;
            }
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            return start >= 0 && start <= 65535 && end >= 0 && end <= 65535 && start <= end;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isValidTimeWindow(String timeWindow) {
        // Validate time window format (e.g., "1h", "24h", "7d")
        try {
            String unit = timeWindow.substring(timeWindow.length() - 1);
            int value = Integer.parseInt(timeWindow.substring(0, timeWindow.length() - 1));
            return Arrays.asList("s", "m", "h", "d", "w").contains(unit.toLowerCase()) && value > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isValidAlertType(String type) {
        // Validate alert types
        return Arrays.asList(
            "SECURITY", "COMPLIANCE",
            "PERFORMANCE", "AVAILABILITY",
            "ANOMALY", "THRESHOLD",
            "CUSTOM"
        ).contains(type.toUpperCase());
    }
    
    private boolean isValidActionType(String type) {
        // Validate action types
        return Arrays.asList(
            "BLOCK", "ISOLATE",
            "MONITOR", "ANALYZE",
            "REPORT", "CUSTOM"
        ).contains(type.toUpperCase());
    }
    
    private boolean isValidNotificationChannel(String channel) {
        // Validate notification channels
        return Arrays.asList(
            "EMAIL", "SMS",
            "SLACK", "WEBHOOK",
            "PUSH", "IN_APP"
        ).contains(channel.toUpperCase());
    }
    
    private boolean isValidAlertSource(String source) {
        // Validate alert sources
        return Arrays.asList(
            "SIEM", "IDS",
            "IPS", "FW",
            "WAF", "AV",
            "EDR", "MDR",
            "CUSTOM"
        ).contains(source.toUpperCase());
    }
    
    private boolean isValidAlertTarget(String target) {
        // Validate alert targets
        return Arrays.asList(
            "SYSTEM", "NETWORK",
            "USER", "APPLICATION",
            "DATABASE", "STORAGE",
            "CUSTOM"
        ).contains(target.toUpperCase());
    }
    
    private boolean isValidAlertContext(String context) {
        // Validate alert contexts
        return Arrays.asList(
            "AUTHENTICATION", "AUTHORIZATION",
            "DATA_ACCESS", "DATA_MODIFICATION",
            "SYSTEM_ACCESS", "SYSTEM_OPERATION",
            "NETWORK_ACCESS", "NETWORK_OPERATION",
            "CUSTOM"
        ).contains(context.toUpperCase());
    }
            
            if (conditionNode.has("severity")) {
                String severity = conditionNode.get("severity").asText();
                if (!isValidSeverity(severity)) {
                    throw new IllegalArgumentException("Invalid severity: " + severity);
                }
                condition.put("severity", severity);
            }
            
            if (conditionNode.has("priority")) {
                String priority = conditionNode.get("priority").asText();
                if (!isValidPriority(priority)) {
                    throw new IllegalArgumentException("Invalid priority: " + priority);
                }
                condition.put("priority", priority);
            }
            
            if (conditionNode.has("status")) {
                String status = conditionNode.get("status").asText();
                if (!isValidStatus(status)) {
                    throw new IllegalArgumentException("Invalid status: " + status);
                }
                condition.put("status", status);
            }
            
            if (conditionNode.has("department")) {
                String department = conditionNode.get("department").asText();
                if (!isValidDepartment(department)) {
                    throw new IllegalArgumentException("Invalid department: " + department);
                }
                condition.put("department", department);
            }
            
            if (conditionNode.has("workflow")) {
                String workflow = conditionNode.get("workflow").asText();
                if (!isValidWorkflow(workflow)) {
                    throw new IllegalArgumentException("Invalid workflow: " + workflow);
                }
                condition.put("workflow", workflow);
            }
            
            // Parse time-based conditions with validation
            if (conditionNode.has("timeRange")) {
                JsonNode timeRange = conditionNode.get("timeRange");
                if (!timeRange.isObject()) {
                    throw new IllegalArgumentException("timeRange must be a JSON object");
                }
                
                OffsetDateTime startTime = null;
                OffsetDateTime endTime = null;
                
                if (timeRange.has("start")) {
                    startTime = OffsetDateTime.parse(timeRange.get("start").asText());
                    condition.put("startTime", startTime);
                }
                
                if (timeRange.has("end")) {
                    endTime = OffsetDateTime.parse(timeRange.get("end").asText());
                    condition.put("endTime", endTime);
                }
                
                if (startTime != null && endTime != null && startTime.isAfter(endTime)) {
                    throw new IllegalArgumentException("Start time cannot be after end time");
                }
            }
            
            // Parse custom conditions with validation
            if (conditionNode.has("customConditions")) {
                JsonNode custom = conditionNode.get("customConditions");
                if (!custom.isObject()) {
                    throw new IllegalArgumentException("customConditions must be a JSON object");
                }
                
                Iterator<Map.Entry<String, JsonNode>> fields = custom.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> field = fields.next();
                    String key = "custom." + field.getKey();
                    
                    // Validate custom condition key
                    if (!isValidCustomKey(key)) {
                        throw new IllegalArgumentException("Invalid custom condition key: " + key);
                    }
                    
                    condition.put(key, field.getValue().asText());
                }
            }
            
            // Parse complex conditions
            if (conditionNode.has("complexConditions")) {
                JsonNode complex = conditionNode.get("complexConditions");
                
                if (complex.isArray()) {
                    List<String> complexConditions = new ArrayList<>();
                    for (JsonNode cond : complex) {
                        if (!cond.isObject()) {
                            throw new IllegalArgumentException("Complex condition must be an object");
                        }
                        
                        String field = cond.get("field").asText();
                        String operator = cond.get("operator").asText();
                        String value = cond.get("value").asText();
                        
                        if (!isValidOperator(operator)) {
                            throw new IllegalArgumentException("Invalid operator: " + operator);
                        }
                        
                        complexConditions.add(String.format("%s %s '%s'", field, operator, value));
                    }
                    condition.put("complexConditions", complexConditions);
                }
            }
            
            return condition;
            
        } catch (Exception e) {
            throw new RuntimeException("Error parsing condition JSON: " + e.getMessage(), e);
        }
    }
    
    private boolean isValidCategory(String category) {
        // Implement category validation
        return category != null && !category.trim().isEmpty();
    }
    
    private boolean isValidSeverity(String severity) {
        // Implement severity validation
        return Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL").contains(severity.toUpperCase());
    }
    
    private boolean isValidPriority(String priority) {
        // Implement priority validation
        return Arrays.asList("LOW", "NORMAL", "HIGH", "URGENT").contains(priority.toUpperCase());
    }
    
    private boolean isValidStatus(String status) {
        // Implement status validation
        return Arrays.asList("NEW", "IN_PROGRESS", "RESOLVED", "CLOSED").contains(status.toUpperCase());
    }
    
    private boolean isValidDepartment(String department) {
        // Implement department validation
        return department != null && !department.trim().isEmpty();
    }
    
    private boolean isValidWorkflow(String workflow) {
        // Implement workflow validation
        return workflow != null && !workflow.trim().isEmpty();
    }
    
    private boolean isValidCustomKey(String key) {
        // Implement custom key validation
        return key != null && !key.trim().isEmpty() && key.startsWith("custom.");
    }
    
    private boolean isValidOperator(String operator) {
        // Implement operator validation
        return Arrays.asList("=", "!=", ">", ">=", "<", "<=", "LIKE", "IN").contains(operator);
    }
    }
    
    private List<AlertAutomationStep> createAutomationSteps(
        AlertAutomation automation,
        AlertHistory alert
    ) {
        try {
            // Parse automation steps from JSON
            List<AlertAutomationStep> steps = parseAutomationSteps(automation.getAutomationSteps());
            
            // Initialize steps with alert data
            for (AlertAutomationStep step : steps) {
                step.setAutomationId(automation.getId().toString());
                step.setDescription(step.getDescription() + " for alert: " + alert.getId());
                step.setDepartment(alert.getDetails().get("department"));
                step.setRole(alert.getDetails().get("role"));
                step.setActionType(alert.getDetails().get("actionType"));
            }
            
            return steps;
            
        } catch (Exception e) {
            throw new RuntimeException("Error creating automation steps: " + e.getMessage());
        }
    }
    
    private List<AlertAutomationStep> parseAutomationSteps(String stepsJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode stepsNode = mapper.readTree(stepsJson);
            
            List<AlertAutomationStep> steps = new ArrayList<>();
            
            if (stepsNode.isArray()) {
                for (JsonNode stepNode : stepsNode) {
                    AlertAutomationStep step = new AlertAutomationStep();
                    
                    // Parse step type
                    if (stepNode.has("type")) {
                        step.setType(stepNode.get("type").asText());
                    }
                    
                    // Parse step description
                    if (stepNode.has("description")) {
                        step.setDescription(stepNode.get("description").asText());
                    }
                    
                    // Parse notification type
                    if (stepNode.has("notificationType")) {
                        step.setNotificationType(stepNode.get("notificationType").asText());
                    }
                    
                    // Parse notification template
                    if (stepNode.has("notificationTemplate")) {
                        step.setNotificationTemplate(stepNode.get("notificationTemplate").asText());
                    }
                    
                    // Parse action data
                    if (stepNode.has("action")) {
                        step.setAction(stepNode.get("action").toString());
                    }
                    
                    // Parse conditions
                    if (stepNode.has("conditions")) {
                        step.setConditions(stepNode.get("conditions").toString());
                    }
                    
                    // Parse delay
                    if (stepNode.has("delaySeconds")) {
                        step.setDelaySeconds(stepNode.get("delaySeconds").asInt());
                    }
                    
                    // Parse retry settings
                    if (stepNode.has("retry")) {
                        JsonNode retryNode = stepNode.get("retry");
                        if (retryNode.has("maxAttempts")) {
                            step.setRetryMaxAttempts(retryNode.get("maxAttempts").asInt());
                        }
                        if (retryNode.has("delaySeconds")) {
                            step.setRetryDelaySeconds(retryNode.get("delaySeconds").asInt());
                        }
                    }
                    
                    steps.add(step);
                }
            }
            
            return steps;
            
        } catch (Exception e) {
            throw new RuntimeException("Error parsing automation steps JSON: " + e.getMessage(), e);
        }
    }
    
    private void processStep(
        AlertAutomationStep step,
        AlertHistory alert
    ) {
        try {
            // Get notification integration
            AlertNotificationIntegration integration = integrationRepository.findByNameAndStatus(
                step.getNotificationType(),
                "ACTIVE"
            ).orElse(null);
            
            if (integration == null) {
                throw new RuntimeException("No active integration found for type: " + step.getNotificationType());
            }
            
            // Get notification template
            NotificationTemplate template = templateService.getTemplateByName(step.getNotificationTemplate());
            
            // Process step based on type
            switch (step.getType()) {
                case "BLOCK":
                    processBlockStep(step, alert, integration, template);
                    break;
                case "ISOLATE":
                    processIsolateStep(step, alert, integration, template);
                    break;
                case "MONITOR":
                    processMonitorStep(step, alert, integration, template);
                    break;
                case "ANALYZE":
                    processAnalyzeStep(step, alert, integration, template);
                    break;
                case "REPORT":
                    processReportStep(step, alert, integration, template);
                    break;
                case "CUSTOM":
                    processCustomStep(step, alert, integration, template);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported step type: " + step.getType());
            }
            
        } catch (Exception e) {
            step.setStatus("FAILED");
            step.setDescription(step.getDescription() + " (" + e.getMessage() + ")");
            stepRepository.save(step);
        }
    }
    
    private void processBlockStep(
        AlertAutomationStep step,
        AlertHistory alert,
        AlertNotificationIntegration integration,
        NotificationTemplate template
    ) {
        try {
            // Get action data
            Map<String, Object> actionData = getActionData(step.getAction());
            
            // Get variables
            Map<String, Object> variables = getTemplateVariables(step, alert, actionData);
            
            // Render template
            String renderedTemplate = templateService.renderTemplate(template, variables);
            
            // Send notification
            sendNotification(integration, renderedTemplate);
            
            // Execute block action
            executeBlockAction(alert, actionData);
            
            // Update step status
            step.setStatus("COMPLETED");
            stepRepository.save(step);
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing block step: " + e.getMessage());
        }
    }
    
    private void processIsolateStep(
        AlertAutomationStep step,
        AlertHistory alert,
        AlertNotificationIntegration integration,
        NotificationTemplate template
    ) {
        try {
            // Get action data
            Map<String, Object> actionData = getActionData(step.getAction());
            
            // Get variables
            Map<String, Object> variables = getTemplateVariables(step, alert, actionData);
            
            // Render template
            String renderedTemplate = templateService.renderTemplate(template, variables);
            
            // Send notification
            sendNotification(integration, renderedTemplate);
            
            // Execute isolation action
            executeIsolation(alert, actionData);
            
            // Update step status
            step.setStatus("COMPLETED");
            stepRepository.save(step);
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing isolation step: " + e.getMessage());
        }
    }
    
    private void processMonitorStep(
        AlertAutomationStep step,
        AlertHistory alert,
        AlertNotificationIntegration integration,
        NotificationTemplate template
    ) {
        try {
            // Get action data
            Map<String, Object> actionData = getActionData(step.getAction());
            
            // Get variables
            Map<String, Object> variables = getTemplateVariables(step, alert, actionData);
            
            // Render template
            String renderedTemplate = templateService.renderTemplate(template, variables);
            
            // Send notification
            sendNotification(integration, renderedTemplate);
            
            // Execute monitoring action
            executeMonitoring(alert, actionData);
            
            // Update step status
            step.setStatus("COMPLETED");
            stepRepository.save(step);
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing monitoring step: " + e.getMessage());
        }
    }
    
    private void processAnalyzeStep(
        AlertAutomationStep step,
        AlertHistory alert,
        AlertNotificationIntegration integration,
        NotificationTemplate template
    ) {
        try {
            // Get action data
            Map<String, Object> actionData = getActionData(step.getAction());
            
            // Get variables
            Map<String, Object> variables = getTemplateVariables(step, alert, actionData);
            
            // Render template
            String renderedTemplate = templateService.renderTemplate(template, variables);
            
            // Send notification
            sendNotification(integration, renderedTemplate);
            
            // Execute analysis action
            executeAnalysis(alert, actionData);
            
            // Update step status
            step.setStatus("COMPLETED");
            stepRepository.save(step);
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing analysis step: " + e.getMessage());
        }
    }
    
    private void processReportStep(
        AlertAutomationStep step,
        AlertHistory alert,
        AlertNotificationIntegration integration,
        NotificationTemplate template
    ) {
        try {
            // Get action data
            Map<String, Object> actionData = getActionData(step.getAction());
            
            // Get variables
            Map<String, Object> variables = getTemplateVariables(step, alert, actionData);
            
            // Render template
            String renderedTemplate = templateService.renderTemplate(template, variables);
            
            // Send notification
            sendNotification(integration, renderedTemplate);
            
            // Execute reporting action
            executeReporting(alert, actionData);
            
            // Update step status
            step.setStatus("COMPLETED");
            stepRepository.save(step);
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing reporting step: " + e.getMessage());
        }
    }
    
    private void processCustomStep(
        AlertAutomationStep step,
        AlertHistory alert,
        AlertNotificationIntegration integration,
        NotificationTemplate template
    ) {
        try {
            // Get action data
            Map<String, Object> actionData = getActionData(step.getAction());
            
            // Get variables
            Map<String, Object> variables = getTemplateVariables(step, alert, actionData);
            
            // Render template
            String renderedTemplate = templateService.renderTemplate(template, variables);
            
            // Send notification
            sendNotification(integration, renderedTemplate);
            
            // Execute custom action
            executeCustomAction(alert, actionData);
            
            // Update step status
            step.setStatus("COMPLETED");
            stepRepository.save(step);
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing custom step: " + e.getMessage());
        }
    }
    
    private Map<String, Object> getActionData(String actionJson) {
        try {
            // Parse JSON action data
            return new ObjectMapper().readValue(actionJson, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing action data: " + e.getMessage());
        }
    }
    
    private Map<String, Object> getTemplateVariables(
        AlertAutomationStep step,
        AlertHistory alert,
        Map<String, Object> actionData
    ) {
        try {
            // Extract variables from action data
            Map<String, Object> variables = new HashMap<>();
            variables.putAll(actionData);
            variables.put("alert", alert);
            variables.put("step", step);
            return variables;
        } catch (Exception e) {
            throw new RuntimeException("Error getting template variables: " + e.getMessage());
        }
    }
    
    private void sendNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        try {
            // Send notification based on integration type
            switch (integration.getType()) {
                case "EMAIL":
                    sendEmailNotification(integration, message);
                    break;
                case "SMS":
                    sendSMSNotification(integration, message);
                    break;
                case "SLACK":
                    sendSlackNotification(integration, message);
                    break;
                case "WEBHOOK":
                    sendWebhookNotification(integration, message);
                    break;
                case "PUSH":
                    sendPushNotification(integration, message);
                    break;
                case "IN_APP":
                    sendInAppNotification(integration, message);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported notification type: " + integration.getType());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error sending notification: " + e.getMessage());
        }
    }
    
    private void sendEmailNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        // Implement email sending
    }
    
    private void sendSMSNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        // Implement SMS sending
    }
    
    private void sendSlackNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        // Implement Slack sending
    }
    
    private void sendWebhookNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        // Implement webhook sending
    }
    
    private void sendPushNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        // Implement push notification sending
    }
    
    private void sendInAppNotification(
        AlertNotificationIntegration integration,
        String message
    ) {
        // Implement in-app notification sending
    }
    
    private void executeBlockAction(AlertHistory alert, Map<String, Object> data) {
        try {
            // Execute block action based on type
            String actionType = (String) data.get("type");
            switch (actionType) {
                case "IP":
                    blockIP(alert, data);
                    break;
                case "ACCOUNT":
                    blockAccount(alert, data);
                    break;
                case "SYSTEM":
                    blockSystem(alert, data);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported block type: " + actionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error executing block action: " + e.getMessage());
        }
    }
    
    private void blockIP(AlertHistory alert, Map<String, Object> data) {
        // Implement IP blocking
    }
    
    private void blockAccount(AlertHistory alert, Map<String, Object> data) {
        // Implement account blocking
    }
    
    private void blockSystem(AlertHistory alert, Map<String, Object> data) {
        // Implement system blocking
    }
    
    private void executeIsolation(AlertHistory alert, Map<String, Object> data) {
        try {
            // Execute isolation action based on type
            String actionType = (String) data.get("type");
            switch (actionType) {
                case "NETWORK":
                    isolateNetwork(alert, data);
                    break;
                case "SYSTEM":
                    isolateSystem(alert, data);
                    break;
                case "USER":
                    isolateUser(alert, data);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported isolation type: " + actionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error executing isolation action: " + e.getMessage());
        }
    }
    
    private void isolateNetwork(AlertHistory alert, Map<String, Object> data) {
        // Implement network isolation
    }
    
    private void isolateSystem(AlertHistory alert, Map<String, Object> data) {
        // Implement system isolation
    }
    
    private void isolateUser(AlertHistory alert, Map<String, Object> data) {
        // Implement user isolation
    }
    
    private void executeMonitoring(AlertHistory alert, Map<String, Object> data) {
        try {
            // Execute monitoring action based on type
            String actionType = (String) data.get("type");
            switch (actionType) {
                case "LOG":
                    monitorLogs(alert, data);
                    break;
                case "NETWORK":
                    monitorNetwork(alert, data);
                    break;
                case "SYSTEM":
                    monitorSystem(alert, data);
                    break;
                case "USER":
                    monitorUser(alert, data);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported monitoring type: " + actionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error executing monitoring action: " + e.getMessage());
        }
    }
    
    private void monitorLogs(AlertHistory alert, Map<String, Object> data) {
        // Implement log monitoring
    }
    
    private void monitorNetwork(AlertHistory alert, Map<String, Object> data) {
        // Implement network monitoring
    }
    
    private void monitorSystem(AlertHistory alert, Map<String, Object> data) {
        // Implement system monitoring
    }
    
    private void monitorUser(AlertHistory alert, Map<String, Object> data) {
        // Implement user monitoring
    }
    
    private void executeAnalysis(AlertHistory alert, Map<String, Object> data) {
        try {
            // Execute analysis action based on type
            String actionType = (String) data.get("type");
            switch (actionType) {
                case "LOG":
                    analyzeLogs(alert, data);
                    break;
                case "NETWORK":
                    analyzeNetwork(alert, data);
                    break;
                case "SYSTEM":
                    analyzeSystem(alert, data);
                    break;
                case "USER":
                    analyzeUser(alert, data);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported analysis type: " + actionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error executing analysis action: " + e.getMessage());
        }
    }
    
    private void analyzeLogs(AlertHistory alert, Map<String, Object> data) {
        // Implement log analysis
    }
    
    private void analyzeNetwork(AlertHistory alert, Map<String, Object> data) {
        // Implement network analysis
    }
    
    private void analyzeSystem(AlertHistory alert, Map<String, Object> data) {
        // Implement system analysis
    }
    
    private void analyzeUser(AlertHistory alert, Map<String, Object> data) {
        // Implement user analysis
    }
    
    private void executeReporting(AlertHistory alert, Map<String, Object> data) {
        try {
            // Execute reporting action based on type
            String actionType = (String) data.get("type");
            switch (actionType) {
                case "INCIDENT":
                    generateIncidentReport(alert, data);
                    break;
                case "AUDIT":
                    generateAuditReport(alert, data);
                    break;
                case "COMPLIANCE":
                    generateComplianceReport(alert, data);
                    break;
                case "SECURITY":
                    generateSecurityReport(alert, data);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported report type: " + actionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error executing reporting action: " + e.getMessage());
        }
    }
    
    private void generateIncidentReport(AlertHistory alert, Map<String, Object> data) {
        // Implement incident report generation
    }
    
    private void generateAuditReport(AlertHistory alert, Map<String, Object> data) {
        // Implement audit report generation
    }
    
    private void generateComplianceReport(AlertHistory alert, Map<String, Object> data) {
        // Implement compliance report generation
    }
    
    private void generateSecurityReport(AlertHistory alert, Map<String, Object> data) {
        // Implement security report generation
    }
    
    private void executeCustomAction(AlertHistory alert, Map<String, Object> data) {
        try {
            // Execute custom action based on type
            String actionType = (String) data.get("type");
            switch (actionType) {
                case "SCRIPT":
                    executeScript(alert, data);
                    break;
                case "API":
                    executeAPI(alert, data);
                    break;
                case "WEBHOOK":
                    executeWebhook(alert, data);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported custom action type: " + actionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error executing custom action: " + e.getMessage());
        }
    }
    
    private void executeScript(AlertHistory alert, Map<String, Object> data) {
        // Implement script execution
    }
    
    private void executeAPI(AlertHistory alert, Map<String, Object> data) {
        // Implement API execution
    }
    
    private void executeWebhook(AlertHistory alert, Map<String, Object> data) {
        // Implement webhook execution
    }
    
    private void updateAutomationStatus(
        AlertAutomation automation,
        AlertHistory alert
    ) {
        try {
            // Update automation status
            automation.setExecutionCount(automation.getExecutionCount() + 1);
            automation.setLastExecutionTime(OffsetDateTime.now());
            
            // Update execution log
            List<String> log = parseExecutionLog(automation.getExecutionLog());
            log.add("Processed alert: " + alert.getId() + " at " + OffsetDateTime.now());
            automation.setExecutionLog(log.toString());
            
            automationRepository.save(automation);
            
        } catch (Exception e) {
            throw new RuntimeException("Error updating automation status: " + e.getMessage());
        }
    }
    
    private List<String> parseExecutionLog(String logJson) {
        try {
            // Parse JSON log
            return new ObjectMapper().readValue(logJson, List.class);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing execution log: " + e.getMessage());
        }
    }
    
    public List<AlertAutomation> getAutomationsByCategory(String category) {
        return automationRepository.findByCategoryAndStatus(category, "ACTIVE");
    }
    
    public List<AlertAutomationStep> getStepsByAutomationId(String automationId) {
        return stepRepository.findByAutomationIdAndStatus(automationId, "ACTIVE");
    }
}