package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceBookmarkDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceBookmarkMapper;
import com.embc.aiblockchain.model.education.AcademicResourceBookmark;
import com.embc.aiblockchain.repository.education.AcademicResourceBookmarkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceBookmarkService {
    @Autowired
    private AcademicResourceBookmarkRepository academicResourceBookmarkRepository;

    @Autowired
    private AcademicResourceBookmarkMapper academicResourceBookmarkMapper;

    @Transactional
    public AcademicResourceBookmarkDTO createAcademicResourceBookmark(AcademicResourceBookmarkDTO bookmarkDTO) {
        AcademicResourceBookmark bookmark = academicResourceBookmarkMapper.toEntity(bookmarkDTO);
        AcademicResourceBookmark savedBookmark = academicResourceBookmarkRepository.save(bookmark);
        return academicResourceBookmarkMapper.toDto(savedBookmark);
    }

    @Transactional(readOnly = true)
    public AcademicResourceBookmarkDTO getAcademicResourceBookmarkById(Long id) {
        return academicResourceBookmarkRepository.findById(id)
                .map(academicResourceBookmarkMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource bookmark not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceBookmarkDTO> getAcademicResourceBookmarksByStudentId(Long studentId) {
        return academicResourceBookmarkRepository.findByStudentId(studentId)
                .map(academicResourceBookmarkMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceBookmarkDTO updateAcademicResourceBookmark(Long id, AcademicResourceBookmarkDTO bookmarkDTO) {
        AcademicResourceBookmark existingBookmark = academicResourceBookmarkRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource bookmark not found", HttpStatus.NOT_FOUND));

        AcademicResourceBookmark updatedBookmark = academicResourceBookmarkMapper.toEntity(bookmarkDTO);
        updatedBookmark.setId(id);
        
        AcademicResourceBookmark savedBookmark = academicResourceBookmarkRepository.save(updatedBookmark);
        return academicResourceBookmarkMapper.toDto(savedBookmark);
    }

    @Transactional
    public void deleteAcademicResourceBookmark(Long id) {
        if (!academicResourceBookmarkRepository.existsById(id)) {
            throw new EducationException("Academic resource bookmark not found", HttpStatus.NOT_FOUND);
        }
        academicResourceBookmarkRepository.deleteById(id);
    }
}
