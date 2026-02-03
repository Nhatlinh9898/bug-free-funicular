package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.Movie;
import com.ecommerce.model.movietheater.MovieTheater;
import com.ecommerce.repository.movietheater.MovieRepository;
import com.ecommerce.repository.movietheater.MovieTheaterRepository;
import com.ecommerce.service.movietheater.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieTheaterRepository movieTheaterRepository;

    @Autowired
    public MovieServiceImpl(MovieRepository movieRepository, 
                          MovieTheaterRepository movieTheaterRepository) {
        this.movieRepository = movieRepository;
        this.movieTheaterRepository = movieTheaterRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findAll() {
        return movieRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Movie> findAll(Pageable pageable) {
        return movieRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findNowShowing() {
        LocalDate today = LocalDate.now();
        return movieRepository.findByReleaseDateLessThanEqualAndEndDateGreaterThanEqual(
            today, today, 
            Sort.by(Sort.Direction.DESC, "releaseDate")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findComingSoon() {
        LocalDate today = LocalDate.now();
        return movieRepository.findByReleaseDateAfter(
            today,
            Sort.by(Sort.Direction.ASC, "releaseDate")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findTopRated(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "rating"));
        return movieRepository.findByStatusOrderByRatingDesc(
            Movie.MovieStatus.RELEASED, 
            pageable
        ).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findByGenre(String genre) {
        return movieRepository.findByGenre(genre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> searchMovies(String query) {
        return movieRepository.searchByTitleOrDescription(query);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findMoviesByTheaterId(Long theaterId) {
        return movieRepository.findByTheaterId(theaterId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findMoviesByShowtimeDate(LocalDate date) {
        return movieRepository.findByShowtimeDate(date);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Movie> findById(Long id) {
        return movieRepository.findById(id);
    }

    @Override
    @Transactional
    public Movie save(Movie movie) {
        // Set default values if not provided
        if (movie.getReleaseDate() == null) {
            movie.setReleaseDate(LocalDate.now());
        }
        if (movie.getStatus() == null) {
            movie.setStatus(Movie.MovieStatus.UPCOMING);
        }
        if (movie.getViewCount() == null) {
            movie.setViewCount(0L);
        }
        if (movie.getRating() == null) {
            movie.setRating(0.0);
        }
        if (movie.getRatingCount() == null) {
            movie.setRatingCount(0);
        }
        
        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public Movie update(Movie movie) {
        if (movie.getId() == null) {
            throw new IllegalArgumentException("Movie ID must not be null for update");
        }
        
        // Check if movie exists
        Movie existingMovie = movieRepository.findById(movie.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movie.getId()));
        
        // Update fields that are allowed to be modified
        if (movie.getTitle() != null) {
            existingMovie.setTitle(movie.getTitle());
        }
        if (movie.getDescription() != null) {
            existingMovie.setDescription(movie.getDescription());
        }
        if (movie.getReleaseDate() != null) {
            existingMovie.setReleaseDate(movie.getReleaseDate());
        }
        if (movie.getEndDate() != null) {
            existingMovie.setEndDate(movie.getEndDate());
        }
        if (movie.getDuration() != null) {
            existingMovie.setDuration(movie.getDuration());
        }
        if (movie.getLanguage() != null) {
            existingMovie.setLanguage(movie.getLanguage());
        }
        if (movie.getSubtitle() != null) {
            existingMovie.setSubtitle(movie.getSubtitle());
        }
        if (movie.getDirector() != null) {
            existingMovie.setDirector(movie.getDirector());
        }
        if (movie.getStatus() != null) {
            existingMovie.setStatus(movie.getStatus());
        }
        if (movie.getRating() != null) {
            existingMovie.setRating(movie.getRating());
        }
        if (movie.getRatingCount() != null) {
            existingMovie.setRatingCount(movie.getRatingCount());
        }
        if (movie.getMpaaRating() != null) {
            existingMovie.setMpaaRating(movie.getMpaaRating());
        }
        if (movie.getTrailerUrl() != null) {
            existingMovie.setTrailerUrl(movie.getTrailerUrl());
        }
        if (movie.getPosterImage() != null) {
            existingMovie.setPosterImage(movie.getPosterImage());
        }
        if (movie.getBackdropImage() != null) {
            existingMovie.setBackdropImage(movie.getBackdropImage());
        }
        
        return movieRepository.save(existingMovie);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return movieRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateMovieStatus(Long id, Movie.MovieStatus status) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        movie.setStatus(status);
        movieRepository.save(movie);
    }

    @Override
    @Transactional
    public void addCastMember(Long movieId, String castMember, String role) {
        if (castMember == null || castMember.trim().isEmpty()) {
            throw new IllegalArgumentException("Cast member name cannot be null or empty");
        }
        
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        Map<String, String> cast = movie.getCast();
        if (cast == null) {
            cast = new LinkedHashMap<>();
            movie.setCast(cast);
        }
        
        cast.put(castMember.trim(), role != null ? role.trim() : "");
        movieRepository.save(movie);
    }

    @Override
    @Transactional
    public void removeCastMember(Long movieId, String castMember) {
        if (castMember == null || castMember.trim().isEmpty()) {
            throw new IllegalArgumentException("Cast member name cannot be null or empty");
        }
        
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        Map<String, String> cast = movie.getCast();
        if (cast != null) {
            String trimmedName = cast.keySet().stream()
                .filter(name -> name.equalsIgnoreCase(castMember.trim()))
                .findFirst()
                .orElse(null);
                
            if (trimmedName != null) {
                cast.remove(trimmedName);
                movieRepository.save(movie);
            }
        }
    }

    @Override
    @Transactional
    public void addGenre(Long movieId, String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be null or empty");
        }
        
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        List<String> genres = movie.getGenres();
        if (genres == null) {
            genres = new ArrayList<>();
            movie.setGenres(genres);
        }
        
        String trimmedGenre = genre.trim();
        if (!genres.contains(trimmedGenre)) {
            genres.add(trimmedGenre);
            movieRepository.save(movie);
        }
    }

    @Override
    @Transactional
    public void removeGenre(Long movieId, String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be null or empty");
        }
        
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        List<String> genres = movie.getGenres();
        if (genres != null) {
            String trimmedGenre = genre.trim();
            if (genres.removeIf(g -> g.equalsIgnoreCase(trimmedGenre))) {
                movieRepository.save(movie);
            }
        }
    }

    @Override
    @Transactional
    public void addImage(Long movieId, String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Image URL cannot be null or empty");
        }
        
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        List<String> images = movie.getImages();
        if (images == null) {
            images = new ArrayList<>();
            movie.setImages(images);
        }
        
        String trimmedUrl = imageUrl.trim();
        if (!images.contains(trimmedUrl)) {
            images.add(trimmedUrl);
            movieRepository.save(movie);
        }
    }

    @Override
    @Transactional
    public void removeImage(Long movieId, String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Image URL cannot be null or empty");
        }
        
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        List<String> images = movie.getImages();
        if (images != null) {
            String trimmedUrl = imageUrl.trim();
            if (images.removeIf(url -> url.equals(trimmedUrl))) {
                // If the removed image was the poster or backdrop, clear those fields
                if (trimmedUrl.equals(movie.getPosterImage())) {
                    movie.setPosterImage(null);
                }
                if (trimmedUrl.equals(movie.getBackdropImage())) {
                    movie.setBackdropImage(null);
                }
                movieRepository.save(movie);
            }
        }
    }

    @Override
    @Transactional
    public void incrementViewCount(Long movieId) {
        movieRepository.incrementViewCount(movieId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> findSimilarMovies(Long movieId, int limit) {
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        
        // Get genres of the current movie
        List<String> genres = movie.getGenres();
        if (genres == null || genres.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Find other movies with similar genres
        return movieRepository.findByGenresInAndIdNot(
            genres, 
            movieId, 
            PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "rating"))
        ).getContent();
    }
}
