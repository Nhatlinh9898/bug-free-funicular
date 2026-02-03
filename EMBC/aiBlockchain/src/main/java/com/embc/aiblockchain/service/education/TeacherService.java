package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.TeacherDTO;
import com.embc.aiblockchain.exception.ResourceExistsException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.education.Teacher;
import com.embc.aiblockchain.repository.education.TeacherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public interface TeacherService extends BaseService<TeacherDTO, Long> {
    TeacherDTO findByTeacherCode(String teacherCode);
    Page<TeacherDTO> search(String keyword, Pageable pageable);
}

@Slf4j
@Service
@RequiredArgsConstructor
class TeacherServiceImpl implements TeacherService {
    private final TeacherRepository teacherRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public TeacherDTO create(TeacherDTO dto) {
        log.info("Creating teacher: {}", dto);
        
        // Check if teacher code already exists
        if (teacherRepository.existsByTeacherCode(dto.getTeacherCode())) {
            throw new ResourceExistsException("Teacher", "teacherCode", dto.getTeacherCode());
        }
        
        // Check if email already exists
        if (StringUtils.hasText(dto.getEmail()) && teacherRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceExistsException("Teacher", "email", dto.getEmail());
        }
        
        // Check if identification number already exists
        if (StringUtils.hasText(dto.getIdentificationNumber()) && 
            teacherRepository.existsByIdentificationNumber(dto.getIdentificationNumber())) {
            throw new ResourceExistsException("Teacher", "identificationNumber", dto.getIdentificationNumber());
        }
        
        Teacher teacher = modelMapper.map(dto, Teacher.class);
        Teacher saved = teacherRepository.save(teacher);
        return toDto(saved);
    }

    @Override
    @Transactional
    public TeacherDTO update(Long id, TeacherDTO dto) {
        log.info("Updating teacher with id: {}", id);
        
        Teacher existing = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", "id", id));
        
        // Check if teacher code is being changed and if the new code already exists
        if (!existing.getTeacherCode().equals(dto.getTeacherCode()) && 
            teacherRepository.existsByTeacherCode(dto.getTeacherCode())) {
            throw new ResourceExistsException("Teacher", "teacherCode", dto.getTeacherCode());
        }
        
        // Check if email is being changed and if the new email already exists
        if (dto.getEmail() != null && !dto.getEmail().equals(existing.getEmail()) && 
            teacherRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceExistsException("Teacher", "email", dto.getEmail());
        }
        
        // Check if identification number is being changed and if the new one already exists
        if (dto.getIdentificationNumber() != null && 
            !dto.getIdentificationNumber().equals(existing.getIdentificationNumber()) && 
            teacherRepository.existsByIdentificationNumber(dto.getIdentificationNumber())) {
            throw new ResourceExistsException("Teacher", "identificationNumber", dto.getIdentificationNumber());
        }
        
        modelMapper.map(dto, existing);
        Teacher updated = teacherRepository.save(existing);
        return toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherDTO getById(Long id) {
        log.debug("Getting teacher by id: {}", id);
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", "id", id));
        return toDto(teacher);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting teacher with id: {}", id);
        if (!teacherRepository.existsById(id)) {
            throw new ResourceNotFoundException("Teacher", "id", id);
        }
        teacherRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeacherDTO> findAll(Pageable pageable) {
        log.debug("Finding all teachers with pagination");
        return teacherRepository.findAll(pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherDTO> findAll() {
        log.debug("Finding all teachers");
        return teacherRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherDTO findByTeacherCode(String teacherCode) {
        log.debug("Getting teacher by code: {}", teacherCode);
        return teacherRepository.findByTeacherCode(teacherCode)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", "teacherCode", teacherCode));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeacherDTO> search(String keyword, Pageable pageable) {
        log.debug("Searching teachers with keyword: {}", keyword);
        
        Specification<Teacher> spec = (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(keyword)) {
                return criteriaBuilder.conjunction();
            }
            
            String searchTerm = "%" + keyword.toLowerCase() + "%";
            
            List<Predicate> predicates = new ArrayList<>();
            
            // Search in teacher code
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("teacherCode")), searchTerm));
            
            // Search in first name and last name
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("firstName")), searchTerm));
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("lastName")), searchTerm));
            
            // Search in email
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("email")), searchTerm));
            
            // Search in identification number
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("identificationNumber")), searchTerm));
            
            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
        
        return teacherRepository.findAll(spec, pageable)
                .map(this::toDto);
    }
    
    private TeacherDTO toDto(Teacher teacher) {
        TeacherDTO dto = modelMapper.map(teacher, TeacherDTO.class);
        
        // Map additional fields if needed
        if (teacher.getCourses() != null) {
            dto.setCourseIds(teacher.getCourses().stream()
                    .map(course -> course.getId())
                    .collect(Collectors.toSet()));
        }
        
        return dto;
    }
}
