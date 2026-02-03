package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceCommentDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceCommentMapper;
import com.embc.aiblockchain.model.education.AcademicResourceComment;
import com.embc.aiblockchain.repository.education.AcademicResourceCommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceCommentService {
    @Autowired
    private AcademicResourceCommentRepository academicResourceCommentRepository;

    @Autowired
    private AcademicResourceCommentMapper academicResourceCommentMapper;

    @Transactional
    public AcademicResourceCommentDTO createAcademicResourceComment(AcademicResourceCommentDTO commentDTO) {
        AcademicResourceComment comment = academicResourceCommentMapper.toEntity(commentDTO);
        AcademicResourceComment savedComment = academicResourceCommentRepository.save(comment);
        return academicResourceCommentMapper.toDto(savedComment);
    }

    @Transactional(readOnly = true)
    public AcademicResourceCommentDTO getAcademicResourceCommentById(Long id) {
        return academicResourceCommentRepository.findById(id)
                .map(academicResourceCommentMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource comment not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceCommentDTO> getAcademicResourceCommentsByResourceId(Long resourceId) {
        return academicResourceCommentRepository.findByResourceId(resourceId)
                .map(academicResourceCommentMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceCommentDTO updateAcademicResourceComment(Long id, AcademicResourceCommentDTO commentDTO) {
        AcademicResourceComment existingComment = academicResourceCommentRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource comment not found", HttpStatus.NOT_FOUND));

        AcademicResourceComment updatedComment = academicResourceCommentMapper.toEntity(commentDTO);
        updatedComment.setId(id);
        
        AcademicResourceComment savedComment = academicResourceCommentRepository.save(updatedComment);
        return academicResourceCommentMapper.toDto(savedComment);
    }

    @Transactional
    public void deleteAcademicResourceComment(Long id) {
        if (!academicResourceCommentRepository.existsById(id)) {
            throw new EducationException("Academic resource comment not found", HttpStatus.NOT_FOUND);
        }
        academicResourceCommentRepository.deleteById(id);
    }
}
