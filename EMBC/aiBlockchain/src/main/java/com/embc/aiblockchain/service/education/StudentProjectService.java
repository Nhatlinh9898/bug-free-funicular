package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentProjectDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentProjectMapper;
import com.embc.aiblockchain.model.education.StudentProject;
import com.embc.aiblockchain.repository.education.StudentProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentProjectService {
    @Autowired
    private StudentProjectRepository studentProjectRepository;

    @Autowired
    private StudentProjectMapper studentProjectMapper;

    @Transactional
    public StudentProjectDTO createStudentProject(StudentProjectDTO projectDTO) {
        StudentProject project = studentProjectMapper.toEntity(projectDTO);
        StudentProject savedProject = studentProjectRepository.save(project);
        return studentProjectMapper.toDto(savedProject);
    }

    @Transactional(readOnly = true)
    public StudentProjectDTO getStudentProjectById(Long id) {
        return studentProjectRepository.findById(id)
                .map(studentProjectMapper::toDto)
                .orElseThrow(() -> new EducationException("Student project not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentProjectDTO> getStudentProjectsByStudentId(Long studentId) {
        return studentProjectRepository.findByStudentId(studentId)
                .map(studentProjectMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentProjectDTO updateStudentProject(Long id, StudentProjectDTO projectDTO) {
        StudentProject existingProject = studentProjectRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student project not found", HttpStatus.NOT_FOUND));

        StudentProject updatedProject = studentProjectMapper.toEntity(projectDTO);
        updatedProject.setId(id);
        
        StudentProject savedProject = studentProjectRepository.save(updatedProject);
        return studentProjectMapper.toDto(savedProject);
    }

    @Transactional
    public void deleteStudentProject(Long id) {
        if (!studentProjectRepository.existsById(id)) {
            throw new EducationException("Student project not found", HttpStatus.NOT_FOUND);
        }
        studentProjectRepository.deleteById(id);
    }
}
