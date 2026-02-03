package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.EducationLevelDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.education.EducationLevel;
import com.embc.aiblockchain.repository.education.EducationLevelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

public interface EducationLevelService extends BaseService<EducationLevelDTO, Long> {
    EducationLevelDTO findByCode(String code);
    boolean existsByCode(String code);
}

@Slf4j
@Service
@RequiredArgsConstructor
class EducationLevelServiceImpl implements EducationLevelService {
    private final EducationLevelRepository educationLevelRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public EducationLevelDTO create(EducationLevelDTO dto) {
        log.info("Creating education level: {}", dto);
        
        if (educationLevelRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Education level with code " + dto.getCode() + " already exists");
        }
        
        EducationLevel educationLevel = modelMapper.map(dto, EducationLevel.class);
        EducationLevel saved = educationLevelRepository.save(educationLevel);
        return modelMapper.map(saved, EducationLevelDTO.class);
    }

    @Override
    @Transactional
    public EducationLevelDTO update(Long id, EducationLevelDTO dto) {
        log.info("Updating education level with id: {}", id);
        
        EducationLevel existing = educationLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EducationLevel", "id", id));
        
        // Check if code is being changed and if the new code already exists
        if (!existing.getCode().equals(dto.getCode()) && 
            educationLevelRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Education level with code " + dto.getCode() + " already exists");
        }
        
        modelMapper.map(dto, existing);
        EducationLevel updated = educationLevelRepository.save(existing);
        return modelMapper.map(updated, EducationLevelDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public EducationLevelDTO getById(Long id) {
        log.debug("Getting education level by id: {}", id);
        EducationLevel educationLevel = educationLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EducationLevel", "id", id));
        return modelMapper.map(educationLevel, EducationLevelDTO.class);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting education level with id: {}", id);
        if (!educationLevelRepository.existsById(id)) {
            throw new ResourceNotFoundException("EducationLevel", "id", id);
        }
        educationLevelRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EducationLevelDTO> findAll(Pageable pageable) {
        log.debug("Finding all education levels with pagination");
        return educationLevelRepository.findAll(pageable)
                .map(educationLevel -> modelMapper.map(educationLevel, EducationLevelDTO.class));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationLevelDTO> findAll() {
        log.debug("Finding all education levels");
        return educationLevelRepository.findAll().stream()
                .map(educationLevel -> modelMapper.map(educationLevel, EducationLevelDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EducationLevelDTO findByCode(String code) {
        log.debug("Getting education level by code: {}", code);
        return educationLevelRepository.findByCode(code)
                .map(educationLevel -> modelMapper.map(educationLevel, EducationLevelDTO.class))
                .orElseThrow(() -> new ResourceNotFoundException("EducationLevel", "code", code));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return educationLevelRepository.existsByCode(code);
    }
}
