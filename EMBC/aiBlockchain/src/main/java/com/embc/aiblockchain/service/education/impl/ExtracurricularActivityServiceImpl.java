package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.ExtracurricularActivityDTO;
import com.embc.aiblockchain.dto.education.ExtracurricularActivityRegistrationDTO;
import com.embc.aiblockchain.exception.ResourceAlreadyExistsException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.ExtracurricularActivityMapper;
import com.embc.aiblockchain.model.education.ExtracurricularActivity;
import com.embc.aiblockchain.model.education.ExtracurricularActivityRegistration;
import com.embc.aiblockchain.model.enums.RegistrationStatus;
import com.embc.aiblockchain.repository.education.ExtracurricularActivityRegistrationRepository;
import com.embc.aiblockchain.repository.education.ExtracurricularActivityRepository;
import com.embc.aiblockchain.service.education.ExtracurricularActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExtracurricularActivityServiceImpl implements ExtracurricularActivityService {

    private final ExtracurricularActivityRepository activityRepository;
    private final ExtracurricularActivityRegistrationRepository registrationRepository;
    private final ExtracurricularActivityMapper activityMapper;
    private final Path rootLocation = Paths.get("activity-uploads");

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findAll(Pageable pageable) {
        log.debug("Fetching all extracurricular activities with pagination: {}", pageable);
        return activityRepository.findAll(pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ExtracurricularActivityDTO findById(Long id) {
        log.debug("Fetching extracurricular activity with id: {}", id);
        return activityRepository.findById(id)
                .map(activityMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivity", "id", id));
    }

    @Override
    @Transactional
    public ExtracurricularActivityDTO createActivity(ExtracurricularActivityDTO activityDTO, MultipartFile imageFile) {
        log.debug("Creating new extracurricular activity: {}", activityDTO);
        
        // Validate activity data
        validateActivity(activityDTO);
        
        // Convert DTO to entity
        ExtracurricularActivity activity = activityMapper.toEntity(activityDTO);
        
        // Handle image upload if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = saveActivityImage(imageFile);
            activity.setImagePath(imagePath);
        }
        
        // Set default values
        if (activity.getStartDate() == null) {
            activity.setStartDate(LocalDate.now());
        }
        
        if (activity.getRegistrationDeadline() == null) {
            activity.setRegistrationDeadline(activity.getStartDate().minusDays(7)); // Default: 1 week before start
        }
        
        if (activity.getStatus() == null) {
            activity.setStatus(activity.getStartDate().isAfter(LocalDate.now()) ? 
                    "UPCOMING" : "ONGOING");
        }
        
        // Save activity
        ExtracurricularActivity savedActivity = activityRepository.save(activity);
        log.info("Created extracurricular activity with id: {}", savedActivity.getId());
        
        return activityMapper.toDto(savedActivity);
    }

    @Override
    @Transactional
    public ExtracurricularActivityDTO updateActivity(Long id, ExtracurricularActivityDTO activityDTO, MultipartFile imageFile) {
        log.debug("Updating extracurricular activity with id {}: {}", id, activityDTO);
        
        ExtracurricularActivity existingActivity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivity", "id", id));
        
        // Update fields from DTO
        activityMapper.updateFromDto(activityDTO, existingActivity);
        
        // Handle image update if new image is provided
        if (imageFile != null && !imageFile.isEmpty()) {
            // Delete old image if exists
            if (existingActivity.getImagePath() != null) {
                try {
                    Files.deleteIfExists(Paths.get(existingActivity.getImagePath()));
                } catch (IOException e) {
                    log.warn("Failed to delete old image: {}", existingActivity.getImagePath(), e);
                }
            }
            
            // Save new image
            String newImagePath = saveActivityImage(imageFile);
            existingActivity.setImagePath(newImagePath);
        }
        
        // Update status based on dates
        updateActivityStatus(existingActivity);
        
        // Save updated activity
        ExtracurricularActivity updatedActivity = activityRepository.save(existingActivity);
        log.info("Updated extracurricular activity with id: {}", id);
        
        return activityMapper.toDto(updatedActivity);
    }

    @Override
    @Transactional
    public void deleteActivity(Long id) {
        log.debug("Deleting extracurricular activity with id: {}", id);
        
        ExtracurricularActivity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivity", "id", id));
        
        // Delete image if exists
        if (activity.getImagePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(activity.getImagePath()));
            } catch (IOException e) {
                log.warn("Failed to delete activity image: {}", activity.getImagePath(), e);
            }
        }
        
        // Delete registrations
        registrationRepository.deleteByActivityId(id);
        
        // Delete activity
        activityRepository.delete(activity);
        log.info("Deleted extracurricular activity with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findByStatus(String status, Pageable pageable) {
        log.debug("Fetching extracurricular activities with status: {}, page: {}", status, pageable);
        return activityRepository.findByStatusIgnoreCase(status, pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findByCategory(String category, Pageable pageable) {
        log.debug("Fetching extracurricular activities in category: {}, page: {}", category, pageable);
        return activityRepository.findByCategoryIgnoreCase(category, pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching extracurricular activities between {} and {}, page: {}", startDate, endDate, pageable);
        return activityRepository.findByStartDateBetweenOrEndDateBetween(
                        startDate, endDate, startDate, endDate, pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findBySupervisor(Long supervisorId, Pageable pageable) {
        log.debug("Fetching extracurricular activities supervised by: {}, page: {}", supervisorId, pageable);
        return activityRepository.findBySupervisorId(supervisorId, pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findUpcomingActivities(Pageable pageable) {
        log.debug("Fetching upcoming extracurricular activities, page: {}", pageable);
        return activityRepository.findByStartDateAfterOrderByStartDateAsc(LocalDate.now(), pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findOngoingActivities(Pageable pageable) {
        log.debug("Fetching ongoing extracurricular activities, page: {}", pageable);
        LocalDate today = LocalDate.now();
        return activityRepository.findByStartDateLessThanEqualAndEndDateGreaterThanEqual(today, today, pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExtracurricularActivityDTO> findActivitiesByStudentParticipation(Long studentId, Pageable pageable) {
        log.debug("Fetching extracurricular activities for student: {}, page: {}", studentId, pageable);
        return activityRepository.findByStudentParticipation(studentId, pageable)
                .map(activityMapper::toDto);
    }

    @Override
    @Transactional
    public ExtracurricularActivityRegistrationDTO registerStudent(Long activityId, Long studentId, String notes) {
        log.debug("Registering student {} for activity {}", studentId, activityId);
        
        // Check if activity exists and is open for registration
        ExtracurricularActivity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivity", "id", activityId));
        
        if (LocalDate.now().isAfter(activity.getRegistrationDeadline())) {
            throw new IllegalStateException("Registration deadline has passed for this activity");
        }
        
        // Check if student is already registered
        if (registrationRepository.existsByActivityIdAndStudentId(activityId, studentId)) {
            throw new ResourceAlreadyExistsException("Student is already registered for this activity");
        }
        
        // Check if there's available capacity
        if (activity.getMaxParticipants() != null) {
            long currentParticipants = registrationRepository.countByActivityIdAndStatus(activityId, RegistrationStatus.REGISTERED);
            if (currentParticipants >= activity.getMaxParticipants()) {
                throw new IllegalStateException("Activity has reached maximum capacity");
            }
        }
        
        // Create registration
        ExtracurricularActivityRegistration registration = new ExtracurricularActivityRegistration();
        registration.setActivity(activity);
        registration.setStudentId(studentId);
        registration.setRegistrationDate(LocalDate.now());
        registration.setStatus(RegistrationStatus.REGISTERED);
        registration.setNotes(notes);
        
        // Save registration
        ExtracurricularActivityRegistration savedRegistration = registrationRepository.save(registration);
        log.info("Registered student {} for activity {}", studentId, activityId);
        
        return toRegistrationDto(savedRegistration);
    }

    @Override
    @Transactional
    public void unregisterStudent(Long activityId, Long studentId) {
        log.debug("Unregistering student {} from activity {}", studentId, activityId);
        
        ExtracurricularActivityRegistration registration = registrationRepository
                .findByActivityIdAndStudentId(activityId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ExtracurricularActivityRegistration", 
                        "activityId and studentId", 
                        activityId + "_" + studentId));
        
        registrationRepository.delete(registration);
        log.info("Unregistered student {} from activity {}", studentId, activityId);
    }

    @Override
    @Transactional
    public void updateRegistrationStatus(Long registrationId, String status, String notes) {
        log.debug("Updating registration status for id: {} to {}", registrationId, status);
        
        ExtracurricularActivityRegistration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivityRegistration", "id", registrationId));
        
        registration.setStatus(RegistrationStatus.valueOf(status.toUpperCase()));
        
        if (notes != null && !notes.trim().isEmpty()) {
            String updatedNotes = registration.getNotes() != null ? 
                    registration.getNotes() + "\n" + notes : notes;
            registration.setNotes(updatedNotes);
        }
        
        registrationRepository.save(registration);
        log.info("Updated registration status for id: {} to {}", registrationId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtracurricularActivityRegistrationDTO> getActivityRegistrations(Long activityId) {
        log.debug("Fetching registrations for activity id: {}", activityId);
        return registrationRepository.findByActivityId(activityId).stream()
                .map(this::toRegistrationDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtracurricularActivityRegistrationDTO> getStudentRegistrations(Long studentId) {
        log.debug("Fetching activity registrations for student id: {}", studentId);
        return registrationRepository.findByStudentId(studentId).stream()
                .map(this::toRegistrationDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addAttendance(Long registrationId, LocalDate date, boolean attended, String notes) {
        log.debug("Recording attendance for registration id: {}, date: {}, attended: {}", 
                registrationId, date, attended);
        
        ExtracurricularActivityRegistration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivityRegistration", "id", registrationId));
        
        // Initialize attendance map if null
        if (registration.getAttendance() == null) {
            registration.setAttendance(new HashMap<>());
        }
        
        // Add or update attendance
        registration.getAttendance().put(date, attended);
        
        if (notes != null && !notes.trim().isEmpty()) {
            String updatedNotes = registration.getNotes() != null ? 
                    registration.getNotes() + "\n" + notes : notes;
            registration.setNotes(updatedNotes);
        }
        
        registrationRepository.save(registration);
        log.info("Recorded attendance for registration id: {}, date: {}", registrationId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<LocalDate, Boolean> getAttendance(Long registrationId) {
        log.debug("Fetching attendance for registration id: {}", registrationId);
        return registrationRepository.findById(registrationId)
                .map(ExtracurricularActivityRegistration::getAttendance)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivityRegistration", "id", registrationId));
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateAttendanceRate(Long registrationId) {
        log.debug("Calculating attendance rate for registration id: {}", registrationId);
        ExtracurricularActivityRegistration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivityRegistration", "id", registrationId));
        
        if (registration.getAttendance() == null || registration.getAttendance().isEmpty()) {
            return 0.0;
        }
        
        long totalSessions = registration.getAttendance().size();
        long attendedSessions = registration.getAttendance().values().stream()
                .filter(attended -> attended)
                .count();
        
        return (double) attendedSessions / totalSessions * 100;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getActivityStatistics(Long activityId) {
        log.debug("Generating statistics for activity id: {}", activityId);
        
        ExtracurricularActivity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("ExtracurricularActivity", "id", activityId));
        
        Map<String, Object> stats = new HashMap<>();
        
        // Basic activity info
        stats.put("activityId", activity.getId());
        stats.put("activityName", activity.getName());
        stats.put("startDate", activity.getStartDate());
        stats.put("endDate", activity.getEndDate());
        stats.put("maxParticipants", activity.getMaxParticipants());
        
        // Registration statistics
        long totalRegistrations = registrationRepository.countByActivityId(activityId);
        stats.put("totalRegistrations", totalRegistrations);
        
        if (activity.getMaxParticipants() != null) {
            double registrationRate = (double) totalRegistrations / activity.getMaxParticipants() * 100;
            stats.put("registrationRate", Math.round(registrationRate * 100.0) / 100.0);
            stats.put("availableSpots", Math.max(0, activity.getMaxParticipants() - totalRegistrations));
        }
        
        // Registration status distribution
        Map<String, Long> statusDistribution = registrationRepository.countByActivityIdGroupByStatus(activityId);
        stats.put("registrationStatusDistribution", statusDistribution);
        
        // Attendance statistics
        Map<String, Object> attendanceStats = registrationRepository.calculateAttendanceStats(activityId);
        stats.put("attendanceStats", attendanceStats);
        
        // Participant demographics (example: by grade, department, etc.)
        // This would require additional methods to fetch and calculate demographic data
        
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportActivityParticipants(Long activityId) {
        log.debug("Exporting participants for activity id: {}", activityId);
        // Implementation would generate and return a file (e.g., Excel, CSV) with participant details
        return new byte[0];
    }

    @Override
    @Transactional
    public void sendActivityReminders() {
        log.debug("Sending activity reminders");
        // Implementation would send reminders for upcoming activities to registered participants
    }

    @Override
    @Transactional
    public void updateActivityStatuses() {
        log.debug("Updating activity statuses based on dates");
        
        LocalDate today = LocalDate.now();
        
        // Update upcoming activities that have started
        activityRepository.findByStatusAndStartDateLessThanEqual("UPCOMING", today)
                .forEach(activity -> {
                    activity.setStatus("ONGOING");
                    activityRepository.save(activity);
                    log.info("Updated activity {} status to ONGOING", activity.getId());
                });
        
        // Update ongoing activities that have ended
        activityRepository.findByStatusAndEndDateLessThan("ONGOING", today)
                .forEach(activity -> {
                    activity.setStatus("COMPLETED");
                    activityRepository.save(activity);
                    log.info("Updated activity {} status to COMPLETED", activity.getId());
                });
    }

    // Helper methods
    private void validateActivity(ExtracurricularActivityDTO activityDTO) {
        if (activityDTO.getName() == null || activityDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Activity name is required");
        }
        
        if (activityDTO.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required");
        }
        
        if (activityDTO.getEndDate() != null && activityDTO.getEndDate().isBefore(activityDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        
        if (activityDTO.getMaxParticipants() != null && activityDTO.getMaxParticipants() <= 0) {
            throw new IllegalArgumentException("Maximum participants must be greater than zero");
        }
    }
    
    private void updateActivityStatus(ExtracurricularActivity activity) {
        LocalDate today = LocalDate.now();
        
        if (activity.getEndDate() != null && today.isAfter(activity.getEndDate())) {
            activity.setStatus("COMPLETED");
        } else if (today.isAfter(activity.getStartDate()) || today.isEqual(activity.getStartDate())) {
            activity.setStatus("ONGOING");
        } else {
            activity.setStatus("UPCOMING");
        }
    }
    
    private String saveActivityImage(MultipartFile imageFile) {
        try {
            // Create upload directory if it doesn't exist
            Files.createDirectories(rootLocation);
            
            // Generate a unique filename
            String originalFilename = imageFile.getOriginalFilename();
            String fileExtension = "";
            int lastDotIndex = originalFilename != null ? originalFilename.lastIndexOf('.') : -1;
            if (lastDotIndex > 0) {
                fileExtension = originalFilename.substring(lastDotIndex);
            }
            String newFilename = UUID.randomUUID().toString() + fileExtension;
            
            // Save file
            Path targetLocation = rootLocation.resolve(newFilename);
            Files.copy(imageFile.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            return targetLocation.toString();
            
        } catch (IOException e) {
            log.error("Failed to save activity image: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save activity image: " + e.getMessage(), e);
        }
    }
    
    private ExtracurricularActivityRegistrationDTO toRegistrationDto(ExtracurricularActivityRegistration registration) {
        ExtracurricularActivityRegistrationDTO dto = new ExtracurricularActivityRegistrationDTO();
        dto.setId(registration.getId());
        dto.setActivityId(registration.getActivity().getId());
        dto.setActivityName(registration.getActivity().getName());
        dto.setStudentId(registration.getStudentId());
        dto.setRegistrationDate(registration.getRegistrationDate());
        dto.setStatus(registration.getStatus().name());
        dto.setNotes(registration.getNotes());
        dto.setAttendance(registration.getAttendance());
        return dto;
    }
}
