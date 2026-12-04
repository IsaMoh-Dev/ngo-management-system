package com.ngo.ngo_management.lms.assessment.dto;

import lombok.Data;

@Data
public class AssessmentRequest {
    private String title;
    private String instructions;
    private Integer timeLimitMinutes;
    private Long courseId;
}
