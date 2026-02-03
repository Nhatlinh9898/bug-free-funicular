package com.embc.aiblockchain.config;

import com.embc.aiblockchain.security.JwtAuthenticationEntryPoint;
import com.embc.aiblockchain.security.JwtAuthenticationFilter;
import com.embc.aiblockchain.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Security configuration for the application.
 * Configures authentication, authorization, CORS, and JWT filter.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
    securedEnabled = true,
    jsr250Enabled = true,
    prePostEnabled = true
)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final UserService userService;
    private final JwtAuthenticationEntryPoint unauthorizedHandler;

    @Autowired
    public SecurityConfig(UserService userService, JwtAuthenticationEntryPoint unauthorizedHandler) {
        this.userService = userService;
        this.unauthorizedHandler = unauthorizedHandler;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Override
    public void configure(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder
            .userDetailsService(userService)
            .passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors()
                .and()
            .csrf()
                .disable()
            .exceptionHandling()
                .authenticationEntryPoint(unauthorizedHandler)
                .and()
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
            .authorizeRequests()
                .antMatchers("/",
                    "/favicon.ico",
                    "/**/*.png",
                    "/**/*.gif",
                    "/**/*.svg",
                    "/**/*.jpg",
                    "/**/*.html",
                    "/**/*.css",
                    "/**/*.js")
                    .permitAll()
                .antMatchers("/api/auth/**")
                    .permitAll()
                .antMatchers("/api/public/**")
                    .permitAll()
                .antMatchers("/api/test/**")
                    .permitAll()
                .antMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**")
                    .permitAll()
                .antMatchers("/h2-console/**")
                    .permitAll()
                // Education endpoints
                .antMatchers(HttpMethod.GET, "/api/education/exams/**").permitAll()
                .antMatchers("/api/education/exams/**").hasAnyRole("TEACHER", "ADMIN")
                
                .antMatchers(HttpMethod.GET, "/api/education/gradebooks/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .antMatchers("/api/education/gradebooks/**").hasAnyRole("TEACHER", "ADMIN")
                
                .antMatchers(HttpMethod.GET, "/api/education/documents/**").authenticated()
                .antMatchers("/api/education/documents/**").hasAnyRole("TEACHER", "ADMIN")
                
                .antMatchers(HttpMethod.GET, "/api/education/notifications/**").authenticated()
                .antMatchers("/api/education/notifications/**").hasAnyRole("TEACHER", "ADMIN")
                
                .antMatchers(HttpMethod.GET, "/api/education/fees/**").hasAnyRole("STUDENT", "PARENT", "ADMIN")
                .antMatchers("/api/education/fees/**").hasAnyRole("ACCOUNTANT", "ADMIN")
                
                .antMatchers(HttpMethod.GET, "/api/education/payments/**").hasAnyRole("STUDENT", "PARENT", "ACCOUNTANT", "ADMIN")
                .antMatchers("/api/education/payments/**").hasAnyRole("ACCOUNTANT", "ADMIN")
                
                .antMatchers(HttpMethod.GET, "/api/education/activities/**").permitAll()
                .antMatchers("/api/education/activities/register/**").authenticated()
                .antMatchers("/api/education/activities/**").hasAnyRole("TEACHER", "ADMIN")
                
                // Default to authenticated for all other requests
                .anyRequest().authenticated();

        // Add JWT authentication filter
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        
        // For H2 console in development
        http.headers().frameOptions().sameOrigin();
    }

    /**
     * Configures CORS for the application.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("authorization", "content-type", "x-auth-token"));
        configuration.setExposedHeaders(Arrays.asList("x-auth-token"));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
