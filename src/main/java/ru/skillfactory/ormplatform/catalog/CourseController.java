package ru.skillfactory.ormplatform.catalog;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseService courses;

    public CourseController(CourseService courses) {
        this.courses = courses;
    }

    @GetMapping("/courses")
    public List<Card> courses() {
        return courses.courses();
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseView createCourse(@Valid @RequestBody CourseInput input) {
        return courses.createCourse(input);
    }

    @GetMapping("/courses/{id}")
    public CourseView course(@PathVariable long id) {
        return courses.course(id);
    }

    @PutMapping("/courses/{id}")
    public CourseView updateCourse(@PathVariable long id, @Valid @RequestBody CourseInput input) {
        return courses.updateCourse(id, input);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable long id) {
        courses.deleteCourse(id);
    }

    @PostMapping("/courses/{courseId}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleView createModule(@PathVariable long courseId, @Valid @RequestBody ModuleInput input) {
        return courses.createModule(courseId, input);
    }

    @GetMapping("/modules/{id}")
    public ModuleView module(@PathVariable long id) {
        return courses.module(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleView updateModule(@PathVariable long id, @Valid @RequestBody ModuleInput input) {
        return courses.updateModule(id, input);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable long id) {
        courses.deleteModule(id);
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonView createLesson(@PathVariable long moduleId, @Valid @RequestBody LessonInput input) {
        return courses.createLesson(moduleId, input);
    }

    @GetMapping("/lessons/{id}")
    public LessonView lesson(@PathVariable long id) {
        return courses.lesson(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonView updateLesson(@PathVariable long id, @Valid @RequestBody LessonInput input) {
        return courses.updateLesson(id, input);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable long id) {
        courses.deleteLesson(id);
    }
}
