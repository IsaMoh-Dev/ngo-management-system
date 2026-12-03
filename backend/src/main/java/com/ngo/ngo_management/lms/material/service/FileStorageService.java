package com.ngo.ngo_management.lms.material.service;

import com.ngo.ngo_management.common.exception.ResourceNotFoundException;
import com.ngo.ngo_management.common.exception.UnauthorizedException;
import com.ngo.ngo_management.lms.material.dto.FileResponse;
import com.ngo.ngo_management.lms.course.entity.Course;
import com.ngo.ngo_management.lms.material.entity.CourseFile;
import com.ngo.ngo_management.user.entity.User;
import com.ngo.ngo_management.lms.material.repository.CourseFileRepository;
import com.ngo.ngo_management.lms.course.repository.CourseRepository;
import com.ngo.ngo_management.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final CourseFileRepository courseFileRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    private final String uploadDir = "uploads/courses/";

    public FileResponse uploadFile(Long courseId, MultipartFile file, String instructorEmail) throws IOException {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new  ResourceNotFoundException("Course not found"));

        User instructor = userRepository.findByEmail(instructorEmail)
                .orElseThrow(() -> new  ResourceNotFoundException("Instructor not found"));

        String originalFileName = file.getOriginalFilename();
        String storedFileName = UUID.randomUUID() + "_" + originalFileName;
        String courseFolder = uploadDir + courseId + "/";

        Path folderPath = Paths.get(courseFolder);
        if (!Files.exists(folderPath)) {
            Files.createDirectories(folderPath);
        }

        Path filePath = folderPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        CourseFile courseFile = CourseFile.builder()
                .originalFileName(originalFileName)
                .storedFileName(storedFileName)
                .filePath(filePath.toString())
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .course(course)
                .uploadedBy(instructor)
                .build();

        CourseFile saved = courseFileRepository.save(courseFile);

        return FileResponse.builder()
                .id(saved.getId())
                .originalFileName(saved.getOriginalFileName())
                .fileType(saved.getFileType())
                .fileSize(saved.getFileSize())
                .uploadedAt(saved.getUploadedAt())
                .uploadedBy(instructor.getFullName())
                .build();
    }

    public void deleteFile(Long fileId, String instructorEmail) throws IOException {

        CourseFile courseFile = courseFileRepository.findById(fileId)
                .orElseThrow(() -> new   ResourceNotFoundException("File not found"));

        if (!courseFile.getUploadedBy().getEmail().equals(instructorEmail)) {
            throw new  UnauthorizedException("You can only delete your own files");
        }

        Path filePath = Paths.get(courseFile.getFilePath());
        Files.deleteIfExists(filePath);

        courseFileRepository.delete(courseFile);
    }

    public List<FileResponse> getFilesForCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new  ResourceNotFoundException("Course not found"));

        return courseFileRepository.findByCourse(course)
                .stream()
                .map(file -> FileResponse.builder()
                        .id(file.getId())
                        .originalFileName(file.getOriginalFileName())
                        .fileType(file.getFileType())
                        .fileSize(file.getFileSize())
                        .uploadedAt(file.getUploadedAt())
                        .uploadedBy(file.getUploadedBy().getFullName())
                        .build())
                .collect(Collectors.toList());
    }
}
