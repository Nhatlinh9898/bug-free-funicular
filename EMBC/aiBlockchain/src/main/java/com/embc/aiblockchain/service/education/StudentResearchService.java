package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentResearchDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentResearchMapper;
import com.embc.aiblockchain.model.education.StudentResearch;
import com.embc.aiblockchain.repository.education.StudentResearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentResearchService {
    @Autowired
    private StudentResearchRepository studentResearchRepository;

    @Autowired
    private StudentResearchMapper studentResearchMapper;

    @Transactional
    public StudentResearchDTO createStudentResearch(StudentResearchDTO researchDTO) {
        StudentResearch research = studentResearchMapper.toEntity(researchDTO);
        StudentResearch savedResearch = studentResearchRepository.save(research);
        return studentResearchMapper.toDto(savedResearch);
    }

    @Transactional(readOnly = true)
    public StudentResearchDTO getStudentResearchById(Long id) {
        return studentResearchRepository.findById(id)
                .map(studentResearchMapper::toDto)
                .orElseThrow(() -> new EducationException("Student research not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentResearchDTO> getStudentResearchesByStudentId(Long studentId) {
        return studentResearchRepository.findByStudentId(studentId)
                .map(studentResearchMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentResearchDTO updateStudentResearch(Long id, StudentResearchDTO researchDTO) {
        StudentResearch existingResearch = studentResearchRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student research not found", HttpStatus.NOT_FOUND));

        StudentResearch updatedResearch = studentResearchMapper.toEntity(researchDTO);
        updatedResearch.setId(id);
        
        StudentResearch savedResearch = studentResearchRepository.save(updatedResearch);
        return studentResearchMapper.toDto(savedResearch);
    }

    @Transactional
    public void deleteStudentResearch(Long id) {
        if (!studentResearchRepository.existsById(id)) {
            throw new EducationException("Student research not found", HttpStatus.NOT_FOUND);
        }
        studentResearchRepository.deleteById(id);
    }
}
