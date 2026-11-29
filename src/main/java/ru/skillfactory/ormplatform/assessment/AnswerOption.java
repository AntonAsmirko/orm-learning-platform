package ru.skillfactory.ormplatform.assessment;

import jakarta.persistence.*;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Entity
@Table(name = "answer_options")
public class AnswerOption {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    @Column(nullable = false, length = 1000)
    private String text;
    @Column(nullable = false)
    private boolean correct;

    protected AnswerOption() {}
    AnswerOption(Question question, OptionInput input) {
        this.question = question;
        this.text = input.text().strip();
        this.correct = input.correct();
    }
    public Long getId() { return id; }
    boolean isCorrect() { return correct; }
    OptionView view() { return new OptionView(id, text); }
    OptionInput key() { return new OptionInput(text, correct); }
}
