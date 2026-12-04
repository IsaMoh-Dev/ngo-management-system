package com.ngo.ngo_management.lms.assessment.repository;

import com.ngo.ngo_management.lms.assessment.entity.Submission;
import com.ngo.ngo_management.lms.assessment.entity.UserAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {

    // Get all answers for a specific submission
    List<UserAnswer> findBySubmission(Submission submission);
}
