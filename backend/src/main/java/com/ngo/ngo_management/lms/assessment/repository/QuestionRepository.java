package com.ngo.ngo_management.lms.assessment.repository;

import com.ngo.ngo_management.lms.assessment.entity.Assessment;
import com.ngo.ngo_management.lms.assessment.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // Get all questions for a specific assessment
    List<Question> findByAssessment(Assessment assessment);
}
