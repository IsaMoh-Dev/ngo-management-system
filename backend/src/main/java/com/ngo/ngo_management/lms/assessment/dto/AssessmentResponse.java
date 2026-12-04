package com.ngo.ngo_management.lms.assessment.dto;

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
public class AssessmentResponse {
    private Long id;
    private String title;
    private String instructions;
    private Integer timeLimitMinutes;
    private Long courseId;
    private String courseTitle;
    private String createdByName;
    private LocalDateTime createdAt;

    // Questions included when instructor views
    private List<QuestionResponse> questions;
}
