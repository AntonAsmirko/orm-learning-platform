package ru.skillfactory.ormplatform.catalog;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfactory.ormplatform.common.ApiException;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

@Service
@Transactional(readOnly = true)
public class CourseService {
    private final CatalogAccess access;
    private final DirectoryService directory;
    private final TagRepository tags;
    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;

    public CourseService(CatalogAccess access, DirectoryService directory, TagRepository tags, CourseRepository courses,
                         CourseModuleRepository modules, LessonRepository lessons) {
        this.access = access;
        this.directory = directory;
        this.tags = tags;
        this.courses = courses;
        this.modules = modules;
        this.lessons = lessons;
    }

    public List<Card> courses() {
        return courses.findAllByOrderById().stream().map(CatalogViews::card).toList();
    }

    public CourseView course(long id) {
        Course course = courses.findDetailedById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.COURSE_NOT_FOUND));
        return CatalogViews.course(course);
    }

    @Transactional
    public CourseView createCourse(CourseInput input) {
        return saveCourse(new Course(), input);
    }

    @Transactional
    public CourseView updateCourse(long id, CourseInput input) {
        return saveCourse(access.course(id), input);
    }

    private CourseView saveCourse(Course course, CourseInput input) {
        PlatformUser teacher = access.user(input.teacherId());
        if (teacher.getRole() != UserRole.TEACHER) {
            throw ApiException.badRequest(CatalogMessages.TEACHER_ROLE_REQUIRED);
        }
        Set<Long> tagIds = input.tagIds() == null ? Set.of() : input.tagIds();
        List<Tag> selectedTags = tags.findAllById(tagIds);
        if (selectedTags.size() != tagIds.size()) {
            throw ApiException.notFound(CatalogMessages.COURSE_TAG_NOT_FOUND);
        }
        course.teacher = teacher;
        course.category = directory.categoryEntity(input.categoryId());
        course.title = input.title().strip();
        course.description = input.description().strip();
        course.getTags().clear();
        course.getTags().addAll(selectedTags);
        return CatalogViews.course(courses.saveAndFlush(course));
    }

    @Transactional
    public void deleteCourse(long id) {
        courses.delete(access.course(id));
        courses.flush();
    }

    CourseModule moduleEntity(long id) {
        return modules.findById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.MODULE_NOT_FOUND));
    }

    public ModuleView module(long id) {
        return CatalogViews.module(moduleEntity(id));
    }

    @Transactional
    public ModuleView createModule(long courseId, ModuleInput input) {
        CourseModule module = new CourseModule();
        access.course(courseId).addModule(module);
        return saveModule(module, input);
    }

    @Transactional
    public ModuleView updateModule(long id, ModuleInput input) {
        return saveModule(moduleEntity(id), input);
    }

    private ModuleView saveModule(CourseModule module, ModuleInput input) {
        module.title = input.title().strip();
        module.position = input.position();
        return CatalogViews.module(modules.saveAndFlush(module));
    }

    @Transactional
    public void deleteModule(long id) {
        CourseModule module = moduleEntity(id);
        module.getCourse().getModules().remove(module);
        modules.flush();
    }

    public LessonView lesson(long id) {
        return CatalogViews.lesson(access.lesson(id));
    }

    @Transactional
    public LessonView createLesson(long moduleId, LessonInput input) {
        Lesson lesson = new Lesson();
        moduleEntity(moduleId).addLesson(lesson);
        return saveLesson(lesson, input);
    }

    @Transactional
    public LessonView updateLesson(long id, LessonInput input) {
        return saveLesson(access.lesson(id), input);
    }

    private LessonView saveLesson(Lesson lesson, LessonInput input) {
        lesson.title = input.title().strip();
        lesson.content = input.content().strip();
        lesson.position = input.position();
        lesson.scheduledAt = input.scheduledAt();
        return CatalogViews.lesson(lessons.saveAndFlush(lesson));
    }

    @Transactional
    public void deleteLesson(long id) {
        Lesson lesson = access.lesson(id);
        lesson.getModule().getLessons().remove(lesson);
        lessons.flush();
    }
}
