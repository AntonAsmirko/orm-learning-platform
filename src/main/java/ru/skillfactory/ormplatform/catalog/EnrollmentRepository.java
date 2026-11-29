package ru.skillfactory.ormplatform.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByCourseIdAndStudentId(long courseId, long studentId);

    boolean existsByCourseIdAndStudentId(long courseId, long studentId);

    @Query("select u from Enrollment e join e.student u left join fetch u.profile where e.course.id = :courseId order by u.name, u.id")
    List<PlatformUser> students(long courseId);

    @Query("select c from Enrollment e join e.course c join fetch c.category join fetch c.teacher where e.student.id = :studentId order by c.title, c.id")
    List<Course> courses(long studentId);
}
