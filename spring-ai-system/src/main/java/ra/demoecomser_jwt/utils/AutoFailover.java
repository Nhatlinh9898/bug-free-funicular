package ra.demoecomser_jwt.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class AutoFailover {
    
    @Value("${loadbalancer.primary.node}")
    private String primaryNode;

    @Value("${loadbalancer.secondary.node}")
    private String secondaryNode;

    @Value("${failover.check.interval}")
    private int checkInterval;

    private boolean isPrimaryActive = true;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public AutoFailover() {
        startHealthCheck();
    }

    private void startHealthCheck() {
        scheduler.scheduleAtFixedRate(this::checkPrimaryNode, 
            0, checkInterval, TimeUnit.SECONDS);
    }

    private void checkPrimaryNode() {
        try {
            URL url = new URL(primaryNode + "/health");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            isPrimaryActive = (responseCode == 200);
            
            if (!isPrimaryActive) {
                failoverToSecondary();
            }
        } catch (Exception e) {
            isPrimaryActive = false;
            failoverToSecondary();
        }
    }

    private void failoverToSecondary() {
        try {
            URL url = new URL(secondaryNode + "/health");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                // Switch to secondary node
                System.setProperty("spring.cloud.loadbalancer.ribbon.enabled", "false");
                System.setProperty("spring.cloud.loadbalancer.enabled", "true");
                System.setProperty("spring.cloud.loadbalancer.ribbon.server-list", secondaryNode);
                
                System.out.println("Switched to secondary node due to primary node failure");
            }
        } catch (Exception e) {
            System.err.println("Failed to failover to secondary node: " + e.getMessage());
        }
    }

    public boolean isPrimaryActive() {
        return isPrimaryActive;
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
