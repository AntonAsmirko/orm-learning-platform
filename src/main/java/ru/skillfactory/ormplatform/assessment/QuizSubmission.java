package ru.skillfactory.ormplatform.assessment;

import jakarta.persistence.*;
import java.time.Instant;
import ru.skillfactory.ormplatform.catalog.PlatformUser;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Entity
@Table(name = "quiz_submissions")
public class QuizSubmission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private PlatformUser student;
    @Column(nullable = false)
    private int score;
    @Column(nullable = false)
    private int total;
    @Column(nullable = false)
    private Instant takenAt;

    protected QuizSubmission() {}
    QuizSubmission(Quiz quiz, PlatformUser student, int score, int total, Instant takenAt) {
        this.quiz = quiz;
        this.student = student;
        this.score = score;
        this.total = total;
        this.takenAt = takenAt;
    }
    ResultView view() { return new ResultView(id, quiz.getId(), student.getId(), score, total, takenAt); }
}
