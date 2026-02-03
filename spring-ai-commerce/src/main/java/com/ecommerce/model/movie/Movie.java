package com.ecommerce.model.movie;

import com.ecommerce.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "movies")
public class Movie extends BaseEntity {
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentRating contentRating;
    
    @ElementCollection
    @CollectionTable(name = "movie_genres", joinColumns = @JoinColumn(name = "movie_id"))
    @Column(name = "genre")
    private Set<String> genres = new HashSet<>();
    
    private Duration duration;
    private LocalDate releaseDate;
    private String director;
    private String cast; // Comma-separated list of main cast members
    private String posterUrl;
    private String trailerUrl;
    private String imdbId;
    private Double imdbRating;
    private Double rating;
    private Integer voteCount = 0;
    
    @OneToMany(mappedBy = "movie")
    private Set<MovieShowtime> showtimes = new HashSet<>();
    
    private boolean isNowShowing = false;
    private boolean isComingSoon = false;
    private boolean isActive = true;
    
    public enum ContentRating {
        G,
        PG,
        PG_13,
        R,
        NC_17,
        UNRATED
    }
}
