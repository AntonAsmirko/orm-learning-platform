package ru.skillfactory.ormplatform.assessment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentId(long assignmentId);
    boolean existsByAssignmentIdAndStudentId(long assignmentId, long studentId);
    List<Submission> findByAssignmentIdOrderById(long assignmentId);
    List<Submission> findByStudentIdOrderById(long studentId);
}
