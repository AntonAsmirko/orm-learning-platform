package ru.skillfactory.ormplatform.demo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfactory.ormplatform.assessment.HomeworkService;
import ru.skillfactory.ormplatform.assessment.QuizService;
import ru.skillfactory.ormplatform.catalog.CourseService;
import ru.skillfactory.ormplatform.catalog.DirectoryService;
import ru.skillfactory.ormplatform.catalog.ParticipationService;
import ru.skillfactory.ormplatform.catalog.PlatformUserRepository;
import ru.skillfactory.ormplatform.catalog.UserRole;

import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;
import static ru.skillfactory.ormplatform.demo.DemoText.*;

@Component
@Profile({"dev", "demo"})
@ConditionalOnProperty(name = "platform.seed-demo", havingValue = "true", matchIfMissing = true)
public class DemoData implements ApplicationRunner {
    private static final Logger LOG = LoggerFactory.getLogger(DemoData.class);
    private final PlatformUserRepository users;
    private final DirectoryService directory;
    private final CourseService courses;
    private final ParticipationService participants;
    private final HomeworkService homework;
    private final QuizService quizzes;

    public DemoData(PlatformUserRepository users, DirectoryService directory, CourseService courses,
                    ParticipationService participants, HomeworkService homework, QuizService quizzes) {
        this.users = users;
        this.directory = directory;
        this.courses = courses;
        this.participants = participants;
        this.homework = homework;
        this.quizzes = quizzes;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (users.count() > 0 || !directory.categories().isEmpty() || !directory.tags().isEmpty()) return;
        long teacher = directory.createUser(new UserInput(TEACHER_NAME, TEACHER_EMAIL,
                UserRole.TEACHER, TEACHER_BIO)).id();
        directory.createUser(new UserInput(NEW_STUDENT_NAME, NEW_STUDENT_EMAIL, UserRole.STUDENT, null));
        long student = directory.createUser(new UserInput(ENROLLED_STUDENT_NAME, ENROLLED_STUDENT_EMAIL,
                UserRole.STUDENT, ENROLLED_STUDENT_BIO)).id();
        long category = directory.createCategory(new NameInput(DEVELOPMENT_CATEGORY)).id();
        long java = directory.createTag(new NameInput(JAVA_TAG)).id();
        long course = courses.createCourse(new CourseInput(ORM_COURSE_TITLE, ORM_COURSE_DESCRIPTION,
                teacher, category, Set.of(java))).id();
        Instant start = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(12, ChronoUnit.HOURS);
        long first = courses.createModule(course, new ModuleInput(MAPPING_MODULE_TITLE, 1)).id();
        long intro = lesson(first, 1, IDENTITY_LESSON_TITLE, IDENTITY_LESSON_CONTENT, start);
        lesson(first, 2, RELATIONSHIPS_LESSON_TITLE, RELATIONSHIPS_LESSON_CONTENT,
                start.plus(2, ChronoUnit.DAYS));
        long second = courses.createModule(course, new ModuleInput(LOADING_MODULE_TITLE, 2)).id();
        long loading = lesson(second, 1, SESSION_LESSON_TITLE, SESSION_LESSON_CONTENT,
                start.plus(5, ChronoUnit.DAYS));
        lesson(second, 2, FETCH_PLAN_LESSON_TITLE, FETCH_PLAN_LESSON_CONTENT,
                start.plus(7, ChronoUnit.DAYS));

        var mapping = homework.create(intro, teacher, new AssignmentInput(MAPPING_ASSIGNMENT_TITLE,
                MAPPING_ASSIGNMENT_DESCRIPTION, start.plus(14, ChronoUnit.DAYS), 10));
        homework.create(loading, teacher, new AssignmentInput(LOADING_ASSIGNMENT_TITLE,
                LOADING_ASSIGNMENT_DESCRIPTION, start.plus(21, ChronoUnit.DAYS), 20));
        var quiz = quizzes.create(course, teacher, new QuizInput(JPA_QUIZ_TITLE, List.of(
                new QuestionInput(FOREIGN_KEY_QUESTION, List.of(
                        new OptionInput(MODULE_TABLE_OPTION, true), new OptionInput(COURSE_TABLE_OPTION, false))),
                new QuestionInput(CLOSED_SESSION_QUESTION, List.of(
                        new OptionInput(AUTOMATIC_TRANSACTION_OPTION, false),
                        new OptionInput(LAZY_EXCEPTION_OPTION, true))),
                new QuestionInput(FETCH_PLAN_QUESTION, List.of(
                        new OptionInput(ENTITY_GRAPH_OPTION, true), new OptionInput(GENERATED_VALUE_OPTION, false))))));
        participants.enroll(course, student);
        var work = homework.submit(mapping.id(), new WorkInput(student, MAPPING_SOLUTION));
        homework.grade(work.id(), new GradeInput(teacher, 8, MAPPING_FEEDBACK));
        var choices = quiz.questions().stream().map(question ->
                new Choice(question.id(), question.options().getFirst().id())).toList();
        quizzes.take(quiz.id(), new AttemptInput(student, choices));
        participants.review(course, new ReviewInput(student, 5, ORM_COURSE_REVIEW));

        long sql = directory.createTag(new NameInput(SQL_TAG)).id();
        long practice = courses.createCourse(new CourseInput(POSTGRES_COURSE_TITLE, POSTGRES_COURSE_DESCRIPTION,
                teacher, category, Set.of(sql))).id();
        long keys = courses.createModule(practice, new ModuleInput(INTEGRITY_MODULE_TITLE, 1)).id();
        lesson(keys, 1, CONSTRAINTS_LESSON_TITLE, CONSTRAINTS_LESSON_CONTENT,
                start.plus(1, ChronoUnit.DAYS));
        LOG.info(DEMO_CREATED_MESSAGE);
    }

    private long lesson(long module, int position, String title, String content, Instant date) {
        return courses.createLesson(module, new LessonInput(title, content, position, date)).id();
    }
}
