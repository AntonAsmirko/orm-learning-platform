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
public class HomeworkService {
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final CatalogAccess catalog;

    HomeworkService(AssignmentRepository assignments, SubmissionRepository submissions, CatalogAccess catalog) {
        this.assignments = assignments;
        this.submissions = submissions;
        this.catalog = catalog;
    }

    @Transactional
    public AssignmentView create(long lessonId, long teacherId, AssignmentInput input) {
        var lesson = catalog.lesson(lessonId);
        catalog.requireTeacher(lesson.getModule().getCourse().getId(), teacherId);
        return assignments.save(new Assignment(lesson, input)).view();
    }

    public List<AssignmentView> list(long lessonId) {
        catalog.lesson(lessonId);
        return assignments.findByLessonIdOrderById(lessonId).stream().map(Assignment::view).toList();
    }

    public AssignmentView read(long id) {
        return assignments.findById(id).orElseThrow(HomeworkService::missing).view();
    }

    @Transactional
    public AssignmentView update(long id, long teacherId, AssignmentInput input) {
        var assignment = editable(id, teacherId);
        assignment.revise(input);
        return assignment.view();
    }

    @Transactional
    public void delete(long id, long teacherId) {
        assignments.delete(editable(id, teacherId));
    }

    private Assignment editable(long id, long teacherId) {
        var assignment = assignments.forUpdate(id).orElseThrow(HomeworkService::missing);
        catalog.requireTeacher(assignment.courseId(), teacherId);
        if (submissions.existsByAssignmentId(id)) {
            throw ApiException.conflict(AssessmentMessages.ASSIGNMENT_HAS_SUBMISSIONS);
        }
        return assignment;
    }

    @Transactional
    public WorkView submit(long id, WorkInput input) {
        var assignment = assignments.forUpdate(id).orElseThrow(HomeworkService::missing);
        var student = catalog.requireEnrolled(assignment.courseId(), input.studentId());
        if (submissions.existsByAssignmentIdAndStudentId(id, input.studentId())) {
            throw ApiException.conflict(AssessmentMessages.ALREADY_SUBMITTED);
        }
        Instant now = Instant.now();
        if (!now.isBefore(assignment.deadline())) {
            throw ApiException.conflict(AssessmentMessages.ASSIGNMENT_DEADLINE_PASSED);
        }
        return submissions.save(new Submission(assignment, student, input.content(), now)).view();
    }

    @Transactional
    public WorkView grade(long id, GradeInput input) {
        var submission = submissions.findById(id)
                .orElseThrow(() -> ApiException.notFound(AssessmentMessages.SUBMISSION_NOT_FOUND));
        var assignment = submission.getAssignment();
        catalog.requireTeacher(assignment.courseId(), input.teacherId());
        if (input.score() < 0 || input.score() > assignment.maximumScore()) {
            throw ApiException.badRequest(AssessmentMessages.SCORE_OUT_OF_RANGE);
        }
        submission.grade(input.score(), input.feedback());
        return submission.view();
    }

    public List<WorkView> byAssignment(long id) {
        if (!assignments.existsById(id)) throw missing();
        return submissions.findByAssignmentIdOrderById(id).stream().map(Submission::view).toList();
    }

    public List<WorkView> byStudent(long id) {
        return submissions.findByStudentIdOrderById(id).stream().map(Submission::view).toList();
    }

    private static ApiException missing() { return ApiException.notFound(AssessmentMessages.ASSIGNMENT_NOT_FOUND); }
}
