package com.ngo.ngo_management.lms.course.dto;

import com.ngo.ngo_management.lms.material.dto.FileResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {

    private Long id;
    private String title;
    private String description;
    private boolean published;
    private LocalDateTime createdAt;
    private String instructorName;
    private List<FileResponse> files;
}
