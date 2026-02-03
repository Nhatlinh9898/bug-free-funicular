package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByCity(String city);
    List<Hotel> findByStarRatingGreaterThanEqual(Integer minRating);
    
    @Query("SELECT DISTINCT h FROM Hotel h JOIN h.amenities a WHERE a IN :amenities")
    List<Hotel> findByAmenities(@Param("amenities") List<String> amenities);
    
    @Query("SELECT h FROM Hotel h WHERE " +
           "(:city IS NULL OR LOWER(h.city) = LOWER(:city)) AND " +
           "(:minRating IS NULL OR h.starRating >= :minRating) AND " +
           "(:minPrice IS NULL OR EXISTS (SELECT 1 FROM RoomType rt WHERE rt.hotel = h AND rt.basePricePerNight >= :minPrice)) AND " +
           "(:maxPrice IS NULL OR EXISTS (SELECT 1 FROM RoomType rt WHERE rt.hotel = h AND rt.basePricePerNight <= :maxPrice))")
    List<Hotel> searchHotels(
            @Param("city") String city,
            @Param("minRating") Integer minRating,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice
    );
    
    @Query("SELECT h FROM Hotel h WHERE " +
           "LOWER(h.name) LIKE LOWER(concat('%', :query, '%')) OR " +
           "LOWER(h.city) LIKE LOWER(concat('%', :query, '%'))")
    List<Hotel> search(@Param("query") String query);
}
