package ru.skillfactory.ormplatform.assessment;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.skillfactory.ormplatform.common.ApiException;
import static org.assertj.core.api.Assertions.*;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

class QuizScoringTest {
    private final List<Question> questions = List.of(question(10, 100), question(20, 200));

    private static Question question(long id, long correctOption) {
        return new Question() {
            @Override public Long getId() { return id; }
            @Override boolean isCorrect(Long optionId) { return correctOption == optionId; }
        };
    }

    @Test
    void scoreUsesQuestionIdsRegardlessOfDisplayOrder() {
        var choices = List.of(new Choice(20L, 201L), new Choice(10L, 100L));
        assertThat(QuizScoring.score(questions, choices)).isEqualTo(1);
    }

    @Test
    void requiresEachQuestion() {
        assertThatThrownBy(() -> QuizScoring.score(questions, List.of(new Choice(1L, 2L))))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsDuplicateAnswers() {
        var choices = List.of(new Choice(1L, 2L), new Choice(1L, 3L));
        assertThatThrownBy(() -> QuizScoring.score(questions, choices))
                .isInstanceOf(ApiException.class).hasMessageContaining("один раз");
    }

    @Test
    void rejectsQuestionFromDifferentQuiz() {
        var choices = List.of(new Choice(20L, 2L), new Choice(30L, 3L));
        assertThatThrownBy(() -> QuizScoring.score(questions, choices))
                .isInstanceOf(ApiException.class).hasMessageContaining("этого теста");
    }

    @Test
    void singleChoiceQuestionNeedsOneCorrectOption() {
        var questions = new QuestionInput("Вопрос", List.of(new OptionInput("A", true), new OptionInput("B", true)));
        assertThatThrownBy(() -> new Question(null, questions)).isInstanceOf(ApiException.class);
    }
}
