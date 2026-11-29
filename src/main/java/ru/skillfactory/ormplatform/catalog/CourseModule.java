package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "course_modules", uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "sort_order"}))
public class CourseModule extends CatalogEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    Course course;

    @Column(nullable = false, length = 200)
    String title;

    @Column(name = "sort_order", nullable = false)
    int position;

    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    List<Lesson> lessons = new ArrayList<>();

    public Course getCourse() {
        return course;
    }

    void addLesson(Lesson lesson) {
        lesson.module = this;
        getLessons().add(lesson);
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public String getTitle() {
        return title;
    }

    public int getPosition() {
        return position;
    }
}
