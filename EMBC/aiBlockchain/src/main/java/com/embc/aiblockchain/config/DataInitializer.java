package com.embc.aiblockchain.config;

import com.embc.aiblockchain.model.education.EducationLevel;
import com.embc.aiblockchain.repository.education.EducationLevelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final EducationLevelRepository educationLevelRepository;

    @Override
    public void run(String... args) {
        // Only initialize if no education levels exist
        if (educationLevelRepository.count() == 0) {
            log.info("Initializing sample education levels...");
            
            EducationLevel primary = new EducationLevel();
            primary.setCode("PRIMARY");
            primary.setName("Primary Education");
            primary.setMinAge(6);
            primary.setMaxAge(11);
            
            EducationLevel secondary = new EducationLevel();
            secondary.setCode("SECONDARY");
            secondary.setName("Secondary Education");
            secondary.setMinAge(12);
            secondary.setMaxAge(17);
            
            EducationLevel higher = new EducationLevel();
            higher.setCode("HIGHER");
            higher.setName("Higher Education");
            higher.setMinAge(18);
            
            educationLevelRepository.saveAll(Arrays.asList(primary, secondary, higher));
            
            log.info("Sample education levels initialized successfully");
        }
    }
}
