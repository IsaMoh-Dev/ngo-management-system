package com.ngo.ngo_management.lms.assessment.dto;

import lombok.Data;
import java.util.Map;

@Data
public class SubmissionRequest {

    // Key = questionId, Value = chosen answer ("A","B","C","D")
    private Map<Long, String> answers;
}
