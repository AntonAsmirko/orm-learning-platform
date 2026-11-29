package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course extends CatalogEntity {
    @Column(nullable = false, length = 200)
    String title;

    @Column(nullable = false, length = 4000)
    String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    PlatformUser teacher;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    Category category;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "course_tags",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id"))
    Set<Tag> tags = new HashSet<>();

    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    List<CourseModule> modules = new ArrayList<>();

    public String getTitle() {
        return title;
    }

    void addModule(CourseModule module) {
        module.course = this;
        getModules().add(module);
    }

    public PlatformUser getTeacher() {
        return teacher;
    }

    public Category getCategory() {
        return category;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public List<CourseModule> getModules() {
        return modules;
    }

    public String getDescription() {
        return description;
    }
}
