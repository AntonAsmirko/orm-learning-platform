package ru.skillfactory.ormplatform.assessment;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import ru.skillfactory.ormplatform.common.ApiException;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Entity
@Table(name = "quiz_questions")
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;
    @Column(nullable = false, length = 2000)
    private String text;
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id asc")
    private List<AnswerOption> options = new ArrayList<>();

    protected Question() {}
    Question(Quiz quiz, QuestionInput input) {
        long correct = input.options().stream().filter(o -> Boolean.TRUE.equals(o.correct())).count();
        if (correct != 1) {
            throw ApiException.badRequest(AssessmentMessages.SINGLE_CORRECT_OPTION_REQUIRED);
        }
        this.quiz = quiz;
        this.text = input.text().strip();
        input.options().forEach(o -> options.add(new AnswerOption(this, o)));
    }
    public Long getId() { return id; }
    boolean isCorrect(Long optionId) {
        return options.stream().filter(o -> o.getId().equals(optionId)).findFirst()
                .orElseThrow(() -> ApiException.badRequest(AssessmentMessages.OPTION_NOT_IN_QUESTION)).isCorrect();
    }
    QuestionView view() {
        return new QuestionView(id, text, options.stream().map(AnswerOption::view).toList());
    }
    QuestionInput key() {
        return new QuestionInput(text, options.stream().map(AnswerOption::key).toList());
    }
}
