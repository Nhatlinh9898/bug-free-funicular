package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Department;
import com.embc.aiblockchain.model.erp.Employee;
import com.embc.aiblockchain.model.erp.Position;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    Optional<Employee> findByEmployeeCode(String employeeCode);
    
    Optional<Employee> findByUserId(Long userId);
    
    List<Employee> findByDepartment(Department department);
    
    List<Employee> findByPosition(Position position);
    
    List<Employee> findByManager(Employee manager);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(CONCAT(e.user.firstName, ' ', e.user.lastName)) LIKE LOWER(concat('%', :name, '%')) " +
           "OR LOWER(e.employeeCode) LIKE LOWER(concat('%', :name, '%'))")
    List<Employee> searchByNameOrCode(@Param("name") String name);
    
    @Query("SELECT e FROM Employee e WHERE e.department.id = :departmentId AND e.active = true")
    List<Employee> findActiveByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT e FROM Employee e WHERE e.position.id = :positionId AND e.active = true")
    List<Employee> findActiveByPosition(@Param("positionId") Long positionId);
    
    @Query("SELECT e FROM Employee e WHERE e.hireDate BETWEEN :startDate AND :endDate")
    List<Employee> findByHireDateBetween(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT e FROM Employee e WHERE e.terminationDate IS NOT NULL AND " +
           "e.terminationDate BETWEEN :startDate AND :endDate")
    List<Employee> findTerminatedBetween(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT e FROM Employee e WHERE e.active = :isActive")
    Page<Employee> findByActiveStatus(@Param("isActive") boolean isActive, Pageable pageable);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "(:departmentId IS NULL OR e.department.id = :departmentId) AND " +
           "(:positionId IS NULL OR e.position.id = :positionId) AND " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(e.active = :isActive)")
    Page<Employee> searchWithFilters(
        @Param("departmentId") Long departmentId,
        @Param("positionId") Long positionId,
        @Param("status") Employee.EmployeeStatus status,
        @Param("isActive") boolean isActive,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department.id = :departmentId")
    long countByDepartment(@Param("departmentId") Long departmentId);
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.position.id = :positionId")
    long countByPosition(@Param("positionId") Long positionId);
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.manager.id = :managerId")
    long countByManager(@Param("managerId") Long managerId);
    
    @Query("SELECT e FROM Employee e WHERE e.id IN :ids")
    List<Employee> findByIds(@Param("ids") List<Long> ids);
    
    @Query("SELECT e FROM Employee e WHERE e.user.email = :email")
    Optional<Employee> findByEmail(@Param("email") String email);
    
    @Query("SELECT e FROM Employee e WHERE e.user.phoneNumber = :phoneNumber")
    Optional<Employee> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    
    @Query("SELECT e FROM Employee e WHERE e.taxCode = :taxCode")
    Optional<Employee> findByTaxCode(@Param("taxCode") String taxCode);
    
    @Query("SELECT e FROM Employee e WHERE e.socialInsuranceNumber = :socialInsuranceNumber")
    Optional<Employee> findBySocialInsuranceNumber(@Param("socialInsuranceNumber") String socialInsuranceNumber);
}
