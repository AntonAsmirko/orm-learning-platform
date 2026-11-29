package ru.skillfactory.ormplatform.assessment;

import jakarta.persistence.*;
import java.time.Instant;
import ru.skillfactory.ormplatform.catalog.Lesson;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Entity
@Table(name = "assignments")
public class Assignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;
    @Column(nullable = false, length = 160)
    private String title;
    @Column(nullable = false, length = 8000)
    private String description;
    @Column(nullable = false)
    private Instant dueAt;
    @Column(nullable = false)
    private int maxScore;

    protected Assignment() {}
    Assignment(Lesson lesson, AssignmentInput input) {
        this.lesson = lesson;
        revise(input);
    }
    void revise(AssignmentInput input) {
        title = input.title().strip();
        description = input.description().strip();
        dueAt = input.dueAt();
        maxScore = input.maxScore();
    }
    public Long getId() { return id; }
    Long courseId() { return lesson.getModule().getCourse().getId(); }
    Instant deadline() { return dueAt; }
    int maximumScore() { return maxScore; }
    AssignmentView view() {
        return new AssignmentView(id, lesson.getId(), title, description, dueAt, maxScore);
    }
}
