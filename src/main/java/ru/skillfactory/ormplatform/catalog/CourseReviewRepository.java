package ru.skillfactory.ormplatform.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    @EntityGraph(attributePaths = "student")
    List<CourseReview> findByCourseIdOrderById(long courseId);
}
