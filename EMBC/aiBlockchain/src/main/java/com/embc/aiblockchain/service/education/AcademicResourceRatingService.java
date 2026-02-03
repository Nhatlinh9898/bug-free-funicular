package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceRatingDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceRatingMapper;
import com.embc.aiblockchain.model.education.AcademicResourceRating;
import com.embc.aiblockchain.repository.education.AcademicResourceRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceRatingService {
    @Autowired
    private AcademicResourceRatingRepository academicResourceRatingRepository;

    @Autowired
    private AcademicResourceRatingMapper academicResourceRatingMapper;

    @Transactional
    public AcademicResourceRatingDTO createAcademicResourceRating(AcademicResourceRatingDTO ratingDTO) {
        AcademicResourceRating rating = academicResourceRatingMapper.toEntity(ratingDTO);
        AcademicResourceRating savedRating = academicResourceRatingRepository.save(rating);
        return academicResourceRatingMapper.toDto(savedRating);
    }

    @Transactional(readOnly = true)
    public AcademicResourceRatingDTO getAcademicResourceRatingById(Long id) {
        return academicResourceRatingRepository.findById(id)
                .map(academicResourceRatingMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource rating not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceRatingDTO> getAcademicResourceRatingsByResourceId(Long resourceId) {
        return academicResourceRatingRepository.findByResourceId(resourceId)
                .map(academicResourceRatingMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceRatingDTO updateAcademicResourceRating(Long id, AcademicResourceRatingDTO ratingDTO) {
        AcademicResourceRating existingRating = academicResourceRatingRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource rating not found", HttpStatus.NOT_FOUND));

        AcademicResourceRating updatedRating = academicResourceRatingMapper.toEntity(ratingDTO);
        updatedRating.setId(id);
        
        AcademicResourceRating savedRating = academicResourceRatingRepository.save(updatedRating);
        return academicResourceRatingMapper.toDto(savedRating);
    }

    @Transactional
    public void deleteAcademicResourceRating(Long id) {
        if (!academicResourceRatingRepository.existsById(id)) {
            throw new EducationException("Academic resource rating not found", HttpStatus.NOT_FOUND);
        }
        academicResourceRatingRepository.deleteById(id);
    }
}
