package com.ngo.ngo_management.lms.assessment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_answers")
public class UserAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which submission this answer belongs to
    @ManyToOne
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

    // Which question was answered
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // What the user chose — "A", "B", "C", or "D"
    @Column(nullable = false)
    private String chosenAnswer;

    // Was this answer correct? calculated automatically
    private boolean correct;
}
