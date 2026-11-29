package ru.skillfactory.ormplatform.assessment;

import jakarta.persistence.*;
import java.time.Instant;
import ru.skillfactory.ormplatform.catalog.PlatformUser;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Entity
@Table(name = "submissions", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "assignment_id"}))
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private PlatformUser student;
    @Column(nullable = false, length = 20000)
    private String content;
    @Column(nullable = false)
    private Instant submittedAt;
    private Integer score;
    @Column(length = 4000)
    private String feedback;
    @Version
    private long version;

    protected Submission() {}
    Submission(Assignment assignment, PlatformUser student, String content, Instant submittedAt) {
        this.assignment = assignment;
        this.student = student;
        this.content = content.strip();
        this.submittedAt = submittedAt;
    }
    Assignment getAssignment() { return assignment; }
    void grade(int score, String feedback) {
        this.score = score;
        this.feedback = feedback;
    }
    WorkView view() {
        return new WorkView(id, assignment.getId(), student.getId(), content, submittedAt, score, feedback);
    }
}
