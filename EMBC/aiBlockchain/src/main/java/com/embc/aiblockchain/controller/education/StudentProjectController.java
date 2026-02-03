package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentProjectDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-projects")
public class StudentProjectController {
    @Autowired
    private StudentProjectService studentProjectService;

    @PostMapping
    public ResponseEntity<StudentProjectDTO> createStudentProject(@RequestBody StudentProjectDTO projectDTO) {
        StudentProjectDTO createdProject = studentProjectService.createStudentProject(projectDTO);
        return new ResponseEntity<>(createdProject, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentProjectDTO> getStudentProjectById(@PathVariable Long id) {
        StudentProjectDTO project = studentProjectService.getStudentProjectById(id);
        return ResponseEntity.ok(project);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentProjectDTO>> getStudentProjectsByStudentId(@PathVariable Long studentId) {
        List<StudentProjectDTO> projects = studentProjectService.getStudentProjectsByStudentId(studentId);
        return ResponseEntity.ok(projects);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentProjectDTO> updateStudentProject(
            @PathVariable Long id,
            @RequestBody StudentProjectDTO projectDTO) {
        StudentProjectDTO updatedProject = studentProjectService.updateStudentProject(id, projectDTO);
        return ResponseEntity.ok(updatedProject);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentProject(@PathVariable Long id) {
        studentProjectService.deleteStudentProject(id);
        return ResponseEntity.noContent().build();
    }
}
