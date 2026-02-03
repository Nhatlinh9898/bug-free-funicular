package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    
    Optional<Department> findByCode(String code);
    
    List<Department> findByNameContainingIgnoreCase(String name);
    
    List<Department> findByParentDepartmentIsNull();
    
    List<Department> findByParentDepartmentId(Long parentId);
    
    @Query("SELECT d FROM Department d WHERE LOWER(d.name) LIKE LOWER(concat('%', :keyword, '%')) " +
           "OR LOWER(d.code) LIKE LOWER(concat('%', :keyword, '%'))")
    List<Department> search(@Param("keyword") String keyword);
    
    @Query("SELECT d FROM Department d WHERE d.active = :active")
    List<Department> findByActiveStatus(@Param("active") boolean active);
    
    boolean existsByCode(String code);
    
    @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.department.id = :departmentId")
    boolean hasEmployees(@Param("departmentId") Long departmentId);
    
    @Query("SELECT COUNT(p) > 0 FROM Position p WHERE p.department.id = :departmentId")
    boolean hasPositions(@Param("departmentId") Long departmentId);
    
    @Query("SELECT COUNT(c) > 0 FROM Department c WHERE c.parentDepartment.id = :parentId")
    boolean hasChildDepartments(@Param("parentId") Long parentId);
}
