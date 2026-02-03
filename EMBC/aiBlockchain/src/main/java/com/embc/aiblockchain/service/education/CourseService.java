package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.CourseDTO;
import com.embc.aiblockchain.exception.ResourceExistsException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.education.Course;
import com.embc.aiblockchain.repository.education.CourseRepository;
import com.embc.aiblockchain.repository.education.MajorRepository;
import com.embc.aiblockchain.repository.education.AcademicProgramRepository;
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

public interface CourseService extends BaseService<CourseDTO, Long> {
    CourseDTO findByCode(String code);
    Page<CourseDTO> findByProgramId(Long programId, Pageable pageable);
    Page<CourseDTO> findByMajorId(Long majorId, Pageable pageable);
    Page<CourseDTO> search(String keyword, Pageable pageable);
}

@Slf4j
@Service
@RequiredArgsConstructor
class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;
    private final AcademicProgramRepository programRepository;
    private final MajorRepository majorRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public CourseDTO create(CourseDTO dto) {
        log.info("Creating course: {}", dto);
        
        if (courseRepository.existsByCode(dto.getCode())) {
            throw new ResourceExistsException("Course", "code", dto.getCode());
        }
        
        Course course = modelMapper.map(dto, Course.class);
        
        // Set program
        course.setProgram(programRepository.findById(dto.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("AcademicProgram", "id", dto.getProgramId())));
        
        // Set major if provided
        if (dto.getMajorId() != null) {
            course.setMajor(majorRepository.findById(dto.getMajorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Major", "id", dto.getMajorId())));
        }
        
        Course saved = courseRepository.save(course);
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDTO getById(Long id) {
        log.debug("Getting course by id: {}", id);
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
        return toDto(course);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting course with id: {}", id);
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course", "id", id);
        }
        courseRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDTO> findAll(Pageable pageable) {
        log.debug("Finding all courses with pagination");
        return courseRepository.findAll(pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDTO> findAll() {
        log.debug("Finding all courses");
        return courseRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDTO findByCode(String code) {
        log.debug("Getting course by code: {}", code);
        return courseRepository.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "code", code));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDTO> findByProgramId(Long programId, Pageable pageable) {
        log.debug("Finding courses by program id: {}", programId);
        return courseRepository.findByProgramId(programId, pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDTO> findByMajorId(Long majorId, Pageable pageable) {
        log.debug("Finding courses by major id: {}", majorId);
        return courseRepository.findByMajorId(majorId, pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDTO> search(String keyword, Pageable pageable) {
        log.debug("Searching courses with keyword: {}", keyword);
        
        Specification<Course> spec = (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(keyword)) {
                return criteriaBuilder.conjunction();
            }
            
            String searchTerm = "%" + keyword.toLowerCase() + "%";
            List<Predicate> predicates = new ArrayList<>();
            
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("code")), searchTerm));
            
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")), searchTerm));
            
            predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.get("description")), searchTerm));
            
            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
        
        return courseRepository.findAll(spec, pageable)
                .map(this::toDto);
    }
    
    private CourseDTO toDto(Course course) {
        CourseDTO dto = modelMapper.map(course, CourseDTO.class);
        
        // Map additional fields
        if (course.getProgram() != null) {
            dto.setProgramName(course.getProgram().getName());
        }
        
        if (course.getMajor() != null) {
            dto.setMajorName(course.getMajor().getName());
        }
        
        return dto;
    }

    @Override
    public CourseDTO update(Long id, CourseDTO dto) {
        log.info("Updating course with id: {}", id);
        
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
        
        // Check if code is being changed and if the new code already exists
        if (!existing.getCode().equals(dto.getCode()) && 
            courseRepository.existsByCode(dto.getCode())) {
            throw new ResourceExistsException("Course", "code", dto.getCode());
        }
        
        // Update fields
        existing.setCode(dto.getCode());
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setCredits(dto.getCredits());
        
        // Update program if changed
        if (!existing.getProgram().getId().equals(dto.getProgramId())) {
            existing.setProgram(programRepository.findById(dto.getProgramId())
                    .orElseThrow(() -> new ResourceNotFoundException("AcademicProgram", "id", dto.getProgramId())));
        }
        
        // Update major if changed
        if ((existing.getMajor() == null && dto.getMajorId() != null) ||
            (existing.getMajor() != null && !existing.getMajor().getId().equals(dto.getMajorId()))) {
            existing.setMajor(dto.getMajorId() != null ? 
                    majorRepository.findById(dto.getMajorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Major", "id", dto.getMajorId())) : 
                    null);
        }
        
        Course updated = courseRepository.save(existing);
        return toDto(updated);
    }
}
