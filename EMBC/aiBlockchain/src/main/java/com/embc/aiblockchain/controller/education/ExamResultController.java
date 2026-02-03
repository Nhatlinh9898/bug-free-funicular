package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.config.EducationApiDocumentation;
import com.embc.aiblockchain.dto.education.ExamResultDTO;
import com.embc.aiblockchain.dto.education.QuestionStatisticsDTO;
import com.embc.aiblockchain.service.education.ExamResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing exam results.
 */
@RestController
@RequestMapping("/api/education/exam-results")
@Tag(name = "Exam Results", description = "APIs for managing and analyzing exam results")
public class ExamResultController {

    private final ExamResultService examResultService;

    @Autowired
    public ExamResultController(ExamResultService examResultService) {
        this.examResultService = examResultService;
    }

    @EducationApiDocumentation(
        summary = "Get exam result by ID",
        description = "Retrieves detailed exam result by its ID",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved exam result",
                content = @Content(schema = @Schema(implementation = ExamResultDTO.class))),
            @ApiResponse(responseCode = "404", description = "Exam result not found")
        }
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ExamResultDTO> getExamResultById(
            @Parameter(description = "ID of the exam result to retrieve", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(examResultService.getExamResultById(id));
    }

    @EducationApiDocumentation(
        summary = "Get results for a specific exam",
        description = "Retrieves paginated results for a specific exam with optional filtering",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved exam results",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExamResultDTO.class))))
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam", required = true, in = ParameterIn.QUERY),
            @Parameter(name = "classId", description = "Filter by class ID", in = ParameterIn.QUERY),
            @Parameter(name = "studentId", description = "Filter by student ID", in = ParameterIn.QUERY),
            @Parameter(name = "passed", description = "Filter by pass/fail status", in = ParameterIn.QUERY),
            @Parameter(name = "startDate", description = "Filter by start date (ISO date time)", in = ParameterIn.QUERY),
            @Parameter(name = "endDate", description = "Filter by end date (ISO date time)", in = ParameterIn.QUERY)
        }
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<Page<ExamResultDTO>> getExamResults(
            @RequestParam Long examId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Boolean passed,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Pageable pageable) {
        return ResponseEntity.ok(examResultService.getExamResults(
                examId, classId, studentId, passed, startDate, endDate, pageable));
    }

    @EducationApiDocumentation(
        summary = "Get student's exam results",
        description = "Retrieves paginated exam results for the authenticated student",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved student's exam results",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExamResultDTO.class))))
        },
        parameters = {
            @Parameter(name = "examId", description = "Filter by exam ID", in = ParameterIn.QUERY),
            @Parameter(name = "passed", description = "Filter by pass/fail status", in = ParameterIn.QUERY),
            @Parameter(name = "startDate", description = "Filter by start date (ISO date time)", in = ParameterIn.QUERY),
            @Parameter(name = "endDate", description = "Filter by end date (ISO date time)", in = ParameterIn.QUERY)
        }
    )
    @GetMapping("/my-results")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Page<ExamResultDTO>> getMyExamResults(
            @RequestParam(required = false) Long examId,
            @RequestParam(required = false) Boolean passed,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Pageable pageable) {
        return ResponseEntity.ok(examResultService.getMyExamResults(examId, passed, startDate, endDate, pageable));
    }

    @EducationApiDocumentation(
        summary = "Get class statistics for an exam",
        description = "Retrieves aggregated statistics for a class on a specific exam",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved class statistics",
                content = @Content(schema = @Schema(implementation = ExamResultDTO.class)))
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam", required = true, in = ParameterIn.PATH),
            @Parameter(name = "classId", description = "ID of the class", required = true, in = ParameterIn.PATH)
        }
    )
    @GetMapping("/exam/{examId}/class/{classId}/statistics")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ExamResultDTO> getClassExamStatistics(
            @PathVariable Long examId,
            @PathVariable Long classId) {
        return ResponseEntity.ok(examResultService.getClassExamStatistics(examId, classId));
    }

    @EducationApiDocumentation(
        summary = "Get question statistics",
        description = "Retrieves detailed statistics for a specific question across all attempts",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved question statistics",
                content = @Content(schema = @Schema(implementation = QuestionStatisticsDTO.class)))
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam", required = true, in = ParameterIn.PATH),
            @Parameter(name = "questionId", description = "ID of the question", required = true, in = ParameterIn.PATH)
        }
    )
    @GetMapping("/exam/{examId}/questions/{questionId}/statistics")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<QuestionStatisticsDTO> getQuestionStatistics(
            @PathVariable Long examId,
            @PathVariable Long questionId) {
        return ResponseEntity.ok(examResultService.getQuestionStatistics(examId, questionId));
    }

    @EducationApiDocumentation(
        summary = "Export exam results",
        description = "Exports exam results in the specified format (e.g., PDF, Excel, CSV)",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully exported exam results")
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam", required = true, in = ParameterIn.QUERY),
            @Parameter(name = "classId", description = "Filter by class ID", in = ParameterIn.QUERY),
            @Parameter(name = "format", description = "Export format (PDF, EXCEL, CSV)", required = true, in = ParameterIn.QUERY)
        }
    )
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<Resource> exportExamResults(
            @RequestParam Long examId,
            @RequestParam(required = false) Long classId,
            @RequestParam String format) {
        
        Map.Entry<String, byte[]> exportData = examResultService.exportExamResults(examId, classId, format);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + exportData.getKey() + "\"")
                .body(new ByteArrayResource(exportData.getValue()));
    }

    @EducationApiDocumentation(
        summary = "Recalculate exam results",
        description = "Recalculates results for a specific exam (e.g., after changing answer key)",
        responses = {
            @ApiResponse(responseCode = "202", description = "Recalculation started")
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam to recalculate", required = true, in = ParameterIn.PATH)
        }
    )
    @PostMapping("/exam/{examId}/recalculate")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void recalculateExamResults(@PathVariable Long examId) {
        examResultService.recalculateExamResults(examId);
    }

    @EducationApiDocumentation(
        summary = "Update result feedback",
        description = "Updates feedback for a specific exam result",
        responses = {
            @ApiResponse(responseCode = "200", description = "Feedback updated successfully",
                content = @Content(schema = @Schema(implementation = ExamResultDTO.class))),
            @ApiResponse(responseCode = "404", description = "Exam result not found")
        }
    )
    @PutMapping("/{id}/feedback")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ExamResultDTO> updateResultFeedback(
            @Parameter(description = "ID of the exam result", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Feedback details", required = true)
            @Valid @RequestBody Map<String, String> feedback) {
        return ResponseEntity.ok(examResultService.updateResultFeedback(id, feedback.get("feedback")));
    }

    @EducationApiDocumentation(
        summary = "Release results to students",
        description = "Releases exam results to students (makes them visible to students)",
        responses = {
            @ApiResponse(responseCode = "200", description = "Results released successfully")
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam", required = true, in = ParameterIn.PATH),
            @Parameter(name = "classId", description = "ID of the class (optional)", in = ParameterIn.QUERY)
        }
    )
    @PostMapping("/exam/{examId}/release")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<Void> releaseResults(
            @PathVariable Long examId,
            @RequestParam(required = false) Long classId) {
        examResultService.releaseResults(examId, classId);
        return ResponseEntity.ok().build();
    }

    @EducationApiDocumentation(
        summary = "Withhold results from students",
        description = "Withholds exam results from students (makes them hidden to students)",
        responses = {
            @ApiResponse(responseCode = "200", description = "Results withheld successfully")
        },
        parameters = {
            @Parameter(name = "examId", description = "ID of the exam", required = true, in = ParameterIn.PATH),
            @Parameter(name = "classId", description = "ID of the class (optional)", in = ParameterIn.QUERY)
        }
    )
    @PostMapping("/exam/{examId}/withhold")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<Void> withholdResults(
            @PathVariable Long examId,
            @RequestParam(required = false) Long classId) {
        examResultService.withholdResults(examId, classId);
        return ResponseEntity.ok().build();
    }
}
