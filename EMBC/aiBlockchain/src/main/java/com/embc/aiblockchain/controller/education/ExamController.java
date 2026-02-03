package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.config.EducationApiDocumentation;
import com.embc.aiblockchain.dto.education.ExamDTO;
import com.embc.aiblockchain.dto.education.ExamQuestionDTO;
import com.embc.aiblockchain.service.education.ExamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing exams.
 */
@RestController
@RequestMapping("/api/education/exams")
@RequiredArgsConstructor
@Tag(name = "Exam Management", description = "APIs for managing exams")
public class ExamController {

    private final ExamService examService;

    @GetMapping
    @EducationApiDocumentation(
        summary = "Get all exams",
        description = "Retrieves a paginated list of all exams.",
        operationId = "getAllExams"
    )
    @EducationApiDocumentation.PaginationParams
    public ResponseEntity<Page<ExamDTO>> getAllExams(Pageable pageable) {
        return ResponseEntity.ok(examService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @EducationApiDocumentation(
        summary = "Get exam by ID",
        description = "Retrieves an exam by its ID.",
        operationId = "getExamById"
    )
    public ResponseEntity<ExamDTO> getExamById(
            @EducationApiDocumentation.IdParam @PathVariable Long id) {
        return ResponseEntity.ok(examService.findById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @EducationApiDocumentation(
        summary = "Create a new exam",
        description = "Creates a new exam with the provided details.",
        operationId = "createExam"
    )
    public ResponseEntity<ExamDTO> createExam(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Exam details",
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @Valid @RequestBody ExamDTO examDTO) {
        return ResponseEntity.ok(examService.createExam(examDTO));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @EducationApiDocumentation(
        summary = "Update an exam",
        description = "Updates an existing exam with the provided details.",
        operationId = "updateExam"
    )
    public ResponseEntity<ExamDTO> updateExam(
            @EducationApiDocumentation.IdParam @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Updated exam details",
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @Valid @RequestBody ExamDTO examDTO) {
        return ResponseEntity.ok(examService.updateExam(id, examDTO));
    }

    @DeleteMapping("/{id}")
    @EducationApiDocumentation(
        summary = "Delete an exam",
        description = "Deletes an exam with the specified ID.",
        operationId = "deleteExam"
    )
    public ResponseEntity<Void> deleteExam(
            @EducationApiDocumentation.IdParam @PathVariable Long id) {
        examService.deleteExam(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/course/{courseId}")
    @EducationApiDocumentation(
        summary = "Get exams by course",
        description = "Retrieves all exams for a specific course.",
        operationId = "getExamsByCourse"
    )
    @EducationApiDocumentation.PaginationParams
    public ResponseEntity<Page<ExamDTO>> getExamsByCourse(
            @EducationApiDocumentation.CourseIdParam @PathVariable Long courseId, 
            Pageable pageable) {
        return ResponseEntity.ok(examService.findByCourseId(courseId, pageable));
    }

    @GetMapping("/date-range")
    @EducationApiDocumentation(
        summary = "Get exams by date range",
        description = "Retrieves all exams scheduled within the specified date range.",
        operationId = "getExamsByDateRange"
    )
    @EducationApiDocumentation.PaginationParams
    @EducationApiDocumentation.DateRangeParams
    public ResponseEntity<Page<ExamDTO>> getExamsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        return ResponseEntity.ok(examService.findByDateRange(startDate, endDate, pageable));
    }

    @PostMapping(value = "/{examId}/questions", consumes = MediaType.APPLICATION_JSON_VALUE)
    @EducationApiDocumentation(
        summary = "Add a question to an exam",
        description = "Adds a new question to the specified exam.",
        operationId = "addQuestionToExam"
    )
    public ResponseEntity<ExamQuestionDTO> addQuestion(
            @EducationApiDocumentation.IdParam @PathVariable Long examId, 
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Question details",
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @Valid @RequestBody ExamQuestionDTO questionDTO) {
        return ResponseEntity.ok(examService.addQuestion(examId, questionDTO));
    }

    @PutMapping(value = "/questions/{questionId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @EducationApiDocumentation(
        summary = "Update an exam question",
        description = "Updates an existing question in an exam.",
        operationId = "updateExamQuestion"
    )
    public ResponseEntity<ExamQuestionDTO> updateQuestion(
            @EducationApiDocumentation.IdParam @PathVariable Long questionId, 
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Updated question details",
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @Valid @RequestBody ExamQuestionDTO questionDTO) {
        return ResponseEntity.ok(examService.updateQuestion(questionId, questionDTO));
    }

    @DeleteMapping("/questions/{questionId}")
    @EducationApiDocumentation(
        summary = "Delete a question",
        description = "Deletes a question from an exam.",
        operationId = "deleteQuestion"
    )
    public ResponseEntity<Void> deleteQuestion(
            @EducationApiDocumentation.IdParam @PathVariable Long questionId) {
        examService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{examId}/publish")
    @EducationApiDocumentation(
        summary = "Publish an exam",
        description = "Publishes an exam, making it visible to students.",
        operationId = "publishExam"
    )
    public ResponseEntity<ExamDTO> publishExam(
            @EducationApiDocumentation.IdParam @PathVariable Long examId) {
        return ResponseEntity.ok(examService.publishExam(examId));
    }

    @PostMapping("/{examId}/cancel")
    @EducationApiDocumentation(
        summary = "Cancel an exam",
        description = "Cancels a scheduled exam with the specified reason.",
        operationId = "cancelExam"
    )
    public ResponseEntity<ExamDTO> cancelExam(
            @EducationApiDocumentation.IdParam @PathVariable Long examId, 
            @RequestParam(required = true) String reason) {
        return ResponseEntity.ok(examService.cancelExam(examId, reason));
    }

    @PostMapping("/{examId}/register/{studentId}")
    @EducationApiDocumentation(
        summary = "Register a student for an exam",
        description = "Registers a student to take the specified exam.",
        operationId = "registerStudentForExam"
    )
    public ResponseEntity<Void> registerStudentForExam(
            @EducationApiDocumentation.IdParam @PathVariable Long examId, 
            @EducationApiDocumentation.StudentIdParam @PathVariable Long studentId) {
        examService.registerStudent(examId, studentId);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/{examId}/submit/{studentId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @EducationApiDocumentation(
        summary = "Submit exam answers",
        description = "Submits a student's answers for an exam.",
        operationId = "submitExam"
    )
    public ResponseEntity<Void> submitExam(
            @EducationApiDocumentation.IdParam @PathVariable Long examId, 
            @EducationApiDocumentation.StudentIdParam @PathVariable Long studentId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Map of question IDs to student answers",
                required = true,
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @RequestBody Map<Long, String> answers) {
        examService.submitExam(examId, studentId, answers);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/import/questions/{examId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @EducationApiDocumentation(
        summary = "Import questions from file",
        description = "Imports exam questions from a file (supports CSV, Excel formats).",
        operationId = "importQuestionsFromFile"
    )
    public ResponseEntity<Void> importQuestionsFromFile(
            @EducationApiDocumentation.IdParam @PathVariable Long examId,
            @EducationApiDocumentation.FileUploadParam
            @RequestParam("file") MultipartFile file) {
        examService.importQuestionsFromFile(examId, file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/export/questions/{examId}")
    @EducationApiDocumentation(
        summary = "Export questions to file",
        description = "Exports exam questions to an Excel file.",
        operationId = "exportQuestionsToFile"
    )
    public ResponseEntity<byte[]> exportQuestionsToFile(
            @EducationApiDocumentation.IdParam @PathVariable Long examId) {
        byte[] fileContent = examService.exportQuestionsToFile(examId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=exam_" + examId + "_questions.xlsx")
                .body(fileContent);
    }
}
