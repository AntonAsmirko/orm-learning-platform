package ru.skillfactory.ormplatform.assessment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import ru.skillfactory.ormplatform.catalog.CatalogAccess;
import ru.skillfactory.ormplatform.common.ApiException;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@Service
@Transactional(readOnly = true)
public class QuizService {
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository attempts;
    private final CatalogAccess catalog;

    QuizService(QuizRepository quizzes, QuizSubmissionRepository attempts, CatalogAccess catalog) {
        this.quizzes = quizzes;
        this.attempts = attempts;
        this.catalog = catalog;
    }

    @Transactional
    public QuizView create(long courseId, long teacherId, QuizInput input) {
        catalog.requireTeacher(courseId, teacherId);
        return quizzes.save(new Quiz(catalog.course(courseId), input)).view();
    }

    public List<QuizSummary> list(long courseId) {
        catalog.course(courseId);
        return quizzes.findByCourseIdOrderById(courseId).stream().map(Quiz::summary).toList();
    }

    public QuizView read(long id) { return quizzes.findById(id).orElseThrow(QuizService::missing).view(); }

    public QuizInput key(long id, long teacherId) {
        var quiz = quizzes.findById(id).orElseThrow(QuizService::missing);
        catalog.requireTeacher(quiz.courseId(), teacherId);
        return quiz.key();
    }

    @Transactional
    public QuizView update(long id, long teacherId, QuizInput input) {
        var quiz = editable(id, teacherId);
        quiz.revise(input);
        quizzes.flush();
        return quiz.view();
    }

    @Transactional
    public void delete(long id, long teacherId) { quizzes.delete(editable(id, teacherId)); }

    private Quiz editable(long id, long teacherId) {
        var quiz = quizzes.forUpdate(id).orElseThrow(QuizService::missing);
        catalog.requireTeacher(quiz.courseId(), teacherId);
        if (attempts.existsByQuizId(id)) throw ApiException.conflict(AssessmentMessages.QUIZ_HAS_ATTEMPTS);
        return quiz;
    }

    @Transactional
    public ResultView take(long id, AttemptInput input) {
        var quiz = quizzes.forUpdate(id).orElseThrow(QuizService::missing);
        var student = catalog.requireEnrolled(quiz.courseId(), input.studentId());
        int score = QuizScoring.score(quiz.questions(), input.answers());
        return attempts.save(new QuizSubmission(quiz, student, score, quiz.questions().size(), Instant.now())).view();
    }

    public List<ResultView> byQuiz(long id) {
        if (!quizzes.existsById(id)) throw missing();
        return attempts.findByQuizIdOrderById(id).stream().map(QuizSubmission::view).toList();
    }

    public List<ResultView> byStudent(long id) {
        return attempts.findByStudentIdOrderById(id).stream().map(QuizSubmission::view).toList();
    }

    public List<ResultView> byCourse(long id) {
        catalog.course(id);
        return attempts.findByQuizCourseIdOrderById(id).stream().map(QuizSubmission::view).toList();
    }

    private static ApiException missing() { return ApiException.notFound(AssessmentMessages.QUIZ_NOT_FOUND); }
}
