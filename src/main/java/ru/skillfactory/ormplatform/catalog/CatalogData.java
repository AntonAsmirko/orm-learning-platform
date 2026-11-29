package ru.skillfactory.ormplatform.catalog;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class CatalogData {
    private CatalogData() {}

    public record Named(Long id, String name) {}
    public record NameInput(@NotBlank @Size(max = 100) String name) {}

    public record UserInput(@NotBlank @Size(max = 120) String name,
                            @NotBlank @Email @Size(max = 254) String email,
                            @NotNull UserRole role,
                            @Size(max = 2000) String bio) {}
    public record UserView(Long id, String name, String email, UserRole role, String bio) {}

    public record CourseInput(@NotBlank @Size(max = 200) String title,
                              @NotBlank @Size(max = 4000) String description,
                              @NotNull @Positive Long teacherId, @NotNull @Positive Long categoryId,
                              @Size(max = 100) Set<@NotNull @Positive Long> tagIds) {}
    public record Card(Long id, String title, String description, Named teacher, Named category,
                       List<Named> tags) {}
    public record CourseView(Long id, String title, String description, Named teacher, Named category,
                             List<Named> tags, List<ModuleView> modules) {}

    public record ModuleInput(@NotBlank @Size(max = 200) String title, @Positive int position) {}
    public record ModuleView(Long id, String title, int position, List<LessonView> lessons) {}
    public record LessonInput(@NotBlank @Size(max = 200) String title,
                              @NotBlank @Size(max = 16000) String content,
                              @Positive int position, Instant scheduledAt) {}
    public record LessonView(Long id, String title, String content, int position, Instant scheduledAt) {}

    public record EnrollInput(@NotNull @Positive Long studentId) {}
    public record EnrollmentView(Long id, Long courseId, Long studentId, Instant enrolledAt) {}
    public record ReviewInput(@NotNull @Positive Long studentId, @Min(1) @Max(5) int rating,
                              @NotBlank @Size(max = 2000) String comment) {}
    public record ReviewView(Long id, Long courseId, Named student, int rating, String comment, Instant createdAt) {}
}
