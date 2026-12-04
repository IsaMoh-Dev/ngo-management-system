package com.ngo.ngo_management.lms.assessment.repository;

import com.ngo.ngo_management.lms.assessment.entity.Assessment;
import com.ngo.ngo_management.lms.assessment.entity.Submission;
import com.ngo.ngo_management.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    // Check if user already submitted this assessment
    boolean existsByUserAndAssessment(User user, Assessment assessment);

    // Get a specific user's submission for an assessment
    Optional<Submission> findByUserAndAssessment(User user, Assessment assessment);

    // Get all submissions a user has made
    List<Submission> findByUser(User user);

    // Get all submissions for an assessment (instructor view)
    List<Submission> findByAssessment(Assessment assessment);
}
