package ru.skillfactory.ormplatform.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @EntityGraph(attributePaths = {"teacher", "category", "tags"})
    List<Course> findAllByOrderById();

    @EntityGraph(attributePaths = {"teacher", "category", "modules"})
    Optional<Course> findDetailedById(long id);
}
