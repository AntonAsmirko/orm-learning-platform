package ru.skillfactory.ormplatform.assessment;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@RestController
@RequestMapping("/api")
class QuizController {
    private final QuizService quizzes;
    QuizController(QuizService quizzes) { this.quizzes = quizzes; }

    @GetMapping("/courses/{courseId}/quizzes")
    List<QuizSummary> list(@PathVariable long courseId) { return quizzes.list(courseId); }

    @PostMapping("/courses/{courseId}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    QuizView create(@PathVariable long courseId, @RequestParam long teacherId,
                    @Valid @RequestBody QuizInput input) {
        return quizzes.create(courseId, teacherId, input);
    }

    @GetMapping("/quizzes/{id}")
    QuizView read(@PathVariable long id) { return quizzes.read(id); }

    @GetMapping("/quizzes/{id}/key")
    QuizInput key(@PathVariable long id, @RequestParam long teacherId) { return quizzes.key(id, teacherId); }

    @PutMapping("/quizzes/{id}")
    QuizView update(@PathVariable long id, @RequestParam long teacherId, @Valid @RequestBody QuizInput input) {
        return quizzes.update(id, teacherId, input);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id, @RequestParam long teacherId) { quizzes.delete(id, teacherId); }

    @PostMapping("/quizzes/{id}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    ResultView take(@PathVariable long id, @Valid @RequestBody AttemptInput input) { return quizzes.take(id, input); }

    @GetMapping("/quizzes/{id}/attempts")
    List<ResultView> byQuiz(@PathVariable long id) { return quizzes.byQuiz(id); }

    @GetMapping("/courses/{id}/quiz-attempts")
    List<ResultView> byCourse(@PathVariable long id) { return quizzes.byCourse(id); }

    @GetMapping("/students/{id}/quiz-attempts")
    List<ResultView> byStudent(@PathVariable long id) { return quizzes.byStudent(id); }
}
