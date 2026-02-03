package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.MovieTheater;
import com.ecommerce.repository.movietheater.MovieTheaterRepository;
import com.ecommerce.service.movietheater.MovieTheaterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MovieTheaterServiceImpl implements MovieTheaterService {

    private final MovieTheaterRepository movieTheaterRepository;

    @Autowired
    public MovieTheaterServiceImpl(MovieTheaterRepository movieTheaterRepository) {
        this.movieTheaterRepository = movieTheaterRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTheater> findAll() {
        return movieTheaterRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovieTheater> findAll(Pageable pageable) {
        return movieTheaterRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTheater> findByCity(String city) {
        return movieTheaterRepository.findByCityIgnoreCase(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTheater> searchTheaters(String query) {
        return movieTheaterRepository.searchByNameOrAddress(query);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTheater> findTheatersByMovieId(Long movieId) {
        return movieTheaterRepository.findByMovieId(movieId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTheater> findTheatersWithUpcomingScreenings() {
        return movieTheaterRepository.findWithUpcomingScreenings();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MovieTheater> findById(Long id) {
        return movieTheaterRepository.findById(id);
    }

    @Override
    @Transactional
    public MovieTheater save(MovieTheater movieTheater) {
        // Set default values if not provided
        if (movieTheater.getIsActive() == null) {
            movieTheater.setIsActive(true);
        }
        if (movieTheater.getOpeningTime() == null) {
            // Default opening time: 10:00 AM
            movieTheater.setOpeningTime("10:00");
        }
        if (movieTheater.getClosingTime() == null) {
            // Default closing time: 11:00 PM
            movieTheater.setClosingTime("23:00");
        }
        
        return movieTheaterRepository.save(movieTheater);
    }

    @Override
    @Transactional
    public MovieTheater update(MovieTheater movieTheater) {
        if (movieTheater.getId() == null) {
            throw new IllegalArgumentException("Movie theater ID must not be null for update");
        }
        
        // Check if movie theater exists
        MovieTheater existingTheater = movieTheaterRepository.findById(movieTheater.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Movie theater not found with id: " + movieTheater.getId()));
        
        // Update fields that are allowed to be modified
        if (movieTheater.getName() != null) {
            existingTheater.setName(movieTheater.getName());
        }
        if (movieTheater.getAddress() != null) {
            existingTheater.setAddress(movieTheater.getAddress());
        }
        if (movieTheater.getCity() != null) {
            existingTheater.setCity(movieTheater.getCity());
        }
        if (movieTheater.getState() != null) {
            existingTheater.setState(movieTheater.getState());
        }
        if (movieTheater.getPostalCode() != null) {
            existingTheater.setPostalCode(movieTheater.getPostalCode());
        }
        if (movieTheater.getCountry() != null) {
            existingTheater.setCountry(movieTheater.getCountry());
        }
        if (movieTheater.getPhoneNumber() != null) {
            existingTheater.setPhoneNumber(movieTheater.getPhoneNumber());
        }
        if (movieTheater.getEmail() != null) {
            existingTheater.setEmail(movieTheater.getEmail());
        }
        if (movieTheater.getWebsite() != null) {
            existingTheater.setWebsite(movieTheater.getWebsite());
        }
        if (movieTheater.getOpeningTime() != null) {
            existingTheater.setOpeningTime(movieTheater.getOpeningTime());
        }
        if (movieTheater.getClosingTime() != null) {
            existingTheater.setClosingTime(movieTheater.getClosingTime());
        }
        if (movieTheater.getAmenities() != null) {
            existingTheater.setAmenities(new ArrayList<>(movieTheater.getAmenities()));
        }
        if (movieTheater.getImages() != null) {
            existingTheater.setImages(new ArrayList<>(movieTheater.getImages()));
        }
        if (movieTheater.getLatitude() != null) {
            existingTheater.setLatitude(movieTheater.getLatitude());
        }
        if (movieTheater.getLongitude() != null) {
            existingTheater.setLongitude(movieTheater.getLongitude());
        }
        if (movieTheater.getIsActive() != null) {
            existingTheater.setIsActive(movieTheater.getIsActive());
        }
        
        return movieTheaterRepository.save(existingTheater);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!movieTheaterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie theater not found with id: " + id);
        }
        movieTheaterRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return movieTheaterRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateTheaterStatus(Long id, boolean isActive) {
        MovieTheater theater = movieTheaterRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Movie theater not found with id: " + id));
        theater.setIsActive(isActive);
        movieTheaterRepository.save(theater);
    }

    @Override
    @Transactional
    public void addAmenity(Long theaterId, String amenity) {
        if (amenity == null || amenity.trim().isEmpty()) {
            throw new IllegalArgumentException("Amenity cannot be null or empty");
        }
        
        MovieTheater theater = movieTheaterRepository.findById(theaterId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie theater not found with id: " + theaterId));
        
        List<String> amenities = theater.getAmenities();
        if (amenities == null) {
            amenities = new ArrayList<>();
            theater.setAmenities(amenities);
        }
        
        String trimmedAmenity = amenity.trim();
        if (!amenities.contains(trimmedAmenity)) {
            amenities.add(trimmedAmenity);
            movieTheaterRepository.save(theater);
        }
    }

    @Override
    @Transactional
    public void removeAmenity(Long theaterId, String amenity) {
        if (amenity == null || amenity.trim().isEmpty()) {
            throw new IllegalArgumentException("Amenity cannot be null or empty");
        }
        
        MovieTheater theater = movieTheaterRepository.findById(theaterId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie theater not found with id: " + theaterId));
        
        List<String> amenities = theater.getAmenities();
        if (amenities != null) {
            String trimmedAmenity = amenity.trim();
            if (amenities.removeIf(a -> a.equalsIgnoreCase(trimmedAmenity))) {
                movieTheaterRepository.save(theater);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getPopularAmenities() {
        List<MovieTheater> allTheaters = movieTheaterRepository.findAll();
        
        // Count occurrences of each amenity across all theaters
        Map<String, Long> amenityCounts = allTheaters.stream()
            .filter(theater -> theater.getAmenities() != null)
            .flatMap(theater -> theater.getAmenities().stream())
            .collect(Collectors.groupingBy(
                amenity -> amenity,
                Collectors.counting()
            ));
        
        // Sort by count in descending order and get top 10
        return amenityCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTheater> findNearbyTheaters(Double latitude, Double longitude, Double radiusInKm) {
        if (latitude == null || longitude == null || radiusInKm == null || radiusInKm <= 0) {
            throw new IllegalArgumentException("Invalid parameters for nearby search");
        }
        
        // Convert km to degrees (approximate)
        double latDelta = radiusInKm / 111.0;
        double lonDelta = radiusInKm / (111.0 * Math.cos(Math.toRadians(latitude)));
        
        double minLat = latitude - latDelta;
        double maxLat = latitude + latDelta;
        double minLon = longitude - lonDelta;
        double maxLon = longitude + lonDelta;
        
        return movieTheaterRepository.findByLocationWithinBounds(
            minLat, maxLat, minLon, maxLon, latitude, longitude, radiusInKm
        );
    }
}
