package com.ngo.ngo_management.lms.repository;

import com.ngo.ngo_management.lms.model.Course;
import com.ngo.ngo_management.lms.model.CourseFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseFileRepository extends JpaRepository<CourseFile, Long> {

    List<CourseFile> findByCourse(Course course);

    void deleteByCourse(Course course);
}
