package com.ngo.ngo_management.lms.material.controller;

import com.ngo.ngo_management.lms.material.dto.FileResponse;
import com.ngo.ngo_management.lms.material.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload/{courseId}")
    public ResponseEntity<FileResponse> uploadFile(
            @PathVariable Long courseId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal String email) throws IOException {
        return ResponseEntity.ok(fileStorageService.uploadFile(courseId, file, email));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<FileResponse>> getFilesForCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(fileStorageService.getFilesForCourse(courseId));
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal String email) throws IOException {
        fileStorageService.deleteFile(fileId, email);
        return ResponseEntity.noContent().build();
    }
}
