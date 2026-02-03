package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentDTO;
import com.embc.aiblockchain.exception.ResourceExistsException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.education.Student;
import com.embc.aiblockchain.repository.education.StudentRepository;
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
import java.util.Objects;
import java.util.stream.Collectors;

public interface StudentService extends BaseService<StudentDTO, Long> {
    StudentDTO findByStudentCode(String studentCode);
    Page<StudentDTO> search(String keyword, Pageable pageable);
}

@Slf4j
@Service
@RequiredArgsConstructor
class StudentServiceImpl implements StudentService {
    private final StudentRepository studentRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public StudentDTO create(StudentDTO dto) {
        log.info("Creating student: {}", dto);
        
        // Check if student code already exists
        if (studentRepository.existsByStudentCode(dto.getStudentCode())) {
            throw new ResourceExistsException("Student", "studentCode", dto.getStudentCode());
        }
        
        // Check if email already exists
        if (StringUtils.hasText(dto.getEmail()) && studentRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceExistsException("Student", "email", dto.getEmail());
        }
        
        // Check if identification number already exists
        if (StringUtils.hasText(dto.getIdentificationNumber()) && 
            studentRepository.existsByIdentificationNumber(dto.getIdentificationNumber())) {
            throw new ResourceExistsException("Student", "identificationNumber", dto.getIdentificationNumber());
        }
        
        Student student = modelMapper.map(dto, Student.class);
        Student saved = studentRepository.save(student);
        return toDto(saved);
    }

    @Override
    @Transactional
    public StudentDTO update(Long id, StudentDTO dto) {
        log.info("Updating student with id: {}", id);
        
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        
        // Check if student code is being changed and if the new code already exists
        if (!existing.getStudentCode().equals(dto.getStudentCode()) && 
            studentRepository.existsByStudentCode(dto.getStudentCode())) {
            throw new ResourceExistsException("Student", "studentCode", dto.getStudentCode());
        }
        
        // Check if email is being changed and if the new email already exists
        if (dto.getEmail() != null && !dto.getEmail().equals(existing.getEmail()) && 
            studentRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceExistsException("Student", "email", dto.getEmail());
        }
        
        // Check if identification number is being changed and if the new one already exists
        if (dto.getIdentificationNumber() != null && 
            !dto.getIdentificationNumber().equals(existing.getIdentificationNumber()) && 
            studentRepository.existsByIdentificationNumber(dto.getIdentificationNumber())) {
            throw new ResourceExistsException("Student", "identificationNumber", dto.getIdentificationNumber());
        }
        
        modelMapper.map(dto, existing);
        Student updated = studentRepository.save(existing);
        return toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getById(Long id) {
        log.debug("Getting student by id: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        return toDto(student);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting student with id: {}", id);
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student", "id", id);
        }
        studentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDTO> findAll(Pageable pageable) {
        log.debug("Finding all students with pagination");
        return studentRepository.findAll(pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> findAll() {
        log.debug("Finding all students");
        return studentRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO findByStudentCode(String studentCode) {
        log.debug("Getting student by code: {}", studentCode);
        return studentRepository.findByStudentCode(studentCode)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "studentCode", studentCode));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDTO> search(String keyword, Pageable pageable) {
        log.debug("Searching students with keyword: {}", keyword);
        
        Specification<Student> spec = (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(keyword)) {
                return criteriaBuilder.conjunction();
            }
            
            String searchTerm = "%" + keyword.toLowerCase() + "%";
            
            List<Predicate> predicates = new ArrayList<>();
            
            // Search in student code
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("studentCode")), searchTerm));
            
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
        
        return studentRepository.findAll(spec, pageable)
                .map(this::toDto);
    }
    
    private StudentDTO toDto(Student student) {
        StudentDTO dto = modelMapper.map(student, StudentDTO.class);
        
        // Map additional fields if needed
        if (student.getStudentClass() != null) {
            dto.setClassId(student.getStudentClass().getId());
            dto.setClassName(student.getStudentClass().getName());
        }
        
        if (student.getMajor() != null) {
            dto.setMajorId(student.getMajor().getId());
            dto.setMajorName(student.getMajor().getName());
        }
        
        return dto;
    }
}
