package com.ngo.ngo_management.lms.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionResponse {
    private Long id;
    private Long assessmentId;
    private String assessmentTitle;
    private String userName;
    private Double score;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private LocalDateTime submittedAt;
}
 