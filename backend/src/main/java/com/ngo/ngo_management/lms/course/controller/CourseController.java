package com.ngo.ngo_management.lms.course.controller;

import com.ngo.ngo_management.lms.course.dto.CourseRequest;
import com.ngo.ngo_management.lms.course.dto.CourseResponse;
import com.ngo.ngo_management.lms.course.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(courseService.createCourse(request, email));
    }

    @GetMapping("/published")
    public ResponseEntity<List<CourseResponse>> getAllPublished() {
        return ResponseEntity.ok(courseService.getAllPublishedCourses());
    }

    @GetMapping("/my")
    public ResponseEntity<List<CourseResponse>> getMyCourses(
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(courseService.getMyCourses(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(courseService.updateCourse(id, request, email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        courseService.deleteCourse(id, email);
        return ResponseEntity.noContent().build();
    }
}
