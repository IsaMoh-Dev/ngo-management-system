package com.ngo.ngo_management.lms.assessment.service;

import com.ngo.ngo_management.common.exception.ResourceNotFoundException;
import com.ngo.ngo_management.common.exception.UnauthorizedException;
import com.ngo.ngo_management.lms.assessment.dto.*;
import com.ngo.ngo_management.lms.assessment.entity.*;
import com.ngo.ngo_management.lms.assessment.repository.*;
import com.ngo.ngo_management.lms.course.entity.Course;
import com.ngo.ngo_management.lms.course.repository.CourseRepository;
import com.ngo.ngo_management.lms.enrollment.repository.EnrollmentRepository;
import com.ngo.ngo_management.user.entity.User;
import com.ngo.ngo_management.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final QuestionRepository questionRepository;
    private final SubmissionRepository submissionRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    // ── Create Assessment ──────────────────────────────
    @Transactional
    public AssessmentResponse createAssessment(AssessmentRequest request, String email) {

        User instructor = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // Only the course instructor can create assessments for it
        if (!course.getInstructor().getEmail().equals(email)) {
            throw new UnauthorizedException("You can only create assessments for your own courses");
        }

        Assessment assessment = Assessment.builder()
                .title(request.getTitle())
                .instructions(request.getInstructions())
                .timeLimitMinutes(request.getTimeLimitMinutes())
                .course(course)
                .createdBy(instructor)
                .build();

        Assessment saved = assessmentRepository.save(assessment);
        return mapToAssessmentResponse(saved);
    }

    // ── Add Question to Assessment ─────────────────────
    @Transactional
    public QuestionResponse addQuestion(Long assessmentId, QuestionRequest request, String email) {

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));

        // Only the creator can add questions
        if (!assessment.getCreatedBy().getEmail().equals(email)) {
            throw new UnauthorizedException("You can only add questions to your own assessments");
        }

        Question question = Question.builder()
                .questionText(request.getQuestionText())
                .choiceA(request.getChoiceA())
                .choiceB(request.getChoiceB())
                .choiceC(request.getChoiceC())
                .choiceD(request.getChoiceD())
                .correctAnswer(request.getCorrectAnswer())
                .assessment(assessment)
                .build();

        Question saved = questionRepository.save(question);
        return mapToQuestionResponse(saved);
    }

    // ── Get Assessments for a Course ───────────────────
    public List<AssessmentResponse> getAssessmentsByCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        return assessmentRepository.findByCourse(course)
                .stream()
                .map(this::mapToAssessmentResponse)
                .collect(Collectors.toList());
    }

    // ── Submit Assessment ──────────────────────────────
    @Transactional
    public SubmissionResponse submitAssessment(Long assessmentId,
                                               SubmissionRequest request,
                                               String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));

        // Check user is enrolled in the course
        if (!enrollmentRepository.existsByUserAndCourse(user, assessment.getCourse())) {
            throw new UnauthorizedException("You must be enrolled in this course to take the assessment");
        }

        // Check not already submitted
        if (submissionRepository.existsByUserAndAssessment(user, assessment)) {
            throw new IllegalStateException("You have already submitted this assessment");
        }

        // Get all questions for this assessment
        List<Question> questions = questionRepository.findByAssessment(assessment);

        // Calculate score
        int correct = 0;
        List<UserAnswer> userAnswers = new ArrayList<>();

        for (Question question : questions) {
            // Get what the user answered for this question
            String chosen = request.getAnswers().get(question.getId());

            // Compare with correct answer
            boolean isCorrect = chosen != null && chosen.equalsIgnoreCase(question.getCorrectAnswer());
            if (isCorrect) correct++;

            UserAnswer userAnswer = UserAnswer.builder()
                    .question(question)
                    .chosenAnswer(chosen != null ? chosen : "")
                    .correct(isCorrect)
                    .build();

            userAnswers.add(userAnswer);
        }

        // Calculate percentage score
        double score = questions.isEmpty() ? 0 :
                ((double) correct / questions.size()) * 100;

        // Save the submission first
        Submission submission = Submission.builder()
                .user(user)
                .assessment(assessment)
                .score(Math.round(score * 100.0) / 100.0)
                .correctAnswers(correct)
                .totalQuestions(questions.size())
                .build();

        Submission saved = submissionRepository.save(submission);

        // Link answers to submission and save
        userAnswers.forEach(answer -> answer.setSubmission(saved));
        userAnswerRepository.saveAll(userAnswers);

        return mapToSubmissionResponse(saved);
    }

    // ── Get My Result ──────────────────────────────────
    public SubmissionResponse getMyResult(Long assessmentId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));

        Submission submission = submissionRepository.findByUserAndAssessment(user, assessment)
                .orElseThrow(() -> new ResourceNotFoundException("You have not submitted this assessment"));

        return mapToSubmissionResponse(submission);
    }

    // ── Get All Submissions (Instructor) ───────────────
    public List<SubmissionResponse> getAssessmentSubmissions(Long assessmentId, String email) {

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found"));

        // Only the creator can view all submissions
        if (!assessment.getCreatedBy().getEmail().equals(email)) {
            throw new UnauthorizedException("You can only view submissions for your own assessments");
        }

        return submissionRepository.findByAssessment(assessment)
                .stream()
                .map(this::mapToSubmissionResponse)
                .collect(Collectors.toList());
    }

    // ── Map to Response DTOs ───────────────────────────
    private AssessmentResponse mapToAssessmentResponse(Assessment assessment) {
        return AssessmentResponse.builder()
                .id(assessment.getId())
                .title(assessment.getTitle())
                .instructions(assessment.getInstructions())
                .timeLimitMinutes(assessment.getTimeLimitMinutes())
                .courseId(assessment.getCourse().getId())
                .courseTitle(assessment.getCourse().getTitle())
                .createdByName(assessment.getCreatedBy().getFullName())
                .createdAt(assessment.getCreatedAt())
                .build();
    }

    private QuestionResponse mapToQuestionResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .questionText(question.getQuestionText())
                .choiceA(question.getChoiceA())
                .choiceB(question.getChoiceB())
                .choiceC(question.getChoiceC())
                .choiceD(question.getChoiceD())
                .correctAnswer(question.getCorrectAnswer())
                .build();
    }

    private SubmissionResponse mapToSubmissionResponse(Submission submission) {
        return SubmissionResponse.builder()
                .id(submission.getId())
                .assessmentId(submission.getAssessment().getId())
                .assessmentTitle(submission.getAssessment().getTitle())
                .userName(submission.getUser().getEmail())
                .score(submission.getScore())
                .correctAnswers(submission.getCorrectAnswers())
                .totalQuestions(submission.getTotalQuestions())
                .submittedAt(submission.getSubmittedAt())
                .build();
    }
}
