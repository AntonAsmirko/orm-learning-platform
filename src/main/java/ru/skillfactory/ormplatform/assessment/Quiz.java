package ru.skillfactory.ormplatform.assessment;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import ru.skillfactory.ormplatform.catalog.Course;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Entity
@Table(name = "quizzes")
public class Quiz {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    @Column(nullable = false, length = 160)
    private String title;
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id asc")
    private List<Question> questions = new ArrayList<>();

    protected Quiz() {}
    Quiz(Course course, QuizInput input) {
        this.course = course;
        revise(input);
    }
    void revise(QuizInput input) {
        List<Question> replacements = input.questions().stream().map(q -> new Question(this, q)).toList();
        title = input.title().strip();
        questions.clear();
        questions.addAll(replacements);
    }
    public Long getId() { return id; }
    Long courseId() { return course.getId(); }
    List<Question> questions() { return questions; }
    QuizSummary summary() { return new QuizSummary(id, courseId(), title); }
    QuizView view() {
        return new QuizView(id, courseId(), title, questions.stream().map(Question::view).toList());
    }
    QuizInput key() {
        return new QuizInput(title, questions.stream().map(Question::key).toList());
    }
}
