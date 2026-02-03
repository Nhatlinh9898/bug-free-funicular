package com.embc.blockchain.network.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class NetworkDashboardConfig extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/api/v1/network/dashboard/**").hasRole("ADMIN")
                .antMatchers("/api/v1/network/visualization/**").hasRole("ADMIN")
                .antMatchers("/api/v1/network/analytics/**").hasRole("ADMIN")
                .antMatchers("/api/v1/network/monitoring/**").hasRole("ADMIN")
                .antMatchers("/api/v1/network/**").permitAll()
                .and()
            .formLogin()
                .loginPage("/login")
                .permitAll()
                .and()
            .logout()
                .permitAll();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public NetworkDashboardProperties dashboardProperties() {
        return new NetworkDashboardProperties();
    }
}

@ConfigurationProperties(prefix = "network.dashboard")
public class NetworkDashboardProperties {
    private String title = "Blockchain Network Dashboard";
    private String version = "1.0.0";
    private String description = "Blockchain network monitoring and analytics dashboard";
    private String baseUrl = "/api/v1/network/dashboard";
    
    private Visualization visualization = new Visualization();
    private Metrics metrics = new Metrics();
    private Analytics analytics = new Analytics();
    private Alerts alerts = new Alerts();
    
    public static class Visualization {
        private String layout = "force";
        private int updateInterval = 30000; // 30 seconds
        private boolean showLabels = true;
        private boolean enableZoom = true;
        private boolean enablePan = true;
        
        // Getters and setters
    }
    
    public static class Metrics {
        private int refreshInterval = 60000; // 60 seconds
        private boolean showHealth = true;
        private boolean showPerformance = true;
        private boolean showSecurity = true;
        
        // Getters and setters
    }
    
    public static class Analytics {
        private String defaultTimeRange = "24h";
        private boolean enablePredictions = true;
        private boolean enableTrends = true;
        private int maxHistory = 100;
        
        // Getters and setters
    }
    
    public static class Alerts {
        private int maxAlerts = 50;
        private boolean enableEmail = false;
        private boolean enableSlack = false;
        private String emailTemplate = "default";
        private String slackChannel = "#network-alerts";
        
        // Getters and setters
    }
    
    // Getters and setters for all fields
}
