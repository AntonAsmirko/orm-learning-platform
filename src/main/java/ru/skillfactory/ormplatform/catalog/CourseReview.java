package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "course_reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "student_id"}))
public class CourseReview extends CatalogEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    PlatformUser student;

    @Column(nullable = false)
    int rating;

    @Column(nullable = false, length = 2000)
    String comment;

    @Column(nullable = false)
    Instant createdAt;
}
