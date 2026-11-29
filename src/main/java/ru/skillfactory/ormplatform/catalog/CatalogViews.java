package ru.skillfactory.ormplatform.catalog;

import static ru.skillfactory.ormplatform.catalog.CatalogData.*;
import java.util.Comparator;
import java.util.List;

final class CatalogViews {
    private CatalogViews() {}

    static UserView user(PlatformUser value) {
        return new UserView(value.getId(), value.getName(), value.getEmail(), value.getRole(),
                value.getProfile().getBio());
    }

    static Named category(Category value) {
        return new Named(value.getId(), value.getName());
    }

    static Named tag(Tag value) {
        return new Named(value.getId(), value.getName());
    }

    static Named teacher(PlatformUser value) {
        return new Named(value.getId(), value.getName());
    }

    static Card card(Course value) {
        List<Named> tags = value.getTags().stream().map(CatalogViews::tag)
                .sorted(Comparator.comparing(Named::name)).toList();
        return new Card(value.getId(), value.getTitle(), value.getDescription(), teacher(value.getTeacher()),
                category(value.getCategory()), tags);
    }

    static CourseView course(Course value) {
        Card card = card(value);
        List<ModuleView> modules = value.getModules().stream().map(CatalogViews::module).toList();
        return new CourseView(card.id(), card.title(), card.description(), card.teacher(), card.category(),
                card.tags(), modules);
    }

    static ModuleView module(CourseModule value) {
        return new ModuleView(value.getId(), value.getTitle(), value.getPosition(),
                value.getLessons().stream().map(CatalogViews::lesson).toList());
    }

    static LessonView lesson(Lesson value) {
        return new LessonView(value.getId(), value.getTitle(), value.getContent(), value.getPosition(),
                value.getScheduledAt());
    }

    static ReviewView review(CourseReview value) {
        return new ReviewView(value.getId(), value.course.getId(), teacher(value.student), value.rating,
                value.comment, value.createdAt);
    }
}
