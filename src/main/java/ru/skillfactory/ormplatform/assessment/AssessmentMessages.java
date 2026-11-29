package ru.skillfactory.ormplatform.assessment;

final class AssessmentMessages {
    static final String ASSIGNMENT_NOT_FOUND = "Задание не найдено";
    static final String ASSIGNMENT_HAS_SUBMISSIONS = "У задания уже есть решения";
    static final String ASSIGNMENT_DEADLINE_PASSED = "Срок сдачи задания истёк";
    static final String SUBMISSION_NOT_FOUND = "Решение не найдено";
    static final String ALREADY_SUBMITTED = "Решение этого задания уже отправлено";
    static final String SCORE_OUT_OF_RANGE = "Оценка выходит за пределы шкалы задания";
    static final String QUIZ_NOT_FOUND = "Тест не найден";
    static final String QUIZ_HAS_ATTEMPTS = "По тесту уже сохранены результаты";
    static final String SINGLE_CORRECT_OPTION_REQUIRED = "У вопроса должен быть ровно один правильный ответ";
    static final String OPTION_NOT_IN_QUESTION = "Вариант ответа не принадлежит вопросу";
    static final String ALL_ANSWERS_REQUIRED = "Ответьте на все вопросы теста";
    static final String DUPLICATE_QUESTION_ANSWER = "На каждый вопрос можно ответить только один раз";
    static final String QUESTION_ANSWER_MISSING = "Нужен ответ на каждый вопрос этого теста";

    private AssessmentMessages() {}
}
