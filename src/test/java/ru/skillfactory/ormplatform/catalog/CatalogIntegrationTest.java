package ru.skillfactory.ormplatform.catalog;

import static org.assertj.core.api.Assertions.*;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import ru.skillfactory.ormplatform.common.ApiException;

@SpringBootTest
@ActiveProfiles("test")
class CatalogIntegrationTest {
    @Autowired DirectoryService directory;
    @Autowired CourseService catalog;
    @Autowired ParticipationService participation;
    @Autowired CourseRepository courseRepository;
    @Autowired PlatformUserRepository users;
    @Autowired CategoryRepository categories;
    @Autowired CourseModuleRepository moduleRepository;
    @Autowired LessonRepository lessonRepository;

    private String suffix() {
        return UUID.randomUUID().toString();
    }

    private UserView user(UserRole role) {
        return directory.createUser(new UserInput("Тест", suffix() + "@example.org", role, "Биография"));
    }

    private CourseView course() {
        long teacher = user(UserRole.TEACHER).id();
        long category = directory.createCategory(new NameInput("Категория " + suffix())).id();
        return catalog.createCourse(new CourseInput("ORM", "Моделирование связей", teacher, category, Set.of()));
    }

    private ModuleView module(CourseView course) {
        return catalog.createModule(course.id(), new ModuleInput("Персистентность", 1));
    }

    @Test
    void userAndProfileSupportFullCrud() {
        UserView saved = user(UserRole.STUDENT);
        assertThat(directory.user(saved.id()).bio()).isEqualTo("Биография");
        directory.updateUser(saved.id(), new UserInput("Нина", saved.email(), UserRole.STUDENT, "Изменено"));
        assertThat(directory.user(saved.id())).extracting(UserView::name, UserView::bio)
                .containsExactly("Нина", "Изменено");
        directory.deleteUser(saved.id());
        assertThatThrownBy(() -> directory.user(saved.id())).isInstanceOf(ApiException.class);
    }

    @Test
    void emailIsUniqueIgnoringCase() {
        UserView first = user(UserRole.STUDENT);
        assertThatThrownBy(() -> directory.createUser(new UserInput("Имя", first.email().toUpperCase(),
                UserRole.TEACHER, null))).isInstanceOf(ApiException.class);
    }

    @Test
    void courseUpdatePersistsTeacherCategoryAndTags() {
        CourseView originally = course();
        UserView teacher = user(UserRole.TEACHER);
        Named category = directory.createCategory(new NameInput(suffix()));
        Named tag = directory.createTag(new NameInput(suffix()));
        catalog.updateCourse(originally.id(), new CourseInput("Hibernate", "Java Persistence",
                teacher.id(), category.id(), Set.of(tag.id())));
        CourseView updated = catalog.course(originally.id());
        assertThat(updated.teacher().id()).isEqualTo(teacher.id());
        assertThat(updated.category()).isEqualTo(category);
        assertThat(updated.tags()).containsExactly(tag);
        assertThat(updated.description()).isEqualTo("Java Persistence");
    }

    @Test
    void studentCannotBeCourseTeacher() {
        CourseView c = course();
        UserView student = user(UserRole.STUDENT);
        assertThatThrownBy(() -> catalog.updateCourse(c.id(), new CourseInput("Название", "Описание",
                student.id(), c.category().id(), Set.of()))).isInstanceOf(ApiException.class);
        assertThat(catalog.course(c.id()).teacher()).isEqualTo(c.teacher());
    }

    @Test
    void detachedCollectionRequiresSessionWhileDtoContainsOrderedLessons() {
        CourseView c = course();
        ModuleView module = module(c);
        catalog.createLesson(module.id(), new LessonInput("Второй", "B", 2, null));
        Instant startsAt = Instant.parse("2030-02-01T10:00:00Z");
        catalog.createLesson(module.id(), new LessonInput("Первый", "A", 1, startsAt));

        Course detached = courseRepository.findById(c.id()).orElseThrow();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
        ModuleView result = catalog.course(c.id()).modules().getFirst();
        assertThat(result.lessons()).extracting(LessonView::title).containsExactly("Первый", "Второй");
        assertThat(result.lessons().getFirst().scheduledAt()).isEqualTo(startsAt);
    }

