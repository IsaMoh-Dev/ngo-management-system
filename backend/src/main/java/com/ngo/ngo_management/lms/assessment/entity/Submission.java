package com.ngo.ngo_management.lms.assessment.entity;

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
@Table(name = "submissions",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "assessment_id"}))
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Who submitted
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Which assessment was submitted
    @ManyToOne
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    // Score out of 100
    private Double score;

    // How many answers were correct
    private Integer correctAnswers;

    // Total number of questions
    private Integer totalQuestions;

    private LocalDateTime submittedAt;

    // All answers the user gave in this submission
    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserAnswer> answers;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}
