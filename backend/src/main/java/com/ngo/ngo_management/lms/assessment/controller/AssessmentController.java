package com.ngo.ngo_management.lms.assessment.controller;

import com.ngo.ngo_management.lms.assessment.dto.*;
import com.ngo.ngo_management.lms.assessment.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    // Only INSTRUCTOR can create an assessment
    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<AssessmentResponse> createAssessment(
            @RequestBody AssessmentRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(assessmentService.createAssessment(request, email));
    }

    // Only INSTRUCTOR can add questions
    @PostMapping("/{assessmentId}/questions")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable Long assessmentId,
            @RequestBody QuestionRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(assessmentService.addQuestion(assessmentId, request, email));
    }

    // Any logged-in user can see assessments for a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<AssessmentResponse>> getAssessmentsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(assessmentService.getAssessmentsByCourse(courseId));
    }

    // Any enrolled user can submit
    @PostMapping("/{assessmentId}/submit")
    public ResponseEntity<SubmissionResponse> submitAssessment(
            @PathVariable Long assessmentId,
            @RequestBody SubmissionRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(assessmentService.submitAssessment(assessmentId, request, email));
    }

    // User sees their own result
    @GetMapping("/{assessmentId}/result")
    public ResponseEntity<SubmissionResponse> getMyResult(
            @PathVariable Long assessmentId,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(assessmentService.getMyResult(assessmentId, email));
    }

    // Only INSTRUCTOR can see all submissions
    @GetMapping("/{assessmentId}/submissions")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<List<SubmissionResponse>> getSubmissions(
            @PathVariable Long assessmentId,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(assessmentService.getAssessmentSubmissions(assessmentId, email));
    }
}
