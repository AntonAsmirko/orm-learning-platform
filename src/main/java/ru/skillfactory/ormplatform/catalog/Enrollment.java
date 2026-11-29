package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "enrollments", uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "student_id"}))
public class Enrollment extends CatalogEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    PlatformUser student;

    @Column(nullable = false)
    Instant enrolledAt;

    protected Enrollment() {}

    Enrollment(Course course, PlatformUser student) {
        this.course = course;
        this.student = student;
        this.enrolledAt = Instant.now();
    }
}
