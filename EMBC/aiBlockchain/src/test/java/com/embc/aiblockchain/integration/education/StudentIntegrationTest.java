package com.embc.aiblockchain.integration.education;

import com.embc.aiblockchain.dto.education.StudentProfileDTO;
import com.embc.aiblockchain.model.education.Student;
import com.embc.aiblockchain.repository.education.StudentRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class StudentIntegrationTest {
    @Autowired
    private StudentRepository studentRepository;

    private static Student testStudent;

    @BeforeAll
    static void setUp() {
        testStudent = new Student();
        testStudent.setName("Test Integration Student");
        testStudent.setEmail("test.integration@student.com");
    }

    @Test
    @Order(1)
    void testCreateStudent() {
        // Act
        Student savedStudent = studentRepository.save(testStudent);

        // Assert
        assertNotNull(savedStudent);
        assertNotNull(savedStudent.getId());
        assertEquals(testStudent.getName(), savedStudent.getName());
    }

    @Test
    @Order(2)
    void testGetStudentById() {
        // Arrange
        Student savedStudent = studentRepository.save(testStudent);

        // Act
        Optional<Student> result = studentRepository.findById(savedStudent.getId());

        // Assert
        assertTrue(result.isPresent());
        assertEquals(savedStudent.getName(), result.get().getName());
    }

    @Test
    @Order(3)
    void testUpdateStudent() {
        // Arrange
        Student savedStudent = studentRepository.save(testStudent);
        String newName = "Updated Integration Student";
        savedStudent.setName(newName);

        // Act
        Student updatedStudent = studentRepository.save(savedStudent);

        // Assert
        assertNotNull(updatedStudent);
        assertEquals(newName, updatedStudent.getName());
    }
}
