package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long>, JpaSpecificationExecutor<Document> {
    List<Document> findByStudentId(Long studentId);
    List<Document> findByTeacherId(Long teacherId);
    List<Document> findByCourseId(Long courseId);
    List<Document> findByDocumentType(Document.DocumentType documentType);
    boolean existsByFileName(String fileName);
}
