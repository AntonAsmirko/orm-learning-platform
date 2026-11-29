package ru.skillfactory.ormplatform.catalog;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

@RestController
@RequestMapping("/api")
public class ParticipationController {
    private final ParticipationService participation;

    public ParticipationController(ParticipationService participation) {
        this.participation = participation;
    }

    @GetMapping("/courses/{courseId}/students")
    public List<UserView> students(@PathVariable long courseId) {
        return participation.students(courseId);
    }

    @GetMapping("/users/{studentId}/courses")
    public List<Card> courses(@PathVariable long studentId) {
        return participation.courses(studentId);
    }

    @PostMapping("/courses/{courseId}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentView enroll(@PathVariable long courseId, @Valid @RequestBody EnrollInput input) {
        return participation.enroll(courseId, input.studentId());
    }

    @DeleteMapping("/courses/{courseId}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@PathVariable long courseId, @PathVariable long studentId) {
        participation.withdraw(courseId, studentId);
    }

    @PostMapping("/courses/{courseId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewView review(@PathVariable long courseId, @Valid @RequestBody ReviewInput input) {
        return participation.review(courseId, input);
    }

    @GetMapping("/courses/{courseId}/reviews")
    public List<ReviewView> reviews(@PathVariable long courseId) {
        return participation.reviews(courseId);
    }
}
