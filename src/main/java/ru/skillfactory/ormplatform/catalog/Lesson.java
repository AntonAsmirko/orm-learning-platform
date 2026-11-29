package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lessons", uniqueConstraints = @UniqueConstraint(columnNames = {"module_id", "sort_order"}))
public class Lesson extends CatalogEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id", nullable = false)
    CourseModule module;

    @Column(nullable = false, length = 200)
    String title;

    @Column(nullable = false, length = 16000)
    String content;

    @Column(name = "sort_order", nullable = false)
    int position;

    Instant scheduledAt;

    public CourseModule getModule() {
        return module;
    }

    public String getTitle() {
        return title;
    }
    public String getContent() {
        return content;
    }

    public int getPosition() {
        return position;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }
}
