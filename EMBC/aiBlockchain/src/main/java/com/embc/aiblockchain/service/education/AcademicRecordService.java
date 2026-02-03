package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicRecordDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicRecordMapper;
import com.embc.aiblockchain.model.education.AcademicRecord;
import com.embc.aiblockchain.repository.education.AcademicRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicRecordService {
    @Autowired
    private AcademicRecordRepository academicRecordRepository;

    @Autowired
    private AcademicRecordMapper academicRecordMapper;

    @Transactional
    public AcademicRecordDTO createAcademicRecord(AcademicRecordDTO recordDTO) {
        AcademicRecord record = academicRecordMapper.toEntity(recordDTO);
        AcademicRecord savedRecord = academicRecordRepository.save(record);
        return academicRecordMapper.toDto(savedRecord);
    }

    @Transactional(readOnly = true)
    public AcademicRecordDTO getAcademicRecordById(Long id) {
        return academicRecordRepository.findById(id)
                .map(academicRecordMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic record not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicRecordDTO> getAcademicRecordsByStudentId(Long studentId) {
        return academicRecordRepository.findByStudentId(studentId)
                .map(academicRecordMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicRecordDTO updateAcademicRecord(Long id, AcademicRecordDTO recordDTO) {
        AcademicRecord existingRecord = academicRecordRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic record not found", HttpStatus.NOT_FOUND));

        AcademicRecord updatedRecord = academicRecordMapper.toEntity(recordDTO);
        updatedRecord.setId(id);
        
        AcademicRecord savedRecord = academicRecordRepository.save(updatedRecord);
        return academicRecordMapper.toDto(savedRecord);
    }

    @Transactional
    public void deleteAcademicRecord(Long id) {
        if (!academicRecordRepository.existsById(id)) {
            throw new EducationException("Academic record not found", HttpStatus.NOT_FOUND);
        }
        academicRecordRepository.deleteById(id);
    }
}
