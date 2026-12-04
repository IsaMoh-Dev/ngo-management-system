package com.ngo.ngo_management.lms.assessment.dto;

import lombok.Data;

@Data
public class QuestionRequest {
    private String questionText;
    private String choiceA;
    private String choiceB;
    private String choiceC;
    private String choiceD;

    // Must be "A", "B", "C", or "D"
    private String correctAnswer;
}
