package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentProfileDTO;
import com.embc.aiblockchain.model.education.Student;
import com.embc.aiblockchain.repository.education.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class StudentServiceTest {
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetStudentById() {
        // Arrange
        Long studentId = 1L;
        Student student = new Student();
        student.setId(studentId);
        student.setName("Test Student");

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));

        // Act
        StudentProfileDTO result = studentService.getStudentById(studentId);

        // Assert
        assertNotNull(result);
        assertEquals(studentId, result.getBasicInfo().getStudentId());
        verify(studentRepository, times(1)).findById(studentId);
    }

    @Test
    void testCreateStudent() {
        // Arrange
        StudentProfileDTO studentDTO = new StudentProfileDTO();
        studentDTO.getBasicInfo().setStudentId(1L);
        studentDTO.getBasicInfo().setStudentName("New Student");

        Student student = new Student();
        student.setId(1L);
        student.setName("New Student");

        when(studentRepository.save(any(Student.class))).thenReturn(student);

        // Act
        StudentProfileDTO result = studentService.createStudent(studentDTO);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getBasicInfo().getStudentId());
        verify(studentRepository, times(1)).save(any(Student.class));
    }
}
