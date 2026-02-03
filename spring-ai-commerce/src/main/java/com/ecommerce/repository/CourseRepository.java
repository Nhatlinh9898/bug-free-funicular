package com.ecommerce.repository;

import com.ecommerce.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, String> {
    
    Optional<Course> findByTitle(String title);
    
    List<Course> findByCategory(String category);
    
    List<Course> findBySubject(String subject);
    
    @Query("SELECT c FROM Course c WHERE c.description LIKE %:query% OR c.title LIKE %:query% OR c.modules IN :modules")
    Page<Course> searchCourses(@Param("query") String query, @Param("modules") List<String> modules, Pageable pageable);
    
    @Query("SELECT c FROM Course c WHERE c.active = true ORDER BY c.enrolledUsers.size DESC")
    List<Course> findPopularCourses();
    
    @Query("SELECT c FROM Course c WHERE c.free = true")
    List<Course> findFreeCourses();
    
    @Query("SELECT c FROM Course c WHERE c.featured = true")
    List<Course> findFeaturedCourses();
    
    @Query("SELECT c FROM Course c WHERE c.blockchainId IS NOT NULL")
    List<Course> findBlockchainCourses();
    
    @Query("SELECT c FROM Course c WHERE c.completionRate > :rate")
    List<Course> findHighCompletionCourses(@Param("rate") int rate);
    
    @Query("SELECT c FROM Course c WHERE c.satisfactionScore > :score")
    List<Course> findHighRatedCourses(@Param("score") double score);
    
    @Query("SELECT c FROM Course c WHERE c.prerequisites.size > 0")
    List<Course> findCoursesWithPrerequisites();
}
