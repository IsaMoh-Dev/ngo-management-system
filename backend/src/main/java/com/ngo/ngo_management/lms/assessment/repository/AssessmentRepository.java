package com.ngo.ngo_management.lms.assessment.repository;

import com.ngo.ngo_management.lms.assessment.entity.Assessment;
import com.ngo.ngo_management.lms.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    // Get all assessments for a specific course
    List<Assessment> findByCourse(Course course);
}
