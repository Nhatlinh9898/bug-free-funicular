package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Department;
import com.embc.aiblockchain.model.erp.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {
    
    Optional<Position> findByCode(String code);
    
    List<Position> findByTitleContainingIgnoreCase(String title);
    
    List<Position> findByDepartment(Department department);
    
    List<Position> findByDepartmentId(Long departmentId);
    
    List<Position> findByReportsTo(Position position);
    
    List<Position> findByReportsToId(Long positionId);
    
    @Query("SELECT p FROM Position p WHERE p.level = :level AND p.active = true")
    List<Position> findByLevel(@Param("level") Position.PositionLevel level);
    
    @Query("SELECT p FROM Position p WHERE p.department.id = :departmentId AND p.active = true")
    List<Position> findActivePositionsByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT p FROM Position p WHERE LOWER(p.title) LIKE LOWER(concat('%', :keyword, '%')) " +
           "OR LOWER(p.code) LIKE LOWER(concat('%', :keyword, '%'))")
    List<Position> search(@Param("keyword") String keyword);
    
    @Query("SELECT p FROM Position p WHERE p.active = :active")
    List<Position> findByActiveStatus(@Param("active") boolean active);
    
    boolean existsByCode(String code);
    
    @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.position.id = :positionId")
    boolean hasEmployees(@Param("positionId") Long positionId);
    
    @Query("SELECT p FROM Position p WHERE p.department.id IN :departmentIds AND p.active = true")
    List<Position> findByDepartmentIds(@Param("departmentIds") List<Long> departmentIds);
    
    @Query("SELECT p FROM Position p WHERE p.department.id = :departmentId AND p.reportsTo.id = :managerPositionId")
    List<Position> findByDepartmentAndManager(
        @Param("departmentId") Long departmentId,
        @Param("managerPositionId") Long managerPositionId
    );
}
