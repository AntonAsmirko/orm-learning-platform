package ru.skillfactory.ormplatform.assessment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ru.skillfactory.ormplatform.common.ApiException;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.Choice;

final class QuizScoring {
    private QuizScoring() {}

    static int score(List<Question> questions, List<Choice> answers) {
        if (answers.size() != questions.size()) {
            throw ApiException.badRequest(AssessmentMessages.ALL_ANSWERS_REQUIRED);
        }
        Map<Long, Long> selected = new HashMap<>();
        for (Choice choice : answers) {
            if (selected.putIfAbsent(choice.questionId(), choice.optionId()) != null) {
                throw ApiException.badRequest(AssessmentMessages.DUPLICATE_QUESTION_ANSWER);
            }
        }
        int score = 0;
        for (Question question : questions) {
            Long option = selected.get(question.getId());
            if (option == null) throw ApiException.badRequest(AssessmentMessages.QUESTION_ANSWER_MISSING);
            if (question.isCorrect(option)) score++;
        }
        return score;
    }
}
