package ru.skillfactory.ormplatform.assessment;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@RestController
@RequestMapping("/api")
class HomeworkController {
    private final HomeworkService homework;
    HomeworkController(HomeworkService homework) { this.homework = homework; }

    @GetMapping("/lessons/{lessonId}/assignments")
    List<AssignmentView> list(@PathVariable long lessonId) { return homework.list(lessonId); }

    @PostMapping("/lessons/{lessonId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    AssignmentView create(@PathVariable long lessonId, @RequestParam long teacherId,
                          @Valid @RequestBody AssignmentInput input) {
        return homework.create(lessonId, teacherId, input);
    }

    @GetMapping("/assignments/{id}")
    AssignmentView read(@PathVariable long id) { return homework.read(id); }

    @PutMapping("/assignments/{id}")
    AssignmentView update(@PathVariable long id, @RequestParam long teacherId,
                          @Valid @RequestBody AssignmentInput input) {
        return homework.update(id, teacherId, input);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id, @RequestParam long teacherId) { homework.delete(id, teacherId); }

    @PostMapping("/assignments/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    WorkView submit(@PathVariable long id, @Valid @RequestBody WorkInput input) {
        return homework.submit(id, input);
    }

    @PutMapping("/submissions/{id}/grade")
    WorkView grade(@PathVariable long id, @Valid @RequestBody GradeInput input) {
        return homework.grade(id, input);
    }

    @GetMapping("/assignments/{id}/submissions")
    List<WorkView> byAssignment(@PathVariable long id) { return homework.byAssignment(id); }

    @GetMapping("/students/{id}/submissions")
    List<WorkView> byStudent(@PathVariable long id) { return homework.byStudent(id); }
}
