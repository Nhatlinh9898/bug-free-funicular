package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceDownloadDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceDownloadMapper;
import com.embc.aiblockchain.model.education.AcademicResourceDownload;
import com.embc.aiblockchain.repository.education.AcademicResourceDownloadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceDownloadService {
    @Autowired
    private AcademicResourceDownloadRepository academicResourceDownloadRepository;

    @Autowired
    private AcademicResourceDownloadMapper academicResourceDownloadMapper;

    @Transactional
    public AcademicResourceDownloadDTO createAcademicResourceDownload(AcademicResourceDownloadDTO downloadDTO) {
        AcademicResourceDownload download = academicResourceDownloadMapper.toEntity(downloadDTO);
        AcademicResourceDownload savedDownload = academicResourceDownloadRepository.save(download);
        return academicResourceDownloadMapper.toDto(savedDownload);
    }

    @Transactional(readOnly = true)
    public AcademicResourceDownloadDTO getAcademicResourceDownloadById(Long id) {
        return academicResourceDownloadRepository.findById(id)
                .map(academicResourceDownloadMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource download not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceDownloadDTO> getAcademicResourceDownloadsByResourceId(Long resourceId) {
        return academicResourceDownloadRepository.findByResourceId(resourceId)
                .map(academicResourceDownloadMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceDownloadDTO updateAcademicResourceDownload(Long id, AcademicResourceDownloadDTO downloadDTO) {
        AcademicResourceDownload existingDownload = academicResourceDownloadRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource download not found", HttpStatus.NOT_FOUND));

        AcademicResourceDownload updatedDownload = academicResourceDownloadMapper.toEntity(downloadDTO);
        updatedDownload.setId(id);
        
        AcademicResourceDownload savedDownload = academicResourceDownloadRepository.save(updatedDownload);
        return academicResourceDownloadMapper.toDto(savedDownload);
    }

    @Transactional
    public void deleteAcademicResourceDownload(Long id) {
        if (!academicResourceDownloadRepository.existsById(id)) {
            throw new EducationException("Academic resource download not found", HttpStatus.NOT_FOUND);
        }
        academicResourceDownloadRepository.deleteById(id);
    }
}
