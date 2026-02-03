package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.MovieTheater;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MovieTheaterService {
    List<MovieTheater> findAll();
    Page<MovieTheater> findAll(Pageable pageable);
    List<MovieTheater> findByCity(String city);
    List<MovieTheater> searchTheaters(String query);
    List<MovieTheater> findTheatersByMovieId(Long movieId);
    List<MovieTheater> findTheatersWithUpcomingScreenings();
    Optional<MovieTheater> findById(Long id);
    MovieTheater save(MovieTheater movieTheater);
    MovieTheater update(MovieTheater movieTheater);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateTheaterStatus(Long id, boolean isActive);
    void addAmenity(Long theaterId, String amenity);
    void removeAmenity(Long theaterId, String amenity);
    List<String> getPopularAmenities();
    List<MovieTheater> findNearbyTheaters(Double latitude, Double longitude, Double radiusInKm);
}
