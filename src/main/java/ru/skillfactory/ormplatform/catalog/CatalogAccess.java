package ru.skillfactory.ormplatform.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfactory.ormplatform.common.ApiException;

@Service
@Transactional(readOnly = true)
public class CatalogAccess {
    private final PlatformUserRepository users;
    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final EnrollmentRepository enrollments;

    public CatalogAccess(PlatformUserRepository users, CourseRepository courses, LessonRepository lessons,
                         EnrollmentRepository enrollments) {
        this.users = users;
        this.courses = courses;
        this.lessons = lessons;
        this.enrollments = enrollments;
    }

    PlatformUser user(long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.USER_NOT_FOUND));
    }

    public Course course(long id) {
        return courses.findById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.COURSE_NOT_FOUND));
    }

    public Lesson lesson(long id) {
        return lessons.findById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.LESSON_NOT_FOUND));
    }

    public PlatformUser requireEnrolled(long courseId, long studentId) {
        PlatformUser user = user(studentId);
        if (user.getRole() != UserRole.STUDENT || !enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw ApiException.forbidden(CatalogMessages.ENROLLED_STUDENT_REQUIRED);
        }
        return user;
    }

    public void requireTeacher(long courseId, long teacherId) {
        Course course = course(courseId);
        if (course.getTeacher().getId() != teacherId) {
            throw ApiException.forbidden(CatalogMessages.COURSE_TEACHER_REQUIRED);
        }
    }
}
