package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicCalendarDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicCalendarMapper;
import com.embc.aiblockchain.model.education.AcademicCalendar;
import com.embc.aiblockchain.repository.education.AcademicCalendarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicCalendarService {
    @Autowired
    private AcademicCalendarRepository academicCalendarRepository;

    @Autowired
    private AcademicCalendarMapper academicCalendarMapper;

    @Transactional
    public AcademicCalendarDTO createAcademicCalendar(AcademicCalendarDTO calendarDTO) {
        AcademicCalendar calendar = academicCalendarMapper.toEntity(calendarDTO);
        AcademicCalendar savedCalendar = academicCalendarRepository.save(calendar);
        return academicCalendarMapper.toDto(savedCalendar);
    }

    @Transactional(readOnly = true)
    public AcademicCalendarDTO getAcademicCalendarById(Long id) {
        return academicCalendarRepository.findById(id)
                .map(academicCalendarMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic calendar not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicCalendarDTO> getAcademicCalendarsByYear(String academicYear) {
        return academicCalendarRepository.findByAcademicYear(academicYear)
                .map(academicCalendarMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicCalendarDTO updateAcademicCalendar(Long id, AcademicCalendarDTO calendarDTO) {
        AcademicCalendar existingCalendar = academicCalendarRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic calendar not found", HttpStatus.NOT_FOUND));

        AcademicCalendar updatedCalendar = academicCalendarMapper.toEntity(calendarDTO);
        updatedCalendar.setId(id);
        
        AcademicCalendar savedCalendar = academicCalendarRepository.save(updatedCalendar);
        return academicCalendarMapper.toDto(savedCalendar);
    }

    @Transactional
    public void deleteAcademicCalendar(Long id) {
        if (!academicCalendarRepository.existsById(id)) {
            throw new EducationException("Academic calendar not found", HttpStatus.NOT_FOUND);
        }
        academicCalendarRepository.deleteById(id);
    }
}
