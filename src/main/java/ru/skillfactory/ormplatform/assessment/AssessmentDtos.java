package ru.skillfactory.ormplatform.assessment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class AssessmentDtos {
    private AssessmentDtos() {}

    public record AssignmentInput(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 8000) String description,
            @NotNull Instant dueAt,
            @NotNull @Min(1) @Max(1000) Integer maxScore) {}

    public record AssignmentView(Long id, Long lessonId, String title, String description,
                                 Instant dueAt, int maxScore) {}
    public record WorkInput(@NotNull @Positive Long studentId,
                            @NotBlank @Size(max = 20000) String content) {}
    public record GradeInput(@NotNull @Positive Long teacherId, @NotNull @Min(0) Integer score,
                             @Size(max = 4000) String feedback) {}
    public record WorkView(Long id, Long assignmentId, Long studentId, String content,
                           Instant submittedAt, Integer score, String feedback) {}

    public record QuizInput(@NotBlank @Size(max = 160) String title,
                            @NotEmpty @Size(max = 100) List<@NotNull @Valid QuestionInput> questions) {}
    public record QuestionInput(@NotBlank @Size(max = 2000) String text,
                                @NotNull @Size(min = 2, max = 12) List<@NotNull @Valid OptionInput> options) {}
    public record OptionInput(@NotBlank @Size(max = 1000) String text, @NotNull Boolean correct) {}
    public record QuizSummary(Long id, Long courseId, String title) {}
    public record QuizView(Long id, Long courseId, String title, List<QuestionView> questions) {}
    public record QuestionView(Long id, String text, List<OptionView> options) {}
    public record OptionView(Long id, String text) {}
    public record AttemptInput(@Positive @NotNull Long studentId,
                               @NotEmpty @Size(max = 100) List<@NotNull @Valid Choice> answers) {}
    public record Choice(@NotNull @Positive Long questionId, @NotNull @Positive Long optionId) {}
    public record ResultView(Long id, Long quizId, Long studentId, int score, int total, Instant takenAt) {}
}
