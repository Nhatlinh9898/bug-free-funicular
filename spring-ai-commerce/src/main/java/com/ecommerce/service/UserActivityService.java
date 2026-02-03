package com.ecommerce.service;

import com.ecommerce.model.UserActivity;
import com.ecommerce.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserActivityService {
    
    @Autowired
    private UserActivityRepository userActivityRepository;

    public UserActivity logActivity(String userId, String username, String action, String resourceType, 
                                   String resourceId, String details, String ipAddress, String userAgent, 
                                   String sessionId, String status, String source, String location, 
                                   String deviceType, String browser, String os, String screenResolution, 
                                   String language, String timezone, String network, String isp, 
                                   String role, String department, String project, String environment, 
                                   String application, String version, String build, String duration, 
                                   String frequency, String pattern, String anomalyScore, String threatLevel, 
                                   String complianceStatus, String auditTrail, String correlationId, 
                                   String transactionId, String requestId, String responseTime, 
                                   String cpuUsage, String memoryUsage, String diskUsage, String networkUsage, 
                                   String batteryLevel, String gpsStatus, String gpsAccuracy, String gpsSpeed, 
                                   String gpsHeading, String gpsAltitude, String gpsTimestamp, String gpsProvider, 
                                   String gpsSatellites, String gpsSignal, String gpsError, String gpsPermission) {
        
        UserActivity activity = new UserActivity();
        activity.setUserId(userId);
        activity.setUsername(username);
        activity.setAction(action);
        activity.setResourceType(resourceType);
        activity.setResourceId(resourceId);
        activity.setDetails(details);
        activity.setTimestamp(OffsetDateTime.now());
        activity.setIpAddress(ipAddress);
        activity.setUserAgent(userAgent);
        activity.setSessionId(sessionId);
        activity.setStatus(status);
        activity.setSource(source);
        activity.setLocation(location);
        activity.setDeviceType(deviceType);
        activity.setBrowser(browser);
        activity.setOs(os);
        activity.setScreenResolution(screenResolution);
        activity.setLanguage(language);
        activity.setTimezone(timezone);
        activity.setNetwork(network);
        activity.setIsp(isp);
        activity.setRole(role);
        activity.setDepartment(department);
        activity.setProject(project);
        activity.setEnvironment(environment);
        activity.setApplication(application);
        activity.setVersion(version);
        activity.setBuild(build);
        activity.setDuration(duration);
        activity.setFrequency(frequency);
        activity.setPattern(pattern);
        activity.setAnomalyScore(anomalyScore);
        activity.setThreatLevel(threatLevel);
        activity.setComplianceStatus(complianceStatus);
        activity.setAuditTrail(auditTrail);
        activity.setCorrelationId(correlationId);
        activity.setTransactionId(transactionId);
        activity.setRequestId(requestId);
        activity.setResponseTime(responseTime);
        activity.setCpuUsage(cpuUsage);
        activity.setMemoryUsage(memoryUsage);
        activity.setDiskUsage(diskUsage);
        activity.setNetworkUsage(networkUsage);
        activity.setBatteryLevel(batteryLevel);
        activity.setGpsStatus(gpsStatus);
        activity.setGpsAccuracy(gpsAccuracy);
        activity.setGpsSpeed(gpsSpeed);
        activity.setGpsHeading(gpsHeading);
        activity.setGpsAltitude(gpsAltitude);
        activity.setGpsTimestamp(gpsTimestamp);
        activity.setGpsProvider(gpsProvider);
        activity.setGpsSatellites(gpsSatellites);
        activity.setGpsSignal(gpsSignal);
        activity.setGpsError(gpsError);
        activity.setGpsPermission(gpsPermission);
        
        return userActivityRepository.save(activity);
    }

    public List<UserActivity> getUserActivitiesByUserId(String userId) {
        return userActivityRepository.findByUserId(userId);
    }

    public List<UserActivity> getUserActivitiesByDateRange(OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findByTimestampBetween(start, end);
    }

    public List<UserActivity> getUserActivitiesByRoleAndAction(String role, String action) {
        return userActivityRepository.findByRoleAndAction(role, action);
    }

    public List<UserActivity> getComplianceViolations() {
        return userActivityRepository.findByComplianceStatus("VIOLATION");
    }

    public List<UserActivity> getUserActivitiesByIpAddresses(List<String> ipAddresses) {
        return userActivityRepository.findByIpAddressIn(ipAddresses);
    }

    public List<UserActivity> getUserActivitiesByProjectAndDateRange(String project, OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findActivitiesByProjectAndDateRange(project, start, end);
    }

    public List<UserActivity> getUserActivitiesByRoleAndDateRange(String role, OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findActivitiesByRoleAndDateRange(role, start, end);
    }

    public List<UserActivity> getUserActivitiesByUserIdAndDateRange(String userId, OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findUserActivitiesByUserIdAndDateRange(userId, start, end);
    }

    public List<UserActivity> getComplianceViolationsByDateRange(OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findComplianceViolationsByDateRange(start, end);
    }

    public List<UserActivity> getActivitiesByRoleAndActionAndDateRange(String role, String action, OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findActivitiesByRoleAndActionAndDateRange(role, action, start, end);
    }

    public List<UserActivity> getActivitiesByIpAddressesAndDateRange(List<String> ipAddresses, OffsetDateTime start, OffsetDateTime end) {
        return userActivityRepository.findActivitiesByIpAddressesAndDateRange(ipAddresses, start, end);
    }
}
