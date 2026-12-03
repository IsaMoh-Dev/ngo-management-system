package com.ngo.ngo_management.lms.enrollment.controller;

import com.ngo.ngo_management.lms.enrollment.dto.EnrollmentResponse;
import com.ngo.ngo_management.lms.enrollment.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    // Any logged-in user can enroll
    @PostMapping("/{courseId}")
    public ResponseEntity<EnrollmentResponse> enroll(
            @PathVariable Long courseId,
            Authentication authentication) {
        String username = authentication.getName();
        EnrollmentResponse response = enrollmentService.enrollInCourse(courseId, username);
        return ResponseEntity.ok(response);
    }

    // Any logged-in user can unenroll (sets status to DROPPED)
    @DeleteMapping("/{courseId}")
    public ResponseEntity<String> unenroll(
            @PathVariable Long courseId,
            Authentication authentication) {
        String username = authentication.getName();
        enrollmentService.unenrollFromCourse(courseId, username);
        return ResponseEntity.ok("Successfully unenrolled from course");
    }

    // User sees their own enrollments
    @GetMapping("/my")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments(
            Authentication authentication) {
        String username = authentication.getName();
        List<EnrollmentResponse> enrollments = enrollmentService.getMyEnrollments(username);
        return ResponseEntity.ok(enrollments);
    }

    // Only ADMIN or INSTRUCTOR can see all students in a course
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ResponseEntity<List<EnrollmentResponse>> getCourseStudents(
            @PathVariable Long courseId) {
        List<EnrollmentResponse> students = enrollmentService.getCourseStudents(courseId);
        return ResponseEntity.ok(students);
    }
}
