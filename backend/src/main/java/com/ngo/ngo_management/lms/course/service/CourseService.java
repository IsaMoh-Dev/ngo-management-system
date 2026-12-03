package com.ngo.ngo_management.lms.course.service;

import com.ngo.ngo_management.common.exception.ResourceNotFoundException;
import com.ngo.ngo_management.common.exception.UnauthorizedException;
import com.ngo.ngo_management.lms.course.dto.CourseRequest;
import com.ngo.ngo_management.lms.course.dto.CourseResponse;
import com.ngo.ngo_management.lms.material.dto.FileResponse;
import com.ngo.ngo_management.lms.course.entity.Course;
import com.ngo.ngo_management.user.entity.User;
import com.ngo.ngo_management.lms.course.repository.CourseRepository;
import com.ngo.ngo_management.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    // ── Create Course ──────────────────────────────────
    public CourseResponse createCourse(CourseRequest request, String instructorEmail) {

        User instructor = userRepository.findByEmail(instructorEmail)
                .orElseThrow(() -> new  ResourceNotFoundException("Instructor not found"));

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .published(request.isPublished())
                .instructor(instructor)
                .build();

        Course saved = courseRepository.save(course);
        return mapToResponse(saved);
    }

    // ── Get All Published Courses ────────────────────── 
    public List<CourseResponse> getAllPublishedCourses() {
        return courseRepository.findByPublishedTrue()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Get Instructor's Courses ───────────────────────
    public List<CourseResponse> getMyCourses(String instructorEmail) {

        User instructor = userRepository.findByEmail(instructorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));

        return courseRepository.findByInstructor(instructor)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Get Single Course ──────────────────────────────
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return mapToResponse(course);
    }

    // ── Update Course ──────────────────────────────────
    public CourseResponse updateCourse(Long id, CourseRequest request, String instructorEmail) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (!course.getInstructor().getEmail().equals(instructorEmail)) {
            throw new UnauthorizedException("You can only update your own courses");
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPublished(request.isPublished());

        return mapToResponse(courseRepository.save(course));
    }

    // ── Delete Course ──────────────────────────────────
    public void deleteCourse(Long id, String instructorEmail) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (!course.getInstructor().getEmail().equals(instructorEmail)) {
            throw new UnauthorizedException("You can only delete your own courses");
        }

        courseRepository.delete(course);
    }

    // ── Map Entity to Response DTO ─────────────────────
    public CourseResponse mapToResponse(Course course) {

        List<FileResponse> fileResponses = course.getFiles() == null ? List.of() :
                course.getFiles().stream()
                        .map(file -> FileResponse.builder()
                                .id(file.getId())
                                .originalFileName(file.getOriginalFileName())
                                .fileType(file.getFileType())
                                .fileSize(file.getFileSize())
                                .uploadedAt(file.getUploadedAt())
                                .uploadedBy(file.getUploadedBy().getFullName())
                                .build())
                        .collect(Collectors.toList());

        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .published(course.isPublished())
                .createdAt(course.getCreatedAt())
                .instructorName(course.getInstructor().getFullName())
                .files(fileResponses)
                .build();
    }
}
