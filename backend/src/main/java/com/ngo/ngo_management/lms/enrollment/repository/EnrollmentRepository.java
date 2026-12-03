package com.ngo.ngo_management.lms.enrollment.repository;

import com.ngo.ngo_management.lms.course.entity.Course;
import com.ngo.ngo_management.lms.enrollment.entity.Enrollment;
import com.ngo.ngo_management.lms.enrollment.entity.EnrollmentStatus;
import com.ngo.ngo_management.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByUserAndCourse(User user, Course course);

    boolean existsByUserAndCourse(User user, Course course);

    List<Enrollment> findByUser(User user);

    List<Enrollment> findByCourse(Course course);

    List<Enrollment> findByUserAndStatus(User user, EnrollmentStatus status);

    List<Enrollment> findByCourseAndStatus(Course course, EnrollmentStatus status);
}
