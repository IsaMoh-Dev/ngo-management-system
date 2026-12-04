package com.ngo.ngo_management.lms.assessment.entity;

import com.ngo.ngo_management.lms.course.entity.Course;
import com.ngo.ngo_management.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "assessments")
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String instructions;

    // Time limit in minutes (null = no limit)
    private Integer timeLimitMinutes;

    // The course this assessment belongs to
    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // The instructor who created it
    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    private LocalDateTime createdAt;

    // All questions in this assessment
    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
