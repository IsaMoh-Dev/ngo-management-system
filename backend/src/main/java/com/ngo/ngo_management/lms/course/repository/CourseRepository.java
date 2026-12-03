package com.ngo.ngo_management.lms.course.repository;

import com.ngo.ngo_management.lms.course.entity.Course;
import com.ngo.ngo_management.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByInstructor(User instructor);

    List<Course> findByPublishedTrue();

    List<Course> findByInstructorAndPublished(User instructor, boolean published);
}