    @Test
    void lessonAndModuleCanBeEditedAndRemoved() {
        CourseView c = course();
        ModuleView module = module(c);
        LessonView lesson = catalog.createLesson(module.id(), new LessonInput("База", "Тема", 1, null));
        catalog.updateModule(module.id(), new ModuleInput("Связи", 2));
        catalog.updateLesson(lesson.id(), new LessonInput("FK", "Внешний ключ", 3, null));
        assertThat(catalog.module(module.id()).title()).isEqualTo("Связи");
        assertThat(catalog.lesson(lesson.id()).content()).isEqualTo("Внешний ключ");
        catalog.deleteLesson(lesson.id());
        assertThat(catalog.module(module.id()).lessons()).isEmpty();
        catalog.deleteModule(module.id());
        assertThat(catalog.course(c.id()).modules()).isEmpty();
    }

    @Test
    void enrollmentSupportsBothDirectionsAndWithdrawal() {
        CourseView c = course();
        UserView student = user(UserRole.STUDENT);
        participation.enroll(c.id(), student.id());
        assertThat(participation.students(c.id())).containsExactly(student);
        assertThat(participation.courses(student.id())).extracting(Card::id).containsExactly(c.id());
        assertThatThrownBy(() -> participation.enroll(c.id(), student.id())).isInstanceOf(ApiException.class);
        participation.withdraw(c.id(), student.id());
        assertThat(participation.students(c.id())).isEmpty();
        assertThat(participation.courses(student.id())).isEmpty();
    }

    @Test
    void savingCoursePersistsItsCompleteContentTree() {
        Course aggregate = new Course();
        aggregate.title = "Практикум";
        aggregate.description = "Каскадное сохранение";
        aggregate.teacher = users.findById(user(UserRole.TEACHER).id()).orElseThrow();
        aggregate.category = categories.findById(directory.createCategory(new NameInput(suffix())).id()).orElseThrow();
        CourseModule section = new CourseModule();
        section.title = "Основы";
        section.position = 1;
        Lesson lesson = new Lesson();
        lesson.title = "Граф объектов";
        lesson.content = "Сохраните корень агрегата.";
        lesson.position = 1;
        section.addLesson(lesson);
        aggregate.addModule(section);

        long id = courseRepository.saveAndFlush(aggregate).getId();

        assertThat(catalog.course(id).modules().getFirst().lessons())
                .extracting(LessonView::title).containsExactly("Граф объектов");
    }

    @Test
    void courseDeletionCascadesOnlyToOwnedContent() {
        CourseView c = course();
        ModuleView module = module(c);
        LessonView lesson = catalog.createLesson(module.id(), new LessonInput("База", "Тема", 1, null));
        catalog.deleteCourse(c.id());
        assertThat(moduleRepository.existsById(module.id())).isFalse();
        assertThat(lessonRepository.existsById(lesson.id())).isFalse();
        assertThat(directory.user(c.teacher().id()).id()).isEqualTo(c.teacher().id());
        assertThat(directory.category(c.category().id())).isEqualTo(c.category());
    }

    @Test
    void enrolledStudentsProtectCourseAndItsContentFromDeletion() {
        CourseView c = course();
        ModuleView module = module(c);
        participation.enroll(c.id(), user(UserRole.STUDENT).id());
        assertThatThrownBy(() -> catalog.deleteCourse(c.id())).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(catalog.course(c.id()).modules()).extracting(ModuleView::id).containsExactly(module.id());
    }

    @Test
    void repeatModulePositionIsRejectedAtomically() {
        CourseView c = course();
        module(c);
        assertThatThrownBy(() -> module(c)).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(catalog.course(c.id()).modules()).hasSize(1);
    }

    @Test
    void reviewRequiresEnrollmentAndIsKeptAfterWithdrawal() {
        CourseView c = course();
        UserView student = user(UserRole.STUDENT);
        ReviewInput review = new ReviewInput(student.id(), 5, "Понравились практические примеры");
        assertThatThrownBy(() -> participation.review(c.id(), review)).isInstanceOf(ApiException.class);
        participation.enroll(c.id(), student.id());
        ReviewView saved = participation.review(c.id(), review);
        participation.withdraw(c.id(), student.id());
        assertThat(participation.reviews(c.id())).extracting(ReviewView::id).containsExactly(saved.id());
    }
}
