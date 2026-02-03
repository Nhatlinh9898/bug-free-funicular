package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MovieService {
    List<Movie> findAll();
    Page<Movie> findAll(Pageable pageable);
    List<Movie> findNowShowing();
    List<Movie> findComingSoon();
    List<Movie> findTopRated(int limit);
    List<Movie> findByGenre(String genre);
    List<Movie> searchMovies(String query);
    List<Movie> findMoviesByTheaterId(Long theaterId);
    List<Movie> findMoviesByShowtimeDate(LocalDate date);
    Optional<Movie> findById(Long id);
    Movie save(Movie movie);
    Movie update(Movie movie);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateMovieStatus(Long id, Movie.MovieStatus status);
    void addCastMember(Long movieId, String castMember, String role);
    void removeCastMember(Long movieId, String castMember);
    void addGenre(Long movieId, String genre);
    void removeGenre(Long movieId, String genre);
    void addImage(Long movieId, String imageUrl);
    void removeImage(Long movieId, String imageUrl);
    void incrementViewCount(Long movieId);
    List<Movie> findSimilarMovies(Long movieId, int limit);
}
