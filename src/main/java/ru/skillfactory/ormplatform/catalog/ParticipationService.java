package ru.skillfactory.ormplatform.catalog;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfactory.ormplatform.common.ApiException;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

@Service
@Transactional(readOnly = true)
public class ParticipationService {
    private final CatalogAccess access;
    private final EnrollmentRepository enrollments;
    private final CourseReviewRepository reviews;

    public ParticipationService(CatalogAccess access, EnrollmentRepository enrollments, CourseReviewRepository reviews) {
        this.access = access;
        this.enrollments = enrollments;
        this.reviews = reviews;
    }

    @Transactional
    public EnrollmentView enroll(long courseId, long studentId) {
        Course course = access.course(courseId);
        PlatformUser student = access.user(studentId);
        if (student.getRole() != UserRole.STUDENT) {
            throw ApiException.badRequest(CatalogMessages.STUDENT_ROLE_REQUIRED);
        }
        if (enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw ApiException.conflict(CatalogMessages.ALREADY_ENROLLED);
        }
        Enrollment saved = enrollments.saveAndFlush(new Enrollment(course, student));
        return new EnrollmentView(saved.getId(), courseId, studentId, saved.enrolledAt);
    }

    @Transactional
    public void withdraw(long courseId, long studentId) {
        Enrollment enrollment = enrollments.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> ApiException.notFound(CatalogMessages.ENROLLMENT_NOT_FOUND));
        enrollments.delete(enrollment);
    }

    public List<UserView> students(long courseId) {
        access.course(courseId);
        return enrollments.students(courseId).stream().map(CatalogViews::user).toList();
    }

    public List<Card> courses(long studentId) {
        access.user(studentId);
        return enrollments.courses(studentId).stream().map(CatalogViews::card).toList();
    }

    @Transactional
    public ReviewView review(long courseId, ReviewInput input) {
        CourseReview review = new CourseReview();
        review.course = access.course(courseId);
        review.student = access.requireEnrolled(courseId, input.studentId());
        review.rating = input.rating();
        review.comment = input.comment().strip();
        review.createdAt = Instant.now();
        return CatalogViews.review(reviews.saveAndFlush(review));
    }

    public List<ReviewView> reviews(long courseId) {
        access.course(courseId);
        return reviews.findByCourseIdOrderById(courseId).stream().map(CatalogViews::review).toList();
    }
}
