package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long>, JpaSpecificationExecutor<Document> {
    
    Optional<Document> findByDocumentNumber(String documentNumber);
    
    List<Document> findByEmployeeId(Long employeeId);
    
    List<Document> findByContractId(Long contractId);
    
    List<Document> findByDocumentType(Document.DocumentType documentType);
    
    List<Document> findByStatus(Document.DocumentStatus status);
    
    List<Document> findByCreatedById(Long createdById);
    
    @Query("SELECT d FROM Document d WHERE d.expiresAt < :date AND d.status = 'APPROVED'")
    List<Document> findExpiredDocuments(@Param("date") LocalDateTime date);
    
    @Query("SELECT d FROM Document d WHERE d.expiresAt BETWEEN :startDate AND :endDate")
    List<Document> findDocumentsExpiringBetween(@Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT d FROM Document d WHERE d.employee.id = :employeeId AND d.documentType = 'CONTRACT_LABOR' ORDER BY d.createdAt DESC")
    List<Document> findEmployeeLaborContracts(@Param("employeeId") Long employeeId);
    
    @Query("SELECT COUNT(d) > 0 FROM Document d WHERE d.storageKey = :storageKey")
    boolean existsByStorageKey(@Param("storageKey") String storageKey);
    
    @Query("SELECT d FROM Document d WHERE d.checksum = :checksum AND d.employee.id = :employeeId")
    Optional<Document> findByChecksumAndEmployeeId(@Param("checksum") String checksum, 
                                                 @Param("employeeId") Long employeeId);
    
    @Query("SELECT d FROM Document d WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(d.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.documentNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:documentType IS NULL OR d.documentType = :documentType) " +
           "AND (:status IS NULL OR d.status = :status) " +
           "ORDER BY d.createdAt DESC")
    List<Document> searchDocuments(@Param("searchTerm") String searchTerm,
                                  @Param("documentType") Document.DocumentType documentType,
                                  @Param("status") Document.DocumentStatus status);
}
