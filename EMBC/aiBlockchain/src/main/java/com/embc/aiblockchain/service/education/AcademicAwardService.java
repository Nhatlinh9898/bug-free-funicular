package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicAwardDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicAwardMapper;
import com.embc.aiblockchain.model.education.AcademicAward;
import com.embc.aiblockchain.repository.education.AcademicAwardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicAwardService {
    @Autowired
    private AcademicAwardRepository academicAwardRepository;

    @Autowired
    private AcademicAwardMapper academicAwardMapper;

    @Transactional
    public AcademicAwardDTO createAcademicAward(AcademicAwardDTO awardDTO) {
        AcademicAward award = academicAwardMapper.toEntity(awardDTO);
        AcademicAward savedAward = academicAwardRepository.save(award);
        return academicAwardMapper.toDto(savedAward);
    }

    @Transactional(readOnly = true)
    public AcademicAwardDTO getAcademicAwardById(Long id) {
        return academicAwardRepository.findById(id)
                .map(academicAwardMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic award not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicAwardDTO> getAcademicAwardsByStudentId(Long studentId) {
        return academicAwardRepository.findByStudentId(studentId)
                .map(academicAwardMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicAwardDTO updateAcademicAward(Long id, AcademicAwardDTO awardDTO) {
        AcademicAward existingAward = academicAwardRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic award not found", HttpStatus.NOT_FOUND));

        AcademicAward updatedAward = academicAwardMapper.toEntity(awardDTO);
        updatedAward.setId(id);
        
        AcademicAward savedAward = academicAwardRepository.save(updatedAward);
        return academicAwardMapper.toDto(savedAward);
    }

    @Transactional
    public void deleteAcademicAward(Long id) {
        if (!academicAwardRepository.existsById(id)) {
            throw new EducationException("Academic award not found", HttpStatus.NOT_FOUND);
        }
        academicAwardRepository.deleteById(id);
    }
}
