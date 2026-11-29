package ru.skillfactory.ormplatform.assessment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    boolean existsByQuizId(long quizId);
    List<QuizSubmission> findByQuizIdOrderById(long quizId);
    List<QuizSubmission> findByQuizCourseIdOrderById(long courseId);
    List<QuizSubmission> findByStudentIdOrderById(long studentId);
}
